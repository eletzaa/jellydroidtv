#!/usr/bin/env python3
"""Jellydroid Installer (Linux)

Small server for the installer UI (ui/). Opens it in an app window
(Chromium, Chrome, Edge or Brave with --app, otherwise in the default browser).
Start: bash installer-linux.sh   (or: python3 installer-linux.py)

The server can only do simple things: run adb, read and write files in its folders,
scan the home network for open ports and forward HTTP requests. The logic lives in
ui/app.js and is the same for Windows and Linux. Only 127.0.0.1, every request needs
the random token from the window's address.
"""
import concurrent.futures, http.server, io, json, os, re, secrets, shutil, socket, socketserver
import ssl, stat, subprocess, sys, tempfile, threading, time, urllib.error, urllib.parse, urllib.request, webbrowser, zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(ROOT, 'data')
UI = os.path.join(ROOT, 'ui')
# Files and folders next to the installer keep their German names, existing backups and settings use them
BACKUPS = os.path.join(ROOT, 'sicherungen')
CUSTOM = os.path.join(ROOT, 'eigene-dateien')
TEMP = tempfile.mkdtemp(prefix='jellydroid-')
SETTINGS_FILE = os.path.join(ROOT, 'installer-einstellungen.json')
LOG_FILE = os.path.join(ROOT, 'installer-protokoll.txt')
TOKEN = secrets.token_urlsafe(24)
os.makedirs(BACKUPS, exist_ok=True)

ADB = None
HA_CODES = {}
LAST_SEEN = time.time()
BYE = 0.0
ACTIVE = 0
ACTIVE_LOCK = threading.Lock()
MIME = {'.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8', '.woff2': 'font/woff2'}


def read_tsv(name, cols):
    rows = []
    f = os.path.join(DATA, name)
    if not os.path.exists(f):
        return rows
    with open(f, encoding='utf-8-sig') as fh:
        for line in fh:
            if not line.strip() or line.lstrip().startswith('#'):
                continue
            p = line.rstrip('\r\n').split('\t')
            rows.append({c: (p[i].strip() if i < len(p) else '') for i, c in enumerate(cols)})
    return rows


def ver_key(v):
    return tuple(int(x) for x in v.split('.'))


def find_apk():
    """Jellydroid-V<version>.apk next to the installer or in ../launcher/ausgabe; the highest version wins."""
    best = None
    for d in (ROOT, os.path.join(ROOT, '..', 'launcher', 'ausgabe')):
        if not os.path.isdir(d):
            continue
        for n in os.listdir(d):
            m = re.match(r'^Jellydroid-V(\d+(?:\.\d+){0,3})\.apk$', n)
            if m and (not best or ver_key(m.group(1)) > ver_key(best[1])):
                best = (os.path.abspath(os.path.join(d, n)), m.group(1))
    if best:
        return {'path': best[0], 'file': os.path.basename(best[0]), 'version': best[1]}
    lp = os.path.join(ROOT, 'launcher.apk')
    if os.path.exists(lp):
        return {'path': lp, 'file': 'launcher.apk', 'version': '?'}
    return None


APK = find_apk()


def resolve_path(p):
    """Map @backup/…, @custom/…, @temp/… and @apk to real paths."""
    if p == '@apk':
        if not APK:
            raise ValueError('Keine Jellydroid-APK gefunden')
        return APK['path']
    m = re.match(r'^@(backup|custom|temp)(?:/(.*))?$', p)
    if not m:
        return p
    rest = m.group(2) or ''
    if '..' in rest.split('/'):
        raise ValueError('Ungültiger Pfad')
    base = {'backup': BACKUPS, 'custom': CUSTOM, 'temp': TEMP}[m.group(1)]
    return os.path.join(base, *[x for x in rest.split('/') if x])


# ------------------------------------------------------------------ adb

def find_adb():
    for k in (os.path.join(ROOT, 'platform-tools', 'adb'), os.path.join(ROOT, '..', 'platform-tools', 'adb')):
        if os.path.isfile(k):
            return os.path.abspath(k)
    return shutil.which('adb')


def ensure_adb():
    global ADB
    if ADB:
        return {'ok': True}
    ADB = find_adb()
    if ADB:
        return {'ok': True}
    try:
        data = urllib.request.urlopen('https://dl.google.com/android/repository/platform-tools-latest-linux.zip', timeout=120).read()
        zipfile.ZipFile(io.BytesIO(data)).extractall(ROOT)
        ADB = os.path.join(ROOT, 'platform-tools', 'adb')
        os.chmod(ADB, os.stat(ADB).st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)
        return {'ok': True}
    except Exception as e:
        ADB = None
        return {'ok': False, 'msg': f'Download der Android Platform-Tools fehlgeschlagen: {e}'}


def run_adb(args):
    if not ADB and not ensure_adb()['ok']:
        raise ValueError('adb fehlt')
    a = [resolve_path(x) if isinstance(x, str) and x.startswith('@') else str(x) for x in args]
    try:
        r = subprocess.run([ADB] + a, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=900)
        return r.stdout.decode('utf-8', 'replace').replace('\r', '').strip()
    except subprocess.TimeoutExpired:
        return 'Zeitüberschreitung'


# ------------------------------------------------------------------ Network

def local_prefixes():
    out = set()
    try:
        r = subprocess.run(['ip', '-4', '-o', 'addr', 'show', 'up'], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, timeout=5).stdout.decode()
        for m in re.finditer(r'inet (\d+\.\d+\.\d+)\.\d+/', r):
            out.add(m.group(1))
    except Exception:
        pass
    try:
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(('10.255.255.255', 1))
        out.add(s.getsockname()[0].rsplit('.', 1)[0])
        s.close()
    except Exception:
        pass
    return [p for p in out if not p.startswith('127.') and not p.startswith('169.254.')]


def scan(port):
    """All devices in the own /24 with an open TCP port."""
    def probe(ip):
        try:
            with socket.create_connection((ip, port), timeout=1.2):
                return ip
        except Exception:
            return None
    ips = [f'{p}.{i}' for p in local_prefixes() for i in range(1, 255)]
    with concurrent.futures.ThreadPoolExecutor(max_workers=128) as ex:
        return [x for x in ex.map(probe, ips) if x]


def ha_search():
    ips = scan(8123)
    if not ips:
        try:
            ips = [a[4][0] for a in socket.getaddrinfo('homeassistant.local', 8123, socket.AF_INET)]
        except Exception:
            ips = []
    hits = []
    for ip in dict.fromkeys(ips):
        for s in ('http', 'https'):
            u = f'{s}://{ip}:8123'
            r = do_http({'url': u + '/manifest.json', 'timeout': 4})
            if r['status'] == 200 and 'Home Assistant' in r['body']:
                hits.append(u)
                break
    return hits


class _NoRedirect(urllib.request.HTTPRedirectHandler):
    pass


def do_http(q):
    url = q.get('url') or ''
    if not re.match(r'^https?://', url, re.I):
        return {'status': 0, 'error': 'Ungültige Adresse'}
    body = q.get('body')
    data = body.encode('utf-8') if isinstance(body, str) and q.get('method', 'GET') != 'GET' else None
    req = urllib.request.Request(url, data=data, method=q.get('method') or 'GET', headers=q.get('headers') or {})
    cookies = {}
    try:
        resp = urllib.request.urlopen(req, timeout=q.get('timeout') or 15, context=ssl.create_default_context())
        status, raw, hdrs = resp.status, resp.read(), resp.headers
    except urllib.error.HTTPError as e:
        status, raw, hdrs = e.code, e.read(), e.headers
    except Exception as e:
        return {'status': 0, 'error': str(getattr(e, 'reason', e))}
    for sc in hdrs.get_all('Set-Cookie') or []:
        m = re.match(r'\s*([^=;\s]+)=([^;]*)', sc)
        if m:
            cookies[m.group(1)] = m.group(2)
    return {'status': status, 'body': raw.decode('utf-8', 'replace'), 'cookies': cookies}


def open_target(target):
    for cmd in (['xdg-open', target], ['gio', 'open', target]):
        if shutil.which(cmd[0]):
            subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
            return
    webbrowser.open(target)


# ------------------------------------------------------------------ API

def list_backups():
    out = []
    for n in sorted(os.listdir(BACKUPS), reverse=True):
        d = os.path.join(BACKUPS, n)
        if not os.path.isfile(os.path.join(d, 'pakete-alle.txt')):
            continue
        g = ''
        try:
            g = open(os.path.join(d, 'geraet.txt'), encoding='utf-8-sig').read()
        except Exception:
            pass
        apks = []
        ad = os.path.join(d, 'apks')
        if os.path.isdir(ad):
            for pk in sorted(os.listdir(ad)):
                fs = sorted(f for f in os.listdir(os.path.join(ad, pk)) if f.endswith('.apk')) if os.path.isdir(os.path.join(ad, pk)) else []
                apks.append({'packageName': pk, 'files': fs})
        out.append({'name': n, 'device': g, 'apks': bool(apks), 'apkList': apks})
    return out


def load_saved():
    try:
        return json.load(open(SETTINGS_FILE, encoding='utf-8-sig'))
    except Exception:
        return {}


def api(name, q):
    if name == 'start':
        return {'apk': {k: APK[k] for k in ('file', 'version')} if APK else None,
                'catalog': read_tsv('apps.tsv', ['packageName', 'name', 'group', 'recommended', 'info']),
                'services': read_tsv('services.tsv', ['key', 'name', 'packages', 'direct']),
                'jfApps': read_tsv('jellyfin-apps.tsv', ['packageName', 'name', 'direct']),
                'features': read_tsv('features.tsv', ['key', 'since', 'name', 'page']),
                'backupDir': BACKUPS, 'saved': load_saved(), 'os': 'linux'}
    if name == 'ensure-adb':
        return ensure_adb()
    if name == 'adb':
        return {'out': run_adb(q.get('args') or [])}
    if name == 'scan':
        return {'ips': scan(int(q.get('port') or 5555))}
    if name == 'ha-search':
        return {'hits': ha_search()}
    if name == 'http':
        return do_http(q)
    if name == 'write-file':
        p = resolve_path(q['path'])
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'w', encoding='utf-8', newline='\n') as fh:
            fh.write(q.get('text') or '')
        return {}
    if name == 'read-file':
        p = resolve_path(q['path'])
        return {'text': open(p, encoding='utf-8-sig').read() if os.path.isfile(p) else None}
    if name == 'mkdir':
        os.makedirs(resolve_path(q['path']), exist_ok=True)
        return {}
    if name == 'delete-file':
        p = resolve_path(q['path'])
        if os.path.isfile(p):
            os.remove(p)
        return {}
    if name == 'backups':
        return {'list': list_backups()}
    if name == 'save-inputs':
        m = q.get('saved') or {}
        for k in ('jellyfinUrl', 'seerrUrl', 'haUrl'):   # server addresses are never remembered
            m.pop(k, None)
        json.dump(m, open(SETTINGS_FILE, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
        return {}
    if name == 'log':
        with open(LOG_FILE, 'a', encoding='utf-8') as fh:
            fh.write(time.strftime('%Y-%m-%d %H:%M:%S') + '  ' + str(q.get('line') or '') + '\n')
        return {}
    if name == 'open':
        open_target(resolve_path(q.get('path') or '@backup'))
        return {}
    if name == 'browser':
        u = q.get('url') or ''
        if re.match(r'^https?://', u, re.I):
            open_target(u)
        return {}
    if name == 'ha-code':
        return {'code': HA_CODES.pop(q.get('state') or '', None)}
    if name == 'ping':
        return {}
    raise KeyError(name)


class Handler(http.server.BaseHTTPRequestHandler):
    server_version = 'Jellydroid'
    protocol_version = 'HTTP/1.1'

    def log_message(self, *a):
        pass

    def reply(self, code, body, mime='application/json; charset=utf-8'):
        b = body if isinstance(body, bytes) else json.dumps(body, ensure_ascii=False).encode('utf-8')
        self.send_response(code)
        self.send_header('Content-Type', mime)
        self.send_header('Content-Length', str(len(b)))
        self.send_header('Cache-Control', 'no-store')
        self.send_header('X-Content-Type-Options', 'nosniff')
        self.end_headers()
        self.wfile.write(b)

    def do_GET(self):
        global LAST_SEEN
        LAST_SEEN = time.time()
        u = urllib.parse.urlsplit(self.path)
        if u.path == '/cb':
            q = urllib.parse.parse_qs(u.query)
            st, code = (q.get('state') or [''])[0], (q.get('code') or [''])[0]
            if st and code:
                HA_CODES[st] = code
            t = 'Fertig. Du kannst dieses Fenster schließen und zum Installer zurückkehren.' if st and code else 'Jellydroid'
            return self.reply(200, f"<!doctype html><meta charset=utf-8><body style='font-family:sans-serif;padding:30px'>{t}</body>".encode(), MIME['.html'])
        p = '/index.html' if u.path == '/' else u.path
        f = os.path.normpath(os.path.join(UI, p.lstrip('/')))
        if not f.startswith(UI + os.sep) or not os.path.isfile(f):
            return self.reply(404, {'error': 'not found'})
        self.reply(200, open(f, 'rb').read(), MIME.get(os.path.splitext(f)[1], 'application/octet-stream'))

    def do_POST(self):
        global LAST_SEEN, BYE, ACTIVE
        LAST_SEEN = time.time()
        u = urllib.parse.urlsplit(self.path)
        n = int(self.headers.get('Content-Length') or 0)
        raw = self.rfile.read(n) if n else b''
        name = u.path[len('/api/'):] if u.path.startswith('/api/') else ''
        if name == 'bye':
            if urllib.parse.parse_qs(u.query).get('t', [''])[0] == TOKEN:
                BYE = time.time()
            return self.reply(200, {})
        if self.headers.get('X-Jd-Token') != TOKEN:
            return self.reply(403, {'error': 'no access'})
        BYE = 0.0
        with ACTIVE_LOCK:
            ACTIVE += 1
        try:
            if name == 'upload':   # raw body: profile picture or font file
                n = '/'.join(re.sub(r'[^A-Za-z0-9._-]', '_', x) for x in urllib.parse.parse_qs(u.query).get('name', ['file'])[0].split('/') if x not in ('', '.', '..'))
                p = resolve_path('@custom/' + n)
                os.makedirs(os.path.dirname(p), exist_ok=True)
                with open(p, 'wb') as fh:
                    fh.write(raw)
                return self.reply(200, {'path': '@custom/' + n})
            q = json.loads(raw.decode('utf-8') or '{}')
            self.reply(200, api(name, q))
        except KeyError:
            self.reply(404, {'error': 'Unknown: ' + name})
        except Exception as e:
            self.reply(500, {'error': str(e)})
        finally:
            with ACTIVE_LOCK:
                ACTIVE -= 1
            LAST_SEEN = time.time()


class Server(socketserver.ThreadingMixIn, http.server.HTTPServer):
    daemon_threads = True


def open_window(url):
    profile = os.path.join(os.path.expanduser('~'), '.cache', 'jellydroid-installer-window')
    for b in ('chromium', 'chromium-browser', 'google-chrome', 'google-chrome-stable', 'microsoft-edge', 'microsoft-edge-stable', 'brave-browser'):
        exe = shutil.which(b)
        if exe:
            subprocess.Popen([exe, f'--app={url}', '--window-size=1040,760', f'--user-data-dir={profile}', '--no-first-run', '--no-default-browser-check'],
                             stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
            return
    open_target(url)


def main():
    srv = Server(('127.0.0.1', 0), Handler)
    url = f'http://127.0.0.1:{srv.server_address[1]}/?t={TOKEN}'
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    print('Jellydroid Installer läuft. Das Fenster öffnet sich gleich.')
    print('Falls nicht, diese Adresse im Browser öffnen:', url)
    print('Beenden: Fenster schließen oder hier Strg+C.')
    if '--no-window' not in sys.argv:
        open_window(url)
    try:
        while True:
            time.sleep(1)
            now = time.time()
            # Window closed: no sign of life any more (the page checks in every 15 s)
            if ACTIVE == 0 and ((BYE and now - BYE > 5) or now - LAST_SEEN > 300):
                break
    except KeyboardInterrupt:
        pass
    srv.shutdown()
    shutil.rmtree(TEMP, ignore_errors=True)
    print('Installer beendet.')


if __name__ == '__main__':
    main()

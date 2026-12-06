#!/usr/bin/env python3
"""Jellydroid Installer (Linux)

Kleiner Server für die Installer-Oberfläche (oberflaeche/). Öffnet sie in einem App-Fenster
(Chromium, Chrome, Edge oder Brave mit --app, sonst im Standardbrowser).
Start: bash installer-linux.sh   (oder: python3 installer-linux.py)

Der Server kann nur einfache Dinge: adb ausführen, Dateien in seinen Ordnern lesen und schreiben,
im Heimnetz nach offenen Ports suchen und HTTP-Anfragen weiterreichen. Die Logik steht in
oberflaeche/app.js und ist für Windows und Linux dieselbe. Nur 127.0.0.1, jede Anfrage braucht
das zufällige Token aus der Adresse des Fensters.
"""
import concurrent.futures, http.server, io, json, os, re, secrets, shutil, socket, socketserver
import ssl, stat, subprocess, sys, tempfile, threading, time, urllib.error, urllib.parse, urllib.request, webbrowser, zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))
DATEN = os.path.join(ROOT, 'daten')
UI = os.path.join(ROOT, 'oberflaeche')
SICHER = os.path.join(ROOT, 'sicherungen')
EIGENE = os.path.join(ROOT, 'eigene-dateien')
TEMP = tempfile.mkdtemp(prefix='jellydroid-')
EINST = os.path.join(ROOT, 'installer-einstellungen.json')
LOGF = os.path.join(ROOT, 'installer-protokoll.txt')
TOKEN = secrets.token_urlsafe(24)
os.makedirs(SICHER, exist_ok=True)

ADB = None
HA_CODES = {}
LETZTE = time.time()
BYE = 0.0
AKTIV = 0
AKTIV_LOCK = threading.Lock()
MIME = {'.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8', '.woff2': 'font/woff2'}


def read_tsv(name, cols):
    rows = []
    f = os.path.join(DATEN, name)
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
    """Jellydroid-V<Version>.apk neben dem Installer oder in ../launcher/ausgabe; die höchste Version gewinnt."""
    best = None
    for d in (ROOT, os.path.join(ROOT, '..', 'launcher', 'ausgabe')):
        if not os.path.isdir(d):
            continue
        for n in os.listdir(d):
            m = re.match(r'^Jellydroid-V(\d+(?:\.\d+){0,3})\.apk$', n)
            if m and (not best or ver_key(m.group(1)) > ver_key(best[1])):
                best = (os.path.abspath(os.path.join(d, n)), m.group(1))
    if best:
        return {'pfad': best[0], 'datei': os.path.basename(best[0]), 'version': best[1]}
    lp = os.path.join(ROOT, 'launcher.apk')
    if os.path.exists(lp):
        return {'pfad': lp, 'datei': 'launcher.apk', 'version': '?'}
    return None


APK = find_apk()


def pfad(p):
    """@sicher/…, @eigene/…, @temp/… und @apk auf echte Pfade abbilden."""
    if p == '@apk':
        if not APK:
            raise ValueError('Keine Jellydroid-APK gefunden')
        return APK['pfad']
    m = re.match(r'^@(sicher|eigene|temp)(?:/(.*))?$', p)
    if not m:
        return p
    rest = m.group(2) or ''
    if '..' in rest.split('/'):
        raise ValueError('Ungültiger Pfad')
    base = {'sicher': SICHER, 'eigene': EIGENE, 'temp': TEMP}[m.group(1)]
    return os.path.join(base, *[x for x in rest.split('/') if x])


# ------------------------------------------------------------------ adb

def find_adb():
    for k in (os.path.join(ROOT, 'platform-tools', 'adb'), os.path.join(ROOT, '..', 'platform-tools', 'adb')):
        if os.path.isfile(k):
            return os.path.abspath(k)
    return shutil.which('adb')


def adb_bereit():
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
    if not ADB and not adb_bereit()['ok']:
        raise ValueError('adb fehlt')
    a = [pfad(x) if isinstance(x, str) and x.startswith('@') else str(x) for x in args]
    try:
        r = subprocess.run([ADB] + a, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=900)
        return r.stdout.decode('utf-8', 'replace').replace('\r', '').strip()
    except subprocess.TimeoutExpired:
        return 'Zeitüberschreitung'


# ------------------------------------------------------------------ Netz

def lokale_praefixe():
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
    """Alle Geräte im eigenen /24 mit offenem TCP-Port."""
    def probe(ip):
        try:
            with socket.create_connection((ip, port), timeout=1.2):
                return ip
        except Exception:
            return None
    ips = [f'{p}.{i}' for p in lokale_praefixe() for i in range(1, 255)]
    with concurrent.futures.ThreadPoolExecutor(max_workers=128) as ex:
        return [x for x in ex.map(probe, ips) if x]


def ha_suche():
    ips = scan(8123)
    if not ips:
        try:
            ips = [a[4][0] for a in socket.getaddrinfo('homeassistant.local', 8123, socket.AF_INET)]
        except Exception:
            ips = []
    treffer = []
    for ip in dict.fromkeys(ips):
        for s in ('http', 'https'):
            u = f'{s}://{ip}:8123'
            r = do_http({'url': u + '/manifest.json', 'timeout': 4})
            if r['status'] == 200 and 'Home Assistant' in r['body']:
                treffer.append(u)
                break
    return treffer


class _NoRedirect(urllib.request.HTTPRedirectHandler):
    pass


def do_http(q):
    url = q.get('url') or ''
    if not re.match(r'^https?://', url, re.I):
        return {'status': 0, 'fehler': 'Ungültige Adresse'}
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
        return {'status': 0, 'fehler': str(getattr(e, 'reason', e))}
    for sc in hdrs.get_all('Set-Cookie') or []:
        m = re.match(r'\s*([^=;\s]+)=([^;]*)', sc)
        if m:
            cookies[m.group(1)] = m.group(2)
    return {'status': status, 'body': raw.decode('utf-8', 'replace'), 'cookies': cookies}


def oeffnen(ziel):
    for cmd in (['xdg-open', ziel], ['gio', 'open', ziel]):
        if shutil.which(cmd[0]):
            subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
            return
    webbrowser.open(ziel)


# ------------------------------------------------------------------ API

def sicherungen():
    out = []
    for n in sorted(os.listdir(SICHER), reverse=True):
        d = os.path.join(SICHER, n)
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
                apks.append({'paket': pk, 'dateien': fs})
        out.append({'name': n, 'geraet': g, 'apks': bool(apks), 'apkListe': apks})
    return out


def merk_laden():
    try:
        return json.load(open(EINST, encoding='utf-8-sig'))
    except Exception:
        return {}


def api(name, q):
    if name == 'start':
        return {'apk': {k: APK[k] for k in ('datei', 'version')} if APK else None,
                'katalog': read_tsv('apps.tsv', ['paket', 'name', 'gruppe', 'empfohlen', 'info']),
                'dienste': read_tsv('dienste.tsv', ['key', 'name', 'pakete', 'direkt']),
                'jfApps': read_tsv('jellyfin-apps.tsv', ['paket', 'name', 'direkt']),
                'funktionen': read_tsv('funktionen.tsv', ['key', 'ab', 'name', 'seite']),
                'sicherDir': SICHER, 'merk': merk_laden(), 'os': 'linux'}
    if name == 'adb-bereit':
        return adb_bereit()
    if name == 'adb':
        return {'out': run_adb(q.get('args') or [])}
    if name == 'scan':
        return {'ips': scan(int(q.get('port') or 5555))}
    if name == 'ha-suche':
        return {'treffer': ha_suche()}
    if name == 'http':
        return do_http(q)
    if name == 'datei-schreiben':
        p = pfad(q['pfad'])
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'w', encoding='utf-8', newline='\n') as fh:
            fh.write(q.get('text') or '')
        return {}
    if name == 'datei-lesen':
        p = pfad(q['pfad'])
        return {'text': open(p, encoding='utf-8-sig').read() if os.path.isfile(p) else None}
    if name == 'mkdir':
        os.makedirs(pfad(q['pfad']), exist_ok=True)
        return {}
    if name == 'loeschen':
        p = pfad(q['pfad'])
        if os.path.isfile(p):
            os.remove(p)
        return {}
    if name == 'sicherungen':
        return {'liste': sicherungen()}
    if name == 'merk':
        m = q.get('merk') or {}
        for k in ('jellyfinUrl', 'seerrUrl', 'haUrl'):   # Server-Adressen werden nie gemerkt
            m.pop(k, None)
        json.dump(m, open(EINST, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
        return {}
    if name == 'log':
        with open(LOGF, 'a', encoding='utf-8') as fh:
            fh.write(time.strftime('%Y-%m-%d %H:%M:%S') + '  ' + str(q.get('zeile') or '') + '\n')
        return {}
    if name == 'oeffnen':
        oeffnen(pfad(q.get('pfad') or '@sicher'))
        return {}
    if name == 'browser':
        u = q.get('url') or ''
        if re.match(r'^https?://', u, re.I):
            oeffnen(u)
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

    def antwort(self, code, body, typ='application/json; charset=utf-8'):
        b = body if isinstance(body, bytes) else json.dumps(body, ensure_ascii=False).encode('utf-8')
        self.send_response(code)
        self.send_header('Content-Type', typ)
        self.send_header('Content-Length', str(len(b)))
        self.send_header('Cache-Control', 'no-store')
        self.send_header('X-Content-Type-Options', 'nosniff')
        self.end_headers()
        self.wfile.write(b)

    def do_GET(self):
        global LETZTE
        LETZTE = time.time()
        u = urllib.parse.urlsplit(self.path)
        if u.path == '/cb':
            q = urllib.parse.parse_qs(u.query)
            st, code = (q.get('state') or [''])[0], (q.get('code') or [''])[0]
            if st and code:
                HA_CODES[st] = code
            t = 'Fertig. Du kannst dieses Fenster schließen und zum Installer zurückkehren.' if st and code else 'Jellydroid'
            return self.antwort(200, f"<!doctype html><meta charset=utf-8><body style='font-family:sans-serif;padding:30px'>{t}</body>".encode(), MIME['.html'])
        p = '/index.html' if u.path == '/' else u.path
        f = os.path.normpath(os.path.join(UI, p.lstrip('/')))
        if not f.startswith(UI + os.sep) or not os.path.isfile(f):
            return self.antwort(404, {'fehler': 'nicht gefunden'})
        self.antwort(200, open(f, 'rb').read(), MIME.get(os.path.splitext(f)[1], 'application/octet-stream'))

    def do_POST(self):
        global LETZTE, BYE, AKTIV
        LETZTE = time.time()
        u = urllib.parse.urlsplit(self.path)
        n = int(self.headers.get('Content-Length') or 0)
        raw = self.rfile.read(n) if n else b''
        name = u.path[len('/api/'):] if u.path.startswith('/api/') else ''
        if name == 'bye':
            if urllib.parse.parse_qs(u.query).get('t', [''])[0] == TOKEN:
                BYE = time.time()
            return self.antwort(200, {})
        if self.headers.get('X-Jd-Token') != TOKEN:
            return self.antwort(403, {'fehler': 'Kein Zugriff'})
        BYE = 0.0
        with AKTIV_LOCK:
            AKTIV += 1
        try:
            if name == 'upload':   # roher Body: Profilbild oder Schriftdatei
                n = '/'.join(re.sub(r'[^A-Za-z0-9._-]', '_', x) for x in urllib.parse.parse_qs(u.query).get('name', ['datei'])[0].split('/') if x not in ('', '.', '..'))
                p = pfad('@eigene/' + n)
                os.makedirs(os.path.dirname(p), exist_ok=True)
                with open(p, 'wb') as fh:
                    fh.write(raw)
                return self.antwort(200, {'pfad': '@eigene/' + n})
            q = json.loads(raw.decode('utf-8') or '{}')
            self.antwort(200, api(name, q))
        except KeyError:
            self.antwort(404, {'fehler': 'Unbekannt: ' + name})
        except Exception as e:
            self.antwort(500, {'fehler': str(e)})
        finally:
            with AKTIV_LOCK:
                AKTIV -= 1
            LETZTE = time.time()


class Server(socketserver.ThreadingMixIn, http.server.HTTPServer):
    daemon_threads = True


def fenster(url):
    profil = os.path.join(os.path.expanduser('~'), '.cache', 'jellydroid-installer-fenster')
    for b in ('chromium', 'chromium-browser', 'google-chrome', 'google-chrome-stable', 'microsoft-edge', 'microsoft-edge-stable', 'brave-browser'):
        exe = shutil.which(b)
        if exe:
            subprocess.Popen([exe, f'--app={url}', '--window-size=1040,760', f'--user-data-dir={profil}', '--no-first-run', '--no-default-browser-check'],
                             stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
            return
    oeffnen(url)


def main():
    srv = Server(('127.0.0.1', 0), Handler)
    url = f'http://127.0.0.1:{srv.server_address[1]}/?t={TOKEN}'
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    print('Jellydroid Installer läuft. Das Fenster öffnet sich gleich.')
    print('Falls nicht, diese Adresse im Browser öffnen:', url)
    print('Beenden: Fenster schließen oder hier Strg+C.')
    if '--kein-fenster' not in sys.argv:
        fenster(url)
    try:
        while True:
            time.sleep(1)
            jetzt = time.time()
            # Fenster zu: kein Lebenszeichen mehr (Seite meldet sich alle 15 s)
            if AKTIV == 0 and ((BYE and jetzt - BYE > 5) or jetzt - LETZTE > 300):
                break
    except KeyboardInterrupt:
        pass
    srv.shutdown()
    shutil.rmtree(TEMP, ignore_errors=True)
    print('Installer beendet.')


if __name__ == '__main__':
    main()

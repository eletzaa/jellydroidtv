'use strict';
/* ======================================================================
   Jellydroid Installer – Oberfläche und Ablauf.
   Läuft im App-Fenster (Edge/Chrome) und spricht mit dem kleinen Server
   (Windows: installer-windows.ps1, Linux: installer-linux.py) über /api/*.
   Der Server kann nur einfache Dinge: adb ausführen, Dateien in seinen Ordnern
   lesen/schreiben, Port-Suche und HTTP-Anfragen weiterreichen. Die ganze Logik
   (Sicherung, Apps entfernen, Launcher, setup.json, Update, Wiederherstellen)
   steht hier, einmal für beide Systeme.
   Pfade mit @sicher, @eigene, @temp und @apk löst der Server auf.
   Am Fernseher passiert erst etwas, wenn auf der letzten Seite „Jetzt ausführen“ gedrückt wird.
   ====================================================================== */

const TOKEN = new URLSearchParams(location.search).get('t') || '';
const LAUNCHER_PKG = 'de.jellydroid.launcher';
const A11Y = 'de.jellydroid.launcher/de.jellydroid.launcher.HomeButtonService';
const SETUP_PFAD = '/sdcard/Android/data/de.jellydroid.launcher/files';
const ALT_PKG = 'de.elias.launcher';
const ALT_A11Y = 'de.elias.launcher/de.elias.launcher.HomeButtonService';
const NAV_KEYS = [3, 4, 19, 20, 21, 22, 23, 66, 160];
const ORTE = ['Deutschland', 'Österreich', 'Schweiz', 'Niederlande', 'Belgien', 'Luxemburg', 'Frankreich', 'Italien', 'Spanien', 'Portugal',
  'Vereinigtes Königreich', 'Irland', 'Dänemark', 'Schweden', 'Norwegen', 'Finnland', 'Polen', 'Tschechien', 'Ungarn', 'Kroatien',
  'Griechenland', 'Türkei', 'USA', 'Kanada'];
const GRUPPEN = { werbung: 'Werbung und Telemetrie', philips: 'Philips-Extras', google: 'Google-Extras', freeview: 'Freeview', geschuetzt: 'Gesperrt' };
// Grundbestandteile, die auch unter „Weitere Pakete“ nie auftauchen
const SYSTEM_PRAEFIXE = ['android', 'com.android.', 'com.google.android.gms', 'com.google.android.gsf', 'com.google.android.ext.',
  'com.google.android.overlay.', 'com.google.android.modulemetadata', 'com.google.android.permissioncontroller',
  'com.google.android.packageinstaller', 'com.mediatek.', 'org.droidtv.ui.', 'org.droidtv.tv.', 'org.droidtv.common.'];

const STEPS = { vorbereitung: 'Fernseher vorbereiten', verbindung: 'Verbinden', sicherung: 'Sicherung', bloatware: 'Apps entfernen', launcher: 'Fernseher und Launcher', homeassistant: 'Home Assistant', update: 'Update', sidebar: 'Sidebar', wiederherstellen: 'Wiederherstellen', ausfuehren: 'Ausführen', app: 'Jellydroid App' };
// Vor dem Hauptmenü: Vorbereitung (überspringbar) und Verbinden. Die Unterpunkte verbinden nicht mehr selbst.
const PRE = ['vorbereitung', 'verbindung'];
const MODES = [
  ['voll', 'Geführte Einrichtung', ['launcher', 'homeassistant', 'sidebar', 'bloatware', 'sicherung', 'ausfuehren', 'app']],
  ['update', 'Launcher aktualisieren', ['update', 'ausfuehren', 'app']],
  ['sicherung', 'Sicherung erstellen', ['sicherung', 'ausfuehren']],
  ['restore', 'Wiederherstellen', ['wiederherstellen', 'ausfuehren']],
];
// Seiten, die eine Funktion aus daten/funktionen.tsv beim Update einrichten können
const SEITEN = ['launcher', 'homeassistant', 'sidebar'];
const APP_REPO = 'https://github.com/eletzaa/jellydroid-app';
// Abspielen: immer der eigene Player (config.jellyfin_app)
const PLAYER = 'jellydroid';
// Sidebar-Kacheln (ab V1.20): Reihenfolge und Größe (Reihen x Spalten im 4er-Raster), wie SidebarTiles.kt
const SB_NAMEN = { ha: 'Home Assistant', src: 'Quelle', net: 'WLAN', audio: 'Audioausgang', air: 'AirPlay' };
const SB_GROESSEN = ['off', '1x2', '2x2', '2x4'];
const SB_STANDARD = { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' };
const sbFormat = () => IN.sbOrder.map(id => id + ':' + IN.sbSize[id]).join(',');
function sbParse(t) {
  const order = [], size = {};
  String(t || '').split(',').forEach(x => { const [id, z] = x.split(':').map(v => (v || '').trim()); if (SB_NAMEN[id] && !order.includes(id)) { order.push(id); size[id] = SB_GROESSEN.includes(z) ? z : SB_STANDARD[id]; } });
  Object.keys(SB_NAMEN).forEach(id => { if (!order.includes(id)) { order.push(id); size[id] = SB_STANDARD[id]; } });
  return { order, size };
}

/* ---------- Daten vom Server, Zustand ---------- */
let D = { apk: null, katalog: [], dienste: [], jfApps: [], funktionen: [], sicherDir: '', merk: {} };
const M = () => D.merk;   // gemerkte Eingaben (ohne Passwörter, Tokens und Server-Adressen)
const S = {               // Fernseher und Anmeldungen
  geraet: '', verbunden: false, hersteller: '', modell: '', android: '', pakete: [], deaktiviert: [], launcherDa: false, altLauncherDa: false, instVer: null,
  jfToken: '', jfUser: '', jfUserName: '', jfDevice: '', jfServerId: '',
  seerrCookie: '', seerrUserId: -1, seerrName: '',
  haUrl: '', haClient: '', haRefresh: '', haToken: '', haAccess: '', haTv: [], haBell: [''], haDoor: [''], haRc: [''], haPw: [''], haIn: [''], players: [], haReg: {}, haKlasse: {}, pwId: '', haSt: {},
  sbKey: null, sbName: '', konfiguriert: [], updWahl: [], sicherOrdner: '', sicherungen: [],
};
const IN = {
  light: false, mode: 'pre', flow: PRE.slice(), pos: 0, done: false, running: false, log: [], busy: '', hint: '', ask: '', dd: '', ddq: '', ok: false,
  prep: [false, false, false, false],
  ip: '', found: [], pair: false, pairHost: '', pairCode: '', conn: 'idle', connMsg: '',
  apps: null, expert: false, risk: false,
  launcher: true, homeKey: true, tvName: '', theme: 0, place: 0,
  airplay: true, kopplung: null, kopplungFehler: '',
  sbLearn: '', sbOk: false, sbOrder: Object.keys(SB_STANDARD), sbSize: { ...SB_STANDARD },
  jfUrl: '', jfMsg: '', jfKind: '', jfCode: '', jfLogin: 0, jfName: '', jfPw: '', qcRun: false, qcNew: false,
  seerrUrl: '', seerrMode: 0, seerrUser: '', seerrPw: '', seerrMsg: '', seerrKind: '',
  ha: true, haUrl: '', haFound: [], haScanned: false, haMsg: '', haKind: '', haOk: false, haTv: 0, haBell: true, haBellEnt: 0, haDoor: 0, haRc: 0, haPw: 0, haIn: 0, maUse: false, rcAuto: false,
  upd: null, updFeat: [], backup: 0, rApps: true, rSet: true, rHome: false, rDel: false, rApk: false,
  note: '', noteKind: '',
};

/* ---------- Server ---------- */
async function api(pfad, body) {
  const r = await fetch('/api/' + pfad, { method: 'POST', headers: { 'Content-Type': 'application/json', 'X-Jd-Token': TOKEN }, body: JSON.stringify(body || {}) });
  // Windows PowerShell 5.1 schreibt Listen manchmal als {"value":[…],"Count":n}: wieder zur Liste machen
  let j = {}; try { j = JSON.parse(await r.text(), (k, v) => v && typeof v === 'object' && !Array.isArray(v) && Array.isArray(v.value) && 'Count' in v && Object.keys(v).length === 2 ? v.value : v); } catch { }
  if (!r.ok) throw new Error(j.fehler || ('Server: ' + r.status));
  return j;
}
const sleep = ms => new Promise(r => setTimeout(r, ms));
const adb = async (...a) => (await api('adb', { args: a })).out || '';
const sh = cmd => adb('-s', S.geraet, 'shell', cmd);
async function liste(opt) {
  return (await sh('pm list packages ' + opt)).split('\n').map(x => x.trim()).filter(x => x.startsWith('package:')).map(x => x.slice(8));
}
const schreiben = (pfad, text) => api('datei-schreiben', { pfad, text });
const lesen = async pfad => (await api('datei-lesen', { pfad })).text;
const zeilen = t => (t || '').split(/\r?\n/).map(x => x.trim()).filter(Boolean);
function vcmp(a, b) {
  const x = String(a).split('.').map(Number), y = String(b).split('.').map(Number);
  for (let i = 0; i < Math.max(x.length, y.length); i++) { const d = (x[i] || 0) - (y[i] || 0); if (d) return d < 0 ? -1 : 1; }
  return 0;
}
const saveMerk = () => api('merk', { merk: D.merk }).catch(() => { });
async function http(url, opt = {}) {
  const r = await api('http', { url, method: opt.method || 'GET', headers: opt.headers || {}, body: opt.body == null ? null : opt.body, timeout: opt.timeout || 15 });
  if (r.status === 0) throw new Error(r.fehler || 'nicht erreichbar');
  r.json = () => { try { return JSON.parse(r.body); } catch { return null; } };
  return r;
}
const normUrl = (u, def = 'https') => { u = (u || '').trim().replace(/\/+$/, ''); if (u && !/^https?:\/\//i.test(u)) u = def + '://' + u; return u; };

/* ---------- Symbole und Bausteine (wie Werkstatt) ---------- */
const P = {
  back: '<path d="M14.5 6.5L9 12L14.5 17.5" stroke-width="3.4"/>',
  chevR: '<path d="M9.5 6.5L15 12L9.5 17.5" stroke-width="3.4"/>',
  plus: '<path d="M12 6V18M6 12H18" stroke-width="2.6"/>',
  close: '<path d="M6.5 6.5L17.5 17.5M17.5 6.5L6.5 17.5" stroke-width="2.4"/>',
  chevD: '<path d="M6.5 9.5L12 15L17.5 9.5" stroke-width="3.4"/>',
  sidebar: '<rect x="3" y="4" width="18" height="16" rx="3" stroke-width="1.9"/><path d="M14.5 4V20" stroke-width="1.9"/>',
  pause: '<path d="M8.5 5.5V18.5M15.5 5.5V18.5" stroke-width="3.4"/>',
  prev: '<path d="M17.5 6L9.5 12L17.5 18Z" fill="currentColor" stroke-width="1.6"/><path d="M6 6V18" stroke-width="2.4"/>',
  next: '<path d="M6.5 6L14.5 12L6.5 18Z" fill="currentColor" stroke-width="1.6"/><path d="M18 6V18" stroke-width="2.6"/>',
  play: '<path d="M8 5.2V18.8L19 12Z" fill="currentColor" stroke-width="1.6"/>',
  reset: '<path d="M4.5 12A7.5 7.5 0 1 0 7 6.4" stroke-width="2.2"/><path d="M6.5 2.8V6.8H10.5" stroke-width="2.2"/>',
  house: '<path d="M3 11L12 3.5L21 11M5.5 9.5V20H18.5V9.5M10 20V14H14V20" stroke-width="1.9"/>',
  source: '<rect x="1.92" y="3.36" width="20.16" height="13.44" rx="2.16" stroke-width="2.16"/><path d="M12 16.8V20.64M7.68 21.12H16.32M10.56 7.68L13.92 10.08L10.56 12.48" stroke-width="2.16"/>',
  airplay: '<path d="M6 17H4L3 16V5L4 4H20L21 5V16L20 17H18M12 14L17 20H7Z" stroke-width="1.8"/>',
  speaker: '<path d="M4 9.5H7.5L12.5 5.5V18.5L7.5 14.5H4Z" stroke-width="1.9"/><path d="M16 9C17.2 10.6 17.2 13.4 16 15M18.8 6.5C21.2 9.6 21.2 14.4 18.8 17.5" stroke-width="1.9"/>',
  check: '<path d="M6 12.5L10 16.5L18 8" stroke-width="2.6"/>',
  trash: '<path d="M4 7H20M9.5 7V4.5H14.5V7M6.5 7L7.5 20H16.5L17.5 7M10.2 11V16M13.8 11V16" stroke-width="2"/>',
  info: '<circle cx="12" cy="12" r="9" stroke-width="2"/><path d="M12 11V16.5" stroke-width="2.4"/><circle cx="12" cy="7.6" r="1.3" fill="currentColor" stroke="none"/>',
  install: '<path d="M12 3.5V14.5M7.5 10L12 14.5L16.5 10" stroke-width="2.4"/><path d="M4.5 15.5V19.5H19.5V15.5" stroke-width="2.4"/>',
  party: '<path d="M4 20.5L9 6L18.5 15.5Z" stroke-width="2"/><path d="M6.4 13.5L11.5 18.6M7.9 9.3L15 16.3" stroke-width="1.6"/><path d="M14 4.5V2.5M18.5 9H20.5M17 6L18.5 4.5" stroke-width="2"/><circle cx="20" cy="13.5" r="1" fill="currentColor" stroke="none"/><circle cx="11" cy="2.8" r="1" fill="currentColor" stroke="none"/>',
  search: '<circle cx="10.8" cy="10.8" r="7.2" stroke-width="2.64"/><path d="M16.08 16.08L21.12 21.12" stroke-width="2.64"/>',
  wifi: '<path d="M8.8 15.8A4.5 4.5 0 0 1 15.2 15.8M5.6 12.6A9 9 0 0 1 18.4 12.6M2.5 9.5A13.5 13.5 0 0 1 21.5 9.5" stroke-width="1.9"/><circle cx="12" cy="19" r="1.3" fill="currentColor" stroke="none"/>',
};
const ic = (n, s, extra = '') => `<svg class="i" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"${extra}>${P[n]}</svg>`;
const ie = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const iRow = (act, l, right, cls = '') => `<div class="crow ${cls}"${act ? ` data-a="${act}" tabindex="0"` : ''}><span class="l">${l}</span>${right}</div>`;
const iVal = (on, a, b, w = 56) => `<span class="rv${on ? ' on' : ''}" style="min-width:${w}px">${on ? a : b}</span>`;
const iSw = (act, l, on, cls = '') => iRow(act, ie(l), iVal(on, 'An', 'Aus'), cls);
const iInfo = (l, v) => iRow('', ie(l), `<span class="v">${ie(v)}</span>`);
const iStep = (act, l, v) => iRow(act, ie(l), `<span class="rv stp" style="min-width:150px;max-width:360px"><i class="ia" data-a="${act}:-1">${ic('back', 12)}</i><span class="sv" style="overflow:hidden;text-overflow:ellipsis">${ie(v)}</span><i class="ia" data-a="${act}:1">${ic('chevR', 12)}</i></span>`);
const iBtn = (act, t, p, extra = '') => `<div class="pill${p ? ' p' : ''}${extra}" data-a="${act}" tabindex="0">${t}</div>`;
const iChips = (act, items, sel) => `<div class="cbox"><div class="r" style="flex-wrap:wrap">${items.map((t, i) => `<div class="choice${i === sel ? ' sel' : ''}" data-a="${act}:${i}" tabindex="0">${ie(t)}</div>`).join('')}</div></div>`;
const iField = (id, lab, val, ph = '', type = 'text', btn = '', ro = false, inner = '') => `<div class="ifl"><div class="tlab">${ie(lab)}</div><div class="ifr"><div class="tin" style="margin:0;flex:1"><input id="${id}" type="${type}" value="${ie(val)}" placeholder="${ie(ph)}" autocomplete="off" spellcheck="false"${ro ? ' readonly tabindex="-1"' : ''}>${inner}</div>${btn}</div></div>`;
const iNote = (t, kind = '') => t ? `<div class="inote ${kind}">${ie(t)}</div>` : '';
const iSec = t => `<div class="sec">${ie(t)}</div>`;
// Häkchen-Kreis (Bestätigung statt An/Aus), Aufklapp-Pfeil im Kreis, Mülleimer-Knopf (markiert = wird entfernt)
const iChk = (act, l, on, cls = '') => iRow(act, l, `<span class="ichk${on ? ' on' : ''}">${ic('check', 15)}</span>`, 'ichkrow ' + cls);
const iMore = (act, l, open) => iRow(act, ie(l), `<span class="nav imore${open ? ' up' : ''}">${ic('chevD', 15)}</span>`);
const iTrash = on => `<span class="itrash${on ? ' on' : ''}" title="${on ? 'Wird entfernt' : 'Entfernen'}">${ic('trash', 17)}</span>`;
// Aufklappliste (Home-Assistant-Entitäten): key = Feld in IN, list = Einträge, leer = Text für ''
// i-Symbol mit Erklärung beim Darüberfahren bzw. Fokus
const iTip = t => `<span class="itip" data-a="tip" data-tip="${ie(t)}" tabindex="0" aria-label="${ie(t)}">${ic('info', 16)}</span>`;
function iDrop(key, l, list, leer, tip) {
  const v = IN[key], open = IN.dd === key, t = x => x ? x : leer;
  return `<div class="idd${open ? ' open' : ''}">${iRow('dd:' + key, `<span class="ilt">${ie(l)}${tip ? iTip(tip) : ''}</span>`, `<span class="iddv"><span class="iddt">${ie(t(list[v]))}</span><i>${ic('chevD', 12)}</i></span>`)}
    ${open ? `<div class="iddl"><div class="idds" hidden>${ic('search', 15)}<input id="iDdq" type="text" placeholder="Suchen" aria-label="Suchen" autocomplete="off" spellcheck="false"><span class="sclr" title="Leeren" hidden>${ic('close', 11)}</span></div><div class="iddb">${list.map((x, i) => `<div class="iddo${i === v ? ' sel' : ''}" data-a="ddSel:${key}:${i}" tabindex="0">${ie(t(x))}${i === v ? ic('check', 14) : ''}</div>`).join('')}<div class="iddn" hidden>Keine Treffer</div></div></div>` : ''}</div>`;
}
// Aufklappliste offen: Suche einblenden, sobald nicht alle Einträge hineinpassen
function ddBind(l) {
  const box = l.querySelector('.iddb'), zeile = l.querySelector('.idds'), q = zeile.querySelector('input'), x = zeile.querySelector('.sclr');
  const norm = t => t.toLowerCase().replace(/ä/g, 'ae').replace(/ö/g, 'oe').replace(/ü/g, 'ue').replace(/ß/g, 'ss').replace(/[_.\s-]+/g, ' ').trim();
  const sel = box.querySelector('.sel');
  if (sel) box.scrollTop = sel.offsetTop - box.clientHeight / 2 + sel.offsetHeight / 2;
  if (box.scrollHeight <= box.clientHeight + 1) return;
  zeile.hidden = false;
  const filter = () => {
    const w = norm(q.value).split(' ').filter(Boolean); let n = 0;
    box.querySelectorAll('.iddo').forEach(o => { const t = norm(o.textContent); o.hidden = !w.every(y => t.includes(y)); if (!o.hidden) n++; });
    box.querySelector('.iddn').hidden = n > 0; x.hidden = !q.value; box.scrollTop = 0;
  };
  if (IN.ddq) { q.value = IN.ddq; filter(); }   // Text nach einem Neuzeichnen behalten
  q.addEventListener('input', () => { IN.ddq = q.value; filter(); });
  x.addEventListener('mousedown', e => { e.preventDefault(); q.value = IN.ddq = ''; filter(); });
  // Enter nimmt den ersten Treffer, Pfeil runter geht in die Liste
  q.addEventListener('keydown', e => {
    const o = box.querySelector('.iddo:not([hidden])'); if (!o) return;
    if (e.key === 'Enter' && q.value.trim()) { e.preventDefault(); e.stopPropagation(); act(o.dataset.a); }
    if (e.key === 'ArrowDown') { e.preventDefault(); o.focus(); }
  });
  box.addEventListener('keydown', e => {
    if (e.key !== 'ArrowDown' && e.key !== 'ArrowUp') return;
    e.preventDefault();
    const a = [...box.querySelectorAll('.iddo:not([hidden])')], z = a[a.indexOf(document.activeElement) + (e.key === 'ArrowDown' ? 1 : -1)];
    if (z) z.focus(); else if (e.key === 'ArrowUp') q.focus();
  });
  q.focus({ preventScroll: true });
}
const busyBtn = (act, t, tBusy, p) => iBtn(act, IN.busy === act ? tBusy : t, p, IN.busy && IN.busy !== act ? '' : IN.busy === act ? ' busy' : '');

/* ---------- Seiten ---------- */
function katalogApps() {
  // Bekannte Pakete (Katalog, Streamingdienste, Jellyfin-Apps) stehen nie unter „Weitere Pakete“
  const im = new Set(D.katalog.map(a => a.paket).concat(D.jfApps.map(a => a.paket), D.dienste.flatMap(d => d.pakete.split(',').map(x => x.trim()))));
  const gruppen = Object.keys(GRUPPEN).map(g => [g, D.katalog.filter(a => a.gruppe === g && S.pakete.includes(a.paket))]).filter(([, l]) => l.length);
  const weitere = S.pakete.filter(pk => !im.has(pk) && !SYSTEM_PRAEFIXE.some(pre => pk === pre || pk.startsWith(pre))).sort();
  return { gruppen, weitere };
}
const auswahl = () => Object.keys(IN.apps || {}).filter(pk => IN.apps[pk] && !D.katalog.some(a => a.paket === pk && a.gruppe === 'geschuetzt'));

// Einrichtung: alles. Aktualisieren: nur die gewählten Funktionen aus daten/funktionen.tsv
const mitFunktion = key => IN.mode === 'voll' || S.updWahl.includes(key);
const kontenHTML = () => `${iSec('Jellyfin')}
      ${iField('iJf', 'Server-Adresse', IN.jfUrl, 'https://…', 'text', busyBtn('jfTest', 'Server prüfen', 'Prüfe …'))}
      ${iChips('jfLogin', ['Quick Connect', 'Benutzer und Passwort'], IN.jfLogin)}
      ${IN.jfLogin === 0 ? `<div class="irow">${iBtn('qc', IN.jfCode ? 'Neuen Code holen' : 'Code anzeigen', true)}</div>
      ${IN.jfCode ? `<div class="icode"><span>${ie(IN.jfCode)}</span><em>In Jellyfin unter Profil › Quick Connect eingeben</em></div>` : ''}`
        : `<div class="igrid2">${iField('iJn', 'Benutzer', IN.jfName)}${iField('iJp', 'Passwort', IN.jfPw, '', 'password', busyBtn('jfGo', 'Anmelden', 'Melde an …', true))}</div>`}
      ${iNote(IN.jfMsg, IN.jfKind)}
      ${iSec('Seerr')}${iField('iSeerr', 'Adresse', IN.seerrUrl, 'https://…')}
      ${iChips('seerrMode', ['Mit Jellyfin-Konto', 'Mit Seerr-Konto (E-Mail)'], IN.seerrMode)}
      <div class="igrid2">${iField('iSu', 'Benutzer', IN.seerrUser)}${iField('iSp', 'Passwort', IN.seerrPw, '', 'password', busyBtn('seerrGo', 'Anmelden', 'Melde an …'))}</div>${iNote(IN.seerrMsg, IN.seerrKind)}`;
// QR-Code als Zeilen aus 0 und 1, so schickt ihn der Launcher
function qrSvg(z) {
  const n = z.length + 8, d = z.map((r, y) => [...r].map((c, x) => c === '1' ? `M${x + 4} ${y + 4}h1v1h-1z` : '').join('')).join('');
  return `<svg class="qr" viewBox="0 0 ${n} ${n}" role="img" aria-label="QR-Code" shape-rendering="crispEdges"><rect width="${n}" height="${n}" fill="#fff"/><path d="${d}" fill="#000"/></svg>`;
}
function page(n) {
  switch (n) {
    case 'menue': {
      // Installiert: Aktualisieren hervorgehoben, Einrichtung heißt „erneut einrichten“. Nicht installiert: Einrichtung hervorgehoben, kein Wiederherstellen.
      const neu = D.apk ? 'neu: V' + D.apk.version : 'keine neue APK gefunden';
      const hero = S.launcherDa ? ['update', 'Launcher aktualisieren', `Jellydroid ${S.instVer ? 'V' + S.instVer + ' ' : ''}ist installiert · ${neu}`]
        : ['voll', 'Geführte Einrichtung', S.altLauncherDa ? 'Ältere Jellydroid-Version wird ersetzt' : 'Jellydroid ist noch nicht installiert'];
      const rest = S.launcherDa ? [['voll', 'Jellydroid erneut einrichten'], ['sicherung', 'Sicherung erstellen'], ['restore', 'Wiederherstellen']] : [['sicherung', 'Sicherung erstellen']];
      return `<h1 class="ih">Was möchtest du tun?</h1>
      <div class="iupd crow" data-a="mode:${hero[0]}" tabindex="0"><span class="l">${ie(hero[1])}<small>${ie(hero[2])}</small></span><span class="nav">${ic('chevR', 15)}</span></div>${iSec('Weitere Möglichkeiten')}
      <div class="icol">${rest.map(m => iRow('mode:' + m[0], ie(m[1]), `<span class="nav">${ic('chevR', 15)}</span>`)).join('')}</div>`;
    }
    case 'vorbereitung': {
      const t = ['Fernseher und PC im selben Heimnetz', 'Entwickleroptionen aktiv', 'USB- oder Netzwerk-Debugging eingeschaltet', 'IP-Adresse des Fernsehers bekannt'];
      return `<h1 class="ih">Fernseher vorbereiten</h1><div class="icol">${t.map((x, i) => iChk('prep:' + i, ie(x), IN.prep[i])).join('')}</div>`;
    }
    case 'verbindung': return `<h1 class="ih">Mit dem Fernseher verbinden</h1>
      ${iField('iIp', 'IP-Adresse und Port', IN.ip, '192.168.1.50:5555', 'text', busyBtn('scan', 'Im Netzwerk suchen', 'Suche …'))}
      ${IN.found.length > 1 ? iChips('pick', IN.found, IN.found.indexOf(IN.ip)) : ''}
      <div class="icol">${iSw('pair', 'Gerät verlangt einen Kopplungscode', IN.pair)}</div>
      ${IN.pair ? `<div class="igrid2">${iField('iPairHost', 'Kopplung: IP-Adresse und Port', IN.pairHost, '192.168.1.50:37123')}${iField('iPairCode', 'Code', IN.pairCode, '6 Ziffern', 'text', busyBtn('pairgo', 'Koppeln', 'Kopple …'))}</div>` : ''}
      <div class="irow">${busyBtn('connect', 'Verbinden', 'Verbinde …', true)}</div>
      ${iNote(IN.connMsg, IN.conn === 'ok' ? 'ok' : IN.conn === 'err' ? 'err' : '')}
      ${S.verbunden ? `<div class="idev"><b>${ie((S.hersteller + ' ' + S.modell).trim())}</b><span>Android ${ie(S.android)} · ${S.pakete.length} Apps installiert · ${S.launcherDa ? `Jellydroid ${S.instVer ? 'V' + ie(S.instVer) + ' ' : ''}installiert` : S.altLauncherDa ? 'ältere Jellydroid-Version (wird beim Einrichten ersetzt)' : 'Jellydroid nicht installiert'}</span></div>` : ''}`;
    case 'sicherung': return `<h1 class="ih">Sicherung</h1>${iSec('Gesichert wird')}
      <div class="ilist"><div>Liste aller installierten, deaktivierten und System-Apps</div><div>Play-Store-Apps als APK</div><div>Einstellungen: Privates DNS, Animationen, Bedienungshilfen</div><div>Aktiver Startbildschirm</div><div>Modell und Firmware-Stand</div></div>
      <div class="imuted">Speicherort: ${ie(D.sicherDir)}</div>`;
    case 'bloatware': {
      const { gruppen, weitere } = katalogApps();
      const zeile = (pk, l) => iRow('app:' + pk, l, iTrash(IN.apps[pk]), IN.apps[pk] ? 'marked' : '');
      const app = a => a.gruppe === 'geschuetzt'
        ? iRow('', `${ie(a.name)}<small>${ie(a.info)}</small>`, `<span class="rv" style="min-width:96px;opacity:.55">Gesperrt</span>`, 'locked')
        : zeile(a.paket, `${ie(a.name)}<small>${ie(a.info)}</small>`);
      return `<h1 class="ih">Vorinstallierte Apps entfernen</h1>${iNote('Auf eigene Gefahr: Das Entfernen kann Funktionen des Fernsehers beeinträchtigen. Über „Wiederherstellen“ kommt alles zurück.', 'warn')}
      <div class="icol">${iChk('risk', 'Hinweis gelesen, ich entferne auf eigene Gefahr', IN.risk, IN.hint ? 'need' : '')}</div>
      ${gruppen.map(([g, l]) => iSec(GRUPPEN[g]) + `<div class="icol">${l.map(app).join('')}</div>`).join('')}
      <div class="icol">${iMore('expert', 'Weitere Pakete anzeigen (Experten)', IN.expert)}
      ${IN.expert ? (weitere.length ? weitere.map(pk => zeile(pk, `${ie(pk)}<small>Keine Beschreibung bekannt</small>`)).join('') : '<div class="imuted">Keine weiteren Pakete</div>') : ''}</div>`;
    }
    case 'launcher': {
      // Beim Aktualisieren nur, was dort gewählt wurde
      const voll = IN.mode === 'voll';
      return `<h1 class="ih">Fernseher und Launcher Konfiguration</h1>
      ${mitFunktion('tvname') ? iField('iTv', 'Name des Fernsehers', IN.tvName) : ''}
      ${voll ? `${iSec('Launcher')}
      ${D.apk ? `<div class="icol">${iInfo('Version', 'Jellydroid V' + D.apk.version)}${iSw('home', 'Home-Taste auf den Launcher legen', IN.homeKey)}</div>`
        : iNote('Keine Jellydroid-APK beim Installer gefunden. Sie gehört als Jellydroid-V<Version>.apk neben den Installer.', 'err')}
      ${iSec('Design')}${iChips('theme', ['Dunkel', 'Hell', 'Dynamisch'], IN.theme)}
      ${IN.theme === 2 ? `<div class="icol">${iStep('place', 'Standort für „Dynamisch“', ORTE[IN.place])}</div>` : ''}` : ''}
      ${mitFunktion('airplay') ? `${iSec('AirPlay')}<div class="icol">${iSw('airplay', 'Bildschirm und Videos vom iPhone, iPad oder Mac', IN.airplay)}</div>` : ''}
      ${voll ? kontenHTML() : ''}`;
    }
    case 'app': {
      const k = IN.kopplung;
      return `<h1 class="ih">Jellydroid App</h1>${iSec('App laden')}
      <div class="icol">${iRow('', `Für iPhone und Android<small>${APP_REPO.slice(8)}</small>`, iBtn('repo', 'GitHub öffnen'))}</div>
      ${iSec('Mit dem Fernseher verbinden')}
      ${k && k.qr ? `<div class="iqr">${qrSvg(k.qr)}<div><div>Mit der Jellydroid App scannen</div><div class="d">Oder Code in der App eingeben</div><div class="c">${ie(k.code)}</div></div></div>`
        : IN.kopplungFehler ? iNote(IN.kopplungFehler, 'err') : '<div class="imuted">Code wird geladen …</div>'}
      ${k && k.phones.length ? `${iSec('Verbundene Handys')}<div class="icol">${k.phones.map(p => iRow('', ie(p.name), `<span class="iok"><i>${ic('check', 14)}</i></span>`)).join('')}</div>` : ''}`;
    }
    case 'sidebar': {
      // Raster wie im Bearbeiten-Modus der Sidebar, mit der Maus bedienbar (sbBind nach dem Zeichnen)
      const dl = (-(performance.now() / 1000 % 1.4)).toFixed(3);
      const tiles = IN.sbOrder.filter(id => IN.sbSize[id] !== 'off').map(id => sbTile(id, dl)).join('');
      const hid = IN.sbOrder.filter(id => IN.sbSize[id] === 'off');
      return `<h1 class="ih">Sidebar</h1><div class="isb"><div class="isbprev isbed"><div class="qgrid edit" id="isbg">${tiles}</div>
        ${hid.length ? `<div class="isbadd">${hid.map(id => iBtn('sbAdd:' + id, `<span class="pic l">${ic('plus', 14)}</span>${ie(SB_NAMEN[id])}`)).join('')}</div>` : ''}</div>
        <div><div class="isbhint">Kachel ziehen zum Verschieben, Ecke ziehen für die Größe, X blendet aus.</div>
        ${iSec('Taste')}<div class="icol">${iInfo('Sidebar öffnen mit', sbText())}</div>
        <div class="irow">${S.launcherDa ? busyBtn('sbLearn', 'Taste anlernen', 'Warte auf Taste …', true) : ''}${iBtn('sbStd', 'Standard')}</div>
        ${iNote(S.launcherDa ? IN.sbLearn : 'Anlernen geht, sobald der Launcher installiert ist. Bis dahin öffnen Menü- und Einstellungstaste die Sidebar.', IN.sbOk ? 'ok' : '')}</div></div>`;
    }
    case 'homeassistant': return `<h1 class="ih">Home Assistant</h1><div class="icol">${iRow('ha', 'Nutzen Sie Home Assistant?', iVal(IN.ha, 'Ja', 'Nein'))}</div>
      ${IN.ha ? `${iField('iHa', 'Adresse', IN.haUrl, 'http://…:8123', 'text', busyBtn('haScan', `<span class="pic l">${ic('search', 14)}</span>Netzwerksuche`, 'Suche …'))}
      ${IN.haFound.length > 1 ? iChips('haPick', IN.haFound, IN.haFound.indexOf(IN.haUrl)) : ''}
      <div class="irow" id="haLoginRow"${IN.haScanned || IN.haUrl ? '' : ' hidden'}>${busyBtn('haLogin', IN.haOk ? 'Erneut anmelden' : 'Im Browser anmelden', 'Warte auf Anmeldung …', !IN.haOk)}</div>
      ${iNote(IN.haMsg, IN.haKind)}
      ${IN.haOk ? `${iSec('Fernseher und Klingel')}<div class="icol">${S.haTv.length ? iDrop('haTv', 'Fernseher', S.haTv, 'Keiner') : iInfo('Fernseher', 'keiner gefunden')}${iSw('haBell', 'Hinweis am Fernseher, wenn es klingelt', IN.haBell)}${IN.haBell ? iDrop('haBellEnt', 'Klingel', S.haBell, 'Keine') + iDrop('haDoor', 'Türöffner', S.haDoor, 'Keiner') : ''}</div>${haReceiverHTML()}` : ''}` : ''}`;
    case 'update': {
      const u = IN.upd;
      if (!u) return `<h1 class="ih">Launcher aktualisieren</h1><div class="imuted">Lese den Stand am Fernseher …</div>`;
      return `<h1 class="ih">Launcher aktualisieren</h1><div class="icol">${iInfo('Installiert', u.inst)}${iInfo('Neu', D.apk ? 'V' + D.apk.version : 'keine APK gefunden')}</div>
      ${iNote(u.fehler, 'err')}${iNote(u.warn, 'warn')}
      ${u.feat.length ? iSec('Jetzt einrichten') + `<div class="icol">${u.feat.map((f, i) => iRow('feat:' + i, `${ie(f.name)}<small>${f.alt ? 'seit V' + ie(f.ab) + ', noch nicht eingerichtet' : 'neu ab V' + ie(f.ab)}</small>`, iVal(IN.updFeat[i], 'An', 'Aus'))).join('')}</div>` : ''}
      ${iNote(u.info)}`;
    }
    case 'wiederherstellen': {
      const L = S.sicherungen, b = L[IN.backup];
      const lDa = S.launcherDa || S.altLauncherDa;
      return `<h1 class="ih">Wiederherstellen</h1>${iSec('Sicherung')}
      ${L.length ? `<div class="icol">${L.map((x, i) => iRow('bk:' + i, `${ie(x.titel)}<small>${ie(x.info)}</small>`, iVal(IN.backup === i, 'Gewählt', 'Wählen', 84))).join('')}</div>` : `<div class="imuted">Keine Sicherung gefunden in ${ie(D.sicherDir)}</div>`}
      ${b && b.diff ? `<div class="imuted">${ie(b.diff)}</div>` : ''}
      ${iSec('Zurückholen')}<div class="icol">${L.length ? iSw('rApps', 'Entfernte und deaktivierte Apps zurückholen', IN.rApps) + iSw('rSet', 'Einstellungen zurücksetzen (Animationen)', IN.rSet) : ''}${lDa ? iSw('rHome', 'Startbildschirm zurück auf Android TV', IN.rHome) + iSw('rDel', 'Eigenen Launcher deinstallieren', IN.rDel) : ''}${b && b.apks ? iSw('rApk', 'Fehlende Play-Store-Apps aus APKs neu installieren', IN.rApk) : ''}</div>`;
    }
    case 'ausfuehren': {
      const fehler = IN.log.some(l => l.k === 'err');
      const titel = { voll: 'Einrichtung erfolgreich', update: 'Aktualisierung erfolgreich', sicherung: 'Sicherung erstellt', restore: 'Wiederherstellung abgeschlossen' }[IN.mode];
      return `<h1 class="ih">${IN.done ? 'Fertig' : IN.running ? 'Wird ausgeführt' : 'Zusammenfassung'}</h1>
      ${!IN.running && !IN.done ? `<div class="ilist">${plan().map(x => `<div>${ie(x)}</div>`).join('')}</div><div class="irow">${iBtn('folder', 'Sicherungsordner öffnen')}</div>` : ''}
      ${IN.log.length ? `<div class="ilog">${IN.log.map(l => `<div class="${l.k}"><span class="pd"></span><span class="lt">${ie(l.t)}${l.d ? `<small>${ie(l.d)}</small>` : ''}</span></div>`).join('')}</div>` : ''}
      ${IN.done && !fehler ? `<div class="iupd crow iwin-ok"><span class="l">${titel}${IN.ok ? '<small>Der Launcher meldet: alles eingerichtet</small>' : ''}</span><span class="nav">${ic('party', 22)}</span></div>` : ''}
      ${IN.done ? `<div class="irow">${iBtn('folder', 'Sicherungsordner öffnen')}${IN.flow.includes('app') ? '' : iBtn('menu', 'Zum Hauptmenü', true)}</div><div class="imuted">Protokoll: installer-protokoll.txt</div>` : ''}`;
    }
  }
  return '';
}
function sbText() {
  if (S.sbKey == null) return 'unverändert';
  if (S.sbKey <= 0) return 'Menü- oder Einstellungstaste (Standard)';
  return `${S.sbName} (Code ${S.sbKey})`;
}
function haText() {
  if (!IN.ha) return 'Home Assistant aus';
  if (!IN.haOk) return 'Home Assistant später am Fernseher anmelden';
  return 'Home Assistant wird eingerichtet';
}
// Receiver: Musikplayer in Jellydroid und automatisches Ein/Aus nutzen denselben Media Player
const RC_TIP = 'Der Media Player des Receivers muss an Home Assistant melden, ob gerade etwas läuft und welcher Titel es ist. Außerdem muss er Play, Pause, Vor und Zurück annehmen. Starten Sie zum Beispiel am Handy über Spotify Connect ein Lied auf dem Receiver, erscheint es oben in der Leiste von Jellydroid und Sie können es mit der Fernbedienung pausieren oder überspringen.\n\nIst der Receiver auch in Music Assistant eingerichtet, erkennt Jellydroid ihn dort an der Player-ID. Starten Sie zum Beispiel ein Album aus Music Assistant, können Sie zusätzlich im Titel spulen und sehen die Tonqualität, etwa FLAC mit 24 Bit und 96 kHz.';
const RC_TIP_PWR = 'Dieser Media Player muss den Receiver ein- und ausschalten und den Eingang wählen können. Schalten Sie zum Beispiel abends den Fernseher ein, geht der Receiver mit an und wechselt auf den Eingang des Fernsehers. Schalten Sie den Fernseher aus, geht auch der Receiver aus.\n\nKann der oben gewählte Receiver das alles selbst, verwendet Jellydroid ihn auch hier. Sonst sucht Jellydroid in Home Assistant den Media Player mit derselben Seriennummer. Ohne eindeutigen Treffer wählen Sie ihn hier aus.';
const RC_TIP_IN = 'Über diesen Eingang kommt der Ton des Fernsehers. Steht der Receiver auf einem anderen Eingang, bleibt er beim Ausschalten des Fernsehers an. Hören Sie zum Beispiel gerade Musik, läuft sie weiter.';
function haReceiverHTML() {
  const an = IN.maUse || IN.rcAuto, rc = S.haRc[IN.haRc], pw = IN.rcAuto && rc;
  const info = (l, tip, v) => iRow('', `<span class="ilt">${ie(l)}${iTip(tip)}</span>`, v, 'info');
  const keiner = pw && !S.pwId && S.haPw.length < 2;
  return `${iSec('Receiver')}<div class="icol">${iSw('maUse', 'Musikplayer in Jellydroid', IN.maUse)}${iSw('rcAuto', 'Receiver automatisch ein/aus', IN.rcAuto)}
    ${an ? (S.haRc.length > 1 ? iDrop('haRc', 'Receiver', S.haRc, 'Bitte wählen', RC_TIP) : info('Receiver', RC_TIP, '<span class="v">keiner gefunden</span>')) : ''}
    ${!pw ? '' : S.pwId ? info('Ein/Aus über', RC_TIP_PWR, `<span class="v iok">${ie(S.pwId)}<i>${ic('check', 13)}</i></span>`) : keiner ? info('Ein/Aus über', RC_TIP_PWR, '<span class="v">nicht gefunden</span>') : iDrop('haPw', 'Ein/Aus über', S.haPw, 'Bitte wählen', RC_TIP_PWR)}
    ${pw && S.haIn.length > 1 ? iDrop('haIn', 'Eingang des Fernsehers', S.haIn, 'Bitte wählen', RC_TIP_IN) : ''}</div>
    ${keiner ? iNote('Fügen Sie in Home Assistant die Integration hinzu, mit der sich Ihr Receiver ein- und ausschalten lässt.', 'warn') : ''}
    <div class="irow">${keiner ? busyBtn('rcScan', 'Erneut suchen', 'Suche …', true) : ''}${iBtn('maDemo', `<span class="pic l">${ic('play', 14)}</span>Vorschau Music Assistant`)}</div>`;
}
// Weiter auf der Seite Home Assistant: was für „Receiver automatisch ein/aus“ noch fehlt
function receiverFehlt() {
  if (!IN.ha || !IN.haOk || !IN.rcAuto) return '';
  if (!S.haRc[IN.haRc]) return 'Wählen Sie den Receiver';
  if (!S.pwId && S.haPw.length < 2) return '„Receiver automatisch ein/aus“ braucht einen Eintrag mit Ein/Aus';
  if (!S.pwId && !S.haPw[IN.haPw]) return 'Wählen Sie den Eintrag unter „Ein/Aus über“';
  if (S.haIn.length > 1 && !S.haIn[IN.haIn]) return 'Wählen Sie den Eingang des Fernsehers';
  return '';
}
// Vorschau des Musikplayers
/* Vorschau (animiert): Hinweis > Zoom zur Leiste > Musik-Kapsel kommt > Fokus vom Profilbild aufs Cover
   > Vollbild öffnet sich > nach 10 s ruhiger. Liegt außerhalb von #app, damit Neuzeichnen sie nicht unterbricht. */
let demoT = [];
function demoClose() { demoT.forEach(clearTimeout); demoT = []; document.getElementById('mademo')?.remove(); document.querySelector('#app [data-a="maDemo"]')?.focus(); }
function demoOpen() {
  demoClose();
  const now = new Date(), hm = String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0');
  const el = document.createElement('div');
  el.id = 'mademo'; el.className = 'iscrim mademo';
  el.innerHTML = `<div class="idemo" role="dialog" aria-label="Vorschau Music Assistant"><div class="idh"><h3>Vorschau</h3>${iBtn('demoAgain', `<span class="pic l">${ic('reset', 14)}</span>Nochmal`)}<div class="idx" data-a="demoX" tabindex="0" title="Schließen">${ic('close', 16)}</div></div>
    <div class="idf"><div class="tv"><div class="idz"><div class="ibar"><div class="rgrp"><div class="glass mcap"><div class="mcov"><i class="art"></i></div><div class="cbtn">${ic('prev', 16)}</div><div class="cbtn">${ic('pause', 16)}</div><div class="cbtn">${ic('next', 16)}</div></div>
      <div class="glass syscap"><span class="clock">${hm}</span><span class="sdot"></span><div class="cbtn fo dav"><span class="av"><span>•</span></span></div><div class="cbtn">${ic('sidebar', 16)}</div><div class="cbtn">${ic('house', 16)}</div></div></div></div></div>
      <div class="idfull"><div class="mfs"><div class="back48 mfb">${ic('back', 20)}</div><div class="mfcw"><i class="art mfg"></i><div class="mfc"><i class="art"></i></div></div>
        <div class="mfx"><div class="mfr">Receiver</div><h2>Weit weg von hier</h2><div class="mfa">Beispiel-Interpret</div>
        <div class="mft"><div class="tr"><i class="fill" style="width:32%"></i></div><div class="mfn"><span>1:08</span><span>3:34</span></div></div>
        <div class="mfk"><div class="mfki"><div class="mfbn">${ic('prev', 26)}</div><div class="mfbn big">${ic('pause', 32)}</div><div class="mfbn">${ic('next', 26)}</div></div></div></div></div></div>
      <div class="idcap">Wiedergabe vom Handy oder über Music Assistant auf Receiver starten</div></div></div></div>`;
  el.addEventListener('click', e => { const a = e.target.closest('[data-a]')?.dataset.a; if (a === 'demoX' || e.target === el) demoClose(); if (a === 'demoAgain') demoOpen(); });
  el.addEventListener('keydown', e => { if (e.key === 'Escape') demoClose(); if (e.key === 'Enter') { const a = document.activeElement?.dataset?.a; if (a === 'demoX') demoClose(); if (a === 'demoAgain') demoOpen(); } });
  document.body.appendChild(el);
  const f = el.querySelector('.idf'), at = (ms, fn) => demoT.push(setTimeout(fn, ms));
  el.querySelector('[data-a="demoX"]').focus();
  at(300, () => f.classList.add('cap'));
  at(2600, () => f.classList.add('zoom'));
  at(4200, () => f.classList.add('pill'));
  at(5800, () => { el.querySelector('.dav').classList.remove('fo'); el.querySelector('.mcov').classList.add('fo'); });
  at(6900, () => { f.classList.remove('cap'); f.classList.add('full'); });
  at(16900, () => el.querySelector('.mfs').classList.add('idle'));
}
// Zusammenfassung in der Reihenfolge der Schritte. Ausgeführt wird trotzdem zuerst die Sicherung.
function plan() {
  const f = IN.flow, out = [];
  const apk = D.apk ? 'Jellydroid V' + D.apk.version : '';
  if (IN.mode === 'update') {
    out.push('Kurze Sicherung erstellen');
    out.push(`Launcher ${S.instVer ? 'von V' + S.instVer + ' ' : ''}auf V${D.apk ? D.apk.version : '?'} aktualisieren, Einstellungen bleiben`);
    const rest = S.updWahl.filter(k => !SEITEN.includes(D.funktionen.find(x => x.key === k)?.seite)).map(k => D.funktionen.find(x => x.key === k)?.name).filter(Boolean);
    if (rest.length) out.push('Einrichten: ' + rest.join(', '));
  }
  if (IN.mode === 'voll' && D.apk) out.push(apk + ' installieren' + (IN.homeKey ? ', Home-Taste umlegen' : ''));
  if (f.includes('launcher') && mitFunktion('tvname') && IN.tvName.trim()) out.push(`Fernseher heißt „${IN.tvName.trim()}“`);
  if (f.includes('launcher') && mitFunktion('airplay')) out.push(IN.airplay ? 'AirPlay wird eingerichtet' : 'AirPlay aus');
  if (IN.mode === 'voll') {
    out.push(S.jfToken ? `Jellyfin - Angemeldet als ${S.jfUserName}` : 'Jellyfin später im Launcher anmelden');
    out.push(S.seerrCookie ? `Seerr - Angemeldet als ${S.seerrName}` : 'Seerr später im Launcher anmelden');
  }
  if (f.includes('homeassistant')) {
    out.push(haText());
    if (IN.ha && IN.haOk && S.haRc[IN.haRc]) {
      if (IN.maUse) out.push('Musikplayer in Jellydroid');
      if (IN.rcAuto) out.push(`Receiver schaltet mit dem Fernseher ein${S.haIn[IN.haIn] ? ` (${S.haIn[IN.haIn]})` : ''} und aus`);
    }
  }
  if (f.includes('sidebar')) { const k = IN.sbOrder.filter(id => IN.sbSize[id] !== 'off'); out.push(k.length ? 'Sidebar mit ' + k.map(id => SB_NAMEN[id]).join(', ') : 'Sidebar ohne Kacheln'); }
  if (f.includes('sidebar') && S.sbKey != null) out.push('Sidebar-Taste: ' + (S.sbKey <= 0 ? 'Standard' : S.sbName));
  if (f.includes('bloatware')) { const n = auswahl().length; if (n) out.push(`${n} Apps entfernen, Animationen verkürzen`); else out.push('Animationen verkürzen'); }
  if (f.includes('sicherung')) out.push('Sicherung erstellen, mit APKs');
  if (['voll', 'update'].includes(IN.mode)) out.push('Uhrzeit und Privates DNS automatisch');
  if (f.includes('wiederherstellen')) {
    const b = S.sicherungen[IN.backup];
    if (b) out.push(`Sicherung vom ${b.titel}`);
    if (b && IN.rApps) out.push('Apps zurückholen');
    if (b && IN.rApk) out.push('Fehlende Apps aus APKs installieren');
    if (b && IN.rSet) out.push('Einstellungen zurücksetzen');
    if (IN.rHome || IN.rDel) out.push('Startbildschirm zurück auf Android TV');
    if (IN.rDel) out.push('Launcher deinstallieren');
  }
  return out.length ? out : ['Nichts zu tun'];
}
// Weiter ist frei; Apps entfernen, Jellyfin/Seerr und Home Assistant fragen dafür in next() nach
function canNext(n) {
  if (n === 'vorbereitung') return true;
  if (n === 'verbindung') return S.verbunden && !IN.busy;
  if (n === 'update') return !!IN.upd && !IN.upd.fehler;
  if (n === 'ausfuehren') return IN.done;
  if (n === 'wiederherstellen') return S.sicherungen.length > 0 || IN.rHome || IN.rDel;
  return !IN.busy;
}

/* ---------- Darstellung ---------- */
function render() {
  const pg = IN.pos < 0 ? 'menue' : IN.flow[IN.pos];
  const inFlow = IN.mode && IN.mode !== 'pre';
  const nav = IN.pos < 0 ? PRE.map(n => `<div class="istep done"><span class="pd"></span>${STEPS[n]}</div>`).join('')
    : IN.flow.map((n, i) => i < IN.pos && !IN.running && !IN.done
      ? `<div class="istep done" data-a="jump:${i}" tabindex="0"><span class="pd"></span>${STEPS[n]}</div>`
      : `<div class="istep ${i < IN.pos || (IN.done && n === 'ausfuehren') ? 'done' : i === IN.pos ? 'cur' : ''}"><span class="pd"></span>${STEPS[n]}</div>`).join('');
  const last = inFlow && IN.pos === IN.flow.length - 1, lauf = pg === 'ausfuehren', app = pg === 'app';
  const fa = document.activeElement, fid = fa && fa.id, fsel = fa && fa.dataset && fa.dataset.a, caret = fa && fa.selectionStart;
  const sc = document.getElementById('imain')?.scrollTop || 0;
  document.getElementById('app').innerHTML = `<div class="iwin${IN.light ? ' light' : ''}" id="iwin">
    <div class="ibody"><aside class="iside"><div class="ilogo">Jellydroid</div>${nav}</aside>
      <main class="imain" id="imain">${page(pg)}</main></div>
    <footer class="ifoot">${inFlow && !IN.running && !app ? iBtn('menu', 'Hauptmenü') : '<span></span>'}
      ${IN.hint ? `<div class="ifhint">${ic('info', 16)}${ie(IN.hint)}</div>` : ''}<div class="irow" style="margin:0">
      ${(IN.pos > 0 || IN.pos < 0) && !IN.done && !IN.running ? iBtn('back', `<span class="pic l">${ic('back', 14)}</span>Zurück`) : ''}
      ${IN.pos >= 0 && !last && (!lauf || IN.done) ? iBtn('next', `Weiter<span class="pic r">${ic('chevR', 14)}</span>`, true, canNext(pg) ? '' : ' off') : ''}
      ${lauf && !IN.running && !IN.done ? iBtn('run', `<span class="pic l">${ic('install', 14)}</span>Jetzt ausführen`, true) : ''}${app ? iBtn('menu', 'Fertig', true) : ''}</div></footer>
    ${IN.ask ? `<div class="iscrim"><div class="iask" role="dialog"><p>Sie haben sich mit ${ie(IN.ask)} nicht verbunden, möchten Sie fortfahren?</p><div class="irow">${iBtn('askNo', 'Nein')}${iBtn('askYes', 'Ja', true)}</div></div></div>` : ''}
  </div>`;
  document.body.classList.toggle('light', IN.light);
  document.querySelectorAll('#app input').forEach(inp => inp.addEventListener('input', () => onInput(inp.id, inp.value)));
  document.getElementById('imain').scrollTop = sc;
  // Fokus nach dem Neuzeichnen zurück (Tastaturbedienung)
  let el = fid ? document.getElementById(fid) : fsel ? document.querySelector(`#app [data-a="${CSS.escape(fsel)}"]`) : null;
  if (!el && fsel && fsel.startsWith('ddSel:')) el = document.querySelector(`#app [data-a="dd:${CSS.escape(fsel.split(':')[1])}"]`);
  if (IN.ask) el = document.querySelector('#app [data-a="askNo"]');
  if (el) { el.focus({ preventScroll: true }); if (fid && caret != null) try { el.setSelectionRange(caret, caret); } catch { } }
  if (IN.dd) { const l = document.querySelector('#app .iddl'); if (l) { ddBind(l); l.scrollIntoView({ block: 'nearest' }); } }
  if (pg === 'sidebar') sbBind();
}
let renderPending = false;
const rerender = () => { if (renderPending) return; renderPending = true; requestAnimationFrame(() => { renderPending = false; render(); }); };
function onInput(id, v) {
  const map = { iIp: 'ip', iPairHost: 'pairHost', iPairCode: 'pairCode', iJn: 'jfName', iJp: 'jfPw', iTv: 'tvName', iJf: 'jfUrl', iSeerr: 'seerrUrl', iSu: 'seerrUser', iSp: 'seerrPw', iHa: 'haUrl' };
  if (map[id]) IN[map[id]] = v;
  // „Im Browser anmelden“ erscheint, sobald eine Adresse drinsteht (ohne Neuzeichnen, der Cursor bleibt)
  if (id === 'iHa') { const r = document.getElementById('haLoginRow'); if (r) r.hidden = !(IN.haScanned || v.trim()); }
}
function go(pos) {
  const vorher = IN.flow[IN.pos];
  if (vorher && pos !== IN.pos) leave(vorher);
  IN.pos = pos; IN.hint = ''; IN.dd = ''; IN.ask = ''; const n = IN.flow[IN.pos]; if (n) prepare(n);
  render(); const m = document.getElementById('imain'); if (m) m.scrollTop = 0;
  if (n) enter(n);
}

/* ---------- Seiten betreten und verlassen ---------- */
// Sofort beim Betreten (vor dem Zeichnen)
function prepare(n) {
  if (n === 'bloatware' && !IN.apps) {
    IN.apps = {};
    for (const a of D.katalog) if (a.empfohlen === 'ja' && a.gruppe !== 'geschuetzt' && S.pakete.includes(a.paket)) IN.apps[a.paket] = true;
  }
}
// Danach: Daten vom Fernseher oder aus dem Sicherungsordner nachladen
async function enter(n) {
  try {
    if (n === 'update') await fillUpdate();
    if (n === 'wiederherstellen') await fillSicherungen();
    if (n === 'app') await appStart();
  } catch (e) { toast('Fehler: ' + e.message); }
}
function leave(n) {
  const m = M();
  if (n === 'verbindung' && S.verbunden) m.ip = IN.ip;
  if (n === 'app') appStop();
  if (n === 'launcher') { m.theme = ['DARK', 'LIGHT', 'AUTO'][IN.theme]; m.ort = IN.place; }
  if (n === 'sidebar') m.sbKacheln = sbFormat();
  if (n === 'launcher') { m.airplay = IN.airplay; IN.tvName = IN.tvName.trim().slice(0, 40).trim(); IN.jfUrl = normUrl(IN.jfUrl); IN.seerrUrl = normUrl(IN.seerrUrl); m.seerrUser = IN.seerrUser; m.seerrArt = IN.seerrMode ? 'lokal' : 'jellyfin'; IN.qcRun = false; IN.jfCode = ''; }
  if (n === 'homeassistant') { m.maUse = IN.maUse; m.rcAuto = IN.rcAuto; if (IN.haOk) receiverMerken(); }
  if (n === 'homeassistant') { m.ha = IN.ha; m.haPopup = IN.haBell; if (S.haTv.length) m.haTv = S.haTv[IN.haTv] || ''; m.haBell = S.haBell[IN.haBellEnt] || ''; m.haDoor = S.haDoor[IN.haDoor] || ''; }
  saveMerk();
}
function dienstPaket(d) { for (const pk of d.pakete.split(',')) if (S.pakete.includes(pk.trim())) return pk.trim(); return null; }

/* ---------- Bedienung ---------- */
async function act(a) {
  const [k, v] = a.split(':'), n = v != null ? +v : null;
  if (k === 'sbAdd') { IN.sbSize[v] = SB_STANDARD[v]; return rerender(); }
  if (k !== 'dd' && k !== 'ddSel') IN.dd = '';
  if (IN.flow[IN.pos] === 'homeassistant' && k !== 'next') IN.hint = '';
  switch (k) {
    case 'mode': {
      const m = MODES.find(x => x[0] === v);
      Object.assign(IN, { mode: v, flow: m[2].slice(), done: false, running: false, log: [], ok: false, apps: null, upd: null, risk: false });
      S.updWahl = []; S.sbKey = null;
      return go(0);
    }
    case 'menu': return zumMenue();
    case 'back':
      // Zurück im Hauptmenü führt zu Verbinden
      if (IN.pos < 0) { IN.mode = 'pre'; IN.flow = PRE.slice(); return go(PRE.length - 1); }
      return go(Math.max(0, IN.pos - 1));
    case 'next': return next();
    case 'askYes': IN.ask = ''; return go(IN.pos + 1);
    case 'askNo': IN.ask = ''; break;
    case 'dd': IN.dd = IN.dd === v ? '' : v; IN.ddq = ''; break;
    case 'ddSel': IN[v] = +a.split(':')[2]; IN.dd = ''; if (v === 'haRc') receiverNeu(); if (v === 'haPw') eingangNeu(); if (v === 'haBellEnt' && !IN.haDoor) tuerNeu(); break;
    case 'jump': if (n < IN.pos && !IN.running && !IN.done) return go(n); return;
    case 'prep': IN.prep[n] = !IN.prep[n]; break;
    case 'scan': return job(k, doScan);
    case 'pick': IN.ip = IN.found[n]; break;
    case 'pair': IN.pair = !IN.pair; if (IN.pair && !IN.pairHost) job('pairfind', findPairing); break;
    case 'pairgo': return job(k, doPair);
    case 'connect': return job(k, doConnect);
    case 'app': IN.apps[v] = !IN.apps[v]; if (!auswahl().length) IN.hint = ''; break;
    case 'risk': IN.risk = !IN.risk; if (IN.risk) IN.hint = ''; break;
    case 'expert': IN.expert = !IN.expert; break;
    case 'home': IN.homeKey = !IN.homeKey; break;
    case 'theme': IN.theme = n; break;
    case 'place': IN.place = (IN.place + (n || 1) + ORTE.length) % ORTE.length; break;
    case 'airplay': IN.airplay = !IN.airplay; break;
    case 'sbLearn': return job(k, doSbLearn);
    case 'sbStd': S.sbKey = -1; S.sbName = ''; IN.sbLearn = ''; IN.sbOk = false; break;
    case 'jfTest': return job(k, doJfTest);
    case 'jfLogin': IN.jfLogin = n; IN.qcRun = false; IN.jfCode = ''; break;
    case 'qc': if (IN.qcRun) { IN.qcNew = true; return; } doQuickConnect(); return;
    case 'jfGo': return job(k, doJfLogin);
    case 'seerrMode': IN.seerrMode = n; break;
    case 'seerrGo': return job(k, doSeerr);
    case 'ha': IN.ha = !IN.ha; break;
    case 'haScan': return job(k, doHaScan);
    case 'haPick': IN.haUrl = IN.haFound[n]; break;
    case 'haLogin': return job(k, doHaLogin);
    case 'haBell': IN.haBell = !IN.haBell; break;
    case 'maUse': case 'rcAuto': IN[k] = !IN[k]; break;
    case 'rcScan': return job(k, doRcScan);
    case 'maDemo': return demoOpen();
    case 'feat': IN.updFeat[n] = !IN.updFeat[n]; break;
    case 'bk': IN.backup = n; await diffSicherung(); break;
    case 'rApps': case 'rSet': case 'rHome': case 'rApk': IN[k] = !IN[k]; break;
    case 'rDel': IN.rDel = !IN.rDel; if (IN.rDel) IN.rHome = true; break;
    case 'folder': api('oeffnen', { pfad: '@sicher' }).catch(e => toast(e.message)); return;
    case 'run': return runAll();
    case 'repo': api('browser', { url: APP_REPO }).catch(e => toast(e.message)); return;
    default: return;
  }
  render();
}
// Weiter: statt gesperrt zu sein, zeigen manche Seiten einen Hinweis oder fragen nach
function next() {
  const pg = IN.flow[IN.pos];
  if (!canNext(pg)) return;
  if (pg === 'bloatware' && auswahl().length && !IN.risk) { IN.hint = 'Bestätigen Sie, dass Sie den Hinweis gelesen haben'; return render(); }
  if (pg === 'launcher' && IN.mode === 'voll' && (!S.jfToken || !S.seerrCookie)) { IN.ask = [!S.jfToken && 'Jellyfin', !S.seerrCookie && 'Seerr'].filter(Boolean).join(' und '); return render(); }
  if (pg === 'homeassistant' && IN.ha && IN.haUrl.trim() && !IN.haOk) { IN.ask = 'Home Assistant'; return render(); }
  if (pg === 'homeassistant' && receiverFehlt()) { IN.hint = receiverFehlt(); return render(); }
  if (pg === 'update') updateWeiter();
  if (IN.mode === 'pre' && IN.pos === IN.flow.length - 1) return zumMenue();
  return go(IN.pos + 1);
}
function zumMenue() {
  if (IN.flow[IN.pos]) leave(IN.flow[IN.pos]);
  Object.assign(IN, { mode: null, flow: [], pos: -1, done: false, running: false, log: [], hint: '', ask: '', dd: '', ok: false });
  render(); const m = document.getElementById('imain'); if (m) m.scrollTop = 0;
}
// Kurze Aufgabe mit Knopf-Zustand „läuft“; Fehler landen im Hinweis der Seite
async function job(key, fn) {
  if (IN.busy) return;
  IN.busy = key; render();
  try { await fn(); } catch (e) { toast('Fehler: ' + e.message); } finally { IN.busy = ''; render(); }
}
function toast(t) {
  const w = document.getElementById('iwin'); if (!w) return;
  const d = document.createElement('div'); d.className = 'itoast'; d.textContent = t; w.appendChild(d); setTimeout(() => d.remove(), 3500);
}
/* ---------- Verbinden ---------- */
async function adbBereit() {
  const r = await api('adb-bereit');
  if (!r.ok) throw new Error(r.msg || 'adb fehlt');
}
async function mdns(art = 'connect') {
  const out = await adb('mdns', 'services'), re = new RegExp(`_adb-tls-${art}\\._tcp\\.?\\s+(\\d{1,3}(?:\\.\\d{1,3}){3}:\\d+)`, 'g');
  const t = new Set(); let m; while ((m = re.exec(out))) t.add(m[1]); return [...t];
}
function splitIp(s) {
  s = (s || '').trim(); const m = s.match(/^(\d{1,3}(?:\.\d{1,3}){3})(?::(\d+))?$/);
  return m ? { ip: m[1], port: m[2] || '5555' } : null;
}
async function doScan() {
  IN.conn = 'idle'; IN.connMsg = 'Suche Geräte mit offenem ADB-Port …'; render();
  const port = splitIp(IN.ip)?.port || '5555';
  const r = await api('scan', { port: +port });
  let hits = (r.ips || []).map(ip => ip + ':' + port);
  try { await adbBereit(); hits = [...new Set(hits.concat(await mdns()))]; } catch { }
  IN.found = hits;
  if (hits.length) { IN.ip = hits[0]; IN.connMsg = hits.length === 1 ? `Gefunden: ${hits[0]}. Jetzt Verbinden.` : 'Mehrere Geräte gefunden. Fernseher auswählen, dann Verbinden.'; }
  else { IN.conn = 'err'; IN.connMsg = 'Nichts gefunden. Ist das Debugging am Fernseher an? Sonst IP-Adresse und Port von Hand eingeben.'; }
}
async function findPairing() {
  try { await adbBereit(); const o = await mdns('pairing'); if (o.length && !IN.pairHost) { IN.pairHost = o[0]; IN.connMsg = 'Kopplungsfenster gefunden: ' + o[0]; } } catch { }
}
async function doPair() {
  let ziel = IN.pairHost.trim(); const code = IN.pairCode.replace(/\s/g, '');
  const ipNur = splitIp(IN.ip)?.ip;
  if (/^\d+$/.test(ziel) && ipNur) ziel = ipNur + ':' + ziel;
  if (!/^\d{6}$/.test(code)) { IN.conn = 'err'; IN.connMsg = 'Der Kopplungscode hat 6 Ziffern.'; return; }
  await adbBereit();
  // Das offene Kopplungsfenster meldet sich im Netz. Passt die eingetippte Adresse nicht, die gefundene nehmen.
  const offen = await mdns('pairing');
  if (offen.length && !offen.includes(ziel)) {
    const pIp = ziel.split(':')[0];
    ziel = offen.find(x => x.startsWith(pIp + ':')) || offen[0]; IN.pairHost = ziel;
  }
  const m = ziel.match(/^(\d{1,3}(?:\.\d{1,3}){3}):\d{2,5}$/);
  if (!m) { IN.conn = 'err'; IN.connMsg = 'Bitte IP-Adresse und Port so eingeben, wie sie im Kopplungsfenster stehen.'; return; }
  const pairIp = m[1];
  IN.conn = 'idle'; IN.connMsg = `Kopple mit ${ziel} …`; render();
  const r = await adb('pair', ziel, code);
  if (!/Successfully paired/.test(r)) {
    IN.conn = 'err';
    IN.connMsg = /password|Wrong/.test(r) ? 'Der Code ist falsch oder abgelaufen. Im Kopplungsfenster steht jetzt evtl. ein neuer.'
      : /protocol fault|connect|refused|timed out|Unable/.test(r) ? `Unter ${ziel} antwortet kein Kopplungsfenster. Bitte IP-Adresse und Port am Gerät prüfen und das Fenster offen lassen.`
        : 'Kopplung fehlgeschlagen: ' + r;
    return;
  }
  IN.connMsg = 'Gekoppelt. Suche den Verbindungs-Port …'; render();
  let port = null;
  for (let i = 0; i < 6 && !port; i++) {
    const t = (await mdns()).find(x => x.startsWith(pairIp + ':'));
    if (t) port = t.split(':')[1]; else await sleep(1000);
  }
  if (port) { IN.ip = pairIp + ':' + port; IN.pair = false; await doConnect(); }
  else { IN.ip = pairIp + ':'; IN.connMsg = 'Gekoppelt. Bitte den Port aus „IP-Adresse und Port“ im Bildschirm Kabelloses Debugging hinter die IP schreiben (nicht den Kopplungs-Port), dann Verbinden.'; }
}
async function doConnect() {
  const a = splitIp(IN.ip);
  if (!a) { IN.conn = 'err'; IN.connMsg = 'Bitte IP-Adresse und Port eingeben, z. B. 192.168.1.50:5555, oder suchen lassen.'; return; }
  IN.conn = 'busy'; IN.connMsg = 'Lade adb, falls nötig …'; render();
  await adbBereit();
  // Bei Kabellosem Debugging wechselt der Port nach jedem Neustart: aktuellen Port aus dem Netz nehmen
  const neu = (await mdns()).find(x => x.startsWith(a.ip + ':'));
  if (neu) a.port = neu.split(':')[1];
  S.geraet = a.ip + ':' + a.port; S.verbunden = false; IN.ip = S.geraet;
  IN.connMsg = `Verbinde mit ${S.geraet} …`; render();
  await adb('connect', S.geraet);
  const ende = Date.now() + 90000;
  while (Date.now() < ende) {
    const z = (await adb('devices')).split('\n').find(x => x.startsWith(S.geraet)) || '';
    if (/\sdevice$/.test(z.trim()) || /\tdevice/.test(z)) { S.verbunden = true; break; }
    if (/unauthorized/.test(z)) { IN.connMsg = 'Bitte am Fernseher „Immer von diesem Computer zulassen“ anhaken und OK drücken …'; render(); }
    else if (!z || /offline/.test(z)) await adb('connect', S.geraet);
    await sleep(1500);
  }
  if (!S.verbunden) { IN.conn = 'err'; IN.connMsg = 'Keine Verbindung. Prüfe IP-Adresse, Debugging und ob du am Fernseher OK gedrückt hast, dann erneut Verbinden.'; return; }
  S.hersteller = (await sh('getprop ro.product.manufacturer')).trim();
  S.modell = (await sh('getprop ro.product.model')).trim();
  S.android = (await sh('getprop ro.build.version.release')).trim();
  await ladePakete();
  await ladeName();
  IN.conn = 'ok'; IN.connMsg = 'Verbunden.';
  M().ip = S.geraet; saveMerk();
}
async function ladePakete() {
  S.pakete = await liste('--user 0'); S.deaktiviert = await liste('-d');
  S.launcherDa = S.pakete.includes(LAUNCHER_PKG); S.altLauncherDa = S.pakete.includes(ALT_PKG);
  S.instVer = S.launcherDa ? await instVer() : null;
}
// Name des Fernsehers: aus dem Launcher (ab V1.29), sonst der Gerätename von Android
async function ladeName() {
  const k = S.launcherDa ? await launcherFrage('info') : null;
  const geraet = (await sh('settings get global device_name')).trim();
  IN.tvName = k?.name || (geraet && geraet !== 'null' ? geraet : S.modell);
}

/* ---------- Jellydroid App verbinden (ab V1.29) ---------- */
// Der Launcher antwortet auf den Broadcast mit Base64 von JSON, siehe launcher-schnittstelle/SCHNITTSTELLE.md
async function launcherFrage(was) {
  const m = (await sh(`am broadcast -n ${LAUNCHER_PKG}/.phone.PairReceiver --es do ${was}`)).match(/data="([A-Za-z0-9+/=]+)"/);
  try { return m ? JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(m[1]), c => c.charCodeAt(0)))) : null; } catch { return null; }
}
// QR-Code und Code gelten nur, solange hier regelmäßig gefragt wird. Nach jedem Handy kommt ein neuer Code.
let appLauf = 0;
async function appStart() {
  const lauf = ++appLauf; let stand = '', leer = 0;
  IN.kopplung = null; IN.kopplungFehler = '';
  while (lauf === appLauf) {
    const k = await launcherFrage('open').catch(() => null);
    if (lauf !== appLauf) return;
    leer = k ? 0 : leer + 1;
    // Direkt nach dem Einrichten startet der Launcher evtl. noch
    if (k || leer >= 5) {
      const fehler = !k ? 'Der Launcher antwortet nicht. Ist der Fernseher eingeschaltet und Jellydroid installiert?' : k.error ? 'Der Fernseher ist nicht im Netzwerk.' : '';
      const neu = JSON.stringify([k, fehler]);
      if (neu !== stand) { stand = neu; IN.kopplung = k; IN.kopplungFehler = fehler; render(); }
    }
    await sleep(2500);
  }
}
function appStop() { appLauf++; IN.kopplung = null; launcherFrage('close').catch(() => { }); }

async function instVer() { const m = (await sh('dumpsys package ' + LAUNCHER_PKG)).match(/versionName=(\d+(\.\d+){1,3})/); return m ? m[1] : null; }

/* ---------- Sidebar-Taste anlernen ---------- */
// Der Launcher protokolliert jede Taste („Taste code=<n> (KEYCODE_…) action=1“, Tag JellydroidHome).
async function doSbLearn() {
  await sh('logcat -c');
  IN.sbOk = false; IN.sbLearn = 'Jetzt die gewünschte Taste auf der Fernbedienung drücken …'; render();
  const ende = Date.now() + 20000;
  while (Date.now() < ende) {
    await sleep(700);
    const log = await sh('logcat -d -s JellydroidHome:I');
    for (const m of log.matchAll(/Taste code=(\d+) \((\w+)\) action=1/g)) {
      const c = +m[1];
      if (!NAV_KEYS.includes(c)) { S.sbKey = c; S.sbName = m[2].replace(/^KEYCODE_/, ''); IN.sbOk = true; IN.sbLearn = 'Angelernt. Wird beim Ausführen übertragen.'; return; }
    }
  }
  IN.sbLearn = 'Keine Taste erkannt. Läuft die Bedienungshilfe des Launchers? Pfeiltasten, OK, Zurück und Home gehen nicht.';
}

/* ---------- Jellyfin und Seerr ---------- */
function jfHeader() {
  if (!S.jfDevice) S.jfDevice = 'jellydroid-' + crypto.getRandomValues(new Uint8Array(8)).reduce((s, b) => s + b.toString(16).padStart(2, '0'), '');
  const h = `MediaBrowser Client="Jellydroid", Device="${S.modell || 'Fernseher'}", DeviceId="${S.jfDevice}", Version="0.2"` + (S.jfToken ? `, Token="${S.jfToken}"` : '');
  return { Authorization: h, 'X-Emby-Authorization': h, Accept: 'application/json' };
}
async function doJfTest() {
  const u = IN.jfUrl = normUrl(IN.jfUrl);
  if (!u) { IN.jfKind = 'err'; IN.jfMsg = 'Bitte Server-Adresse eingeben.'; return; }
  const r = await http(u + '/System/Info/Public', { timeout: 10 }).catch(e => ({ status: 0, fehler: e.message }));
  const i = r.status === 200 && r.json();
  if (!i) { IN.jfKind = 'err'; IN.jfMsg = 'Nicht erreichbar: ' + (r.fehler || 'HTTP ' + r.status); return; }
  S.jfServerId = i.Id;
  const q = await http(u + '/QuickConnect/Enabled', { timeout: 10 }).catch(() => null);
  const qc = q && q.status === 200 && q.body.trim() === 'true';
  IN.jfKind = ''; IN.jfMsg = `Gefunden: ${i.ServerName} (Jellyfin ${i.Version}). Quick Connect: ${qc ? 'an' : 'aus, bitte im Jellyfin-Dashboard einschalten'}`;
}
async function jfAngemeldet(auth) {
  S.jfToken = auth.AccessToken; S.jfUser = auth.User.Id; S.jfUserName = auth.User.Name;
  IN.jfCode = ''; IN.jfKind = 'ok'; IN.jfMsg = 'Angemeldet als ' + S.jfUserName;
}
async function doQuickConnect() {
  const u = IN.jfUrl = normUrl(IN.jfUrl);
  if (!u) { IN.jfKind = 'err'; IN.jfMsg = 'Bitte zuerst die Server-Adresse eingeben.'; render(); return; }
  IN.qcRun = true; S.jfToken = ''; S.jfUser = ''; IN.jfMsg = ''; render();
  const aktiv = () => IN.qcRun && IN.flow[IN.pos] === 'launcher' && IN.jfLogin === 0;
  try {
    const info = await http(u + '/System/Info/Public', { timeout: 10 }).catch(() => null);
    if (info && info.json()) S.jfServerId = info.json().Id;
    // Jellyfin verwirft einen Code nach 10 Minuten: nach 9 Minuten kommt ein neuer. Schluss nach einer Stunde.
    const schluss = Date.now() + 3600000;
    while (Date.now() < schluss && aktiv()) {
      IN.qcNew = false;
      const st = await http(u + '/QuickConnect/Initiate', { method: 'POST', headers: jfHeader(), body: '', timeout: 10 });
      if (st.status === 401 || st.status === 403) { IN.jfCode = ''; IN.jfKind = 'err'; IN.jfMsg = 'Quick Connect ist auf dem Server ausgeschaltet.'; return; }
      const start = st.json(); if (!start || !start.Code) throw new Error('HTTP ' + st.status);
      IN.jfCode = start.Code.replace(/^(\d{3})(\d{3})$/, '$1 $2'); IN.jfKind = ''; IN.jfMsg = ''; render();
      const erneuern = Date.now() + 9 * 60000;
      while (Date.now() < erneuern && !IN.qcNew && aktiv()) {
        await sleep(3000);
        if (IN.qcNew || !aktiv()) break;
        const c = await http(u + '/QuickConnect/Connect?secret=' + encodeURIComponent(start.Secret), { headers: jfHeader(), timeout: 10 });
        if (c.status === 404) break;
        const j = c.json();
        if (j && j.Authenticated) {
          const a = await http(u + '/Users/AuthenticateWithQuickConnect', { method: 'POST', headers: { ...jfHeader(), 'Content-Type': 'application/json' }, body: JSON.stringify({ Secret: start.Secret }), timeout: 10 });
          await jfAngemeldet(a.json()); return;
        }
      }
    }
    if (IN.qcRun && IN.jfLogin === 0 && IN.flow[IN.pos] === 'launcher') { IN.jfCode = ''; IN.jfKind = 'err'; IN.jfMsg = 'Keine Bestätigung. Bitte erneut anmelden.'; }
  } catch (e) { IN.jfCode = ''; IN.jfKind = 'err'; IN.jfMsg = 'Fehler: ' + e.message; }
  finally { IN.qcRun = false; IN.qcNew = false; rerender(); }
}
async function doJfLogin() {
  const u = IN.jfUrl = normUrl(IN.jfUrl);
  if (!u || !IN.jfName) { IN.jfKind = 'err'; IN.jfMsg = 'Bitte Server-Adresse, Benutzer und Passwort eingeben.'; return; }
  S.jfToken = '';
  const info = await http(u + '/System/Info/Public', { timeout: 10 }).catch(() => null);
  if (info && info.json()) S.jfServerId = info.json().Id;
  const r = await http(u + '/Users/AuthenticateByName', { method: 'POST', headers: { ...jfHeader(), 'Content-Type': 'application/json' }, body: JSON.stringify({ Username: IN.jfName, Pw: IN.jfPw }), timeout: 15 });
  if (r.status === 401) { IN.jfKind = 'err'; IN.jfMsg = 'Benutzer oder Passwort falsch.'; return; }
  const j = r.json(); if (!j || !j.AccessToken) { IN.jfKind = 'err'; IN.jfMsg = 'Anmeldung fehlgeschlagen: HTTP ' + r.status; return; }
  IN.jfPw = ''; await jfAngemeldet(j);
}
async function doSeerr() {
  const u = IN.seerrUrl = normUrl(IN.seerrUrl);
  if (!u || !IN.seerrUser || !IN.seerrPw) { IN.seerrKind = 'err'; IN.seerrMsg = 'Bitte Adresse, Benutzer und Passwort eingeben.'; return; }
  const body = IN.seerrMode === 0 ? { username: IN.seerrUser, password: IN.seerrPw } : { email: IN.seerrUser, password: IN.seerrPw };
  const r = await http(u + (IN.seerrMode === 0 ? '/api/v1/auth/jellyfin' : '/api/v1/auth/local'), { method: 'POST', headers: { 'Content-Type': 'application/json', Accept: 'application/json' }, body: JSON.stringify(body) });
  S.seerrCookie = ''; S.seerrUserId = -1;
  if (r.status === 401 || r.status === 403) { IN.seerrKind = 'err'; IN.seerrMsg = 'Benutzer oder Passwort falsch.'; return; }
  const sid = (r.cookies || {})['connect.sid'];
  const j = r.json();
  if (r.status !== 200 || !sid || !j) { IN.seerrKind = 'err'; IN.seerrMsg = 'Keine Sitzung erhalten (HTTP ' + r.status + ').'; return; }
  S.seerrCookie = 'connect.sid=' + sid; S.seerrUserId = +j.id; S.seerrName = j.displayName || IN.seerrUser;
  IN.seerrPw = ''; IN.seerrKind = 'ok'; IN.seerrMsg = `Angemeldet als ${S.seerrName}.`;
}

/* ---------- Home Assistant ---------- */
async function haListen() {
  const r = await http(S.haUrl + '/api/states', { headers: { Authorization: 'Bearer ' + S.haAccess }, timeout: 15 });
  if (r.status === 401) throw Object.assign(new Error('Token ungültig.'), { auth: true });
  const st = r.json(); if (!Array.isArray(st)) throw new Error('HTTP ' + r.status);
  st.sort((a, b) => a.entity_id.localeCompare(b.entity_id));
  S.haTv = st.filter(e => e.entity_id.startsWith('media_player.')).map(e => e.entity_id);
  S.haBell = [''].concat(st.filter(e => e.entity_id.startsWith('event.')).map(e => e.entity_id));
  S.haDoor = [''].concat(st.filter(e => /^(button|lock)\./.test(e.entity_id)).map(e => e.entity_id));
  const wahl = (list, merk, re) => { let i = list.indexOf(merk || ''); if (i < 0 || !merk) i = list.findIndex(x => x && re.test(x)); return Math.max(0, i); };
  IN.haTv = wahl(S.haTv, M().haTv, /philips|tv|fernseh/i);
  S.haRc = [''].concat(S.haTv);
  IN.haRc = wahl(S.haRc, M().haRc, /heos|marantz|denon|yamaha|onkyo|receiver|avr|sonos/i);
  await registerLesen(st);
  klingelNeu(); tuerNeu(M().haDoor);
  receiverNeu();
  IN.haOk = true;
}

/* ---------- Zuordnung der Media Player (gleiche Regeln wie im Launcher: home/PlayerMatch.kt) ---------- */
const F_POWER = 128 | 256 | 2048;   // Einschalten, Ausschalten, Eingang wählen
// Register gibt Home Assistant nur über WebSocket heraus
function haRegister() {
  return new Promise((ok, err) => {
    const ws = new WebSocket(S.haUrl.replace(/^http/i, 'ws') + '/api/websocket'), out = {};
    const t = setTimeout(() => { ws.close(); err(new Error('Zeit abgelaufen')); }, 15000);
    const ende = f => { clearTimeout(t); ws.close(); f(); };
    ws.onerror = () => ende(() => err(new Error('keine Verbindung')));
    ws.onclose = () => ende(() => err(new Error('getrennt')));
    ws.onmessage = e => {
      const m = JSON.parse(e.data);
      if (m.type === 'auth_required') ws.send(JSON.stringify({ type: 'auth', access_token: S.haAccess }));
      if (m.type === 'auth_invalid') ende(() => err(new Error('Token ungültig')));
      if (m.type === 'auth_ok') ['entity', 'device'].forEach((x, i) => ws.send(JSON.stringify({ id: i + 1, type: `config/${x}_registry/list` })));
      if (m.type === 'result') {
        if (!m.success) return ende(() => err(new Error('Register nicht lesbar')));
        out[m.id] = m.result; if (out[1] && out[2]) ende(() => ok({ entities: out[1], devices: out[2] }));
      }
    };
  });
}
function playerInfos(entities, devices) {
  const dev = new Map(devices.map(d => [d.id, d]));
  return entities.filter(e => e.entity_id.startsWith('media_player.') && !e.disabled_by).map(e => {
    const d = dev.get(e.device_id) || {}, uid = String(e.unique_id ?? '');
    const keys = [uid, ...(d.identifiers || []).map(x => x[1]), ...(d.connections || []).map(x => x[1])]
      .map(x => String(x ?? '').trim().toLowerCase().replace(/^uuid:/, '')).filter(x => x.length >= 6);
    return { id: e.entity_id, uid, keys, serial: String(d.serial_number ?? '').trim().toLowerCase() };
  });
}
const kannPower = id => ((S.haSt[id]?.supported_features || 0) & F_POWER) === F_POWER;
// Media Player mit Ein/Aus zum Receiver: er selbst oder der eindeutige Eintrag desselben Geräts, sonst ''
function powerFinden(id) {
  if (!id) return '';
  if (kannPower(id)) return id;
  const a = S.players.find(p => p.id === id); if (!a) return '';
  // Seriennummer steht am Gerät oder als eigener Teil in der Kennung („Modell-Seriennummer-Zone“)
  const mitSerie = (p, sn) => sn.length >= 6 && (p.serial === sn || p.keys.some(k => new RegExp('(^|[^a-z0-9])' + sn.replace(/[^a-z0-9]/g, '\\$&') + '($|[^a-z0-9])').test(k)));
  const hits = S.players.filter(b => b.id !== id && kannPower(b.id) && (a.keys.some(k => b.keys.includes(k)) || mitSerie(b, a.serial) || mitSerie(a, b.serial)));
  const haupt = hits.filter(b => b.uid.endsWith('-Main'));
  return (hits.length === 1 ? hits[0] : haupt.length === 1 ? haupt[0] : { id: '' }).id;
}
async function registerLesen(st) {
  S.haSt = Object.fromEntries(st.filter(e => e.entity_id.startsWith('media_player.')).map(e => [e.entity_id, e.attributes || {}]));
  // Ohne Register geht es weiter: dann wählt man den Eintrag für Ein/Aus selbst
  S.haKlasse = Object.fromEntries(st.map(e => [e.entity_id, (e.attributes || {}).device_class || '']));
  S.haReg = {};
  S.players = await haRegister().then(r => { S.haReg = Object.fromEntries(r.entities.map(e => [e.entity_id, e])); return playerInfos(r.entities, r.devices); }).catch(e => { api('log', { zeile: 'Home Assistant: Register nicht gelesen (' + e.message + ')' }).catch(() => { }); return []; });
}
// Vorauswahl Klingel und Türöffner über Geräteklasse und Gerät in Home Assistant, nicht über Namen.
// Nur ein eindeutiger Treffer zählt, sonst steht dort „Keine“ bzw. „Keiner“.
function klingelNeu() {
  const da = S.haBell.indexOf(M().haBell || ''), k = S.haBell.filter(id => S.haKlasse[id] === 'doorbell');
  IN.haBellEnt = da > 0 ? da : k.length === 1 ? S.haBell.indexOf(k[0]) : 0;
}
function tuerNeu(gemerkt) {
  const geraet = id => S.haReg[id]?.device_id || '', auf = {};
  for (const id in S.haReg) if (geraet(id)) (auf[geraet(id)] ||= []).push(id);
  // Tür- oder Fenstersensor: Kontaktsensor am Gerät, aber kein Schloss
  const sensor = d => { const g = auf[d] || []; return g.some(x => x.startsWith('binary_sensor.') && ['door', 'window', 'opening'].includes(S.haKlasse[x])) && !g.some(x => x.startsWith('lock.')); };
  const keinOeffner = id => ['identify', 'restart', 'update'].includes(S.haKlasse[id]);
  const moeglich = S.haDoor.filter(id => id && !keinOeffner(id) && !S.haReg[id]?.entity_category && !sensor(geraet(id)));
  if (gemerkt && S.haDoor.includes(gemerkt) && !keinOeffner(gemerkt)) { IN.haDoor = S.haDoor.indexOf(gemerkt); return; }
  // Gleiches Gerät wie die Klingel (Gegensprechanlage) geht vor
  const kl = geraet(S.haBell[IN.haBellEnt]), dort = kl ? moeglich.filter(id => geraet(id) === kl) : [], w = dort.length ? dort : moeglich;
  IN.haDoor = w.length === 1 ? S.haDoor.indexOf(w[0]) : 0;
}
function receiverNeu() {
  S.pwId = powerFinden(S.haRc[IN.haRc]);
  S.haPw = [''].concat(Object.keys(S.haSt).filter(id => kannPower(id) && id !== S.haTv[IN.haTv]));
  IN.haPw = Math.max(0, S.haPw.indexOf(M().haPw || ''));
  eingangNeu();
}
// Eingang des Fernsehers: gemerkter, sonst der gerade gewählte TV-Eingang, sonst ein Eingang namens „TV“
function eingangNeu() {
  const pw = S.haSt[S.pwId || S.haPw[IN.haPw]], rc = S.haSt[S.haRc[IN.haRc]] || {};
  S.haIn = [''].concat((pw && pw.source_list) || []);
  const jetzt = [rc, pw || {}].find(a => a.media_content_id === 'inputs/tvaudio')?.source;
  IN.haIn = Math.max(0, [M().haIn, jetzt].map(x => x ? S.haIn.indexOf(x) : -1).find(i => i > 0) ?? S.haIn.findIndex(x => /^tv([ -]?audio)?$/i.test(x)));
}
function receiverMerken() {
  const m = M();
  if (S.haRc.length > 1) m.haRc = S.haRc[IN.haRc] || '';
  if (!IN.rcAuto) return;
  m.haPw = S.pwId ? '' : S.haPw[IN.haPw] || '';
  if (S.haIn.length > 1) m.haIn = S.haIn[IN.haIn] || '';
}
// Erneut suchen: Zugriffstoken gelten nur 30 Minuten, darum vorher ein neues holen
async function doRcScan() {
  const t = await http(S.haUrl + '/auth/token', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: `grant_type=refresh_token&refresh_token=${encodeURIComponent(S.haRefresh)}&client_id=${encodeURIComponent(S.haClient)}` });
  const j = t.json(); if (j && j.access_token) S.haAccess = j.access_token;
  // Auswahl der Seite behalten
  leave('homeassistant'); await haListen();
}
async function doHaScan() {
  IN.haKind = ''; IN.haMsg = 'Suche Home Assistant im Netzwerk …'; render();
  const r = await api('ha-suche');
  IN.haFound = r.treffer || []; IN.haScanned = true;
  if (IN.haFound.length) { IN.haUrl = IN.haFound[0]; IN.haMsg = IN.haFound.length === 1 ? 'Home Assistant gefunden. Jetzt anmelden.' : `${IN.haFound.length} gefunden. Adresse auswählen, dann anmelden.`; }
  else { IN.haKind = 'err'; IN.haMsg = 'Nichts gefunden. Bitte die Adresse von Hand eingeben.'; }
}
// Anmeldung wie eine App: Home Assistant leitet nach der Anmeldung an /cb dieses Installers zurück.
async function doHaLogin() {
  const u = IN.haUrl = normUrl(IN.haUrl, 'http');
  if (!u) { IN.haKind = 'err'; IN.haMsg = 'Bitte zuerst die Adresse von Home Assistant eingeben.'; return; }
  const client = location.origin + '/', state = crypto.getRandomValues(new Uint32Array(4)).join('');
  const url = `${u}/auth/authorize?response_type=code&client_id=${encodeURIComponent(client)}&redirect_uri=${encodeURIComponent(client + 'cb')}&state=${state}`;
  await api('browser', { url });
  IN.haKind = ''; IN.haMsg = 'Bitte im Browser bei Home Assistant anmelden …'; render();
  const ende = Date.now() + 5 * 60000; let code = null;
  while (Date.now() < ende && !code && IN.flow[IN.pos] === 'homeassistant') { await sleep(1000); code = (await api('ha-code', { state })).code; }
  if (!code) { IN.haKind = 'err'; IN.haMsg = 'Zeit abgelaufen. Bitte erneut versuchen.'; return; }
  const body = `grant_type=authorization_code&code=${encodeURIComponent(code)}&client_id=${encodeURIComponent(client)}`;
  const t = await http(u + '/auth/token', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body });
  const j = t.json(); if (!j || !j.access_token) { IN.haKind = 'err'; IN.haMsg = 'Anmeldung fehlgeschlagen: HTTP ' + t.status; return; }
  Object.assign(S, { haUrl: u, haClient: client, haRefresh: j.refresh_token, haAccess: j.access_token, haToken: '' });
  await haListen();
  IN.haKind = 'ok'; IN.haMsg = 'Angemeldet. Fernseher und Klingel unten auswählen.';
}
/* ---------- Update ---------- */
// Welche Funktionen am Fernseher schon eingerichtet sind, steht in installer-stand.txt im Launcher-Ordner am TV.
// Welche es gibt und ab welcher Version, steht in daten/funktionen.tsv. Neu = in der APK, am TV noch nicht eingerichtet.
const funktionenBis = ver => D.funktionen.filter(f => !ver || vcmp(f.ab, ver) <= 0);
async function readStand() { const t = await sh(`cat ${SETUP_PFAD}/installer-stand.txt`); const m = t.match(/funktionen=([^\r\n]*)/); return m ? m[1].trim() : null; }
async function konfiguriert() {
  const st = await readStand();
  if (st != null) return st.split(/\s+/).filter(Boolean);
  const iv = await instVer(); if (!iv) return [];
  return funktionenBis(iv).map(f => f.key);
}
async function fillUpdate() {
  const u = { inst: '', feat: [], warn: '', fehler: '', info: '', neuOhne: [] };
  const iv = S.instVer, av = D.apk?.version;
  u.inst = !S.launcherDa ? 'nicht installiert' : iv ? 'V' + iv : 'Version unbekannt';
  if (!D.apk) u.fehler = 'Keine Jellydroid-APK beim Installer gefunden.';
  else if (!S.launcherDa && S.altLauncherDa) u.fehler = 'Ab V1.10 hat Jellydroid eine neue App-Kennung. Bitte die Geführte Einrichtung nehmen, die alte Version wird dabei ersetzt.';
  else if (!S.launcherDa) u.fehler = 'Der Launcher ist noch nicht installiert. Bitte die Geführte Einrichtung nehmen.';
  else if (iv && vcmp(av, iv) < 0) u.warn = `Die mitgelieferte Version (V${av}) ist älter als die installierte.`;
  else if (iv && vcmp(av, iv) === 0) u.warn = 'Diese Version ist schon installiert.';
  S.konfiguriert = S.launcherDa ? await konfiguriert() : [];
  // Eingerichtetes erscheint nicht. Was die installierte Version schon konnte (alt), wird nur vorgeschlagen, Neues ist vorgewählt.
  for (const f of funktionenBis(av)) {
    if (S.konfiguriert.includes(f.key)) continue;
    if (SEITEN.includes(f.seite)) u.feat.push({ ...f, alt: !!iv && vcmp(f.ab, iv) <= 0 });
    else u.neuOhne.push(f.key);
  }
  IN.updFeat = u.feat.map(f => !f.alt);
  const ohne = D.funktionen.filter(f => u.neuOhne.includes(f.key)).map(f => f.name);
  const z = [];
  if (!u.feat.length && !u.fehler) z.push(`Alles eingerichtet. Mit Weiter wird V${av} aufgespielt, alle Einstellungen bleiben.`);
  if (ohne.length) z.push('Neu in dieser Version: ' + ohne.join(', '));
  u.info = z.join(' ');
  IN.upd = u; rerender();
}
function updateWeiter() {
  S.updWahl = IN.upd.feat.filter((f, i) => IN.updFeat[i]).map(f => f.key);
  const wahl = S.updWahl.slice(), seiten = [];
  for (const k of S.updWahl) { const f = D.funktionen.find(x => x.key === k); if (f && !seiten.includes(f.seite)) seiten.push(f.seite); }
  // Eine Seite richtet alle ihre Funktionen ein (Sidebar: Taste und Kacheln)
  for (const f of funktionenBis(D.apk?.version)) if (f.seite !== 'launcher' && seiten.includes(f.seite) && !S.updWahl.includes(f.key)) S.updWahl.push(f.key);
  IN.flow = ['update', ...seiten, 'ausfuehren', 'app'];
  // Seiten mit den zuletzt gemerkten Werten vorbelegen
  vorbelegen();
  // Kennung nicht „receiver“: die steht seit V1.22 im Stand älterer Fernseher und gälte dort als eingerichtet
  if (wahl.includes('receiverauto') && M().rcAuto == null) IN.rcAuto = true;
}

/* ---------- Wiederherstellen ---------- */
async function fillSicherungen() {
  const r = await api('sicherungen');
  S.sicherungen = (r.liste || []).map(x => {
    const g = zeilen(x.geraet);
    const titel = x.name.replace(/^(\d{4})-(\d\d)-(\d\d)_(\d\d)(\d\d)(\d\d)$/, '$3.$2.$1, $4:$5');
    return { ...x, titel, info: [g.slice(0, 2).join(' '), g[2], x.apks ? 'APKs gesichert' : ''].filter(Boolean).join(' · ') };
  });
  IN.backup = 0; await diffSicherung(); rerender();
}
async function diffSicherung() {
  const b = S.sicherungen[IN.backup]; if (!b || b.diff) return;
  const alt = zeilen(await lesen(`@sicher/${b.name}/pakete-alle.txt`));
  const altAus = zeilen(await lesen(`@sicher/${b.name}/pakete-deaktiviert.txt`));
  const fehlen = alt.filter(p => !S.pakete.includes(p)).length, aus = S.deaktiviert.filter(p => !altAus.includes(p)).length, neu = S.pakete.filter(p => !alt.includes(p)).length;
  b.diff = `Seitdem entfernt: ${fehlen} · deaktiviert: ${aus} · neu installiert: ${neu} (bleiben)`;
  if (!b.apks) IN.rApk = false;
}

/* ---------- Ausführen ---------- */
function log(t, kind) {
  const ts = new Date();
  api('log', { zeile: t }).catch(() => { });
  if (/^\s/.test(t) && IN.log.length) { const l = IN.log[IN.log.length - 1]; l.d = t.trim(); if (kind === 'err') l.k = 'err'; }
  else { const l = IN.log[IN.log.length - 1]; if (l && l.k === 'busy') l.k = 'ok'; IN.log.push({ t, d: '', k: kind || 'busy' }); }
  rerender();
  return ts;
}
const logErr = t => log(t, 'err');
const zeitstempel = () => { const d = new Date(), p = x => String(x).padStart(2, '0'); return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}_${p(d.getHours())}${p(d.getMinutes())}${p(d.getSeconds())}`; };
const datum = () => { const d = new Date(), p = x => String(x).padStart(2, '0'); return `${p(d.getDate())}.${p(d.getMonth() + 1)}.${d.getFullYear()} ${p(d.getHours())}:${p(d.getMinutes())}`; };

async function doSicherung(mitApk) {
  const name = zeitstempel(), d = '@sicher/' + name;
  S.sicherOrdner = d;
  log(mitApk ? 'Sicherung mit APKs' : 'Sicherung');
  await schreiben(d + '/geraet.txt', [await sh('getprop ro.product.manufacturer'), await sh('getprop ro.product.model'), 'Android ' + await sh('getprop ro.build.version.release'),
  await sh('getprop ro.build.fingerprint'), 'Gesichert ' + datum()].map(x => x.trim()).join('\n') + '\n');
  const alle = await liste('--user 0');
  await schreiben(d + '/pakete-alle.txt', alle.join('\n') + '\n');
  await schreiben(d + '/pakete-system.txt', (await liste('-s')).join('\n') + '\n');
  const nutzer = await liste('-3');
  await schreiben(d + '/pakete-nutzer.txt', nutzer.join('\n') + '\n');
  await schreiben(d + '/pakete-deaktiviert.txt', (await liste('-d')).join('\n') + '\n');
  const einst = [];
  for (const k of ['private_dns_mode', 'private_dns_specifier', 'window_animation_scale', 'transition_animation_scale', 'animator_duration_scale']) einst.push(`global|${k}|` + (await sh('settings get global ' + k)).trim());
  for (const k of ['enabled_accessibility_services', 'accessibility_enabled']) einst.push(`secure|${k}|` + (await sh('settings get secure ' + k)).trim());
  await schreiben(d + '/einstellungen.txt', einst.join('\n') + '\n');
  const startb = ((await sh('cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME')).trim().split('\n').pop() || '').trim();
  await schreiben(d + '/startbildschirm.txt', startb + '\n');
  log(`  ${alle.length} Apps, Einstellungen und Startbildschirm (${startb}) gesichert`);
  if (mitApk) {
    let i = 0;
    for (const pk of nutzer) {
      i++; log(`  APK ${i}/${nutzer.length}: ${pk}`);
      await api('mkdir', { pfad: `${d}/apks/${pk}` });
      for (const z of (await sh('pm path ' + pk)).split('\n').filter(x => x.trim().startsWith('package:')))
        await adb('-s', S.geraet, 'pull', z.trim().slice(8), `${d}/apks/${pk}`);
    }
  }
}
// Immer für den Benutzer entfernen (pm uninstall --user 0), die Animationen werden immer verkürzt
async function doEntfernen() {
  const sel = auswahl(), methode = 'uninstall';
  log(sel.length ? `${sel.length} Apps entfernen` : 'Animationen verkürzen');
  const z = [`# Letzte Auswahl vom ${datum()} - paket|methode`];
  for (const pk of sel) {
    const r = await sh(`pm uninstall -k --user 0 ${pk}`);
    log(`  ${pk}: ${r.trim()}`);
    z.push(`${pk}|${methode}`);
  }
  if (sel.length) {
    await schreiben('@sicher/letzte-auswahl.txt', z.join('\n') + '\n');
    if (S.sicherOrdner) await schreiben(S.sicherOrdner + '/entfernt.txt', z.join('\n') + '\n');
  }
  for (const k of ['window_animation_scale', 'transition_animation_scale', 'animator_duration_scale']) await sh(`settings put global ${k} 0.5`);
  log('  Animationen: 0.5');
}
// Uhrzeit automatisch und Privates DNS auf „Automatisch“. Fernseher ohne Uhr-Batterie starten nach einer
// Stromtrennung mit dem Firmware-Datum; ein festes Privates DNS braucht die richtige Uhrzeit: sonst kein Internet.
async function setNetzUndZeit() {
  log('Uhrzeit und Privates DNS');
  if ((await sh('settings get global private_dns_mode')).trim() === 'hostname') {
    await sh('settings put global private_dns_mode opportunistic');
    await sh('settings delete global private_dns_specifier');
    log('  Privates DNS: automatisch (festes DNS entfernt)');
  }
  await sh('settings put global auto_time 1'); await sh('settings put global auto_time_zone 1');
  log('  Uhrzeit: automatisch');
}
// Nach „am force-stop“ bindet Android die Bedienungshilfe nicht neu an: kurz austragen und wieder eintragen.
async function restartHomeDienst() {
  const akt = (await sh('settings get secure enabled_accessibility_services')).trim();
  if (!akt.includes(A11Y)) return;
  const rest = akt.split(':').filter(x => x && x !== A11Y && x !== 'null').join(':');
  await sh(rest ? `settings put secure enabled_accessibility_services ${rest}` : 'settings delete secure enabled_accessibility_services');
  await sleep(1000);
  await sh(`settings put secure enabled_accessibility_services ${akt}`);
  await sh('settings put secure accessibility_enabled 1');
  await sleep(1500);
  const ok = /Bound services.*HomeButtonService/.test(await sh('dumpsys accessibility'));
  log(ok ? '  Home-Taste aktiv' : '  Home-Taste: Bedienungshilfe bitte am Fernseher prüfen (Einstellungen › Bedienungshilfen)');
}
async function a11yEntfernen(dienst) {
  const akt = (await sh('settings get secure enabled_accessibility_services')).trim();
  const rest = akt.split(':').filter(x => x && x !== dienst && x !== 'null').join(':');
  await sh(rest ? `settings put secure enabled_accessibility_services ${rest}` : 'settings delete secure enabled_accessibility_services');
}
async function removeAltLauncher() {
  if (!S.altLauncherDa) return;
  log('Ältere Jellydroid-Version entfernen');
  await sh(`pm revoke ${ALT_PKG} android.permission.WRITE_SECURE_SETTINGS`);
  await sh(`am force-stop ${ALT_PKG}`);
  await a11yEntfernen(ALT_A11Y);
  await sh(`cmd role remove-role-holder android.app.role.HOME ${ALT_PKG}`);
  log('  Deinstallieren: ' + (await adb('-s', S.geraet, 'uninstall', ALT_PKG)).trim());
  S.altLauncherDa = false;
}
async function doLauncher() {
  const neuInstalliert = !S.launcherDa;
  if (D.apk) {
    log('Jellydroid V' + D.apk.version + ' installieren');
    const r = (await adb('-s', S.geraet, 'install', '-r', '@apk')).trim();
    log('  ' + installZeile(r));
    if (/INSTALL_FAILED_UPDATE_INCOMPATIBLE/.test(r)) { logErr('  Die APK ist anders signiert als der installierte Launcher. Erst über „Wiederherstellen“ den Launcher deinstallieren, dann erneut.'); return; }
    if (!/Success/.test(r)) { logErr('  Installation fehlgeschlagen.'); return; }
    S.launcherDa = true;
    await removeAltLauncher();
    // AirPlay: Vollbild darf sich öffnen, auch wenn gerade eine andere App läuft
    await sh(`appops set ${LAUNCHER_PKG} SYSTEM_ALERT_WINDOW allow`);
    await sh(`appops set ${LAUNCHER_PKG} REQUEST_INSTALL_PACKAGES allow`); // Updates direkt am Fernseher
    // Sidebar: WLAN-Name lesen (Android gibt ihn nur mit Standortberechtigung heraus)
    await sh(`pm grant ${LAUNCHER_PKG} android.permission.ACCESS_FINE_LOCATION`);
    if (IN.homeKey) {
      // Selbstheilung: der Launcher trägt die Bedienungshilfe nach jedem Neustart wieder ein
      await sh(`pm grant ${LAUNCHER_PKG} android.permission.WRITE_SECURE_SETTINGS`);
      const akt = (await sh('settings get secure enabled_accessibility_services')).trim();
      const neu = !akt || akt === 'null' ? A11Y : akt.includes(A11Y) ? akt : `${akt}:${A11Y}`;
      await sh(`settings put secure enabled_accessibility_services ${neu}`);
      await sh('settings put secure accessibility_enabled 1');
      await sh(`cmd package set-home-activity ${LAUNCHER_PKG}/.MainActivity`);
      await sh(`cmd role add-role-holder android.app.role.HOME ${LAUNCHER_PKG}`);
      log('  Home-Taste übernommen (Bedienungshilfe + Selbstheilung)');
    }
  }
  if (!S.launcherDa) { log('Launcher nicht installiert, Einrichtung übersprungen.'); return; }

  log('Launcher einrichten');
  const cfg = { theme: ['DARK', 'LIGHT', 'AUTO'][IN.theme], place: IN.place, jellyfin_app: PLAYER };
  // Streamingdienste stellt man in der Launcher-Konfiguration ein. Nur bei der ersten Einrichtung
  // kommen alle installierten Dienste in die Favoritenleiste und in die Konfiguration.
  const favs = [];
  if (neuInstalliert) {
    const da = D.dienste.filter(d => dienstPaket(d));
    cfg.services_used = da.map(d => d.key);
    for (const d of da) favs.push(dienstPaket(d));
  }
  if (IN.jfUrl) cfg.jellyfin_url = IN.jfUrl;
  if (IN.seerrUrl) cfg.seerr_url = IN.seerrUrl;
  const setup = { version: 1, config: cfg };
  if (favs.length) setup.favorites = favs;
  if (S.jfToken) setup.jellyfin = { device_id: S.jfDevice, token: S.jfToken, user_id: S.jfUser, server_id: S.jfServerId };
  if (S.seerrCookie) setup.seerr = { cookie: S.seerrCookie, user_id: S.seerrUserId };
  for (const f of D.funktionen) await addFunktionSetup(setup, f.key);
  if (await sendSetup(setup)) {
    const iv = await instVer();
    await writeStand(standNach(((await readStand()) || '').split(/\s+/), funktionenBis(iv).map(f => f.key)));
  }
  if (!S.jfToken) log('Jellyfin später im Launcher anmelden', 'warn');
}
// setup.json-Felder einer Funktion aus daten/funktionen.tsv (Funktionen ohne Felder: nichts)
async function addFunktionSetup(setup, key) {
  const m = M();
  switch (key) {
    case 'airplay': setup.config.airplay_enabled = !!IN.airplay; break;
    case 'tvname': if (IN.tvName.trim()) setup.config.tv_name = IN.tvName.trim(); break;
    case 'sidebartaste': if (S.sbKey != null) setup.config.sidebar_key = S.sbKey; break;
    case 'sidebarkacheln': if (IN.flow.includes('sidebar')) setup.config.sidebar_tiles = sbFormat(); break;
    case 'homeassistant': {
      if (!IN.ha) return;
      const ha = { media_player: S.haTv[IN.haTv] || m.haTv || '', doorbell_popup: !!IN.haBell, doorbell_event: IN.haBell ? (S.haBell[IN.haBellEnt] ?? m.haBell ?? '') : '', door_button: S.haDoor[IN.haDoor] ?? m.haDoor ?? '' };
      ha.ma_use = !!IN.maUse;
      if (IN.maUse || IN.rcAuto) ha.receiver = S.haRc[IN.haRc] || m.haRc || '';
      // Ein/Aus nur mit Anmeldung, sonst bleibt, was am Fernseher eingestellt ist
      if (IN.haOk) {
        ha.receiver_auto = !!IN.rcAuto;
        if (IN.rcAuto) Object.assign(ha, { receiver_power: S.pwId ? '' : S.haPw[IN.haPw] || '', receiver_source: S.haIn[IN.haIn] || '' });
      }
      if (S.haUrl && S.haRefresh) Object.assign(ha, { url: S.haUrl, client_id: S.haClient, refresh_token: S.haRefresh });
      else if (S.haUrl && S.haToken) Object.assign(ha, { url: S.haUrl, token: S.haToken });
      setup.homeassistant = ha;
      break;
    }
  }
}
// Überträgt setup.json (falls etwas drinsteht), startet den Launcher neu und prüft die Übernahme.
async function sendSetup(setup) {
  const leer = Object.keys(setup).length <= 2 && Object.keys(setup.config).length === 0;
  if (!leer) {
    await schreiben('@temp/setup.json', JSON.stringify(setup, null, 2));
    await sh(`mkdir -p ${SETUP_PFAD}`);
    log('  Vorkonfiguration übertragen: ' + (await adb('-s', S.geraet, 'push', '@temp/setup.json', `${SETUP_PFAD}/setup.json`)).trim().split('\n').pop());
    await api('loeschen', { pfad: '@temp/setup.json' }).catch(() => { });
  }
  await sh(`rm -f ${SETUP_PFAD}/setup-ergebnis.txt`);
  await sh(`am force-stop ${LAUNCHER_PKG}`);
  await sh(`am start -n ${LAUNCHER_PKG}/.MainActivity`);
  await sleep(5000);
  await restartHomeDienst();
  if (leer) return true;
  // Der erste Start nach einer Installation kann auf langsamen Fernsehern dauern: bis zu 60 s warten.
  // Der Launcher löscht die Datei, sobald er sie übernommen hat.
  const setupDa = async () => !/No such file/.test(await sh(`ls ${SETUP_PFAD}/setup.json`));
  let da = await setupDa();
  if (da) log('  Der Launcher startet noch, bitte warten');
  for (let i = 1; da && i <= 20; i++) {
    if (i % 7 === 0) await sh(`am start -n ${LAUNCHER_PKG}/.MainActivity`);
    await sleep(3000);
    da = await setupDa();
  }
  if (da) {
    // Ursache nur ins Protokoll: Verbindung, Prozess, Datei, letzter Absturz des Launchers
    const diag = [await adb('-s', S.geraet, 'get-state'), 'Prozess: ' + (await sh(`pidof ${LAUNCHER_PKG}`)).trim(),
      await sh(`ls -l ${SETUP_PFAD}`), (await sh('logcat -b crash -d -t 200')).split('\n').slice(-40).join('\n')];
    for (const z of diag.join('\n').split('\n')) if (z.trim()) await api('log', { zeile: '    ' + z.trimEnd() }).catch(() => { });
    await sh(`rm -f ${SETUP_PFAD}/setup.json`);
    logErr('  Der Launcher hat die Einstellungen nicht übernommen. Bitte „Launcher aktualisieren“ noch einmal starten.');
    return false;
  }
  // Ab V1.4 schreibt der Launcher setup-ergebnis.txt („ok“ oder „fehler: …“)
  const erg = (await sh(`cat ${SETUP_PFAD}/setup-ergebnis.txt`)).trim();
  await sh(`rm -f ${SETUP_PFAD}/setup-ergebnis.txt`);
  if (erg.startsWith('fehler')) { logErr('  Launcher konnte die Einstellungen nicht übernehmen: ' + erg); return false; }
  IN.ok = true;
  return true;
}
// Ist die Funktion nach diesem Ablauf eingerichtet? null = nichts übertragen, der bisherige Stand gilt weiter
function eingerichtet(key) {
  const seite = D.funktionen.find(f => f.key === key)?.seite;
  if (!SEITEN.includes(seite)) return true;
  if (!IN.flow.includes(seite)) return null;
  if (seite === 'homeassistant' && !(IN.ha && IN.haOk)) return null;
  switch (key) {
    case 'airplay': return !!IN.airplay;
    case 'tvname': return IN.tvName.trim() ? true : null;
    case 'musikplayer': return !!IN.maUse;
    case 'receiverauto': return !!IN.rcAuto;
    default: return true;
  }
}
// Neuer Stand: bisher Eingerichtetes, ergänzt um die bearbeiteten Funktionen, ohne die ausgeschalteten
function standNach(vorher, bearbeitet) {
  const da = new Set(vorher);
  for (const k of bearbeitet) { const e = eingerichtet(k); if (e === true) da.add(k); else if (e === false) da.delete(k); }
  return [...da];
}
async function writeStand(keys) {
  const f = [...new Set(keys.filter(Boolean))].join(' ');
  await sh(`mkdir -p ${SETUP_PFAD}; rm -f ${SETUP_PFAD}/installer-stand.txt; echo 'funktionen=${f}' > ${SETUP_PFAD}/installer-stand.txt`);
  log('  Eingerichtete Funktionen gespeichert: ' + (f || 'keine'));
}
// Update: neue APK über die alte (adb install -r behält alle Einstellungen), dann nur die gewählten Funktionen übertragen.
// Wichtigste Zeile der adb-Ausgabe beim Installieren: Success bzw. die Fehlerzeile, nicht einfach die letzte
const installZeile = r => { const z = r.split('\n').map(x => x.trim()).filter(x => x && !/RemoteException/.test(x)); return z.find(x => /Failure|INSTALL_|error/i.test(x)) || z.pop() || 'keine Ausgabe von adb'; };
async function doUpdate() {
  log(`Launcher auf V${D.apk.version} aktualisieren`);
  const vorher = await instVer();
  const r = (await adb('-s', S.geraet, 'install', '-r', '@apk')).trim();
  log('  ' + installZeile(r));
  if (/INSTALL_FAILED_VERSION_DOWNGRADE/.test(r)) { logErr('  Die APK ist älter als die installierte Version. Zum Zurückgehen erst über „Wiederherstellen“ deinstallieren.'); return; }
  if (/INSTALL_FAILED_UPDATE_INCOMPATIBLE/.test(r)) { logErr('  Die APK ist anders signiert als der installierte Launcher. Erst über „Wiederherstellen“ den Launcher deinstallieren, dann erneut.'); return; }
  if (!/Success/.test(r)) { logErr('  Installation fehlgeschlagen.'); return; }
  const nachher = await instVer();
  log(`  Version: ${vorher || '?'} → ${nachher || '?'}`);
  await sh(`appops set ${LAUNCHER_PKG} SYSTEM_ALERT_WINDOW allow`);
  await sh(`appops set ${LAUNCHER_PKG} REQUEST_INSTALL_PACKAGES allow`); // Updates direkt am Fernseher
  await sh(`pm grant ${LAUNCHER_PKG} android.permission.ACCESS_FINE_LOCATION`);
  if ((await sh('settings get secure enabled_accessibility_services')).includes(A11Y)) await sh(`pm grant ${LAUNCHER_PKG} android.permission.WRITE_SECURE_SETTINGS`);
  const setup = { version: 1, config: {} };
  for (const k of S.updWahl) await addFunktionSetup(setup, k);
  if (await sendSetup(setup)) {
    // Dazu neue Funktionen, die keine Einrichtung brauchen
    const neuOhne = funktionenBis(nachher).filter(f => !SEITEN.includes(f.seite)).map(f => f.key);
    await writeStand(standNach(S.konfiguriert, [...S.updWahl, ...neuOhne]));
  }
}
async function doRestore() {
  const b = S.sicherungen[IN.backup], d = b ? '@sicher/' + b.name : null;
  if (IN.rHome || IN.rDel) {
    let pkg = LAUNCHER_PKG, dienst = A11Y;
    if (S.altLauncherDa && !S.launcherDa) { pkg = ALT_PKG; dienst = ALT_A11Y; }
    log('Startbildschirm zurücksetzen');
    await sh(`pm revoke ${pkg} android.permission.WRITE_SECURE_SETTINGS`);
    await sh(`am force-stop ${pkg}`);
    await a11yEntfernen(dienst);
    await sh(`cmd role remove-role-holder android.app.role.HOME ${pkg}`);
    let vorher = 'com.google.android.tvlauncher/.MainActivity';
    if (d) { const v = ((await lesen(d + '/startbildschirm.txt')) || '').trim(); if (v.includes('/') && !v.startsWith(LAUNCHER_PKG) && !v.startsWith(ALT_PKG)) vorher = v; }
    log(`  ${(await sh('cmd package set-home-activity ' + vorher)).trim()} (${vorher})`);
    if (IN.rDel) log('  Deinstallieren: ' + (await adb('-s', S.geraet, 'uninstall', pkg)).trim());
  }
  if (!d) return;
  if (IN.rApps) {
    log('Apps zurückholen');
    const alt = zeilen(await lesen(d + '/pakete-alle.txt')), jetzt = await liste('--user 0');
    for (const pk of alt.filter(p => !jetzt.includes(p))) {
      if (IN.rDel && pk === LAUNCHER_PKG) continue;
      log(`  ${pk}: ${(await sh('cmd package install-existing --user 0 ' + pk)).trim()}`);
    }
    const altAus = zeilen(await lesen(d + '/pakete-deaktiviert.txt'));
    for (const pk of (await liste('-d')).filter(p => !altAus.includes(p))) log(`  ${pk}: ${(await sh('pm enable --user 0 ' + pk)).trim()}`);
  }
  if (IN.rApk && b.apks) {
    log('Fehlende Apps aus APKs installieren');
    const jetzt = await liste('--user 0');
    for (const ad of b.apkListe || []) {
      if (jetzt.includes(ad.paket) || !ad.dateien.length) continue;
      const f = ad.dateien.map(x => `${d}/apks/${ad.paket}/${x}`);
      const r = f.length === 1 ? await adb('-s', S.geraet, 'install', f[0]) : await adb('-s', S.geraet, 'install-multiple', ...f);
      log(`  ${ad.paket}: ${r.trim().split('\n').pop()}`);
    }
  }
  if (IN.rSet) {
    const t = await lesen(d + '/einstellungen.txt');
    if (t) {
      log('Einstellungen zurücksetzen');
      for (const z of zeilen(t)) {
        const p = z.split('|'); if (p.length < 3) continue;
        const [ns, k] = p, val = p.slice(2).join('|');
        if (k.includes('accessibility') || k.startsWith('private_dns')) continue;   // regelt der Startbildschirm-Punkt bzw. setNetzUndZeit
        await sh(val === 'null' || !val ? `settings delete ${ns} ${k}` : `settings put ${ns} ${k} ${val}`);
        log(`  ${k} = ${val}`);
      }
    }
  }
}
async function runAll() {
  if (IN.running) return;
  IN.running = true; IN.log = []; render();
  api('log', { zeile: `=== Jellydroid Installer: ${IN.mode} auf ${S.modell} (${S.geraet}) ===` }).catch(() => { });
  try {
    const st = (await adb('-s', S.geraet, 'get-state')).trim();
    if (st !== 'device') { await adb('connect', S.geraet); await sleep(2000); }
    switch (IN.mode) {
      // Zuerst sichern, auch wenn der Schritt Sicherung in der Einrichtung am Ende steht
      case 'voll': await doSicherung(true); await doEntfernen(); await doLauncher(); break;
      case 'sicherung': await doSicherung(true); break;
      case 'update': await doSicherung(false); await doUpdate(); break;
      case 'restore': await doRestore(); break;
    }
    if (['voll', 'update'].includes(IN.mode)) await setNetzUndZeit();
    if (['voll', 'update'].includes(IN.mode) && S.launcherDa) await sh(`am start -n ${LAUNCHER_PKG}/.MainActivity`);
    const l = IN.log[IN.log.length - 1]; if (l && l.k === 'busy') l.k = 'ok';
    api('log', { zeile: '=== Fertig ===' }).catch(() => { });
    await ladePakete().catch(() => { });
  } catch (e) {
    logErr('Fehler: ' + e.message);
  } finally {
    IN.running = false; IN.done = true; render();
    if (!IN.log.some(l => l.k === 'err')) konfetti();
  }
}

// Kleines Konfetti nach erfolgreicher Einrichtung (etwa 2,5 s, entfällt bei reduzierter Bewegung)
function konfetti() {
  const w = document.getElementById('iwin'); if (!w || matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  const box = document.createElement('div'); box.className = 'iconf'; w.appendChild(box);
  const cols = ['#5FD39A', '#7AA7FF', '#FFD08A', '#FF8A80', '#C9A7FF', '#ffffff'];
  for (let i = 0; i < 90; i++) {
    const c = document.createElement('i'), x = 30 + Math.random() * 40, dx = (Math.random() - .5) * 900, up = 220 + Math.random() * 260;
    c.style.cssText = `left:${x}%;background:${cols[i % cols.length]};width:${6 + Math.random() * 5}px;height:${8 + Math.random() * 8}px;border-radius:${Math.random() < .3 ? '50%' : '2px'}`;
    c.animate([{ transform: 'translate(0,0) rotate(0)', opacity: 1 }, { transform: `translate(${dx * .6}px,${-up}px) rotate(${Math.random() * 360}deg)`, opacity: 1, offset: .35 },
      { transform: `translate(${dx}px,${380 + Math.random() * 200}px) rotate(${Math.random() * 900}deg)`, opacity: 0 }], { duration: 1800 + Math.random() * 900, easing: 'cubic-bezier(.2,.7,.4,1)', fill: 'forwards' });
    box.appendChild(c);
  }
  setTimeout(() => box.remove(), 3000);
}

/* ---------- Seite Sidebar: Raster wie im Launcher-Bearbeiten-Modus ---------- */
const SB_SYM = { ha: 'house', src: 'source', net: 'wifi', audio: 'speaker', air: 'airplay' };
const SB_SUB = { ha: 'Wohnzimmer · 2 an', src: 'Eingang wählen', net: 'Zuhause', audio: 'TV', air: 'An' };
const sbBogen = z => z === '1x2' ? 'M16 6V10A6 6 0 0 1 10 16H6' : 'M16 2V6A10 10 0 0 1 6 16H2';
function sbTile(id, dl) {
  const z = IN.sbSize[id], gr = z === '1x2' ? 17 : 21;
  return `<div class="qw z${z.replace('x', '')}" data-id="${id}"><div class="qt${z === '1x2' ? ' h' : ''}" tabindex="0" aria-label="${ie(SB_NAMEN[id])}" style="background:${id === 'air' ? 'var(--sQOn)' : 'var(--sQ)'};animation-delay:${dl}s">${ic(SB_SYM[id], gr)}<div style="min-width:0"><div class="n">${ie(SB_NAMEN[id])}</div><div class="s">${SB_SUB[id]}</div></div>
    <svg class="qrs" width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-linecap="round"><circle cx="10.5" cy="10.5" r="11" stroke="none"/><path d="${sbBogen(z)}"/></svg></div><span class="qdel">${ic('close', 11)}</span></div>`;
}
function sbBind() {
  const g = document.getElementById('isbg'); if (!g) return;
  // Andere Kacheln rutschen weich an ihren neuen Platz (FLIP)
  const flip = (mutate, skip) => {
    const ws = [...g.children], a = new Map(ws.map(w => [w, w.getBoundingClientRect()]));
    mutate();
    ws.forEach(w => {
      if (w === skip || !w.isConnected) return;
      const r = a.get(w), b = w.getBoundingClientRect(), dx = r.left - b.left, dy = r.top - b.top;
      if (Math.abs(dx) < .5 && Math.abs(dy) < .5) return;
      w.style.transition = 'none'; w.style.transform = `translate(${dx}px,${dy}px)`; void w.offsetWidth;
      w.style.transition = 'transform .3s cubic-bezier(.2,.8,.2,1)'; w.style.transform = '';
    });
  };
  const setZ = (w, z) => {
    IN.sbSize[w.dataset.id] = z; w.className = 'qw z' + z.replace('x', '') + (w.classList.contains('drag') ? ' drag' : '') + (w.dataset.sub ? ' sub' + w.dataset.sub : '');
    const t = w.firstElementChild; t.classList.toggle('h', z === '1x2');
    t.querySelector('.qrs path').setAttribute('d', sbBogen(z));
    const svg = t.querySelector('svg.i'); if (svg) { const gr = z === '1x2' ? 17 : 21; svg.setAttribute('width', gr); svg.setAttribute('height', gr); }
  };
  const hide = w => {
    IN.sbSize[w.dataset.id] = 'off'; w.style.transition = 'opacity .18s, transform .18s'; w.style.opacity = '0'; w.style.transform = 'scale(.9)';
    setTimeout(() => { flip(() => w.remove()); setTimeout(render, 320); }, 180);
  };
  const order = () => { IN.sbOrder = [...[...g.children].map(q => q.dataset.id), ...IN.sbOrder.filter(id => IN.sbSize[id] === 'off')]; };
  // Tastatur: Pfeile laufen X › Kachel › Griff (wie im Launcher), Enter auf X blendet aus, auf dem Griff nächste Größe
  const mark = (w, sub) => { g.querySelectorAll('.qw').forEach(q => { q.classList.remove('sub1', 'sub2'); delete q.dataset.sub; }); if (w && sub) { w.classList.add('sub' + sub); w.dataset.sub = sub; } };
  g.querySelectorAll('.qw').forEach(w => {
    const t = w.firstElementChild, x = w.querySelector('.qdel'), hdl = t.querySelector('.qrs');
    x.onpointerdown = e => e.stopPropagation();
    x.onclick = () => hide(w);
    t.onblur = () => mark(null);
    t.onkeydown = e => {
      const back = e.key === 'ArrowUp' || e.key === 'ArrowLeft', fwd = e.key === 'ArrowDown' || e.key === 'ArrowRight', sub = +(w.dataset.sub || 0);
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault(); e.stopPropagation();
        if (sub === 1) hide(w);
        else if (sub === 2) { const c = ['1x2', '2x2', '2x4'], z = c[(c.indexOf(IN.sbSize[w.dataset.id]) + 1) % 3]; flip(() => setZ(w, z), null); }
        return;
      }
      if (!back && !fwd) return;
      e.preventDefault();
      if (!sub) return mark(w, back ? 1 : 2);
      if ((sub === 1) !== back) return mark(w, 0);
      const ws = [...g.children], nb = ws[ws.indexOf(w) + (back ? -1 : 1)];
      if (nb) { nb.firstElementChild.focus(); mark(nb, back ? 2 : 1); }
    };
    // Größe: Bogen in der Ecke ziehen, die Kachel folgt der Maus und schnappt beim Loslassen ein
    hdl.onpointerdown = e => {
      e.stopPropagation(); e.preventDefault(); hdl.setPointerCapture(e.pointerId);
      const sx = e.clientX, sy = e.clientY, W0 = t.offsetWidth, H0 = t.offsetHeight, gw = g.clientWidth, col = (gw - 24) / 4, two = col * 2 + 8;
      t.classList.add('mv'); w.classList.add('drag');
      hdl.onpointermove = ev => {
        const wv = Math.max(two, Math.min(gw, W0 + ev.clientX - sx)), hv = Math.max(36, Math.min(80, H0 + ev.clientY - sy));
        t.style.flex = 'none'; t.style.width = wv + 'px'; t.style.height = hv + 'px';
        const z = wv > (two + gw) / 2 ? '2x4' : hv > 58 ? '2x2' : '1x2';
        if (z !== IN.sbSize[w.dataset.id]) flip(() => setZ(w, z), w);
      };
      hdl.onpointerup = () => {
        hdl.onpointermove = hdl.onpointerup = null;
        t.style.transition = 'width .22s cubic-bezier(.2,.8,.2,1), height .22s cubic-bezier(.2,.8,.2,1)';
        t.style.width = w.clientWidth + 'px'; t.style.height = w.clientHeight + 'px';
        setTimeout(() => { ['flex', 'width', 'height', 'transition'].forEach(p => t.style.removeProperty(p)); t.classList.remove('mv'); w.classList.remove('drag'); }, 240);
      };
    };
    // Verschieben: Kachel ziehen (ab 5 px), über einer anderen davor bzw. dahinter einsortieren
    t.onpointerdown = e => {
      if (e.button) return; e.preventDefault(); t.setPointerCapture(e.pointerId);
      const sx = e.clientX, sy = e.clientY; let on = false, last = null;
      const base = () => { const tr = w.style.transform; w.style.transform = ''; const r = w.getBoundingClientRect(); w.style.transform = tr; return r; };
      const b0 = base(), ox = sx - b0.left, oy = sy - b0.top;
      t.onpointermove = ev => {
        if (!on && Math.hypot(ev.clientX - sx, ev.clientY - sy) < 5) return;
        if (!on) { on = true; t.classList.add('mv'); w.classList.add('drag'); w.style.transition = 'none'; }
        const tgt = document.elementsFromPoint(ev.clientX, ev.clientY).map(el => el.closest && el.closest('#isbg > .qw')).find(q => q && q !== w);
        if (tgt && tgt !== last) { last = tgt; const ws = [...g.children]; flip(() => g.insertBefore(w, ws.indexOf(w) < ws.indexOf(tgt) ? tgt.nextSibling : tgt), w); }
        if (!tgt) last = null;
        const b = base();
        w.style.transform = `translate(${ev.clientX - ox - b.left}px,${ev.clientY - oy - b.top}px)`;
      };
      t.onpointerup = () => {
        t.onpointermove = t.onpointerup = null; if (!on) return;
        order();
        w.style.transition = 'transform .25s cubic-bezier(.2,.8,.2,1)'; w.style.transform = '';
        setTimeout(() => { w.style.transition = ''; t.classList.remove('mv'); w.classList.remove('drag'); }, 260);
      };
    };
  });
}

/* ---------- Vorbelegung aus gemerkten Eingaben ---------- */
function vorbelegen() {
  const m = M();
  IN.theme = Math.max(0, ['DARK', 'LIGHT', 'AUTO'].indexOf(m.theme || 'DARK'));
  IN.place = Math.min(+m.ort || 0, ORTE.length - 1);
  const sb = sbParse(m.sbKacheln); IN.sbOrder = sb.order; IN.sbSize = sb.size;
  IN.airplay = m.airplay !== false;
  IN.ha = m.ha !== false; IN.haBell = m.haPopup !== false;
  IN.maUse = m.maUse === true; IN.rcAuto = m.rcAuto === true;
  IN.seerrUser = m.seerrUser || ''; IN.seerrMode = m.seerrArt === 'lokal' ? 1 : 0;
}

/* ---------- Start ---------- */
// i-Erklärung: eine Blase direkt im body (Zeilen schneiden sonst ab), über bzw. unter dem Symbol
function tipShow(e) {
  const t = e.target.closest?.('.itip'); if (!t) return;
  let b = document.getElementById('itipg');
  if (!b) { b = document.createElement('div'); b.id = 'itipg'; b.className = 'itipb'; document.body.appendChild(b); }
  b.textContent = t.dataset.tip;
  const r = t.getBoundingClientRect(), w = 420, h = b.offsetHeight;
  const x = Math.max(12, Math.min(innerWidth - w - 12, r.left + r.width / 2 - w / 2));
  b.style.left = x + 'px'; b.style.top = (r.top - h - 10 > 12 ? r.top - h - 10 : r.bottom + 10) + 'px';
  b.classList.add('on');
}
function tipHide(e) { if (e.target.closest?.('.itip')) document.getElementById('itipg')?.classList.remove('on'); }
document.addEventListener('mouseover', tipShow);
document.addEventListener('focusin', tipShow);
document.addEventListener('mouseout', tipHide);
document.addEventListener('focusout', tipHide);
document.addEventListener('click', e => {
  const el = e.target.closest('#app [data-a]');
  if (!el && IN.dd && !e.target.closest('#app .idd')) { IN.dd = ''; render(); return; }
  if (!el || el.classList.contains('off') || el.classList.contains('busy')) return;
  e.stopPropagation(); act(el.dataset.a);
}, true);
document.addEventListener('keydown', e => {
  // Esc = Nein bei der Rückfrage bzw. schließt die Aufklappliste
  if (e.key === 'Escape' && (IN.ask || IN.dd)) { IN.ask = ''; IN.dd = ''; render(); return; }
  if (e.key !== 'Enter' && e.key !== ' ') return;
  const el = document.activeElement;
  if (el && el.tagName === 'INPUT' && e.key === 'Enter') { const b = el.closest('.ifr')?.querySelector('.pill'); if (b) { e.preventDefault(); act(b.dataset.a); } return; }
  if (!el || !el.matches('#app [data-a]') || el.classList.contains('off')) return;
  e.preventDefault(); act(el.dataset.a);
});
document.addEventListener('focusin', e => { if (e.target.matches && e.target.matches('#app [data-a]') && e.target.matches(':focus-visible')) e.target.classList.add('fo'); });
document.addEventListener('focusout', e => { if (e.target.matches && e.target.matches('#app [data-a]')) e.target.classList.remove('fo'); });
const mq = matchMedia('(prefers-color-scheme: light)');
IN.light = mq.matches; mq.addEventListener('change', () => { IN.light = mq.matches; render(); });
// Lebenszeichen: schließt sich das Fenster, beendet sich der Server kurz danach von selbst
setInterval(() => api('ping').catch(() => { }), 15000);
addEventListener('pagehide', () => { try { navigator.sendBeacon('/api/bye?t=' + encodeURIComponent(TOKEN)); } catch { } });

(async () => {
  try {
    D = await api('start');
    D.merk = D.merk || {};
    IN.ip = D.merk.ip || '';
    vorbelegen();
  } catch (e) { document.getElementById('app').textContent = 'Der Installer-Server antwortet nicht: ' + e.message; return; }
  render();
})();

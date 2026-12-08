/* ======================================================================
   Installer-Entwurf (Windows/Linux-GUI) nach der Designvorgabe der Werkstatt.
   Gleiche Bausteine wie im Launcher: Textknopf (.pill), Symbolknopf, Auswahl-Chip (.choice),
   Zeile (.crow mit .rv), Eingabefeld (.tin). Maus + Tastatur: Fokus per Tab = volle Fläche.
   Alle Daten sind Beispiele, keine echten Adressen (192.0.2.x, *.example).
   ====================================================================== */
const IN = {
  light: false, mode: null, flow: [], pos: -1, done: false, running: false, log: [],
  prep: [false, false, false, false],
  ip: '', pair: false, pairHost: '', pairCode: '', conn: 'idle', connMsg: '',
  backupApk: false,
  apps: null, expert: false, uninst: true, anim: true, risk: false,
  launcher: true, homeKey: true, avatar: '', theme: 0, place: 0, jfApp: 0,
  airplay: true, airName: 'Jellydroid',
  font: 0, fontFiles: [],
  sbKey: 'Menü (Standard)', sbLearn: '', sbSize: { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' }, sbOrder: ['ha', 'src', 'net', 'audio', 'air'],
  services: null, fav: true,
  jfUrl: '', jfMsg: '', jfCode: '', jfUser: '', jfLogin: 0, jfName: '', jfPw: '', seerrUrl: '', seerrMode: 0, seerrUser: '', seerrPw: '', seerrMsg: '',
  ha: true, haUrl: '', haTok: '', haMsg: '', haOk: false, haTv: 0, haBell: true, haBellEnt: 0, haDoor: 0,
  updFeat: null, backup: 0, rApps: true, rSet: true, rHome: false, rDel: false, rApk: false,
};
const IN_STEPS = { vorbereitung: 'Fernseher vorbereiten', verbindung: 'Verbinden', sicherung: 'Sicherung', bloatware: 'Apps entfernen', launcher: 'Launcher', airplay: 'AirPlay', schrift: 'Schrift', dienste: 'Streamingdienste', konten: 'Jellyfin und Seerr', homeassistant: 'Home Assistant', update: 'Update', sidebar: 'Sidebar', wiederherstellen: 'Wiederherstellen', ausfuehren: 'Ausführen' };
const IN_MODES = [
  ['voll', 'Geführte Einrichtung', 'Empfohlen', ['vorbereitung', 'verbindung', 'sicherung', 'bloatware', 'launcher', 'airplay', 'schrift', 'dienste', 'konten', 'homeassistant', 'sidebar', 'ausfuehren']],
  ['update', 'Launcher aktualisieren', '', ['verbindung', 'update', 'ausfuehren']],
  ['sicherung', 'Sicherung erstellen', '', ['verbindung', 'sicherung', 'ausfuehren']],
  ['restore', 'Wiederherstellen', '', ['verbindung', 'wiederherstellen', 'ausfuehren']],
];
// [Name wie am Fernseher, Paket, empfohlen (1) / nicht (0) / gesperrt (-1), Beschreibung aus daten/apps.tsv oder leer]
const IN_APPS = [
  ['Werbung und Daten', [['Usage Logger', 'org.droidtv.usagelogger', 1, 'Sendet Nutzungsstatistik an Philips/TP Vision.'], ['Top picks', 'org.droidtv.nettvrecommender', 1, 'Philips-Empfehlungen und Werbeflächen.'], ['Google Feedback', 'com.google.android.feedback', 1, 'Diagnose- und Feedback-Upload an Google.'], ['Demo Me', 'org.droidtv.demome', 1, 'Laden-Demomodus, im Wohnzimmer nutzlos.']]],
  ['Hersteller-Apps', [['Smart TV collection', 'org.droidtv.nettv.market', 1, 'App-Galerie mit beworbenen Apps.'], ['Alexa', 'org.droidtv.amazonalexa', 0, 'Sprachsteuerung über Amazon Alexa.'], ['DTS Play-Fi', 'com.dts.playfi.tv', 0, 'Multiroom-Audio für Play-Fi-Lautsprecher.']]],
  ['Google', [['YouTube', 'com.google.android.youtube.tv', 0, 'Offizielle YouTube-App mit Werbung. SmartTube ersetzt sie.'], ['Chromecast built-in', 'com.google.android.apps.mediashell', 0, 'Riskant: Streamen vom Handy auf den Fernseher geht danach nicht mehr.']]],
  ['Gesperrt', [['Philips TV-Registrierung', 'org.droidtv.welcome', -1, 'Ohne sie startet der Fernseher in einer Absturzschleife.'], ['Android TV Home', 'com.google.android.tvlauncher', -1, 'Bleibt als Rückfall, falls der Launcher fehlt.']]],
];
const IN_APPS_X = [['TP Vision Service', 'org.droidtv.tpvservice'], ['com.mediatek.wwtv.setupwizard', 'com.mediatek.wwtv.setupwizard']];
const IN_SERV = [['Netflix', 1, 1, 1], ['Disney+', 1, 1, 1], ['Prime Video', 1, 0, 0], ['WOW', 0, 0, 0], ['Joyn', 1, 0, 0], ['RTL+', 0, 0, 0], ['Apple TV+', 0, 0, 0], ['MagentaTV', 0, 0, 0], ['Paramount+', 0, 0, 0], ['Crunchyroll', 0, 0, 0], ['MUBI', 0, 0, 0]];
const IN_JFAPPS = ['Jellydroid', 'Plezy', 'Jellyfin'];
const IN_SB = { ha: 'Home Assistant', src: 'Quelle', net: 'WLAN', audio: 'Audioausgang', air: 'AirPlay' }, IN_SBZ = ['off', '1x2', '2x2', '2x4'], IN_SBDEF = { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' };
const IN_PLACES = ['Deutschland', 'Österreich', 'Schweiz', 'Niederlande', 'Dänemark'];
const IN_FEAT = [['Eigene Schrift (Standard: Inter)', '1.9'], ['Suche nach Filmen und Serien', '1.11']];
const IN_HA_TV = ['media_player.wohnzimmer_tv', 'media_player.philips_55', 'Keiner'];
const IN_HA_BELL = ['event.haustuer_klingel', 'event.ring_intercom_ding'];
const IN_HA_DOOR = ['button.haustuer_oeffnen', 'Keiner'];
const IN_BACKUPS = [['06.12.2026, 10:14', 'Philips 55PUS8007 · 143 Apps · APKs gesichert'], ['21.11.2026, 18:02', 'Philips 55PUS8007 · 139 Apps']];

const ie = esc;
const iRow = (act, l, right, cls = '') => `<div class="crow ${cls}" data-a="${act}" tabindex="0"><span class="l">${l}</span>${right}</div>`;
const iSw = (act, l, on, cls) => iRow(act, ie(l), `<span class="rv${on ? ' on' : ''}" style="min-width:56px">${on ? 'An' : 'Aus'}</span>`, cls);
const iNav = (act, l, v) => iRow(act, ie(l), `${v ? `<span class="v">${ie(v)}</span>` : ''}<span class="nav">${ic('chevR', 15)}</span>`);
const iStep = (act, l, v) => iRow(act, ie(l), `<span class="rv stp" style="min-width:150px"><i class="ia" data-a="${act}:-1">${ic('back', 12)}</i><span class="sv">${ie(v)}</span><i class="ia" data-a="${act}:1">${ic('chevR', 12)}</i></span>`);
const iBtn = (act, t, p, extra = '') => `<div class="pill${p ? ' p' : ''}${extra}" data-a="${act}" tabindex="0">${t}</div>`;
const iChips = (act, items, sel) => `<div class="cbox"><div class="r" style="flex-wrap:wrap">${items.map((t, i) => `<div class="choice${i === sel ? ' sel' : ''}" data-a="${act}:${i}" tabindex="0">${ie(t)}</div>`).join('')}</div></div>`;
const iField = (id, lab, val, ph = '', type = 'text', btn = '') => `<div class="ifl"><div class="tlab">${ie(lab)}</div><div class="ifr"><div class="tin" style="margin:0;flex:1"><input id="${id}" type="${type}" value="${ie(val)}" placeholder="${ie(ph)}" autocomplete="off" spellcheck="false"></div>${btn}</div></div>`;
const iNote = (t, kind = '') => `<div class="inote ${kind}">${t}</div>`;
const iSec = t => `<div class="sec">${ie(t)}</div>`;

function inPage(n) {
  const S = IN;
  switch (n) {
    case 'menue': return `<h1 class="ih">Was möchtest du tun?</h1><div class="icol">${IN_MODES.map(m => iNav('mode:' + m[0], m[1], m[2])).join('')}</div>`;
    case 'vorbereitung': {
      const t = ['Fernseher und PC im selben Heimnetz', 'Entwickleroptionen aktiv (7-mal auf „Build“ drücken)', 'USB- oder Netzwerk-Debugging eingeschaltet', 'IP-Adresse des Fernsehers bekannt'];
      return `<h1 class="ih">Fernseher vorbereiten</h1><div class="icol">${t.map((x, i) => iRow('prep:' + i, ie(x), `<span class="rv${S.prep[i] ? ' on' : ''}" style="min-width:76px">${S.prep[i] ? 'Erledigt' : 'Offen'}</span>`)).join('')}</div>`;
    }
    case 'verbindung': return `<h1 class="ih">Mit dem Fernseher verbinden</h1>
      ${iField('iIp', 'IP-Adresse und Port', S.ip, '192.0.2.50:5555', 'text', iBtn('scan', 'Im Netzwerk suchen'))}
      <div class="icol">${iSw('pair', 'Gerät verlangt einen Kopplungscode', S.pair)}</div>
      ${S.pair ? `<div class="igrid2">${iField('iPairHost', 'Kopplung: IP-Adresse und Port', S.pairHost, '192.0.2.50:37123')}${iField('iPairCode', 'Code', S.pairCode, '6 Ziffern', 'text', iBtn('pairgo', 'Koppeln'))}</div>` : ''}
      <div class="irow">${iBtn('connect', S.conn === 'busy' ? 'Verbinde …' : 'Verbinden', true)}</div>
      ${S.connMsg ? iNote(ie(S.connMsg), S.conn === 'ok' ? 'ok' : S.conn === 'err' ? 'err' : '') : ''}
      ${S.conn === 'ok' ? `<div class="idev"><b>Philips 55PUS8007</b><span>Android 11 · 143 Apps installiert</span></div>` : ''}`;
    case 'sicherung': return `<h1 class="ih">Sicherung</h1>${iSec('Gesichert wird')}
      <div class="ilist"><div>Liste aller installierten, deaktivierten und System-Apps</div><div>Einstellungen: Privates DNS, Animationen, Bedienungshilfen</div><div>Aktiver Startbildschirm</div><div>Modell und Firmware-Stand</div></div>
      <div class="icol">${iSw('bapk', 'Play-Store-Apps zusätzlich als APK sichern', S.backupApk)}</div><div class="imuted">Speicherort: Dokumente › Jellydroid › sicherung</div>`;
    case 'bloatware': {
      if (!S.apps) S.apps = {};
      return `<h1 class="ih">Vorinstallierte Apps entfernen</h1>${iNote('Auf eigene Gefahr: Das Entfernen kann Funktionen des Fernsehers beeinträchtigen. Über „Wiederherstellen“ kommt alles zurück.', 'warn')}
      <div class="irow">${iBtn('appsRec', 'Empfohlene auswählen')}${iBtn('appsNone', 'Keine')}</div>
      ${IN_APPS.map(([g, list]) => iSec(g) + `<div class="icol">${list.map(([nm, pk, rec, d]) => rec < 0
        ? iRow('', `${ie(nm)}<small>${ie(d)}</small>`, `<span class="rv" style="min-width:96px;opacity:.55">Gesperrt</span>`, 'locked')
        : iRow('app:' + pk, `${ie(nm)}<small>${ie(d)}</small>`, `<span class="rv${S.apps[pk] ? ' on' : ''}" style="min-width:96px">${S.apps[pk] ? 'Entfernen' : 'Bleibt'}</span>`)).join('')}</div>`).join('')}
      <div class="icol">${iSw('expert', 'Weitere Pakete anzeigen (Experten)', S.expert)}</div>
      ${S.expert ? iSec('Weitere Pakete') + `<div class="icol">${IN_APPS_X.map(([nm, pk]) => iRow('app:' + pk, `${ie(nm)}<small>Keine Beschreibung bekannt · ${pk}</small>`, `<span class="rv${S.apps[pk] ? ' on' : ''}" style="min-width:96px">${S.apps[pk] ? 'Entfernen' : 'Bleibt'}</span>`)).join('')}</div>` : ''}
      ${iSec('Vorgehen')}${iChips('uninst', ['Für meinen Benutzer entfernen', 'Nur deaktivieren'], S.uninst ? 0 : 1)}
      <div class="icol">${iSw('anim', 'Animationen verkürzen', S.anim)}${iSw('risk', 'Hinweis gelesen, ich entferne auf eigene Gefahr', S.risk)}</div>`;
    }
    case 'launcher': return `<h1 class="ih">Eigener Launcher</h1><div class="icol">${iRow('', 'Version', '<span class="v">Jellydroid V1.20</span>')}${iSw('home', 'Home-Taste auf den Launcher legen', S.homeKey)}</div>
      ${iField('iAvatar', 'Profilbild', S.avatar, 'Kein Bild', 'text', iBtn('pickAv', 'Bild wählen') + (S.avatar ? iBtn('clrAv', 'Leeren') : ''))}
      ${iSec('Design')}${iChips('theme', ['Dunkel', 'Hell', 'Dynamisch'], S.theme)}
      ${S.theme === 2 ? `<div class="icol">${iStep('place', 'Standort für „Dynamisch“', IN_PLACES[S.place])}</div>` : ''}
      ${iSec('Abspielen mit')}${iChips('jfapp', IN_JFAPPS, S.jfApp)}
      ${S.jfApp === 1 ? `<div class="irow">${iBtn('plezy', 'Plezy im Play Store öffnen')}</div>` : ''}`;
    case 'airplay': return `<h1 class="ih">AirPlay</h1><div class="icol">${iSw('airplay', 'Bildschirmsynchronisierung vom iPhone, iPad oder Mac', S.airplay)}</div>
      ${S.airplay ? iField('iAir', 'Name auf dem iPhone', S.airName) : ''}`;
    case 'schrift': return `<h1 class="ih">Schrift</h1>${iChips('font', ['Inter (Standard)', 'Eigene Schrift'], S.font)}
      ${S.font === 1 ? `${iSec('Dateien (TTF oder OTF)')}<div class="icol">${S.fontFiles.length ? S.fontFiles.map(f => iRow('', ie(f), '<span class="v">wird übertragen</span>')).join('') : '<div class="imuted">Noch keine Datei gewählt</div>'}</div><div class="irow">${iBtn('pickFont', 'Dateien wählen')}${S.fontFiles.length ? iBtn('clrFont', 'Leeren') : ''}</div>` : ''}`;
    case 'sidebar': {
      const dl = (-(performance.now() / 1000 % 1.4)).toFixed(3);
      const tiles = S.sbOrder.filter(id => S.sbSize[id] !== 'off').map(id => inSbTile(id, dl)).join('');
      const hid = S.sbOrder.filter(id => S.sbSize[id] === 'off');
      return `<h1 class="ih">Sidebar</h1><div class="isb"><div class="isbprev isbed"><div class="qgrid edit" id="isbg">${tiles}</div>
        ${hid.length ? `<div class="isbadd">${hid.map(id => iBtn('sbAdd:' + id, `<span class="pic l">${ic('plus', 14)}</span>${IN_SB[id]}`)).join('')}</div>` : ''}</div>
        <div><div class="isbhint">Kachel ziehen zum Verschieben, Ecke ziehen für die Größe, X blendet aus.</div>
        ${iSec('Taste')}<div class="icol">${iRow('', 'Sidebar öffnen mit', `<span class="v">${ie(S.sbKey)}</span>`)}</div>
        <div class="irow">${iBtn('sbLearn', 'Taste anlernen', true)}${iBtn('sbStd', 'Standard')}</div>${S.sbLearn ? iNote(ie(S.sbLearn), S.sbLearn.startsWith('Angelernt') ? 'ok' : '') : ''}</div></div>`;
    }
    case 'dienste': {
      if (!S.services) S.services = IN_SERV.map(s => ({ n: s[0], inst: !!s[1], use: !!s[1], neu: !!s[2], direct: !!s[3] }));
      return `<h1 class="ih">Streamingdienste</h1><div class="ithead"><span>Am Fernseher installiert</span><span>Nutze ich</span><span>Neu bei</span></div>
      <div class="icol">${S.services.map((s, i) => s.inst ? `<div class="crow isv" data-a="svc:${i}" tabindex="0"><span class="l">${ie(s.n)}${s.direct ? '<small>öffnet Titel direkt</small>' : ''}</span><span class="rv${s.use ? ' on' : ''}" data-a="svc:${i}" style="min-width:56px">${s.use ? 'An' : 'Aus'}</span><span class="rv${s.neu ? ' on' : ''}" data-a="neu:${i}" style="min-width:56px">${s.neu ? 'An' : 'Aus'}</span></div>` : '').join('')}</div>
      <div class="icol">${iSw('fav', 'Favoritenleiste aus Jellyfin-App und Diensten zusammenstellen', S.fav)}</div>`;
    }
    case 'konten': return `<h1 class="ih">Jellyfin und Seerr</h1>${iSec('Jellyfin')}
      ${iField('iJf', 'Server-Adresse', S.jfUrl, 'https://mediathek.example', 'text', iBtn('jfTest', 'Server prüfen'))}
      ${iChips('jfLogin', ['Quick Connect', 'Benutzer und Passwort'], S.jfLogin)}
      ${S.jfLogin === 0 ? `<div class="irow">${iBtn('qc', S.jfCode ? 'Neuen Code holen' : 'Code anzeigen', true)}</div>
      ${S.jfCode ? `<div class="icode"><span>${S.jfCode}</span><em>In Jellyfin unter Profil › Quick Connect eingeben</em></div>` : ''}`
      : `<div class="igrid2">${iField('iJn', 'Benutzer', S.jfName)}${iField('iJp', 'Passwort', S.jfPw, '', 'password', iBtn('jfGo', 'Anmelden', true))}</div>`}
      ${S.jfMsg ? iNote(ie(S.jfMsg), S.jfUser ? 'ok' : '') : ''}
      ${iSec('Seerr')}${iField('iSeerr', 'Adresse', S.seerrUrl, 'https://anfragen.example')}
      ${iChips('seerrMode', ['Mit Jellyfin-Konto', 'Mit Seerr-Konto (E-Mail)'], S.seerrMode)}
      <div class="igrid2">${iField('iSu', 'Benutzer', S.seerrUser)}${iField('iSp', 'Passwort', S.seerrPw, '', 'password', iBtn('seerrGo', 'Anmelden'))}</div>${S.seerrMsg ? iNote(ie(S.seerrMsg), 'ok') : ''}`;
    case 'homeassistant': return `<h1 class="ih">Home Assistant</h1><div class="icol">${iSw('ha', 'Home Assistant in der Sidebar', S.ha)}</div>
      ${S.ha ? `${iField('iHa', 'Adresse', S.haUrl, 'http://homeassistant.local:8123', 'text', iBtn('haScan', 'Im Netzwerk suchen') + iBtn('haLogin', 'Im Browser anmelden', true))}
      ${iField('iHaTok', 'Oder langlebiger Token', S.haTok, '', 'password', iBtn('haTokGo', 'Token prüfen'))}${S.haMsg ? iNote(ie(S.haMsg), S.haOk ? 'ok' : '') : ''}
      ${S.haOk ? `${iSec('Fernseher und Klingel')}<div class="icol">${iStep('haTv', 'Fernseher', IN_HA_TV[S.haTv])}${iSw('haBell', 'Hinweis am Fernseher, wenn es klingelt', S.haBell)}${S.haBell ? iStep('haBellEnt', 'Klingel', IN_HA_BELL[S.haBellEnt]) + iStep('haDoor', 'Türöffner', IN_HA_DOOR[S.haDoor]) : ''}</div>` : ''}` : ''}`;
    case 'update': {
      if (!S.updFeat) S.updFeat = IN_FEAT.map(() => true);
      return `<h1 class="ih">Launcher aktualisieren</h1><div class="icol">${iRow('', 'Installiert', '<span class="v">V1.8</span>')}${iRow('', 'Neu', '<span class="v">V1.20</span>')}</div>

      ${iSec('Jetzt einrichten')}<div class="icol">${IN_FEAT.map((f, i) => iRow('feat:' + i, `${ie(f[0])}<small>ab V${f[1]}</small>`, `<span class="rv${S.updFeat[i] ? ' on' : ''}" style="min-width:56px">${S.updFeat[i] ? 'An' : 'Aus'}</span>`)).join('')}</div>`;
    }
    case 'wiederherstellen': return `<h1 class="ih">Wiederherstellen</h1>${iSec('Sicherung')}
      <div class="icol">${IN_BACKUPS.map((b, i) => iRow('bk:' + i, `${b[0]}<small>${b[1]}</small>`, `<span class="rv${S.backup === i ? ' on' : ''}" style="min-width:84px">${S.backup === i ? 'Gewählt' : 'Wählen'}</span>`)).join('')}</div>
      ${iSec('Zurückholen')}<div class="icol">${iSw('rApps', 'Entfernte und deaktivierte Apps zurückholen', S.rApps)}${iSw('rSet', 'Einstellungen zurücksetzen (Animationen)', S.rSet)}${iSw('rHome', 'Startbildschirm zurück auf Android TV', S.rHome)}${iSw('rDel', 'Eigenen Launcher deinstallieren', S.rDel)}${iSw('rApk', 'Fehlende Play-Store-Apps aus APKs neu installieren', S.rApk)}</div>`;
    case 'ausfuehren': return `<h1 class="ih">${S.done ? 'Fertig' : S.running ? 'Wird ausgeführt' : 'Zusammenfassung'}</h1>
      ${!S.running && !S.done ? `<div class="ilist">${inPlan().map(x => `<div>${ie(x)}</div>`).join('')}</div><div class="irow">${iBtn('run', 'Jetzt ausführen', true)}${iBtn('folder', 'Sicherungsordner öffnen')}</div>` : ''}
      ${S.log.length ? `<div class="ilog">${S.log.map(l => `<div class="${l[1]}"><span class="pd"></span>${ie(l[0])}</div>`).join('')}</div>` : ''}
      ${S.done ? `<div class="irow">${iBtn('folder', 'Sicherungsordner öffnen')}${iBtn('menu', 'Zum Hauptmenü', true)}</div>` : ''}`;
  }
  return '';
}
function inPlan() {
  const S = IN, f = S.flow, out = [];
  if (f.includes('sicherung')) out.push('Sicherung erstellen' + (S.backupApk ? ', mit APKs' : ''));
  if (f.includes('bloatware')) { const n = Object.values(S.apps || {}).filter(Boolean).length; out.push(`${n} Apps ${S.uninst ? 'entfernen' : 'deaktivieren'}` + (S.anim ? ', Animationen verkürzen' : '')); }
  if (f.includes('launcher')) out.push('Jellydroid V1.20 installieren' + (S.homeKey ? ', Home-Taste umlegen' : '') + ', abspielen mit ' + IN_JFAPPS[S.jfApp]);
  if (f.includes('update')) out.push('Launcher von V1.8 auf V1.20 aktualisieren, Einstellungen bleiben');
  if (f.includes('airplay')) out.push(S.airplay ? `AirPlay an als „${S.airName}“` : 'AirPlay aus');
  if (f.includes('schrift')) out.push(S.font ? 'Eigene Schrift übertragen' : 'Schrift Inter');
  if (f.includes('dienste')) out.push(`${(S.services || []).filter(s => s.use).length} Streamingdienste übernehmen`);
  if (f.includes('konten')) out.push(S.jfUser ? `Jellyfin als ${S.jfUser}` : 'Jellyfin später im Launcher anmelden');
  if (f.includes('sidebar')) out.push(`Sidebar mit ${S.sbOrder.filter(id => S.sbSize[id] !== 'off').map(id => IN_SB[id]).join(', ')}`);
  if (f.includes('homeassistant')) out.push(S.ha && S.haOk ? 'Home Assistant einrichten' : 'Home Assistant überspringen');
  if (f.includes('wiederherstellen')) out.push(`Sicherung vom ${IN_BACKUPS[S.backup][0]} zurückspielen`);
  return out.length ? out : ['Nichts zu tun'];
}
function inCanNext(n) {
  const S = IN;
  if (n === 'vorbereitung') return S.prep.every(Boolean);
  if (n === 'verbindung') return S.conn === 'ok';
  if (n === 'bloatware') return S.risk;
  return true;
}
function renderInst() {
  const S = IN, root = $('#inst'); if (!root) return;
  const page = S.pos < 0 ? 'menue' : S.flow[S.pos];
  const nav = S.pos < 0 ? '' : S.flow.map((n, i) => i < S.pos && !S.running ? `<div class="istep done" data-a="jump:${i}" tabindex="0"><span class="pd"></span>${IN_STEPS[n]}</div>` : `<div class="istep ${i < S.pos ? 'done' : i === S.pos ? 'cur' : ''}"><span class="pd"></span>${IN_STEPS[n]}</div>`).join('');
  const last = S.pos === S.flow.length - 1;
  root.innerHTML = `<div class="iwrap"><div class="iwin${S.light ? ' light' : ''}" id="iwin">
    <div class="ititle"><span>Jellydroid Installer</span><i></i><i></i><i></i></div>
    <div class="ibody"><aside class="iside"><div class="ilogo">Jellydroid</div>${nav}</aside>
      <main class="imain" id="imain">${inPage(page)}</main></div>
    <footer class="ifoot">${S.pos >= 0 && !S.running ? iBtn('menu', 'Hauptmenü') : '<span></span>'}<div class="irow" style="margin:0">
      ${S.pos > 0 && !S.done && !S.running ? iBtn('back', `<span class="pic l">${ic('back', 14)}</span>Zurück`) : ''}
      ${S.pos >= 0 && !last ? iBtn('next', `Weiter<span class="pic r">${ic('chevR', 14)}</span>`, true, inCanNext(page) ? '' : ' off') : ''}</div></footer>
  </div></div>
  <div class="ikeys"><div class="mode" role="tablist" aria-label="Design"><button id="iDark" aria-selected="${!S.light}">Dunkel</button><button id="iLight" aria-selected="${S.light}">Hell</button></div>
  <span>Maus oder Tab und Enter · Fenster 1040 × 720 · Beispieldaten</span></div>`;
  $('#iDark').onclick = () => { S.light = false; renderInst(); };
  $('#iLight').onclick = () => { S.light = true; renderInst(); };
  root.querySelectorAll('input').forEach(inp => inp.addEventListener('input', () => inInput(inp.id, inp.value)));
  fitInst();
  if (page === 'sidebar') inSbBind();
}
function fitInst() {
  const w = $('#iwin'), wrap = w && w.parentElement; if (!w) return;
  const sc = Math.min(1, wrap.clientWidth / 1040, (window.innerHeight - 150) / 720);
  w.style.transform = `scale(${Math.max(sc, .3)})`; wrap.style.height = (720 * Math.max(sc, .3)) + 'px';
}
window.addEventListener('resize', () => { if (mode === 'installer') fitInst(); });
function inInput(id, v) {
  const map = { iIp: 'ip', iPairHost: 'pairHost', iPairCode: 'pairCode', iJn: 'jfName', iJp: 'jfPw', iAvatar: 'avatar', iAir: 'airName', iJf: 'jfUrl', iSeerr: 'seerrUrl', iSu: 'seerrUser', iSp: 'seerrPw', iHa: 'haUrl', iHaTok: 'haTok' };
  if (map[id]) IN[map[id]] = v;
}
function inGo(pos) { IN.pos = pos; renderInst(); const m = $('#imain'); if (m) m.scrollTop = 0; }
function inAct(a) {
  const S = IN, [k, v] = a.split(':'), n = v != null ? +v : null, later = (ms, f) => setTimeout(() => { f(); if (mode === 'installer') renderInst(); }, ms);
  if (k === 'sbAdd') { S.sbSize[v] = IN_SBDEF[v]; return renderInst(); }
  switch (k) {
    case 'mode': { const m = IN_MODES.find(x => x[0] === v); S.mode = v; S.flow = m[3].slice(); S.done = false; S.running = false; S.log = []; inGo(0); return; }
    case 'menu': S.pos = -1; S.done = false; S.running = false; S.log = []; break;
    case 'back': return inGo(Math.max(0, S.pos - 1));
    case 'next': if (inCanNext(S.flow[S.pos])) return inGo(S.pos + 1); return;
    case 'prep': S.prep[n] = !S.prep[n]; break;
    case 'scan': S.connMsg = 'Suche Geräte mit offenem ADB-Port …'; S.conn = 'idle'; later(900, () => { S.ip = '192.0.2.50:5555'; S.connMsg = 'Gefunden: 192.0.2.50:5555. Klicke auf Verbinden.'; }); break;
    case 'pair': S.pair = !S.pair; break;
    case 'pairgo': S.connMsg = 'Gekoppelt. Suche den Verbindungs-Port …'; later(800, () => { S.ip = (S.pairHost.split(':')[0] || '192.0.2.50') + ':41235'; S.connMsg = 'Gekoppelt. Port gefunden, jetzt Verbinden.'; }); break;
    case 'connect': if (!S.ip) { S.conn = 'err'; S.connMsg = 'Bitte IP-Adresse und Port eingeben oder suchen lassen.'; break; }
      S.conn = 'busy'; S.connMsg = 'Bitte am Fernseher „Immer von diesem Computer zulassen“ anhaken und OK drücken …'; later(1400, () => { S.conn = 'ok'; S.connMsg = 'Verbunden.'; }); break;
    case 'bapk': S.backupApk = !S.backupApk; break;
    case 'appsRec': IN_APPS.forEach(([, l]) => l.forEach(([, pk, r]) => { if (r >= 0) S.apps[pk] = r === 1; })); break;
    case 'appsNone': S.apps = {}; break;
    case 'app': S.apps[v] = !S.apps[v]; break;
    case 'uninst': S.uninst = n === 0; break;
    case 'anim': S.anim = !S.anim; break;
    case 'risk': S.risk = !S.risk; break;
    case 'home': S.homeKey = !S.homeKey; break;
    case 'pickAv': S.avatar = 'profilbild.jpg'; break;
    case 'clrAv': S.avatar = ''; break;
    case 'theme': S.theme = n; break;
    case 'place': S.place = (S.place + (n || 1) + IN_PLACES.length) % IN_PLACES.length; break;
    case 'jfapp': S.jfApp = n; break;
    case 'plezy': toastI('Öffnet Plezy im Play Store am Fernseher'); return;
    case 'airplay': S.airplay = !S.airplay; break;
    case 'font': S.font = n; break;
    case 'pickFont': S.fontFiles = ['MeineSchrift-Regular.ttf', 'MeineSchrift-SemiBold.ttf', 'MeineSchrift-Bold.ttf']; break;
    case 'clrFont': S.fontFiles = []; break;
    case 'sbLearn': S.sbLearn = 'Jetzt die gewünschte Taste auf der Fernbedienung drücken …'; later(1500, () => { S.sbKey = 'Taste 82 (Menü)'; S.sbLearn = 'Angelernt. Wird beim Ausführen übertragen.'; }); break;
    case 'sbStd': S.sbKey = 'Menü (Standard)'; S.sbLearn = ''; break;
    case 'svc': S.services[n].use = !S.services[n].use; break;
    case 'neu': S.services[n].neu = !S.services[n].neu; break;
    case 'fav': S.fav = !S.fav; break;
    case 'jfTest': S.jfMsg = S.jfUrl ? 'Gefunden: Mediathek (Jellyfin 10.11). Quick Connect: an' : 'Bitte Server-Adresse eingeben.'; break;
    case 'qc': S.jfCode = String(100000 + Math.floor(Math.random() * 900000)).replace(/(\d{3})(\d{3})/, '$1 $2'); S.jfMsg = ''; S.jfUser = '';
      later(3500, () => { if (S.jfCode) { S.jfCode = ''; S.jfUser = 'Max'; S.jfMsg = 'Angemeldet als Max'; } }); break;
    case 'seerrMode': S.seerrMode = n; break;
    case 'jfLogin': S.jfLogin = n; S.jfCode = ''; break;
    case 'jfGo': S.jfUser = S.jfName || 'Max'; S.jfMsg = `Angemeldet als ${S.jfUser}`; S.jfPw = ''; break;
    case 'expert': S.expert = !S.expert; break;
    case 'jump': if (n < S.pos && !S.running) return inGo(n); return;
    case 'seerrGo': S.seerrMsg = `Angemeldet als ${S.seerrUser || 'Max'}.`; S.seerrPw = ''; break;
    case 'ha': S.ha = !S.ha; break;
    case 'haScan': S.haMsg = 'Suche Home Assistant im Netzwerk …'; later(900, () => { S.haUrl = 'http://homeassistant.local:8123'; S.haMsg = 'Gefunden. Jetzt im Browser anmelden.'; }); break;
    case 'haLogin': S.haMsg = 'Bitte im Browser bei Home Assistant anmelden …'; later(1500, () => { S.haOk = true; S.haMsg = 'Angemeldet. Fernseher und Klingel unten auswählen.'; }); break;
    case 'haTokGo': S.haOk = true; S.haMsg = 'Token gültig. Fernseher und Klingel unten auswählen.'; break;
    case 'haTv': S.haTv = (S.haTv + (n || 1) + IN_HA_TV.length) % IN_HA_TV.length; break;
    case 'haBell': S.haBell = !S.haBell; break;
    case 'haBellEnt': S.haBellEnt = (S.haBellEnt + (n || 1) + IN_HA_BELL.length) % IN_HA_BELL.length; break;
    case 'haDoor': S.haDoor = (S.haDoor + (n || 1) + IN_HA_DOOR.length) % IN_HA_DOOR.length; break;
    case 'feat': S.updFeat[n] = !S.updFeat[n]; break;
    case 'bk': S.backup = n; break;
    case 'rApps': case 'rSet': case 'rHome': case 'rDel': case 'rApk': S[k] = !S[k]; break;
    case 'folder': toastI('Öffnet den Sicherungsordner im Explorer'); return;
    case 'run': {
      S.running = true; S.log = [];
      const steps = inPlan(); let i = 0;
      const tick = () => { if (mode !== 'installer' && i > 0) { /* läuft weiter */ }
        if (i > 0) S.log[i - 1][1] = 'ok';
        if (i < steps.length) { S.log.push([steps[i], 'busy']); i++; setTimeout(tick, 700); }
        else { S.log.push(['Launcher meldet: Einrichtung ok', 'ok']); S.running = false; S.done = true; }
        if (mode === 'installer') renderInst();
      };
      tick(); return;
    }
    default: return;
  }
  renderInst();
}
function toastI(t) { const w = $('#iwin'); if (!w) return; const d = document.createElement('div'); d.className = 'itoast'; d.textContent = t; w.appendChild(d); setTimeout(() => d.remove(), 2200); }
document.addEventListener('click', e => {
  if (mode !== 'installer') return;
  const el = e.target.closest('#inst [data-a]'); if (!el || el.classList.contains('off')) return;
  e.stopPropagation(); inAct(el.dataset.a);
}, true);
document.addEventListener('keydown', e => {
  if (mode !== 'installer' || (e.key !== 'Enter' && e.key !== ' ')) return;
  const el = document.activeElement; if (!el || !el.matches('#inst [data-a]') || el.classList.contains('off')) return;
  e.preventDefault(); const a = el.dataset.a; inAct(a);
  requestAnimationFrame(() => { const again = document.querySelector(`#inst [data-a="${a}"]`); if (again) again.focus(); });
});
document.addEventListener('focusin', e => { if (mode === 'installer' && e.target.matches('#inst [data-a]') && e.target.matches(':focus-visible')) e.target.classList.add('fo'); });
document.addEventListener('focusout', e => { if (e.target.matches && e.target.matches('#inst [data-a]')) e.target.classList.remove('fo'); });
window._IN = IN; window._inGo = inGo; // nur für die Playwright-Prüfung

/* Sidebar-Seite: Raster wie im Launcher-Bearbeiten-Modus, mit der Maus bedienbar */
function inSbTile(id, dl) {
  const z = IN.sbSize[id], icn = id === 'net' ? wifi(z === '1x2' ? 17 : 21, 4) : ic({ ha: 'house', src: 'source', audio: 'speaker', air: 'airplay' }[id], z === '1x2' ? 17 : 21);
  const sub = { ha: 'Wohnzimmer · 2 an', src: 'Eingang wählen', net: 'Zuhause', audio: 'TV', air: 'An' }[id];
  return `<div class="qw z${z.replace('x', '')}" data-id="${id}"><div class="qt${z === '1x2' ? ' h' : ''}" style="background:${id === 'air' ? 'var(--sQOn)' : 'var(--sQ)'};animation-delay:${dl}s">${icn}<div style="min-width:0"><div class="n">${IN_SB[id]}</div><div class="s">${sub}</div></div>
    <svg class="qrs" width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-linecap="round"><circle cx="10.5" cy="10.5" r="11" stroke="none"/><path d="${z === '1x2' ? 'M16 6V10A6 6 0 0 1 10 16H6' : 'M16 2V6A10 10 0 0 1 6 16H2'}"/></svg></div><span class="qdel">${ic('close', 11)}</span></div>`;
}
function inSbBind() {
  const S = IN, g = $('#isbg'); if (!g) return;
  const sc = () => $('#iwin').getBoundingClientRect().width / 1040;
  const flip = (mutate, skip) => {
    const ws = [...g.children], a = new Map(ws.map(w => [w, w.getBoundingClientRect()]));
    mutate();
    ws.forEach(w => { if (w === skip || !w.isConnected) return; const r = a.get(w), b = w.getBoundingClientRect(), k = sc(), dx = (r.left - b.left) / k, dy = (r.top - b.top) / k;
      if (Math.abs(dx) < .5 && Math.abs(dy) < .5) return;
      w.style.transition = 'none'; w.style.transform = `translate(${dx}px,${dy}px)`; void w.offsetWidth;
      w.style.transition = 'transform .3s cubic-bezier(.2,.8,.2,1)'; w.style.transform = ''; });
  };
  const setZ = (w, z) => { const id = w.dataset.id; S.sbSize[id] = z; w.className = 'qw z' + z.replace('x', ''); const t = w.firstElementChild; t.classList.toggle('h', z === '1x2');
    t.querySelector('.qrs path').setAttribute('d', z === '1x2' ? 'M16 6V10A6 6 0 0 1 10 16H6' : 'M16 2V6A10 10 0 0 1 6 16H2');
    const svg = t.querySelector('svg.i'); if (svg) { svg.setAttribute('width', z === '1x2' ? 17 : 21); svg.setAttribute('height', z === '1x2' ? 17 : 21); } };
  g.querySelectorAll('.qw').forEach(w => {
    const t = w.firstElementChild, x = w.querySelector('.qdel'), hdl = t.querySelector('.qrs');
    x.onpointerdown = e => e.stopPropagation();
    x.onclick = () => { S.sbSize[w.dataset.id] = 'off'; w.style.transition = 'opacity .18s, transform .18s'; w.style.opacity = '0'; w.style.transform = 'scale(.9)';
      setTimeout(() => { flip(() => w.remove()); setTimeout(renderInst, 320); }, 180); };
    hdl.onpointerdown = e => {
      e.stopPropagation(); e.preventDefault(); hdl.setPointerCapture(e.pointerId);
      const k = sc(), sx = e.clientX, sy = e.clientY, W0 = t.offsetWidth, H0 = t.offsetHeight, gw = g.clientWidth, col = (gw - 24) / 4, two = col * 2 + 8;
      t.classList.add('mv'); w.classList.add('drag');
      hdl.onpointermove = ev => {
        const wv = Math.max(two, Math.min(gw, W0 + (ev.clientX - sx) / k)), hv = Math.max(36, Math.min(80, H0 + (ev.clientY - sy) / k));
        t.style.flex = 'none'; t.style.width = wv + 'px'; t.style.height = hv + 'px';
        const z = wv > (two + gw) / 2 ? '2x4' : hv > 58 ? '2x2' : '1x2';
        if (z !== S.sbSize[w.dataset.id]) flip(() => setZ(w, z), w);
      };
      hdl.onpointerup = () => {
        hdl.onpointermove = hdl.onpointerup = null; t.style.transition = 'width .22s cubic-bezier(.2,.8,.2,1), height .22s cubic-bezier(.2,.8,.2,1)';
        t.style.width = w.clientWidth + 'px'; t.style.height = w.clientHeight + 'px';
        setTimeout(() => { t.style.cssText = t.style.cssText.replace(/(^|;)\s*(flex|width|height|transition)[^;]*/g, ''); t.classList.remove('mv'); w.classList.remove('drag'); }, 240);
      };
    };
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
        const b = base(), k = sc();
        w.style.transform = `translate(${(ev.clientX - ox - b.left) / k}px,${(ev.clientY - oy - b.top) / k}px)`;
      };
      t.onpointerup = () => {
        t.onpointermove = t.onpointerup = null; if (!on) return;
        S.sbOrder = [...[...g.children].map(q => q.dataset.id), ...S.sbOrder.filter(id => S.sbSize[id] === 'off')];
        w.style.transition = 'transform .25s cubic-bezier(.2,.8,.2,1)'; w.style.transform = '';
        setTimeout(() => { w.style.transition = ''; t.classList.remove('mv'); w.classList.remove('drag'); }, 260);
      };
    };
  });
}

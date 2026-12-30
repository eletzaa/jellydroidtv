/* ======================================================================
   Installer-Entwurf (Windows/Linux-GUI) nach der Designvorgabe der Werkstatt.
   Gleiche Bausteine wie im Launcher: Textknopf (.pill), Symbolknopf, Auswahl-Chip (.choice),
   Zeile (.crow mit .rv), Eingabefeld (.tin). Maus + Tastatur: Fokus per Tab = volle Fläche.
   Ablauf: Vorbereitung (überspringbar) › Verbinden › Hauptmenü (erkennt Jellydroid) › Unterpunkt.
   Alle Daten sind Beispiele, keine echten Adressen (192.0.2.x, *.example).
   ====================================================================== */
const IN_PRE = ['vorbereitung', 'verbindung'];
const IN = {
  light: false, mode: 'pre', flow: IN_PRE.slice(), pos: 0, done: false, running: false, log: [],
  hasJd: true, hint: '', ask: false, dd: '',
  prep: [false, false, false, false],
  ip: '', pair: false, pairHost: '', pairCode: '', conn: 'idle', connMsg: '',
  apps: null, expert: false, risk: false,
  homeKey: true, theme: 0, place: 0,
  airplay: true, tvName: 'Wohnzimmer', phone: false,
  sbKey: 'Menü (Standard)', sbLearn: '', sbSize: { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' }, sbOrder: ['ha', 'src', 'net', 'audio', 'air'],
  jfUrl: '', jfMsg: '', jfCode: '', jfUser: '', jfLogin: 0, jfName: '', jfPw: '', seerrUrl: '', seerrMode: 0, seerrUser: '', seerrPw: '', seerrMsg: '',
  ha: true, haUrl: '', haScanned: false, haMsg: '', haOk: false, haTv: 0, haBell: true, haBellEnt: 0, haDoor: 6, haRcv: 0, haRcvIn: 0, rcvAuto: false, rcvFound: 0, rcvPwr: 0, maUse: false, demo: false,
  updFeat: null, backup: 0, rApps: true, rSet: true, rHome: false, rDel: false, rApk: false,
};
const IN_INIT = JSON.stringify(IN);
const IN_STEPS = { vorbereitung: 'Fernseher vorbereiten', verbindung: 'Verbinden', sicherung: 'Sicherung', bloatware: 'Apps entfernen', launcher: 'Fernseher und Launcher', app: 'Jellydroid App', homeassistant: 'Home Assistant', update: 'Update', sidebar: 'Sidebar', wiederherstellen: 'Wiederherstellen', ausfuehren: 'Ausführen' };
const IN_MODES = [
  ['update', 'Launcher aktualisieren', ['update', 'ausfuehren', 'app']],
  ['voll', 'Geführte Einrichtung', ['launcher', 'homeassistant', 'sidebar', 'bloatware', 'sicherung', 'ausfuehren', 'app']],
  ['sicherung', 'Sicherung erstellen', ['sicherung', 'ausfuehren']],
  ['restore', 'Wiederherstellen', ['wiederherstellen', 'ausfuehren']],
];
// [Name wie am Fernseher, Paket, empfohlen (1) / nicht (0) / gesperrt (-1), Beschreibung aus daten/apps.tsv oder leer]
const IN_APPS = [
  ['Werbung und Daten', [['Usage Logger', 'org.droidtv.usagelogger', 1, 'Sendet Nutzungsstatistik an Philips/TP Vision.'], ['Top picks', 'org.droidtv.nettvrecommender', 1, 'Philips-Empfehlungen und Werbeflächen.'], ['Google Feedback', 'com.google.android.feedback', 1, 'Diagnose- und Feedback-Upload an Google.'], ['Demo Me', 'org.droidtv.demome', 1, 'Laden-Demomodus, im Wohnzimmer nutzlos.']]],
  ['Hersteller-Apps', [['Smart TV collection', 'org.droidtv.nettv.market', 1, 'App-Galerie mit beworbenen Apps.'], ['Alexa', 'org.droidtv.amazonalexa', 0, 'Sprachsteuerung über Amazon Alexa.'], ['DTS Play-Fi', 'com.dts.playfi.tv', 0, 'Multiroom-Audio für Play-Fi-Lautsprecher.']]],
  ['Google', [['YouTube', 'com.google.android.youtube.tv', 0, 'Offizielle YouTube-App mit Werbung.'], ['Chromecast built-in', 'com.google.android.apps.mediashell', 0, 'Riskant: Streamen vom Handy auf den Fernseher geht danach nicht mehr.']]],
  ['Gesperrt', [['Philips TV-Registrierung', 'org.droidtv.welcome', -1, 'Ohne sie startet der Fernseher in einer Absturzschleife.'], ['Android TV Home', 'com.google.android.tvlauncher', -1, 'Bleibt als Rückfall, falls der Launcher fehlt.']]],
];
const IN_APPS_X = [['TP Vision Service', 'org.droidtv.tpvservice'], ['com.mediatek.wwtv.setupwizard', 'com.mediatek.wwtv.setupwizard']];
const IN_SB = { ha: 'Home Assistant', src: 'Quelle', net: 'WLAN', audio: 'Audioausgang', air: 'AirPlay' }, IN_SBZ = ['off', '1x2', '2x2', '2x4'], IN_SBDEF = { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' };
const IN_PLACES = ['Deutschland', 'Österreich', 'Schweiz', 'Niederlande', 'Dänemark'];
const IN_FEAT = [['Eigene Schrift (Standard: Inter)', '1.9'], ['Suche nach Filmen und Serien', '1.11'], ['Receiver automatisch ein/aus', '1.27']];
const IN_HA = {
  haTv: ['media_player.wohnzimmer_tv', 'media_player.philips_55', 'Keiner'],
  haBellEnt: ['event.haustuer_klingel', 'event.ring_intercom_ding'],
  haDoor: ['Keiner', 'button.airpods_pro_ton_abspielen', 'button.aqara_smart_lock_u200_identifizieren', 'button.badezimmer_waschmaschine_als_entladen_markieren', 'button.badezimmer_waschmaschine_zyklus_abbrechen', 'button.fenstersensor_kueche_identifizieren', 'button.haustuer_oeffnen', 'button.kueche_geschirrspueler_starten', 'button.philips_tv_neu_starten', 'button.ring_intercom_tuer_oeffnen', 'button.staubsauger_zur_basis', 'button.waschkueche_trockner_starten', 'lock.haustuer', 'lock.wohnungstuer'],
  haRcv: ['media_player.marantz_cinema_70s', 'media_player.kueche', 'media_player.wohnzimmer_tv'],
  haRcvIn: ['TV Audio', 'HEOS Music', 'Blu-ray', 'Game', 'Bluetooth'],
  rcvPwr: ['Bitte wählen', 'media_player.marantz_cinema_70s_2', 'media_player.marantz_zone_2'],
};
// Ein/Aus-Eintrag zum gewählten Receiver: 0 = eindeutig gefunden (Seriennummer), 1 = Auswahl nötig, 2 = keiner vorhanden
const IN_PWR = 'media_player.marantz_cinema_70s_2';
const RC_TIP = 'Der Media Player des Receivers muss an Home Assistant melden, ob gerade etwas läuft und welcher Titel es ist. Außerdem muss er Play, Pause, Vor und Zurück annehmen. Starten Sie zum Beispiel am Handy über Spotify Connect ein Lied auf dem Receiver, erscheint es oben in der Leiste von Jellydroid und Sie können es mit der Fernbedienung pausieren oder überspringen.\n\nIst der Receiver auch in Music Assistant eingerichtet, erkennt Jellydroid ihn dort an der Player-ID. Starten Sie zum Beispiel ein Album aus Music Assistant, können Sie zusätzlich im Titel spulen und sehen die Tonqualität, etwa FLAC mit 24 Bit und 96 kHz.';
const RC_TIP_PWR = 'Dieser Media Player muss den Receiver ein- und ausschalten und den Eingang wählen können. Schalten Sie zum Beispiel abends den Fernseher ein, geht der Receiver mit an und wechselt auf den Eingang des Fernsehers. Schalten Sie den Fernseher aus, geht auch der Receiver aus.\n\nKann der oben gewählte Receiver das alles selbst, verwendet Jellydroid ihn auch hier. Sonst sucht Jellydroid in Home Assistant den Media Player mit derselben Seriennummer. Ohne eindeutigen Treffer wählen Sie ihn hier aus.';
const RC_TIP_IN = 'Über diesen Eingang kommt der Ton des Fernsehers. Steht der Receiver auf einem anderen Eingang, bleibt er beim Ausschalten des Fernsehers an. Hören Sie zum Beispiel gerade Musik, läuft sie weiter.';
const IN_BACKUPS = [['06.12.2026, 10:14', 'Philips 55PUS8007 · 143 Apps · APKs gesichert'], ['21.11.2026, 18:02', 'Philips 55PUS8007 · 139 Apps · APKs gesichert']];

const ie = esc;
const iRow = (act, l, right, cls = '') => `<div class="crow ${cls}" data-a="${act}" tabindex="0"><span class="l">${l}</span>${right}</div>`;
const iSw = (act, l, on, cls) => iRow(act, ie(l), `<span class="rv${on ? ' on' : ''}" style="min-width:56px">${on ? 'An' : 'Aus'}</span>`, cls);
const iNav = (act, l, v) => iRow(act, ie(l), `${v ? `<span class="v">${ie(v)}</span>` : ''}<span class="nav">${ic('chevR', 15)}</span>`);
const iStep = (act, l, v) => iRow(act, ie(l), `<span class="rv stp" style="min-width:150px"><i class="ia" data-a="${act}:-1">${ic('back', 12)}</i><span class="sv">${ie(v)}</span><i class="ia" data-a="${act}:1">${ic('chevR', 12)}</i></span>`);
const iBtn = (act, t, p, extra = '') => `<div class="pill${p ? ' p' : ''}${extra}" data-a="${act}" tabindex="0">${t}</div>`;
const iChips = (act, items, sel) => `<div class="cbox"><div class="r" style="flex-wrap:wrap">${items.map((t, i) => `<div class="choice${i === sel ? ' sel' : ''}" data-a="${act}:${i}" tabindex="0">${ie(t)}</div>`).join('')}</div></div>`;
const iField = (id, lab, val, ph = '', type = 'text', btn = '', inner = '') => `<div class="ifl"><div class="tlab">${ie(lab)}</div><div class="ifr"><div class="tin" style="margin:0;flex:1"><input id="${id}" type="${type}" value="${ie(val)}" placeholder="${ie(ph)}" autocomplete="off" spellcheck="false">${inner}</div>${btn}</div></div>`;
const iNote = (t, kind = '') => `<div class="inote ${kind}">${t}</div>`;
const iSec = t => `<div class="sec">${ie(t)}</div>`;
// Häkchen-Kreis (Bestätigung statt An/Aus)
const iChk = (act, l, on, cls = '') => iRow(act, l, `<span class="ichk${on ? ' on' : ''}">${ic('check', 15)}</span>`, 'ichkrow ' + cls);
// Aufklapp-Pfeil im Kreis (zeigt weitere Zeilen)
const iMore = (act, l, open) => iRow(act, ie(l), `<span class="nav imore${open ? ' up' : ''}">${ic('chevD', 15)}</span>`);
// Mülleimer-Knopf: markiert = wird entfernt
const iTrash = (pk, on) => `<span class="itrash${on ? ' on' : ''}" title="${on ? 'Wird entfernt' : 'Entfernen'}">${ic('trash', 17)}</span>`;
// Aufklappliste (Home-Assistant-Entitäten)
const iTip = t => `<span class="itip" data-a="tip" data-tip="${ie(t)}" tabindex="0" aria-label="${ie(t)}">${ic('info', 16)}</span>`;
const iDrop = (key, l, tip) => {
  const list = IN_HA[key], v = IN[key], open = IN.dd === key;
  return `<div class="idd${open ? ' open' : ''}">${iRow('dd:' + key, tip ? `<span class="ilt">${ie(l)}${iTip(tip)}</span>` : ie(l), `<span class="iddv"><span class="iddt">${ie(list[v])}</span><i>${ic('chevD', 12)}</i></span>`)}
    ${open ? `<div class="iddl"><div class="idds" hidden>${ic('search', 15)}<input id="iDdq" type="text" placeholder="Suchen" aria-label="Suchen" autocomplete="off" spellcheck="false"><span class="sclr" title="Leeren" hidden>${ic('close', 11)}</span></div><div class="iddb">${list.map((t, i) => `<div class="iddo${i === v ? ' sel' : ''}" data-a="ddSel:${key}:${i}" tabindex="0">${ie(t)}${i === v ? ic('check', 14) : ''}</div>`).join('')}<div class="iddn" hidden>Keine Treffer</div></div></div>` : ''}</div>`;
};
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
  q.addEventListener('input', filter);
  x.addEventListener('mousedown', e => { e.preventDefault(); q.value = ''; filter(); });
  // Enter nimmt den ersten Treffer, Pfeil runter geht in die Liste
  q.addEventListener('keydown', e => {
    const o = box.querySelector('.iddo:not([hidden])'); if (!o) return;
    if (e.key === 'Enter' && q.value.trim()) { e.preventDefault(); e.stopPropagation(); inAct(o.dataset.a); }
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

// Abschnitt Receiver: zwei Schalter, ein gemeinsamer Receiver. Den Ein/Aus-Eintrag findet Jellydroid selbst.
function inReceiver() {
  const S = IN;
  const lab = `<span class="ilt">Ein/Aus über${iTip(RC_TIP_PWR)}</span>`;
  const pwr = [iRow('', lab, `<span class="v iok">${ie(IN_PWR)}<i>${ic('check', 13)}</i></span>`, 'info'), iDrop('rcvPwr', 'Ein/Aus über', RC_TIP_PWR), iRow('', lab, '<span class="v">nicht gefunden</span>', 'info')][S.rcvFound];
  return `${iSec('Receiver')}<div class="icol" id="iRcv">${iSw('maUse', 'Musikplayer in Jellydroid', S.maUse)}${iSw('rcvAuto', 'Receiver automatisch ein/aus', S.rcvAuto)}
    ${S.maUse || S.rcvAuto ? iDrop('haRcv', 'Receiver', RC_TIP) : ''}${S.rcvAuto ? pwr + (S.rcvFound === 2 ? '' : iDrop('haRcvIn', 'Eingang des Fernsehers', RC_TIP_IN)) : ''}</div>
    ${S.rcvAuto && S.rcvFound === 2 ? iNote('Fügen Sie in Home Assistant die Integration hinzu, mit der sich Ihr Receiver ein- und ausschalten lässt.', 'warn') + `<div class="irow">${iBtn('rcvScan', S.rcvScan ? 'Suche …' : 'Erneut suchen', true)}</div>` : ''}`;
}

function inPage(n) {
  const S = IN;
  switch (n) {
    case 'menue': {
      // Installiert: Aktualisieren hervorgehoben, Einrichtung heißt „erneut einrichten“. Nicht installiert: Einrichtung hervorgehoben, kein Wiederherstellen.
      const hero = S.hasJd ? ['update', 'Launcher aktualisieren', 'Jellydroid V1.8 ist installiert · neu: V1.31'] : ['voll', 'Geführte Einrichtung', 'Jellydroid ist noch nicht installiert'];
      const rest = S.hasJd ? [['voll', 'Jellydroid erneut einrichten'], ['sicherung', 'Sicherung erstellen'], ['restore', 'Wiederherstellen']] : [['sicherung', 'Sicherung erstellen']];
      return `<h1 class="ih">Was möchtest du tun?</h1>
      <div class="iupd crow" data-a="mode:${hero[0]}" tabindex="0"><span class="l">${hero[1]}<small>${hero[2]}</small></span><span class="nav">${ic('chevR', 15)}</span></div>${iSec('Weitere Möglichkeiten')}
      <div class="icol">${rest.map(m => iNav('mode:' + m[0], m[1])).join('')}</div>`;
    }
    case 'vorbereitung': {
      const t = ['Fernseher und PC im selben Heimnetz', 'Entwickleroptionen aktiv', 'USB- oder Netzwerk-Debugging eingeschaltet', 'IP-Adresse des Fernsehers bekannt'];
      return `<h1 class="ih">Fernseher vorbereiten</h1><div class="icol">${t.map((x, i) => iChk('prep:' + i, ie(x), S.prep[i])).join('')}</div>`;
    }
    case 'verbindung': return `<h1 class="ih">Mit dem Fernseher verbinden</h1>
      ${iField('iIp', 'IP-Adresse und Port', S.ip, '192.0.2.50:5555', 'text', iBtn('scan', 'Im Netzwerk suchen'))}
      <div class="icol">${iSw('pair', 'Gerät verlangt einen Kopplungscode', S.pair)}</div>
      ${S.pair ? `<div class="igrid2">${iField('iPairHost', 'Kopplung: IP-Adresse und Port', S.pairHost, '192.0.2.50:37123')}${iField('iPairCode', 'Code', S.pairCode, '6 Ziffern', 'text', iBtn('pairgo', 'Koppeln'))}</div>` : ''}
      <div class="irow">${iBtn('connect', S.conn === 'busy' ? 'Verbinde …' : 'Verbinden', true)}</div>
      ${S.connMsg ? iNote(ie(S.connMsg), S.conn === 'ok' ? 'ok' : S.conn === 'err' ? 'err' : '') : ''}
      ${S.conn === 'ok' ? `<div class="idev"><b>Philips 55PUS8007</b><span>Android 11 · 143 Apps installiert · ${S.hasJd ? 'Jellydroid V1.8 installiert' : 'Jellydroid nicht installiert'}</span></div>` : ''}`;
    case 'sicherung': return `<h1 class="ih">Sicherung</h1>${iSec('Gesichert wird')}
      <div class="ilist"><div>Liste aller installierten, deaktivierten und System-Apps</div><div>Play-Store-Apps als APK</div><div>Einstellungen: Privates DNS, Animationen, Bedienungshilfen</div><div>Aktiver Startbildschirm</div><div>Modell und Firmware-Stand</div></div>
      <div class="imuted">Speicherort: Dokumente › Jellydroid › sicherung</div>`;
    case 'bloatware': {
      if (!S.apps) { S.apps = {}; IN_APPS.forEach(([, l]) => l.forEach(([, pk, r]) => { if (r === 1) S.apps[pk] = true; })); } // empfohlene vorausgewählt (wie V1.29)
      const row = (nm, pk, d) => iRow('app:' + pk, `${ie(nm)}<small>${ie(d)}</small>`, iTrash(pk, S.apps[pk]), S.apps[pk] ? 'marked' : '');
      return `<h1 class="ih">Vorinstallierte Apps entfernen</h1>${iNote('Auf eigene Gefahr: Das Entfernen kann Funktionen des Fernsehers beeinträchtigen. Über „Wiederherstellen“ kommt alles zurück.', 'warn')}
      <div class="icol">${iChk('risk', 'Hinweis gelesen, ich entferne auf eigene Gefahr', S.risk, S.hint ? 'need' : '')}</div>
      ${IN_APPS.map(([g, list]) => iSec(g) + `<div class="icol">${list.map(([nm, pk, rec, d]) => rec < 0
        ? iRow('', `${ie(nm)}<small>${ie(d)}</small>`, `<span class="rv" style="min-width:96px;opacity:.55">Gesperrt</span>`, 'locked')
        : row(nm, pk, d)).join('')}</div>`).join('')}
      <div class="icol">${iMore('expert', 'Weitere Pakete anzeigen (Experten)', S.expert)}
      ${S.expert ? IN_APPS_X.map(([nm, pk]) => row(nm, pk, 'Keine Beschreibung bekannt · ' + pk)).join('') : ''}</div>`;
    }
    case 'launcher': return `<h1 class="ih">Fernseher und Launcher Konfiguration</h1>${iField('iTv', 'Name des Fernsehers', S.tvName)}
      ${iSec('Launcher')}<div class="icol">${iRow('', 'Version', '<span class="v">Jellydroid V1.31</span>')}${iSw('home', 'Home-Taste auf den Launcher legen', S.homeKey)}</div>
      ${iSec('Design')}${iChips('theme', ['Dunkel', 'Hell', 'Dynamisch'], S.theme)}
      ${S.theme === 2 ? `<div class="icol">${iStep('place', 'Standort für „Dynamisch“', IN_PLACES[S.place])}</div>` : ''}
      ${iSec('AirPlay')}<div class="icol">${iSw('airplay', 'Bildschirm und Videos vom iPhone, iPad oder Mac', S.airplay)}</div>
      ${iSec('Jellyfin')}
      ${iField('iJf', 'Server-Adresse', S.jfUrl, 'https://mediathek.example', 'text', iBtn('jfTest', 'Server prüfen'))}
      ${iChips('jfLogin', ['Quick Connect', 'Benutzer und Passwort'], S.jfLogin)}
      ${S.jfLogin === 0 ? `<div class="irow">${iBtn('qc', S.jfCode ? 'Neuen Code holen' : 'Code anzeigen', true)}</div>
      ${S.jfCode ? `<div class="icode"><span>${S.jfCode}</span><em>In Jellyfin unter Profil › Quick Connect eingeben</em></div>` : ''}`
      : `<div class="igrid2">${iField('iJn', 'Benutzer', S.jfName)}${iField('iJp', 'Passwort', S.jfPw, '', 'password', iBtn('jfGo', 'Anmelden', true))}</div>`}
      ${S.jfMsg ? iNote(ie(S.jfMsg), S.jfUser ? 'ok' : '') : ''}
      ${iSec('Seerr')}${iField('iSeerr', 'Adresse', S.seerrUrl, 'https://anfragen.example')}
      ${iChips('seerrMode', ['Mit Jellyfin-Konto', 'Mit Seerr-Konto (E-Mail)'], S.seerrMode)}
      <div class="igrid2">${iField('iSu', 'Benutzer', S.seerrUser)}${iField('iSp', 'Passwort', S.seerrPw, '', 'password', iBtn('seerrGo', 'Anmelden'))}</div>${S.seerrMsg ? iNote(ie(S.seerrMsg), 'ok') : ''}`;
    case 'app': return `<h1 class="ih">Jellydroid App</h1>${iSec('App laden')}
      <div class="icol">${iRow('', 'Für iPhone und Android<small>github.com/eletzaa/jellydroid-app</small>', iBtn('repo', 'GitHub öffnen'))}</div>
      ${iSec('Mit dem Fernseher verbinden')}<div class="iqr">${qrSvg(200)}<div><div>Mit der Jellydroid App scannen</div><div class="d">Oder Code in der App eingeben</div><div class="c">A1B2C3</div></div></div>
      ${S.phone ? `${iSec('Verbundene Handys')}<div class="icol">${iRow('', 'iPhone von Max', `<span class="iok"><i>${ic('check', 14)}</i></span>`)}</div>` : ''}`;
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
    case 'homeassistant': return `<h1 class="ih">Home Assistant</h1><div class="icol">${iRow('ha', 'Nutzen Sie Home Assistant?', `<span class="rv${S.ha ? ' on' : ''}" style="min-width:56px">${S.ha ? 'Ja' : 'Nein'}</span>`)}</div>
      ${S.ha ? `${iField('iHa', 'Adresse', S.haUrl, 'http://homeassistant.local:8123', 'text', iBtn('haScan', `<span class="pic l">${ic('search', 14)}</span>Netzwerksuche`))}
      <div class="irow" id="haLoginRow"${S.haScanned || S.haUrl ? '' : ' hidden'}>${iBtn('haLogin', S.haOk ? 'Erneut anmelden' : 'Im Browser anmelden', !S.haOk)}</div>
      ${S.haMsg ? iNote(ie(S.haMsg), S.haOk ? 'ok' : '') : ''}
      ${S.haOk ? `${iSec('Fernseher und Klingel')}<div class="icol">${iDrop('haTv', 'Fernseher')}${iSw('haBell', 'Hinweis am Fernseher, wenn es klingelt', S.haBell)}${S.haBell ? iDrop('haBellEnt', 'Klingel') + iDrop('haDoor', 'Türöffner') : ''}</div>
      ${inReceiver()}
      <div class="irow">${iBtn('maDemo', `<span class="pic l">${ic('play', 14)}</span>Vorschau Music Assistant`)}</div>` : ''}` : ''}`;
    case 'update': {
      if (!S.updFeat) S.updFeat = IN_FEAT.map(() => true);
      return `<h1 class="ih">Launcher aktualisieren</h1><div class="icol">${iRow('', 'Installiert', '<span class="v">V1.8</span>')}${iRow('', 'Neu', '<span class="v">V1.31</span>')}</div>
      ${iSec('Jetzt einrichten')}<div class="icol">${IN_FEAT.map((f, i) => iRow('feat:' + i, `${ie(f[0])}<small>ab V${f[1]}</small>`, `<span class="rv${S.updFeat[i] ? ' on' : ''}" style="min-width:56px">${S.updFeat[i] ? 'An' : 'Aus'}</span>`)).join('')}</div>`;
    }
    case 'wiederherstellen': return `<h1 class="ih">Wiederherstellen</h1>${iSec('Sicherung')}
      <div class="icol">${IN_BACKUPS.map((b, i) => iRow('bk:' + i, `${b[0]}<small>${b[1]}</small>`, `<span class="rv${S.backup === i ? ' on' : ''}" style="min-width:84px">${S.backup === i ? 'Gewählt' : 'Wählen'}</span>`)).join('')}</div>
      ${iSec('Zurückholen')}<div class="icol">${iSw('rApps', 'Entfernte und deaktivierte Apps zurückholen', S.rApps)}${iSw('rSet', 'Einstellungen zurücksetzen (Animationen)', S.rSet)}${iSw('rHome', 'Startbildschirm zurück auf Android TV', S.rHome)}${iSw('rDel', 'Eigenen Launcher deinstallieren', S.rDel)}${iSw('rApk', 'Fehlende Play-Store-Apps aus APKs neu installieren', S.rApk)}</div>`;
    case 'ausfuehren': return `<h1 class="ih">${S.done ? 'Fertig' : S.running ? 'Wird ausgeführt' : 'Zusammenfassung'}</h1>
      ${!S.running && !S.done ? `<div class="ilist">${inPlan().map(x => `<div>${ie(x)}</div>`).join('')}</div><div class="irow">${iBtn('folder', 'Sicherungsordner öffnen')}</div>` : ''}
      ${S.log.length ? `<div class="ilog">${S.log.map(l => `<div class="${l[1]}${l[1] === 'ok' && l[0].startsWith('Jellyfin später') ? ' warn' : ''}"><span class="pd"></span>${ie(l[0])}</div>`).join('')}</div>` : ''}
      ${S.done ? `<div class="iupd crow iwin-ok"><span class="l">Einrichtung erfolgreich<small>Der Launcher meldet: alles eingerichtet</small></span><span class="nav">${ic('party', 22)}</span></div>` : ''}
      ${S.done ? `<div class="irow">${iBtn('folder', 'Sicherungsordner öffnen')}</div>` : ''}`;
  }
  return '';
}
function inPlan() {
  const S = IN, f = S.flow, out = [];
  if (f.includes('launcher')) out.push('Jellydroid V1.31 installieren' + (S.homeKey ? ', Home-Taste umlegen' : ''));
  if (f.includes('update')) out.push('Launcher von V1.8 auf V1.31 aktualisieren, Einstellungen bleiben');
  if (f.includes('launcher')) out.push(`Fernseher heißt „${S.tvName}“`);
  if (f.includes('launcher')) out.push(S.airplay ? `AirPlay wird eingerichtet` : 'AirPlay aus');
  if (f.includes('launcher')) out.push(S.jfUser ? `Jellyfin - Angemeldet als ${S.jfUser}` : 'Jellyfin später im Launcher anmelden');
  if (f.includes('launcher')) out.push(S.seerrMsg ? `Seerr - Angemeldet als ${S.seerrUser || 'Max'}` : 'Seerr später im Launcher anmelden');
  if (f.includes('homeassistant')) out.push(S.ha && S.haOk ? 'Home Assistant wird eingerichtet' : 'Home Assistant überspringen');
  if (f.includes('homeassistant') && S.ha && S.haOk && S.maUse) out.push('Musikplayer in Jellydroid');
  if (f.includes('homeassistant') && S.ha && S.haOk && S.rcvAuto) out.push(`Receiver schaltet mit dem Fernseher ein (${IN_HA.haRcvIn[S.haRcvIn]}) und aus`);
  if (f.includes('sidebar')) out.push(`Sidebar mit ${S.sbOrder.filter(id => S.sbSize[id] !== 'off').map(id => IN_SB[id]).join(', ')}`);
  if (f.includes('bloatware')) { const n = Object.values(S.apps || {}).filter(Boolean).length; out.push(`${n} Apps entfernen, Animationen verkürzen`); }
  if (f.includes('sicherung')) out.push('Sicherung erstellen, mit APKs');
  if (f.includes('wiederherstellen')) out.push(`Sicherung vom ${IN_BACKUPS[S.backup][0]} zurückspielen`);
  return out.length ? out : ['Nichts zu tun'];
}
function inCanNext(n) {
  const S = IN;
  if (n === 'verbindung') return S.conn === 'ok';
  return true;
}
// Weiter: Seiten, die erst nachfragen oder einen Hinweis zeigen, statt gesperrt zu sein
function inNext() {
  const S = IN, page = S.flow[S.pos];
  if (!inCanNext(page)) return;
  if (page === 'bloatware' && !S.risk && Object.values(S.apps || {}).some(Boolean)) { S.hint = 'Bestätigen Sie, dass Sie den Hinweis gelesen haben'; return renderInst(); }
  if (page === 'homeassistant' && S.ha && S.haOk && S.rcvAuto && (S.rcvFound === 2 || S.rcvFound === 1 && !S.rcvPwr)) { S.hint = S.rcvFound === 2 ? '„Receiver automatisch ein/aus“ braucht einen Eintrag mit Ein/Aus' : 'Wählen Sie den Eintrag unter „Ein/Aus über“'; return renderInst(); }
  if (page === 'homeassistant' && S.ha && S.haUrl && !S.haOk) { S.ask = 'Home Assistant'; return renderInst(); }
  if (page === 'launcher' && (!S.jfUser || !S.seerrMsg)) { S.ask = [!S.jfUser && 'Jellyfin', !S.seerrMsg && 'Seerr'].filter(Boolean).join(' und '); return renderInst(); }
  if (S.mode === 'pre' && S.pos === S.flow.length - 1) return inMenu();
  inGo(S.pos + 1);
}
function inMenu() { const S = IN; S.mode = null; S.flow = []; S.pos = -1; S.done = false; S.running = false; S.log = []; inGo(-1); }
function renderInst() {
  const S = IN, root = $('#inst'); if (!root) return;
  const page = S.pos < 0 ? 'menue' : S.flow[S.pos];
  const steps = S.pos < 0 ? IN_PRE.map(n => `<div class="istep done"><span class="pd"></span>${IN_STEPS[n]}</div>`).join('')
    : S.flow.map((n, i) => i < S.pos && !S.running ? `<div class="istep done" data-a="jump:${i}" tabindex="0"><span class="pd"></span>${IN_STEPS[n]}</div>` : `<div class="istep ${i < S.pos ? 'done' : i === S.pos ? 'cur' : ''}"><span class="pd"></span>${IN_STEPS[n]}</div>`).join('');
  const last = page === 'ausfuehren' && !S.done, end = page === 'app';
  const inFlow = S.mode && S.mode !== 'pre';
  const old = $('#imain'), keepTop = old && old.dataset.page === page ? old.scrollTop : 0;
  root.innerHTML = `<div class="iwrap"><div class="iwin${S.light ? ' light' : ''}" id="iwin">
    <div class="ititle"><span>Jellydroid Installer</span><i></i><i></i><i></i></div>
    <div class="ibody"><aside class="iside"><div class="ilogo">Jellydroid</div>${steps}</aside>
      <main class="imain" id="imain" data-page="${page}">${inPage(page)}</main></div>
    <footer class="ifoot">${inFlow && !S.running && !end ? iBtn('menu', 'Hauptmenü') : '<span></span>'}
      ${S.hint ? `<div class="ifhint">${ic('info', 16)}${ie(S.hint)}</div>` : ''}<div class="irow" style="margin:0">
      ${(S.pos > 0 || (S.pos < 0)) && !end && !S.done && !S.running ? iBtn('back', `<span class="pic l">${ic('back', 14)}</span>Zurück`) : ''}
      ${S.pos >= 0 && !last && !end && S.pos < S.flow.length - (S.mode === 'pre' ? 0 : 1) ? iBtn('next', `Weiter<span class="pic r">${ic('chevR', 14)}</span>`, true, inCanNext(page) ? '' : ' off') : ''}
      ${end ? iBtn('menu', 'Fertig', true) : ''}${last && !S.running ? iBtn('run', `<span class="pic l">${ic('install', 14)}</span>Jetzt ausführen`, true) : ''}</div></footer>
    ${S.demo ? inDemo() : ''}
    ${S.ask ? `<div class="iscrim"><div class="iask"><p>Sie haben sich mit ${ie(S.ask)} nicht verbunden, möchten Sie fortfahren?</p><div class="irow">${iBtn('askNo', 'Nein')}${iBtn('askYes', 'Ja', true)}</div></div></div>` : ''}
  </div></div>
  <div class="ikeys"><div class="mode" role="tablist" aria-label="Design"><button id="iDark" aria-selected="${!S.light}">Dunkel</button><button id="iLight" aria-selected="${S.light}">Hell</button></div>
  <div class="mode" role="tablist" aria-label="Jellydroid am Fernseher"><button id="iJdY" aria-selected="${S.hasJd}">Jellydroid installiert</button><button id="iJdN" aria-selected="${!S.hasJd}">Nicht installiert</button></div>
  ${page === 'homeassistant' && S.haOk && S.rcvAuto ? `<div class="mode" role="tablist" aria-label="Eintrag mit Ein/Aus">${['Ein/Aus gefunden', 'Auswahl nötig', 'Nicht vorhanden'].map((t, i) => `<button data-rf="${i}" aria-selected="${S.rcvFound === i}">${t}</button>`).join('')}</div>` : ''}
  ${end ? `<div class="mode" role="tablist" aria-label="Handy">${['Wartet auf Handy', 'Handy verbunden'].map((t, i) => `<button data-ph="${i}" aria-selected="${S.phone === !!i}">${t}</button>`).join('')}</div>` : ''}
  <button class="ireset" id="iReset" title="Alle Eingaben löschen und von vorn beginnen">${ic('reset', 14)}Zurücksetzen</button>
  <span>Maus oder Tab und Enter · Fenster 1040 × 720 · Beispieldaten</span></div>`;
  $('#iDark').onclick = () => { S.light = false; renderInst(); };
  $('#iLight').onclick = () => { S.light = true; renderInst(); };
  $('#iJdY').onclick = () => { S.hasJd = true; renderInst(); };
  $('#iJdN').onclick = () => { S.hasJd = false; renderInst(); };
  root.querySelectorAll('[data-rf]').forEach(b => b.onclick = () => { S.rcvFound = +b.dataset.rf; S.rcvPwr = 0; S.hint = ''; S.dd = ''; renderInst(); });
  root.querySelectorAll('[data-ph]').forEach(b => b.onclick = () => { S.phone = b.dataset.ph === '1'; renderInst(); });
  $('#iReset').onclick = () => { const keep = { light: S.light, hasJd: S.hasJd }; Object.keys(S).forEach(k => delete S[k]); Object.assign(S, JSON.parse(IN_INIT), keep); inGo(0); };
  root.querySelectorAll('input').forEach(inp => inp.addEventListener('input', () => inInput(inp.id, inp.value)));
  $('#imain').scrollTop = keepTop;
  fitInst();
  if (page === 'sidebar') inSbBind();
  if (S.dd) { const l = root.querySelector('.iddl'); if (l) { ddBind(l); l.scrollIntoView({ block: 'nearest' }); } }
  if (S.ask) requestAnimationFrame(() => { const b = root.querySelector('[data-a="askNo"]'); if (b) b.focus(); });
  if (S.demo) requestAnimationFrame(() => { const b = root.querySelector('[data-a="demoX"]'); if (b) b.focus(); });
}
/* Vorschau (animiert): Hinweis > Zoom zur Leiste > Musik-Kapsel kommt > Fokus vom Profilbild aufs Cover
   > Vollbild öffnet sich > nach 10 s ruhiger. Gleiche Bausteine wie der Launcher, nur Ansicht. */
let demoT = [];
function inDemo() {
  const t = TRACKS[MUS.i];
  const bar = `<div class="ibar"><div class="rgrp"><div class="glass mcap"><div class="mcov" id="dCov"><img src="${img(t[2])}" alt=""></div><div class="cbtn">${ic('prev', 16)}</div><div class="cbtn">${ic('pause', 16)}</div><div class="cbtn">${ic('next', 16)}</div></div>
    <div class="glass syscap"><span class="clock">${hhmm(new Date())}</span><span class="sdot"></span><div class="cbtn fo" id="dAv"><span class="av"><span>•</span></span></div><div class="cbtn">${ic('sidebar', 16)}</div><div class="cbtn">${ic('house', 16)}</div></div></div></div>`;
  const idle = MUS.idle; MUS.idle = false;
  const full = musicHTML().replace(/ data-f data-k="[^"]*"/g, ''); MUS.idle = idle;
  return `<div class="iscrim"><div class="idemo"><div class="idh"><h3>Vorschau</h3>${iBtn('demoAgain', `<span class="pic l">${ic('reset', 14)}</span>Nochmal`)}<div class="idx" data-a="demoX" tabindex="0" title="Schließen">${ic('close', 16)}</div></div>
    <div class="idf" id="idf"><div class="tv"><div class="idz" style="background-image:url(${img('berge')})">${bar}</div><div class="idfull">${full}</div>
    <div class="idcap">Wiedergabe vom Handy oder über Music Assistant auf Receiver starten</div></div></div></div></div>`;
}
function inDemoRun() {
  demoT.forEach(clearTimeout); demoT = [];
  const f = $('#idf'); if (!f) return;
  const at = (ms, fn) => demoT.push(setTimeout(() => { if ($('#idf') === f) fn(); }, ms));
  const st = c => f.classList.add(c);
  at(300, () => st('cap'));                 // Hinweis erscheint
  at(2600, () => st('zoom'));               // Zoom zur Leiste
  at(4200, () => st('pill'));               // Musik-Kapsel kommt
  at(5800, () => { $('#dAv').classList.remove('fo'); $('#dCov').classList.add('fo'); });   // Fokus vom Profilbild aufs Cover
  at(6900, () => { f.classList.remove('cap'); st('full'); });                              // Vollbild öffnet sich
  at(16900, () => f.querySelector('.mfs').classList.add('idle'));                          // nach 10 s ruhiger
}
function fitInst() {
  const w = $('#iwin'), wrap = w && w.parentElement; if (!w) return;
  const sc = Math.min(1, wrap.clientWidth / 1040, (window.innerHeight - 150) / 720);
  w.style.transform = `scale(${Math.max(sc, .3)})`; wrap.style.height = (720 * Math.max(sc, .3)) + 'px';
}
window.addEventListener('resize', () => { if (mode === 'installer') fitInst(); });
function inInput(id, v) {
  const map = { iIp: 'ip', iPairHost: 'pairHost', iPairCode: 'pairCode', iJn: 'jfName', iJp: 'jfPw', iTv: 'tvName', iJf: 'jfUrl', iSeerr: 'seerrUrl', iSu: 'seerrUser', iSp: 'seerrPw', iHa: 'haUrl' };
  if (map[id]) IN[map[id]] = v;
  if (id === 'iHa') { const r = $('#haLoginRow'); if (r) r.hidden = !(IN.haScanned || v); }
}
function inGo(pos) { IN.pos = pos; IN.hint = ''; IN.dd = ''; renderInst(); const m = $('#imain'); if (m) m.scrollTop = 0; }
function inAct(a) {
  const S = IN, parts = a.split(':'), [k, v] = parts, n = v != null ? +v : null, later = (ms, f) => setTimeout(() => { f(); if (mode === 'installer') renderInst(); }, ms);
  if (k === 'sbAdd') { S.sbSize[v] = IN_SBDEF[v]; return renderInst(); }
  if (k !== 'dd' && k !== 'ddSel') S.dd = '';
  switch (k) {
    case 'mode': { const m = IN_MODES.find(x => x[0] === v); S.mode = v; S.flow = m[2].slice(); S.done = false; S.running = false; S.log = []; inGo(0); return; }
    case 'menu': return inMenu();
    case 'back': if (S.pos < 0) { S.mode = 'pre'; S.flow = IN_PRE.slice(); return inGo(IN_PRE.length - 1); } return inGo(Math.max(0, S.pos - 1));
    case 'next': return inNext();
    case 'askYes': S.ask = false; return inGo(S.pos + 1);
    case 'askNo': S.ask = false; break;
    case 'maDemo': S.demo = true; renderInst(); return inDemoRun();
    case 'demoAgain': renderInst(); return inDemoRun();
    case 'demoX': S.demo = false; demoT.forEach(clearTimeout); break;
    case 'maUse': S.maUse = !S.maUse; break;
    case 'rcvScan': S.rcvScan = true; later(1200, () => { S.rcvScan = false; S.rcvFound = 0; }); break;
    case 'tip': return;
    case 'prep': S.prep[n] = !S.prep[n]; break;
    case 'scan': S.connMsg = 'Suche Geräte mit offenem ADB-Port …'; S.conn = 'idle'; later(900, () => { S.ip = '192.0.2.50:5555'; S.connMsg = 'Gefunden: 192.0.2.50:5555. Klicke auf Verbinden.'; }); break;
    case 'pair': S.pair = !S.pair; break;
    case 'pairgo': S.connMsg = 'Gekoppelt. Suche den Verbindungs-Port …'; later(800, () => { S.ip = (S.pairHost.split(':')[0] || '192.0.2.50') + ':41235'; S.connMsg = 'Gekoppelt. Port gefunden, jetzt Verbinden.'; }); break;
    case 'connect': if (!S.ip) { S.conn = 'err'; S.connMsg = 'Bitte IP-Adresse und Port eingeben oder suchen lassen.'; break; }
      S.conn = 'busy'; S.connMsg = 'Bitte am Fernseher „Immer von diesem Computer zulassen“ anhaken und OK drücken …'; later(1400, () => { S.conn = 'ok'; S.connMsg = 'Verbunden.'; }); break;
    case 'appsRec': IN_APPS.forEach(([, l]) => l.forEach(([, pk, r]) => { if (r >= 0) S.apps[pk] = r === 1; })); break;
    case 'appsNone': S.apps = {}; S.hint = ''; break;
    case 'app': S.apps[v] = !S.apps[v]; break;
    case 'risk': S.risk = !S.risk; if (S.risk) S.hint = ''; break;
    case 'home': S.homeKey = !S.homeKey; break;
    case 'theme': S.theme = n; break;
    case 'place': S.place = (S.place + (n || 1) + IN_PLACES.length) % IN_PLACES.length; break;
    case 'airplay': S.airplay = !S.airplay; break;
    case 'repo': toastI('Öffnet github.com/eletzaa/jellydroid-app im Browser'); return;
    case 'sbLearn': S.sbLearn = 'Jetzt die gewünschte Taste auf der Fernbedienung drücken …'; later(1500, () => { S.sbKey = 'Taste 82 (Menü)'; S.sbLearn = 'Angelernt. Wird beim Ausführen übertragen.'; }); break;
    case 'sbStd': S.sbKey = 'Menü (Standard)'; S.sbLearn = ''; break;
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
    case 'haScan': S.haMsg = 'Suche Home Assistant im Netzwerk …'; later(900, () => { S.haScanned = true; S.haUrl = 'http://homeassistant.local:8123'; S.haMsg = 'Gefunden. Jetzt im Browser anmelden.'; }); break;
    case 'haLogin': S.haMsg = 'Bitte im Browser bei Home Assistant anmelden …'; later(1500, () => { S.haOk = true; S.haMsg = 'Angemeldet. Fernseher und Klingel unten auswählen.'; }); break;
    case 'dd': S.dd = S.dd === v ? '' : v; break;
    case 'ddSel': S[v] = +parts[2]; S.dd = ''; S.hint = ''; break;
    case 'haBell': S.haBell = !S.haBell; break;
    case 'rcvAuto': S.rcvAuto = !S.rcvAuto; S.hint = ''; break;
    case 'feat': S.updFeat[n] = !S.updFeat[n]; break;
    case 'bk': S.backup = n; break;
    case 'rApps': case 'rSet': case 'rHome': case 'rDel': case 'rApk': S[k] = !S[k]; break;
    case 'folder': toastI('Öffnet den Sicherungsordner im Explorer'); return;
    case 'run': {
      S.running = true; S.log = [];
      // Beim Ausführen sichert der Installer immer zuerst, auch wenn der Schritt Sicherung am Ende steht
      const plan = inPlan(), steps = plan.some(x => x.startsWith('Sicherung erstellen')) ? [plan.find(x => x.startsWith('Sicherung erstellen')), ...plan.filter(x => !x.startsWith('Sicherung erstellen'))] : plan; let i = 0;
      const tick = () => {
        if (i > 0) S.log[i - 1][1] = 'ok';
        if (i < steps.length) { S.log.push([steps[i], 'busy']); i++; setTimeout(tick, 700); }
        else { S.running = false; S.done = true; if (mode === 'installer') { renderInst(); inConfetti(); } return; }
        if (mode === 'installer') renderInst();
      };
      tick(); return;
    }
    default: return;
  }
  renderInst();
}
// Kleines Konfetti nach erfolgreicher Einrichtung (2,5 s, entfällt bei reduzierter Bewegung)
function inConfetti() {
  const w = $('#iwin'); if (!w || matchMedia('(prefers-reduced-motion: reduce)').matches) return;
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
function toastI(t) { const w = $('#iwin'); if (!w) return; const d = document.createElement('div'); d.className = 'itoast'; d.textContent = t; w.appendChild(d); setTimeout(() => d.remove(), 2200); }
document.addEventListener('click', e => {
  if (mode !== 'installer') return;
  const el = e.target.closest('#inst [data-a]');
  if (!el) { if (IN.dd && !e.target.closest('#inst .idd')) { IN.dd = ''; renderInst(); } return; }
  if (el.classList.contains('off')) return;
  e.stopPropagation(); inAct(el.dataset.a);
}, true);
document.addEventListener('keydown', e => {
  if (mode !== 'installer') return;
  if (e.key === 'Escape' && (IN.ask || IN.dd)) { IN.ask = false; IN.dd = ''; renderInst(); return; }
  if (e.key !== 'Enter' && e.key !== ' ') return;
  const el = document.activeElement; if (!el || !el.matches('#inst [data-a]') || el.classList.contains('off')) return;
  e.preventDefault(); const a = el.dataset.a; inAct(a);
  if (document.activeElement && document.activeElement.id === 'iDdq') return;
  requestAnimationFrame(() => { const again = document.querySelector(`#inst [data-a="${a}"]`) || document.querySelector('#inst .iddo.sel'); if (again) again.focus(); });
});
document.addEventListener('focusin', e => { if (mode === 'installer' && e.target.matches('#inst [data-a]') && e.target.matches(':focus-visible')) e.target.classList.add('fo'); });
document.addEventListener('focusout', e => { if (e.target.matches && e.target.matches('#inst [data-a]')) e.target.classList.remove('fo'); });
// Direktlink #installer-suche: lange Aufklappliste mit Suche offen
function inSucheDemo() { inReceiverDemo(); IN.dd = 'haDoor'; renderInst(); }
// Direktlink #installer-app: Seite Jellydroid App
function inAppDemo() { const f = IN_MODES.find(m => m[0] === 'voll')[2].slice(); Object.assign(IN, { mode: 'voll', flow: f, pos: f.length - 1, conn: 'ok', done: true }); renderInst(); }
// Direktlink #installer-receiver: Home Assistant angemeldet, Abschnitt Receiver im Blick
function inReceiverDemo() {
  Object.assign(IN, { mode: 'voll', flow: IN_MODES.find(m => m[0] === 'voll')[2].slice(), pos: IN_MODES.find(m => m[0] === 'voll')[2].indexOf('homeassistant'), conn: 'ok', haUrl: 'http://homeassistant.local:8123', haScanned: true, haOk: true, haMsg: 'Angemeldet. Fernseher und Klingel unten auswählen.', maUse: true, rcvAuto: true });
  renderInst(); const m = $('#imain'); if (m) m.scrollTop = m.scrollHeight;
}
/* i-Erklärung: eine Blase direkt im body, über bzw. unter dem Symbol */
function tipShow(e) {
  const t = e.target.closest && e.target.closest('.itip'); if (!t) return;
  let b = document.getElementById('itipg');
  if (!b) { b = document.createElement('div'); b.id = 'itipg'; b.className = 'itipb'; document.body.appendChild(b); }
  b.textContent = t.dataset.tip;
  const r = t.getBoundingClientRect(), w = 420, h = b.offsetHeight;
  b.style.left = Math.max(12, Math.min(innerWidth - w - 12, r.left + r.width / 2 - w / 2)) + 'px';
  b.style.top = (r.top - h - 10 > 12 ? r.top - h - 10 : r.bottom + 10) + 'px'; b.classList.add('on');
}
const tipHide = e => { if (e.target.closest && e.target.closest('.itip')) document.getElementById('itipg')?.classList.remove('on'); };
document.addEventListener('mouseover', tipShow); document.addEventListener('focusin', tipShow);
document.addEventListener('mouseout', tipHide); document.addEventListener('focusout', tipHide);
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

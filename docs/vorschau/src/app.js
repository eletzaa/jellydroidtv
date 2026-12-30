{
/* ======================================================================
   Jellydroid UI-Werkstatt – Logik. Stand V1.15.
   Aufbau: Daten → Symbole → Zustand → Ansichten (render*) → Fokus-Engine → Tasten.
   Kommentare nennen die Kotlin-Stelle, aus der ein Wert stammt.
   ====================================================================== */
const $ = s => document.querySelector(s);
const tv = $('#tv');
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));

/* ---------- Symbole (ui/Icons.kt, 24er-Raster) ---------- */
const gearSpokes = (() => { let s = ''; for (let i = 0; i < 8; i++) { const a = i * Math.PI / 4, c = Math.cos(a), n = Math.sin(a);
  s += `<path d="M${12 + c * 7.68} ${12 + n * 7.68}L${12 + c * 11.04} ${12 + n * 11.04}" stroke-width="3.36"/>`; } return s; })();
const arc = (r, op) => { const d = r * Math.SQRT1_2; return `<path d="M${12 - d} ${19 - d}A${r} ${r} 0 0 1 ${12 + d} ${19 - d}" stroke-width="1.9" opacity="${op}"/>`; };
const P = {
  search: '<circle cx="10.8" cy="10.8" r="7.2" stroke-width="2.64"/><path d="M16.08 16.08L21.12 21.12" stroke-width="2.64"/>',
  gear: '<circle cx="12" cy="12" r="6.48" stroke-width="2.4"/><circle cx="12" cy="12" r="2.4" stroke-width="2.4"/>' + gearSpokes,
  source: '<rect x="1.92" y="3.36" width="20.16" height="13.44" rx="2.16" stroke-width="2.16"/><path d="M12 16.8V20.64M7.68 21.12H16.32M10.56 7.68L13.92 10.08L10.56 12.48" stroke-width="2.16"/>',
  sidebar: '<rect x="3" y="4" width="18" height="16" rx="3" stroke-width="1.9"/><path d="M14.5 4V20" stroke-width="1.9"/>',
  house: '<path d="M3 11L12 3.5L21 11M5.5 9.5V20H18.5V9.5M10 20V14H14V20" stroke-width="1.9"/>',
  airplay: '<path d="M6 17H4L3 16V5L4 4H20L21 5V16L20 17H18M12 14L17 20H7Z" stroke-width="1.8"/>',
  back: '<path d="M14.5 6.5L9 12L14.5 17.5" stroke-width="3.4"/>',
  chevR: '<path d="M9.5 6.5L15 12L9.5 17.5" stroke-width="3.4"/>',
  chevD: '<path d="M6.5 9.5L12 15L17.5 9.5" stroke-width="3.4"/>',
  bulb: '<path d="M9 18H15M10 21.5H14M9.3 14.5V18M14.7 14.5V18" stroke-width="1.8"/><circle cx="12" cy="9" r="6.2" stroke-width="1.8"/>',
  plug: '<path d="M9 2V8M15 2V8M6 8H18V11L16.5 15L12 17L7.5 15L6 11V8ZM12 17V22" stroke-width="1.8"/>',
  scene: '<path d="M12 3L13.8 10.2L21 12L13.8 13.8L12 21L10.2 13.8L3 12L10.2 10.2Z" stroke-width="1.8"/>',
  thermo: '<path d="M10 14.5V5L11 3.2L12 3L13 3.2L14 5V14.5M12 9V15" stroke-width="1.8"/><circle cx="12" cy="17.5" r="3.6" stroke-width="1.8"/>',
  bell: '<path d="M6 16V10L7.5 6L12 4L16.5 6L18 10V16L20 18H4L6 16ZM10 21H14" stroke-width="2"/>',
  sliders: '<path d="M4 6H7M11 6H20M4 12H13M17 12H20M4 18H5M9 18H20" stroke-width="1.8"/><circle cx="9" cy="6" r="2" stroke-width="1.8"/><circle cx="15" cy="12" r="2" stroke-width="1.8"/><circle cx="7" cy="18" r="2" stroke-width="1.8"/>',
  tv: '<rect x="2" y="4" width="20" height="13" rx="2" stroke-width="1.8"/><path d="M8 21H16M12 17V21" stroke-width="1.8"/>',
  close: '<path d="M6.5 6.5L17.5 17.5M17.5 6.5L6.5 17.5" stroke-width="2.4"/>',
  pause: '<path d="M8.5 5.5V18.5M15.5 5.5V18.5" stroke-width="3.4"/>',
  prev: '<path d="M17.5 6L9.5 12L17.5 18Z" fill="currentColor" stroke-width="1.6"/><path d="M6 6V18" stroke-width="2.4"/>',
  next: '<path d="M6.5 6L14.5 12L6.5 18Z" fill="currentColor" stroke-width="1.6"/><path d="M18 6V18" stroke-width="2.6"/>',
  play: '<path d="M8 5.2V18.8L19 12Z" fill="currentColor" stroke-width="1.6"/>',
  plus: '<path d="M12 6V18M6 12H18" stroke-width="2.6"/>',
  check: '<path d="M6 12.5L10 16.5L18 8" stroke-width="2.6"/>',
  eyeoff: '<path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" stroke-width="2"/><circle cx="12" cy="12" r="2.8" stroke-width="2"/><path d="M4.5 4.5L19.5 19.5" stroke-width="2.4"/>',
  youtube: '<path fill-rule="evenodd" fill="currentColor" stroke="none" d="M6 4.5H18A4.5 4.5 0 0 1 22.5 9V15A4.5 4.5 0 0 1 18 19.5H6A4.5 4.5 0 0 1 1.5 15V9A4.5 4.5 0 0 1 6 4.5ZM10 9V15L15.5 12Z"/>',
  speaker: '<path d="M4 9.5H7.5L12.5 5.5V18.5L7.5 14.5H4Z" stroke-width="1.9"/><path d="M16 9C17.2 10.6 17.2 13.4 16 15M18.8 6.5C21.2 9.6 21.2 14.4 18.8 17.5" stroke-width="1.9"/>',
  bt: '<path d="M7 7.5L17 16.5L12 21V3L17 7.5L7 16.5" stroke-width="1.9"/>',
  pen: '<path d="M4 20H8L19 9L15 5L4 16Z" stroke-width="2"/><path d="M13 7L17 11" stroke-width="2"/>',
  trash: '<path d="M4 7H20M9.5 7V4.5H14.5V7M6.5 7L7.5 20H16.5L17.5 7M10.2 11V16M13.8 11V16" stroke-width="2"/>',
  info: '<circle cx="12" cy="12" r="9" stroke-width="2"/><path d="M12 11V16.5" stroke-width="2.4"/><circle cx="12" cy="7.6" r="1.3" fill="currentColor" stroke="none"/>',
  reset: '<path d="M4.5 12A7.5 7.5 0 1 0 7 6.4" stroke-width="2.2"/><path d="M6.5 2.8V6.8H10.5" stroke-width="2.2"/>',
  install: '<path d="M12 3.5V14.5M7.5 10L12 14.5L16.5 10" stroke-width="2.4"/><path d="M4.5 15.5V19.5H19.5V15.5" stroke-width="2.4"/>',
  party: '<path d="M4 20.5L9 6L18.5 15.5Z" stroke-width="2"/><path d="M6.4 13.5L11.5 18.6M7.9 9.3L15 16.3" stroke-width="1.6"/><path d="M14 4.5V2.5M18.5 9H20.5M17 6L18.5 4.5" stroke-width="2"/><circle cx="20" cy="13.5" r="1" fill="currentColor" stroke="none"/><circle cx="11" cy="2.8" r="1" fill="currentColor" stroke="none"/>',
  clock: '<circle cx="12" cy="12" r="7.5" stroke-width="2.2"/><path d="M12 8V12L14.8 13.8" stroke-width="2.2"/>',
};
const ic = (n, s, extra = '') => `<svg class="i" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"${extra}>${P[n]}</svg>`;
const wifi = (s, level = 4) => `<svg class="i" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-linecap="round">${arc(4.5, level >= 2 ? 1 : .3)}${arc(9, level >= 3 ? 1 : .3)}${arc(13.5, level >= 4 ? 1 : .3)}<circle cx="12" cy="19" r="1.3" fill="currentColor" stroke="none"/></svg>`;

/* ---------- Beispieldaten ---------- */
const SERV = { netflix: 'Netflix', prime: 'Prime Video', disney: 'Disney+' };
const GENRES = [[28,'Action'],[12,'Abenteuer'],[16,'Animation'],[35,'Komödie'],[80,'Krimi'],[99,'Dokumentation'],[18,'Drama'],[10751,'Familie'],[14,'Fantasy'],[36,'Historie'],[27,'Horror'],[10402,'Musik'],[9648,'Mystery'],[10749,'Liebesfilm'],[878,'Science-Fiction'],[53,'Thriller'],[10752,'Kriegsfilm'],[37,'Western']];
const gName = id => (GENRES.find(g => g[0] === id) || [0, 'Genre'])[1];
const PLACES = [['Deutschland',51.16,10.45],['Österreich',47.59,14.12],['Schweiz',46.80,8.23],['Niederlande',52.13,5.29],['Belgien',50.50,4.47],['Luxemburg',49.82,6.13],['Frankreich',46.60,2.21],['Italien',42.50,12.57],['Spanien',40.46,-3.75],['Portugal',39.56,-8.00],['Vereinigtes Königreich',54.00,-2.00],['Irland',53.41,-8.24],['Dänemark',56.26,9.50],['Schweden',62.00,15.00],['Norwegen',61.00,9.00],['Finnland',64.00,26.00],['Polen',51.92,19.15],['Tschechien',49.82,15.47],['Ungarn',47.16,19.50],['Kroatien',45.10,15.20],['Griechenland',39.07,21.82],['Türkei',38.96,35.24],['USA',39.83,-98.58],['Kanada',56.13,-106.35]];
const IMGS = Object.keys(IMG);
const OV = {
  'Action': 'Ein einziger Fehler bei der Übergabe, und plötzlich ist die ganze Stadt hinter ihr her.',
  'Komödie': 'Drei Geschwister, ein geerbtes Ferienhaus und genau ein Wochenende, um sich zu einigen.',
  'Drama': 'Nach dreißig Jahren kehrt er in das Dorf zurück, das er nie wiedersehen wollte.',
  'Thriller': 'Die Überwachungsbilder zeigen eine Frau, die es seit zwei Jahren nicht mehr geben dürfte.',
  'Science-Fiction': 'Als das Signal zum dritten Mal kommt, ist klar: Es antwortet auf die Crew.',
  'Krimi': 'Ein Toter im Hafenbecken, keine Zeugen und eine Kommissarin kurz vor dem Ruhestand.',
};
let uid = 0;
function M(o) { return Object.assign({ id: 'm' + (++uid), type: 'Movie', genre: null, cast: [], tech: [], trailer: false, seerr: false, jf: true, ms: 1 }, o); }
const CW = [
  M({ title: 'Nordlicht', type: 'Episode', series: true, ep: 'S2 · F5', name: 'Die lange Nacht', img: 'polarlicht', prog: .42, rating: 8.1, fsk: 'FSK 12', tech: ['4K','Dolby Vision','Dolby Atmos'], trailer: true,
    ov: 'Während über dem Fjord die Polarnacht beginnt, findet Ida im alten Funkhaus eine Nachricht, die zwanzig Jahre zu spät angekommen ist.', cast: ['Mara Lindqvist','Jonas Brekke','Ilse Vang'] }),
  M({ title: 'Der Leuchtturm', year: 2023, min: 118, genre: 'Drama', img: 'meer', prog: .65, rating: 7.4, critic: 88, fsk: 'FSK 12', tech: ['1080p','5.1'], trailer: true,
    ov: 'Ein Winter allein auf der Insel: Der neue Wärter merkt bald, dass das Licht nicht nur Schiffe lenkt.', cast: ['Henrik Aalto','Greta Sommer'] }),
  M({ title: 'Neonstadt', type: 'Episode', series: true, ep: 'S1 · F3', name: 'Spiegel', img: 'neon', prog: .18, rating: 7.9, fsk: 'FSK 16', tech: ['4K','HDR10','Dolby Atmos'],
    ov: 'In einer Stadt, die nie dunkel wird, sucht eine Hackerin den Menschen hinter ihrem eigenen Spiegelbild.', cast: ['Yara Okafor','Lev Marten'] }),
  M({ title: 'Wüstenwind', year: 2022, min: 104, genre: 'Abenteuer', img: 'wueste', prog: .81, rating: 6.9, critic: 54, fsk: 'FSK 12', tech: ['4K','HDR10','7.1'],
    ov: 'Zwei Fremde, ein liegengebliebener Jeep und dreihundert Kilometer Sand bis zur nächsten Stadt.', cast: ['Samir Haddad','Lotte Kranz'] }),
  M({ title: 'Gipfelsturm', year: 2021, min: 97, genre: 'Dokumentation', img: 'berge', prog: .3, rating: 7.7, fsk: 'FSK 0', tech: ['1080p','Stereo'],
    ov: 'Eine Seilschaft, ein Wetterfenster von sechs Stunden und die steilste Nordwand der Alpen.' }),
];
const S1 = { seerr: true, jf: false };
const POP = [
  M({ title: 'Sternenstaub', year: 2025, min: 131, genre: 'Science-Fiction', img: 'weltall', rating: 7.8, seerr: true, jf: true, ms: 5, trailer: true, tech: ['4K','Dolby Vision','Dolby Atmos'], fsk: 'FSK 12',
    ov: 'Die letzte Mission der Raumstation soll Routine sein, bis die Sensoren ein zweites Schiff im Orbit melden.', cast: ['Nora Vehl','Tomasz Rek','Ada Quist'] }),
  M({ title: 'Herbstlaub', type: 'Series', year: 2024, genre: 'Drama', img: 'herbst', rating: 8.2, ...S1, trailer: true, ov: 'Eine Familie, ein Weingut und der Herbst, in dem alles verkauft werden soll.', cast: ['Clara Wendt','Paul Ivers'] }),
  M({ title: 'Canyon Run', year: 2025, genre: 'Action', img: 'canyon', rating: 7.1, ...S1, ms: 2, label: 'Angefragt', ov: 'Ein Rennen quer durch die Schluchten, bei dem nur eine ankommen darf.' }),
  M({ title: 'Stille Wasser', type: 'Series', year: 2025, genre: 'Thriller', img: 'see', rating: 7.6, seerr: true, jf: true, ms: 5, tech: ['4K','HDR10','5.1'], fsk: 'FSK 16', ov: 'Am Ufer des Bergsees verschwindet ein Kind, und das ganze Dorf schweigt.' }),
  M({ title: 'Waldgeister', year: 2024, genre: 'Fantasy', img: 'wald', rating: 7.3, ...S1, ov: 'Tief im alten Wald gibt es einen Pfad, der nur bei Nebel sichtbar wird.' }),
  M({ title: 'Schneefall', year: 2025, genre: 'Krimi', img: 'schnee', rating: 7.0, ...S1, ms: 3, label: 'Wird geladen', ov: 'Eingeschneit in einer Berghütte, und einer der Gäste ist nicht, wer er vorgibt.' }),
  M({ title: 'Stadt der Lichter', type: 'Series', year: 2023, genre: 'Komödie', img: 'stadt', rating: 7.5, ...S1, ov: 'Vier Freundinnen eröffnen ein Restaurant mitten in der teuersten Straße der Stadt.' }),
];
const REQ = [POP[2], POP[5], M({ title: 'Polarkreis', type: 'Series', year: 2024, genre: 'Dokumentation', img: 'polarlicht', rating: 8.4, ...S1, ms: 4, label: 'Teilweise verfügbar', ov: 'Ein Jahr mit den Menschen, die nördlich des Polarkreises leben.' })];
const NETFLIX = [
  M({ title: 'Kalte Spur', year: 2025, genre: 'Krimi', img: 'schnee', rating: 7.4, ...S1, service: 'netflix', ov: OV['Krimi'] }),
  M({ title: 'Sommer in Ligurien', year: 2024, genre: 'Komödie', img: 'meer', rating: 7.2, ...S1, service: 'netflix', ov: OV['Komödie'] }),
  M({ title: 'Die Brücke von Aarhus', type: 'Series', year: 2025, genre: 'Thriller', img: 'stadt', rating: 7.9, ...S1, service: 'netflix', ov: OV['Thriller'] }),
  M({ title: 'Funkstille', year: 2025, genre: 'Science-Fiction', img: 'neon', rating: 7.0, ...S1, service: 'netflix', ov: OV['Science-Fiction'] }),
];
const POOL = {
  28: ['Schnellfeuer','Grenzgänger','Nachtzug nach Riga','Kaltfront','Der letzte Pass','Stahlregen'],
  35: ['Familienfest','Zwei linke Hände','Ferien im Funkloch','Tante Gerdas Erbe','Kaffee und Konsorten','Umzugschaos'],
  18: ['Leise Jahre','Das Haus am Deich','Zwischen den Gleisen','Morgenrot','Die Schneiderin','Fernweh'],
  53: ['Doppelgänger','Code Rot','Im toten Winkel','Schattenmann','Die Akte Lorenz','Nachtschicht'],
  878: ['Orbit 9','Signal aus der Tiefe','Exodus','Lichtjahre','Die Kolonie','Zeitfenster'],
  80: ['Mord am Kanal','Die stille Zeugin','Kommissarin Brandt','Spurensuche','Eiskalt','Hafenmord'],
};
const GENERIC = ['Der lange Weg','Über den Wolken','Die Rückkehr','Nebelland','Am Ende der Straße','Zwölf Tage','Das Versprechen','Unter Strom'];
const genreCache = {};
function genreItems(id) {
  if (genreCache[id]) return genreCache[id];
  const name = gName(id), titles = POOL[id] || GENERIC.map(t => t + ' ');
  return genreCache[id] = titles.slice(0, 6).map((t, i) => M({ title: t.trim(), year: 2025 - (i % 3), genre: name, img: IMGS[(id + i * 5) % IMGS.length], rating: +(6.6 + ((id + i * 7) % 18) / 10).toFixed(1),
    seerr: true, jf: i % 3 === 0, ms: i % 3 === 0 ? 5 : (i % 4 === 1 ? 2 : 1), label: i % 4 === 1 && i % 3 ? 'Angefragt' : null, type: i % 2 ? 'Series' : 'Movie', ov: OV[name] || 'Eine Geschichte über Mut, Freundschaft und die Frage, was man zurücklässt.' }));
}
const JFPOP = [CW[1], CW[3], CW[4], POP[0], POP[3]].map(x => ({ ...x }));
JFPOP.forEach(x => { x.seerr = false; });
const JFGENRES = [['Drama', [CW[1], POP[3]]], ['Abenteuer', [CW[3], CW[4]]]];

const APPS = [
  ['ARD Mediathek','#1b3f8f'],['arte','#d1461c'],['Datei-Manager','#3a4252',1],['Disney+','#0f2c6b'],['Google Play Store','#2d3a4a',1],['Jellyfin','#3b2a6e'],['Joyn','#1e1e2a'],['Kodi','#1f6fa3'],
  ['Netflix','#7a0d12'],['Plezy','#2b5c8a'],['Prime Video','#123a52'],['RTL+','#5b1b3a'],['Spotify','#14532d'],['Tidal','#111318'],['Twitch','#4b2b8a'],['VLC','#a24b0e'],['WOW','#1a2e4a'],['YouTube','#8f1b1b'],['ZDFmediathek','#c65a0f'],
].map(([label, color, sys]) => ({ pkg: label.toLowerCase().replace(/\W/g, ''), label, color, sys: !!sys }));
const appBy = p => APPS.find(a => a.pkg === p);

const ROOMS = [['wohn','Wohnzimmer'],['kueche','Küche'],['schlaf','Schlafzimmer'],['buero','Büro']];
const HOME_ROOM = 'wohn';
const E = (id, name, o = {}) => ({ id, name, domain: id.split('.')[0], on: false, avail: true, pct: 100, dim: false, kelvin: false, ...o });
const HA = {
  wohn: [E('scene.film','Film',{mdi:'\u{F0FCE}'}),E('scene.gemuetlich','Gemütlich',{mdi:'\u{F04B9}'}),E('scene.nacht','Nacht',{mdi:'\u{F0594}'}),
    E('climate.heizung','Heizung',{target:21.5,ist:20.5,min:7,max:30,step:.5}),
    E('light.decke','Deckenlicht',{on:true,pct:70,dim:true,kelvin:true}),E('light.stehlampe','Stehlampe',{on:true,pct:40,dim:true,kelvin:true}),
    E('light.lese','Leselampe',{dim:true,pct:60}),E('light.led','LED-Leiste',{dim:true,pct:30,kelvin:true}),
    E('switch.tvbank','Steckdose TV-Bank',{on:true}),E('switch.luft','Luftreiniger',{avail:false})],
  kueche: [E('scene.kochen','Kochen',{mdi:'\u{F0A70}'}),E('scene.aus','Alles aus',{mdi:'\u{F0904}'}),E('light.kdecke','Deckenlicht',{dim:true,pct:80}),E('light.theke','Theke',{on:true,pct:55,dim:true}),E('switch.kaffee','Kaffeemaschine')],
  schlaf: [E('climate.sheiz','Heizung',{target:18,ist:18.5,min:7,max:30,step:.5}),E('light.bett','Bettlicht',{dim:true,pct:25,kelvin:true}),E('light.schrank','Schranklicht')],
  buero: [E('scene.arbeiten','Arbeiten',{mdi:'\u{F1253}'}),E('light.tisch','Schreibtisch',{on:true,pct:90,dim:true,kelvin:true}),E('switch.drucker','Drucker')],
};

/* ---------- Zustand ---------- */
const cfg = { handy: true, handys: ['iPhone von Lena'], handyName: 'Wohnzimmer', theme: 'DARK', place: 0, app: 'Jellydroid', used: ['netflix','prime','disney'], rows: ['netflix'], minRating: 7, minVotes: 300, yearsBack: 3,
  homeOnly: true, hideWatched: true, showRequests: true, genres: [28,35,18,53,878,80], airplay: true, airName: 'Wohnzimmer', airPin: false, side: { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' }, sideOrder: ['ha', 'src', 'net', 'audio', 'air'], url: 'https://mediathek.example', seerrUrl: 'https://anfragen.example' };
const VOTES = [50,100,200,300,500,1000,2000], YEARS = [1,2,3,5,10,0], RATINGS = [5,5.5,6,6.5,7,7.5,8,8.5,9];
const st = {
  tab: 0, jf: 'ready', seerr: true, ha: true, cwOn: true, barHidden: false,
  cw: CW.slice(), hidden: new Set(), notInt: new Set(),
  startFocus: null, startSection: -1, rowsFocused: false, focusedRow: 0, discFocus: null,
  hero: { 0: { idx: 0, prog: 0 }, 1: { idx: 0, prog: 0 } }, settled: { 0: null, 1: null },
  favs: ['plezy','netflix','youtube','primevideo','disney','tidal','spotify','ardmediathek'], moving: null,
  search: { open: false, query: '', results: [], resultsFor: '', error: null, popup: false, filter: 0 },
  dlg: [], // Stapel: {t:'detail'|'menu'|'cfg'|'login'|'popup', ...}
  side: { open: false, view: 'Main', prevView: null, lastMain: 0, rooms: false, room: HOME_ROOM, filter: 0, detail: null, setup: false, air: true, audio: 'tv', btDev: 'kh', lastK: 'sGear' },
  pl: null, bell: false, bellPrev: null, menuKey: 'Menu (Standard)',
};
const isLight = () => cfg.theme === 'LIGHT' || (cfg.theme === 'AUTO' && daylight(PLACES[cfg.place][1], PLACES[cfg.place][2]));
/* data/Sun.kt: hell von 1 h nach Sonnenaufgang bis 1 h vor Sonnenuntergang */
function daylight(lat, lon) {
  const now = new Date(), start = new Date(now.getFullYear(), 0, 0), n = Math.floor((now - start) / 864e5);
  const rad = Math.PI / 180, decl = 23.44 * rad * Math.sin(rad * 360 / 365 * (n - 81));
  const cosH = (Math.sin(-0.833 * rad) - Math.sin(lat * rad) * Math.sin(decl)) / (Math.cos(lat * rad) * Math.cos(decl));
  if (cosH < -1) return true; if (cosH > 1) return false;
  const H = Math.acos(cosH) / rad / 15, B = rad * 360 / 365 * (n - 81), eot = 9.87 * Math.sin(2 * B) - 7.53 * Math.cos(B) - 1.5 * Math.sin(B);
  const noonUtc = 12 - lon / 15 - eot / 60, utc = now.getUTCHours() + now.getUTCMinutes() / 60;
  return utc > noonUtc - H + 1 && utc < noonUtc + H - 1;
}

/* ---------- Ableitungen (JellyfinClient.MediaItem, Discover.kt) ---------- */
const sub = m => m.type === 'Episode' ? [m.ep, m.name].filter(Boolean).join(' · ') : [SERV[m.service] || m.label, m.year, m.min ? m.min + ' Min' : null, m.genre].filter(Boolean).join(' · ') || null;
const isReqable = m => m.seerr && !m.jf;
const playLabel = m => m.service ? `▶  In ${SERV[m.service]} öffnen` : isReqable(m) ? (m.ms <= 1 ? '＋  Anfragen' : '◷  Angefragt') : m.type === 'Episode' ? '▶  Weiterschauen' : '▶  Abspielen';
const hitStatus = m => (!m.seerr || m.jf) ? 'ok' : m.ms > 1 ? 'req' : 'miss';
const kindLine = m => [m.type === 'Series' ? 'Serie' : 'Film', m.year].filter(Boolean).join(' · ');
const visible = list => list.filter(m => !st.notInt.has(m.title));
const img = k => IMG[k] || '';
const TRACKS = [['Weit weg von hier', 'Mara Lindqvist', 'polarlicht', 214, ['FLAC', '24 Bit · 96 kHz', '4,1 Mbit/s']], ['Nordwind', 'Ilse Vang', 'herbst', 187, ['MP3', '320 kbit/s']], ['Nachtschicht', 'Jonas Brekke', 'see', 242, ['FLAC', '16 Bit · 44,1 kHz', '0,9 Mbit/s']], ['Morgengrauen', 'Mara Lindqvist', 'berge', 199, ['AAC', '256 kbit/s']]];
const MUS = { on: true, playing: true, i: 0, pos: 63, shown: false };
// Musik-Kapsel nur über Music Assistant: Player aus Konfiguration › Home Assistant › Music Assistant
const MA_PLAYERS = ['Marantz CINEMA 70s', 'Küche'];
const mmss = s => Math.floor(s / 60) + ':' + String(Math.floor(s % 60)).padStart(2, '0');
const cwList = () => st.jf === 'ready' && st.cwOn ? st.cw.filter(m => !st.hidden.has(m.title)) : [];
function popular() { return visible(st.seerr ? POP : JFPOP); }
function discRows() {
  const rows = [];
  if (st.seerr) {
    const p = popular(); if (p.length) rows.push(['Beliebt', 'Gerade gefragt', p]);
    if (cfg.showRequests && REQ.length) rows.push(['Deine Anfragen', 'Seerr', REQ]);
    cfg.rows.forEach(k => { const it = visible(k === 'netflix' ? NETFLIX : []); if (it.length) rows.push(['Neu bei ' + SERV[k], 'Gut bewertet', it]); });
    cfg.genres.forEach(g => { const it = visible(genreItems(g)); if (it.length) rows.push([gName(g), 'Beliebt im Genre', it]); });
  } else {
    const p = popular(); if (p.length) rows.push(['Neu in deiner Mediathek', 'Jellyfin', p]);
    rows.push(null);
    JFGENRES.forEach(([g, it]) => rows.push([g, 'Genre', visible(it)]));
  }
  return rows;
}
const ITEMS = {}; // id -> item (für Fokus und Klicks)
const reg = m => (ITEMS[m.id] = m, m.id);

/* ---------- Fokus-Registry ---------- */
const REG = {};
let FK = null;
const F = (k, o = {}) => { REG[k] = o; return ` data-f data-k="${k}"`; };
const el = k => tv.querySelector(`[data-k="${CSS.escape(k)}"]`);

/* ---------- Bausteine ---------- */
/* Symbol vor dem Text (▶ ＋ ◷ ✓) bekommt in der Pille einen eigenen Kreis (Entwurf 2026-12-06) */
const GLY = { '▶': 'play', '＋': 'plus', '◷': 'clock', '✓': 'check', '⊘': 'eyeoff', '⏯': 'youtube' };
const lbl = (t, s = 14) => { const g = GLY[[...t][0]]; return g ? `<span class="pic l ${g}">${ic(g, g === 'youtube' ? 20 : s)}</span>${esc(t.replace(/^\S+\s+/, ''))}` : esc(t); };
const pill = (k, text, primary, o) => `<div class="pill${primary ? ' p' : ''}"${F(k, o)}>${lbl(text)}</div>`;
function meta(m, tech = []) {
  let h = '';
  if (m.rating != null) h += `<span class="badge"><b style="background:#F5C518;color:#000">${m.seerr ? 'TMDB' : 'IMDb'}</b><span>&nbsp;${m.rating.toFixed(1)}</span></span>`;
  if (m.critic != null) h += `<span class="badge"><b style="background:rgba(255,255,255,.2);color:rgb(var(--ink))">${m.critic >= 60 ? '🍅' : '🤢'}</b><span>&nbsp;${m.critic} %</span></span>`;
  const s = m.type === 'Episode' ? null : sub(m);
  if (s) h += `<span class="t-body" style="color:rgba(var(--ink),.8)">${esc(s)}</span>`;
  if (tech.length) { if (s) h += `<span class="t-body" style="color:rgba(var(--ink),.6)">·</span>`; h += `<span class="tech">${tech.map(t => `<span>${esc(t)}</span>`).join('')}</span>`; }
  if (m.fsk) h += `<span class="t-body" style="color:rgba(var(--ink),.6)">${esc(m.fsk)}</span>`;
  return `<div class="meta">${h}</div>`;
}
function chip(s, focusedRow, small) {
  const L = isLight(); let bg, fg;
  if (s === 'ok') [bg, fg] = focusedRow ? ['#1E7A3A', '#fff'] : ['rgba(95,211,154,.2)', L ? '#1E6B35' : '#9BE8AC'];
  else if (s === 'req') [bg, fg] = focusedRow ? ['#9A5B00', '#fff'] : ['rgba(255,200,110,.2)', L ? '#7A4700' : '#FFD08A'];
  else [bg, fg] = focusedRow ? ['var(--inv)', 'rgb(var(--ink))'] : ['rgba(var(--ink),.12)', 'rgb(var(--ink))'];
  const label = { ok: 'Vorhanden', req: 'Angefragt', miss: '＋  Anfragen' }[s];
  return `<span class="chip${small ? ' sm' : ''}" style="background:${bg};color:${fg};white-space:pre">${lbl(label, 10)}</span>`;
}

/* ---------- Leiste ---------- */
const TABS = ['Startseite', 'Entdecken', 'Apps'];
function musicCap() {
  if (!(MUS.on && st.ha && st.maUse !== false) || st.search.open) return '';
  const t = TRACKS[MUS.i], r = k => 'mc' + k;
  return `<div class="glass mcap${MUS.shown ? '' : ' in'}" id="mcap">
    <div class="mcov"${F('mCov', { ok: openMusic })}><img src="${img(t[2])}" alt=""></div>
    <div class="cbtn"${F('mPrev', { ok: () => musicStep(-1, 'mPrev') })}>${ic('prev', 16)}</div>
    <div class="cbtn"${F('mPlay', { ok: () => { MUS.playing = !MUS.playing; renderBar(); focus('mPlay'); } })}>${ic(MUS.playing ? 'pause' : 'play', 16)}</div>
    <div class="cbtn"${F('mNext', { ok: () => musicStep(1, 'mNext') })}>${ic('next', 16)}</div></div>`;
}
function musicStep(d, k) { MUS.i = (MUS.i + d + TRACKS.length) % TRACKS.length; MUS.pos = 0; renderBar(); focus(k); const f = st.dlg.find(x => x.t === 'music'); if (f) renderDlg(); }
/* Vollbild-Player: nach 10 s ohne Taste verschwinden die Knöpfe, der Schimmer wird schwächer (nicht null); erste Taste weckt nur auf */
let musT = 0;
function musicArm() { clearTimeout(musT); musT = setTimeout(() => { MUS.idle = true; const e = $('.mfs'); if (e) e.classList.add('idle'); }, 10000); }
function musicWake(key) {
  if (!st.dlg.some(x => x.t === 'music')) return false;
  const was = !!MUS.idle; MUS.idle = false; const e = $('.mfs'); if (e) e.classList.remove('idle'); musicArm();
  return false;
}
function musicSeek(d) { const t = TRACKS[MUS.i]; MUS.pos = Math.max(0, Math.min(t[3] - 1, MUS.pos + d * 10)); const f = $('#mfFill'); if (f) { f.style.width = MUS.pos / t[3] * 100 + '%'; $('#mfPos').textContent = mmss(MUS.pos); } }
function openMusic() { MUS.idle = false; pushDlg({ t: 'music', first: 'mfPlay' }); musicArm(); }
function musicHTML() {
  const t = TRACKS[MUS.i];
  return `<div class="mfs${MUS.idle ? ' idle' : ''}"><div class="back48 mfb"${F('mfBack', { ok: popDlg })}>${ic('back', 20)}</div>
    <div class="mfcw"><img class="mfg" src="${img(t[2])}" alt=""><div class="mfc"><img src="${img(t[2])}" alt=""></div></div>
    <div class="mfx"><div class="mfr">${esc(st.maName || MA_PLAYERS[0])}</div><h2>${esc(t[0])}</h2><div class="mfa">${esc(t[1])}</div><div class="mfq">${t[4].map((x, i) => `<span${i ? '' : ' class="hi"'}>${esc(x)}</span>`).join('')}</div>
      <div class="mft"${F('mfTl', { key: d => d === 'left' || d === 'right' ? (musicSeek(d === 'left' ? -1 : 1), true) : false, ok: () => { MUS.playing = !MUS.playing; renderBar(); renderDlg(); focus('mfTl'); } })}><div class="tr"><i class="fill" id="mfFill" style="width:${MUS.pos / t[3] * 100}%"></i></div><div class="mfn"><span id="mfPos">${mmss(MUS.pos)}</span><span>${mmss(t[3])}</span></div></div>
      <div class="mfk"><div class="mfki"><div class="mfbn"${F('mfPrev', { ok: () => musicStep(-1, 'mfPrev') })}>${ic('prev', 26)}</div><div class="mfbn big"${F('mfPlay', { ok: () => { MUS.playing = !MUS.playing; renderBar(); renderDlg(); focus('mfPlay'); } })}>${ic(MUS.playing ? 'pause' : 'play', 32)}</div><div class="mfbn"${F('mfNext', { ok: () => musicStep(1, 'mfNext') })}>${ic('next', 26)}</div></div></div></div></div>`;
}
setInterval(() => { if (!MUS.on || !MUS.playing) return; const t = TRACKS[MUS.i]; MUS.pos = (MUS.pos + 1) % t[3]; const f = $('#mfFill'); if (f) { f.style.width = MUS.pos / t[3] * 100 + '%'; $('#mfPos').textContent = mmss(MUS.pos); } }, 1000);
function renderBar(fromW) {
  const s = st.search, now = new Date();
  $('#bar').className = st.barHidden ? 'hide' : '';
  $('#bar').innerHTML = `
  <div class="glass tabcap${s.open ? ' open' : ''}" id="tabcap">
    <div class="lupe"${F('lupe', { can: () => !st.search.open, ok: openSearch })}>${ic('search', 17)}<span class="lt">Suchen</span></div><div class="lgap"></div>
    <div class="tabs" id="tabs"><div class="lens" id="lens"></div>${TABS.map((t, i) => `<div class="tab${i === st.tab ? ' on' : ''}"${F('tab' + i, { tab: i, can: () => !st.search.open, focus: () => selectTab(i), ok: () => selectTab(i) })}>${t}</div>`).join('')}</div>
    <div class="sfield"><input id="sq" placeholder="Filme und Serien" autocomplete="off" spellcheck="false" value="${esc(s.query)}"${F('sfield', { input: true, can: () => st.search.open, key: fieldKey })}>
      ${s.query ? `<div class="sclr"${F('sclr', { ok: () => { st.search.query = ''; runSearch(); renderBar(); focus('sfield'); } })}>${ic('close', 11)}</div>` : ''}</div>
  </div>
  <div class="rgrp">${musicCap()}<div class="glass syscap" id="syscap"><span class="clock">${hhmm(now)}</span><span class="sdot"></span>
    <div class="cbtn"${F('acct', { ok: () => toast('Öffnet die Google-Kontoeinstellungen') })}><span class="av"><span>•</span></span></div>
    <div class="cbtn"${F('sideBtn', { ok: () => openSide('Main') })}>${ic('sidebar', 16)}</div>
    <div class="cbtn"${F('haBtn', { ok: () => openSide('Ha') })}>${ic('house', 16)}</div>
  </div></div>`;
  MUS.shown = !!(MUS.on && st.ha && st.maUse !== false && !s.open);
  const q = $('#sq');
  q.addEventListener('input', () => { st.search.query = q.value; runSearch(); const had = !!el('sclr'); if (had !== !!q.value) { renderBar(); focus('sfield'); } renderOver(); });
  if (s.open) sizeCapsule(true, fromW);
  requestAnimationFrame(placeLens);
}
const hhmm = d => d.toTimeString().slice(0, 5);
function placeLens() {
  const t = el('tab' + st.tab), l = $('#lens'); if (!t || !l) return;
  l.style.left = t.offsetLeft + 'px'; l.style.width = t.offsetWidth + 'px';
}
let closedW = 0;
function sizeCapsule(open, fromW) {
  const cap = $('#tabcap'); if (!cap) return;
  if (open) { const openW = $('#bar').offsetWidth - $('#syscap').offsetWidth - 12; if (fromW) animCap(fromW, openW); else cap.style.width = openW + 'px'; }
  else cap.style.width = '';
}
function selectTab(i) {
  if (st.tab === i) return;
  st.tab = i; st.barHidden = false; st.rowsFocused = false; st.startSection = -1; st.startFocus = null;
  tv.querySelectorAll('.tab').forEach((t, j) => t.classList.toggle('on', j === i));
  placeLens(); $('#bar').className = ''; renderContent(); updateBackdrop();
}

/* ---------- Titelbild (FeaturedHero) ---------- */
function featured(p) {
  const items = p === 0 ? cwList() : popular();
  return items.filter(m => m.img).slice(0, 6);
}
function heroShown(p) {
  const f = featured(p), h = st.hero[p];
  if (h.idx >= f.length) h.idx = 0;
  const carousel = f[h.idx] ? [f[h.idx], p === 0 ? 'Weiterschauen' : 'Beliebt'] : null;
  const paused = p === 0 ? !!st.startFocus : st.rowsFocused;
  const settled = st.settled[p];
  return paused && settled ? settled : carousel || settled;
}
function heroStage(p) {
  if (p === 0) { const first = cwList().length ? 0 : 1; return st.startSection < 0 ? 0 : st.startSection === first ? 1 : 2; }
  return !st.rowsFocused ? 0 : st.focusedRow === 0 ? 1 : 2;
}
const heroInner = (m, eyebrow) => !m ? '' : `<div>
  <div class="t-eye eye">${esc(eyebrow.toUpperCase())}</div>
  <h1 class="t-head">${esc(m.title)}</h1>
  <div class="full">${meta(m)}<div class="t-body ov">${esc(m.ov || '')}</div></div>
  ${sub(m) ? `<div class="t-body cs">${esc(sub(m))}</div>` : ''}</div>`;
function heroHTML(p) {
  const sh = heroShown(p), f = featured(p), m = sh && sh[0];
  if (m) reg(m);
  const dots = f.length > 1 ? `<div class="dots${(p === 0 ? !!st.startFocus : st.rowsFocused) ? ' dimd' : ''}" id="dots${p}"${F('dots' + p, { key: d => heroStep(p, d) })}>${f.map((_, i) => `<span class="dot${i === st.hero[p].idx ? ' a' : ''}">${i === st.hero[p].idx ? '<i></i>' : ''}</span>`).join('')}</div>` : '';
  return `<div class="hero s${heroStage(p)}" id="hero${p}" data-shown="${m ? m.id + sh[1] : ''}">
    <div class="hx" id="hx${p}">${heroInner(m, sh ? sh[1] : '')}</div>
    <div class="hbtns"><div class="g">${m ? pill('h' + p + 'play', playLabel(m), true, { ok: () => primary(curHero(p)) }) + pill('h' + p + 'det', 'Details', false, { ok: () => openDetail(curHero(p), p === 0 ? 'start' : 'disc') })
      + (p === 0 ? pill('h0done', '✓  Gesehen', false, { ok: () => complete(curHero(0)) }) : '') : ''}</div><div class="sp"></div>${dots}</div></div>`;
}
const curHero = p => { const s = heroShown(p); return s && s[0]; };
function heroStep(p, d) {
  if (d !== 'left' && d !== 'right') return false;
  const f = featured(p), n = st.hero[p].idx + (d === 'left' ? -1 : 1);
  if (n < 0 || n >= f.length) return d === 'right';
  st.hero[p].idx = n; st.hero[p].prog = 0; updateHero(p, true); return true;
}
function updateHero(p, force) {
  const h = $('#hero' + p); if (!h) return;
  h.className = 'hero s' + heroStage(p);
  const sh = heroShown(p), key = sh ? sh[0].id + sh[1] : '';
  const dots = $('#dots' + p);
  if (dots) {
    dots.classList.toggle('dimd', p === 0 ? !!st.startFocus : st.rowsFocused);
    [...dots.children].forEach((d, i) => { const a = i === st.hero[p].idx; d.classList.toggle('a', a); d.innerHTML = a ? '<i></i>' : ''; });
  }
  if (h.dataset.shown !== key || force) {
    h.dataset.shown = key;
    const hx = $('#hx' + p), old = hx.firstElementChild, nu = document.createElement('div');
    nu.innerHTML = heroInner(sh && sh[0], sh ? sh[1] : ''); const node = nu.firstElementChild || nu;
    node.style.opacity = 0; hx.appendChild(node);
    requestAnimationFrame(() => { node.style.opacity = 1; if (old) old.style.opacity = 0; });
    setTimeout(() => { if (old && old.parentNode) old.remove(); }, 620);
    const play = el('h' + p + 'play'); if (play && sh) play.innerHTML = lbl(playLabel(sh[0]));
    if (p === st.tab) updateBackdrop();
  }
}
/* Durchlauf: alle 10 s, Balken füllt sich (HERO_INTERVAL_MS) */
let lastT = performance.now();
function tick(t) {
  const dt = t - lastT; lastT = t;
  [0, 1].forEach(p => {
    if (p !== st.tab) return;
    const f = featured(p), paused = p === 0 ? !!st.startFocus : st.rowsFocused, h = st.hero[p];
    if (f.length < 2 || paused || st.dlg.length) { paintProg(p); return; }
    h.prog += dt / 10000;
    if (h.prog >= 1) { h.prog = 0; h.idx = (h.idx + 1) % f.length; updateHero(p); }
    paintProg(p);
  });
  requestAnimationFrame(tick);
}
function paintProg(p) { const i = tv.querySelector(`#dots${p} .dot.a i`); if (i) i.style.width = (st.hero[p].prog * 100) + '%'; }

/* Hintergrund (LauncherApp: Titelbild über dem Standard-Hintergrund) */
let bdCur = null, bdFlip = false;
function updateBackdrop() {
  let url = null;
  if (st.tab < 2) { const p = st.tab; if (p === 0 ? cwList().length : st.jf === 'ready') { const m = curHero(p); url = m ? img(m.img) : null; } }
  $('#hb').classList.toggle('on', !!url);
  if (url && url !== bdCur) {
    bdCur = url; bdFlip = !bdFlip;
    const a = $(bdFlip ? '#hbB' : '#hbA'), b = $(bdFlip ? '#hbA' : '#hbB');
    a.src = url; a.style.opacity = 1; b.style.opacity = 0;
  }
}

/* ---------- Reihen ---------- */
function mediaTile(m, w, row) {
  reg(m);
  return `<div class="mt" style="width:${w}px"${F('t_' + row + '_' + m.id, { item: m.id, ok: () => tileClick(m, row) })}>
    <div class="img"><img src="${img(m.img)}" alt="">${m.prog != null ? `<span class="prog"><i style="width:${m.prog * 100}%"></i></span>` : ''}</div>
    <div class="t-tile tt">${esc(m.title)}</div><div class="st">${esc(sub(m) || '')}</div></div>`;
}
function mediaRow(key, title, src, items, w, fade, ri) {
  return `<div data-row="${ri}" id="row_${key}"><div class="rtitle" style="padding-top:6px"><span class="t-row">${esc(title)}</span><span class="src">  ${esc(src)}</span></div>
    <div class="hrow${fade ? ' fadeR' : ''}" data-hs="1"><div class="in" style="gap:12px;padding:12px 136px 16px 48px">${items.map(m => mediaTile(m, w, key)).join('')}</div></div></div>`;
}
function appTile(a, w, fromFav) {
  const mv = st.moving === a.pkg;
  return `<div class="at${mv ? ' mv' : ''}" style="width:${w};background:${a.color}"${F((fromFav ? 'fa_' : 'ap_') + a.pkg, { ok: () => st.moving ? endMove() : launch(a), long: () => openMenu(a, fromFav), key: mv ? moveKey : null })}>
    <span class="bn">${esc(a.label)}</span>${mv ? '<span class="mvk">‹   ›</span>' : ''}</div>`;
}
const tileClick = (m, row) => row === 'cw' ? openDetail(m, 'start') : openDetail(m, 'disc');

/* ---------- Seiten ---------- */
function renderContent() {
  const c = $('#content');
  if (st.tab === 0) c.innerHTML = startHTML();
  else if (st.tab === 1) c.innerHTML = discHTML();
  else c.innerHTML = appsHTML();
  tv.querySelectorAll('[data-hs]').forEach(r => r._x = 0);
  if (st.tab === 2) $('#vs2').addEventListener('scroll', () => {});
}
function startHTML() {
  const cw = cwList();
  const hero = cw.length ? heroHTML(0) : '<div style="height:24px;flex:none"></div>';
  let cwBlock = '';
  if (cw.length) cwBlock = `<div id="cw0">${mediaRow('cw', 'Weiterschauen', 'Jellyfin', cw, 264, true, 0)}</div>`;
  else if (st.jf !== 'ready') cwBlock = `<div class="t-body" style="color:var(--dim);padding:4px 0 8px 48px">Melde dich unter Entdecken bei Jellyfin an, dann erscheint hier Weiterschauen.</div>`;
  const favs = st.favs.map(appBy).filter(Boolean);
  return `<div style="display:flex;flex-direction:column;height:100%">${hero}
    <div class="vscroll" data-vs="min" style="flex:1"><div class="in" style="transition:transform .35s">
      ${cwBlock}<div style="height:6px"></div>
      <div id="fav0"><div class="rtitle"><span class="t-row">Favoriten</span><span class="src">  Apps</span>${st.moving ? '<span class="t-body" style="color:var(--dim);white-space:pre">   Mit ‹ und › verschieben, OK oder Zurück zum Beenden.</span>' : ''}</div>
      <div style="height:10px"></div>
      <div class="hrow fadeR" data-hs="1"><div class="in" style="gap:11px;padding:12px 136px 30px 48px">${favs.map(a => appTile(a, '124px', true)).join('')}
        ${st.moving ? '' : `<div class="at add" style="width:124px"${F('addTile', { ok: () => { selectTab(2); focus('tab2'); } })}><span>+</span></div>`}</div></div></div>
      <div style="height:30px"></div></div></div></div>`;
}
function discHTML() {
  if (st.jf === 'none' || st.jf === 'code') {
    const code = st.jf === 'code';
    return `<div style="padding:28px 40px 0 48px;max-width:688px">
      <div class="t-eye" style="color:rgba(var(--ink),.85)">JELLYFIN</div><div style="height:6px"></div>
      <div class="t-head">Mit Jellyfin verbinden</div><div style="height:10px"></div>
      <div class="t-body" style="color:var(--dim)">${code ? 'Öffne Jellyfin auf dem Handy oder im Browser, geh zu Profil › Quick Connect und gib diesen Code ein:' : 'Damit Weiterschauen und Beliebt hier erscheinen, meldest du dich einmal mit Quick Connect an. Ein Passwort brauchst du dafür nicht.'}</div>
      ${code ? '<div style="height:14px"></div><div class="t-head" style="font-size:56px;letter-spacing:6px;line-height:64px">573018</div><div style="height:8px"></div><div class="t-body" style="color:var(--dim)">Der Fernseher wartet auf deine Bestätigung …</div>' : ''}
      <div style="height:18px"></div><div style="display:flex">${pill('qc', code ? 'Neuen Code holen' : 'Code anzeigen', true, { ok: () => { st.jf = 'code'; renderContent(); focus('qc'); } })}</div></div>`;
  }
  const rows = discRows();
  return `<div style="display:flex;flex-direction:column;height:100%">${heroHTML(1)}
    <div class="vscroll" id="vs1" data-vs="lead" style="flex:1;-webkit-mask-image:linear-gradient(90deg,#000 calc(100% - 96px),transparent);mask-image:linear-gradient(90deg,#000 calc(100% - 96px),transparent)"><div class="in" style="transition:transform .35s">
    ${rows.map((r, i) => r ? mediaRow('d' + i, r[0], r[1], r[2], 200, false, i) : `<div data-row="${i}" style="padding:10px 0 18px 48px">
      <div class="t-row" style="color:rgba(var(--ink),.92)">Deine Anfragen und Trends</div><div style="height:4px"></div>
      <div class="t-body" style="color:var(--dim)">Melde dich einmal bei Seerr an, dann erscheinen hier deine Anfragen und was gerade beliebt ist.</div><div style="height:12px"></div>
      <div style="display:flex">${pill('seerrConnect', 'Seerr verbinden', true, { ok: () => pushDlg({ t: 'login' }) })}</div></div>`).join('')}
    <div style="height:300px"></div></div></div></div>`;
}
function appsHTML() {
  return `<div style="height:24px"></div><div class="rtitle"><span class="t-row">Alle Apps</span><span class="src">  ${APPS.length} Apps</span></div><div style="height:6px"></div>
    <div class="vscroll" id="vs2" data-vs="min" style="height:calc(100% - 47px)"><div class="in" style="display:grid;grid-template-columns:repeat(7,minmax(0,1fr));gap:14px 11px;padding:10px 40px 40px 48px;transition:transform .35s">
    ${APPS.map(a => appTile(a, '100%', false)).join('')}</div></div>`;
}

/* ---------- Suche (Search.kt) ---------- */
let searchTimer = 0;
function catalogue() { const all = [...CW.filter(m => m.type !== 'Episode'), ...POP, ...REQ, ...NETFLIX.map(m => ({ ...m, service: null })), ...Object.keys(POOL).flatMap(g => genreItems(+g))]; const seen = new Set(); return all.filter(m => !seen.has(m.title) && seen.add(m.title)).map(m => ({ ...m, seerr: true, jf: m.seerr ? m.jf : true })); }
function runSearch() {
  const s = st.search, q = s.query.trim(); clearTimeout(searchTimer);
  if (!q) { s.results = []; s.resultsFor = ''; s.error = null; return; }
  searchTimer = setTimeout(() => {
    if (!st.seerr) { s.results = []; s.error = 'Seerr ist nicht verbunden'; }
    else { s.error = null; s.results = catalogue().filter(m => m.title.toLowerCase().includes(q.toLowerCase())); s.results.forEach(reg); }
    s.resultsFor = q; renderOver(); if (s.popup) renderDlg();
  }, 350);
}
function openSearch() { const w0 = capW(); st.search.open = true; tv.classList.add('searching'); renderBar(w0); setTimeout(() => focus('sfield'), 60); }
const capW = () => { const c = $('#tabcap'); return c ? c.offsetWidth : 0; };
// Kapsel weich von alter auf neue Breite ziehen (SearchField: Feder Steifigkeit 140)
function animCap(from, to, done) {
  const cap = $('#tabcap'); if (!cap || !from) { if (done) done(); return; }
  cap.style.transition = 'none'; cap.style.width = from + 'px'; void cap.offsetWidth;
  cap.style.transition = ''; cap.style.width = to + 'px';
  if (done) { let fin = false; const f = () => { if (fin) return; fin = true; done(); }; cap.addEventListener('transitionend', f, { once: true }); setTimeout(f, 700); }
}
function closeSearch() {
  Object.assign(st.search, { open: false, popup: false, query: '', results: [], resultsFor: '', error: null, filter: 0 });
  tv.classList.remove('searching'); st.dlg = st.dlg.filter(d => d.t !== 'popup' && d.ctx !== 'search');
  const w0 = capW(); renderBar(); const cap = $('#tabcap'); if (cap) { cap.style.width = ''; const w1 = cap.offsetWidth; animCap(w0, w1, () => { if (!st.search.open && $('#tabcap')) $('#tabcap').style.width = ''; placeLens(); }); }
  renderOver(); renderDlg(); focus('lupe');
}
function fieldKey(d) {
  const s = st.search;
  if (d === 'down') { if (s.results.length && s.resultsFor === s.query.trim()) focus('hit0'); return true; }
  if (d === 'left' || d === 'right') { const q = $('#sq'); if (d === 'right' && q.selectionStart === q.value.length && el('sclr')) return false; return true; }
  if (d === 'up') return true;
  return false;
}
function renderOver() {
  const s = st.search, o = $('#over');
  if (!(s.open && s.query.trim() && !s.popup)) { o.innerHTML = ''; o.style.pointerEvents = 'none'; return; }
  o.style.pointerEvents = 'auto';
  const q = s.query.trim(), top = s.results.slice(0, 3);
  let body;
  if (s.error && s.resultsFor === q) body = `<div class="info">${esc(s.error)}</div>`;
  else if (s.resultsFor !== q && !top.length) body = '<div class="info">Suche …</div>';
  else if (!top.length) body = `<div class="info">Nichts gefunden für „${esc(q)}“</div>`;
  else body = top.map((m, i) => `<div class="hit"${F('hit' + i, { item: m.id, ok: () => openDetail(m, 'search'), key: d => d === 'left' || d === 'right' || (d === 'up' && i === 0 && (focus('sfield'), true)) || (d === 'down' && i === top.length - 1 && s.results.length <= 3) })}>
      <div class="th"><img src="${img(m.img)}" alt=""></div><div class="tx"><div class="a">${hl(m.title, q)}</div><div class="b">${esc(kindLine(m))}</div></div><span class="hchipw" data-st="${hitStatus(m)}">${chip(hitStatus(m), false)}</span></div>`).join('')
    + (s.results.length > 3 ? `<div class="more"${F('more', { ok: () => { s.filter = 0; s.popup = true; pushDlg({ t: 'popup', first: () => firstIn(document.querySelector('#dlg .grid')) || 'pField' }); renderOver(); }, key: d => d === 'left' || d === 'right' || d === 'down' })}>Mehr anzeigen · ${s.results.length}</div>` : '');
  o.innerHTML = `<div class="dd">${body}</div>`;
}
function hl(t, q) { const i = t.toLowerCase().indexOf(q.toLowerCase()); return i < 0 ? esc(t) : esc(t.slice(0, i)) + '<u>' + esc(t.slice(i, i + q.length)) + '</u>' + esc(t.slice(i + q.length)); }

/* ---------- Dialoge ---------- */
function pushDlg(d) { d.ret = FK; st.dlg.push(d); renderDlg(); }
function popDlg() { const d = st.dlg.pop(); renderDlg(); if (d && d.t === 'popup') { st.search.popup = false; renderOver(); setTimeout(() => focus('more'), 120); return; } if (d && d.ret && el(d.ret)) focus(d.ret); else firstFocus(); }
function renderDlg() {
  const L = $('#dlg');
  L.innerHTML = st.dlg.map((d, i) => `<div class="scrim${d._shown ? ' still' : ''}" data-dlg="${i}" style="background:${d.t === 'music' ? '#000' : d.t === 'menu' ? 'rgba(0,0,0,.53)' : 'rgba(0,0,0,.6)'}${d.t === 'login' ? ';align-items:flex-start' : ''}">${dlgHTML(d)}</div>`).join('');
  st.dlg.forEach(d => d._shown = true);
  L.querySelectorAll('input[data-f]').forEach(inp => inp.addEventListener('input', () => { const r = REG[inp.dataset.k]; if (r && r.onInput) r.onInput(inp.value); }));
  const top = st.dlg[st.dlg.length - 1];
  if (top && top.focusFirst !== false) { top.focusFirst = false; requestAnimationFrame(() => focus((typeof top.first === 'function' ? top.first() : top.first) || firstIn(L.lastElementChild))); }
}
function dlgHTML(d) {
  if (d.t === 'detail') return detailHTML(d);
  if (d.t === 'menu') return menuHTML(d);
  if (d.t === 'upd') return updHTML(d);
  if (d.t === 'cfg') return cfgHTML(d);
  if (d.t === 'login') return loginHTML(d);
  if (d.t === 'popup') return popupHTML(d);
  if (d.t === 'music') return musicHTML(d);
  return '';
}
function openDetail(m, ctx) { pushDlg({ t: 'detail', item: m.id, ctx, first: 'dPlay' }); }
function detailHTML(d) {
  const m = ITEMS[d.item]; if (!m) return '';
  const series = m.series || m.type === 'Series';
  const acts = [];
  if (d.ctx === 'start') acts.push(['dDone', '✓  Gesehen', () => { popDlg(); complete(m); }]);
  if (m.trailer) acts.push(['dTr', '⏯  Trailer ansehen', () => toast('YouTube spielt den Trailer')]);
  if (d.ctx === 'start' && series) acts.push(['dSh', '⊘  Serie ausblenden', () => { popDlg(); st.hidden.add(m.title); toast(`„${m.title}“ ausgeblendet`); refreshAll(); }]);
  if (d.ctx === 'disc') acts.push(['dNi', 'Interessiert mich nicht', () => { popDlg(); st.notInt.add(m.title); toast(`„${m.title}“ wird nicht mehr empfohlen`); refreshAll(); }]);
  return `<div class="win detail"><div class="bd"><img src="${img(m.img)}" alt=""></div>
    <div class="col"><h2>${esc(m.title)}</h2>${m.type === 'Episode' ? `<div class="t-body" style="color:rgba(var(--ink),.75)">${esc(sub(m))}</div>` : ''}
      <div style="height:8px"></div>${meta(m, m.jf ? m.tech : [])}
      <div class="t-body ov">${esc(m.ov || 'Keine Beschreibung vorhanden.')}</div>
      ${m.cast.length ? `<div class="t-body cast">Mit ${esc(m.cast.join(', '))}</div>` : ''}
      <div class="btns">${pill('dPlay', playLabel(m), true, { ok: () => { popDlg(); primary(m); } })}${acts.map(a => pill(a[0], a[1], false, { ok: a[2] })).join('')}</div></div>
    <div class="close" style="top:16px;right:16px"${F('dClose', { ok: popDlg })}>${ic('close', 16)}</div></div>`;
}
function openMenu(a, fromFav) { pushDlg({ t: 'menu', pkg: a.pkg, fromFav, first: 'mo0' }); }
function menuHTML(d) {
  const a = appBy(d.pkg), isFav = st.favs.includes(a.pkg), o = [];
  if (d.fromFav) o.push(['Verschieben', () => { st.moving = a.pkg; renderContent(); focus('fa_' + a.pkg); }]);
  o.push(['Öffnen', () => launch(a)]);
  o.push(isFav ? ['Aus Favoriten entfernen', () => { st.favs = st.favs.filter(p => p !== a.pkg); renderContent(); }] : ['Zu Favoriten hinzufügen', () => { st.favs.push(a.pkg); renderContent(); }]);
  if (!a.sys) o.push(['Deinstallieren', () => toast(`Android fragt: „${a.label}“ deinstallieren?`)]);
  return `<div class="win menu"><h3>${esc(a.label)}</h3>${o.map((x, i) => pill('mo' + i, x[0], i === 0, { ok: () => { popDlg(); x[1](); } })).join('')}</div>`;
}
function loginHTML(d) {
  return `<div class="win login"><div class="t-head" style="font-size:26px;line-height:32px">Bei Seerr anmelden</div><div style="height:4px"></div>
    <div class="t-body" style="color:var(--dim)">Mit deinem Jellyfin-Benutzer. Das Passwort wird nicht gespeichert, nur die Sitzung.</div><div style="height:14px"></div>
    <div style="display:flex;gap:14px"><div class="lfield"><div class="lab">Benutzername</div><div class="box"><input${F('lUser', { input: true, box: true })} autocomplete="off"></div></div>
      <div class="lfield"><div class="lab">Passwort</div><div class="box"><input type="password"${F('lPass', { input: true, box: true })}></div></div></div>
    <div style="height:14px"></div><div style="display:flex;gap:10px">${pill('lOk', d.busy ? 'Melde an …' : 'Anmelden', true, { ok: () => { d.busy = true; renderDlg(); focus('lOk'); setTimeout(() => { st.seerr = true; $('#simSeerr').checked = true; popDlg(); refreshAll(); }, 800); } })}${pill('lCancel', 'Abbrechen', false, { ok: popDlg })}</div></div>`;
}
function popupHTML() {
  const s = st.search, n = [s.results.length, s.results.filter(m => m.type !== 'Series').length, s.results.filter(m => m.type === 'Series').length];
  const items = s.filter === 1 ? s.results.filter(m => m.type !== 'Series') : s.filter === 2 ? s.results.filter(m => m.type === 'Series') : s.results;
  return `<div class="win spop"><div class="pfield" data-pf="1">${ic('search', 17, ' style="opacity:.7"')}<input value="${esc(s.query)}"${F('pField', { input: true, pf: true, onInput: v => { s.query = v; runSearch(); } })}></div>
    <div class="fchips">${['Alle', 'Filme', 'Serien'].map((l, i) => `<div class="fchip${s.filter === i ? ' sel' : ''}"${F('fc' + i, { ok: () => { s.filter = i; renderDlg(); focus('fc' + i); } })}>${l}  ${n[i]}</div>`).join('')}</div>
    ${items.length ? `<div class="grid" data-vs="min"><div class="in">${items.map(m => `<div class="gt"${F('g_' + m.id, { item: m.id, ok: () => openDetail(m, 'search') })}><div class="img"><img src="${img(m.img)}" alt="">${hitStatus(m) !== 'miss' ? chip(hitStatus(m), true, true) : ''}</div><div class="tt">${esc(m.title)}</div><div class="st">${esc(kindLine(m))}</div></div>`).join('')}</div></div>`
      : `<div style="padding:0 24px"><div class="info">${s.resultsFor !== s.query.trim() ? 'Suche …' : 'Nichts gefunden'}</div></div>`}
    <div class="close" style="top:24px;right:24px"${F('pClose', { ok: popDlg })}>${ic('close', 16)}</div></div>`;
}

/* ---------- Launcher Konfiguration (ConfigScreen.kt) ---------- */
/* ---------- Updates (V1.31): Prüfung beim Start, Update laden, neue Funktionen einrichten ---------- */
const UPD = { inst: '1.31', neu: '1.32', phase: '', pct: 0, seen: false, done: {}, open: null, news: ['AirPlay für Videos (Fotos, Safari, YouTube)', 'Receiver automatisch ein/aus'] };
const updDa = () => UPD.inst !== UPD.neu;
const FN = [
  { k: 'receiverauto', n: 'Receiver automatisch ein/aus', f: [['t', 'auto', 'Receiver automatisch ein/aus', false], ['d', 'rc', 'Receiver', ['nicht gewählt', 'Marantz Wohnzimmer', 'Küche'], 0], ['d', 'in', 'Eingang des Fernsehers', ['nicht gewählt', 'TV Audio', 'Blu-ray', 'Game'], 0]] },
  { k: 'airplay', n: 'AirPlay', f: [['t', 'on', 'AirPlay-Empfänger', false], ['t', 'pin', 'Code beim Verbinden verlangen', false]] },
  { k: 'sidebartaste', n: 'Taste für die Sidebar', f: [['tv', 'key', 'Menü-Taste anlernen', 'Menu (Standard)']] },
];
const fnOk = x => x.k === 'receiverauto' ? x.f[0][3] && x.f[1][4] > 0 && x.f[2][4] > 0 : x.k === 'airplay' ? x.f[0][3] : x.f[0][3] !== 'Menu (Standard)';
const fnOffen = () => FN.filter(x => !fnOk(x));
const updListe = () => (UPD.liste || (UPD.liste = fnOffen()));
let updT = null;
function updStart(then) {
  if (UPD.phase) return; UPD.phase = 'laden'; UPD.pct = 0;
  const paint = () => { const k = FK; if (st.dlg.length) { renderDlg(); if (k && el(k)) focus(k); } if (typeof renderApp === 'function') renderApp(); };
  updT = setInterval(() => { UPD.pct = Math.min(100, UPD.pct + 7); if (UPD.pct >= 100) { clearInterval(updT); UPD.phase = 'install'; paint(); setTimeout(() => { UPD.phase = ''; UPD.inst = UPD.neu; UPD.liste = fnOffen(); st.dlg.length = 0; renderDlg(); if (typeof renderApp === 'function') renderApp(); pushDlg({ t: 'cfg', page: 'einrichten', first: 'fn0_0', solo: true }); }, 1500); return; } paint(); }, 160);
  paint(); then && then();
}
const updText = () => UPD.phase === 'laden' ? `Wird geladen · ${UPD.pct} %` : UPD.phase === 'install' ? 'Wird installiert' : 'Jetzt aktualisieren';
const updNews = () => UPD.news.map(n => `<div class="t-body" style="font-size:15px;line-height:22px;padding:3px 0">${esc(n)}</div>`).join('');
function updHTML() {
  return `<div class="win upd"><h3>Jellydroid V${UPD.neu} ist da</h3>${updNews()}<div style="height:18px"></div><div style="display:flex;gap:10px">${pill('uGo', updText(), true, { ok: () => updStart() })}${UPD.phase ? '' : pill('uSp', 'Später', false, { ok: popDlg })}</div></div>`;
}
const fnField = (x, i) => sec(x.n) + x.f.map((f, j) => { const k = `fn${i}_${j}`; if (j && x.f[0][0] === 't' && !x.f[0][3]) return ''; return f[0] === 't' ? toggle(k, f[2], f[3], v => { f[3] = v; }) : f[0] === 'd' ? ddown(k, f[2], f[3], f[4], v => { f[4] = v; }) : nav(k, f[2], f[3], () => { f[3] = 'jetzt Taste drücken …'; rerenderCfg(k); setTimeout(() => { f[3] = 'PROG_RED'; if (st.dlg.length) rerenderCfg(k); if (typeof renderApp === 'function') renderApp(); }, 1600); }); }).join('');
function openCfg() { pushDlg({ t: 'cfg', page: 'main', first: 'th0' }); }
const nav = (k, l, v, ok) => `<div class="crow"${F(k, { ok })}><span class="l">${esc(l)}</span><span class="v">${esc(v)}</span><span class="nav">${ic('chevR', 15)}</span></div>`;
const stepper = (k, l, v, step) => `<div class="crow"${F(k, { key: d => d === 'left' || d === 'right' ? (step(d === 'left' ? -1 : 1), rerenderCfg(k), true) : false })}><span class="l">${esc(l)}</span><span class="rv stp" style="min-width:120px"><i>${ic('back', 12)}</i><span class="sv">${esc(v)}</span><i>${ic('chevR', 12)}</i></span></div>`;
// Aufklappliste wie die Raumwahl der Sidebar: OK klappt auf, Auswahl schließt wieder, Zurück schließt ohne Änderung
let cfgDD = null;
const ddown = (k, l, opts, cur, set) => {
  const open = cfgDD === k;
  return `<div class="cddw">${`<div class="crow cdd${open ? ' open' : ''}"${F(k, { ok: () => { cfgDD = open ? null : k; rerenderCfg(open ? k : k + '_o' + cur); } })}><span class="l">${esc(l)}</span><span class="rv cddv">${esc(opts[cur])}<i>${ic('chevD', 12)}</i></span></div>`}
    ${open ? `<div class="cdl">${opts.map((o, i) => `<div class="cdo${i === cur ? ' sel' : ''}"${F(k + '_o' + i, { ok: () => { cfgDD = null; set(i); rerenderCfg(k); } })}><span>${esc(o)}</span></div>`).join('')}</div>` : ''}</div>`;
};
const toggle = (k, l, on, set) => `<div class="crow"${F(k, { ok: () => { set(!on); rerenderCfg(k); } })}><span class="l">${esc(l)}</span><span class="rv${on ? ' on' : ''}" style="min-width:56px">${on ? 'An' : 'Aus'}</span></div>`;
const choice = (k, l, sel, ok) => `<div class="choice${sel ? ' sel' : ''}"${F(k, { ok: () => { ok(); rerenderCfg(k); } })}>${esc(l)}</div>`;
const cbtn = (k, l, primary, ok) => `<div><div class="cbtnr${primary ? ' p' : ''}"${F(k, { ok })}>${esc(l)}</div></div>`;
const sec = t => `<div class="sec">${esc(t)}</div>`;
function phead(t, ok) {
  const pillH = ok == null ? '' : `<div class="spill" style="--c:${ok ? '#5FD39A' : '#FF6E64'};background:${ok ? 'rgba(95,211,154,.16)' : 'rgba(255,110,100,.16)'};box-shadow:inset 0 0 0 1px ${ok ? 'rgba(95,211,154,.45)' : 'rgba(255,110,100,.45)'};color:${ok ? 'var(--okfg)' : 'var(--offfg)'}"><span class="pd"></span>${ok ? 'Verbunden' : 'Getrennt'}</div>`;
  return `<div class="phead"><div class="back48"${F('pBack', { ok: () => cfgPage('main') })}>${ic('back', 20)}</div><h2>${esc(t)}</h2>${pillH}</div>`;
}
const sideSum = () => TILE_IDS.filter(k => cfg.side[k] !== 'off').length + ' Kacheln';
function cfgPage(p) { cfgDD = null; const d = st.dlg.find(x => x.t === 'cfg'); d.page = p; d.qr = false; d.scroll = 0; d.focusFirst = true; d.first = { main: 'th0', jellyfin: 'tiUrl', seerr: 'tiSeerr', airplay: 'apOn', ha: 'haConn', sidebar: 'cs_ha', handy: 'hpOn', name: 'tiName', updates: updDa() ? 'uGo' : 'uChk', einrichten: 'fn0_0' }[p]; if (p === 'einrichten') UPD.liste = fnOffen(); renderDlg(); }
function rerenderCfg(k) { renderDlg(); focus(k); }
const tin = (k, label, val, set) => `<div class="tlab">${esc(label)}</div><div class="tin" data-tin="1"><input value="${esc(val)}"${F(k, { input: true, tin: true, onInput: set })} spellcheck="false"></div>`;
function cfgHTML(d) {
  let h = '';
  const S = st;
  if (d.page === 'main') {
    h = `<h2>Launcher Konfiguration</h2>${sec('Design')}<div class="cbox"><div class="r">${[['DARK','Dunkel'],['LIGHT','Hell'],['AUTO','Dynamisch']].map(([t, l], i) => choice('th' + i, l, cfg.theme === t, () => { cfg.theme = t; applyTheme(); })).join('')}</div></div>
    ${ddown('cPlace', 'Standort für „Dynamisch“', PLACES.map(p => p[0]), cfg.place, i => { cfg.place = i; applyTheme(); })}
    ${sec('Fernseher')}${nav('cName', 'Name', cfg.airName, () => cfgPage('name'))}${nav('cUpd', 'Updates', updDa() ? `V${UPD.neu} verfügbar` : `V${UPD.inst}`, () => cfgPage('updates'))}
    ${sec('Konten')}${nav('cJf', 'Jellyfin-Mediathek', cfg.url.replace('https://', ''), () => cfgPage('jellyfin'))}${nav('cSeerr', 'Seerr', S.seerr ? 'angemeldet' : 'nicht angemeldet', () => cfgPage('seerr'))}${nav('cHa', 'Home Assistant', S.ha ? ROOMS.find(r => r[0] === S.side.room)[1] : 'nicht verbunden', () => cfgPage('ha'))}
    ${sec('Handy')}${nav('cHandy', 'Handy verbinden', !cfg.handy ? 'aus' : cfg.handys.length === 0 ? 'nicht verbunden' : cfg.handys.length === 1 ? cfg.handys[0] : cfg.handys.length + ' Handys', () => cfgPage('handy'))}
    ${sec('Sidebar')}${nav('cKey', 'Menü-Taste anlernen', d.learn ? 'jetzt Taste drücken …' : S.menuKey, () => { d.learn = true; rerenderCfg('cKey'); setTimeout(() => { d.learn = false; S.menuKey = 'PROG_RED'; d.hint = 'Gespeichert'; if (st.dlg.includes(d)) rerenderCfg(FK); }, 2200); })}
    ${d.learn ? '<div class="t-body" style="font-size:15px;padding:0 0 8px 18px">Drück jetzt die Taste, die die Sidebar öffnen soll.</div>' : ''}${d.hint && !d.learn ? `<div class="t-body" style="color:var(--dim);padding:0 0 8px 18px">${d.hint}</div>` : ''}
    ${S.menuKey !== 'Menu (Standard)' && !d.learn ? cbtn('cKeyReset', 'Standard wiederherstellen', false, () => { S.menuKey = 'Menu (Standard)'; d.hint = null; rerenderCfg('cKey'); }) : ''}
    ${sec('AirPlay')}${nav('cAir', 'Bildschirm und Videos', cfg.airplay ? 'an' : 'aus', () => cfgPage('airplay'))}
    ${sec('Wiedergabe')}${ddown('cApp', 'Abspielen mit', ['Jellydroid', 'Plezy', 'Jellyfin'], ['Jellydroid', 'Plezy', 'Jellyfin'].indexOf(cfg.app), i => { cfg.app = ['Jellydroid', 'Plezy', 'Jellyfin'][i]; })}
    ${sec('Streamingdienste')}${Object.entries(SERV).map(([k, n]) => `<div class="crow"><span class="l">${n}</span>${choice('su_' + k, 'Nutze ich', cfg.used.includes(k), () => tg(cfg.used, k))}<span style="width:8px"></span>${choice('sr_' + k, 'Reihe in Entdecken', cfg.rows.includes(k), () => { tg(cfg.rows, k); refreshAll(true); })}</div>`).join('')}
    ${sec('Beliebt und Genres auf Entdecken')}
    ${ddown('cMin', 'Mindestbewertung (TMDB)', RATINGS.map(r => r.toFixed(1)), RATINGS.indexOf(cfg.minRating), i => { cfg.minRating = RATINGS[i]; })}
    ${ddown('cVotes', 'Mindestanzahl Bewertungen', VOTES.map(String), VOTES.indexOf(cfg.minVotes), i => { cfg.minVotes = VOTES[i]; })}
    ${ddown('cYears', 'Zeitraum', YEARS.map(y => y === 0 ? 'beliebig' : y === 1 ? 'letztes Jahr' : `letzte ${y} Jahre`), YEARS.indexOf(cfg.yearsBack), i => { cfg.yearsBack = YEARS[i]; })}
    ${toggle('cHome', 'Nur Filme, die schon fürs Heimkino erschienen sind (Blu-ray/digital)', cfg.homeOnly, v => cfg.homeOnly = v)}
    ${toggle('cWatched', 'Bereits Gesehenes ausblenden', cfg.hideWatched, v => cfg.hideWatched = v)}
    ${(S.hidden.size + S.notInt.size) ? cbtn('cReset', 'Ausgeblendete Titel zurückholen', false, () => { S.hidden.clear(); S.notInt.clear(); refreshAll(true); rerenderCfg('cWatched'); }) : ''}
    ${sec('Reihen')}${toggle('cReq', 'Deine Anfragen', cfg.showRequests, v => { cfg.showRequests = v; refreshAll(true); })}
    ${sec('Genres (je eine Reihe auf Entdecken)')}<div class="cbox">${chunk(GENRES, 6).map(line => `<div class="r">${line.map(([id, n]) => choice('g' + id, n, cfg.genres.includes(id), () => { cfg.genres = cfg.genres.includes(id) ? cfg.genres.filter(x => x !== id) : GENRES.map(g => g[0]).filter(x => cfg.genres.includes(x) || x === id); refreshAll(true); })).join('')}</div>`).join('')}</div>
    <div style="height:16px"></div>${cbtn('cDone', 'Fertig', true, popDlg)}`;
  } else if (d.page === 'jellyfin') {
    h = `${phead('Jellyfin-Mediathek', S.jf === 'ready')}${sec('Adresse')}${tin('tiUrl', 'Server-Adresse', cfg.url, v => d.url = v)}${cbtn('cUrlOk', 'Adresse übernehmen', false, () => { if (d.url) cfg.url = d.url; toast('Adresse übernommen'); })}
      ${sec('Anmeldung')}${d.code ? '<div class="t-body" style="color:var(--dim)">Code in Jellyfin unter Profil › Quick Connect eingeben:</div><div class="t-head" style="font-size:44px;letter-spacing:6px;line-height:52px">573018</div><div style="height:10px"></div>' : ''}
      ${cbtn('cReconn', 'Neu verbinden (Quick Connect)', true, () => { d.code = true; rerenderCfg('cReconn'); })}`;
  } else if (d.page === 'seerr') {
    h = `${phead('Seerr', S.seerr)}${sec('Adresse')}${tin('tiSeerr', 'Seerr-Adresse', cfg.seerrUrl, v => d.url = v)}${cbtn('cSUrlOk', 'Adresse übernehmen', false, () => { if (d.url) cfg.seerrUrl = d.url; toast('Adresse übernommen'); })}
      ${sec('Anmeldung')}<div style="display:flex;gap:8px">${cbtn('cSLogin', S.seerr ? 'Neu anmelden' : 'Anmelden', true, () => pushDlg({ t: 'login' }))}${S.seerr ? cbtn('cSLogout', 'Abmelden', false, () => { S.seerr = false; $('#simSeerr').checked = false; refreshAll(true); rerenderCfg('cSLogin'); }) : ''}</div>`;
  } else if (d.page === 'handy') {
    h = `${phead('Handy verbinden', null)}${sec('Jellydroid App')}${toggle('hpOn', 'Verbindung mit Handys', cfg.handy, v => cfg.handy = v)}
      ${!cfg.handy ? '' : `<div style="display:flex;align-items:center;gap:24px;margin-top:8px">${qrSvg(200)}<div><div class="t-body" style="font-size:15px">Mit der Jellydroid App scannen</div><div class="t-body" style="color:var(--dim);margin-top:14px">Oder Code eingeben</div><div class="t-head" style="font-size:44px;letter-spacing:6px;line-height:52px">A1B2C3</div></div></div>
      ${cfg.handys.length ? sec('Verbundene Handys') + cfg.handys.map((n, i) => `<div class="crow"><span class="l">${esc(n)}</span><div class="choice"${F('hpX' + i, { ok: () => { cfg.handys.splice(i, 1); rerenderCfg('hpOn'); } })}>Entfernen</div></div>`).join('') : ''}`}`;
  } else if (d.page === 'sidebar') {
    h = `${phead('Sidebar konfigurieren', null)}${sec('Kacheln')}${[['ha', 'Home Assistant'], ['src', 'Quelle'], ['net', 'WLAN'], ['audio', 'Audioausgang'], ['air', 'AirPlay']].map(([id, l]) => stepper('cs_' + id, l, sizeL(cfg.side[id]), x => cfg.side[id] = SIZES[Math.max(0, Math.min(3, SIZES.indexOf(cfg.side[id]) + x))])).join('')}`;
  } else if (d.page === 'name') {
    h = `${phead('Name des Fernsehers', null)}${tin('tiName', 'Name für AirPlay und Jellydroid App', cfg.airName, v => d.name = v)}${cbtn('cNameOk', 'Name übernehmen', false, () => { cfg.airName = (d.name || '').trim() || cfg.airName; cfgPage('main'); })}`;
  } else if (d.page === 'updates') {
    const n = fnOffen().length;
    h = `${phead('Updates', null)}${sec('Version')}<div class="crow"><span class="l">Installiert</span><span class="v" style="padding-right:12px">V${UPD.inst}</span></div>${updDa() ? `<div class="crow"><span class="l">Verfügbar</span><span class="v" style="padding-right:12px">V${UPD.neu}</span></div>${sec('Neu in V' + UPD.neu)}${updNews()}<div style="height:14px"></div>${cbtn('uGo', updText(), true, () => updStart())}` : cbtn('uChk', d.chk || 'Nach Updates suchen', false, () => { d.chk = 'Aktuell'; rerenderCfg('uChk'); })}
      ${n ? sec('Einrichtung') + nav('uFn', 'Noch nicht eingerichtet', n === 1 ? '1 Funktion' : n + ' Funktionen', () => cfgPage('einrichten')) : ''}`;
  } else if (d.page === 'einrichten') {
    h = `${d.solo ? `<h2>V${UPD.inst} ist installiert</h2>` : phead('Funktionen einrichten', null)}${updListe().map(fnField).join('')}<div style="height:16px"></div>${cbtn('uDone', 'Fertig', true, popDlg)}`;
  } else if (d.page === 'airplay') {
    h = `${phead('AirPlay', null)}${sec('Empfänger')}${toggle('apOn', 'AirPlay-Empfänger', cfg.airplay, v => { cfg.airplay = v; S.side.air = v; })}${toggle('apPin', 'Code beim Verbinden verlangen', cfg.airPin, v => cfg.airPin = v)}`;
  } else if (d.page === 'ha') {
    const room = ROOMS.find(r => r[0] === S.side.room);
    h = `${phead('Home Assistant', S.ha)}${sec('Anmeldung')}`;
    if (d.qr) h += `<div style="display:flex;align-items:center;gap:20px">${qrSvg(170)}<div><div class="t-body" style="font-size:15px">Mit dem Handy scannen</div><div class="t-body" style="color:var(--dim)">192.0.2.10:8765</div></div></div><div style="height:10px"></div>${cbtn('haConn', 'Abbrechen', false, () => { d.qr = false; rerenderCfg('haConn'); })}`;
    else h += `<div style="display:flex;gap:8px">${cbtn('haConn', S.ha ? 'Neu verbinden' : 'Mit dem Handy verbinden', true, () => { d.qr = true; rerenderCfg('haConn'); })}${S.ha ? cbtn('haOut', 'Abmelden', false, () => { S.ha = false; $('#simHa').checked = false; rerenderCfg('haConn'); }) : ''}</div>`;
    if (S.ha && !d.qr) {
      d.dr = d.dr ?? ''; d.ev = d.ev ?? 'event.haustuer_klingel'; d.op = d.op ?? 'button.haustuer_oeffnen'; d.mp = d.mp ?? 0; d.pop = d.pop ?? true; d.rcAuto = d.rcAuto ?? false; d.rcIn = d.rcIn ?? 0; d.maUse = d.maUse ?? true; d.ma = d.ma ?? 0;
      const drs = [['', 'zuletzt gewählter'], ...ROOMS], evs = [['', 'keine'], ['event.haustuer_klingel', 'Haustür Klingel']], ops = [['', 'keiner'], ['button.haustuer_oeffnen', 'Haustür öffnen']], ins = ['TV Audio', 'HEOS Music', 'Bluetooth', 'Blu-ray', 'Game'];
      const step = (list, cur, x) => list[Math.max(0, Math.min(list.length - 1, list.findIndex(e => e[0] === cur) + x))][0];
      h += `${sec('Raum')}${ddown('haMp', 'Fernseher in Home Assistant', ['Wohnzimmer TV', 'Fernseher Schlafzimmer'], d.mp, i => d.mp = i)}
        ${ddown('haDr', 'Standardraum in der Sidebar', drs.map(r => r[1]), drs.findIndex(r => r[0] === d.dr), i => d.dr = drs[i][0])}
        ${sec('Türklingel')}${toggle('haPop', 'Hinweis, wenn es klingelt', d.pop, v => d.pop = v)}
        ${d.pop ? ddown('haEv', 'Klingel (Ereignis)', evs.map(r => r[1]), evs.findIndex(r => r[0] === d.ev), i => d.ev = evs[i][0]) + ddown('haOp', 'Türöffner', ops.map(r => r[1]), ops.findIndex(r => r[0] === d.op), i => d.op = ops[i][0]) : ''}
        ${sec('Receiver')}${toggle('haMaUse', 'Musikplayer in Jellydroid', d.maUse, v => { d.maUse = v; st.maUse = v; renderBar(); })}
        ${toggle('haRcAuto', 'Receiver automatisch ein/aus', d.rcAuto, v => d.rcAuto = v)}
        ${d.maUse || d.rcAuto ? ddown('haRc', 'Receiver', MA_PLAYERS, d.ma, i => { d.ma = i; st.maName = MA_PLAYERS[i]; }) : ''}
        ${d.rcAuto ? ddown('haRcIn', 'Eingang des Fernsehers', ins, d.rcIn, i => d.rcIn = i) : ''}`;
      st.doorOpener = !!d.op; st.defaultRoom = d.dr; st.maUse = d.maUse; st.maName = MA_PLAYERS[d.ma];
      void room;
    }
  }
  return `<div class="win cfg"><div class="sc" data-vs="min"><div class="in">${h}</div></div></div>`;
}
const chunk = (a, n) => a.reduce((r, x, i) => (i % n ? r[r.length - 1].push(x) : r.push([x]), r), []);
const tg = (arr, k) => { const i = arr.indexOf(k); i < 0 ? arr.push(k) : arr.splice(i, 1); };
function qrSvg(size) {
  let cells = '', n = 25, seed = 7;
  const rnd = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
  const finder = (x, y) => (x < 7 && y < 7) || (x >= n - 7 && y < 7) || (x < 7 && y >= n - 7);
  for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) {
    let on;
    if (finder(x, y)) { const fx = x >= n - 7 ? x - (n - 7) : x, fy = y >= n - 7 ? y - (n - 7) : y; on = fx === 0 || fy === 0 || fx === 6 || fy === 6 || (fx >= 2 && fx <= 4 && fy >= 2 && fy <= 4); }
    else on = rnd() > .52;
    if (on) cells += `M${x} ${y}h1v1h-1z`;
  }
  return `<svg class="qr" width="${size}" height="${size}" viewBox="0 0 ${n} ${n}" shape-rendering="crispEdges"><path d="${cells}" fill="#000"/></svg>`;
}

/* ---------- Sidebar (sidebar/Sidebar.kt) ---------- */
function openSide(view) { const s = st.side; s.edit = false; s.mv = null; s.addOpen = false; s.ret = FK; s.open = true; s.view = view; s.prevView = null; s.rooms = false; s.detail = null; s.setup = false; if (st.defaultRoom) s.room = st.defaultRoom; s.filter = 0; renderSide(true); }
function closeSide() { const s = st.side; s.open = false; renderSide(); if (s.ret && el(s.ret)) focus(s.ret); else firstFocus(); }
function goSide(view) { const s = st.side; s.prevView = s.view; s.view = view; s.rooms = false; s.filter = 0; renderSide(true); }
function subMark(k) { document.querySelectorAll('#side .qw.sub1, #side .qw.sub2').forEach(w => w.classList.remove('sub1', 'sub2')); if (k && el(k) && st.side.sub) el(k).parentElement.classList.add('sub' + st.side.sub); }
function renderSide(focusInit) {
  const s = st.side, L = $('#side');
  L.className = 'layer' + (s.open ? ' open' : '');
  if (!s.open) { s._rv = null; setTimeout(() => { if (!st.side.open) L.innerHTML = ''; }, 400); const p = L.querySelector('.panel'); if (p) p.style.transform = ''; return; }
  const back = s.prevView && s.view === 'Main', still = s._rv === s.view && !!L.querySelector('.panel');
  s._rv = s.view;
  const html = `<div class="shade"></div><div class="panel" id="panel"><div class="view${back ? ' back' : ''}${still ? ' still' : ''}" data-vs="pivot"><div class="in${s.view === 'Main' ? ' fill' : ''}">${sideView()}</div></div>${s.detail ? lightHTML() : ''}${s.setup ? setupHTML() : ''}</div>`;
  const wasOpen = !!L.querySelector('.panel');
  L.innerHTML = html;
  if (!wasOpen) { const p = L.querySelector('.panel'); L.className = 'layer'; requestAnimationFrame(() => requestAnimationFrame(() => { L.className = 'layer open'; })); void p; }
  if (focusInit) requestAnimationFrame(() => focus(sideInitial()));
}
function sideInitial() {
  const s = st.side;
  if (s.detail) return 'lBar';
  if (s.setup) return 'suClose';
  if (s.view === 'Main') return el(s.lastK) ? s.lastK : 'sGear';
  if (s.view === 'Settings') return 'sCfg';
  if (s.view === 'Audio') return s.audio === 'bt' ? 'bt_' + s.btDev : 'aud_tv';
  if (s.view === 'Wifi') return 'sNet';
  if (s.view === 'Ha') { if (s.rooms) return 'room_' + s.room; if (s.returnTo && el('dev_' + s.returnTo)) return 'dev_' + s.returnTo; return el('dev_first') ? 'dev_first' : 'sBack'; }
}
const TILE_IDS = ['ha', 'src', 'net', 'audio', 'air'], SIZES = ['off', '1x2', '2x2', '2x4'];
const TILE_DEF = { ha: '2x2', src: '2x2', net: '1x2', audio: '1x2', air: '2x2' };
const sizeL = z => z === 'off' ? 'Aus' : z.replace('x', ' × ');
const AUDIO_OUT = [['tv', 'TV-Lautsprecher'], ['bt', 'Bluetooth']];
const BT_DEV = [{ id: 'kh', n: 'Kopfhörer', t: Date.now() - 2 * 864e5 }, { id: 'sb', n: 'Soundbar Wohnzimmer', t: Date.now() - 6 * 864e5 }, { id: 'bx', n: 'Lautsprecher Küche', t: Date.now() - 19 * 864e5 }, { id: 'ak', n: 'Alte Kopfhörer', t: Date.now() - 60 * 864e5 }];
const btWhen = t => { const d = Math.round((Date.now() - t) / 864e5); return d < 1 ? 'heute' : d === 1 ? 'gestern' : 'vor ' + d + ' Tagen'; };
const sp = (k, cls, style, o, inner) => `<div class="sf ${cls}" style="${style}"${F(k, o)}>${inner}</div>`;
const backH = (title, subT, to = 'Main') => `<div class="bh">${sp('sBack', 'sbtn', 'width:32px;height:32px', { ok: () => goSide(to) }, ic('back', 16))}<div><div class="t">${esc(title)}</div>${subT ? `<div class="u">${esc(subT)}</div>` : ''}</div></div>`;
function sideView() {
  const s = st.side, now = new Date();
  if (s.view === 'Main') {
    const ents = HA[s.room] || [], on = ents.filter(e => e.domain === 'light' && e.on).length, roomN = ROOMS.find(r => r[0] === s.room)[1];
    const date = now.toLocaleDateString('de-DE', { weekday: 'short' }) + '., ' + now.getDate() + '. ' + ['Jan.', 'Feb.', 'März', 'Apr.', 'Mai', 'Juni', 'Juli', 'Aug.', 'Sep.', 'Okt.', 'Nov.', 'Dez.'][now.getMonth()];
    const sh = cfg.side, bt = s.audio === 'bt' ? BT_DEV.find(d => d.id === s.btDev) : null, ed = s.edit;
    const lights = ents.filter(e => e.domain === 'light').slice(0, 3);
    const T = {
      ha: { n: 'Home Assistant', s: st.ha ? `${roomN} · ${on} an` : 'Verbinden', i: 'house', ok: () => goSide('Ha'), x: () => lights.map(e => [e.name, e.on ? 'An · ' + e.pct + ' %' : 'Aus']) },
      src: { n: 'Quelle', s: 'Eingang wählen', i: 'source', ok: () => { closeSide(); toast('Android zeigt die Eingänge (HDMI 1, HDMI 2 …)'); }, x: () => [['HDMI 1', 'aktiv'], ['HDMI 2', ''], ['Antenne', '']] },
      net: { n: 'WLAN', s: 'Zuhause', w: true, ok: () => goSide('Wifi'), x: () => [['Signal', 'sehr gut'], ['Band', '5 GHz']] },
      audio: { n: 'Audioausgang', s: bt ? bt.n : 'TV', i: bt ? 'bt' : 'speaker', ok: () => goSide('Audio'), x: () => [['Ausgang', bt ? 'Bluetooth' : 'TV-Lautsprecher'], ...[...BT_DEV].sort((a, b) => b.t - a.t).slice(0, 2).map(d => [d.n, d.id === s.btDev && bt ? 'verbunden' : btWhen(d.t)])] },
      air: { n: 'AirPlay', s: s.air ? 'An' : 'Aus', i: 'airplay', bg: s.air ? 'var(--sQOn)' : 'var(--sTile)', ok: () => { s.air = !s.air; cfg.airplay = s.air; renderSide(); focus('q_air'); }, x: () => [['Name', cfg.airName], ['Code', cfg.airPin ? 'an' : 'aus']] },
    };
    const icon = (t, z) => t.w ? wifi(z, 4) : ic(t.i, z);
    const tile = (id, n) => {
      const t = T[id], z = sh[id], k = 'q_' + id;
      const body = z === '1x2' ? `${icon(t, 17)}<div style="min-width:0"><div class="n">${esc(t.n)}</div><div class="s">${esc(t.s)}</div></div>`
        : `${icon(t, 21)}<div style="min-width:0"><div class="n">${esc(t.n)}</div><div class="s">${esc(t.s)}</div></div>`;
      const o = ed ? { focus: () => { s.lastK = k; s.sub = s.subNext || 0; s.subNext = 0; subMark(k); },
          ok: () => { if (s.mv) { s.mv = null; renderSide(); focus(k); return; }
            if (s.sub === 1) { const ids = cfg.sideOrder.filter(j => sh[j] !== 'off'), i = ids.indexOf(id); sh[id] = 'off'; renderSide(); const nx = ids[i + 1] || ids[i - 1]; focus(nx ? 'q_' + nx : 'sDone'); return; }
            if (s.sub === 2) { sh[id] = SIZES[SIZES.indexOf(z) % 3 + 1]; s.subNext = 2; renderSide(); focus(k); } },
          long: () => { s.mv = id; s.sub = 0; renderSide(); focus(k); },
          key: d => { if (d === 'back') return false;
            if (s.mv === id) { const ord = cfg.sideOrder, v = ord.filter(j => sh[j] !== 'off'), i = v.indexOf(id), j = i + (d === 'left' || d === 'up' ? -1 : 1); if (j >= 0 && j < v.length) { const a = ord.indexOf(id), b = ord.indexOf(v[j]); [ord[a], ord[b]] = [ord[b], ord[a]]; renderSide(); focus(k); } return true; }
            const back = d === 'up' || d === 'left';
            if (!s.sub) { s.sub = back ? 1 : 2; subMark(k); return true; }
            if ((s.sub === 1) !== back) { s.sub = 0; subMark(k); return true; }
            const nb = findNext(d); if (!nb) return true;
            if (nb.closest('.qw')) s.subNext = back ? 2 : 1;
            focus(nb.dataset.k); return true; } }
        : { focus: () => s.lastK = k, ok: () => { const e = el(k); e.classList.remove('bounce'); void e.offsetWidth; e.classList.add('bounce'); t.ok(); } };
      return `<div class="qw z${z.replace('x', '')}"><div class="sf qt${z === '1x2' ? ' h' : ''}${z === '4x4' ? ' big' : ''}${s.mv === id ? ' mv' : ''}" style="background:${t.bg || 'var(--sQ)'};animation-delay:${(-(performance.now() / 1000 % 1.4)).toFixed(3)}s"${F(k, o)}>${body}${ed ? `<svg class="qrs" width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-linecap="round"><circle cx="10.5" cy="10.5" r="11" stroke="none"/><path d="${z === '1x2' ? 'M16 6V10A6 6 0 0 1 10 16H6' : 'M16 2V6A10 10 0 0 1 6 16H2'}"/></svg>` : ''}</div>
        ${ed ? `<span class="qdel">${ic('close', 11)}</span>` : ''}</div>`;
    };
    const vis = cfg.sideOrder.filter(id => sh[id] !== 'off'), hid = cfg.sideOrder.filter(id => sh[id] === 'off');
    const foot = ed ? `${s.addOpen && hid.length ? `<div class="rlist" style="animation:none">${hid.map(id => sp('add_' + id, 'rr', 'gap:10px', { ok: () => { sh[id] = TILE_DEF[id]; s.addOpen = false; renderSide(); focus('q_' + id); } }, `${icon(T[id], 17)}<span>${esc(T[id].n)}</span>${ic('plus', 15)}`)).join('')}</div>` : ''}
        <div class="qhint" style="margin-top:auto">${s.mv ? 'Mit den Pfeilen verschieben, OK legt ab' : 'OK lang drücken: Kachel verschieben'}</div>
        <div style="display:flex;justify-content:center;gap:8px;padding-top:2px">${hid.length ? sp('sAdd', 'spill', '', { ok: () => { s.addOpen = !s.addOpen; renderSide(); focus(s.addOpen ? 'add_' + hid[0] : 'sAdd'); } }, `<span class="pic l">${ic('plus', 15)}</span>Kachel`) : ''}${sp('sDone', 'spill p', '', { ok: () => { s.edit = false; s.addOpen = false; s.mv = null; renderSide(); focus('sEdit'); } }, `<span class="pic l">${ic('check', 15)}</span>Fertig`)}</div>`
      : `<div class="sedit">${sp('sEdit', 'sbtn', 'width:40px;height:40px', { focus: () => s.lastK = 'sEdit', ok: () => { s.edit = true; renderSide(); focus(vis.length ? 'q_' + vis[0] : 'sDone'); } }, ic('pen', 18))}</div>`;
    return `<div style="display:flex;align-items:flex-start;padding-bottom:2px"><div style="flex:1"><div class="sdate">${date.replace('..', '.')}</div><div class="stime">${hhmm(now)}</div></div>
      <div style="display:flex;gap:10px;align-items:flex-start"><div style="display:flex;flex-direction:column;align-items:center;gap:5px">${sp('sGear', 'sbtn', 'width:40px;height:40px', { focus: () => s.lastK = 'sGear', ok: () => goSide('Settings') }, ic('gear', 20))}<span class="slab">Einstellungen</span></div>
      <div style="margin-top:4px;width:33px;height:33px;border-radius:50%;background:#7A5AF5"></div></div></div>
      <div class="qgrid${ed ? ' edit' : ''}">${vis.map(tile).join('')}</div>${foot}`;
  }
  if (s.view === 'Settings') return `${backH('Einstellungen')}<div style="display:flex;flex-direction:column;gap:7px">
      ${sp('sCfg', 'lrow', '', { ok: () => { closeSide(); openCfg(); } }, `${ic('sliders', 19)}<span class="l">Launcher Konfiguration</span>`)}
      ${sp('sTv', 'lrow', '', { ok: () => { closeSide(); toast('Öffnet die Android-Einstellungen'); } }, `${ic('tv', 19)}<span class="l">TV-Einstellungen</span>`)}</div>`;
  if (s.view === 'Audio') {
    const devs = [...BT_DEV].sort((a, b) => b.t - a.t).slice(0, 3);
    const pick = id => { s.audio = id; if (id === 'bt') BT_DEV.find(d => d.id === s.btDev).t = Date.now(); renderSide(); focus(id === 'bt' ? 'bt_' + s.btDev : 'aud_tv'); };
    return `${backH('Audioausgang')}<div class="rlist" style="animation:none">${AUDIO_OUT.map(([id, l]) => sp('aud_' + id, 'rr' + (id === s.audio ? ' sel' : ''), 'gap:10px', { ok: () => pick(id) }, `${ic(id === 'bt' ? 'bt' : 'tv', 17)}<span>${esc(l)}</span>`)).join('')}</div>
      ${s.audio === 'bt' ? `<div class="ssec">Zuletzt verbunden</div><div class="rlist" style="animation:none">${devs.map(d => sp('bt_' + d.id, 'rr' + (d.id === s.btDev ? ' sel' : ''), 'gap:10px', { ok: () => { s.btDev = d.id; d.t = Date.now(); renderSide(); focus('bt_' + d.id); } }, `<span>${esc(d.n)}</span><span style="color:var(--sD);font-size:11px;flex:none">${d.id === s.btDev ? 'verbunden' : btWhen(d.t)}</span>`)).join('')}</div>
      <div style="display:flex;justify-content:center;padding-top:2px">${sp('btAdd', 'spill', '', { ok: () => toast('Android sucht Bluetooth-Geräte zum Koppeln') }, `<span class="pic l">${ic('plus', 15)}</span>Gerät verbinden`)}</div>` : ''}`;
  }
  if (s.view === 'Wifi') return `${backH('WLAN')}<div style="display:flex;flex-direction:column;align-items:center;gap:6px;padding:15px 0">${wifi(48, 4)}<div style="font-family:Disp;font-weight:700;font-size:17px">Zuhause</div><div style="font-size:11px;color:var(--sD)">Verbunden · Signal sehr gut</div></div>
      ${sp('sNet', 'lrow', '', { ok: () => { closeSide(); toast('Öffnet die WLAN-Einstellungen'); } }, `<span class="l">Netzwerk wechseln</span><span class="m">5 GHz</span>`)}`;
  return haView();
}
function haView() {
  const s = st.side, roomN = ROOMS.find(r => r[0] === s.room)[1];
  let h = '';
  if (st.ha) {
    h += `<div class="bh" style="gap:8px">${sp('sBack', 'sbtn', 'width:48px;height:48px;flex:none', { ok: () => goSide('Main') }, ic('back', 20))}<div style="flex:1;min-width:0">${sp('sChev', 'sdd' + (s.rooms ? ' open' : ''), '', { ok: () => { s.rooms = !s.rooms; renderSide(); focus(s.rooms ? 'room_' + s.room : 'sChev'); } }, `<span style="overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${esc(roomN)}</span><i>${ic('chevD', 16)}</i>`)}</div></div>`;
    if (s.rooms) h += `<div class="rlist">${ROOMS.map(([id, l]) => sp('room_' + id, 'rr' + (id === s.room ? ' sel' : ''), '', { ok: () => { if (id !== s.room) { s.room = id; s.filter = 0; } s.rooms = false; renderSide(); focus('sChev'); } }, `<span style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(l)}</span>${id === HOME_ROOM ? `<span style="color:var(--sD)">${ic('tv', 14)}</span>` : ''}`)).join('')}</div>`;
  } else {
    h += backH('Home Assistant');
    return h + `<div style="font-size:12px;color:var(--sD)">Nicht verbunden</div>${sp('sSetup', 'lrow', '', { ok: () => { s.setup = true; renderSide(true); } }, `${ic('house', 19)}<span class="l">Mit dem Handy verbinden</span>`)}<div style="height:18px;flex:none"></div>`;
  }
  const ents = HA[s.room] || [];
  const lights = ents.filter(e => e.domain === 'light'), sw = ents.filter(e => e.domain === 'switch'), scenes = ents.filter(e => e.domain === 'scene'), cl = ents.filter(e => e.domain === 'climate');
  const devs = s.filter === 0 ? [...lights, ...sw] : s.filter === 1 ? lights : sw;
  h += `<div style="display:flex;gap:6px">${['Alle', 'Licht', 'Schalter'].map((l, i) => sp('hf' + i, 'hchip' + (s.filter === i ? ' sel' : ''), '', { ok: () => { s.filter = i; renderSide(); focus('hf' + i); } }, l)).join('')}</div>`;
  if (s.filter === 0) {
    if (scenes.length) h += `<div style="display:flex;flex-direction:column;gap:8px">${chunk(scenes, 3).map(line => `<div style="display:flex;gap:8px">${line.map(e => sp('sc_' + e.id, 'scene', '', { ok: () => { const x = el('sc_' + e.id); x.classList.add('fl'); setTimeout(() => x.classList.remove('fl'), 450); } }, `<span class="mdi">${e.mdi}</span><span class="n">${esc(e.name)}</span>`)).join('')}</div>`).join('')}</div>`;
    cl.forEach(e => h += heatHTML(e));
  }
  h += chunk(devs, 2).map((line, r) => `<div style="display:flex;gap:8px">${line.map((e, c) => devHTML(e, r === 0 && c === 0)).join('')}${line.length === 1 ? '<div style="flex:1"></div>' : ''}</div>`).join('');
  if (!ents.length) h += '<div style="font-size:12px;color:var(--sD)">Keine Geräte in diesem Raum</div>';
  return h + '<div style="height:18px;flex:none"></div>';
}
const fmtT = v => v.toFixed(1).replace('.', ',') + ' °C';
function heatHTML(e) {
  const heating = e.target > e.ist, pT = (e.target - e.min) / (e.max - e.min), pI = (e.ist - e.min) / (e.max - e.min);
  const grad = 'linear-gradient(90deg,#6AA8FF 0,#FFD08A 55%,#FF7A4A 100%)';
  return sp('heat_' + e.id, 'heat', '', { key: d => { if (d !== 'left' && d !== 'right') return false; e.target = Math.max(e.min, Math.min(e.max, Math.round((e.target + (d === 'left' ? -1 : 1) * e.step) / e.step) * e.step)); renderSide(); focus('heat_' + e.id); return true; } },
    `<div class="r"><span style="color:var(--sHeatI)">${ic('thermo', 23)}</span><span class="v">${fmtT(e.target)}</span><span class="d"></span><span class="m">${heating ? 'Heizen' : 'Halten'}</span><span class="ist">Ist ${fmtT(e.ist)}</span></div>
     <div style="position:relative;height:21px;margin:6px 0">
       <div style="position:absolute;left:0;right:0;top:5.5px;height:10px;border-radius:5px;background:${grad};opacity:.32"></div>
       ${pT > pI ? `<div style="position:absolute;top:5.5px;height:10px;border-radius:5px;left:${pI * 100}%;width:${(pT - pI) * 100}%;background:${grad};background-size:${100 / (pT - pI)}% 100%;background-position:${pI / (1 - (pT - pI)) * 100}% 0"></div>` : ''}
       <div style="position:absolute;top:4.3px;left:calc(${pI * 100}% - 6.2px);width:12.4px;height:12.4px;border-radius:50%;background:rgba(255,255,255,.85);box-shadow:0 0 0 1.7px #2A2F3D"></div>
       <div style="position:absolute;top:0;left:calc(${pT * 100}% - 10.5px);width:21px;height:21px;border-radius:50%;background:#fff;box-shadow:0 2px 1px rgba(0,0,0,.4);transition:left .15s"></div></div>`);
}
function devHTML(e, first) {
  const isL = e.domain === 'light', status = !e.avail ? 'Nicht erreichbar' : !e.on ? 'Aus' : isL && e.dim ? `An · ${e.pct} %` : 'An';
  const k = first ? 'dev_first' : 'dev_' + e.id;
  REG['dev_' + e.id + '_alias'] = k;
  return sp(k, 'dev' + (e.on ? ' on' : ''), '', { dev: e.id, ok: () => { if (e.avail) { e.on = !e.on; renderSide(); focus(k); } }, long: isL && e.dim ? () => { st.side.detail = e.id; st.side.returnTo = e.id; renderSide(true); } : null },
    `<span style="color:${e.on ? 'var(--sWarm)' : 'var(--sD)'}">${ic(isL ? 'bulb' : 'plug', 20)}</span><span class="n">${esc(e.name)}</span><span class="s">${status}</span>${isL && e.dim ? `<span class="tr">${e.on ? `<i style="width:${e.pct}%"></i>` : ''}</span>` : ''}`);
}
function lightHTML() {
  const e = (HA[st.side.room] || []).find(x => x.id === st.side.detail); if (!e) return '';
  const pct = e.on ? e.pct : 0;
  return `<div class="ldet"><div style="font-family:Disp;font-weight:700;font-size:17px">${esc(e.name)}</div>
    ${sp('lBar', 'lbar', 'border-radius:23px', { key: d => { if (d !== 'up' && d !== 'down') return false; let p = (e.on ? e.pct : 0) + (d === 'up' ? 10 : -10); p = Math.max(0, Math.min(100, p)); e.pct = p || e.pct; e.on = p > 0; if (p) e.pct = p; renderSide(); focus('lBar'); return true; }, ok: () => { st.side.detail = null; renderSide(true); } }, `<i style="height:${pct}%"></i>`)}
    <div style="font-family:Disp;font-weight:700;font-size:34px;letter-spacing:-.03em">${pct === 0 ? 'Aus' : pct + ' %'}</div>
    ${e.kelvin ? `<div style="display:flex;gap:8px">${['#FFB46B', '#FFE1B8', '#EEF3FF'].map((c, i) => sp('kel' + i, 'kel', 'background:' + c, { ok: () => {} }, '')).join('')}</div>` : ''}</div>`;
}
const setupHTML = () => `<div class="setup"><div style="font-family:Disp;font-weight:700;font-size:18px">Home Assistant verbinden</div>${qrSvg(150).replace('class="qr"', 'class="qr" style="width:150px;height:150px;border-radius:11px"')}
  <div style="font-size:11px;color:var(--sD)">192.0.2.10:8765</div>${sp('suClose', 'hchip', 'padding:6px 14px;font-size:11.5px', { ok: () => { st.side.setup = false; renderSide(true); } }, 'Schließen')}</div>`;

/* ---------- Klingel (Doorbell.kt) ---------- */
let bellTimer = 0;
function ring() {
  if (st.bell) return;
  st.bell = true; st.bellPrev = FK;
  const canOpen = st.doorOpener !== false;
  $('#bellL').style.pointerEvents = 'auto';
  $('#bellL').innerHTML = `<div class="bell"><div style="display:flex;align-items:center;gap:12px"><div class="ic">${ic('bell', 19)}</div><div><div style="font-family:Disp;font-weight:700;font-size:15px">Es klingelt</div><div style="font-size:11px;color:rgba(255,255,255,.62)">Haustür</div></div></div>
    <div class="bprog"><i></i></div>
    <div class="bb">${canOpen ? `<div class="bbtn p"${F('bOpen', { ok: () => { toast('Tür geöffnet'); unring(); } })}>Tür öffnen</div>` : ''}<div class="bbtn"${F('bClose', { ok: unring })}>Schließen</div></div></div>`;
  focus('bClose'); // Fokus nie auf „Tür öffnen“
  bellTimer = setTimeout(unring, 30000);
}
function unring() { clearTimeout(bellTimer); st.bell = false; $('#bellL').innerHTML = ''; $('#bellL').style.pointerEvents = 'none'; if (st.bellPrev && el(st.bellPrev)) focus(st.bellPrev); else firstFocus(); }

/* ---------- Aktionen ---------- */
function primary(m) {
  if (!m) return;
  if (m.service) toast(`${SERV[m.service]} öffnet „${m.title}“`);
  else if (isReqable(m)) { if (m.ms <= 1) { m.ms = 2; m.label = 'Angefragt'; toast(`„${m.title}“ angefragt`); refreshAll(); } else toast('Schon angefragt'); }
  else if (cfg.app === 'Jellydroid') openPlayer(m);
  else toast(cfg.app === 'Plezy' ? `Plezy spielt „${m.title}“` : `„${m.title}“ in der App auswählen`);
}
function complete(m) {
  if (!m) return;
  const list = cwList(), i = list.findIndex(x => x.id === m.id), next = list[i + 1] || list[i - 1];
  st.hidden.add(m.title); st.startFocus = null; st.settled[0] = null;
  refreshAll(); if (next && el('t_cw_' + next.id)) focus('t_cw_' + next.id);
}
function launch(a) { toast(`${a.label} startet`); }
function moveKey(d) {
  if (d !== 'left' && d !== 'right') return d === 'up' || d === 'down';
  const i = st.favs.indexOf(st.moving), j = i + (d === 'left' ? -1 : 1);
  if (i >= 0 && j >= 0 && j < st.favs.length) { st.favs.splice(j, 0, st.favs.splice(i, 1)[0]); renderContent(); focus('fa_' + st.moving); }
  return true;
}
function endMove() { const p = st.moving; st.moving = null; renderContent(); focus('fa_' + p); }
function refreshAll(keepFocus) { const k = FK; renderContent(); renderDlg(); if (k && el(k)) focus(k); else if (!keepFocus) firstFocus(); else if (k) focus(k); updateBackdrop(); }
let toastT = 0;
function toast(t) { const L = $('#toastL'); L.innerHTML = `<div class="toast">${esc(t)}</div>`; clearTimeout(toastT); toastT = setTimeout(() => L.innerHTML = '', 2200); }
function applyTheme() { tv.classList.toggle('light', isLight()); paintGlow(); }

/* Standard-Hintergrund (glass/Backdrop.kt: paintGlow / paintGlowLight) */
function paintGlow() {
  const c = document.createElement('canvas'), W = 960, H = 540; c.width = W; c.height = H; const g = c.getContext('2d');
  if (!isLight()) {
    let lg = g.createLinearGradient(0, 0, W, 0); [['#3A464C', 0], ['#2A3C46', .35], ['#1A2A35', .65], ['#0D151D', 1]].forEach(([col, o]) => lg.addColorStop(o, col)); g.fillStyle = lg; g.fillRect(0, 0, W, H);
    let rg = g.createRadialGradient(W * .04, H * .6, 0, W * .04, H * .6, W * .42); rg.addColorStop(0, 'rgba(210,200,184,.70)'); rg.addColorStop(.4, 'rgba(120,140,146,.40)'); rg.addColorStop(.75, 'rgba(74,100,112,.10)'); rg.addColorStop(1, 'rgba(0,0,0,0)'); g.fillStyle = rg; g.fillRect(0, 0, W, H);
    g.fillStyle = 'rgba(0,0,0,.25)'; g.fillRect(0, 0, W, H);
    const d = g.getImageData(0, 0, W, H), a = d.data; let s = 7;
    for (let i = 0; i < a.length; i += 4) { s = (s * 1103515245 + 12345) & 0x7fffffff; const n = (s % 13) - 6; a[i] += n; a[i + 1] += n; a[i + 2] += n; }
    g.putImageData(d, 0, 0);
  } else {
    let lg = g.createLinearGradient(0, 0, W, 0); [['#DCD6CC', 0], ['#CFD3D7', .35], ['#C2CAD1', .65], ['#B4BEC8', 1]].forEach(([col, o]) => lg.addColorStop(o, col)); g.fillStyle = lg; g.fillRect(0, 0, W, H);
    let rg = g.createRadialGradient(W * .04, H * .6, 0, W * .04, H * .6, W * .45); rg.addColorStop(0, 'rgba(246,240,230,.53)'); rg.addColorStop(.5, 'rgba(242,230,212,.2)'); rg.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = rg; g.fillRect(0, 0, W, H);
  }
  $('#glow').style.backgroundImage = `url(${c.toDataURL('image/jpeg', .92)})`;
}

/* ======================================================================
   Fokus-Engine: räumliche Suche wie Androids FocusFinder (13·major² + minor²,
   Strahl-Vorrang), plus die Sonderregeln aus dem Code.
   ====================================================================== */
function scopeEl() {
  if (st.bell) return $('#bellL');
  if (st.side.open) return $('#panel').querySelector('.ldet,.setup') || $('#panel');
  if (st.pl) return st.pl.panel ? $('#ppanel') : $('#plr');
  if (st.dlg.length) return $('#dlg').lastElementChild;
  return tv;
}
function cands() {
  const root = scopeEl(); if (!root) return [];
  return [...root.querySelectorAll('[data-f]')].filter(e => {
    const r = REG[e.dataset.k]; if (r && r.can && !r.can()) return false;
    if (root === tv) { if (e.closest('#side,#dlg,#bellL')) return false; if (st.search.open && !e.closest('#tabcap,#over')) return false; }
    if (st.side.open && root.id === 'panel' && e.closest('.ldet,.setup')) return false;
    return e.offsetParent !== null || e.getClientRects().length;
  });
}
const R = e => { const r = e.getBoundingClientRect(); return { l: r.left, t: r.top, r: r.right, b: r.bottom, w: r.width, h: r.height }; };
function isCand(s, d, dir) {
  if (dir === 'left') return (s.r > d.r || s.l >= d.r) && s.l > d.l;
  if (dir === 'right') return (s.l < d.l || s.r <= d.l) && s.r < d.r;
  if (dir === 'up') return (s.b > d.b || s.t >= d.b) && s.t > d.t;
  return (s.t < d.t || s.b <= d.t) && s.b < d.b;
}
const beam = (s, d, dir) => dir === 'left' || dir === 'right' ? d.b > s.t && d.t < s.b : d.r > s.l && d.l < s.r;
const toDir = (s, d, dir) => dir === 'left' ? s.l >= d.r : dir === 'right' ? s.r <= d.l : dir === 'up' ? s.t >= d.b : s.b <= d.t;
const major = (s, d, dir) => Math.max(0, dir === 'left' ? s.l - d.r : dir === 'right' ? d.l - s.r : dir === 'up' ? s.t - d.b : d.t - s.b);
const majorFar = (s, d, dir) => Math.max(1, dir === 'left' ? s.l - d.l : dir === 'right' ? d.r - s.r : dir === 'up' ? s.t - d.t : d.b - s.b);
const minor = (s, d, dir) => dir === 'left' || dir === 'right' ? Math.abs((s.t + s.h / 2) - (d.t + d.h / 2)) : Math.abs((s.l + s.w / 2) - (d.l + d.w / 2));
const weight = (s, d, dir) => { const a = major(s, d, dir), b = minor(s, d, dir); return 13 * a * a + b * b; };
function beamBeats(s, a, b, dir) {
  const aIn = beam(s, a, dir), bIn = beam(s, b, dir);
  if (bIn || !aIn) return false;
  if (!toDir(s, b, dir)) return true;
  if (dir === 'left' || dir === 'right') return true;
  return major(s, a, dir) < majorFar(s, b, dir);
}
function findNext(dir) {
  const cur = el(FK); if (!cur) return null;
  const s = R(cur); let best = null, bestR = null;
  for (const e of cands()) {
    if (e === cur) continue;
    const d = R(e); if (!isCand(s, d, dir)) continue;
    if (!best || beamBeats(s, d, bestR, dir) || (!beamBeats(s, bestR, d, dir) && weight(s, d, dir) < weight(s, bestR, dir))) { best = e; bestR = d; }
  }
  return best;
}
function focus(k, fromKey) {
  if (!k) return;
  const e = el(k); if (!e) return;
  const prev = el(FK);
  if (prev && prev !== e) { prev.classList.remove('fo'); const r = REG[FK]; if (r && r.input) prev.blur(); }
  FK = k; e.classList.add('fo');
  const r = REG[k] || {};
  if (r.input) { e.focus({ preventScroll: true }); try { e.setSelectionRange(e.value.length, e.value.length); } catch (_) {} }
  markWrappers(e);
  if (r.focus && fromKey !== false) r.focus();
  bring(e);
  focusState(e);
}
function markWrappers(e) {
  tv.querySelectorAll('.box.fo,.tin.fo,.pfield.fo').forEach(x => x.classList.remove('fo'));
  const w = e.closest('.box,.tin,.pfield'); if (w) w.classList.add('fo');
  const cap = $('#tabcap'); if (cap) cap.classList.toggle('field', e.id === 'sq');
  const tabs = $('#tabs'); if (tabs) tabs.classList.toggle('tf', !!e.closest('.tabs') && !st.search.open);
  tv.querySelectorAll('.hit').forEach(h => { const w2 = h.querySelector('.hchipw'); if (w2) w2.innerHTML = chip(w2.dataset.st, h === e); });
}
function firstIn(root) { const f = root && root.querySelector('[data-f]'); return f && f.dataset.k; }
function firstFocus() {
  if (st.pl) return plShow('pPlay');
  if (st.tab === 0) focus(el('h0play') ? 'h0play' : firstIn($('#fav0')) || 'tab0');
  else if (st.tab === 1) focus(el('h1play') ? 'h1play' : el('qc') ? 'qc' : 'tab1');
  else focus(firstIn($('#vs2')) || 'tab2');
}
/* Fokus bestimmt Titelbild, Stufen und Leiste */
let settleT = { 0: 0, 1: 0 };
function focusState(e) {
  if (e.closest('#dlg,#side,#bellL')) return; // Dialoge lassen den Zustand dahinter stehen
  const inRows1 = !!e.closest('#vs1'), row = e.closest('[data-row]');
  const wasRows = st.rowsFocused, wasRow = st.focusedRow;
  if (st.tab === 1) { st.rowsFocused = inRows1; if (inRows1 && row) st.focusedRow = +row.dataset.row; }
  if (st.tab === 0 && !st.dlg.length && !st.side.open && !st.bell) {
    st.startSection = e.closest('#cw0') ? 0 : e.closest('#fav0') ? 1 : -1;
    const r = REG[FK]; st.startFocus = e.closest('#cw0') && r && r.item ? ITEMS[r.item] : null;
  }
  const p = st.tab; if (p > 1) return;
  const r = REG[FK], item = r && r.item ? ITEMS[r.item] : null;
  if (item && (p === 0 ? e.closest('#cw0') : inRows1)) {
    const rowTitle = p === 0 ? 'Weiterschauen' : (e.closest('[data-row]').querySelector('.t-row') || {}).textContent;
    clearTimeout(settleT[p]);
    const apply = () => { st.settled[p] = [item, rowTitle]; updateHero(p); };
    if (st.settled[p]) settleT[p] = setTimeout(apply, 260); else apply();
  }
  if (wasRows !== st.rowsFocused || wasRow !== st.focusedRow || p === 0) updateHero(p);
}
/* Scrollen: Reihen nur so weit wie nötig; Entdecken rastet 70 dp unter der Oberkante ein (RowTopBringIntoView) */
function bring(e, plain) {
  const dl = e.closest('.cdl');
  if (dl && !plain) { // Aufklappliste: erst die Liste im Dialog sichtbar machen, dann in der Liste mitscrollen
    bring(dl, true);
    const top = e.offsetTop, bot = top + e.offsetHeight;
    if (top < dl.scrollTop + 8) dl.scrollTo({ top: Math.max(0, top - 8), behavior: 'smooth' });
    else if (bot > dl.scrollTop + dl.clientHeight - 8) dl.scrollTo({ top: bot - dl.clientHeight + 8, behavior: 'smooth' });
    return;
  }
  const hr = e.closest('[data-hs]');
  if (hr) {
    const inn = hr.firstElementChild, W = hr.clientWidth, x = hr._x || 0, left = e.offsetLeft - x, right = left + e.offsetWidth;
    let nx = x;
    if (e === inn.querySelector('[data-f]')) nx = 0; else if (left < 0) nx = e.offsetLeft; else if (right > W) nx = e.offsetLeft + e.offsetWidth - W;
    nx = Math.max(0, Math.min(nx, inn.scrollWidth - W)); hr._x = nx; inn.style.transform = `translateX(${-nx}px)`;
  }
  const vs = e.closest('[data-vs]');
  if (vs) {
    const inn = vs.firstElementChild, H = vs.clientHeight, y = vs._y || 0;
    let top = 0, n = e; while (n && n !== inn) { top += n.offsetTop; n = n.offsetParent; if (n === vs) break; }
    top = relTop(e, inn); const h = e.offsetHeight;
    let ny = y, mode = vs.dataset.vs;
    if (mode === 'lead') { const d = top - y - 70; if (Math.abs(d) >= 6) ny = top - 70; }
    else if (mode === 'pivot') { if (top - y < 0 || top - y + h > H) ny = top - H * .3; }
    else { const pad = e.closest('.cfg') ? 24 : e.closest('.ppanel') ? 16 : 0;
      if (top - y < 0) {
        let up = pad === 16 ? 16 : 0;
        if (pad === 24) { let n = e; while (n.parentElement && n.parentElement !== inn) n = n.parentElement; const pv = n.previousElementSibling; up = pv && pv.classList.contains('sec') ? 48 : 12; if (n.contains(inn.querySelector('[data-f]'))) up = top; } // Abschnittstitel mit zeigen, erstes Feld: ganz nach oben
        ny = top - up;
      } else if (top - y + h > H) ny = top + h - H + pad; }
    const max = Math.max(0, inn.scrollHeight - H);
    ny = Math.max(0, Math.min(ny, max)); vs._y = ny; inn.style.transform = `translateY(${-ny}px)`;
    if (vs.id === 'vs1') { const m = ny > 0 ? 'linear-gradient(90deg,#000 calc(100% - 96px),transparent),linear-gradient(transparent,#000 24px)' : 'linear-gradient(90deg,#000 calc(100% - 96px),transparent)'; vs.style.webkitMaskImage = m; vs.style.maskImage = m; vs.style.webkitMaskComposite = 'source-in'; vs.style.maskComposite = 'intersect'; }
    if (vs.id === 'vs2') { const tileH = (vs.querySelector('.at') || {}).offsetHeight || 65; const hide = ny > 10 + tileH; if (hide !== st.barHidden) { st.barHidden = hide; $('#bar').className = hide ? 'hide' : ''; } }
  }
}
function relTop(e, inn) { const a = e.getBoundingClientRect(), b = inn.getBoundingClientRect(); return (a.top - b.top) / SC + (e.closest('.cfg') ? 0 : 0); }

/* ---------- Tasten ---------- */
let longT = 0, lastBar = 0, lastVert = 0, okDown = false, okLong = false, swallowUp = false;
function press(dir, repeat) {
  if (st.pl && plKey(dir, repeat)) return;
  if (!FK || !el(FK)) { firstFocus(); return; }
  const cur = el(FK), r = REG[FK] || {};
  if (r.key && r.key(dir)) return;
  const inBar = !!cur.closest('#bar');
  if (inBar && !st.search.open && (dir === 'left' || dir === 'right')) { const n = performance.now(); if (repeat || n - lastBar < 150) return; lastBar = n; }
  if (cur.closest('#vs1') && (dir === 'up' || dir === 'down')) { const n = performance.now(); if (n - lastVert < 280) return; lastVert = n; }
  let nx = findNext(dir);
  if (!nx) return;
  // Kommt der Fokus von unten in die linke Kapsel (Lupe oder Tabs), landet er immer auf dem aktiven Tab (Entwurf: auch statt Lupe)
  if (!inBar && !st.search.open && nx.closest('#tabcap')) nx = el('tab' + st.tab) || nx;
  focus(nx.dataset.k);
}
function ok() { if (st.pl && plOk()) return; const r = REG[FK]; if (r && r.ok) r.ok(); }
function goBack() {
  if (st.bell) return unring();
  const s = st.side;
  if (st.pl && !s.open) return plBack();
  if (s.open) { if (s.detail) { s.detail = null; renderSide(true); } else if (s.setup) { s.setup = false; renderSide(true); } else if (s.rooms) { s.rooms = false; renderSide(); focus('sChev'); } else if (s.view === 'Main' && s.mv) { const k = 'q_' + s.mv; s.mv = null; renderSide(); focus(k); } else if (s.view === 'Main' && s.addOpen) { s.addOpen = false; renderSide(); focus('sAdd'); } else if (s.view === 'Main' && s.edit) { s.edit = false; renderSide(); focus('sEdit'); } else if (s.view !== 'Main') goSide('Main'); else closeSide(); return; }
  if (st.dlg.length) { const d = st.dlg[st.dlg.length - 1]; if (d.t === 'cfg' && cfgDD) { const k = cfgDD; cfgDD = null; return rerenderCfg(k); } if (d.t === 'cfg' && d.page !== 'main' && !d.solo) return cfgPage('main'); return popDlg(); }
  if (st.moving) return endMove();
  if (st.search.open) return closeSearch();
}
function home() {
  if (st.bell) unring();
  if (st.pl) exitPlayer();
  if (st.side.open) { st.side.open = false; renderSide(); }
  st.dlg = []; renderDlg(); if (st.search.open) closeSearch(); st.moving = null;
  st.barHidden = false; const t = st.tab; st.tab = 0; renderBar(); renderContent(); updateBackdrop(); if (t !== 0 || !el(FK)) focus('tab0');
}
function menuKey() { if (st.side.open) closeSide(); else openSide('Main'); }
document.addEventListener('keydown', e => {
  if (mode !== 'launcher') return;
  musicWake();
  if (e.target.closest && e.target.closest('.desk')) { if (e.key === 'Enter' || e.key === ' ') return; }
  const k = e.key, inInput = document.activeElement && document.activeElement.tagName === 'INPUT' && tv.contains(document.activeElement);
  const map = { ArrowLeft: 'left', ArrowRight: 'right', ArrowUp: 'up', ArrowDown: 'down' };
  if (map[k]) {
    if (inInput && (k === 'ArrowLeft' || k === 'ArrowRight')) { const r = REG[FK] || {}; if (r.key) { if (r.key(map[k])) { if (FK !== 'sfield') {} return; } } else { const inp = document.activeElement; if ((k === 'ArrowLeft' && inp.selectionStart > 0) || (k === 'ArrowRight' && inp.selectionStart < inp.value.length)) return; } }
    e.preventDefault(); press(map[k], e.repeat); return;
  }
  if (k === 'Enter') {
    e.preventDefault();
    if (inInput) { const r = REG[FK] || {}; if (FK === 'sfield' && st.search.results.length) { document.activeElement.blur(); focus('hit0'); } else if (FK === 'lUser') focus('lPass'); else if (FK === 'lPass') { const o = REG.lOk; o && o.ok(); } return; }
    if (!e.repeat) { okDown = true; okLong = false; clearTimeout(longT); longT = setTimeout(() => { const r = REG[FK]; if (okDown && !okLong && r && r.long) { okLong = true; swallowUp = true; r.long(); } }, 500); return; }
    const r = REG[FK]; if (okDown && !okLong && r && r.long) { okLong = true; swallowUp = true; r.long(); }
    return;
  }
  if (k === 'Escape' || (k === 'Backspace' && !inInput)) { e.preventDefault(); goBack(); return; }
  if (inInput) return;
  if (k === 'h' || k === 'H') home(); else if (k === 'm' || k === 'M') menuKey(); else if (k === 'k' || k === 'K') ring();
});
document.addEventListener('keyup', e => {
  if (mode !== 'launcher') return;
  if (e.key !== 'Enter') return;
  if (document.activeElement && document.activeElement.tagName === 'INPUT') return;
  if (e.target.closest && e.target.closest('.desk')) return;
  if (swallowUp) { swallowUp = false; okDown = false; return; }
  if (okDown && !okLong) ok();
  okDown = false; okLong = false;
});
/* Maus: Klick fokussiert und löst aus */
tv.addEventListener('click', e => {
  const f = e.target.closest('[data-f]'); if (!f) return;
  if (!cands().includes(f)) return;
  focus(f.dataset.k); if (!(REG[f.dataset.k] || {}).input) ok();
});
document.querySelectorAll('[data-r]').forEach(b => b.addEventListener('click', () => {
  const r = b.dataset.r;
  if (r === 'ok') ok(); else if (r === 'long') { const x = REG[FK]; if (x && x.long) x.long(); }
  else if (r === 'back') goBack(); else if (r === 'home') home(); else if (r === 'menu') menuKey(); else press(r, false);
}));
/* Wischfeld wie in der Android-TV-Fernbedienung am Handy: wischen = Richtung (lange Wischer gehen mehrere Schritte), tippen = OK, halten = OK lang */
(() => {
  const pad = $('#pad'), dot = $('#pdot'), edge = $('#pedge'); if (!pad) return;
  const STEP = 34; let g = null;
  const flash = dir => { edge.className = 'pedge ' + dir + ' on'; requestAnimationFrame(() => requestAnimationFrame(() => edge.classList.remove('on'))); };
  const longOk = () => { const x = REG[FK]; if (x && x.long) x.long(); };
  pad.addEventListener('pointerdown', e => {
    pad.setPointerCapture(e.pointerId);
    const r = pad.getBoundingClientRect(); dot.style.left = (e.clientX - r.left) + 'px'; dot.style.top = (e.clientY - r.top) + 'px'; dot.className = 'pdot on';
    g = { x: e.clientX, y: e.clientY, ox: e.clientX, oy: e.clientY, moved: false, held: false };
    g.t = setTimeout(() => { if (g && !g.moved) { g.held = true; dot.classList.add('hold'); longOk(); } }, 500);
  });
  pad.addEventListener('pointermove', e => {
    if (!g) return; const r = pad.getBoundingClientRect();
    dot.style.left = (e.clientX - r.left) + 'px'; dot.style.top = (e.clientY - r.top) + 'px';
    const dx = e.clientX - g.x, dy = e.clientY - g.y;
    if (Math.hypot(e.clientX - g.ox, e.clientY - g.oy) > 8) { g.moved = true; clearTimeout(g.t); }
    if (Math.max(Math.abs(dx), Math.abs(dy)) < STEP) return;
    const dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : (dy > 0 ? 'down' : 'up');
    press(dir, false); flash(dir); g.x = e.clientX; g.y = e.clientY;
  });
  const end = () => { if (!g) return; clearTimeout(g.t); if (!g.moved && !g.held) ok(); g = null; dot.className = 'pdot'; };
  pad.addEventListener('pointerup', end); pad.addEventListener('pointercancel', () => { if (g) { clearTimeout(g.t); g = null; dot.className = 'pdot'; } });
})();
$('#simUpd').onclick = e => { e.currentTarget.blur(); clearInterval(updT); Object.assign(UPD, { inst: '1.31', phase: '', pct: 0, liste: null }); st.dlg.length = 0; pushDlg({ t: 'upd', first: 'uGo' }); renderApp(); };
$('#simBell').addEventListener('click', ring);
$('#simJf').addEventListener('change', e => { st.jf = e.target.checked ? 'ready' : 'none'; refreshAll(); });
$('#simSeerr').addEventListener('change', e => { st.seerr = e.target.checked; refreshAll(); });
$('#simMusic').addEventListener('change', e => { MUS.on = e.target.checked; MUS.shown = false; const k = FK; renderBar(); if (k && el(k)) focus(k); });
$('#simHa').addEventListener('change', e => { st.ha = e.target.checked; if (st.side.open) renderSide(true); });
$('#simCw').addEventListener('change', e => { st.cwOn = e.target.checked; refreshAll(); });

/* ======================================================================
   UI-Design: alle Bausteine und Zustände nebeneinander, mit denselben Klassen wie der Launcher.
   Neue Bausteine hier ergänzen, sobald sie im Launcher-Teil entstehen.
   ====================================================================== */
let mode = 'launcher', dsLight = null, dsPart = 'launcher';
const spc = (inner, cap, small, cls = '') => `<figure class="sp"><div class="stg ${cls}">${inner}</div><figcaption class="cap">${cap}${small ? `<small>${small}</small>` : ''}</figcaption></figure>`;
const vd = (ok, t) => `<span class="verdict ${ok ? 'y' : 'n'}">${t || (ok ? 'So' : 'Nicht so')}</span>`;
const vg = (title, states, specs, uses, cls = '') => `<figure class="sp vg"><div class="vgt"><b>VORGABE</b>${title}</div><div class="stg ${cls}"><div class="st8">${states.map(([h, l]) => `<div>${h}<em>${l}</em></div>`).join('')}</div></div><div class="specs">${specs}</div><div class="use">${uses.map(u => `<span>${u}</span>`).join('')}</div></figure>`;
const nest = (outer, pad, r, label) => { const inner = r - pad; return `<div class="nest"><div class="o" style="border-radius:${r}px;padding:${pad}px;width:150px"><div class="n" style="border-radius:${inner}px;height:46px"></div></div><em style="bottom:-18px">${label}</em></div>`; };
function designHTML() {
  const L = dsLight ?? isLight();
  const sample = POP[0], cw = CW[1];
  const sw = (n, v, desc) => `<div class="sw"><i style="background:${v}"></i><div><b>${n}</b><span>${desc}</span></div></div>`;
  const pal = [['Ink', 'rgb(var(--ink))', L ? '#14171C' : '#FFFFFF'], ['InkInverse', 'var(--inv)', L ? '#FFFFFF' : '#0D1220'], ['InkDim', 'var(--dim)', L ? '#14171C · 70 %' : 'Weiß · 78 %'], ['Base', 'rgb(var(--base))', L ? '#D6DBE1' : '#0B0E16'],
    ['Surface', 'var(--surface)', L ? '#E6E9EE · 96 %' : '#161A24 · 94 %'], ['TilePlaceholder', 'var(--ph)', L ? '#C6CCD4' : '#1E2330'], ['GlassBase', 'rgba(var(--gb),.55)', (L ? '#F4F6F8' : '#1C1F26') + ' · 55 %'], ['GlassEdge', 'var(--ge)', L ? 'Schwarz 12 %' : 'Weiß 22 %'],
    ['Accent', '#7AA7FF', '#7AA7FF'], ['Ok', '#5FD39A', '#5FD39A'], ['Fehler', '#FF6E64', '#FF6E64']];
  const spal = [['Panel', 'var(--sPanel)'], ['Tile', 'var(--sTile)'], ['TileOn', 'var(--sTileOn)'], ['QTile', 'var(--sQ)'], ['QTileOn', 'var(--sQOn)'], ['Warm', 'var(--sWarm)'], ['Heat', 'var(--sHeat)'], ['HeatIcon', 'var(--sHeatI)'], ['Focus', 'var(--sFocus)'], ['Button', 'var(--sBtn)']];
  const alphas = [.04, .08, .10, .12, .14, .22, .25, .55, .78, .9];
  const crow = (cls, l, right) => `<div class="crow ${cls}" style="width:100%;margin:0">${l}${right}</div>`;
  const mt = (m, f, w = 200) => `<div class="mt${f ? ' fo' : ''}" style="width:${w}px"><div class="img"><img src="${img(m.img)}" alt="">${m.prog != null ? `<span class="prog"><i style="width:${m.prog * 100}%"></i></span>` : ''}</div><div class="t-tile tt">${esc(m.title)}</div><div class="st">${esc(sub(m) || '')}</div></div>`;
  const at = (a, cls) => `<div class="at ${cls}" style="width:124px;background:${a.color}"><span class="bn">${a.label}</span>${cls.includes('mv') ? '<span class="mvk">‹   ›</span>' : ''}</div>`;
  const hit = (m, f) => `<div class="hit${f ? ' fo' : ''}" style="width:100%"><div class="th"><img src="${img(m.img)}" alt=""></div><div class="tx"><div class="a">${esc(m.title)}</div><div class="b">${esc(kindLine(m))}</div></div>${chip(hitStatus(m), f)}</div>`;
  const qt = (cls, bg, n, s, icon) => `<div class="sf qt ${cls}" style="background:${bg};max-width:131px">${icon}<div><div class="n">${n}</div><div class="s">${s}</div></div></div>`;
  const dev = (on, f, n, s, pct) => `<div class="sf dev${on ? ' on' : ''}${f ? ' fo' : ''}" style="max-width:131px"><span style="color:${on ? 'var(--sWarm)' : 'var(--sD)'}">${ic('bulb', 20)}</span><span class="n">${n}</span><span class="s">${s}</span><span class="tr">${on ? `<i style="width:${pct}%"></i>` : ''}</span></div>`;
  const spill = ok => `<div class="spill" style="--c:${ok ? '#5FD39A' : '#FF6E64'};background:${ok ? 'rgba(95,211,154,.16)' : 'rgba(255,110,100,.16)'};box-shadow:inset 0 0 0 1px ${ok ? 'rgba(95,211,154,.45)' : 'rgba(255,110,100,.45)'};color:${ok ? 'var(--okfg)' : 'var(--offfg)'}"><span class="pd"></span>${ok ? 'Verbunden' : 'Getrennt'}</div>`;
  const secs = [
    ['regeln', 'Grundregeln', 'Was für jede neue Fläche gilt. Oben die Regel als Bild, darunter die Maße.', `<div class="spg wide">
      ${spc(`<div style="display:flex;gap:26px;padding-bottom:16px">${nest(24, 8, 24, 'außen 24 = 16 + 8')}${nest(32, 16, 32, 'außen 32 = 16 + 16')}</div>`, 'Radius-Regel', 'Außen = innen + Abstand, Abstand rundum gleich. Gilt für Dropdown (24/8/16) und Auswahlkasten. Ab 24 dp Abstand mit Text (Dialoge) bleibt 26.')}
      ${spc(`<div class="pill p" style="position:static">${lbl('▶  Abspielen')}</div><div class="cbtnr p" style="margin:0">Fertig</div><div style="--ink:244,246,251;--inv:#0D1220;background:rgba(22,26,38,.95);border-radius:28px;padding:8px;display:flex"><div class="bbtn p" style="flex:none;padding:0 20px">Tür öffnen</div></div>`, 'Gleiche Funktion, gleiches Aussehen', 'Ein Textknopf sieht im Banner, in der Konfiguration und an der Klingel gleich aus. Nur die Größe folgt der Fläche.')}
      ${spc(`<div class="pill fo">Fokus</div><div class="choice fo">Fokus</div><div class="back48 fo">${ic('back', 20)}</div>`, 'Fokus = volle Fläche', 'Knöpfe, Chips und Zeilen: Fläche in Schriftfarbe, Schrift invertiert, kein Rand.')}
      ${spc(`<div style="width:100%"><div class="tin fo" style="margin:0"><input value="Jellydroid" tabindex="-1"></div></div>`, 'Felder: Rahmen statt Füllung', 'Eingabefelder bleiben lesbar: Fokus hellt leicht auf und zeigt 2 dp Rand.', 'surf')}
      ${spc(`${mt(sample, true, 170)}`, 'Nur freistehende Kacheln wachsen', 'Medien 1,08 · Apps 1,1 · Raster 1,07. Knöpfe, Chips, Zeilen und Felder wachsen nie.')}
      ${spc(`${vd(true)}<div style="width:100%;padding-top:14px">${crow('', '<span class="l">Home Assistant</span>', '<span class="v">Wohnzimmer</span><span class="nav">' + ic('chevR', 15) + '</span>')}</div>`, 'Keine Erklär-Untertitel', 'Kurze Beschriftung, der Wert steht rechts.')}
      ${spc(`${vd(false)}<div style="width:100%;padding-top:14px;opacity:.8"><div class="t-body" style="font-size:15px">Home Assistant</div><div class="t-body" style="color:var(--dim);font-size:12px">Hier kannst du ganz einfach deine Lichter und Szenen steuern.</div></div>`, 'So nicht', 'Kein Satz, der erklärt, was offensichtlich ist.')}
      ${spc(`${vd(true, 'Gewählt')}<div style="display:flex;gap:8px;padding-top:12px"><div class="choice sel">Dunkel</div><div class="choice">Hell</div></div>`, 'Ausgewählt ist grün', 'Ohne Haken. Fokussiert und gewählt: grün mit Rahmen in Schriftfarbe.')}
      ${spc(`<div class="glass" style="display:flex;padding:5px"><div class="tab on" style="background:linear-gradient(rgba(var(--lens),.145),rgba(var(--lens),.145)),rgba(var(--gb),.55);box-shadow:inset 0 0 0 1px var(--ge)">Mattes Glas</div></div>`, 'Mattes Glas, kein Liquid Glass', 'GlassBase 55 % + Ink-Schleier, 1 dp Rand GlassEdge. Keine Lichtbrechung, keine Shader.')}
    </div>`],
    ['farben', 'Farben', 'Werte des gerade gewählten Designs. Oben rechts zwischen Dunkel und Hell umschalten.', `<div class="spg">${pal.map(p => sw(p[0], p[1], p[2])).join('')}</div>
      <p style="margin:18px 0 10px;color:var(--dim);font-size:14px">Transparenzstufen von Ink</p><div class="spg" style="grid-template-columns:repeat(auto-fill,minmax(110px,1fr))">${alphas.map(a => sw(Math.round(a * 100) + ' %', `rgba(var(--ink),${a})`, { .04: 'Zeile', .08: 'Feld', .10: 'Knopf', .12: 'Kachelrand', .14: 'Zeile Fokus', .22: 'primär', .25: 'Pillenrand', .55: 'Unterzeile', .78: 'Tab inaktiv', .9: 'Fokusrahmen' }[a])).join('')}</div>`],
    ['schrift', 'Schrift', 'Inter Display für Titel und Bedienelemente, Inter Text für Fließtext.', `<div class="tscale">
      <div><small>Headline · Display Bold 40/42 · −0,028 em</small><span class="t-head">Nordlicht</span></div>
      <div><small>Dialogtitel · 32 · Konfiguration 28</small><span class="t-head" style="font-size:32px">Launcher Konfiguration</span></div>
      <div><small>Tab · Display Medium 15</small><span class="t-tab">Startseite</span></div>
      <div><small>Row · Display SemiBold 14</small><span class="t-row">Weiterschauen <span class="src" style="font-family:Txt;font-weight:400;font-size:10px;color:rgba(var(--ink),.55)">  Jellyfin</span></span></div>
      <div><small>Tile · Display SemiBold 12</small><span class="t-tile">Der Leuchtturm</span></div>
      <div><small>Body · Text Regular 13/19</small><span class="t-body">Ein Winter allein auf der Insel: Der neue Wärter merkt bald, dass das Licht nicht nur Schiffe lenkt.</span></div>
      <div><small>Eyebrow · Text SemiBold 11 · +0,12 em</small><span class="t-eye">WEITERSCHAUEN</span></div>
</div>`],
    ['textknopf', 'Textknopf', 'Startet eine Aktion. Überall dieselbe Pille.', `<div class="spg">
      ${vg('Textknopf', [[`<div class="pill">Details</div>`, 'normal'], [`<div class="pill p">${lbl('▶  Abspielen')}</div>`, 'primär'], [`<div class="pill fo">${lbl('▶  Abspielen')}</div>`, 'fokussiert'], [`<div class="pill">${lbl('＋  Anfragen')}</div>`, 'mit Symbol']], '40 hoch · rund · Innen 0/20 · Display Medium 15 · Füllung Ink 10 % (primär 22 %) · Rand Ink 25 % · Fokus voll Ink, Schrift invertiert, kein Rand · wächst nicht · Symbol mit Text: eigener Kreis 30 (Ink 14 %, auf Fokus Inv 16 %), Innen auf der Symbolseite 5 (20 = 15 + 5), Abspiel-Dreieck optisch 1 nach rechts', ['Banner: Abspielen, Details, Gesehen', 'Detail-Popup', 'Konfiguration: Abmelden, Fertig', 'Quick Connect: Code anzeigen', 'Suche: Mehr anzeigen', 'Klingel: Tür öffnen, Schließen', 'Player: Folgen, Nächste Folge, Intro überspringen, Timer starten'])}
      ${spc(`<div class="more" style="margin:0">Mehr anzeigen · 12</div><div class="more fo" style="margin:0">Mehr anzeigen · 12</div>`, 'Volle Breite', 'Gleiche Pille über die ganze Breite, z. B. „Mehr anzeigen“ im Dropdown (28 = 20 + 8)', 'surf')}
    </div>`],
    ['symbolknopf', 'Symbolknopf', 'Ein Symbol im Kreis. Gleiche Füllung und gleicher Rand wie der Textknopf.', `<div class="spg">
      ${vg('Symbolknopf', [[`<div class="back48" style="margin:0">${ic('back', 20)}</div>`, '48 normal'], [`<div class="back48 fo" style="margin:0">${ic('back', 20)}</div>`, '48 fokussiert'], [`<div class="close" style="position:static">${ic('close', 16)}</div>`, '40 normal'], [`<div class="close fo" style="position:static">${ic('close', 16)}</div>`, '40 fokussiert']], 'rund · Füllung Ink 10 % · Rand Ink 25 % · Pfeile fett (Strich 3,4) · Fokus voll Ink, Symbol invertiert · wächst nicht · Größe nach Fläche: 48 Konfiguration, 40 Popup und Sidebar, 32 Sidebar-Zurück', ['Konfiguration: Zurück', 'Popups: Schließen', 'Sidebar: Einstellungen, Zurück', 'Suchfeld: Löschen', 'Player: Zurück neben dem Titel, Abspielen/Pause, ±10 s, Einstellungen (48), Zurück im Seitenfeld (40)'])}
    </div>`],
    ['leiste', 'Leiste', 'Navigation oben. Ohne eigene Fläche auf dem Glas, Fokus voll weiß.', `<div class="spg wide">
      ${spc(`<div class="glass" style="display:flex;padding:5px"><div class="lupe fo">${ic('search', 17)}<span class="lt">Suchen</span></div><div class="lgap" style="width:8px"></div><div class="tab on" style="background:linear-gradient(rgba(var(--lens),.145),rgba(var(--lens),.145)),rgba(var(--gb),.55);box-shadow:inset 0 0 0 1px var(--ge)">Startseite</div><div class="tab">Entdecken</div></div>`, 'Lupe fokussiert', 'Voll Ink, fährt „Suchen“ aus · aktive Seite bleibt grau mit hellem Rand')}
      ${spc(`<div class="glass" style="display:flex;padding:5px"><div class="lupe">${ic('search', 17)}</div><div class="tab on" style="background:rgb(var(--ink));color:var(--inv)">Startseite</div><div class="tab">Entdecken</div></div>`, 'Tab fokussiert', 'Linse voll Ink, Schrift invertiert · von unten landet der Fokus immer auf der aktiven Seite')}
      ${spc(`<div class="glass" style="display:flex;padding:5px;gap:2px"><div class="cbtn">${ic('sidebar', 16)}</div><div class="cbtn fo">${ic('house', 16)}</div></div>`, 'Kreisknopf in der Leiste', '34 rund · ohne Füllung · Fokus voll Ink')}
    </div>`],
    ['auswahl', 'Auswahl', 'Wählt eine Option. Überall derselbe Chip, gewählt ist grün.', `<div class="spg">
      ${vg('Auswahl-Chip', [[`<div class="choice">Hell</div>`, 'normal'], [`<div class="choice fo">Hell</div>`, 'fokussiert'], [`<div class="choice sel">Dunkel</div>`, 'gewählt'], [`<div class="choice sel fo">Dunkel</div>`, 'gewählt + Fokus']], '32 hoch · rund · Innen 0/14 · Display Medium 14 · Füllung Ink 10 % · gewählt Grün #5FD39A ohne Haken · Fokus voll Ink · gewählt + Fokus grün mit 2-dp-Rand in Schriftfarbe', ['Konfiguration: Design, Genres, Zeitraum', 'Suche: Filme, Serien', 'Sidebar: Alle, Licht, Schalter', 'Player: Wiedergabe | Untertitel'], 'surf')}
      ${spc(`<div class="cbox" style="width:100%;margin:0"><div class="r"><div class="choice sel">Action</div><div class="choice">Komödie</div><div class="choice sel">Drama</div></div></div>`, 'Auswahlkasten', 'Radius 24, Abstand 8, Chips 16 (Radius-Regel)', 'surf')}
      ${spc(`<span class="rv stp" style="min-width:120px"><i>${ic('back', 12)}</i><span class="sv">letzte 3 Jahre</span><i>${ic('chevR', 12)}</i></span><span class="rv on" style="min-width:56px">An</span><span class="rv" style="min-width:56px">Aus</span>`, 'Wert in der Zeile', 'Gleiche Form wie der Chip · An grün', 'surf')}
    </div>`],
    ['zeilen', 'Zeilen', 'Öffnet, schaltet oder ändert etwas. Fokus wie beim Knopf: voll, Schrift invertiert.', `<div class="spg wide">
      ${vg('Zeile', [[`<div style="width:300px">${crow('', '<span class="l">Seerr</span>', '<span class="v">angemeldet</span><span class="nav">' + ic('chevR', 15) + '</span>')}</div>`, 'normal'], [`<div style="width:300px">${crow('fo', '<span class="l">Seerr</span>', '<span class="v">angemeldet</span><span class="nav">' + ic('chevR', 15) + '</span>')}</div>`, 'fokussiert']], 'Freistehend: Füllung Ink 4 %, Rand Ink 10 % · in einem Kasten ohne Füllung · Fokus voll Ink, Schrift invertiert, Wert 62 % · Radius nach Fläche: Konfiguration 48 hoch rund, Sidebar 16, Suchtreffer 20', ['Konfiguration: alle Zeilen', 'Sidebar: Listenzeilen, Raumliste', 'Suche: Treffer', 'Player: Einstellungen und Untermenüs, Folgenliste'], 'surf')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px">${crow('fo', '<span class="l">Zeitraum</span>', `<span class="rv stp" style="min-width:120px"><i>${ic('back', 12)}</i><span class="sv">letzte 3 Jahre</span><i>${ic('chevR', 12)}</i></span>`)}${crow('fo', '<span class="l">Deine Anfragen</span>', '<span class="rv on" style="min-width:56px">An</span>')}</div>`, 'Stepper und Schalter fokussiert', 'Links/rechts ändert den Wert · OK schaltet', 'surf')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column">${hit(POP[1], false)}${hit(POP[0], true)}</div>`, 'Zeile im Kasten', 'Suchtreffer ohne eigene Füllung · Bild 96 × 54 Radius 8', 'surf')}
    </div>`],
    ['felder', 'Eingabefelder', 'Hier wird getippt. Fokus zeigt einen Rahmen, die Fläche bleibt hell genug zum Lesen.', `<div class="spg wide">
      ${vg('Eingabefeld', [[`<div style="width:260px"><div class="tin" style="margin:0"><input value="Jellydroid" tabindex="-1"></div></div>`, 'normal'], [`<div style="width:260px"><div class="tin fo" style="margin:0"><input value="Jellydroid" tabindex="-1"></div></div>`, 'fokussiert']], '48 hoch · rund · Innen 0/20 · Text 17 · Füllung Ink 8 % · Rand Ink 20 % · Fokus Ink 14 % + 2-dp-Rand Ink 90 % · Beschriftung 12 darüber', ['Konfiguration: AirPlay-Name, Adressen', 'Seerr-Anmeldung', 'Suche im Popup'], 'surf')}
      ${spc(`<div class="glass tabcap open field" style="width:100%;display:flex"><div class="lupe">${ic('search', 17)}</div><div class="sfield" style="display:flex;animation:none"><input placeholder="Filme und Serien" tabindex="-1"></div></div>`, 'Suchfeld in der Leiste', 'Die Kapsel wird zum Feld · gleicher 2-dp-Rand · fährt weich auf')}
    </div>`],
    ['etiketten', 'Chips und Etiketten', 'Status und Bewertungen. Auf einer fokussierten Zeile werden die Chips kräftig.', `<div class="spg">
      ${spc(`${chip('ok', false)}${chip('req', false)}${chip('miss', false)}`, 'Status-Chips', 'Vorhanden, Angefragt, Anfragen', 'surf')}
      ${spc(`<div style="display:flex;flex-wrap:wrap;justify-content:center;gap:8px;padding:8px;border-radius:12px;background:rgb(var(--ink))">${chip('ok', true)}${chip('req', true)}${chip('miss', true)}</div>`, 'Chips auf Fokus', 'Satte Farben, weiße Schrift')}
      ${spc(meta(cw, ['4K', 'Dolby Vision', '7.1']), 'Bewertungszeile', 'IMDb/TMDB gelb · Kritiker · Jahr · Technik-Rahmen (Radius 5) · FSK')}
      ${spc(`${spill(true)}${spill(false)}`, 'Statuspille', 'Punkt pingt alle 3,5 s', 'surf')}
      ${spc(`<div class="dots"><span class="dot a"><i style="width:40%"></i></span><span class="dot"></span><span class="dot"></span><span class="dot"></span></div><div class="dots fo"><span class="dot"></span><span class="dot a"><i style="width:70%"></i></span><span class="dot"></span><span class="dot"></span></div>`, 'Durchlauf-Punkte', 'Aktiver Balken 28 dp füllt sich in 10 s · fokussiert blättern ‹ ›')}
    </div>`],
    ['kacheln', 'Kacheln', 'Alle Medienkacheln sind quer 16:9. Unterzeile ist immer da, auch leer.', `<div class="spg wide">
      ${spc(`${mt(cw, false)}${mt(cw, true)}`, 'Medienkachel', 'Entdecken 200 · Weiterschauen 264 · Radius 12 · Fortschritt 4 dp')}
      ${spc(`${at(APPS[9], '')}${at(APPS[9], 'fo')}`, 'App-Kachel', '124 breit · Radius 12 · Glanz oben links · Fokus 1,1')}
      ${spc(`${at(APPS[8], 'mv')}<div class="at add" style="width:124px"><span>+</span></div><div class="at add fo" style="width:124px"><span>+</span></div>`, 'Verschieben und Hinzufügen', 'Verschieben: Akzentrahmen, 1,16 · Plus-Kachel am Ende der Favoriten')}
    </div>`],
    ['player', 'Player', 'Wiedergabe im Launcher statt Plezy. Immer dunkel. Bedienung aus den vorhandenen Bausteinen, neu sind nur Zeitleiste, Intro-Pille und Nächste-Folge-Karte.', `<div class="spg wide">
      ${spc(`<div class="plr ui" style="position:relative;inset:auto;width:100%;height:150px;border-radius:12px;overflow:hidden;animation:none"><div class="pv"><img src="${img('polarlicht')}" alt="" style="animation:none"></div><div class="pscrim"></div><div class="pbot" style="left:16px;right:16px;bottom:12px"><div class="ptl fo" style="pointer-events:none"><div class="tr"><i class="fill" style="width:42%"></i></div><span class="knob" style="left:58%"></span><div class="pprev on" style="left:58%;width:96px;bottom:26px"><div class="fr" style="width:96px;height:54px"><img src="${img('polarlicht')}" alt="" style="transform:translateX(-38%)"></div><em style="font-size:12px">30:10</em></div></div><div class="ptime"><span>30:10</span><span class="pr"><span>Endet um 18:21</span><span class="pdot">·</span><span>−21:50</span></span></div></div></div>`, 'Neu: Zeitleiste', 'Ruhe 4 dp, Fokus 8 dp mit Knopf 16 · links/rechts spult (10 s, gehalten 30/60/120 s) · Vorschau 160 × 90 Radius 12 mit Zeit · OK springt hin, Zurück verwirft · Intro und Abspann heller markiert')}
      ${spc(`<div style="--ink:255,255,255;--inv:#0D1220;display:flex;gap:12px;align-items:center;background:#0B0E16;padding:12px;border-radius:12px"><div class="pbtn s">${ic('prev', 18)}</div><div class="pbtn">${ic('rw', 22)}</div><div class="pbtn fo">${ic('pause', 22)}</div><div class="pbtn">${ic('ff', 22)}</div><div class="pbtn s">${ic('next', 18)}</div><div class="pill">Folgen</div><div class="pbtn" style="margin-left:24px">${ic('gear', 22)}</div></div>`, 'Bedienreihe', 'Symbolknopf 48 (±10 s, Abspielen/Pause), außen kleiner 40 vorige Folge |◀ und nächste Folge ▶| auf derselben Mittellinie (nur bei Serien und wenn es die Folge gibt) · Textknopf 40 (Folgen) · ganz rechts Einstellungen mit dem Zahnrad der Sidebar · Abstand 12, Gruppe 24 · Start-Fokus Pause')}
      ${spc(`<div style="--ink:255,255,255;--inv:#0D1220;display:flex;gap:10px;align-items:center;background:#0B0E16;padding:12px;border-radius:12px;color:#fff"><div class="pill p">Intro überspringen</div><div class="pill fo">Intro überspringen</div></div>`, 'Neu: Intro überspringen', 'Textknopf primär, unten rechts · nur im Intro (Jellyfin-Segmente) · bei ausgeblendeter Bedienung fokussiert, OK springt')}
      ${spc(`<div class="pnext" style="position:static;animation:none;--ink:255,255,255;--inv:#0D1220;--dim:rgba(255,255,255,.78);--surface:rgba(22,26,36,.94);color:#fff"><div class="pnh"><div class="th"><img src="${img('herbst')}" alt=""></div><div><div class="pnl">Nächste Folge</div><div class="pnt">6 · Nordwind</div></div></div><div class="bprog"><i style="animation:none;transform:scaleX(.6)"></i></div><div class="pnb bb"><div class="pill p fo">Jetzt ansehen</div><div class="pill">Abspann</div></div></div>`, 'Neu: Nächste-Folge-Karte', 'Wie die Klingel-Karte: 300 breit, Radius 32, oben Abstand 16 · die Ladeleiste liegt über den Knöpfen · Knöpfe 40 mit 12 Abstand zu Rand und Boden, so liegen ihre Enden konzentrisch zur Kartenrundung (32 = 12 + 20) · kommt 100 s vor Schluss · nach 10 s startet die Folge')}
      ${spc(`<div class="ppanel" style="position:static;width:100%;animation:none;--ink:255,255,255;--inv:#0D1220;--dim:rgba(255,255,255,.78);--surface:rgba(22,26,36,.94);color:#fff"><div class="pin"><h3 style="margin-top:4px">Einstellungen</h3><div class="crow fo"><span class="l">Qualität</span><span class="v">Original · 4K</span><span class="nav">${ic('chevR', 15)}</span></div><div class="crow"><span class="l">Untertitel</span><span class="v">Deutsch</span><span class="nav">${ic('chevR', 15)}</span></div><div class="crow"><span class="l">Zoom</span><span class="rv stp"><i>${ic('back', 12)}</i><span class="sv">Original</span><i>${ic('chevR', 12)}</i></span></div></div></div>`, 'Einstellungen', 'Seitenfeld rechts 360 breit · Radius 40 = 24 + 16 · Zeilen wie in der Konfiguration: Untermenü = Pfeil im Kreis, Stepper, Schalter · Untermenü mit Zurück 40 und Titel')}
      ${spc(`<div class="ppanel" style="position:static;width:100%;animation:none;--ink:255,255,255;--inv:#0D1220;--dim:rgba(255,255,255,.78);--surface:rgba(22,26,36,.94);color:#fff"><div class="pin"><div class="sdd fo"><span>Staffel 2</span><i>${ic('chevD', 16)}</i></div><div class="pkv" style="margin-top:12px"><div><span>Container</span><b>MKV</b></div><div class="fo"><span>Video</span><b>HEVC · 3840 × 2160</b></div></div></div></div>`, 'Folgen und Dateiinfo', 'Folgen: oben die Staffel-Auswahl als Dropdown-Kopf, kein zweiter Titel · Dateiinfo: jede Zeile fokussierbar (Fokus voll Ink, Radius 12), das Seitenfeld scrollt beim Durchgehen mit', 'surf')}
      ${spc(`<div class="ppanel" style="position:static;width:100%;animation:none;--ink:255,255,255;--inv:#0D1220;--dim:rgba(255,255,255,.78);--surface:rgba(22,26,36,.94);color:#fff"><div class="pin"><div class="crow sel"><span class="l">5.1</span></div><div class="crow sel fo"><span class="l">5.1</span></div><div class="crow"><span class="l">Stereo</span></div></div></div>`, 'Auswahl in Listen', 'Gewählte Zeile grün wie der Auswahl-Chip, ohne Haken · gewählt + Fokus grün mit 2-dp-Rand · Qualität, Tonspur, Audiokanäle, Untertitelspur, Sleeptimer')}
      <div class="mot" style="grid-column:1/-1"><div><b>Einstellungen</b>Qualität (Aufklappliste) · Audio (Tonspur und Kanäle Original | 5.1 | Stereo als Aufklappliste, Verzögerung in 10-ms-Schritten) · Untertitel (Spur als Aufklappliste, Größe, Synchronisation) · Zoom · Sleeptimer · Leistungsanzeige · Dateiinfo · Zoom-Stepper 50 · 75 · 90 · Original · 110 · 120 · 130 · 140 · 150 · 175 · 200 %</div><div><b>Audiokanäle 5.1</b>7.1 wird auf 5.1 PCM heruntergemischt (für TV/Receiver, die nur 5.1 PCM annehmen). Durchleitung (Bitstream) bleibt davon unberührt</div><div><b>Endzeit</b>„Endet um 18:21“ steht immer links neben der Restzeit</div><div><b>Sleeptimer</b>Ende der Folge/des Films oder eigene Zeit in Stunden und Minuten · Zeile zeigt die Restzeit</div></div>
      <div class="mot" style="grid-column:1/-1"><div><b>Bedienung</b>Jede Taste blendet ein, nach 4 s ohne Taste wieder aus (nicht bei Pause oder offenem Feld) · links/rechts bei ausgeblendeter Leiste spult sofort · OK pausiert</div><div><b>Zurück</b>schließt zuerst das Feld, dann die Bedienung, dann den Player; Fortschritt geht an Jellyfin und Weiterschauen</div><div><b>Bau</b>Media3/ExoPlayer, Jellyfin Direct Play, sonst Transcoding (HLS) · Plezy bleibt wählbar unter „Abspielen mit“</div></div>
    </div>`],
    ['bewegung', 'Bewegung', 'Ruhig und kurz. Nichts federt nach.', `<div class="mot">
      <div><b>Standardfeder</b>Kritisch gedämpft, 0,35 s (appleSpring)</div><div><b>Suchfeld</b>Fährt weicher aus (Steifigkeit 140)</div>
      <div><b>Titelbild</b>Bild 700–900 ms, Text 600 ms überblendet, folgt der Kachel nach 260 ms</div><div><b>Leiste</b>Gleitet beim Runterscrollen nach oben weg, kommt beim Zurückscrollen wieder</div>
      <div><b>Reihen</b>Scrollen nur so weit wie nötig; Entdecken rastet 70 dp unter der Oberkante ein</div><div><b>Fernbedienung</b>Leiste ein Schritt pro Druck (150 ms), Entdecken 280 ms Sperre senkrecht</div></div>`],
  ];
  const ssecs = [
    ['s-regeln', 'Grundregeln', 'Was für jede Fläche in der Sidebar gilt.', `<div class="spg wide">
      ${spc(`<div style="display:flex;gap:26px;padding-bottom:16px">${nest(32, 16, 32, 'Panel 32 = 16 + 16')}${nest(24, 8, 24, 'Raumliste 24 = 16 + 8')}</div>`, 'Radius-Regel', 'Panel 32 mit 16 Abstand, Kacheln und Zeilen 16. Raumliste 24/8/16, Klingel 32/16.')}
      ${spc(`<div class="sbtn sf fo" style="width:40px;height:40px">${ic('gear', 20)}</div><div class="hchip sf fo">Schalter</div><div style="width:100%;padding-top:4px"><div class="lrow sf fo">${ic('tv', 19)}<span class="l">TV-Einstellungen</span></div></div>`, 'Fokus Knöpfe, Chips, Zeilen', 'Wie im Launcher: volle Fläche, Schrift invertiert, kein Rahmen.', 'pnl')}
      ${spc(`${qt('fo', 'var(--sQ)', 'WLAN', 'Zuhause', wifi(21))}${dev(true, true, 'Deckenlicht', 'An · 70 %', 70)}`, 'Fokus Kacheln', 'An/Aus-Farbe bleibt sichtbar, Kachel hellt auf, 2,5-dp-Rahmen innen.', 'pnl')}
      ${spc(`${qt('fo', 'var(--sQ)', 'WLAN', 'Zuhause', wifi(21))}`, 'Nichts wächst', 'In der Sidebar skaliert beim Fokus nichts, alle Abstände bleiben gleich.', 'pnl')}
    </div>`],
    ['s-farben', 'Farben', 'Sidebar-Farben aus object S, im gerade gewählten Design.', `<div class="spg">${spal.map(p => sw(p[0], p[1], 'object S')).join('')}</div>`],
    ['s-schrift', 'Schrift', 'Inter Display, kleiner als im Launcher.', `<div class="tscale">
      <div><small>Uhr · Display Bold 25 · −0,03 em</small><span style="font-family:Disp;font-weight:700;font-size:25px;letter-spacing:-.03em">20:15</span></div>
      <div><small>Titel · Display Bold 19</small><span style="font-family:Disp;font-weight:700;font-size:19px;letter-spacing:-.02em">Wohnzimmer</span></div>
      <div><small>Kachel und Zeile · Display SemiBold 13,5</small><span style="font-family:Disp;font-weight:600;font-size:13.5px">Home Assistant</span></div>
      <div><small>Datum · Display Medium 13</small><span style="font-family:Disp;font-weight:500;font-size:13px;color:var(--dim)">So., 6. Dez.</span></div>
      <div><small>Unterzeile · Text 10,5</small><span style="font-size:10.5px;color:var(--dim)">Wohnzimmer · 2 an</span></div></div>`],
    ['s-knoepfe', 'Knöpfe, Auswahl, Zeilen', 'Dieselben Vorgaben wie im Launcher, nur in Sidebar-Farben.', `<div class="spg">
      ${spc(`<div class="sbtn sf" style="width:32px;height:32px">${ic('back', 16)}</div><div class="sbtn sf fo" style="width:32px;height:32px">${ic('back', 16)}</div><div class="sbtn sf" style="width:40px;height:40px">${ic('gear', 20)}</div><div class="sbtn sf fo" style="width:40px;height:40px">${ic('gear', 20)}</div>`, 'Symbolknopf', 'Vorgabe Launcher · Zurück 32 · Einstellungen 40', 'pnl')}
      ${spc(`<div class="hchip">Licht</div><div class="hchip sf fo">Schalter</div><div class="hchip sel">Alle</div><div class="hchip sel sf fo">Alle</div>`, 'Auswahl-Chip', 'Vorgabe Launcher · normal, Fokus, gewählt grün, gewählt + Fokus', 'pnl')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:7px"><div class="lrow">${ic('sliders', 19)}<span class="l">Launcher Konfiguration</span></div><div class="lrow sf fo">${ic('tv', 19)}<span class="l">TV-Einstellungen</span></div></div>`, 'Zeile freistehend', 'Vorgabe Launcher · Radius 16 · Innen 12/14', 'pnl')}
      ${spc(`<div class="rlist" style="width:100%;animation:none"><div class="rr sel"><span>Wohnzimmer</span><span style="color:var(--sD)">${ic('tv', 14)}</span></div><div class="rr sf fo"><span>Küche</span></div><div class="rr"><span>Schlafzimmer</span></div></div>`, 'Zeile im Kasten (Raumliste)', '24 / 8 / 16 · gewählt Grün #5FD39A (Schrift #0D1220, fokussiert +2-dp-Ring) · TV-Symbol am Raum des Fernsehers', 'pnl')}
      ${spc(`<div class="rlist" style="width:100%;animation:none"><div class="rr" style="gap:10px">${ic('tv', 17)}<span>TV-Lautsprecher</span></div><div class="rr sel" style="gap:10px">${ic('bt', 17)}<span>Bluetooth</span></div></div><div class="ssec" style="width:100%;margin:2px 2px -2px">Zuletzt verbunden</div><div class="rlist" style="width:100%;animation:none"><div class="rr sel sf fo"><span>Kopfhörer</span><span style="color:var(--sD);font-size:11px;flex:none">verbunden</span></div><div class="rr"><span>Soundbar Wohnzimmer</span><span style="color:var(--sD);font-size:11px;flex:none">vor 6 Tagen</span></div></div>`, 'Auswahlliste (Audioausgang)', 'wie Raumliste · gewählt Grün · bei Bluetooth darunter die letzten 3 Geräte, neueste Verbindung oben · darunter Textknopf „+ Gerät verbinden“', 'pnl')}
      ${spc(`<div style="width:100%;display:flex;gap:8px;align-items:center"><div class="sbtn" style="width:48px;height:48px;flex:none">${ic('back', 20)}</div><div style="flex:1"><div class="sdd"><span>Wohnzimmer</span><i>${ic('chevD', 16)}</i></div></div></div>`, 'Dropdown-Kopf (Raum, Staffel)', 'Eine Pille 48 hoch, rund, Display 600 18, Text links, Pfeil im Kreis 32 rechts (Abstand 8) · Ink 10 % + Rand 25 %, Fokus voll · offen: Pfeil gedreht, Liste (Raumliste) überlagert darunter, gewählt grün · Zurück-Knopf daneben 48, gleicher Randabstand 16 wie die Kacheln · gilt in Sidebar (Raum) und Player (Staffel)', 'pnl')}
      ${spc(`<div class="spill"><span class="pic l">${ic('plus', 15)}</span>Gerät verbinden</div><div class="sbtn" style="width:40px;height:40px">${ic('pen', 18)}</div>`, 'Textknopf mit Symbol, Bearbeiten-Knopf', 'Textknopf wie im Launcher (Symbol im eigenen Kreis 30, 40 hoch) · „Sidebar konfigurieren“ ist ein runder Symbolknopf 40 mit Stift, ganz unten rechts in der Sidebar auf der Seite des Profilbilds · im Bearbeiten-Modus „+ Kachel“ und „Fertig“', 'pnl')}
      ${spc(`<div class="bell" style="position:static;animation:none;width:100%;padding:8px;border-radius:28px;flex-direction:row;gap:8px"><div class="bbtn p">Tür öffnen</div><div class="bbtn fo">Schließen</div></div>`, 'Textknopf (Klingel)', 'Vorgabe Launcher · immer dunkel · Fokus startet auf „Schließen“', 'dark')}
    </div>`],
    ['s-kacheln', 'Kacheln', 'Hauptansicht im Raster mit 4 Spalten, Kacheln Radius 16; im Home-Assistant-Untermenü zwei pro Reihe (Szenen drei).', `<div class="spg">
      ${spc(`${qt('', 'var(--sQ)', 'Home Assistant', 'Wohnzimmer · 2 an', ic('house', 21))}${qt('fo', 'var(--sQ)', 'WLAN', 'Zuhause', wifi(21))}`, 'Schnellkachel', 'Min. 77 hoch · Innen 13', 'pnl')}
      ${spc(`<div class="qgrid" style="width:280px"><div class="qw z22"><div class="sf qt" style="background:var(--sQ)">${ic('house', 21)}<div><div class="n">Home Assistant</div><div class="s">Wohnzimmer · 2 an</div></div></div></div><div class="qw z12"><div class="sf qt h" style="background:var(--sQ)">${wifi(17, 4)}<div style="min-width:0"><div class="n">WLAN</div><div class="s">Zuhause</div></div></div></div><div class="qw z12"><div class="sf qt h" style="background:var(--sQ)">${ic('speaker', 17)}<div style="min-width:0"><div class="n">Audioausgang</div><div class="s">TV</div></div></div></div><div class="qw z24"><div class="sf qt" style="background:var(--sQOn)">${ic('airplay', 21)}<div><div class="n">AirPlay</div><div class="s">An</div></div></div></div></div>`, 'Raster', '4 Spalten, Reihe 36, Abstand 8 · Größen 1 × 2 (halb hoch, Radius 12), 2 × 2 (Standard), 2 × 4 (volle Breite) · Lücken füllen sich automatisch, ohne Überschriften', 'pnl')}
      ${spc(`<div class="qgrid edit" style="width:280px;padding:8px 0 0 8px"><div class="qw z22"><div class="sf qt fo" style="background:var(--sQ)">${ic('house', 21)}<div><div class="n">Home Assistant</div><div class="s">Wohnzimmer</div></div><svg class="qrs" width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-linecap="round"><path d="M16 2V6A10 10 0 0 1 6 16H2"/></svg></div><span class="qdel">${ic('close', 11)}</span></div><div class="qw z22"><div class="sf qt mv" style="background:var(--sQOn)">${ic('airplay', 21)}<div><div class="n">AirPlay</div><div class="s">An</div></div></div><span class="qdel">${ic('close', 11)}</span></div></div>`, 'Bearbeiten (Sidebar konfigurieren)', 'Kacheln pochen gemeinsam im selben Takt (0,985, 1,4 s, laufen bei Änderungen weiter) · Größen-Griff = Bogen konzentrisch zur Ecke · je Kachel drei Halte: X, Kachel, Griff · hoch/links: Kachel > eigenes X > Griff der Kachel darüber/links > deren Kachel · runter/rechts: Kachel > eigener Griff > X der Kachel darunter/rechts > deren Kachel · X gewählt: hell, OK blendet aus · Griff gewählt: heller Kreis, OK = nächste Größe · OK lang = verschieben (Rahmen #7AA7FF) · über „Fertig“ kurzer Hinweis zum langen Druck · Zurück beendet', 'pnl')}
      ${spc(`${qt('', 'var(--sQOn)', 'AirPlay', 'An', ic('airplay', 21))}${qt('fo', 'var(--sTile)', 'AirPlay', 'Aus', ic('airplay', 21))}`, 'Schalt-Kachel an und aus', 'An = QTileOn, aus = Tile · federt beim Umschalten', 'pnl')}
      ${spc(`${dev(true, false, 'Deckenlicht', 'An · 70 %', 70)}${dev(false, true, 'Leselampe', 'Aus', 0)}`, 'Gerätekachel', 'An = warm · dimmbar mit Balken · langer Druck = Feinsteuerung', 'pnl')}
      ${spc(`<div class="sf scene" style="max-width:86px"><span class="mdi">\u{F0FCE}</span><span class="n">Film</span></div><div class="sf scene fl" style="max-width:86px"><span class="mdi">\u{F04B9}</span><span class="n">Gemütlich</span></div><div class="sf scene fo" style="max-width:86px"><span class="mdi">\u{F0594}</span><span class="n">Nacht</span></div>`, 'Szene', 'Bis drei pro Reihe · leuchtet kurz blau nach OK', 'pnl')}
      ${spc(`<div style="width:100%">${heatHTML(HA.wohn[3]).replace('data-f', 'data-x').replace('class="sf heat"', 'class="sf heat fo"')}</div>`, 'Heizung, fokussiert', 'Volle Breite · links/rechts 0,5 °C', 'pnl')}
    </div>`],
    ['s-bewegung', 'Bewegung', 'Kurz, nur Schalt-Kacheln federn.', `<div class="mot">
      <div><b>Öffnen</b>380 ms von rechts</div><div><b>Ansichten</b>Wechseln um ein Drittel seitlich, zurück andersrum</div>
      <div><b>Schalt-Kachel</b>Federt beim Umschalten (0,93 → 1,02 → 1)</div><div><b>Szene</b>Leuchtet nach OK kurz blau</div>
      <div><b>Scrollen</b>Fokus bleibt mittig (Pivot)</div><div><b>Raumliste</b>Klappt in 260 ms auf</div></div>`],
  ];
  const isecs = [
    ['i-regeln', 'Grundregeln', 'Der Installer nutzt dieselben Vorgaben wie der Launcher. Bedient wird mit Maus oder Tastatur.', `<div class="spg wide">
      ${spc(`<div class="pill">Maus darüber</div><div class="pill fo">Tab-Fokus</div>`, 'Maus und Tastatur', 'Maus darüber: Füllung 16 %. Fokus per Tab: volle Fläche wie am Fernseher.')}
      ${spc(`<div style="width:100%"><div class="tin fo" style="margin:0"><input value="192.0.2.50" tabindex="-1"></div></div>`, 'Felder wie im Launcher', '48 hoch, rund, Fokus mit 2-dp-Rand', 'surf')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px">${crow('', '<span class="l">AirPlay</span>', '<span class="rv on" style="min-width:56px">An</span>')}${crow('', '<span class="l">Hinweis gelesen</span>', `<span class="ichk on">${ic('check', 15)}</span>`)}</div>`, 'Schalter und Häkchen', 'Einstellungen: Schalter-Zeile An/Aus. Bestätigungen und Merkliste (Hinweis gelesen, Vorbereitung): Häkchen-Kreis 26, gewählt grün.', 'surf')}
      ${spc(`<div class="choice">Dunkel</div><div class="choice">Hell</div><div class="choice sel">Dynamisch</div>`, 'Auswahl', 'Wenige feste Möglichkeiten: Auswahl-Chips. Lange oder fremde Listen (Home-Assistant-Geräte): Aufklappliste.', 'surf')}
    </div>`],
    ['i-fenster', 'Fenster', 'Ein Fenster, links die Schritte, unten die Navigation.', `<div class="spg wide">
      ${spc(`<div style="width:100%;display:grid;grid-template-columns:70px 1fr;grid-template-rows:12px 1fr 22px;height:150px;border-radius:10px;overflow:hidden;box-shadow:inset 0 0 0 1px rgba(var(--ink),.2)"><div style="grid-column:1/-1;background:rgba(var(--ink),.08)"></div><div style="background:rgba(var(--ink),.05)"></div><div></div><div style="grid-column:1/-1;background:rgba(var(--ink),.05)"></div></div>`, 'Aufbau', '1040 × 720 · Titelleiste 36 · Schrittliste 240 · Inhalt 40 Rand · Blöcke 24 Abstand, Abschnittstitel 32 davor und 10 danach, Beschriftung 10 über dem Feld · Fußleiste 72')}
      ${spc(`<div class="iwin" style="all:unset;display:flex;flex-direction:column;gap:4px;width:220px"><div class="istep done"><span class="pd"></span>Verbinden</div><div class="istep cur"><span class="pd"></span>Sicherung</div><div class="istep"><span class="pd"></span>Apps entfernen</div></div>`, 'Schrittliste', 'Erledigt: grüner Punkt, anklickbar zum Zurückspringen · aktuell: Fläche 12 %, halbfett · offen: 50 %')}
      ${spc(`<div class="pill">Hauptmenü</div><div class="pill"><span class="pic l">${ic('back', 14)}</span>Zurück</div><div class="pill p">Weiter<span class="pic r">${ic('chevR', 14)}</span></div><div class="pill p"><span class="pic l">${ic('install', 14)}</span>Jetzt ausführen</div><div class="pill p" style="opacity:.38">Weiter ${ic('chevR', 14)}</div>`, 'Fußleiste', 'Textknöpfe · Weiter ist primär, gesperrt 38 %, bis die Seite erfüllt ist · auf der Zusammenfassung steht dort „Jetzt ausführen“ mit Install-Symbol')}
    </div>`],
    ['i-hinweise', 'Hinweise und Anzeigen', 'Status steht unter der Aktion, die ihn auslöst.', `<div class="spg wide">
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px"><div class="inote" style="margin:0">Suche Geräte …</div><div class="inote ok" style="margin:0">Verbunden.</div><div class="inote warn" style="margin:0">Auf eigene Gefahr …</div><div class="inote err" style="margin:0">Keine Verbindung.</div></div>`, 'Hinweis', 'Radius 16 · neutral, ok grün, Warnung gelb mit Rand, Fehler rot')}
      ${spc(`<div class="icode" style="margin:0"><span>482 913</span><em>In Jellyfin unter Profil › Quick Connect eingeben</em></div>`, 'Code-Anzeige', 'Display Bold 44, Abstand 0,06 em')}
      ${spc(`<div class="ilog" style="width:100%"><div class="ok"><span class="pd"></span>Sicherung erstellen</div><div class="busy"><span class="pd"></span>Apps entfernen</div><div><span class="pd"></span>Launcher installieren</div><div class="ok warn"><span class="pd"></span>Jellyfin später im Launcher anmelden</div></div>`, 'Ablauf beim Ausführen', 'Punkt grau → blau pulsierend → grün · übersprungene Anmeldung gelb')}
      ${spc(`<div style="width:100%"><div class="crow iupd" style="margin:0"><span class="l">Einrichtung erfolgreich<small>Der Launcher meldet: alles eingerichtet</small></span><span class="nav">${ic('party', 22)}</span></div></div>`, 'Erfolg', 'Wie die hervorgehobene Wahl, mit Partyhut statt Pfeil · dazu kurz Konfetti (2,5 s)', 'surf')}
    </div>`],
    ['i-bausteine', 'Installer-Bausteine', 'Für Aufgaben, die es im Launcher so nicht gibt.', `<div class="spg wide">
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px">${crow('', '<span class="l">Top picks</span>', `<span class="itrash">${ic('trash', 17)}</span>`)}${crow('', '<span class="l">Usage Logger</span>', `<span class="itrash on">${ic('trash', 17)}</span>`)}${crow('fo', '<span class="l">Demo Me</span>', `<span class="itrash">${ic('trash', 17)}</span>`)}</div>`, 'Mülleimer-Knopf', 'Rund 36, wie Symbolknopf · markiert rot #E5534B, Symbol weiß · ganze Zeile klickbar', 'surf')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px">${crow('', '<span class="l">Hinweis gelesen</span>', `<span class="ichk">${ic('check', 15)}</span>`)}${crow('', '<span class="l">Hinweis gelesen</span>', `<span class="ichk on">${ic('check', 15)}</span>`)}${crow('fo', '<span class="l">Hinweis gelesen</span>', `<span class="ichk on">${ic('check', 15)}</span>`)}</div>`, 'Häkchen-Kreis', '26 · leer Ring 2 dp Ink 40 % · gewählt grün mit Haken · auf Fokus dunkelgrün', 'surf')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px">${crow('', '<span class="l">Weitere Pakete anzeigen (Experten)</span>', `<span class="nav imore">${ic('chevD', 15)}</span>`)}${crow('', '<span class="l">Weitere Pakete anzeigen (Experten)</span>', `<span class="nav imore up">${ic('chevD', 15)}</span>`)}</div>`, 'Aufklapp-Pfeil', 'Kreis 32 wie der Pfeil in Zeilen · offen um 180° gedreht, Einträge folgen direkt darunter', 'surf')}
      ${spc(`<div style="width:100%"><div class="tin" style="margin:0"><input value="profilbild.jpg" tabindex="-1"><span class="sclr">${ic('close', 13)}</span></div></div>`, 'Feld mit X', 'Gewählte Datei: rundes X 26 rechts im Feld leert es', 'surf')}
      ${spc(`<div style="width:100%;display:flex;flex-direction:column;gap:8px"><div class="idd">${crow('', '<span class="l">Fernseher</span>', `<span class="iddv">media_player.wohnzimmer_tv<i>${ic('chevD', 12)}</i></span>`)}</div><div class="idd open" style="height:150px">${crow('fo', '<span class="l">Klingel</span>', `<span class="iddv">event.haustuer_klingel<i>${ic('chevD', 12)}</i></span>`)}<div class="iddl"><div class="iddo sel">event.haustuer_klingel${ic('check', 14)}</div><div class="iddo">event.ring_intercom_ding</div></div></div></div>`, 'Aufklappliste', 'Wertpille 32 mit Pfeil im Kreis 24 · Liste Radius 22, Einträge 40, gewählt grün', 'surf')}
      ${spc(`<div class="pill"><span class="pic l">${ic('search', 14)}</span>Netzwerksuche</div><div class="pill p">Im Browser anmelden</div>`, 'Suche und Anmeldung', 'Netzwerksuche mit Lupe neben dem Feld · Anmelden erscheint unter der Adresse, sobald gesucht oder eine Adresse eingetippt wurde')}
      ${spc(`<div style="width:100%"><div class="crow iupd" style="margin:0"><span class="l">Launcher aktualisieren<small>Jellydroid V1.8 ist installiert · neu: V1.21</small></span><span class="nav">${ic('chevR', 15)}</span></div></div>`, 'Hervorgehobene Wahl', 'Oben, 76 hoch, grün getönt, darunter „Weitere Möglichkeiten“ · Jellydroid gefunden: Launcher aktualisieren · nicht gefunden: Geführte Einrichtung', 'surf')}
      ${spc(`<div class="ifhint">${ic('info', 16)}Bestätigen Sie, dass Sie den Hinweis gelesen haben</div>`, 'Hinweis in der Fußleiste', 'Erscheint beim Klick auf Weiter, wenn etwas fehlt · gelb wie Warnung, 40 hoch · die betroffene Zeile bekommt einen gelben Rand', 'surf')}
      ${spc(`<div class="iask" style="width:100%;padding:20px;box-sizing:border-box"><p style="font-size:15px;margin-bottom:16px">Sie haben sich mit Home Assistant nicht verbunden, möchten Sie fortfahren?</p><div class="irow"><div class="pill">Nein</div><div class="pill p">Ja</div></div></div>`, 'Rückfrage', 'Über dem Fenster, Radius 28 · Nein links, Ja primär rechts · Esc = Nein', 'surf')}
    </div>`],
  ];
  const cur = dsPart === 'sidebar' ? ssecs : dsPart === 'installer' ? isecs : dsPart === 'app' ? appSecs(L) : secs;
  return `<div class="ds${L ? ' light' : ''}"><div class="dshead"><h1>UI-Design</h1><div class="mode" role="tablist" aria-label="Bereich"><button id="dpL" aria-selected="${dsPart === 'launcher'}">Launcher</button><button id="dpS" aria-selected="${dsPart === 'sidebar'}">Sidebar</button><button id="dpI" aria-selected="${dsPart === 'installer'}">Installer</button><button id="dpA" aria-selected="${dsPart === 'app'}">App</button></div><div class="mode" role="tablist" aria-label="Design"><button id="dsDark" aria-selected="${!L}">Dunkel</button><button id="dsLight" aria-selected="${L}">Hell</button></div></div>
    <p style="color:var(--dim);font-size:14px;max-width:70ch">${dsPart === 'app' ? 'Die App für iPhone und Android, gebaut aus denselben Vorgaben wie der Launcher. Entwurf.' : dsPart === 'installer' ? 'Die Installer-Oberfläche für Windows und Linux, gebaut aus denselben Vorgaben wie der Launcher. Stand V1.21 (gebaut).' : dsPart === 'sidebar' ? 'Alle Bausteine der Sidebar mit ihren Zuständen. Stand V1.21.' : 'Je Funktion eine Vorgabe: Textknopf, Symbolknopf, Auswahl, Zeile, Eingabefeld. Was dieselbe Funktion hat, sieht gleich aus. Stand V1.21.'}</p>
    <nav class="dsnav">${cur.map(s => `<a href="#ds-${s[0]}">${s[1]}</a>`).join('')}</nav>
    ${cur.map(s => `<section class="dsec" id="ds-${s[0]}"><h2>${s[1]}</h2><p>${s[2]}</p>${s[3]}</section>`).join('')}</div>`;
}
function renderDesign() {
  $('#design').innerHTML = designHTML();
  $('#dsDark').onclick = () => { dsLight = false; renderDesign(); };
  $('#dsLight').onclick = () => { dsLight = true; renderDesign(); };
  $('#dpL').onclick = () => { dsPart = 'launcher'; renderDesign(); };
  $('#dpS').onclick = () => { dsPart = 'sidebar'; renderDesign(); };
  $('#dpA').onclick = () => { dsPart = 'app'; renderDesign(); };
  $('#dpI').onclick = () => { dsPart = 'installer'; renderDesign(); };
  $('#design').querySelectorAll('.dsnav a').forEach(a => a.onclick = e => { e.preventDefault(); document.getElementById(a.getAttribute('href').slice(1)).scrollIntoView({ behavior: 'smooth' }); });
}
function setMode(m) {
  mode = m; document.body.classList.toggle('design', m === 'design'); document.body.classList.toggle('installer', m === 'installer'); document.body.classList.toggle('app', m === 'app'); if (m !== 'app') document.body.classList.remove('board');
  $('#mLauncher').setAttribute('aria-selected', m === 'launcher'); $('#mDesign').setAttribute('aria-selected', m === 'design'); $('#mInst').setAttribute('aria-selected', m === 'installer');
  $('#mApp').setAttribute('aria-selected', m === 'app');
  const scr = $('#screen'); if (m === 'app') $('#appTv').append(scr); else if (scr.closest('#appTv')) $('.desk').before(scr);
  if (m === 'design') renderDesign();
  if (m === 'app') { sideKey = ''; renderApp(); }
  if (m === 'installer') renderInst();
  try { history.replaceState(null, '', m === 'design' ? '#ui-design' : m === 'app' ? (A.board ? '#app-alle' : '#app') : m === 'installer' ? '#installer' : '#launcher'); } catch (_) {}
}
$('#mLauncher').onclick = () => setMode('launcher');
$('#mDesign').onclick = () => setMode('design');
$('#mInst').onclick = () => setMode('installer');
$('#mApp').onclick = () => setMode('app');
const hashMode = () => location.hash === '#ui-design' ? 'design' : location.hash.startsWith('#app') ? 'app' : location.hash.startsWith('#installer') ? 'installer' : 'launcher';
const hashGo = () => { const h = location.hash; if (h.startsWith('#app')) A.board = h === '#app-alle'; const rcv = h === '#installer-receiver'; setMode(hashMode()); if (rcv) inReceiverDemo(); if (h === '#installer-suche') inSucheDemo(); if (h === '#installer-app') inAppDemo(); };
if (location.hash === '#ui-design' || location.hash.startsWith('#installer') || location.hash.startsWith('#app')) setTimeout(hashGo);
window.addEventListener('hashchange', hashGo);


/* ---------- Skalierung und Start ---------- */
let SC = 1;
function fit() { const s = $('#screen'); SC = s.clientWidth / 960; tv.style.transform = `scale(${SC})`; }
new ResizeObserver(fit).observe($('#screen'));
setInterval(() => { const c = tv.querySelector('.clock'); if (c) c.textContent = hhmm(new Date()); if (cfg.theme === 'AUTO') applyTheme(); }, 30000);
fit(); applyTheme(); renderBar(); renderContent(); updateBackdrop();
document.fonts.ready.then(() => { placeLens(); });
focus('h0play'); requestAnimationFrame(tick);
}

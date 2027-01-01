/* ======================================================================
   Player (draft 2026-12-06, built in V1.18): playback in the launcher itself instead of Plezy.
   Built with Media3/ExoPlayer, Jellyfin direct play or transcoding (HLS), progress is reported to Jellyfin.
   Components as in the launcher: icon button (play, ±10 s), text button (audio & subtitles, episodes, next episode),
   choice chips, rows, search result row for episodes. New: timeline with preview, intro pill, next episode card.
   ====================================================================== */
const EPS = {
  Nordlicht: { s: 2, seasons: [1, 2, 3], min: 52, names: ['Funkstille', 'Eisgang', 'Der Fremde', 'Weißer Fjord', 'Die lange Nacht', 'Nordwind', 'Signal', 'Morgengrauen'], imgs: ['snow', 'mountains', 'lake', 'forest', 'aurora', 'autumn', 'space', 'sea'] },
  Neonstadt: { s: 1, seasons: [1, 2], min: 47, names: ['Strom', 'Kaltes Licht', 'Spiegel', 'Rauschen', 'Nachtschicht', 'Rückkanal'], imgs: ['city', 'space', 'neon', 'canyon', 'city', 'neon'] },
};
P.pause = '<path d="M8.5 5.5V18.5M15.5 5.5V18.5" stroke-width="3.4"/>';
P.rw = '<path d="M12 4.6A7.4 7.4 0 1 1 4.9 9.8" stroke-width="2.2"/><path d="M14.8 1.9L12 4.6L14.8 7.3" stroke-width="2.4"/><text x="12" y="15.3" text-anchor="middle" font-size="6.8" font-family="Disp" font-weight="700" fill="currentColor" stroke="none">10</text>';
P.ff = '<path d="M12 4.6A7.4 7.4 0 1 0 19.1 9.8" stroke-width="2.2"/><path d="M9.2 1.9L12 4.6L9.2 7.3" stroke-width="2.4"/><text x="12" y="15.3" text-anchor="middle" font-size="6.8" font-family="Disp" font-weight="700" fill="currentColor" stroke="none">10</text>';
const SUBSIZE = ['Klein', 'Mittel', 'Groß'], ZOOM = [50, 75, 90, 100, 110, 120, 130, 140, 150, 175, 200], CHAN = ['Original', '5.1', 'Stereo'], SUBS = ['Aus', 'Deutsch', 'Deutsch (erzwungen)', 'Englisch'];
/* Quality levels depending on the file: original first, below it only lower levels (transcoding) */
function quals(m) {
  const t = m.tech || [], uhd = t.includes('4K'), all = [['4K', 20], ['1080p', 10], ['720p', 4], ['480p', 2]];
  return [`Original · ${uhd ? '4K · 38 Mbit/s' : '1080p · 12 Mbit/s'}`, ...all.filter(([r]) => uhd || r !== '4K').map(([r, b]) => `${r} · ${b} Mbit/s`)];
}
const ms = v => (v > 0 ? '+' : v < 0 ? '−' : '') + Math.abs(v) + ' ms';
const sleepLeft = p => { if (p.sleep === 'end') return p.m.series ? 'Ende der Folge' : 'Ende des Films'; if (!p.sleep) return 'Aus'; const n = Math.max(1, Math.ceil((p.sleep - Date.now()) / 60000)); return 'noch ' + (n >= 60 ? `${Math.floor(n / 60)} h ${n % 60} Min` : `${n} Min`); };
function setPanel(p) {
  const m = p.m, v = p.sv;
  const row = (k, l, val, ok) => `<div class="crow"${F(k, { ok })}><span class="l">${esc(l)}</span>${val != null ? `<span class="v">${esc(val)}</span>` : ''}<span class="nav">${ic('chevR', 15)}</span></div>`;
  const opt = (k, l, sel, ok) => `<div class="crow${sel ? ' sel' : ''}"${F(k, { ok })}><span class="l">${esc(l)}</span></div>`;
  const stp = (k, l, val, f) => `<div class="crow"${F(k, { key: (d, rep) => d === 'left' || d === 'right' ? (f(d === 'left' ? -1 : 1), renderPlayer(), focus(k), true) : false })}><span class="l">${esc(l)}</span><span class="rv stp"><i>${ic('back', 12)}</i><span class="sv">${esc(val)}</span><i>${ic('chevR', 12)}</i></span></div>`;
  const tog = (k, l, on, set) => `<div class="crow"${F(k, { ok: () => { set(!on); renderPlayer(); focus(k); } })}><span class="l">${esc(l)}</span><span class="rv${on ? ' on' : ''}" style="min-width:56px">${on ? 'An' : 'Aus'}</span></div>`;
  const head = t => `<div class="phd"><div class="pbtn s"${F('pSB', { ok: () => plSub(null) })}>${ic('back', 18)}</div><h3>${esc(t)}</h3></div>`;
  // Dropdown like the season selection (comment 19 Dec): OK opens it, a selection closes it, back only closes the list
  const dd = (k, l, opts, cur, set) => { const open = p.dd === k; return `<div class="cddw"><div class="crow cdd${open ? ' open' : ''}"${F(k, { key: d => open && (d === 'down' ? (focus(k + '_o0'), true) : true), ok: () => { p.dd = open ? null : k; renderPlayer(); focus(open ? k : k + '_o' + cur); } })}><span class="l">${esc(l)}</span><span class="rv cddv">${esc(opts[cur])}<i>${ic('chevD', 12)}</i></span></div>
    ${open ? `<div class="cdl">${opts.map((o, i) => `<div class="cdo${i === cur ? ' sel' : ''}"${F(k + '_o' + i, { key: d => d === 'down' ? (i < opts.length - 1 && focus(k + '_o' + (i + 1)), true) : d === 'up' ? (i > 0 ? focus(k + '_o' + (i - 1)) : focus(k), true) : true, ok: () => { p.dd = null; set(i); renderPlayer(); focus(k); } })}><span>${esc(o)}</span></div>`).join('')}</div>` : ''}</div>`; };
  const ch = (k, t, sel, ok) => `<div class="choice${sel ? ' sel' : ''}"${F(k, { ok })}>${esc(t)}</div>`;
  const cl = (n, a, b) => Math.max(a, Math.min(b, n));
  if (v === 'audio') return head('Audio') + dd('pAt', 'Tonspur', audios(m), p.aud, i => p.aud = i)
    + stp('pAs', 'Verzögerung', ms(p.async), d => p.async = cl(p.async + d * 10, -2000, 2000))
    + dd('pAc', 'Kanäle', CHAN, p.chan, i => p.chan = i);
  if (v === 'sleep') return head('Sleeptimer') + `${opt('pz0', 'Aus', !p.sleep, () => { p.sleep = 0; plSub(null, 'pZz'); })}${opt('pz1', m.series ? 'Ende der Folge' : 'Ende des Films', p.sleep === 'end', () => { p.sleep = 'end'; plSub(null, 'pZz'); })}
    <div class="sec">Eigene Zeit</div>${stp('pzh', 'Stunden', String(p.sh), d => p.sh = cl(p.sh + d, 0, 12))}${stp('pzm', 'Minuten', String(p.sm), d => p.sm = (p.sm + d + 60) % 60)}
    <div class="pill p pfull${p.sh || p.sm ? '' : ' off'}"${F('pzGo', { can: () => !!(p.sh || p.sm), ok: () => { p.sleep = Date.now() + (p.sh * 60 + p.sm) * 60000; plSub(null, 'pZz'); } })}>Timer starten</div>`;
  if (v === 'info') {
    const uhd = (m.tech || []).includes('4K'), hdr = (m.tech || []).find(t => /Dolby Vision|HDR/.test(t));
    const kv = [['Container', 'MKV'], ['Größe', uhd ? '14,2 GB' : '6,8 GB'], ['Dauer', fmt(p.dur)], ['Video', `HEVC · ${uhd ? '3840 × 2160' : '1920 × 1080'}${hdr ? ' · ' + hdr : ''}`], ['Bildrate', '23,976 fps'], ['Farbtiefe', hdr ? '10 Bit · BT.2020' : '8 Bit · BT.709'], ['Bitrate', uhd ? '38 Mbit/s' : '12 Mbit/s'], ['Audio', audios(m).join('\n')], ['Untertitel', SUBS.slice(1).join('\n')], ['Wiedergabe', p.q ? 'Transcoding' : 'Direct Play'], ['Datei', m.title.replace(/ /g, '.') + (m.series ? '.' + (m.ep || '').replace(/[^SF\d]/g, '') : '') + '.mkv']];
    return head('Dateiinfo') + `<div class="pkv">${kv.map(([a, b], i) => `<div${F('pi' + i, {})}><span>${a}</span><b>${esc(b).replace(/\n/g, '<br>')}</b></div>`).join('')}</div>`;
  }
  if (v === 'subs') return head('Untertitel') + `${dd('pUt', 'Spur', SUBS, p.sub, i => p.sub = i)}
    ${stp('pSz', 'Größe', SUBSIZE[p.size], d => p.size = cl(p.size + d, 0, 2))}
    ${stp('pSs', 'Synchronisation', ms(p.ssync), d => p.ssync = cl(p.ssync + d * 100, -10000, 10000))}`;
  return `<h3>Einstellungen</h3>
    ${dd('pQ', 'Qualität', quals(m), p.q, i => p.q = i)}
    ${row('pAu', 'Audio', audios(m)[p.aud].split(' · ')[0], () => plSub('audio', 'pAt'))}
    ${row('pSu', 'Untertitel', SUBS[p.sub], () => plSub('subs', 'pUt'))}
    ${stp('pZo', 'Zoom', ZOOM[p.zoom] === 100 ? 'Original' : ZOOM[p.zoom] + ' %', d => p.zoom = cl(p.zoom + d, 0, ZOOM.length - 1))}
    ${row('pZz', 'Sleeptimer', sleepLeft(p), () => plSub('sleep', p.sleep === 'end' ? 'pz1' : p.sleep ? 'pzh' : 'pz0'))}
    ${tog('pPf', 'Leistungsanzeige', p.perf, x => p.perf = x)}
    ${row('pFi', 'Dateiinfo', null, () => plSub('info', 'pSB'))}`;
}
/* Open a submenu (v) or go back to the overview (v = null), focus on k */
function plSub(v, k) { const p = st.pl, from = p.sv; p.dd = null; p.sv = v; renderPlayer(); focus(k || { audio: 'pAu', sleep: 'pZz', info: 'pFi', subs: 'pSu' }[from] || firstIn($('#ppanel'))); }
const fmt = s => { s = Math.max(0, Math.round(s)); const h = Math.floor(s / 3600), m = Math.floor(s / 60) % 60, x = String(s % 60).padStart(2, '0'); return h ? `${h}:${String(m).padStart(2, '0')}:${x}` : `${m}:${x}`; };
const epNo = m => +((m.ep || '').match(/F(\d+)/) || [0, 1])[1];
function audios(m) {
  const t = m.tech || [], ch = t.includes('Dolby Atmos') ? 'Dolby Atmos' : t.includes('7.1') ? '7.1' : t.includes('5.1') ? '5.1' : 'Stereo';
  return [`Deutsch · ${ch}`, `Englisch · ${ch}`, 'Deutsch · Stereo'];
}

let plT = 0, plHideT = 0, plNextT = 0;
function openPlayer(m, fromStart) {
  const e = m.series && EPS[m.title], dur = (e ? e.min : m.min || 100) * 60;
  st.pl = { m, ret: FK, dur, pos: fromStart || m.prog == null ? 0 : m.prog * dur, playing: true, ui: true, panel: null, seek: null, rep: 0,
    aud: 0, sub: 0, q: 0, size: 1, sv: null, dd: null, cat: 'play', async: 0, ssync: 0, chan: 0, zoom: 3, sleep: 0, sh: 0, sm: 30, perf: false, endT: true, nextOff: false, nextAt: 0 };
  $('#plr').style.pointerEvents = 'auto';
  renderPlayer(); focus('pPlay'); plArmHide();
  clearInterval(plT); plT = setInterval(plTick, 250);
}
function exitPlayer(save = true) {
  const p = st.pl; if (!p) return;
  clearInterval(plT); clearTimeout(plHideT); clearTimeout(plNextT);
  if (save) { const f = p.pos / p.dur, nx = plNext(); if (f > .95 && nx) Object.assign(p.m, { ep: `S${nx.s} · F${nx.n}`, name: nx.name, img: nx.img, prog: 0 }); else if (f > .95) { p.m.prog = null; st.hidden.add(p.m.title); } else p.m.prog = Math.max(.01, f); }
  st.pl = null; $('#plr').innerHTML = ''; $('#plr').style.pointerEvents = 'none';
  renderContent(); renderDlg(); updateBackdrop();
  if (p.ret && el(p.ret)) focus(p.ret); else firstFocus();
}
function plTick() {
  const p = st.pl; if (!p || !p.playing) return;
  p.pos = Math.min(p.dur, p.pos + .25);
  plUpdate();
  const nx = plNext();
  if (nx && p.sleep !== 'end' && !p.nextOff && p.pos >= p.dur - 100 && !p.nextAt) { p.nextAt = Date.now(); renderPlayer(); if (!p.ui) focus('pnGo'); clearTimeout(plNextT); plNextT = setTimeout(() => st.pl && st.pl.nextAt && playNext(), 10000); }
  if (typeof p.sleep === 'number' && p.sleep && Date.now() >= p.sleep) { p.sleep = 0; return exitPlayer(); }
  if (p.pos >= p.dur) { if (nx && p.sleep !== 'end') playNext(); else exitPlayer(); }
}
/* Only the time, bar and intro pill change per tick, the rest stays */
function plUpdate() {
  const p = st.pl, r = $('#plr'); if (!p || !r.firstElementChild) return;
  const pos = p.seek ?? p.pos, f = pos / p.dur;
  r.querySelector('.ptl .fill').style.width = (p.pos / p.dur * 100) + '%';
  r.querySelector('.ptl .knob').style.left = (f * 100) + '%';
  r.querySelector('.ptl .sk').style.width = p.seek != null ? (f * 100) + '%' : '0';
  r.querySelector('.pcur').textContent = fmt(pos);
  r.querySelector('.prem').textContent = '−' + fmt(p.dur - pos);
  const en = r.querySelector('.pend'); if (en) en.textContent = 'Endet um ' + hhmm(new Date(Date.now() + (p.dur - pos) * 1000));
  const pv = r.querySelector('.pprev'); pv.classList.toggle('on', p.seek != null); pv.style.left = `clamp(80px, ${f * 100}%, calc(100% - 80px))`;
  pv.querySelector('em').textContent = fmt(pos); pv.querySelector('img').style.transform = `translateX(${(-f * 66.67).toFixed(2)}%)`;
  const intro = plIntro(), sk = r.querySelector('.pskip');
  if (!!sk !== intro) { renderPlayer(); if (intro && !p.ui) focus('pSkip'); else if (!intro && FK === 'pSkip') { if (p.ui) focus('pPlay'); else FK = null; } }
}
const plIntro = () => { const p = st.pl; return !!(p && p.m.series && p.pos >= 2 && p.pos < 92 && !p.panel && !p.nextAt); };
function plNext() {
  const p = st.pl, e = p && p.m.series && EPS[p.m.title]; if (!e) return null;
  const n = epNo(p.m); return n < e.names.length ? { n: n + 1, name: e.names[n], img: e.imgs[n], s: e.s } : null;
}
function plPrev() {
  const p = st.pl, e = p && p.m.series && EPS[p.m.title]; if (!e) return null;
  const n = epNo(p.m); return n > 1 ? { n: n - 1, name: e.names[n - 2], img: e.imgs[n - 2], s: e.s } : null;
}
// Previous episode (icon button |◀ left of −10 s)
function playPrev() {
  const p = st.pl, pv = plPrev(); if (!pv) return;
  clearTimeout(plNextT);
  Object.assign(p.m, { ep: `S${pv.s} · F${pv.n}`, name: pv.name, img: pv.img, prog: 0 });
  Object.assign(p, { pos: 0, seek: null, nextAt: 0, nextOff: false, playing: true, panel: null });
  renderPlayer(); plShow('pPrevEp');
}
function playNext() {
  const p = st.pl, nx = plNext(); if (!nx) return;
  clearTimeout(plNextT);
  Object.assign(p.m, { ep: `S${nx.s} · F${nx.n}`, name: nx.name, img: nx.img, prog: 0 });
  Object.assign(p, { pos: 0, seek: null, nextAt: 0, nextOff: false, playing: true, panel: null });
  renderPlayer(); plShow(plNext() ? 'pNextEp' : 'pPlay');
}
function playEp(i) {
  const p = st.pl, e = EPS[p.m.title];
  Object.assign(p.m, { ep: `S${e.s} · F${i + 1}`, name: e.names[i], img: e.imgs[i] });
  Object.assign(p, { pos: 0, seek: null, nextAt: 0, nextOff: false, playing: true, panel: null });
  renderPlayer(); plShow('pPlay');
}
function plArmHide() {
  clearTimeout(plHideT);
  plHideT = setTimeout(() => { const p = st.pl; if (p && p.playing && !p.panel && p.seek == null) { p.ui = false; $('#plr .plr').classList.remove('ui'); const k = plIntro() ? 'pSkip' : p.nextAt ? 'pnGo' : null; if (k) focus(k); else { const c = el(FK); if (c) c.classList.remove('fo'); FK = null; } } }, 4000);
}
function plShow(k) {
  const p = st.pl; p.ui = true; $('#plr .plr').classList.add('ui');
  if (k) focus(k); plArmHide();
}
function plToggle() { const p = st.pl; p.playing = !p.playing; renderPlayer(); focus('pPlay'); plArmHide(); }
function plJump(d) { const p = st.pl; p.pos = Math.max(0, Math.min(p.dur - 1, p.pos + d)); plUpdate(); plArmHide(); }
function plSeek(dir, repeat) {
  const p = st.pl; p.rep = repeat ? p.rep + 1 : 0;
  const step = p.rep > 24 ? 120 : p.rep > 10 ? 60 : p.rep > 4 ? 30 : 10;
  p.seek = Math.max(0, Math.min(p.dur - 1, (p.seek ?? p.pos) + (dir === 'left' ? -step : step)));
  plUpdate(); clearTimeout(plHideT);
}
function plCommit() { const p = st.pl; if (p.seek == null) return plToggle(); p.pos = p.seek; p.seek = null; if (p.nextAt && p.pos < p.dur - 100) { p.nextAt = 0; clearTimeout(plNextT); renderPlayer(); focus('pTl'); } plUpdate(); plArmHide(); }
function plPanel(t) { const p = st.pl; p.panel = t; p.sd = false; p.sea = null; clearTimeout(plHideT); renderPlayer(); p.sv = null; renderPlayer(); focus(t === 'eps' ? 'pe' + (epNo(p.m) - 1) : firstIn($('#ppanel'))); }
function plClosePanel() { const p = st.pl, t = p.panel; p.panel = null; renderPlayer(); focus(t === 'eps' ? 'pEps' : 'pSet'); plArmHide(); }

/* Keys in the player. true = handled. */
function plKey(dir, repeat) {
  const p = st.pl;
  if (!p.ui && !p.panel) {
    if (FK === 'pSkip' || FK === 'pnGo' || FK === 'pnOff') {
      if (dir === 'left' || dir === 'right') { if (FK !== 'pSkip') { const nx = findNext(dir); if (nx) focus(nx.dataset.k); return true; } }
      plShow(dir === 'up' ? 'pPlay' : null); if (dir !== 'up') { focus('pTl'); if (dir === 'left' || dir === 'right') plSeek(dir, repeat); } return true;
    }
    if (dir === 'left' || dir === 'right') { plShow('pTl'); plSeek(dir, repeat); return true; }
    plShow('pPlay'); return true;
  }
  if (FK === 'pTl' && (dir === 'left' || dir === 'right')) { plSeek(dir, repeat); return true; }
  if (FK === 'pTl' && p.seek != null) { p.seek = null; plUpdate(); }
  if (FK === 'pTl' && dir === 'down') { focus('pPlay'); plArmHide(); return true; }
  if (!p.panel) plArmHide();
  return false;
}
function plOk() {
  const p = st.pl;
  if (!p.ui && !p.panel && !['pSkip', 'pnGo', 'pnOff'].includes(FK)) { p.playing = !p.playing; renderPlayer(); plShow('pPlay'); return true; }
  if (!p.panel) plArmHide();
  return false;
}
function plBack() {
  const p = st.pl;
  if (p.panel === 'eps' && p.sd) { p.sd = false; renderPlayer(); return focus('pSea'), true; }
  if (p.panel === 'set' && p.dd) { const k = p.dd; p.dd = null; renderPlayer(); return focus(k), true; }
  if (p.panel === 'set' && p.sv) return plSub(null);
  if (p.panel) return plClosePanel();
  if (p.seek != null) { p.seek = null; plUpdate(); plArmHide(); return; }
  if (p.ui && p.playing) { p.ui = false; $('#plr .plr').classList.remove('ui'); clearTimeout(plHideT); const k = plIntro() ? 'pSkip' : p.nextAt ? 'pnGo' : null; if (k) focus(k); else { const c = el(FK); if (c) c.classList.remove('fo'); FK = null; } return; }
  exitPlayer();
}

function renderPlayer() {
  const p = st.pl, m = p.m, nx = plNext(), pv = plPrev(), e = m.series && EPS[m.title];
  const keep = FK;
  const title = m.title, line = m.series ? `${m.ep} · ${m.name}` : [m.year, m.genre, m.fsk].filter(Boolean).join(' · ');
  const sb = (k, icon, ok) => `<div class="pbtn"${F(k, { ok })}>${ic(icon, 22)}</div>`;
  // Previous/next episode: smaller (40 instead of 48), on the center line of the row
  const sbs = (k, icon, ok) => `<div class="pbtn s"${F(k, { ok })}>${ic(icon, 18)}</div>`;
  const tp = (k, t, ok, icon) => `<div class="pill"${F(k, { ok })}>${icon ? `<span class="pic l ${icon}">${ic(icon, 14)}</span>` : ''}${esc(t)}</div>`;
  let panel = '';
  if (p.panel === 'set') panel = setPanel(p);
  if (p.panel === 'eps') {
    const cur = epNo(m) - 1;
    const sn = e.seasons || [e.s], si = p.sea == null ? sn.indexOf(e.s) : p.sea, open = p.sd, nm = sn.map(x => 'Staffel ' + x);
    panel = `<div class="cddw"><div class="sdd${open ? ' open' : ''}"${F('pSea', { key: d => open && (d === 'down' ? (focus('pSea_o0'), true) : d === 'up' || d === 'left' || d === 'right'), ok: () => { p.sd = !open; renderPlayer(); focus(open ? 'pSea' : 'pSea_o' + si); } })}><span>${esc(nm[si])}</span><i>${ic('chevD', 16)}</i></div>
      ${open ? `<div class="cdl">${nm.map((o, i) => `<div class="cdo${i === si ? ' sel' : ''}"${F('pSea_o' + i, { key: d => d === 'down' ? (i < nm.length - 1 && focus('pSea_o' + (i + 1)), true) : d === 'up' ? (i > 0 ? focus('pSea_o' + (i - 1)) : focus('pSea'), true) : true, ok: () => { p.sea = i; p.sd = false; renderPlayer(); focus('pSea'); } })}><span>${esc(o)}</span></div>`).join('')}</div>` : ''}</div>`
      + e.names.map((n, i) => `<div class="hit"${F('pe' + i, { ok: () => playEp(i) })}><div class="th"><img src="${img(e.imgs[i])}" alt="">${si === sn.indexOf(e.s) && i < cur ? '<span class="prog"><i style="width:100%"></i></span>' : ''}</div><div class="tx"><div class="a">${i + 1} · ${esc(n)}</div><div class="b">${si === sn.indexOf(e.s) && i === cur ? 'Läuft' : si === sn.indexOf(e.s) && i < cur ? `${e.min} Min · Gesehen` : `${e.min} Min`}</div></div></div>`).join('');
  }
  $('#plr').innerHTML = `<div class="plr${p.ui ? ' ui' : ''}${p.playing ? '' : ' paused'}${p.panel ? ' pan' : ''}">
    <div class="pv"><img src="${img(m.img)}" alt=""${ZOOM[p.zoom] !== 100 ? ` style="animation:none;transform:scale(${ZOOM[p.zoom] / 100})"` : ''}></div>
    ${p.sub ? `<div class="psub s${p.size}"><span>${p.sub === 3 ? 'The signal came again, just after midnight.' : 'Das Signal kam wieder, kurz nach Mitternacht.'}</span></div>` : ''}
    <div class="pscrim"></div>
    ${p.perf ? perfBox(p) : ''}
    <div class="ptop"><div class="ptl2">${sb('pBack', 'back', () => exitPlayer())}<div><div class="pt">${esc(title)}</div><div class="ps">${esc(line)}</div></div></div><span class="clock">${hhmm(new Date())}</span></div>
    <div class="pbot">
      <div class="pinfo">${m.tech.length ? `<span class="tech">${m.tech.map(t => `<span>${esc(t)}</span>`).join('')}</span>` : ''}</div>
      <div class="ptl"${F('pTl', { ok: plCommit })}><div class="tr"><i class="fill"></i><i class="sk"></i>${m.series ? `<i class="seg" style="left:${2 / p.dur * 100}%;width:${90 / p.dur * 100}%"></i><i class="seg" style="left:${(p.dur - 100) / p.dur * 100}%;right:0"></i>` : ''}</div><span class="knob"></span>
        <div class="pprev"><div class="fr"><img src="${img(m.img)}" alt=""></div><em></em></div></div>
      <div class="ptime"><span class="pcur"></span><span class="pr">${p.endT ? '<span class="pend"></span><span class="pdot">·</span>' : ''}<span class="prem"></span></span></div>
      <div class="prow">${pv ? sbs('pPrevEp', 'prev', playPrev) : ''}${sb('pRw', 'rw', () => plJump(-10))}${sb('pPlay', p.playing ? 'pause' : 'play', plToggle)}${sb('pFf', 'ff', () => plJump(10))}${nx ? sbs('pNextEp', 'next', playNext) : ''}
        <span class="pgap"></span>${e ? tp('pEps', 'Folgen', () => plPanel('eps')) : ''}<span style="flex:1"></span>${sb('pSet', 'gear', () => plPanel('set'))}</div>
    </div>
    ${plIntro() ? `<div class="pill p pskip"${F('pSkip', { ok: () => { p.pos = 92; plUpdate(); plArmHide(); } })}>Intro überspringen</div>` : ''}
    ${p.nextAt && nx ? `<div class="pnext"><div class="pnh"><div class="th"><img src="${img(nx.img)}" alt=""></div><div><div class="pnl">Nächste Folge</div><div class="pnt">${nx.n} · ${esc(nx.name)}</div></div></div>
      <div class="bprog"><i style="animation-duration:${Math.max(.1, 10 - (Date.now() - p.nextAt) / 1000)}s"></i></div>
      <div class="pnb bb"><div class="pill p"${F('pnGo', { ok: playNext })}>Jetzt ansehen</div><div class="pill"${F('pnOff', { ok: () => { p.nextOff = true; p.nextAt = 0; clearTimeout(plNextT); renderPlayer(); plShow('pPlay'); } })}>Abspann</div></div></div>` : ''}
    ${p.panel ? `<div class="ppanel" id="ppanel" data-vs=""><div class="pin">${panel}</div></div>` : ''}
  </div>`;
  plUpdate();
  if (keep && el(keep)) focus(keep);
}

window._st = st; window._fo = focus; // only for the Playwright check

/* Performance display at the top left (made-up values, in the build from ExoPlayer: format, bitrate, buffer, dropped frames) */
function perfBox(p) {
  const m = p.m, uhd = (m.tech || []).includes('4K'), tr = p.q > 0, q = quals(m)[p.q];
  const rows = [['Wiedergabe', tr ? 'Transcoding (HLS)' : 'Direct Play'], ['Video', `HEVC · ${tr ? q.split(' · ')[0] : uhd ? '2160p' : '1080p'}`], ['Bitrate', tr ? q.split(' · ').pop() : uhd ? '38,2 Mbit/s' : '12,1 Mbit/s'],
    ['Audio', `${audios(m)[p.aud]} · ${p.chan ? 'PCM ' + CHAN[p.chan] : 'Durchleitung'}`], ['Puffer', '28 s'], ['Ausgelassen', '0 Frames']];
  return `<div class="pperf">${rows.map(([a, b]) => `<div><span>${a}</span><b>${esc(b)}</b></div>`).join('')}</div>`;
}

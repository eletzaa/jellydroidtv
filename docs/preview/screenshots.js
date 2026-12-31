// Creates the images in docs/images/ from the replica. First run: python3 docs/preview/build.py
const { chromium } = require('playwright');
const path = require('path');
const DIST = 'file://' + path.join(__dirname, 'dist', 'index.html');
const OUT = path.join(__dirname, '..', 'images');
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1400, height: 1000 }, deviceScaleFactor: 2 });
  await p.clock.setFixedTime(new Date('2026-12-05T20:15:00'));
  const errs = []; p.on('pageerror', e => errs.push(e.message));
  const fresh = async (hash = '') => {
    await p.goto(DIST + hash); await p.waitForTimeout(1000);
    await p.evaluate(() => { const s = document.querySelector('#screen'); if (s) { s.style.width = '960px'; s.style.height = '540px'; } });
    await p.waitForTimeout(400);
  };
  const shot = async (n, sel = '#tv') => { await p.waitForTimeout(800); await p.locator(sel).screenshot({ path: path.join(OUT, n + '.jpg'), type: 'jpeg', quality: 85 }); };
  const key = async (k, n = 1) => { for (let i = 0; i < n; i++) { await p.keyboard.press(k); await p.waitForTimeout(250); } };

  await fresh(); await shot('home');
  await fresh(); await p.evaluate(() => selectTab(1)); await shot('discover');
  await fresh(); await p.evaluate(() => openSearch()); await p.waitForTimeout(500); await p.keyboard.type('Ster', { delay: 80 }); await p.waitForTimeout(900); await shot('search');
  await fresh(); await p.evaluate(() => selectTab(1)); await p.waitForTimeout(300); await p.evaluate(() => openDetail(__D.POP[4])); await shot('requests');
  await fresh(); await p.evaluate(() => openDetail(__D.CW[1])); await shot('detail');
  await fresh(); await p.evaluate(() => openPlayer(__D.CW[1])); await p.waitForTimeout(600); await shot('player');
  await fresh(); await key('m'); await shot('sidebar');
  await fresh(); await key('m'); await p.evaluate(() => focus('sEdit')); await key('Enter'); await shot('sidebar-edit');
  await fresh(); await key('m'); await p.evaluate(() => goSide('Ha')); await shot('homeassistant');
  await fresh(); await key('k'); await shot('doorbell');
  await fresh(); await p.evaluate(() => { __D.st.maName = 'Receiver'; openMusic(); }); await shot('music');
  await fresh(); await p.evaluate(() => { Object.assign(__D.UPD, { inst: '1.30', latest: '1.31', news: ['Updates am Fernseher und in der Jellydroid App'] }); pushDlg({ t: 'upd', first: 'uGo' }); }); await shot('update');
  await fresh(); await p.evaluate(() => { openCfg(); cfgPage('phone'); }); await shot('phone');

  await p.setViewportSize({ width: 1300, height: 950 });
  await p.goto(DIST + '#installer'); await p.waitForTimeout(900);
  await p.evaluate(() => { __D.IN.conn = 'ok'; __D.menu(); });
  await p.click('[data-a="mode:full"]'); await p.waitForTimeout(300);
  await p.evaluate(() => _inGo(_IN.flow.indexOf('launcher'))); await p.waitForTimeout(500);
  await shot('installer', '.iwin');
  if (errs.length) console.log(errs);
  await b.close();
})();

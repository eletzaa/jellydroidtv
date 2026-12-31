// Tests the server against the example client. Called by PhoneServerTest: node check.mjs <host:port> <QR secret>
import assert from 'node:assert/strict';
import net from 'node:net';
import crypto from 'node:crypto';
import { pair, session, connect } from './client.mjs';
const [host, secret] = process.argv.slice(2), [h, port] = host.split(':');
const step = async (name, f) => { await f(); console.log('ok', name); }, wait = ms => new Promise(r => setTimeout(r, ms));
let k, s; const ev = [];

await step('Pairing with a QR code', async () => { const r = await pair(host, 'phone-aaaa', 'iPhone', async () => secret, true); assert.equal(r.tv, 'tv-test-1'); assert.equal(r.name, 'Wohnzimmer'); k = r.k; });
await step('QR secret is valid only once', () => assert.rejects(pair(host, 'phone-bbbb', 'x', async () => secret, true), /wrong_code/));
await step('Session and umlauts', async () => { s = await session(host, 'phone-aaaa', k, e => ev.push(e)); assert.deepEqual((await s.call('echo', { t: 'Größe „ä“ 🎬' })).r, { t: 'Größe „ä“ 🎬' }); });
await step('Order with many requests', async () => { const r = await Promise.all(Array.from({ length: 100 }, (_, i) => s.call('echo', { i }))); r.forEach((x, i) => assert.equal(x.r.i, i)); });
await step('Large messages', async () => { assert.equal((await s.call('large')).r.x.length, 100000); assert.equal((await s.call('echo', { x: 'y'.repeat(100000) })).r.x.length, 100000); });
await step('Events', async () => { await s.call('event'); await wait(100); assert.deepEqual(ev.map(e => e.d.n), Array.from({ length: 50 }, (_, i) => i)); });
await step('Error codes', async () => { assert.equal((await s.call('doesnotexist')).e, 'unknown_method'); assert.equal((await s.call('broken')).e, 'failed'); });
await step('Pairing with the code on the page, wrong at first', async () => { const c = (await s.call('code')).r.code; let left; await pair(host, 'phone-bbbb', 'Pixel', async l => { left = l; return l ? c : 'FFFFFFx'; }, false); assert.equal(left, 4); });
await step('Pairing via the notice', async () => { await s.call('close'); await pair(host, 'phone-cccc', 'Pixel', async () => (await s.call('hint')).r.code, false); assert.equal((await s.call('hint')).r.code, null); });
await step('Five wrong codes', () => assert.rejects(pair(host, 'phone-dddd', 'x', async () => 'wrong', false), /wrong_code/));
await step('Aborted pairing closes the notice', async () => {
  const c = await connect(host), e = crypto.createECDH('prime256v1');
  c.send({ t: 'pair', v: 1, id: 'phone-eeee', name: 'x', pk: e.generateKeys().toString('base64'), qr: false }); await c.next();
  assert.match((await s.call('hint')).r.code, /^[0-9A-F]{6}$/); c.close(); await wait(200); assert.equal((await s.call('hint')).r.code, null);
});
await step('Unknown phone', () => assert.rejects(session(host, 'phone-zzzz', k), /unknown_phone/));
await step('Wrong key', async () => { const x = await session(host, 'phone-aaaa', Buffer.alloc(32).toString('base64')); assert.equal((await x.call('echo', {})).ok, false); });
await step('Garbage on the port', async () => {
  for (const d of ['GET / HTTP/1.1\r\n\r\n', '\0'.repeat(9000), 'GET /v1 HTTP/1.1\r\nUpgrade: websocket\r\nSec-WebSocket-Key: eA==\r\n\r\n\x81\xff\x7f\xff\xff\xff\xff\xff\xff\xff\0\0\0\0'])
    await new Promise(r => { const c = net.connect(+port, h, () => c.write(Buffer.from(d, 'latin1'))); c.on('close', r); c.on('error', r); c.resume(); });
  assert.equal((await s.call('echo', { a: 1 })).r.a, 1);
});
await step('Removed on the TV', async () => { ev.length = 0; await s.call('kick'); await wait(300); assert.ok(ev.some(e => e.ev === 'unpaired')); assert.equal(s.raw.ws.readyState, 3); });
process.exit(0);

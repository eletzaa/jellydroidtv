// Prüft den Server gegen den Beispiel-Client. Aufruf durch PhoneServerTest: node pruefen.mjs <host:port> <QR-Geheimnis>
import assert from 'node:assert/strict';
import net from 'node:net';
import crypto from 'node:crypto';
import { pair, session, connect } from './client.mjs';
const [host, secret] = process.argv.slice(2), [h, port] = host.split(':');
const step = async (name, f) => { await f(); console.log('ok', name); }, wait = ms => new Promise(r => setTimeout(r, ms));
let k, s; const ev = [];

await step('Koppeln mit QR-Code', async () => { const r = await pair(host, 'handy-aaaa', 'iPhone', async () => secret, true); assert.equal(r.tv, 'tv-test-1'); assert.equal(r.name, 'Wohnzimmer'); k = r.k; });
await step('QR-Geheimnis gilt nur einmal', () => assert.rejects(pair(host, 'handy-bbbb', 'x', async () => secret, true), /wrong_code/));
await step('Sitzung und Umlaute', async () => { s = await session(host, 'handy-aaaa', k, e => ev.push(e)); assert.deepEqual((await s.call('echo', { t: 'Größe „ä“ 🎬' })).r, { t: 'Größe „ä“ 🎬' }); });
await step('Reihenfolge bei vielen Anfragen', async () => { const r = await Promise.all(Array.from({ length: 100 }, (_, i) => s.call('echo', { i }))); r.forEach((x, i) => assert.equal(x.r.i, i)); });
await step('Große Nachrichten', async () => { assert.equal((await s.call('gross')).r.x.length, 100000); assert.equal((await s.call('echo', { x: 'y'.repeat(100000) })).r.x.length, 100000); });
await step('Ereignisse', async () => { await s.call('ereignis'); await wait(100); assert.deepEqual(ev.map(e => e.d.n), Array.from({ length: 50 }, (_, i) => i)); });
await step('Fehlercodes', async () => { assert.equal((await s.call('gibtsnicht')).e, 'unknown_method'); assert.equal((await s.call('kaputt')).e, 'failed'); });
await step('Koppeln mit Code auf der Seite, erst falsch', async () => { const c = (await s.call('code')).r.code; let left; await pair(host, 'handy-bbbb', 'Pixel', async l => { left = l; return l ? c : 'FFFFFFx'; }, false); assert.equal(left, 4); });
await step('Koppeln über den Hinweis', async () => { await s.call('zu'); await pair(host, 'handy-cccc', 'Pixel', async () => (await s.call('hinweis')).r.code, false); assert.equal((await s.call('hinweis')).r.code, null); });
await step('Fünf falsche Codes', () => assert.rejects(pair(host, 'handy-dddd', 'x', async () => 'falsch', false), /wrong_code/));
await step('Abgebrochene Kopplung schließt den Hinweis', async () => {
  const c = await connect(host), e = crypto.createECDH('prime256v1');
  c.send({ t: 'pair', v: 1, id: 'handy-eeee', name: 'x', pk: e.generateKeys().toString('base64'), qr: false }); await c.next();
  assert.match((await s.call('hinweis')).r.code, /^[0-9A-F]{6}$/); c.close(); await wait(200); assert.equal((await s.call('hinweis')).r.code, null);
});
await step('Unbekanntes Handy', () => assert.rejects(session(host, 'handy-zzzz', k), /unknown_phone/));
await step('Falscher Schlüssel', async () => { const x = await session(host, 'handy-aaaa', Buffer.alloc(32).toString('base64')); assert.equal((await x.call('echo', {})).ok, false); });
await step('Unsinn auf dem Port', async () => {
  for (const d of ['GET / HTTP/1.1\r\n\r\n', '\0'.repeat(9000), 'GET /v1 HTTP/1.1\r\nUpgrade: websocket\r\nSec-WebSocket-Key: eA==\r\n\r\n\x81\xff\x7f\xff\xff\xff\xff\xff\xff\xff\0\0\0\0'])
    await new Promise(r => { const c = net.connect(+port, h, () => c.write(Buffer.from(d, 'latin1'))); c.on('close', r); c.on('error', r); c.resume(); });
  assert.equal((await s.call('echo', { a: 1 })).r.a, 1);
});
await step('Am Fernseher entfernt', async () => { ev.length = 0; await s.call('weg'); await wait(300); assert.ok(ev.some(e => e.ev === 'unpaired')); assert.equal(s.raw.ws.readyState, 3); });
process.exit(0);

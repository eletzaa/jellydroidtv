// Beispiel-Client zur Schnittstelle docs/HANDY-SCHNITTSTELLE.md (Node 22, ohne Pakete).
//   node client.mjs vektoren                       Prüfwerte ausgeben
//   node client.mjs koppeln <host:port> <Code>     koppeln (Code vom Fernseher oder jellydroid://-Link)
//   node client.mjs <host:port> <Befehl> ['{"json":1}']   Befehl schicken, z. B. state
import crypto from 'node:crypto';
import fs from 'node:fs';
import readline from 'node:readline/promises';

const b64 = b => Buffer.from(b).toString('base64'), un64 = s => Buffer.from(s, 'base64');
export const hkdf = (ikm, salt, info) => Buffer.from(crypto.hkdfSync('sha256', ikm, salt, Buffer.from(info), 64));
const hmac = (k, s) => crypto.createHmac('sha256', k).update(s).digest();
const sha = b => crypto.createHash('sha256').update(b).digest();

export function pairKeys(ecdh, own, pkTv) {
  const okm = hkdf(ecdh.computeSecret(pkTv), sha(Buffer.concat([own, pkTv])), 'jellydroid-pair-v1');
  return { kmac: okm.subarray(0, 32), k: okm.subarray(32) };
}
export const proof = (kmac, who, code, phone, tv) => hmac(kmac, `${who}|${code}|${phone}|${tv}`);

const nonce = n => { const b = Buffer.alloc(12); b.writeBigUInt64BE(BigInt(n), 4); return b; };
export const seal = (key, n, text) => { const c = crypto.createCipheriv('aes-256-gcm', key, nonce(n)); return Buffer.concat([c.update(text), c.final(), c.getAuthTag()]); };
export const open = (key, n, data) => { const c = crypto.createDecipheriv('aes-256-gcm', key, nonce(n)); c.setAuthTag(data.subarray(-16)); return Buffer.concat([c.update(data.subarray(0, -16)), c.final()]).toString(); };

/** WebSocket mit einer Warteschlange: next() liefert die nächste Nachricht (Text oder Buffer), null am Ende. */
export function connect(host) {
  const ws = new WebSocket(`ws://${host}/v1`); ws.binaryType = 'arraybuffer';
  const q = [], wait = [];
  const push = v => wait.length ? wait.shift()(v) : q.push(v);
  ws.onmessage = e => push(typeof e.data === 'string' ? e.data : Buffer.from(e.data)); ws.onclose = () => push(null);
  const next = () => q.length ? Promise.resolve(q.shift()) : new Promise(r => wait.push(r));
  return new Promise((ok, no) => { ws.onopen = () => ok({ ws, next, send: o => ws.send(typeof o === 'string' || Buffer.isBuffer(o) ? o : JSON.stringify(o)), close: () => ws.close() }); ws.onerror = () => no(new Error('Keine Verbindung zu ' + host)); });
}

/** codes: Funktion, die (left) => Code liefert. Gibt { tv, name, k } zurück. */
export async function pair(host, phone, name, codes, qr) {
  const c = await connect(host), e = crypto.createECDH('prime256v1'), own = e.generateKeys();
  c.send({ t: 'pair', v: 1, id: phone, name, pk: b64(own), qr });
  const a = JSON.parse(await c.next()); if (a.t !== 'pair') throw new Error(a.e);
  const { kmac, k } = pairKeys(e, own, un64(a.pk));
  for (let left; ;) {
    const code = await codes(left); c.send({ t: 'proof', mac: b64(proof(kmac, 'phone', code, phone, a.id)) });
    const m = await c.next(); if (m == null) throw new Error('getrennt'); const r = JSON.parse(m);
    if (r.t === 'paired') { c.close(); if (!un64(r.mac).equals(proof(kmac, 'tv', code, phone, a.id))) throw new Error('Falscher Fernseher'); return { tv: a.id, name: a.name, k: b64(k) }; }
    if (r.e !== 'wrong_code' || !r.left) { c.close(); throw new Error(r.e); }
    left = r.left;
  }
}

export async function session(host, phone, k, onEvent = () => {}) {
  const c = await connect(host), n = crypto.randomBytes(16);
  c.send({ t: 'hello', v: 1, id: phone, n: b64(n) });
  const a = JSON.parse(await c.next()); if (a.t !== 'hello') throw new Error(a.e);
  const okm = hkdf(un64(k), Buffer.concat([n, un64(a.n)]), 'jellydroid-session-v1'), up = okm.subarray(0, 32), down = okm.subarray(32);
  let out = 0, inp = 0, id = 0; const open_ = new Map();
  (async () => { for (let m; (m = await c.next()) != null;) { const o = JSON.parse(open(down, inp++, m)); if (o.ev) onEvent(o); else { open_.get(o.id)?.(o); open_.delete(o.id); } } for (const f of open_.values()) f({ ok: false, e: 'getrennt' }); })();
  return { raw: c, close: c.close, call: (m, p) => new Promise(r => { open_.set(++id, r); c.send(seal(up, out++, JSON.stringify({ id, m, p }))); }) };
}

export function vectors() {
  const dP = Buffer.alloc(32, 1), dT = Buffer.alloc(32, 2), p = crypto.createECDH('prime256v1'), t = crypto.createECDH('prime256v1');
  p.setPrivateKey(dP); t.setPrivateKey(dT); const pkP = p.getPublicKey(), pkT = t.getPublicKey(), { kmac, k } = pairKeys(p, pkP, pkT);
  const nP = Buffer.alloc(16, 3), nT = Buffer.alloc(16, 4), okm = hkdf(k, Buffer.concat([nP, nT]), 'jellydroid-session-v1'), x = b => b.toString('hex');
  return { privHandy: x(dP), privTV: x(dT), pkHandy: x(pkP), pkTV: x(pkT), Z: x(p.computeSecret(pkT)), Kmac: x(kmac), K: x(k), code: 'A1B2C3', idHandy: 'handy-0001', idTV: 'tv-0001',
    macHandy: x(proof(kmac, 'phone', 'A1B2C3', 'handy-0001', 'tv-0001')), macTV: x(proof(kmac, 'tv', 'A1B2C3', 'handy-0001', 'tv-0001')),
    nHandy: x(nP), nTV: x(nT), schluesselHandyTV: x(okm.subarray(0, 32)), schluesselTVHandy: x(okm.subarray(32)),
    klartext: '{"id":1,"m":"state"}', frameHandyTV0: x(seal(okm.subarray(0, 32), 0, '{"id":1,"m":"state"}')), frameHandyTV1: x(seal(okm.subarray(0, 32), 1, '{"id":1,"m":"state"}')) };
}

if (process.argv[1] === new URL(import.meta.url).pathname) {
  const [a, b, c] = process.argv.slice(2), F = 'handy-test.json', st = fs.existsSync(F) ? JSON.parse(fs.readFileSync(F)) : { id: 'test-' + crypto.randomBytes(8).toString('hex') };
  if (a === 'vektoren') for (const [k, v] of Object.entries(vectors())) console.log(k.padEnd(20), v);
  else if (a === 'koppeln') {
    const link = b.startsWith('jellydroid:') ? new URL(b).searchParams : null, rl = readline.createInterface({ input: process.stdin, output: process.stdout });
    const r = await pair(link ? `${link.get('h')}:${link.get('p')}` : b, st.id, 'Test-Handy', async () => link ? link.get('s') : c ?? (await rl.question('Code vom Fernseher: ')).trim().toUpperCase(), !!link);
    rl.close(); fs.writeFileSync(F, JSON.stringify({ ...st, ...r }), { mode: 0o600 }); console.log('Gekoppelt mit', r.name);
  } else if (a && b) {
    const s = await session(a, st.id, st.k, e => console.log('Ereignis', JSON.stringify(e)));
    console.log(JSON.stringify(await s.call(b, c ? JSON.parse(c) : undefined), null, 1)); if (b !== 'state') s.close(); // state: Ereignisse weiter anzeigen
  } else console.log('Aufruf siehe Kopf der Datei');
}

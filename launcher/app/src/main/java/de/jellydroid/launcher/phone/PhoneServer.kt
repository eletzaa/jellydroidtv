package de.jellydroid.launcher.phone

import org.json.JSONObject
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import javax.crypto.Cipher

/** Fehlercode für die Handy-App (siehe Schnittstelle, Abschnitt 4). */
class PhoneError(val code: String) : Exception(code)

/** Was der Server vom Fernseher braucht. */
interface PhoneHost {
    val tvId: String
    val tvName: String
    fun keyOf(phone: String): ByteArray?
    fun paired(phone: String, name: String, key: ByteArray)
    /** Führt einen Befehl aus. null = leere Antwort. Läuft im Thread der Verbindung. */
    fun handle(phone: String, method: String, p: JSONObject): JSONObject?
}

/** Nimmt Handys im Heimnetz an: Koppeln, Sitzung, Befehle. Ablauf in docs/HANDY-SCHNITTSTELLE.md. Ohne Android-Klassen. */
class PhoneServer(private val host: PhoneHost, private val gate: PairGate, private val log: (String) -> Unit = {}) {
    private class Session(val phone: String, val ws: WebSocketConn, val out: PhoneCrypto.Direction) { @Volatile var ready = false }

    private var server: ServerSocket? = null
    private val sockets = CopyOnWriteArrayList<Socket>()
    private val sessions = CopyOnWriteArrayList<Session>()
    val port get() = server?.localPort ?: 0
    val connected get() = sessions.any { it.ready }

    fun start(): Boolean {
        if (server != null) return true
        val s = PORTS.firstNotNullOfOrNull { p -> runCatching { ServerSocket().apply { reuseAddress = true; bind(java.net.InetSocketAddress(p)) } }.getOrNull() } ?: return false
        server = s
        Thread({
            while (!s.isClosed) {
                val c = try { s.accept() } catch (_: Exception) { if (s.isClosed) break else { Thread.sleep(200); continue } }
                if (sockets.size >= MAX_CONNECTIONS) { runCatching { c.close() }; continue }
                sockets.add(c)
                Thread({
                    try { c.tcpNoDelay = true; serve(WebSocketConn(c)) } catch (e: Exception) { log("Verbindung beendet: ${e.javaClass.simpleName}") }
                    finally { sockets.remove(c) }
                }, "handy").apply { isDaemon = true }.start()
            }
        }, "handy-server").apply { isDaemon = true }.start()
        Thread({ while (!s.isClosed) { try { Thread.sleep(20_000) } catch (_: InterruptedException) { break }; sessions.forEach { it.ws.ping() } } }, "handy-ping").apply { isDaemon = true }.start()
        return true
    }

    fun stop() {
        runCatching { server?.close() }; server = null
        sockets.forEach { runCatching { it.close() } }
    }

    /** Ereignis an alle Handys mit laufender Sitzung. */
    fun broadcast(ev: String, d: JSONObject? = null) {
        val o = JSONObject().put("ev", ev).apply { d?.let { put("d", it) } }.toString()
        sessions.forEach { if (it.ready) send(it, o) }
    }

    /** Handy wurde am Fernseher entfernt. */
    fun kick(phone: String) = sessions.filter { it.phone == phone }.forEach { send(it, "{\"ev\":\"unpaired\"}"); it.ws.close() }

    private fun send(s: Session, json: String) = s.ws.sendBinary { s.out.next(json.toByteArray()) }

    private fun serve(ws: WebSocketConn) {
        try {
            if (ws.handshake() != "/v1") { ws.closeNow(); return }
            val m = ws.read() ?: return
            val o = runCatching { require(m.text); JSONObject(String(m.data)) }.getOrNull()
            val id = o?.optString("id").orEmpty()
            when {
                o == null || !ID.matches(id) || o.optInt("v") != 1 -> error(ws, "bad_request")
                o.optString("t") == "pair" -> pair(ws, o, id)
                o.optString("t") == "hello" -> session(ws, o, id)
                else -> error(ws, "bad_request")
            }
            ws.close()
            // Antwort noch ankommen lassen
            runCatching { ws.timeout(2_000); while (ws.read() != null) Unit }
        } finally { ws.closeNow() }
    }

    private fun error(ws: WebSocketConn, e: String, left: Int? = null) =
        ws.sendText(JSONObject().put("t", "error").put("e", e).apply { left?.let { put("left", it) } }.toString())

    private fun pair(ws: WebSocketConn, o: JSONObject, id: String) {
        val qr = o.optBoolean("qr")
        val name = o.optString("name").filter { !it.isISOControl() }.trim().take(40).ifBlank { "Handy" }
        val own = PhoneCrypto.newKeyPair()
        val (kmac, k) = runCatching { PhoneCrypto.pairKeys(own, PhoneCrypto.unb64(o.getString("pk"))) }.getOrNull() ?: return error(ws, "bad_request")
        gate.begin(ws, qr, name)?.let { return error(ws, it) }
        try {
            ws.sendText(JSONObject().put("t", "pair").put("id", host.tvId).put("name", host.tvName)
                .put("pk", PhoneCrypto.b64(PhoneCrypto.encode(own.public as java.security.interfaces.ECPublicKey))).toString())
            ws.timeout(PairGate.HINT_MS.toInt())
            while (true) {
                val m = ws.read() ?: return
                val mac = runCatching { val p = JSONObject(String(m.data)); require(p.optString("t") == "proof"); PhoneCrypto.unb64(p.getString("mac")) }.getOrNull() ?: return error(ws, "bad_request")
                when (val r = gate.check(ws, qr) { c -> PhoneCrypto.same(mac, PhoneCrypto.proof(kmac, "phone", c, id, host.tvId)) }) {
                    is PairGate.Result.Ok -> {
                        host.paired(id, name, k)
                        ws.sendText(JSONObject().put("t", "paired").put("mac", PhoneCrypto.b64(PhoneCrypto.proof(kmac, "tv", r.code, id, host.tvId))).toString())
                        return
                    }
                    is PairGate.Result.Wrong -> { error(ws, "wrong_code", r.left); if (r.left == 0) return }
                    PairGate.Result.Closed -> return error(ws, "closed")
                }
            }
        } finally { gate.drop(ws) }
    }

    private fun session(ws: WebSocketConn, o: JSONObject, id: String) {
        val key = host.keyOf(id) ?: return error(ws, "unknown_phone")
        val nP = runCatching { PhoneCrypto.unb64(o.getString("n")) }.getOrNull()?.takeIf { it.size == 16 } ?: return error(ws, "bad_request")
        val nT = PhoneCrypto.randomBytes(16)
        val (up, down) = PhoneCrypto.hkdf(key, nP + nT, "jellydroid-session-v1")
        val inp = PhoneCrypto.Direction(up, Cipher.DECRYPT_MODE)
        val s = Session(id, ws, PhoneCrypto.Direction(down, Cipher.ENCRYPT_MODE))
        ws.sendText(JSONObject().put("t", "hello").put("n", PhoneCrypto.b64(nT)).toString())
        sessions.add(s)
        try {
            while (true) {
                val m = ws.read() ?: return
                if (m.text) return
                // Falscher Schlüssel oder veränderte Nachricht: Exception, Verbindung endet
                val q = JSONObject(String(inp.next(m.data)))
                // Zwischenzeitlich entfernt
                if (host.keyOf(id)?.contentEquals(key) != true) return
                if (!s.ready) { s.ready = true; ws.timeout(60_000) }
                val a = JSONObject().put("id", q.opt("id"))
                try {
                    a.put("ok", true).put("r", host.handle(id, q.optString("m"), q.optJSONObject("p") ?: JSONObject()) ?: JSONObject())
                } catch (e: Exception) {
                    a.put("ok", false).put("e", (e as? PhoneError)?.code ?: "failed")
                    if (e !is PhoneError) log("${q.optString("m")} fehlgeschlagen: $e")
                }
                send(s, a.toString())
            }
        } finally { sessions.remove(s) }
    }

    private companion object {
        val PORTS = listOf(8975, 8976, 8977)
        const val MAX_CONNECTIONS = 16
        val ID = Regex("[A-Za-z0-9_-]{8,64}")
    }
}

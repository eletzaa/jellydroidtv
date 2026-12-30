package de.jellydroid.launcher.phone

import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPair
import java.security.spec.ECPrivateKeySpec
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher

class PhoneServerTest {
    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    /** Prüfwerte aus docs/HANDY-SCHNITTSTELLE.md, Abschnitt 5. */
    @Test fun pruefwerte() {
        val v = File("../../docs/HANDY-SCHNITTSTELLE.md").readLines().dropWhile { it != "## 5. Prüfwerte" }
            .mapNotNull { l -> l.split(Regex("\\s+"), 2).takeIf { it.size == 2 }?.let { it[0] to it[1].trim() } }.toMap()
        fun h(k: String) = hex(v.getValue(k))
        val pub = PhoneCrypto.decode(h("pkTV"))
        val priv = KeyFactory.getInstance("EC").generatePrivate(ECPrivateKeySpec(BigInteger(1, h("privTV")), pub.params))
        assertArrayEquals(h("pkTV"), PhoneCrypto.encode(pub))
        val (kmac, k) = PhoneCrypto.pairKeys(KeyPair(pub, priv), h("pkHandy"))
        assertArrayEquals(h("Kmac"), kmac); assertArrayEquals(h("K"), k)
        assertArrayEquals(h("macHandy"), PhoneCrypto.proof(kmac, "phone", v.getValue("code"), v.getValue("idHandy"), v.getValue("idTV")))
        assertArrayEquals(h("macTV"), PhoneCrypto.proof(kmac, "tv", v.getValue("code"), v.getValue("idHandy"), v.getValue("idTV")))
        val (up, down) = PhoneCrypto.hkdf(k, h("nHandy") + h("nTV"), "jellydroid-session-v1")
        assertArrayEquals(h("schluesselHandyTV"), up); assertArrayEquals(h("schluesselTVHandy"), down)
        val d = PhoneCrypto.Direction(up, Cipher.DECRYPT_MODE)
        assertEquals(v["klartext"], String(d.next(h("frameHandyTV0")))); assertEquals(v["klartext"], String(d.next(h("frameHandyTV1"))))
    }

    @Test fun punktNebenDerKurve() {
        val bad = PhoneCrypto.encode(PhoneCrypto.newKeyPair().public as java.security.interfaces.ECPublicKey).also { it[64] = (it[64] + 1).toByte() }
        assertTrue(runCatching { PhoneCrypto.decode(bad) }.isFailure)
    }

    @Test fun codes() {
        var t = 0L
        val g = PairGate { t }
        val a = Any(); val b = Any()
        assertEquals("closed", g.begin(a, true, "A"))
        assertNull(g.begin(a, false, "A")); assertEquals("busy", g.begin(b, false, "B"))
        repeat(4) { assertEquals(4 - it, (g.check(a, false) { false } as PairGate.Result.Wrong).left) }
        assertEquals(0, (g.check(a, false) { false } as PairGate.Result.Wrong).left); assertNull(g.hint)
        // abgelaufen
        assertNull(g.begin(a, false, "A")); t += PairGate.HINT_MS + 1
        assertEquals(PairGate.Result.Closed, g.check(a, false) { true })
        repeat(2) { assertNull(g.begin(a, false, "A")); g.dismissHint() }
        assertEquals("busy", g.begin(a, false, "A"))
        // QR geht trotz Sperre, das Geheimnis gilt einmal
        g.openPage(); val s = g.page!!.secret
        assertNull(g.begin(b, true, "B")); assertTrue(g.check(b, true) { it == s } is PairGate.Result.Ok)
        assertEquals(0, (g.check(b, true) { it == s } as PairGate.Result.Wrong).left)
        t += PairGate.BLOCK_MS + 1; g.closePage()
        assertNull(g.begin(a, false, "A"))
        g.drop(a); assertNull(g.hint)
    }

    /** Echter Server gegen den Beispiel-Client in Node (handy-test/pruefen.mjs). */
    @Test fun gegenNode() {
        val node = runCatching { ProcessBuilder("node", "--version").start().waitFor() }.getOrNull()
        assumeTrue("Node fehlt", node == 0)
        val phones = HashMap<String, ByteArray>()
        val gate = PairGate()
        lateinit var server: PhoneServer
        server = PhoneServer(object : PhoneHost {
            override val tvId = "tv-test-1"; override val tvName = "Wohnzimmer"
            override fun keyOf(phone: String) = synchronized(phones) { phones[phone] }
            override fun paired(phone: String, name: String, key: ByteArray) { synchronized(phones) { phones[phone] = key } }
            override fun handle(phone: String, method: String, p: JSONObject): JSONObject? = when (method) {
                "code" -> { gate.openPage(); JSONObject().put("secret", gate.page!!.secret).put("code", gate.page!!.code) }
                "zu" -> { gate.closePage(); null }
                "hinweis" -> JSONObject().put("code", gate.hint?.code ?: JSONObject.NULL)
                "echo" -> p
                "gross" -> JSONObject().put("x", "ä".repeat(100_000))
                "ereignis" -> { repeat(50) { server.broadcast("test", JSONObject().put("n", it)) }; null }
                "weg" -> { server.kick(phone); null }
                "kaputt" -> error("absichtlich")
                else -> throw PhoneError("unknown_method")
            }
        }, gate)
        assertTrue(server.start())
        try {
            gate.openPage()
            val p = ProcessBuilder("node", "../handy-test/pruefen.mjs", "127.0.0.1:${server.port}", gate.page!!.secret).redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().readText()
            assertTrue(p.waitFor(60, TimeUnit.SECONDS))
            println(out)
            assertEquals(out, 0, p.exitValue())
        } finally { server.stop() }
    }
}

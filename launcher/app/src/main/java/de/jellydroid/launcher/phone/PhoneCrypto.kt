package de.jellydroid.launcher.phone

import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.ECPublicKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Calculations from docs/PHONE-INTERFACE.md. No Android classes, so they can be tested on a computer. */
object PhoneCrypto {
    private val random = SecureRandom()

    fun randomBytes(n: Int) = ByteArray(n).also { random.nextBytes(it) }
    fun b64(b: ByteArray): String = Base64.getEncoder().encodeToString(b)
    fun unb64(s: String): ByteArray = Base64.getDecoder().decode(s)
    /** Secret in the QR code: 16 bytes as base64url, 22 characters. */
    fun secret(): String = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes(16))
    /** Six-character code to type, 0-9 and A-F. */
    fun code(): String = randomBytes(3).joinToString("") { "%02X".format(it) }

    fun hmac(key: ByteArray, data: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(key, "HmacSHA256")); doFinal(data) }

    /** HKDF-SHA256 with 64 bytes of output, split into two keys. */
    fun hkdf(ikm: ByteArray, salt: ByteArray, info: String): Pair<ByteArray, ByteArray> {
        val prk = hmac(salt, ikm)
        val a = hmac(prk, info.toByteArray() + 1)
        return a to hmac(prk, a + info.toByteArray() + 2)
    }

    fun newKeyPair(): KeyPair = KeyPairGenerator.getInstance("EC").run { initialize(ECGenParameterSpec("secp256r1")); generateKeyPair() }

    fun encode(k: ECPublicKey): ByteArray {
        fun fix(i: BigInteger) = i.toByteArray().let { b -> if (b.size > 32) b.copyOfRange(b.size - 32, b.size) else ByteArray(32 - b.size) + b }
        return byteArrayOf(4) + fix(k.w.affineX) + fix(k.w.affineY)
    }

    /** Reads an uncompressed point. Points that are not on the curve are rejected. */
    fun decode(b: ByteArray): ECPublicKey {
        require(b.size == 65 && b[0] == 4.toByte()) { "not a P-256 point" }
        val params = AlgorithmParameters.getInstance("EC").run { init(ECGenParameterSpec("secp256r1")); getParameterSpec(ECParameterSpec::class.java) }
        val x = BigInteger(1, b.copyOfRange(1, 33)); val y = BigInteger(1, b.copyOfRange(33, 65))
        val p = (params.curve.field as java.security.spec.ECFieldFp).p
        require(x < p && y < p && (y * y - (x * x * x + params.curve.a * x + params.curve.b)).mod(p).signum() == 0) { "point not on the curve" }
        return KeyFactory.getInstance("EC").generatePublic(ECPublicKeySpec(ECPoint(x, y), params)) as ECPublicKey
    }

    /** Pairing: (Kmac, K). */
    fun pairKeys(own: KeyPair, pkPhone: ByteArray): Pair<ByteArray, ByteArray> {
        val z = KeyAgreement.getInstance("ECDH").run { init(own.private); doPhase(decode(pkPhone), true); generateSecret() }
        val salt = MessageDigest.getInstance("SHA-256").digest(pkPhone + encode(own.public as ECPublicKey))
        return hkdf(z, salt, "jellydroid-pair-v1")
    }

    fun proof(kmac: ByteArray, who: String, code: String, phone: String, tv: String) = hmac(kmac, "$who|$code|$phone|$tv".toByteArray())
    fun same(a: ByteArray, b: ByteArray) = MessageDigest.isEqual(a, b)

    /** One direction of the session: AES-256-GCM, the nonce is a counter and is not transmitted. */
    class Direction(key: ByteArray, private val mode: Int) {
        private val key = SecretKeySpec(key, "AES")
        private var n = 0L
        fun next(data: ByteArray): ByteArray {
            val iv = ByteArray(12).also { java.nio.ByteBuffer.wrap(it).putLong(4, n++) }
            return Cipher.getInstance("AES/GCM/NoPadding").run { init(mode, key, GCMParameterSpec(128, iv)); doFinal(data) }
        }
    }
}

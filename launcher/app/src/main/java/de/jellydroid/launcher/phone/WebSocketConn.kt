package de.jellydroid.launcher.phone

import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.IOException
import java.net.Socket
import java.security.MessageDigest
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/** Server side of a WebSocket connection (RFC 6455), only what the phone app needs. No Android classes. */
class WebSocketConn(private val socket: Socket) {
    class Message(val text: Boolean, val data: ByteArray)

    private val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
    private val out = socket.getOutputStream()
    private val queue = LinkedBlockingQueue<() -> Pair<Int, ByteArray>>(200)
    @Volatile private var closed = false

    /** Reads the HTTP request and switches to WebSocket. Returns the path, null = not a valid request. */
    fun handshake(): String? {
        socket.soTimeout = 10_000
        val first = readLine() ?: return null
        val headers = HashMap<String, String>()
        while (true) {
            val l = readLine() ?: return null
            if (l.isEmpty()) break
            if (headers.size > 60) return null
            headers[l.substringBefore(':').trim().lowercase()] = l.substringAfter(':', "").trim()
        }
        val key = headers["sec-websocket-key"]
        if (!first.startsWith("GET ") || key == null || headers["upgrade"]?.lowercase() != "websocket") {
            out.write("HTTP/1.1 400 Bad Request\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray()); out.flush()
            return null
        }
        val accept = PhoneCrypto.b64(MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").toByteArray()))
        out.write("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: $accept\r\n\r\n".toByteArray())
        out.flush()
        Thread(::writeLoop, "phone-send").apply { isDaemon = true }.start()
        return first.split(' ').getOrNull(1)?.substringBefore('?')
    }

    fun timeout(ms: Int) { socket.soTimeout = ms }

    /** Next message, null = connection closed. */
    fun read(): Message? {
        var text = false
        var data = ByteArray(0)
        var open = false
        while (true) {
            val b0 = input.readUnsignedByte(); val b1 = input.readUnsignedByte()
            val op = b0 and 15; val fin = b0 and 128 != 0
            if (b0 and 0x70 != 0 || b1 and 128 == 0) throw IOException("invalid frame")
            var len = (b1 and 127).toLong()
            if (len == 126L) len = input.readUnsignedShort().toLong() else if (len == 127L) len = input.readLong()
            if (len < 0 || len + data.size > MAX_IN || op >= 8 && (len > 125 || !fin)) throw IOException("message too large")
            val mask = ByteArray(4).also { input.readFully(it) }
            val part = ByteArray(len.toInt()).also { input.readFully(it) }
            for (i in part.indices) part[i] = (part[i].toInt() xor mask[i and 3].toInt()).toByte()
            when (op) {
                8 -> { send { 8 to part.copyOf(minOf(2, part.size)) }; return null }
                9 -> send { 10 to part }
                10 -> Unit
                0, 1, 2 -> {
                    if ((op == 0) != open) throw IOException("wrong order")
                    if (op != 0) text = op == 1
                    open = true; data += part
                    if (fin) return Message(text, data)
                }
                else -> throw IOException("unknown frame")
            }
        }
    }

    fun sendText(s: String) = send { 1 to s.toByteArray() }
    /** [make] only runs when sending so the encryption counter matches the order. */
    fun sendBinary(make: () -> ByteArray) = send { 2 to make() }
    fun ping() = send { 9 to ByteArray(0) }

    private fun send(frame: () -> Pair<Int, ByteArray>) {
        // If the phone cannot keep up, the connection is dead
        if (!closed && !queue.offer(frame)) closeNow()
    }

    private fun writeLoop() {
        try {
            while (true) {
                val f = queue.poll(500, TimeUnit.MILLISECONDS)
                if (f == null) { if (closed) break else continue }
                val (op, d) = f()
                val head = when {
                    d.size < 126 -> byteArrayOf((128 or op).toByte(), d.size.toByte())
                    d.size < 65536 -> byteArrayOf((128 or op).toByte(), 126, (d.size shr 8).toByte(), d.size.toByte())
                    else -> byteArrayOf((128 or op).toByte(), 127, 0, 0, 0, 0, (d.size shr 24).toByte(), (d.size shr 16).toByte(), (d.size shr 8).toByte(), d.size.toByte())
                }
                out.write(head + d); out.flush()
                // The phone disconnects itself after the goodbye, reading times out at the latest
                if (op == 8) { socket.soTimeout = 2_000; return }
            }
        } catch (_: Exception) { /* disconnected */ }
        closeNow()
    }

    /** Sends what is still pending and then disconnects. */
    fun close() { send { 8 to byteArrayOf(3, 0xE8.toByte()) }; closed = true }
    fun closeNow() { closed = true; runCatching { socket.close() } }

    private fun readLine(): String? {
        val sb = StringBuilder()
        while (true) {
            val c = input.read()
            if (c < 0 || sb.length > 4096) return null
            if (c == '\n'.code) return sb.toString().trimEnd('\r')
            sb.append(c.toChar())
        }
    }

    private companion object { const val MAX_IN = 256 * 1024L }
}

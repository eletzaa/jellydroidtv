package de.jellydroid.launcher.music

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.jellydroid.launcher.home.HaEntity
import de.jellydroid.launcher.home.HaPrefs
import de.jellydroid.launcher.home.HomeAssistant
import org.json.JSONObject

/**
 * Musik über den Receiver (Konfiguration › Home Assistant › Receiver). Spielt er etwas (playing/paused),
 * zeigt die Leiste die Musik-Kapsel; der Cover-Knopf öffnet den Vollbild-Player.
 */
object Music {
    /** Vollbild-Player offen. */
    var fullscreen by mutableStateOf(false)

    private fun HaEntity.playing() = state == "playing" || state == "paused"

    /**
     * Eintrag, über den gerade Musik läuft, sonst null. Nur mit „Musikplayer in Jellydroid“ (Music Assistant).
     * 1. Spielt der gewählte Music-Assistant-Player: der (Titel, Spulen, Qualität).
     * 2. Rückfall für Wiedergabe direkt am Receiver (z. B. Tidal Connect): der Receiver, aber nur wenn
     *    sein Eingang nicht der TV-Eingang ist (sonst meldet er „playing“ mit dem TV-Namen). Ohne Spulen und Chips.
     */
    fun active(context: Context): HaEntity? {
        val prefs = HaPrefs(context)
        if (!prefs.maUse) return null
        maEntity(prefs)?.takeIf { it.playing() && !it.onTvInput(prefs) && it.title.isNotBlank() }?.let { return it }
        val r = prefs.activeReceiver.ifBlank { return null }.let { HomeAssistant.states[it] } ?: return null
        if (!r.playing() || r.onTvInput(prefs)) return null
        val src = r.attrs.optString("source")
        if (r.title.isBlank() || r.title.equals(src, ignoreCase = true) || r.title.equals("URL Stream", ignoreCase = true)) return null
        return r
    }

    /**
     * Music-Assistant-Eintrag: der gewählte, sonst der mit dem Namen des Receivers, sonst einer, der gerade spielt.
     * (Ein frisch aktivierter Eintrag soll auch ohne erneute Einrichtung funktionieren.)
     */
    private fun maEntity(prefs: HaPrefs): HaEntity? {
        prefs.maPlayer.takeIf { it.isNotBlank() }?.let { id -> HomeAssistant.states[id]?.let { return it } }
        val all = HomeAssistant.states.values.filter { it.isMusicAssistant }
        val rName = prefs.receiver.takeIf { it.isNotBlank() }?.let { HomeAssistant.states[it]?.name }
        return all.firstOrNull { rName != null && it.name.equals(rName, ignoreCase = true) }
            ?: all.firstOrNull { it.playing() && !it.onTvInput(prefs) && it.title.isNotBlank() }
    }

    /**
     * Steht der Eintrag auf dem TV-Eingang des Receivers? Dann meldet er „playing“ mit dem TV-Namen als Titel.
     * Music Assistant und HEOS kennzeichnen Eingänge mit media_content_id „inputs/…“.
     */
    fun HaEntity.onTvInput(prefs: HaPrefs): Boolean {
        if (attrs.optString("media_content_id").startsWith("inputs/")) return true
        val src = attrs.optString("source")
        val tvIn = prefs.receiverSource
        return if (tvIn.isNotBlank()) src.equals(tvIn, ignoreCase = true) else TV_INPUT.containsMatchIn(src)
    }

    private val TV_INPUT = Regex("^(tv|hdmi|game|cbl|sat|blu|dvd|media player|aux)", RegexOption.IGNORE_CASE)

    val HaEntity.isMusicAssistant get() = attrs.has("mass_player_type")
    /**
     * HA-Merkmal SEEK (2): HEOS und Denon/Marantz können nicht spulen. Music Assistant meldet SEEK immer,
     * zeigt aber auch fremde Wiedergabe (z. B. Spotify Connect direkt am Gerät); spulen kann es nur
     * seine eigene Warteschlange, also nur wenn deren aktueller Titel der laufende ist.
     */
    val HaEntity.canSeek get() =
        if (isMusicAssistant) maOwn[id + "|" + title] == true
        else (attrs.optLong("supported_features", 0L) and 2L) != 0L

    /** Player|Titel, bei denen die Musik-Assistant-Warteschlange selbst spielt. */
    private val maOwn = mutableStateMapOf<String, Boolean>()

    /** Qualität aus Music Assistant (get_queue), je Player und Titel. */
    val maQuality = mutableStateMapOf<String, List<String>>()
    private val maAsked = HashSet<String>()

    fun loadQuality(e: HaEntity) {
        if (!e.isMusicAssistant) return
        val key = e.id + "|" + e.title
        if (!maAsked.add(key)) return
        HomeAssistant.callWithResponse("music_assistant", "get_queue", e.id) { resp ->
            val cur = resp?.optJSONObject(e.id)?.optJSONObject("current_item")
            // Nur, wenn die eigene Warteschlange wirklich diesen Titel spielt (sonst alte Werte eines früheren Titels)
            val name = cur?.optString("name").orEmpty()
            if (cur == null || !name.contains(e.title, ignoreCase = true)) return@callWithResponse
            maOwn[key] = true
            val q = cur.optJSONObject("stream_details")?.let { qualityOf(it) }.orEmpty()
            if (q.isNotEmpty()) maQuality[key] = q
        }
    }

    fun prev(e: HaEntity) = HomeAssistant.call("media_player", "media_previous_track", e.id)
    fun next(e: HaEntity) = HomeAssistant.call("media_player", "media_next_track", e.id)
    fun playPause(e: HaEntity) {
        // Sofort umschalten, HA bestätigt gleich danach
        HomeAssistant.states[e.id] = e.copy(state = if (e.state == "playing") "paused" else "playing")
        HomeAssistant.call("media_player", "media_play_pause", e.id)
    }
    fun seek(e: HaEntity, posSec: Double) =
        HomeAssistant.call("media_player", "media_seek", e.id, JSONObject().put("seek_position", posSec.coerceAtLeast(0.0)))

    val HaEntity.title get() = attrs.optString("media_title").ifBlank { attrs.optString("media_channel") }
    val HaEntity.artist get() = listOf(attrs.optString("media_artist"), attrs.optString("media_album_artist")).firstOrNull { it.isNotBlank() } ?: ""
    fun HaEntity.cover(context: Context) = HomeAssistant.pictureUrl(context, attrs.optString("entity_picture"))
    val HaEntity.durationSec get() = attrs.optDouble("media_duration", 0.0).takeIf { !it.isNaN() } ?: 0.0

    /** Aktuelle Position in Sekunden (HA meldet sie nur bei Änderungen, dazwischen hochrechnen). */
    fun HaEntity.positionSec(nowMs: Long = System.currentTimeMillis()): Double {
        val pos = attrs.optDouble("media_position", 0.0).takeIf { !it.isNaN() } ?: 0.0
        if (state != "playing") return pos
        val at = attrs.optString("media_position_updated_at").ifBlank { return pos }
        val t = runCatching { java.time.OffsetDateTime.parse(at).toInstant().toEpochMilli() }.getOrNull() ?: return pos
        val p = pos + (nowMs - t) / 1000.0
        return if (durationSec > 0) p.coerceIn(0.0, durationSec) else p.coerceAtLeast(0.0)
    }

    /**
     * Qualitäts-Chips (Format zuerst). Nicht jeder Receiver meldet Format oder Bitrate (HEOS z. B. nicht):
     * fehlt es, gibt es keine Chips statt geratener Werte.
     */
    fun HaEntity.quality(): List<String> = maQuality[id + "|" + title] ?: qualityOf(attrs)

    private fun qualityOf(attrs: JSONObject): List<String> {
        fun s(vararg keys: String) = keys.firstNotNullOfOrNull { k -> attrs.opt(k)?.toString()?.takeIf { it.isNotBlank() && it != "null" && it != "0" } }
        val format = s("audio_format", "media_format", "codec", "audio_codec", "content_type")?.uppercase() ?: return emptyList()
        val bits = s("bit_depth", "bits_per_sample")?.let { "$it Bit" }
        val rate = s("sample_rate", "samplerate")?.toDoubleOrNull()?.let { r ->
            val k = if (r > 1000) r / 1000 else r
            (if (k % 1.0 == 0.0) k.toInt().toString() else String.format(java.util.Locale.GERMANY, "%.1f", k)) + " kHz"
        }
        val br = s("bitrate", "bit_rate")?.toDoubleOrNull()?.let { b ->
            val kbit = if (b > 10_000) b / 1000 else b
            if (kbit >= 1000) String.format(java.util.Locale.GERMANY, "%.1f Mbit/s", kbit / 1000) else "${kbit.toInt()} kbit/s"
        }
        return listOfNotNull(format, bits, rate, br)
    }

    fun mmss(sec: Double): String {
        val t = sec.toLong().coerceAtLeast(0)
        return if (t >= 3600) String.format("%d:%02d:%02d", t / 3600, t / 60 % 60, t % 60) else String.format("%d:%02d", t / 60, t % 60)
    }
}

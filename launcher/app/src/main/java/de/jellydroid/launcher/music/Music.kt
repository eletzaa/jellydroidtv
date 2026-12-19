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
     * Eintrag, über den gerade Musik läuft, sonst null.
     * Entscheidend ist der Eingang des Receivers: Steht er auf dem TV-Eingang aus der Konfiguration
     * (z. B. TV Audio), läuft keine Musik, auch wenn HA dort „playing“ und den TV-Namen meldet.
     * Läuft dieselbe Musik zusätzlich über einen besseren Eintrag (Music Assistant oder HEOS mit
     * Position/Spulen), werden Titel, Zeitleiste und Knöpfe von dort genommen.
     */
    fun active(context: Context): HaEntity? {
        val prefs = HaPrefs(context)
        val id = prefs.activeReceiver.ifBlank { return null }
        val r = HomeAssistant.states[id] ?: return null
        if (!r.playing()) return null
        val src = r.attrs.optString("source")
        val tvIn = prefs.receiverSource
        if (tvIn.isNotBlank() && src.equals(tvIn, ignoreCase = true)) return null
        if (tvIn.isBlank() && TV_INPUT.containsMatchIn(src)) return null
        companion(r)?.let { return it }
        // Spielt Music Assistant über HEOS, meldet der Receiver oft nur „URL Stream“ o. Ä. als Titel:
        // dann den spielenden Music-Assistant-Player nehmen
        HomeAssistant.states.values.firstOrNull { it.domain == "media_player" && it.isMusicAssistant && it.playing() && it.title.isNotBlank() }?.let { return it }
        if (r.title.isBlank() || r.title.equals(src, ignoreCase = true) || r.title.equals("URL Stream", ignoreCase = true)) return null
        return r
    }

    private val TV_INPUT = Regex("^(tv|hdmi|game|cbl|sat|blu|dvd|media player|aux)", RegexOption.IGNORE_CASE)

    /** Anderer media_player mit demselben Titel; bevorzugt Music Assistant, dann Spulen, dann Position. */
    private fun companion(r: HaEntity): HaEntity? =
        HomeAssistant.states.values
            .filter { it.id != r.id && it.domain == "media_player" && it.playing() && it.title.equals(r.title, ignoreCase = true) }
            .maxByOrNull { (if (it.isMusicAssistant) 4 else 0) + (if (it.canSeek) 2 else 0) + (if (it.durationSec > 0) 1 else 0) }
            ?.takeIf { it.isMusicAssistant || it.canSeek || (it.durationSec > 0 && r.durationSec <= 0) }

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

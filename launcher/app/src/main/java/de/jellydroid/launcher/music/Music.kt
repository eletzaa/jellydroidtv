package de.jellydroid.launcher.music

import android.content.Context
import androidx.compose.runtime.getValue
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

    /** Receiver-Eintrag, wenn darüber gerade Musik läuft oder pausiert ist, sonst null. */
    fun active(context: Context): HaEntity? {
        val id = HaPrefs(context).activeReceiver.ifBlank { return null }
        val e = HomeAssistant.states[id] ?: return null
        return e.takeIf { it.state == "playing" || it.state == "paused" }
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
    fun HaEntity.quality(): List<String> {
        fun s(vararg keys: String) = keys.firstNotNullOfOrNull { k -> attrs.opt(k)?.toString()?.takeIf { it.isNotBlank() && it != "null" } }
        val format = s("audio_format", "media_format", "codec", "audio_codec")?.uppercase() ?: return emptyList()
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

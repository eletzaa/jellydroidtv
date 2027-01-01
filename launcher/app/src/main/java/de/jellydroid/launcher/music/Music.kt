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
 * Music via the receiver (configuration › Home Assistant › Receiver). If it plays something (playing/paused),
 * the bar shows the music capsule; the cover button opens the full screen player.
 */
object Music {
    /** Full screen player open. */
    var fullscreen by mutableStateOf(false)

    private fun HaEntity.playing() = state == "playing" || state == "paused"

    /**
     * Entry that music is currently playing through, otherwise null. There is one player: the receiver (HEOS) from the configuration.
     * The pill appears if it plays and is not on an input of the receiver (TV, Xbox …).
     * If Music Assistant itself plays on this receiver, seeking and quality come from there.
     */
    fun active(context: Context): HaEntity? {
        val prefs = HaPrefs(context)
        val r = prefs.activeReceiver.ifBlank { return null }.let { HomeAssistant.states[it] } ?: return null
        if (!r.playing() || r.onTvInput()) return null
        HomeAssistant.musicAssistantOf(r.id)
            ?.takeIf { it.isMusicAssistant && it.playing() && !it.onTvInput() && it.title.isNotBlank() }
            ?.let { return it }
        if (r.title.isBlank() || r.title.equals("URL Stream", ignoreCase = true)) return null
        return r
    }


    /**
     * Is the entry on an input of the receiver (TV, Xbox …)? Then it reports "playing" with the TV name as title.
     * Music Assistant and HEOS mark inputs with media_content_id "inputs/…".
     */
    fun HaEntity.onTvInput(): Boolean = attrs.optString("media_content_id").startsWith("inputs/")

    val HaEntity.isMusicAssistant get() = attrs.has("mass_player_type")
    /**
     * HA feature SEEK (2): HEOS and Denon/Marantz cannot seek. Music Assistant always reports SEEK
     * but also shows foreign playback (e.g. Spotify Connect directly on the device); it can only seek
     * its own queue, i.e. only if the queue's current title is the one playing.
     */
    val HaEntity.canSeek get() =
        if (isMusicAssistant) maOwn[id + "|" + title] == true
        else (attrs.optLong("supported_features", 0L) and 2L) != 0L

    /** Player|title for which the Music Assistant queue itself is playing. */
    private val maOwn = mutableStateMapOf<String, Boolean>()

    /** Quality from Music Assistant (get_queue), per player and title. */
    val maQuality = mutableStateMapOf<String, List<String>>()
    private val maAsked = HashSet<String>()

    fun loadQuality(e: HaEntity) {
        if (!e.isMusicAssistant) return
        val key = e.id + "|" + e.title
        if (!maAsked.add(key)) return
        HomeAssistant.callWithResponse("music_assistant", "get_queue", e.id) { resp ->
            val cur = resp?.optJSONObject(e.id)?.optJSONObject("current_item")
            // Only if the own queue really plays this title (otherwise stale values of an earlier title)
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
        // Switch immediately, HA confirms right after
        HomeAssistant.states[e.id] = e.copy(state = if (e.state == "playing") "paused" else "playing")
        HomeAssistant.call("media_player", "media_play_pause", e.id)
    }
    fun seek(e: HaEntity, posSec: Double) =
        HomeAssistant.call("media_player", "media_seek", e.id, JSONObject().put("seek_position", posSec.coerceAtLeast(0.0)))

    val HaEntity.title get() = attrs.optString("media_title").ifBlank { attrs.optString("media_channel") }
    val HaEntity.artist get() = listOf(attrs.optString("media_artist"), attrs.optString("media_album_artist")).firstOrNull { it.isNotBlank() } ?: ""
    fun HaEntity.cover(context: Context) = HomeAssistant.pictureUrl(context, attrs.optString("entity_picture"))
    val HaEntity.durationSec get() = attrs.optDouble("media_duration", 0.0).takeIf { !it.isNaN() } ?: 0.0

    /** Current position in seconds (HA only reports it on changes, extrapolate in between). */
    fun HaEntity.positionSec(nowMs: Long = System.currentTimeMillis()): Double {
        val pos = attrs.optDouble("media_position", 0.0).takeIf { !it.isNaN() } ?: 0.0
        if (state != "playing") return pos
        val at = attrs.optString("media_position_updated_at").ifBlank { return pos }
        val t = runCatching { java.time.OffsetDateTime.parse(at).toInstant().toEpochMilli() }.getOrNull() ?: return pos
        val p = pos + (nowMs - t) / 1000.0
        return if (durationSec > 0) p.coerceIn(0.0, durationSec) else p.coerceAtLeast(0.0)
    }

    /**
     * Quality chips (format first). Not every receiver reports format or bitrate (HEOS e.g. does not):
     * if missing, there are no chips instead of guessed values.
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

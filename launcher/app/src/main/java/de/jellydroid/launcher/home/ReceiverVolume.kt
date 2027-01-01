package de.jellydroid.launcher.home

import android.content.Context
import android.os.SystemClock
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Volume of the receiver while it plays the sound of the TV. Android then always reports 100 % for the TV itself
 * and ignores a fixed value, only the steps reach the receiver via HDMI.
 */
object ReceiverVolume {
    data class Level(val id: String, val percent: Int, val muted: Boolean)

    /** Value just set: Home Assistant confirms it with a delay, until then it counts. */
    private var wanted: Int? = null
    private var wantedUntil = 0L

    /** null if no receiver is set up, it is off or it is on another input. */
    fun current(context: Context): Level? {
        val p = HaPrefs(context)
        if (!p.configured || p.receiver.isBlank() || HomeAssistant.status != HaStatus.Ready) return null
        val l = receiverLevel(HomeAssistant.powerPlayer(p)?.let { HomeAssistant.states[it] }, p.receiverSource) ?: return null
        return wanted?.takeIf { SystemClock.elapsedRealtime() < wantedUntil }?.let { l.copy(percent = it) } ?: l
    }

    fun set(l: Level, percent: Int) {
        wanted = percent
        wantedUntil = SystemClock.elapsedRealtime() + 1_500
        HomeAssistant.call("media_player", "volume_set", l.id, JSONObject().put("volume_level", percent / 100.0))
    }

    fun mute(l: Level, on: Boolean) = HomeAssistant.call("media_player", "volume_mute", l.id, JSONObject().put("is_volume_muted", on))
}

internal fun receiverLevel(e: HaEntity?, tvSource: String): ReceiverVolume.Level? {
    if (e == null || !e.available || e.state == "off" || !onTvSource(e, tvSource)) return null
    val v = e.attrs.optDouble("volume_level").takeIf { it.isFinite() } ?: return null
    return ReceiverVolume.Level(e.id, (v * 100).roundToInt().coerceIn(0, 100), e.attrs.optBoolean("is_volume_muted"))
}

/** Is the receiver on the input of the TV? */
internal fun onTvSource(e: HaEntity, tvSource: String) = tvSource.isNotBlank() && e.attrs.optString("source").equals(tvSource, ignoreCase = true)

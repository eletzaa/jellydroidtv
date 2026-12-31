package de.jellydroid.launcher.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import de.jellydroid.launcher.music.Music.onTvInput
import de.jellydroid.launcher.music.Music.title
import org.json.JSONObject

/**
 * Switches the receiver with the TV (configuration › Home Assistant › "Receiver automatisch ein/aus").
 * TV on: switch the receiver on and select the TV's input. If music is already playing there, nothing happens.
 * TV off: switch the receiver off, but only if it is on the TV's input.
 * Otherwise it stays unchanged: some TVs mute it themselves when switching off (not via
 * Home Assistant), which is undone right away. An older mute stays.
 *
 * Log: adb logcat -s JellydroidReceiver
 */
object ReceiverPower {
    private const val TAG = "JellydroidReceiver"
    private val main = Handler(Looper.getMainLooper())
    private var registered = false
    private var job = 0
    /** When the receiver was last muted and when the TV went off (elapsedRealtime, 0 = never). */
    private var mutedAt = 0L
    private var offAt = 0L

    private fun muted(e: HaEntity) = e.attrs.optBoolean("is_volume_muted")

    fun register(context: Context) {
        if (registered) return
        registered = true
        val app = context.applicationContext
        HomeAssistant.onChange = { old, new -> if (new.domain == "media_player" && !muted(old) && muted(new)) onMuted(app, new) }
        val filter = IntentFilter().apply { addAction(Intent.ACTION_SCREEN_ON); addAction(Intent.ACTION_SCREEN_OFF) }
        app.registerReceiver(object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                when (i.action) {
                    Intent.ACTION_SCREEN_ON -> tvOn(app)
                    Intent.ACTION_SCREEN_OFF -> tvOff(app)
                }
            }
        }, filter)
    }

    private fun onMuted(context: Context, e: HaEntity) {
        val p = HaPrefs(context)
        if (!p.receiverAuto || p.receiver.isBlank() || e.id != HomeAssistant.powerPlayer(p)) return
        mutedAt = SystemClock.elapsedRealtime()
        // If the mute only arrived after switching off, undo it here
        if (offAt > 0 && !onTvSource(p, e)) unmuteAfterOff(e)
    }

    private fun unmuteAfterOff(e: HaEntity) {
        if (!muted(e) || !mutedByTvOff(mutedAt, offAt)) return
        Log.i(TAG, "TV off: undoing the mute of ${e.id}")
        mutedAt = 0
        HomeAssistant.call("media_player", "volume_mute", e.id, JSONObject().put("is_volume_muted", false))
    }

    private fun onTvSource(p: HaPrefs, e: HaEntity) =
        p.receiverSource.isNotBlank() && e.attrs.optString("source").equals(p.receiverSource, ignoreCase = true)

    fun tvOn(context: Context) {
        offAt = 0
        val app = context.applicationContext
        val p = HaPrefs(app)
        if (!p.receiverAuto || p.receiver.isBlank() || !p.configured) return
        val my = ++job
        // After waking up the old connection is often dead without being reported yet: reconnect
        HomeAssistant.restart(app)
        val until = SystemClock.elapsedRealtime() + 90_000
        fun attempt() {
            if (my != job) return
            if (HomeAssistant.status == HaStatus.Ready) switchOn(app, my)
            else if (SystemClock.elapsedRealtime() < until) main.postDelayed({ attempt() }, 500)
            else Log.w(TAG, "TV on: no connection to Home Assistant")
        }
        main.postDelayed({ attempt() }, 500)
    }

    private fun switchOn(context: Context, my: Int) {
        val p = HaPrefs(context)
        val id = HomeAssistant.powerPlayer(p) ?: run { Log.w(TAG, "No media player with on/off for ${p.receiver}"); return }
        val source = p.receiverSource
        if (HomeAssistant.states[id]?.let { it.state != "off" && it.available } == true && musicPlaying(p)) {
            Log.i(TAG, "TV on: music is playing on $id, changing nothing")
            return
        }
        Log.i(TAG, "TV on: switching on $id, input $source")
        HomeAssistant.call("media_player", "turn_on", id)
        if (source.isBlank()) return
        fun select() = HomeAssistant.call("media_player", "select_source", id, JSONObject().put("source", source))
        // Some receivers only accept the input once they are awake: retry once later
        main.postDelayed({ if (my == job) select() }, 2_500)
        main.postDelayed({
            if (my == job && HomeAssistant.states[id]?.attrs?.optString("source") != source && !musicPlaying(p)) select()
        }, 8_000)
    }

    private fun musicPlaying(p: HaPrefs): Boolean {
        val r = HomeAssistant.states[p.receiver] ?: return false
        return r.state == "playing" && r.title.isNotBlank() && !r.onTvInput()
    }

    fun tvOff(context: Context) {
        val p = HaPrefs(context.applicationContext)
        job++
        offAt = SystemClock.elapsedRealtime()
        if (!p.receiverAuto || p.receiver.isBlank()) return
        val id = HomeAssistant.powerPlayer(p) ?: return
        val e = HomeAssistant.states[id] ?: return
        if (e.state == "off" || !e.available) return
        if (!onTvSource(p, e)) {
            Log.i(TAG, "TV off: $id stays on (input ${e.attrs.optString("source")})")
            unmuteAfterOff(e)
            return
        }
        Log.i(TAG, "TV off: switching off $id")
        HomeAssistant.call("media_player", "turn_off", id)
    }
}

/** A mute belongs to switching off if the two are at most this far apart. */
private const val MUTE_WINDOW_MS = 5_000L

internal fun mutedByTvOff(mutedAt: Long, offAt: Long) =
    mutedAt > 0 && offAt > 0 && kotlin.math.abs(offAt - mutedAt) <= MUTE_WINDOW_MS

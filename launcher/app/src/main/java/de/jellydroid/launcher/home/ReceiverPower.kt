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
 * Receiver mit dem Fernseher schalten (Konfiguration › Home Assistant › Receiver automatisch ein/aus).
 * Fernseher an: Receiver einschalten und Eingang des Fernsehers wählen. Läuft dort schon Musik, passiert nichts.
 * Fernseher aus: Receiver ausschalten, aber nur, wenn er auf dem Eingang des Fernsehers steht.
 * Sonst bleibt er unverändert: Manche Fernseher schalten ihn beim Ausschalten selbst stumm (nicht über
 * Home Assistant), das wird sofort zurückgenommen. Eine ältere Stummschaltung bleibt.
 *
 * Protokoll: adb logcat -s JellydroidReceiver
 */
object ReceiverPower {
    private const val TAG = "JellydroidReceiver"
    private val main = Handler(Looper.getMainLooper())
    private var registered = false
    private var job = 0
    /** Wann der Receiver zuletzt stumm wurde und wann der Fernseher ausging (elapsedRealtime, 0 = nie). */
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
        // Kam die Stummschaltung erst nach dem Ausschalten an, hier zurücknehmen
        if (offAt > 0 && !onTvSource(p, e)) unmuteAfterOff(e)
    }

    private fun unmuteAfterOff(e: HaEntity) {
        if (!muted(e) || !mutedByTvOff(mutedAt, offAt)) return
        Log.i(TAG, "Fernseher aus: Stummschaltung von ${e.id} zurücknehmen")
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
        // Nach dem Aufwachen ist die alte Verbindung oft tot, ohne dass es schon gemeldet wäre: neu verbinden
        HomeAssistant.restart(app)
        val until = SystemClock.elapsedRealtime() + 90_000
        fun attempt() {
            if (my != job) return
            if (HomeAssistant.status == HaStatus.Ready) switchOn(app, my)
            else if (SystemClock.elapsedRealtime() < until) main.postDelayed({ attempt() }, 500)
            else Log.w(TAG, "Fernseher an: keine Verbindung zu Home Assistant")
        }
        main.postDelayed({ attempt() }, 500)
    }

    private fun switchOn(context: Context, my: Int) {
        val p = HaPrefs(context)
        val id = HomeAssistant.powerPlayer(p) ?: run { Log.w(TAG, "Kein Media Player mit Ein/Aus für ${p.receiver}"); return }
        val source = p.receiverSource
        if (HomeAssistant.states[id]?.let { it.state != "off" && it.available } == true && musicPlaying(p)) {
            Log.i(TAG, "Fernseher an: auf $id läuft Musik, nichts ändern")
            return
        }
        Log.i(TAG, "Fernseher an: $id einschalten, Eingang $source")
        HomeAssistant.call("media_player", "turn_on", id)
        if (source.isBlank()) return
        fun select() = HomeAssistant.call("media_player", "select_source", id, JSONObject().put("source", source))
        // Manche Receiver nehmen den Eingang erst an, wenn sie wach sind: später einmal nachfassen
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
            Log.i(TAG, "Fernseher aus: $id bleibt an (Eingang ${e.attrs.optString("source")})")
            unmuteAfterOff(e)
            return
        }
        Log.i(TAG, "Fernseher aus: $id ausschalten")
        HomeAssistant.call("media_player", "turn_off", id)
    }
}

/** Stummschaltung gehört zum Ausschalten, wenn beides höchstens so weit auseinander liegt. */
private const val MUTE_WINDOW_MS = 5_000L

internal fun mutedByTvOff(mutedAt: Long, offAt: Long) =
    mutedAt > 0 && offAt > 0 && kotlin.math.abs(offAt - mutedAt) <= MUTE_WINDOW_MS

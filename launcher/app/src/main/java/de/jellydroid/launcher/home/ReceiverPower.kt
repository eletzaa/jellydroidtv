package de.jellydroid.launcher.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.util.Log
import de.jellydroid.launcher.music.Music.onTvInput
import de.jellydroid.launcher.music.Music.title
import org.json.JSONObject

/**
 * Receiver mit dem Fernseher schalten (Konfiguration › Home Assistant › Receiver automatisch ein/aus).
 * Fernseher an: Receiver einschalten und Eingang des Fernsehers wählen. Läuft dort schon Musik, passiert nichts.
 * Fernseher aus: Receiver ausschalten, aber nur, wenn er auf dem Eingang des Fernsehers steht.
 *
 * Protokoll: adb logcat -s JellydroidReceiver
 */
object ReceiverPower {
    private const val TAG = "JellydroidReceiver"
    private val main = Handler(Looper.getMainLooper())
    private var registered = false
    private var job = 0

    fun register(context: Context) {
        if (registered) return
        registered = true
        val app = context.applicationContext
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

    fun tvOn(context: Context) {
        val app = context.applicationContext
        val p = HaPrefs(app)
        if (!p.receiverAuto || p.receiver.isBlank() || !p.configured) return
        val my = ++job
        // Nach dem Aufwachen ist die alte Verbindung oft tot, ohne dass es schon gemeldet wäre: neu verbinden
        HomeAssistant.restart(app)
        val until = android.os.SystemClock.elapsedRealtime() + 90_000
        fun attempt() {
            if (my != job) return
            if (HomeAssistant.status == HaStatus.Ready) switchOn(app, my)
            else if (android.os.SystemClock.elapsedRealtime() < until) main.postDelayed({ attempt() }, 500)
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
        if (!p.receiverAuto || p.receiver.isBlank()) return
        val id = HomeAssistant.powerPlayer(p) ?: return
        val e = HomeAssistant.states[id] ?: return
        if (e.state == "off" || !e.available) return
        val source = e.attrs.optString("source")
        if (p.receiverSource.isBlank() || !source.equals(p.receiverSource, ignoreCase = true)) {
            Log.i(TAG, "Fernseher aus: $id bleibt an (Eingang $source)")
            return
        }
        Log.i(TAG, "Fernseher aus: $id ausschalten")
        HomeAssistant.call("media_player", "turn_off", id)
    }
}

package de.jellydroid.launcher.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.util.Log
import de.jellydroid.launcher.music.Music.onTvInput

/**
 * Receiver mit dem Fernseher schalten (Konfiguration › Home Assistant › Receiver).
 * Fernseher an (Bildschirm an oder Neustart): Receiver einschalten und Eingang wählen.
 * Fernseher aus: Receiver ausschalten, aber nur, wenn er noch auf dem Fernseh-Eingang steht
 * (läuft gerade Musik über einen anderen Eingang, bleibt er an).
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
        if (!p.receiverUse || !p.receiverOn || p.receiver.isBlank() || !p.configured) return
        val id = p.receiver
        val source = p.receiverSource
        val my = ++job
        Log.i(TAG, "Fernseher an: $id einschalten, Eingang $source")
        // Nach dem Aufwachen ist die Verbindung oft weg: neu verbinden und bis zu 60 s warten
        if (HomeAssistant.status != HaStatus.Ready) HomeAssistant.restart(app)
        var waited = 0
        fun attempt() {
            if (my != job) return
            if (HomeAssistant.status == HaStatus.Ready) {
                // HEOS kann nicht einschalten (kein TURN_ON); dort weckt die Eingangswahl den Receiver
                if (supports(id, TURN_ON)) HomeAssistant.call("media_player", "turn_on", id)
                if (source.isNotBlank()) {
                    // Manche Receiver nehmen die Quelle erst an, wenn sie wach sind
                    main.postDelayed({
                        if (my == job) HomeAssistant.call("media_player", "select_source", id, org.json.JSONObject().put("source", source))
                    }, 2_500)
                }
            } else if (waited < 60_000) {
                waited += 1_000
                main.postDelayed({ attempt() }, 1_000)
            }
        }
        attempt()
    }

    private const val TURN_ON = 128L
    private const val TURN_OFF = 256L
    private fun supports(id: String, f: Long) =
        (HomeAssistant.states[id]?.attrs?.optLong("supported_features", -1L) ?: -1L).let { it < 0 || it and f != 0L }

    fun tvOff(context: Context) {
        val app = context.applicationContext
        val p = HaPrefs(app)
        if (!p.receiverUse || !p.receiverOff || p.receiver.isBlank()) return
        job++
        val e = HomeAssistant.states[p.receiver] ?: return
        if (e.state == "off" || !e.available) return
        // Nur ausschalten, wenn er noch auf dem Fernseh-Eingang steht (bei Musik über Music Assistant
        // meldet HEOS keine Quelle, nur „Url Stream“: dann bleibt er an)
        if (!e.onTvInput(p)) {
            Log.i(TAG, "Fernseher aus: ${p.receiver} bleibt an (${e.attrs.optString("source").ifBlank { e.attrs.optString("media_title") }})")
            return
        }
        if (!supports(p.receiver, TURN_OFF)) {
            Log.w(TAG, "Fernseher aus: ${p.receiver} kann nicht ausschalten (z. B. HEOS), Denon-AVR-Eintrag wählen")
            return
        }
        Log.i(TAG, "Fernseher aus: ${p.receiver} ausschalten")
        HomeAssistant.call("media_player", "turn_off", p.receiver)
    }
}

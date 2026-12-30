package de.jellydroid.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** Nach Neustart oder Update: Home-Tasten-Dienst wieder einschalten, AirPlay starten. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.i("JellydroidHome", "Empfangen: ${intent.action}")
        val pending = goAsync()
        ServiceKeeper.ensureRepeatedly(context)
        if (intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED) de.jellydroid.launcher.data.syncAirPlay(context)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            de.jellydroid.launcher.home.HomeAssistant.start(context)
            // Fernseher frisch eingeschaltet (ohne Standby): Receiver mitschalten
            de.jellydroid.launcher.home.ReceiverPower.tvOn(context)
        }
        // Selbst aktualisiert: gleich wieder nach vorne, mit den neuen Funktionen
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED && de.jellydroid.launcher.update.Updates.selfUpdated(context)) runCatching {
            context.startActivity(Intent(context, MainActivity::class.java).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        // goAsync erlaubt rund 10 s; die späteren Prüfungen laufen, solange der Prozess lebt.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ pending.finish() }, 8_000)
    }
}

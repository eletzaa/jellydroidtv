package de.jellydroid.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** After a restart or update: re-enable the Home key service, start AirPlay. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.i("JellydroidHome", "Received: ${intent.action}")
        val pending = goAsync()
        ServiceKeeper.ensureRepeatedly(context)
        if (intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED) de.jellydroid.launcher.data.syncAirPlay(context)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            de.jellydroid.launcher.home.HomeAssistant.start(context)
            // TV freshly powered on (no standby): switch the receiver on too
            de.jellydroid.launcher.home.ReceiverPower.tvOn(context)
        }
        // Updated itself: come right back to the front with the new features
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED && de.jellydroid.launcher.update.Updates.selfUpdated(context)) runCatching {
            context.startActivity(Intent(context, MainActivity::class.java).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        // goAsync allows about 10 s; the later checks run as long as the process lives.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ pending.finish() }, 8_000)
    }
}

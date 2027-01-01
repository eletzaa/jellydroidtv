package de.jellydroid.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log

/**
 * On restart (and after updates) the Philips firmware clears the activation
 * of the Home key service. With WRITE_SECURE_SETTINGS (granted once via adb)
 * the launcher registers itself again.
 */
object ServiceKeeper {
    private const val TAG = "JellydroidHome"

    fun ensure(context: Context) {
        val ctx = context.applicationContext
        if (ctx.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "WRITE_SECURE_SETTINGS missing, self-healing not possible")
            return
        }
        val me = ComponentName(ctx, HomeButtonService::class.java).flattenToString()
        try {
            val cr = ctx.contentResolver
            val current = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
            val list = current.split(':').filter { it.isNotBlank() }
            val enabled = Settings.Secure.getInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 1
            if (me in list && enabled) {
                // Registered does not mean bound: after an "am force-stop" (e.g. by the
                // installer) Android lists the service as crashed and does not rebind it.
                // Then unregister and register it briefly, which binds it anew.
                Handler(Looper.getMainLooper()).postDelayed({
                    if (!HomeButtonService.running) rebind(ctx, me)
                }, 3_000)
                return
            }
            if (me !in list) {
                val newValue = (list + me).joinToString(":")
                Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, newValue)
            }
            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            Log.i(TAG, "Service registered again (before: '$current', on=$enabled)")
            // Android soon resets the main switch to 0 as long as the service
            // is not bound yet. So set the switch several times.
            val h = Handler(Looper.getMainLooper())
            longArrayOf(800, 2_000, 4_000, 8_000).forEach { d ->
                h.postDelayed({
                    try {
                        if (Settings.Secure.getInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0) != 1) {
                            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
                            Log.i(TAG, "Main switch set to 1 again after $d ms")
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Main switch: ${e.message}")
                    }
                }, d)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Self-healing failed: ${e.message}")
        }
    }

    private fun rebind(ctx: Context, me: String) {
        try {
            val cr = ctx.contentResolver
            val others = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
                .split(':').filter { it.isNotBlank() && it != me }
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, others.joinToString(":"))
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (others + me).joinToString(":"))
                    Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
                    Log.i(TAG, "Service was registered but not bound: registered anew")
                } catch (e: Exception) { Log.w(TAG, "Registering anew: ${e.message}") }
            }, 500)
        } catch (e: Exception) {
            Log.w(TAG, "Rebinding failed: ${e.message}")
        }
    }

    /** Check several times after boot in case the firmware resets it later. */
    fun ensureRepeatedly(context: Context) {
        val h = Handler(Looper.getMainLooper())
        longArrayOf(0, 5_000, 20_000, 60_000).forEach { d -> h.postDelayed({ ensure(context) }, d) }
    }
}

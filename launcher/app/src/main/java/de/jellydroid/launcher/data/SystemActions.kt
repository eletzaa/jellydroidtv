package de.jellydroid.launcher.data

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

/** Actions of the icons at the top right and of the search. */
class SystemActions(private val context: Context) {

    fun openSearch() = startFirst(
        Intent(Intent.ACTION_ASSIST),
        Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH),
        failMessage = "Suche nicht gefunden",
    )

    fun openSettings() = startFirst(Intent(Settings.ACTION_SETTINGS), failMessage = "Einstellungen nicht gefunden")

    /**
     * Profile image: opens the Android settings (the same page as Philips menu › Android
     * settings, observed on the TV). On the Philips, ACTION_SETTINGS only opens its own menu.
     */
    fun openAccount() = startFirst(
        Intent().setClassName("com.android.tv.settings", "com.android.tv.settings.MainSettings"),
        Intent(Settings.ACTION_SETTINGS),
        failMessage = "Konto-Einstellungen nicht gefunden",
    )

    /**
     * Source menu (HDMI etc.). How Philips starts the menu is checked on the TV;
     * until then the usual Android TV ways are tried.
     */
    fun openSources() = startFirst(
        Intent("com.android.tv.action.VIEW_INPUTS"),
        Intent("android.settings.TV_INPUT_SETTINGS"),
        failMessage = "Quellen-Menü noch nicht verbunden. Nutze vorerst die SOURCES-Taste.",
    )

    /** Wi-Fi settings; on Android 11 apps may not switch it on or off themselves. */
    fun openWifiSettings() = startFirst(
        Intent(Settings.ACTION_WIFI_SETTINGS),
        Intent().setClassName("com.android.tv.settings", "com.android.tv.settings.connectivity.NetworkActivity"),
        Intent(Settings.ACTION_SETTINGS),
        failMessage = "WLAN-Einstellungen nicht gefunden",
    )

    /** Pair a Bluetooth device (Android TV: add accessory). */
    fun openBluetoothPairing() = startFirst(
        Intent().setClassName("com.android.tv.settings", "com.android.tv.settings.accessories.AddAccessoryActivity"),
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
        failMessage = "Bluetooth-Einstellungen nicht gefunden",
    )

    private fun startFirst(vararg intents: Intent, failMessage: String) {
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // try the next way
            }
        }
        Toast.makeText(context, failMessage, Toast.LENGTH_LONG).show()
    }
}

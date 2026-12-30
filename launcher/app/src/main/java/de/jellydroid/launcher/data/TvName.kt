package de.jellydroid.launcher.data

import android.content.Context
import android.os.Build
import android.provider.Settings
import de.jellydroid.launcher.airplay.AirPlay
import de.jellydroid.launcher.phone.PhoneRemote

/**
 * Der eine Name des Fernsehers, für AirPlay und die Jellydroid App (Prefs "config" › tv_name).
 * Ohne eigenen Namen gilt der bisherige aus V1.28 oder früher, sonst der Gerätename aus den Android-Einstellungen.
 */
object TvName {
    const val KEY = "tv_name"
    private const val MAX = 40

    fun get(context: Context): String {
        val config = context.getSharedPreferences("config", Context.MODE_PRIVATE)
        val phone = context.getSharedPreferences("phone", Context.MODE_PRIVATE)
        return listOf(
            { config.getString(KEY, null) },
            { phone.getString("name", null) },
            { config.getString("airplay_name", null)?.takeIf { it != AirPlay.DEFAULT_NAME } },
            { Settings.Global.getString(context.contentResolver, "device_name") },
            { Build.MODEL },
        ).firstNotNullOfOrNull { clean(it()) } ?: "Fernseher"
    }

    /** Neuer Name, sofort für AirPlay und Handys. Leer = Gerätename des Fernsehers. */
    fun set(context: Context, name: String) {
        context.getSharedPreferences("phone", Context.MODE_PRIVATE).edit().remove("name").apply()
        context.getSharedPreferences("config", Context.MODE_PRIVATE).edit().remove("airplay_name").putString(KEY, clean(name)).apply()
        syncAirPlay(context)
        PhoneRemote.nameChanged()
    }

    fun clean(name: String?): String? = name?.trim()?.take(MAX)?.trim()?.ifEmpty { null }
}

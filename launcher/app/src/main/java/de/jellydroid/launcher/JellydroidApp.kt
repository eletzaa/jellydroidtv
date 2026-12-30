package de.jellydroid.launcher

import android.app.Application

/**
 * Läuft bei jedem Start des Launcher-Prozesses zuerst, egal ob Android die Oberfläche oder
 * die Bedienungshilfe startet. Nach "am force-stop" bindet Android oft zuerst die Bedienungshilfe;
 * stand die Vorkonfiguration nur in MainActivity, lasen Home Assistant & Co. vorher die alten Werte.
 */
class JellydroidApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Der AirPlay-Empfänger läuft im eigenen Prozess (":airplay"), dort nichts importieren
        if (getProcessName() != packageName) return
        playerUmstellen()
        de.jellydroid.launcher.data.SetupImport.run(this)
        de.jellydroid.launcher.ui.AppFonts.load(this)
        de.jellydroid.launcher.phone.PhoneRemote.start(this)
    }

    /**
     * Einmalig mit V1.21: Abspielen auf den eigenen Player umstellen, egal was vorher gewählt war.
     * Danach bleibt die Wahl aus der Launcher-Konfiguration bei allen weiteren Updates stehen.
     */
    private fun playerUmstellen() {
        val p = getSharedPreferences("config", MODE_PRIVATE)
        if (p.getBoolean(PLAYER_UMGESTELLT, false)) return
        p.edit().putString("jellyfin_app", "jellydroid").putBoolean(PLAYER_UMGESTELLT, true).commit()
    }

    private companion object {
        const val PLAYER_UMGESTELLT = "player_umgestellt_v121"
    }
}

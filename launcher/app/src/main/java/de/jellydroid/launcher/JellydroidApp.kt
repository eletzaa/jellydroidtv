package de.jellydroid.launcher

import android.app.Application

/**
 * Runs first on every start of the launcher process, no matter whether Android starts the UI or
 * the accessibility service. After "am force-stop" Android often binds the accessibility service first;
 * with the setup import only in MainActivity, Home Assistant etc. read the old values before it.
 */
class JellydroidApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // The AirPlay receiver runs in its own process (":airplay"), import nothing there
        if (getProcessName() != packageName) return
        switchToOwnPlayer()
        de.jellydroid.launcher.data.SetupImport.run(this)
        de.jellydroid.launcher.ui.AppFonts.load(this)
        de.jellydroid.launcher.phone.PhoneRemote.start(this)
    }

    /**
     * Once with V1.21: switch playback to the built-in player, whatever was selected before.
     * After that the choice from the launcher configuration survives all further updates.
     */
    private fun switchToOwnPlayer() {
        val p = getSharedPreferences("config", MODE_PRIVATE)
        if (p.getBoolean(PLAYER_SWITCHED, false)) return
        p.edit().putString("jellyfin_app", "jellydroid").putBoolean(PLAYER_SWITCHED, true).commit()
    }

    private companion object {
        const val PLAYER_SWITCHED = "player_umgestellt_v121"
    }
}

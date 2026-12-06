package de.jellydroid.launcher.player

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import de.jellydroid.launcher.jellyfin.JellyfinClient
import de.jellydroid.launcher.ui.Pal

/** Eigener Player (V1.18): spielt einen Titel direkt von Jellyfin. */
class PlayerActivity : ComponentActivity() {
    private var controller: PlayerController? = null
    private var lightBefore = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra(EXTRA_ID) ?: return finish()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        val url = getSharedPreferences("config", MODE_PRIVATE).getString("jellyfin_url", "") ?: ""
        val c = PlayerController(this, JellyfinClient(applicationContext, url), lifecycleScope) { finish() }
        controller = c
        c.open(id, intent.getBooleanExtra(EXTRA_FROM_START, false))
        setContent { PlayerScreen(c) }
    }

    // Der Player ist immer dunkel; der Launcher bekommt seine Einstellung beim Zurückkehren wieder
    override fun onResume() { super.onResume(); lightBefore = Pal.light; Pal.light = false }
    override fun onPause() { super.onPause(); Pal.light = lightBefore }

    /** Home-Taste oder andere App: Stand melden und beenden, damit nichts im Hintergrund weiterläuft. */
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) { controller?.exit(); finish() }
    }

    override fun onDestroy() { controller?.exit(); super.onDestroy() }

    companion object {
        const val EXTRA_ID = "item_id"
        const val EXTRA_FROM_START = "from_start"
        /** Paketname-Ersatz in der Konfiguration „Abspielen mit“. */
        const val APP_KEY = "jellydroid"

        fun start(context: Context, itemId: String, fromStart: Boolean = false) {
            context.startActivity(
                Intent(context, PlayerActivity::class.java).putExtra(EXTRA_ID, itemId).putExtra(EXTRA_FROM_START, fromStart)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

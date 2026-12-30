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
        c.open(id, PlayerController.Start(
            posMs = intent.getLongExtra(EXTRA_POS, -1).takeIf { it >= 0 },
            audio = intent.getIntExtra(EXTRA_AUDIO, NONE).takeIf { it != NONE },
            sub = intent.getIntExtra(EXTRA_SUB, NONE).takeIf { it != NONE },
            playing = intent.getBooleanExtra(EXTRA_PLAYING, true),
        ))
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
        private const val EXTRA_POS = "pos"
        private const val EXTRA_AUDIO = "audio"
        private const val EXTRA_SUB = "sub"
        private const val EXTRA_PLAYING = "playing"
        private const val NONE = Int.MIN_VALUE
        /** Paketname-Ersatz in der Konfiguration „Abspielen mit“. */
        const val APP_KEY = "jellydroid"

        fun start(context: Context, itemId: String, opt: PlayerController.Start = PlayerController.Start()) {
            context.startActivity(
                Intent(context, PlayerActivity::class.java).putExtra(EXTRA_ID, itemId)
                    .apply {
                        opt.posMs?.let { putExtra(EXTRA_POS, it) }
                        opt.audio?.let { putExtra(EXTRA_AUDIO, it) }
                        opt.sub?.let { putExtra(EXTRA_SUB, it) }
                        putExtra(EXTRA_PLAYING, opt.playing)
                    }
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

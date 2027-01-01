package de.jellydroid.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.view.WindowCompat
import de.jellydroid.launcher.ui.LauncherApp

class MainActivity : ComponentActivity() {

    /** Incremented on every press of the Home key so the launcher jumps to the start page. */
    private val homePresses = mutableIntStateOf(0)
    /** Incremented when the sidebar wants to open the launcher configuration. */
    private val configRequests = mutableIntStateOf(0)

    /** Incremented when the Jellydroid app opens the feature setup on the TV. */
    private val setupRequests = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Apply the setup from the TV installer (setup.json) before the UI reads the values
        de.jellydroid.launcher.data.SetupImport.run(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // A home screen cannot be closed with Back.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })
        ServiceKeeper.ensure(this)
        opened(intent)
        setContent { LauncherApp(homePresses = homePresses.intValue, configRequests = configRequests.intValue, setupRequests = setupRequests.intValue) }
        de.jellydroid.launcher.update.Updates.onLauncherStart(this)
    }

    private fun opened(i: Intent?) {
        when (i?.getStringExtra(EXTRA_OPEN)) { OPEN_CONFIG -> configRequests.intValue++; OPEN_SETUP -> setupRequests.intValue++ }
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        ServiceKeeper.ensure(this)
        de.jellydroid.launcher.data.syncAirPlay(this)
    }

    override fun onPause() { super.onPause(); resumed = false }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (event.action == android.view.KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN,
                android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                -> NavKeys.lastNavKey = android.os.SystemClock.uptimeMillis()
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) homePresses.intValue++
        opened(intent)
    }

    companion object {
        const val EXTRA_OPEN = "open"
        const val OPEN_CONFIG = "config"
        const val OPEN_SETUP = "setup"
        /** The launcher is in front right now. */
        var resumed = false; private set
    }
}

/** Time of the last D-pad press. Tabs only switch if the focus really came from the D-pad. */
object NavKeys {
    @Volatile var lastNavKey = 0L
    fun recent(ms: Long = 400) = android.os.SystemClock.uptimeMillis() - lastNavKey < ms
}

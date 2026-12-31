package de.jellydroid.launcher.phone

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/** Transparent window that only turns the screen on (phone app, power on from standby). */
class WakeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true); setTurnScreenOn(true)
        Handler(Looper.getMainLooper()).postDelayed({ finish() }, 1_500)
    }
}

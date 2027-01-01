package de.jellydroid.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Plan B for the Philips TV: on the Home key the firmware always starts the
 * Google launcher, no matter what is set as default. This accessibility service intercepts
 * the Home key and opens our launcher instead. If the Google launcher
 * shows up anyway, it is replaced.
 *
 * After a Home press Android blocks app starts by other apps for about 5 seconds
 * ("app switch lock"). So we retry as long as the Google launcher is in front.
 *
 * View the log: adb logcat -s JellydroidHome
 */
class HomeButtonService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val recentLaunches = ArrayDeque<Long>()
    private var foregroundPackage: String? = null

    private val sidebar by lazy { de.jellydroid.launcher.sidebar.OverlayWindow(this, fullScreen = true) }
    private val bell by lazy { de.jellydroid.launcher.sidebar.OverlayWindow(this, fullScreen = false) }
    private val phoneCode by lazy { de.jellydroid.launcher.sidebar.OverlayWindow(this, fullScreen = false) }
    private val sidebarVisible = androidx.compose.runtime.mutableStateOf(false)

    override fun onCreate() {
        super.onCreate()
        running = true
    }

    override fun onDestroy() {
        running = false
        instance = null
        de.jellydroid.launcher.phone.PhoneRemote.hintHost = null
        de.jellydroid.launcher.phone.PhoneRemote.dismissHint()
        de.jellydroid.launcher.sidebar.SidebarController.overlayHost = null
        de.jellydroid.launcher.home.HomeAssistant.onDoorbell = null
        sidebar.hide(); bell.hide(); phoneCode.hide()
        super.onDestroy()
    }

    override fun onServiceConnected() {
        running = true
        instance = this
        de.jellydroid.launcher.phone.PhoneRemote.hintHost = { h ->
            phoneCode.hide()
            if (h != null) phoneCode.show { de.jellydroid.launcher.sidebar.PhoneCodeCard(h, onClose = { de.jellydroid.launcher.phone.PhoneRemote.dismissHint() }) }
        }
        Log.i(TAG, "Accessibility service connected, filter=${serviceInfo?.flags}")
        de.jellydroid.launcher.sidebar.SidebarController.overlayHost = { view -> showSidebar(view); true }
        de.jellydroid.launcher.home.HomeAssistant.onDoorbell = { name -> showDoorbell(name) }
        // Keeps the Home Assistant connection so the doorbell also reaches other apps
        de.jellydroid.launcher.home.HomeAssistant.start(this)
        // Switch the receiver on and off with the TV (if enabled in the configuration)
        de.jellydroid.launcher.home.ReceiverPower.register(this)
        // After booting, the Google launcher is often in front before Android binds this service.
        // No window event follows then: check once what is in front right now.
        handler.postDelayed({
            val front = rootInActiveWindow?.packageName?.toString()
            Log.i(TAG, "In front when connecting: $front")
            if (front in STOCK_LAUNCHERS) {
                foregroundPackage = front
                openLauncher("Google launcher in front when connecting")
                for (delay in RETRY_DELAYS_MS) handler.postDelayed({
                    if (foregroundPackage in STOCK_LAUNCHERS) openLauncher("retry after $delay ms", countsTowardLimit = false)
                }, delay)
            }
        }, 500)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        Log.i(TAG, "Key code=${event.keyCode} (${KeyEvent.keyCodeToString(event.keyCode)}) action=${event.action}")
        // Learn the Menu key (Launcher configuration › Sidebar)
        learnKey?.let { cb ->
            if (event.keyCode !in NAV_KEYS) {
                if (event.action == KeyEvent.ACTION_UP) {
                    learnKey = null
                    getSharedPreferences("config", MODE_PRIVATE).edit()
                        .putInt("sidebar_key", event.keyCode).remove("sidebar_window").apply()
                    val label = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
                    handler.post { cb(label) }
                }
                return true
            }
        }
        if (event.keyCode in sidebarKeys()) {
            if (event.action == KeyEvent.ACTION_UP) toggleSidebar()
            return true
        }
        if (event.keyCode != KeyEvent.KEYCODE_HOME) return false
        if (event.action == KeyEvent.ACTION_UP) home("Home key")
        return true
    }

    /** Package of the foreground app, null = no window change seen yet. */
    val frontPackage get() = foregroundPackage

    fun home(reason: String) { closeOverlays(); openLauncher(reason) }
    fun closeOverlays() { if (sidebar.showing) closeSidebar() }
    fun toggleSidebar() { if (sidebar.showing) closeSidebar() else showSidebar(de.jellydroid.launcher.sidebar.SideView.Main) }

    /** Learned key, otherwise the usual codes of the Menu/Settings key. */
    private fun sidebarKeys(): Set<Int> {
        val learned = getSharedPreferences("config", MODE_PRIVATE).getInt("sidebar_key", -1)
        return if (learned > 0) setOf(learned) else DEFAULT_SIDEBAR_KEYS
    }

    fun showSidebar(view: de.jellydroid.launcher.sidebar.SideView) {
        if (sidebar.showing) closeSidebar(immediately = true)
        sidebarVisible.value = false
        sidebar.show {
            androidx.compose.runtime.LaunchedEffect(Unit) { sidebarVisible.value = true }
            val actions = androidx.compose.runtime.remember { de.jellydroid.launcher.sidebar.DefaultSidebarActions(this) { closeSidebar() } }
            de.jellydroid.launcher.sidebar.Sidebar(view, actions, onClose = { closeSidebar() }, visible = sidebarVisible.value)
        }
    }

    private fun closeSidebar(immediately: Boolean = false) {
        sidebarVisible.value = false
        if (immediately) sidebar.hide() else handler.postDelayed({ if (!sidebarVisible.value) sidebar.hide() }, 380)
    }

    private fun showDoorbell(name: String) {
        bell.hide()
        bell.show { de.jellydroid.launcher.sidebar.DoorbellCard(name, onClose = { bell.hide() }) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val window = "$pkg/${event.className}"
        // If the firmware intercepts the key before we see it (Philips quick settings), we learn
        // the window it opens instead, close it from then on and show the sidebar.
        if (pkg != packageName && !pkg.contains("inputmethod")) {
            learnKey?.let { cb ->
                learnKey = null
                getSharedPreferences("config", MODE_PRIVATE).edit().putString("sidebar_window", window).remove("sidebar_key").apply()
                Log.i(TAG, "Learned sidebar window: $window")
                performGlobalAction(GLOBAL_ACTION_BACK)
                handler.post { cb("Schnelleinstellungen") }
                return
            }
            val learned = getSharedPreferences("config", MODE_PRIVATE).getString("sidebar_window", null)
            if (learned != null && learned == window && SystemClock.uptimeMillis() > suppressWindowUntil) {
                Log.i(TAG, "Sidebar instead of $window")
                performGlobalAction(GLOBAL_ACTION_BACK)
                handler.postDelayed({ showSidebar(de.jellydroid.launcher.sidebar.SideView.Main) }, 250)
                return
            }
        }
        // Keyboard and system windows do not change the foreground
        if (pkg == "com.android.systemui" || pkg.contains("inputmethod")) return
        foregroundPackage = pkg
        Log.i(TAG, "Window in front: $pkg / ${event.className}")
        if (pkg in STOCK_LAUNCHERS) {
            openLauncher("Google launcher appeared")
            // Retry in case the app switch lock delayed the first start
            for (delay in RETRY_DELAYS_MS) {
                handler.postDelayed({
                    if (foregroundPackage in STOCK_LAUNCHERS) openLauncher("retry after $delay ms", countsTowardLimit = false)
                }, delay)
            }
        }
    }

    override fun onInterrupt() = Unit

    private fun openLauncher(reason: String, countsTowardLimit: Boolean = true) {
        // Protection against an endless loop if our launcher crashes:
        // at most 4 triggers in 15 seconds, after that the Google launcher stays.
        val now = SystemClock.elapsedRealtime()
        while (recentLaunches.isNotEmpty() && now - recentLaunches.first() > 15_000) recentLaunches.removeFirst()
        if (countsTowardLimit) {
            if (recentLaunches.size >= 4) {
                Log.w(TAG, "Too many starts in a row, giving up ($reason)")
                return
            }
            recentLaunches.addLast(now)
        }

        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .setClass(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        try {
            startActivity(intent)
            Log.i(TAG, "Launcher started ($reason)")
        } catch (e: Exception) {
            Log.e(TAG, "Start failed ($reason)", e)
        }
    }

    companion object {
        const val TAG = "JellydroidHome"
        /** true while Android has the service bound (same process as the launcher). */
        @Volatile var running = false
        /** The running service (phone app: Back, Home, text, power off). */
        @Volatile var instance: HomeButtonService? = null; private set
        /** Android TV (Philips and others) and Google TV (Chromecast with Google TV, Android 12+). */
        val STOCK_LAUNCHERS = setOf("com.google.android.tvlauncher", "com.google.android.apps.tv.launcherx")
        private val RETRY_DELAYS_MS = listOf(1_200L, 3_000L, 5_600L)
        /** Philips "Menu" key: the exact code is learned on the TV; until then these. */
        val DEFAULT_SIDEBAR_KEYS = setOf(KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS)
        private val NAV_KEYS = setOf(
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_HOME,
        )
        /** Set while the configuration waits for the next key. */
        @Volatile var learnKey: ((String) -> Unit)? = null
        /** Do not replace the learned window shortly after "TV-Einstellungen" etc. was opened from the sidebar. */
        @Volatile var suppressWindowUntil = 0L
    }
}

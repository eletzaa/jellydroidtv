package de.jellydroid.launcher.sidebar

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/** Lifecycle for Compose in a window without an activity (overlay of the accessibility service). */
private class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val registry = LifecycleRegistry(this)
    private val saved = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = saved.savedStateRegistry
    override val viewModelStore = ViewModelStore()

    fun start() {
        saved.performRestore(null)
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
        viewModelStore.clear()
    }
}

/**
 * A Compose window above all apps. Must be created with the context of the accessibility service
 * (TYPE_ACCESSIBILITY_OVERLAY needs no further permission).
 */
class OverlayWindow(
    private val context: Context,
    private val fullScreen: Boolean,
    private val focusable: Boolean = true,
) {
    private val wm = context.getSystemService(WindowManager::class.java)
    private var view: ComposeView? = null
    private var owner: OverlayOwner? = null
    val showing get() = view != null

    fun show(content: @Composable () -> Unit) {
        if (view != null) return
        val o = OverlayOwner().also { it.start() }
        val v = ComposeView(context).apply {
            setViewTreeLifecycleOwner(o)
            setViewTreeSavedStateRegistryOwner(o)
            setViewTreeViewModelStoreOwner(o)
            setContent(content)
        }
        val lp = WindowManager.LayoutParams(
            if (fullScreen) WindowManager.LayoutParams.MATCH_PARENT else WindowManager.LayoutParams.WRAP_CONTENT,
            if (fullScreen) WindowManager.LayoutParams.MATCH_PARENT else WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or
                (if (focusable) 0 else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE),
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP or Gravity.END }
        wm.addView(v, lp)
        view = v; owner = o
    }

    fun hide() {
        view?.let { runCatching { wm.removeView(it) } }
        owner?.destroy()
        view = null; owner = null
    }
}

/**
 * Opens the sidebar from anywhere: Menu key (accessibility service) or icons in the menu bar.
 * If the accessibility service is not running, the launcher shows the sidebar itself ([inApp]).
 */
object SidebarController {
    /** Fallback in the launcher: view set = sidebar open. */
    var inApp by mutableStateOf<SideView?>(null)

    /** Set by the accessibility service while it runs. */
    var overlayHost: ((SideView) -> Boolean)? = null

    fun open(view: SideView) {
        if (overlayHost?.invoke(view) == true) return
        inApp = view
    }
}

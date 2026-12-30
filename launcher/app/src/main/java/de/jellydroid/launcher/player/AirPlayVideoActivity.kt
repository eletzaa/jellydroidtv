package de.jellydroid.launcher.player

import android.os.Bundle
import android.view.KeyEvent as AKey
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.tv.material3.Text
import de.jellydroid.launcher.airplay.AirPlayService
import de.jellydroid.launcher.airplay.AirPlayState
import de.jellydroid.launcher.airplay.CastState
import de.jellydroid.launcher.ui.AppFonts
import de.jellydroid.launcher.ui.IconButton
import de.jellydroid.launcher.ui.Jump10Icon
import de.jellydroid.launcher.ui.LauncherType
import de.jellydroid.launcher.ui.Pal
import de.jellydroid.launcher.ui.PauseIcon
import de.jellydroid.launcher.ui.PillButton
import de.jellydroid.launcher.ui.PlayIcon
import kotlinx.coroutines.delay

/**
 * AirPlay-Video im Aussehen des eigenen Players. Läuft beim Empfänger im Prozess ":airplay";
 * gespielt wird dort (`VideoCast`), hier sind nur Bild und Bedienung.
 */
class AirPlayVideoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Der Sender hat inzwischen abgebrochen
        if (AirPlayState.cast == null) return finish()
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        // Eigener Prozess: Schrift und dunkle Farben gelten nur hier
        AppFonts.load(applicationContext)
        Pal.light = false
        setContent { CastScreen { close() } }
    }

    override fun onStart() { super.onStart(); AirPlayState.castVisible = true }

    /** Ab hier gilt die Ansicht als weg: das nächste Video öffnet eine neue. */
    private fun close() {
        if (isFinishing) return
        AirPlayState.castVisible = false
        finish()
    }

    /**
     * Home-Taste oder andere App: beenden, damit nichts im Hintergrund weiterläuft.
     * Nach [close] kommt onStop bis zu 10 s verspätet, dann läuft evtl. schon das nächste Video.
     */
    override fun onStop() {
        super.onStop()
        if (!isFinishing && !isChangingConfigurations) { AirPlayService.instance?.castStop(); close() }
    }
}

private enum class C { HIDDEN, BACK, TIMELINE, PLAY, FAILED }

@Composable
private fun CastScreen(onClose: () -> Unit) {
    val cast = AirPlayState.cast
    // Kurz warten: beim Wechsel zum nächsten Video kommen Stopp und Start direkt nacheinander
    LaunchedEffect(cast) { if (cast == null) { delay(700); onClose() } }

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        // Die Fläche bleibt über einen Wechsel hinweg bestehen
        AndroidView(
            modifier = (cast?.aspect ?: (16f / 9f)).coerceIn(0.3f, 4f).let { Modifier.aspectRatio(it, matchHeightConstraintsFirst = it < 16f / 9f) },
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(h: SurfaceHolder) { AirPlayService.instance?.attachCastSurface(h.surface) }
                        override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) = Unit
                        override fun surfaceDestroyed(h: SurfaceHolder) { AirPlayService.instance?.detachCastSurface(h.surface) }
                    })
                }
            },
        )
        if (cast != null) Controls(cast) { AirPlayService.instance?.castStop(); onClose() }
    }
}

@Composable
private fun Controls(c: CastState, onExit: () -> Unit) {
    val service = AirPlayService.instance
    var ui by remember { mutableStateOf(true) }
    var seek by remember { mutableStateOf<Long?>(null) }
    var activity by remember { mutableIntStateOf(0) }
    val fr = remember { C.entries.associateWith { FocusRequester() } }
    val focusedNow = remember { mutableStateMapOf<C, Boolean>() }
    fun Modifier.target(t: C) = this.onFocusChanged { focusedNow[t] = it.isFocused }.focusRequester(fr.getValue(t))
    var want by remember { mutableStateOf(C.PLAY to 0) }
    fun focus(t: C) { want = t to want.second + 1 }
    LaunchedEffect(want) {
        // Ziel oder Fenster kann gerade erst erscheinen: bis zu 5 s lang versuchen
        repeat(100) {
            withFrameNanos { }
            runCatching { fr.getValue(want.first).requestFocus() }
            if (focusedNow[want.first] == true) return@LaunchedEffect
            delay(50)
        }
    }
    // Live und unbekannte Länge: keine Zeitleiste
    val timed = c.durationMs > 0

    fun showUi(t: C?) { ui = true; activity++; t?.let { focus(it) } }
    fun hideUi() { ui = false; seek = null; focus(C.HIDDEN) }
    fun doSeek(right: Boolean, repeat: Int) {
        if (!timed) return
        val step = when { repeat > 24 -> 120_000L; repeat > 10 -> 60_000L; repeat > 4 -> 30_000L; else -> 10_000L }
        seek = ((seek ?: c.positionMs) + if (right) step else -step).coerceIn(0, (c.durationMs - 1000).coerceAtLeast(0))
        activity++
    }
    fun jump(by: Long) {
        if (timed) service?.castSeek((c.positionMs + by).coerceIn(0, (c.durationMs - 1000).coerceAtLeast(0)))
        activity++
    }
    fun toggle() { service?.castToggle(); activity++ }

    LaunchedEffect(activity, ui, seek, c.playing, c.loading) {
        if (ui && seek == null && c.playing && !c.loading) { delay(4000); hideUi() }
    }
    LaunchedEffect(c.failed) { if (c.failed) { showUi(C.FAILED); delay(15_000); onExit() } }

    BackHandler {
        when {
            c.failed -> onExit()
            seek != null -> { seek = null; activity++ }
            ui && c.playing && !c.loading -> hideUi()
            else -> onExit()
        }
    }

    Box(
        Modifier.fillMaxSize().onPreviewKeyEvent { e ->
            if (e.type != KeyEventType.KeyDown || c.failed) return@onPreviewKeyEvent false
            val k = e.nativeKeyEvent.keyCode
            when (k) {
                AKey.KEYCODE_MEDIA_PLAY_PAUSE, AKey.KEYCODE_MEDIA_PLAY, AKey.KEYCODE_MEDIA_PAUSE -> {
                    if (!(k == AKey.KEYCODE_MEDIA_PAUSE && !c.playing || k == AKey.KEYCODE_MEDIA_PLAY && c.playing)) {
                        toggle(); if (!ui) showUi(C.PLAY)
                    }
                    return@onPreviewKeyEvent true
                }
                AKey.KEYCODE_MEDIA_STOP -> { onExit(); return@onPreviewKeyEvent true }
                AKey.KEYCODE_MEDIA_FAST_FORWARD -> { jump(10_000); if (!ui) showUi(C.PLAY); return@onPreviewKeyEvent true }
                AKey.KEYCODE_MEDIA_REWIND -> { jump(-10_000); if (!ui) showUi(C.PLAY); return@onPreviewKeyEvent true }
            }
            if (ui) { activity++; return@onPreviewKeyEvent false }
            when (k) {
                AKey.KEYCODE_DPAD_LEFT, AKey.KEYCODE_DPAD_RIGHT -> {
                    showUi(if (timed) C.TIMELINE else C.PLAY)
                    doSeek(k == AKey.KEYCODE_DPAD_RIGHT, e.nativeKeyEvent.repeatCount)
                }
                AKey.KEYCODE_DPAD_CENTER, AKey.KEYCODE_ENTER, AKey.KEYCODE_NUMPAD_ENTER -> { toggle(); showUi(C.PLAY) }
                AKey.KEYCODE_DPAD_UP, AKey.KEYCODE_DPAD_DOWN -> showUi(C.PLAY)
                else -> return@onPreviewKeyEvent false
            }
            true
        },
    ) {
        AnimatedVisibility(ui, enter = fadeIn(tween(300)), exit = fadeOut(tween(300))) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(0f to Color.Black.copy(alpha = .6f), .26f to Color.Transparent, .48f to Color.Transparent, 1f to Color.Black.copy(alpha = .85f)),
                ),
            )
        }
        // Fokushalter, solange keine Leiste zu sehen ist
        Box(Modifier.size(1.dp).target(C.HIDDEN).focusProperties { canFocus = !ui }.focusable())

        if (c.failed) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("Das Video kann nicht abgespielt werden.", style = LauncherType.Headline.copy(fontSize = 24.sp, lineHeight = 30.sp), color = Color.White)
                PillButton("Zurück", primary = true, onClick = onExit, modifier = Modifier.target(C.FAILED))
            }
            return@Box
        }

        AnimatedVisibility(ui, enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { -it / 8 }, exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { -it / 8 }, modifier = Modifier.align(Alignment.TopStart)) {
            PlayerTopBar(c.title.ifBlank { "AirPlay" }, "", Modifier.target(C.BACK).focusProperties { down = fr.getValue(if (timed) C.TIMELINE else C.PLAY) }, onExit)
        }
        AnimatedVisibility(ui, enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }, exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { it / 8 }, modifier = Modifier.align(Alignment.BottomStart)) {
            Column(Modifier.fillMaxWidth().padding(start = 48.dp, end = 48.dp, bottom = 32.dp)) {
                if (timed) {
                    Timeline(
                        c.positionMs, c.durationMs, seek, fr.getValue(C.TIMELINE), { right, rep -> doSeek(right, rep) },
                        onCommit = { seek?.let { service?.castSeek(it) } ?: toggle(); seek = null; activity++ },
                        onCancelSeek = { seek = null }, down = fr.getValue(C.PLAY), onUp = { focus(C.BACK) },
                        track = { m -> m.onFocusChanged { focusedNow[C.TIMELINE] = it.isFocused } },
                    ) { at, m -> Box(m) { PreviewTime(at) } }
                    TimeRow(seek ?: c.positionMs, c.durationMs)
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 14.dp).focusProperties { if (!timed) up = fr.getValue(C.BACK) },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (timed) IconButton({ jump(-10_000) }, size = 48.dp) { Jump10Icon(it, false, Modifier.size(22.dp)) }
                    IconButton({ toggle() }, Modifier.target(C.PLAY), size = 48.dp) {
                        if (c.playing) PauseIcon(it, Modifier.size(22.dp)) else PlayIcon(it, Modifier.size(22.dp))
                    }
                    if (timed) IconButton({ jump(10_000) }, size = 48.dp) { Jump10Icon(it, true, Modifier.size(22.dp)) }
                }
            }
        }
    }
}

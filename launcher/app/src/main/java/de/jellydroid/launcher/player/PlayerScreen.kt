package de.jellydroid.launcher.player

import android.view.KeyEvent as AKey
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.zIndex
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.SubtitleView
import androidx.tv.material3.Text
import de.jellydroid.launcher.jellyfin.ImageCache
import de.jellydroid.launcher.jellyfin.RemoteImage
import de.jellydroid.launcher.ui.BackIcon
import de.jellydroid.launcher.ui.ChoiceGreen
import de.jellydroid.launcher.ui.DisplayFont
import de.jellydroid.launcher.ui.GearIcon
import de.jellydroid.launcher.ui.IconButton
import de.jellydroid.launcher.ui.Ink
import de.jellydroid.launcher.ui.InkInverse
import de.jellydroid.launcher.ui.Jump10Icon
import de.jellydroid.launcher.ui.LauncherColors
import de.jellydroid.launcher.ui.LauncherType
import de.jellydroid.launcher.ui.PauseIcon
import de.jellydroid.launcher.ui.PillButton
import de.jellydroid.launcher.ui.bleed
import de.jellydroid.launcher.ui.PlayIcon
import de.jellydroid.launcher.ui.TextFont
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal val Dim = Color(0xC7FFFFFF)
private val PanelSurface = Color(0xF0161A24)

/** Ziele, auf die der Fokus gezielt gesetzt wird. */
private enum class F { HIDDEN, PLAY, TIMELINE, SKIP, NEXT_GO, PANEL, SETTINGS_BTN, EPISODES_BTN, BACK }

fun fmt(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    val h = s / 3600; val m = (s / 60) % 60; val x = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, x) else "%d:%02d".format(m, x)
}

internal fun hhmm(t: Long) = SimpleDateFormat("HH:mm", Locale.GERMANY).format(Date(t))

@Composable
fun PlayerScreen(c: PlayerController) {
    var ui by remember { mutableStateOf(true) }
    var panel by remember { mutableStateOf<String?>(null) } // "set" | "eps"
    var view by remember { mutableStateOf<String?>(null) } // Untermenü der Einstellungen
    var cat by remember { mutableStateOf("play") }
    var seek by remember { mutableStateOf<Long?>(null) }
    var seekRep by remember { mutableIntStateOf(0) }
    var activity by remember { mutableIntStateOf(0) }
    var focusedOverlay by remember { mutableStateOf<F?>(null) }

    val fr = remember { F.entries.associateWith { FocusRequester() } }
    val focusedNow = remember { androidx.compose.runtime.mutableStateMapOf<F, Boolean>() }
    fun Modifier.track(t: F) = this.onFocusChanged { focusedNow[t] = it.isFocused }
    var want by remember { mutableStateOf<Pair<F, Int>?>(null) }
    var wantN by remember { mutableIntStateOf(0) }
    fun focus(t: F) { wantN++; want = t to wantN }
    LaunchedEffect(want) {
        val w = want ?: return@LaunchedEffect
        // Ziel kann gerade erst erscheinen: einige Frames lang versuchen, bis es den Fokus meldet
        repeat(12) {
            withFrameNanos { }
            runCatching { fr.getValue(w.first).requestFocus() }
            if (focusedNow[w.first] == true) return@LaunchedEffect
        }
    }

    val item = c.item
    val introOn = c.intro?.let { panel == null && c.nextShownAt == 0L && c.positionMs >= it.startMs && c.positionMs < it.endMs - 1000 } ?: false
    val nextOn = c.nextShownAt > 0 && panel == null
    val next = c.nextEpisode()

    fun hideUi() {
        ui = false; seek = null
        focus(when { introOn -> F.SKIP; nextOn -> F.NEXT_GO; else -> F.HIDDEN })
    }
    fun showUi(t: F?) { ui = true; activity++; t?.let { focus(it) } }
    fun doSeek(right: Boolean, repeat: Int) {
        seekRep = repeat
        val step = when { repeat > 24 -> 120_000L; repeat > 10 -> 60_000L; repeat > 4 -> 30_000L; else -> 10_000L }
        seek = ((seek ?: c.positionMs) + if (right) step else -step).coerceIn(0, (c.durationMs - 1000).coerceAtLeast(0))
        activity++
    }
    fun commitSeek() { seek?.let { c.seekTo(it) }; seek = null; activity++ }
    fun openPanel(p: String) { panel = p; view = null; focus(F.PANEL) }
    fun closePanel() { de.jellydroid.launcher.ui.Dropdowns.open = null; val p = panel; panel = null; view = null; ui = true; activity++; focus(if (p == "eps") F.EPISODES_BTN else F.SETTINGS_BTN) }

    // Ausblenden nach 4 s ohne Taste, solange es läuft
    LaunchedEffect(activity, ui, panel, seek, c.playing) {
        if (ui && panel == null && seek == null && c.playing) { delay(4000); hideUi() }
    }
    // Intro-Pille und Nächste-Folge-Karte bekommen den Fokus, wenn die Leiste weg ist
    LaunchedEffect(introOn) { if (introOn && panel == null && seek == null) focus(F.SKIP) else if (!introOn && focusedOverlay == F.SKIP) focus(if (ui) F.PLAY else F.HIDDEN) }
    LaunchedEffect(nextOn) { if (nextOn && seek == null) focus(F.NEXT_GO) else if (!nextOn && focusedOverlay == F.NEXT_GO) focus(if (ui) F.PLAY else F.HIDDEN) }
    LaunchedEffect(Unit) { focus(F.PLAY) }
    LaunchedEffect(c.error) { if (c.error != null) { ui = true; panel = null } }

    BackHandler {
        when {
            panel == "eps" && de.jellydroid.launcher.ui.Dropdowns.open != null -> de.jellydroid.launcher.ui.Dropdowns.open = null
            panel == "set" && de.jellydroid.launcher.ui.Dropdowns.open != null -> de.jellydroid.launcher.ui.Dropdowns.open = null
            panel == "set" && view != null -> { view = null; focus(F.PANEL) }
            panel != null -> closePanel()
            seek != null -> { seek = null; activity++ }
            ui && c.playing && c.error == null -> hideUi()
            else -> c.exit()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val k = e.nativeKeyEvent.keyCode
                val rep = e.nativeKeyEvent.repeatCount
                when (k) {
                    AKey.KEYCODE_MEDIA_PLAY_PAUSE, AKey.KEYCODE_MEDIA_PLAY, AKey.KEYCODE_MEDIA_PAUSE -> {
                        if (k == AKey.KEYCODE_MEDIA_PAUSE && !c.playing || k == AKey.KEYCODE_MEDIA_PLAY && c.playing) return@onPreviewKeyEvent true
                        c.togglePlay(); if (!ui && panel == null) showUi(F.PLAY); return@onPreviewKeyEvent true
                    }
                    AKey.KEYCODE_MEDIA_FAST_FORWARD -> { c.jump(10_000); showUi(null); return@onPreviewKeyEvent true }
                    AKey.KEYCODE_MEDIA_REWIND -> { c.jump(-10_000); showUi(null); return@onPreviewKeyEvent true }
                    AKey.KEYCODE_MEDIA_NEXT -> { c.playNext(); return@onPreviewKeyEvent true }
                }
                if (panel != null || c.error != null) return@onPreviewKeyEvent false
                val left = k == AKey.KEYCODE_DPAD_LEFT; val right = k == AKey.KEYCODE_DPAD_RIGHT
                val ok = k == AKey.KEYCODE_DPAD_CENTER || k == AKey.KEYCODE_ENTER || k == AKey.KEYCODE_NUMPAD_ENTER
                val up = k == AKey.KEYCODE_DPAD_UP; val down = k == AKey.KEYCODE_DPAD_DOWN
                if (!ui) {
                    val ov = focusedOverlay
                    if (ov == F.SKIP || ov == F.NEXT_GO) {
                        if (ok) return@onPreviewKeyEvent false
                        if (ov == F.NEXT_GO && (left || right)) return@onPreviewKeyEvent false
                        if (up) { showUi(F.PLAY); return@onPreviewKeyEvent true }
                        showUi(F.TIMELINE); if (left || right) doSeek(right, rep); return@onPreviewKeyEvent true
                    }
                    when {
                        left || right -> { showUi(F.TIMELINE); doSeek(right, rep) }
                        ok -> { c.togglePlay(); showUi(F.PLAY) }
                        up || down -> showUi(F.PLAY)
                        else -> return@onPreviewKeyEvent false
                    }
                    return@onPreviewKeyEvent true
                }
                activity++
                false
            },
    ) {
        Video(c)
        // Bis das Bild kommt: Hintergrundbild des Titels
        if (c.loading && c.positionMs < 500 || c.error != null) {
            item?.image?.let { RemoteImage(it, Modifier.fillMaxSize()) }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .55f)))
        }

        val subBottom by animateDpAsState(if (ui && panel == null) 196.dp else 64.dp, tween(300), label = "sub")
        Subtitles(c, subBottom, nextOn)

        val scrim by animateFloatAsState(if (ui || panel != null || c.error != null) 1f else 0f, tween(300), label = "scrim")
        Box(
            Modifier.fillMaxSize().graphicsAlpha(scrim).background(
                Brush.verticalGradient(0f to Color.Black.copy(alpha = .6f), .26f to Color.Transparent, .48f to Color.Transparent, 1f to Color.Black.copy(alpha = .85f)),
            ),
        )

        // Fokushalter, solange keine Leiste zu sehen ist
        Box(
            Modifier.size(1.dp).track(F.HIDDEN).focusRequester(fr.getValue(F.HIDDEN))
                .focusProperties { canFocus = !ui && panel == null }
                .onFocusChanged { if (it.isFocused) focusedOverlay = null }
                .focusable(),
        )

        if (c.perf) {
            val top by animateDpAsState(if (ui && panel == null) 104.dp else 32.dp, tween(300), label = "perf")
            PerfBox(c, Modifier.padding(start = 48.dp, top = top))
        }

        val showBars = ui && panel == null
        AnimatedVisibility(showBars, enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { -it / 8 }, exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { -it / 8 }, modifier = Modifier.align(Alignment.TopStart)) {
            PlayerTopBar(item?.title ?: "", item?.line ?: "", Modifier.track(F.BACK).focusRequester(fr.getValue(F.BACK)).focusProperties { down = fr.getValue(F.TIMELINE) }) { c.exit() }
        }
        AnimatedVisibility(showBars, enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }, exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { it / 8 }, modifier = Modifier.align(Alignment.BottomStart)) {
            BottomBar(
                c, seek, fr,
                onSeek = { right, rep -> doSeek(right, rep) },
                onCommit = { if (seek != null) commitSeek() else c.togglePlay() },
                onCancelSeek = { seek = null },
                onEpisodes = { openPanel("eps") },
                onSettings = { openPanel("set") },
                onOverlay = { focusedOverlay = null },
                onTimelineUp = { focus(when { introOn -> F.SKIP; nextOn -> F.NEXT_GO; else -> F.BACK }) },
                track = { m, t -> m.track(t) },
            )
        }

        val overlayBottom by animateDpAsState(if (ui) 184.dp else 48.dp, tween(300), label = "ov")
        if (introOn) {
            PillButton(
                "Intro überspringen", primary = true, onClick = { c.skipIntro(); activity++ },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 48.dp, bottom = overlayBottom)
                    .track(F.SKIP).focusRequester(fr.getValue(F.SKIP)).onFocusChanged { if (it.isFocused) focusedOverlay = F.SKIP }
                    .focusProperties { up = fr.getValue(F.BACK); down = fr.getValue(F.TIMELINE) },
            )
        }
        if (nextOn && next != null) {
            NextCard(c, next, Modifier.align(Alignment.BottomEnd).padding(end = 32.dp, bottom = if (ui) 184.dp else 32.dp), fr.getValue(F.NEXT_GO), fr.getValue(F.BACK), fr.getValue(F.TIMELINE), onFocus = { focusedOverlay = it; focusedNow[F.NEXT_GO] = it == F.NEXT_GO }) {
                c.dismissNext(); showUi(F.PLAY)
            }
        }

        if (panel != null) {
            Box(Modifier.align(Alignment.CenterEnd).padding(24.dp).fillMaxHeight().width(360.dp)) {
                AnimatedVisibility(true, enter = fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 9 }) {
                    Box(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(40.dp)).background(PanelSurface)
                            .border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(40.dp)),
                    ) {
                        if (panel == "eps") EpisodesPanel(c, fr.getValue(F.PANEL)) { id -> panel = null; c.playEpisode(id); showUi(F.PLAY) }
                        else SettingsPanel(c, view, cat, fr.getValue(F.PANEL), onView = { view = it; focus(F.PANEL) }, onCat = { cat = it })
                    }
                }
            }
        }

        c.error?.let { msg ->
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(msg, style = LauncherType.Headline.copy(fontSize = 24.sp, lineHeight = 30.sp), color = Color.White, textAlign = TextAlign.Center)
                PillButton("Zurück", primary = true, onClick = { c.exit() }, modifier = Modifier.focusRequester(fr.getValue(F.PLAY)))
            }
            LaunchedEffect(msg) { focus(F.PLAY) }
        }
    }
}

private fun Modifier.graphicsAlpha(a: Float) = this.graphicsLayer { alpha = a }

/** Bild: SurfaceView (HDR-fähig), eingepasst und mit Zoom 50–200 %. */
@Composable
private fun Video(c: PlayerController) {
    val zoom = PlayerController.ZOOM[c.zoom] / 100f
    val aspect = c.videoAspect
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx -> SurfaceView(ctx).also { c.exo.setVideoSurfaceView(it) } },
            modifier = Modifier.layout { m, cons ->
                val W = cons.maxWidth.toFloat(); val H = cons.maxHeight.toFloat()
                val fitW: Float; val fitH: Float
                if (W / H > aspect) { fitH = H; fitW = H * aspect } else { fitW = W; fitH = W / aspect }
                val w = (fitW * zoom).toInt().coerceAtLeast(1); val h = (fitH * zoom).toInt().coerceAtLeast(1)
                val p = m.measure(Constraints.fixed(w, h))
                layout(cons.maxWidth, cons.maxHeight) { p.place(((W - w) / 2).toInt(), ((H - h) / 2).toInt()) }
            },
        )
    }
}

@Composable
private fun Subtitles(c: PlayerController, bottom: androidx.compose.ui.unit.Dp, nextOn: Boolean) {
    val cues = c.exoCues
    if (cues != null && cues.cues.isNotEmpty()) {
        AndroidView(
            factory = { SubtitleView(it) },
            update = { it.setCues(cues.cues); it.setBottomPaddingFraction(.08f) },
            modifier = Modifier.fillMaxSize(),
        )
        return
    }
    val text = c.subText ?: return
    val size = when (c.subSize) { 0 -> 16.sp; 2 -> 26.sp; else -> 20.sp }
    Box(Modifier.fillMaxSize().padding(start = 48.dp, end = if (nextOn) 348.dp else 48.dp, bottom = bottom), contentAlignment = Alignment.BottomCenter) {
        Text(
            text,
            style = androidx.compose.ui.text.TextStyle(fontFamily = TextFont, fontWeight = FontWeight.Medium, fontSize = size, lineHeight = size * 1.5f, textAlign = TextAlign.Center),
            color = Color.White,
            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color.Black.copy(alpha = .6f)).padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
internal fun PlayerTopBar(title: String, line: String, backModifier: Modifier, onBack: () -> Unit) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(10_000) } }
    Row(Modifier.fillMaxWidth().padding(start = 48.dp, end = 48.dp, top = 32.dp), verticalAlignment = Alignment.Top) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconButton(onBack, backModifier, size = 48.dp) { BackIcon(it, Modifier.size(20.dp)) }
            Column {
                Text(title, style = LauncherType.Headline.copy(fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.02).sp * 28), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (line.isNotBlank()) Text(line, style = LauncherType.Body.copy(fontSize = 14.sp), color = Dim, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Text(hhmm(now), style = LauncherType.Clock, color = Color.White)
    }
}

@Composable
private fun BottomBar(
    c: PlayerController,
    seek: Long?,
    fr: Map<F, FocusRequester>,
    onSeek: (Boolean, Int) -> Unit,
    onCommit: () -> Unit,
    onCancelSeek: () -> Unit,
    onEpisodes: () -> Unit,
    onSettings: () -> Unit,
    onOverlay: () -> Unit,
    onTimelineUp: () -> Unit,
    track: (Modifier, F) -> Modifier,
) {
    val src = c.source
    val next = c.nextEpisode()
    val prev = c.prevEpisode()
    Column(Modifier.fillMaxWidth().padding(start = 48.dp, end = 48.dp, bottom = 32.dp).onFocusChanged { if (it.hasFocus) onOverlay() }) {
        if (!src?.tech.isNullOrEmpty()) {
            Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                src!!.tech.forEach { t ->
                    Text(
                        t, style = LauncherType.Tile.copy(fontSize = 11.sp), color = Dim,
                        modifier = Modifier.border(1.dp, Color.White.copy(alpha = .3f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Timeline(
            c.positionMs, c.durationMs, seek, fr.getValue(F.TIMELINE), onSeek, onCommit, onCancelSeek, down = fr.getValue(F.PLAY), onUp = onTimelineUp,
            track = { track(it, F.TIMELINE) }, intro = c.intro, outro = c.outro,
        ) { at, m -> Preview(c, at, m) }
        TimeRow(seek ?: c.positionMs, c.durationMs)
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Vorige/nächste Folge: kleinere Symbolknöpfe (40) auf der Mittellinie der Reihe
            if (prev != null) IconButton({ c.playPrev() }, size = 40.dp) { de.jellydroid.launcher.ui.PrevTrackIcon(it, Modifier.size(18.dp)) }
            IconButton({ c.jump(-10_000) }, size = 48.dp) { Jump10Icon(it, false, Modifier.size(22.dp)) }
            IconButton({ c.togglePlay() }, track(Modifier, F.PLAY).focusRequester(fr.getValue(F.PLAY)), size = 48.dp) {
                if (c.playing) PauseIcon(it, Modifier.size(22.dp)) else PlayIcon(it, Modifier.size(22.dp))
            }
            IconButton({ c.jump(10_000) }, size = 48.dp) { Jump10Icon(it, true, Modifier.size(22.dp)) }
            if (next != null) IconButton({ c.playNext() }, size = 40.dp) { de.jellydroid.launcher.ui.NextTrackIcon(it, Modifier.size(18.dp)) }
            Spacer(Modifier.width(12.dp))
            if (c.episodes.isNotEmpty()) PillButton("Folgen", primary = false, onClick = onEpisodes, modifier = Modifier.focusRequester(fr.getValue(F.EPISODES_BTN)))
            Spacer(Modifier.weight(1f))
            IconButton(onSettings, Modifier.focusRequester(fr.getValue(F.SETTINGS_BTN)), size = 48.dp) { GearIcon(it, Modifier.size(22.dp)) }
        }
    }
}

/** Unter der Zeitleiste: Stelle, „Endet um“ und Rest. */
@Composable
internal fun TimeRow(pos: Long, durationMs: Long) {
    val rest = (durationMs - pos).coerceAtLeast(0)
    val timeStyle = androidx.compose.ui.text.TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(fmt(pos), style = timeStyle, color = Dim, modifier = Modifier.weight(1f))
        Text("Endet um ${hhmm(System.currentTimeMillis() + rest)}", style = timeStyle, color = Dim)
        Text("·", style = timeStyle, color = Dim.copy(alpha = .6f), modifier = Modifier.padding(horizontal = 6.dp))
        Text("−" + fmt(rest), style = timeStyle, color = Dim)
    }
}

/** Zeitleiste: Ruhe 4 dp, Fokus 8 dp mit Knopf 16; links/rechts spult mit Vorschau, OK springt hin. */
@Composable
internal fun Timeline(
    positionMs: Long, durationMs: Long, seek: Long?, fr: FocusRequester, onSeek: (Boolean, Int) -> Unit, onCommit: () -> Unit, onCancelSeek: () -> Unit, down: FocusRequester, onUp: () -> Unit, track: (Modifier) -> Modifier,
    intro: Segment? = null, outro: Segment? = null, preview: @Composable (Long, Modifier) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val dur = durationMs.coerceAtLeast(1)
    val pos = seek ?: positionMs
    val f = (pos.toFloat() / dur).coerceIn(0f, 1f)
    val played = (positionMs.toFloat() / dur).coerceIn(0f, 1f)
    val track by animateDpAsState(if (focused) 8.dp else 4.dp, tween(150), label = "tr")
    BoxWithConstraints(
        track(Modifier.fillMaxWidth().height(24.dp))
            .focusRequester(fr)
            .focusProperties { this.down = down }
            .onKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (e.nativeKeyEvent.keyCode) {
                    AKey.KEYCODE_DPAD_LEFT -> { onSeek(false, e.nativeKeyEvent.repeatCount); true }
                    AKey.KEYCODE_DPAD_RIGHT -> { onSeek(true, e.nativeKeyEvent.repeatCount); true }
                    AKey.KEYCODE_DPAD_CENTER, AKey.KEYCODE_ENTER -> { onCommit(); true }
                    AKey.KEYCODE_DPAD_UP -> { if (seek != null) onCancelSeek(); onUp(); true }
                    AKey.KEYCODE_DPAD_DOWN -> { if (seek != null) onCancelSeek(); false }
                    else -> false
                }
            }
            .focusable(interactionSource = interaction),
        contentAlignment = Alignment.CenterStart,
    ) {
        val w = maxWidth
        Box(Modifier.fillMaxWidth().height(track).clip(RoundedCornerShape(track / 2)).background(Color.White.copy(alpha = .25f))) {
            intro?.let { s -> Box(Modifier.offset(x = w * (s.startMs.toFloat() / dur)).width(w * ((s.endMs - s.startMs).toFloat() / dur)).fillMaxHeight().background(Color.White.copy(alpha = .22f))) }
            outro?.let { s -> Box(Modifier.offset(x = w * (s.startMs.toFloat() / dur)).width(w * ((s.endMs - s.startMs).coerceAtLeast(0).toFloat() / dur)).fillMaxHeight().background(Color.White.copy(alpha = .22f))) }
            Box(Modifier.fillMaxHeight().width(w * played).background(Color.White))
        }
        if (focused) {
            Box(
                Modifier.offset(x = w * f - 8.dp).size(16.dp)
                    .border(5.dp, Color.White.copy(alpha = .25f), CircleShape).padding(0.dp).clip(CircleShape).background(Color.White),
            )
        }
        if (seek != null) {
            val x = (w * f).coerceIn(80.dp, (w - 80.dp).coerceAtLeast(80.dp))
            preview(seek, Modifier.layout { m, _ ->
                // eigene Messung ohne die 24-dp-Höhe der Zeitleiste, sonst wird das Bild zum Schlitz
                val p = m.measure(Constraints())
                layout(0, 0) { p.place(x.roundToPx() - p.width / 2, -12.dp.roundToPx() - 6.dp.roundToPx() - p.height) }
            })
        }
    }
}

/** Vorschau 160 × 90 über dem Knopf: Trickplay-Bild von Jellyfin (falls vorhanden) und die Zeit. */
@Composable
private fun Preview(c: PlayerController, posMs: Long, modifier: Modifier) {
    val item = c.item
    val tp = item?.trickplay
    Column(modifier.width(160.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (tp != null && tp.count > 0 && tp.intervalMs > 0) {
            val n = (posMs / tp.intervalMs).toInt().coerceIn(0, tp.count - 1)
            val perTile = tp.tileW * tp.tileH
            val url = c.api.trickplayTileUrl(item.id, tp, n / perTile)
            var bmp by remember(url) { mutableStateOf<ImageBitmap?>(ImageCache.peek(url)) }
            LaunchedEffect(url) { if (bmp == null) bmp = ImageCache.load(url) }
            val inTile = n % perTile
            Box(Modifier.size(160.dp, 90.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF1E2330)).border(2.dp, Color.White, RoundedCornerShape(12.dp))) {
                bmp?.let { b ->
                    Canvas(Modifier.fillMaxSize()) {
                        drawImage(
                            b, srcOffset = IntOffset((inTile % tp.tileW) * tp.width, (inTile / tp.tileW) * tp.height), srcSize = IntSize(tp.width, tp.height),
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                        )
                    }
                }
            }
        } else Spacer(Modifier.height(90.dp))
        PreviewTime(posMs)
    }
}

@Composable
internal fun PreviewTime(posMs: Long) =
    Text(fmt(posMs), style = androidx.compose.ui.text.TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp), color = Color.White)

/** Karte „Nächste Folge“ (wie Klingel: Rundung 32, Innen 16), läuft 10 s und spielt dann weiter. */
@Composable
private fun NextCard(c: PlayerController, ep: Episode, modifier: Modifier, goFr: FocusRequester, upFr: FocusRequester, downFr: FocusRequester, onFocus: (F?) -> Unit, onCredits: () -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    // Countdown hält an, solange pausiert ist
    val p = (c.nextElapsedMs / 10_000f).coerceIn(0f, 1f)
    Column(
        modifier.width(300.dp).clip(shape).background(PanelSurface).border(1.dp, Color.White.copy(alpha = .16f), shape).padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(96.dp, 54.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1E2330))) { RemoteImage(ep.image, Modifier.fillMaxSize()) }
            Column {
                Text("Nächste Folge", style = LauncherType.Body.copy(fontSize = 12.sp), color = Dim)
                Text("${ep.episodeNo} · ${ep.name}", style = LauncherType.Row.copy(fontSize = 15.sp), color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
            }
        }
        // Ladeleiste über den Knöpfen (wie die Klingel)
        Box(Modifier.fillMaxWidth().height(2.5.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = .12f))) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(p).background(Color.White.copy(alpha = .62f)))
        }
        // Knöpfe 12 vom Rand und vom Boden (32 = 12 + 20)
        Row(Modifier.fillMaxWidth().bleed(4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("Jetzt ansehen", primary = true, fill = true, onClick = { c.playNext() }, modifier = Modifier.weight(1f).focusRequester(goFr).onFocusChanged { if (it.isFocused) onFocus(F.NEXT_GO) }.focusProperties { up = upFr; down = downFr })
            PillButton("Abspann", primary = false, fill = true, onClick = onCredits, modifier = Modifier.weight(1f).onFocusChanged { if (it.isFocused) onFocus(F.NEXT_GO) }.focusProperties { up = upFr; down = downFr })
        }
    }
}

@Composable
private fun PerfBox(c: PlayerController, modifier: Modifier) {
    val src = c.source ?: return
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1000); tick++ } }
    @Suppress("UNUSED_EXPRESSION") tick
    val vf = c.exo.videoFormat
    val af = c.exo.audioFormat
    val q = c.qualities().getOrNull(c.quality)
    val video = listOfNotNull(
        (vf?.sampleMimeType ?: "").substringAfter('/').uppercase().replace("AVC", "H.264").replace("HEVC", "HEVC").ifBlank { src.video },
        vf?.let { if (it.height > 0) "${it.height}p" else null },
    ).joinToString(" · ")
    val bitrate = when {
        src.directPlay && src.bitrate > 0 -> PlayerController.mbit(src.bitrate)
        q?.bitrate != null -> PlayerController.mbit(q.bitrate)
        else -> "–"
    }
    val audioMime = (af?.sampleMimeType ?: "").substringAfter('/').uppercase()
    val audio = listOfNotNull(audioMime.ifBlank { null }, af?.channelCount?.takeIf { it > 0 }?.let { "$it Kanäle" }, if (c.audioDecoded) "PCM" else "Durchleitung").joinToString(" · ")
    val rows = listOf(
        "Wiedergabe" to if (src.directPlay) "Direct Play" else "Transcoding (HLS)",
        "Video" to video, "Bitrate" to bitrate, "Audio" to audio,
        "Puffer" to "${c.bufferSec()} s", "Ausgelassen" to "${c.droppedFrames} Frames",
    )
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xB80A0C12)).border(1.dp, Color.White.copy(alpha = .14f), RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        rows.forEach { (a, b) ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(a, style = LauncherType.Body.copy(fontSize = 11.sp, lineHeight = 16.sp), color = Dim, modifier = Modifier.width(72.dp))
                Text(b, style = androidx.compose.ui.text.TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp), color = Color.White)
            }
        }
    }
}

// ---------- Seitenfeld: Folgen ----------

@Composable
private fun EpisodesPanel(c: PlayerController, first: FocusRequester, onPlay: (String) -> Unit) {
    val item = c.item ?: return
    val seasons = c.episodes.map { it.seasonNo }.distinct().sorted()
    var season by remember { mutableIntStateOf(item.seasonNo) }
    val eps = c.episodes.filter { it.seasonNo == season }.ifEmpty { c.episodes }
    val cur = eps.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
    val scroll = rememberScrollState()
    val density = LocalDensity.current
    val pill = remember { FocusRequester() }
    val dd = de.jellydroid.launcher.ui.Dropdowns
    val open = dd.open == "season"
    DisposableEffect(Unit) { onDispose { if (dd.open == "season") dd.open = null } }
    LaunchedEffect(season) { scroll.scrollTo(with(density) { (cur * 74).dp.roundToPx() - 120 }.coerceAtLeast(0)) }
    var wasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(open) { if (open) wasOpen = true else if (wasOpen) { wasOpen = false; repeat(3) { withFrameNanos { }; runCatching { pill.requestFocus() } } } }
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp)) {
        // Oben nur die Staffel-Pille (48 hoch, Display 600 18, Pfeil im Kreis 32); die Liste überlagert die Folgen
        Box(Modifier.padding(bottom = 12.dp).zIndex(if (open) 5f else 0f)) {
            SeasonPill(
                "Staffel $season", open,
                Modifier.fillMaxWidth().focusRequester(pill)
                    .then(if (seasons.size <= 1 || item.id !in eps.map { it.id }) Modifier.focusRequester(first) else Modifier)
                    .onPreviewKeyEvent { e ->
                        // offen: runter in die Liste, sonst nirgendwohin
                        if (!open || e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (e.nativeKeyEvent.keyCode) {
                            AKey.KEYCODE_DPAD_UP, AKey.KEYCODE_DPAD_LEFT, AKey.KEYCODE_DPAD_RIGHT -> true
                            else -> false
                        }
                    },
            ) { if (seasons.size > 1) dd.open = if (open) null else "season" }
            if (open) {
                de.jellydroid.launcher.ui.DropdownList(
                    seasons.map { "Staffel $it" }, seasons.indexOf(season),
                    onPick = { i -> dd.open = null; season = seasons[i] },
                    onClose = { dd.open = null },
                    maxHeight = 230.dp,
                    upFromFirst = pill,
                    modifier = Modifier.layout { m, cs ->
                        val p = m.measure(androidx.compose.ui.unit.Constraints(minWidth = cs.maxWidth, maxWidth = cs.maxWidth))
                        layout(0, 0) { p.place(0, 52.dp.roundToPx()) }
                    },
                )
            }
        }
        eps.forEachIndexed { i, e ->
            val interaction = remember { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            val fg = if (focused) InkInverse else Color.White
            Row(
                Modifier.fillMaxWidth().padding(bottom = 4.dp).clip(RoundedCornerShape(16.dp)).background(if (focused) Ink else Color.Transparent)
                    .then(if (i == cur && e.id == item.id) Modifier.focusRequester(first) else Modifier)
                    .clickable(interactionSource = interaction, indication = null) { onPlay(e.id) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(Modifier.size(96.dp, 54.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1E2330))) {
                    RemoteImage(e.image, Modifier.fillMaxSize())
                    val prog = if (e.played) 1f else e.progress
                    if (prog != null && e.id != item.id) {
                        Box(Modifier.align(Alignment.BottomCenter).padding(start = 6.dp, end = 6.dp, bottom = 6.dp).fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = .3f))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(prog).background(Color.White))
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("${e.episodeNo} · ${e.name}", style = LauncherType.Row, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val sub = when {
                        e.id == item.id -> "Läuft"
                        e.played -> listOfNotNull(e.runtimeMin?.let { "$it Min" }, "Gesehen").joinToString(" · ")
                        else -> e.runtimeMin?.let { "$it Min" } ?: ""
                    }
                    if (sub.isNotBlank()) Text(sub, style = LauncherType.Body.copy(fontSize = 12.sp), color = fg.copy(alpha = .7f), modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

/** Aufklapp-Pille (wie die Raumwahl der Sidebar): 48 hoch, rund, Ink 10 % + Rand 25 %, Fokus voll. */
@Composable
private fun SeasonPill(text: String, open: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val turn by animateFloatAsState(if (open) 180f else 0f, tween(200), label = "seaTurn")
    val fg = if (focused) InkInverse else Ink
    Row(
        modifier.height(48.dp).clip(CircleShape).background(if (focused) Ink else Ink.copy(alpha = .10f))
            .border(1.dp, if (focused) Color.Transparent else Ink.copy(alpha = .25f), CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp), color = fg, maxLines = 1, modifier = Modifier.weight(1f))
        Box(Modifier.size(32.dp).clip(CircleShape).background(if (focused) InkInverse.copy(alpha = .16f) else Ink.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
            de.jellydroid.launcher.ui.ChevronDownIcon(fg, Modifier.size(16.dp).graphicsLayer { rotationZ = turn })
        }
    }
}

// ---------- Seitenfeld: Einstellungen ----------

private val SUBSIZE = listOf("Klein", "Mittel", "Groß")
private val CHAN = listOf("Original", "5.1", "Stereo")

private fun ms(v: Int) = (if (v > 0) "+" else if (v < 0) "−" else "") + kotlin.math.abs(v) + " ms"

@Composable
private fun SettingsPanel(c: PlayerController, view: String?, cat: String, first: FocusRequester, onView: (String?) -> Unit, onCat: (String) -> Unit) {
    val src = c.source
    val isSeries = c.item?.type == "Episode"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        @Composable
        fun Head(t: String, back: () -> Unit = { onView(null) }) {
            Row(Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(back, size = 40.dp) { BackIcon(it, Modifier.size(18.dp)) }
                Text(t, style = LauncherType.Headline.copy(fontSize = 20.sp, lineHeight = 24.sp), color = Color.White)
            }
        }
        // Aufklappliste wie in der Konfiguration, die Liste über die volle Breite des Seitenfelds
        @Composable
        fun DD(key: String, label: String, options: List<String>, current: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit) =
            de.jellydroid.launcher.ui.DropdownRow(key, label, options, current, modifier, fullWidth = true, onPick = onPick)
        @Composable
        fun Sec(t: String) = Text(t, style = LauncherType.Body.copy(fontSize = 13.sp), color = Dim, modifier = Modifier.padding(start = 8.dp, top = 18.dp, bottom = 10.dp))

        when (view) {
            "audio" -> {
                Head("Audio")
                val auds = src?.audio.orEmpty()
                DD("pAudio", "Tonspur", auds.map { it.label }, auds.indexOfFirst { it.index == c.audioIndex }.coerceAtLeast(0), Modifier.focusRequester(first)) { c.chooseAudio(auds[it].index) }
                de.jellydroid.launcher.ui.StepperRow("Verzögerung", ms(c.audioDelayMs)) { c.stepAudioDelay(it) }
                DD("pChan", "Kanäle", CHAN, c.channels) { c.chooseChannels(it) }
            }
            "sleep" -> {
                Head("Sleeptimer")
                var h by remember { mutableIntStateOf(0) }
                var m by remember { mutableIntStateOf(30) }
                OptionRow("Aus", c.sleep == Sleep.Off, if (c.sleep == Sleep.Off) Modifier.focusRequester(first) else Modifier) { c.chooseSleep(Sleep.Off); onView(null) }
                OptionRow(if (isSeries) "Ende der Folge" else "Ende des Films", c.sleep == Sleep.EndOfMedium, if (c.sleep == Sleep.EndOfMedium) Modifier.focusRequester(first) else Modifier) { c.chooseSleep(Sleep.EndOfMedium); onView(null) }
                Sec("Eigene Zeit")
                de.jellydroid.launcher.ui.StepperRow("Stunden", h.toString(), if (c.sleep is Sleep.At) Modifier.focusRequester(first) else Modifier) { h = (h + it).coerceIn(0, 12) }
                de.jellydroid.launcher.ui.StepperRow("Minuten", m.toString()) { m = (m + it + 60) % 60 }
                val can = h > 0 || m > 0
                PillButton(
                    "Timer starten", primary = true, fill = true,
                    onClick = { if (can) { c.chooseSleep(Sleep.At(System.currentTimeMillis() + (h * 60L + m) * 60_000L)); onView(null) } },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).graphicsAlpha(if (can) 1f else .38f),
                )
            }
            "info" -> {
                Head("Dateiinfo")
                if (src != null) {
                    val kv = listOf(
                        "Container" to src.container,
                        "Größe" to if (src.sizeBytes > 0) String.format(Locale.GERMANY, "%.1f GB", src.sizeBytes / 1e9) else "–",
                        "Dauer" to fmt(c.durationMs),
                        "Video" to listOfNotNull(src.video.ifBlank { null }, if (src.videoWidth > 0) "${src.videoWidth} × ${src.videoHeight}" else null, src.tech.firstOrNull { it.contains("HDR") || it.contains("Dolby Vision") || it == "HLG" }).joinToString(" · "),
                        "Bildrate" to src.frameRate,
                        "Farbtiefe" to src.colorDepth,
                        "Bitrate" to if (src.bitrate > 0) PlayerController.mbit(src.bitrate) else "–",
                        "Audio" to src.audio.joinToString("\n") { it.label },
                        "Untertitel" to src.subs.joinToString("\n") { it.label }.ifBlank { "keine" },
                        "Wiedergabe" to if (src.directPlay) "Direct Play" else "Transcoding",
                        "Datei" to src.fileName,
                    ).filter { it.second.isNotBlank() }
                    // Jede Zeile einzeln fokussierbar (Fokus voll Ink, Radius 12), das Seitenfeld scrollt mit
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        kv.forEachIndexed { i, (a, b) -> InfoRow(a, b, last = i == kv.lastIndex, modifier = if (i == 0) Modifier.focusRequester(first) else Modifier) }
                    }
                }
            }
            "subs" -> {
                Head("Untertitel")
                val subs = src?.subs.orEmpty()
                DD("pSub", "Spur", listOf("Aus") + subs.map { it.label }, subs.indexOfFirst { it.index == c.subIndex } + 1, Modifier.focusRequester(first)) { c.chooseSub(if (it == 0) -1 else subs[it - 1].index) }
                de.jellydroid.launcher.ui.StepperRow("Größe", SUBSIZE[c.subSize]) { c.stepSubSize(it) }
                de.jellydroid.launcher.ui.StepperRow("Synchronisation", ms(c.subDelayMs)) { c.stepSubDelay(it) }
            }
            else -> {
                Text("Einstellungen", style = LauncherType.Headline.copy(fontSize = 20.sp, lineHeight = 24.sp), color = Color.White, modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 12.dp))
                // Eine Liste (ohne Chips): Qualität, Audio, Untertitel, Zoom, Sleeptimer, Leistungsanzeige, Dateiinfo
                // Qualität direkt als Aufklappliste (kein Untermenü)
                DD("pQual", "Qualität", c.qualities().map { it.label }, c.quality, Modifier.focusRequester(first)) { c.chooseQuality(it) }
                val a = src?.audio?.firstOrNull { it.index == c.audioIndex }
                de.jellydroid.launcher.ui.NavRow("Audio", (a?.language ?: a?.label ?: "–").replaceFirstChar { it.uppercase() }.take(14)) { onView("audio") }
                val sub = src?.subs?.firstOrNull { it.index == c.subIndex }
                de.jellydroid.launcher.ui.NavRow("Untertitel", sub?.label?.take(14) ?: "Aus") { onView("subs") }
                val z = PlayerController.ZOOM[c.zoom]
                de.jellydroid.launcher.ui.StepperRow("Zoom", if (z == 100) "Original" else "$z %") { c.stepZoom(it) }
                de.jellydroid.launcher.ui.NavRow("Sleeptimer", sleepLabel(c.sleep, isSeries)) { onView("sleep") }
                de.jellydroid.launcher.ui.ToggleRow("Leistungsanzeige", c.perf) { c.perf = it }
                de.jellydroid.launcher.ui.NavRow("Dateiinfo", "") { onView("info") }
            }
        }
        // Offene Liste ragt über das letzte Feld hinaus: Platz zum Mitscrollen
        if (de.jellydroid.launcher.ui.Dropdowns.open != null) Spacer(Modifier.height(240.dp))
    }
}

/** Zeile der Dateiinfo: einzeln fokussierbar, Fokus voll Ink (Radius 12), Bezeichnung dann 62 %. */
@Composable
private fun InfoRow(label: String, value: String, last: Boolean, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val fg = if (focused) InkInverse else Color.White
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (focused) Ink else Color.Transparent).focusable(interactionSource = interaction)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(label, style = LauncherType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp), color = if (focused) fg.copy(alpha = .62f) else Dim, modifier = Modifier.width(84.dp))
            Text(value, style = LauncherType.Body.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium), color = fg)
        }
        if (!last && !focused) Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .08f)))
        else if (!last) Spacer(Modifier.height(1.dp))
    }
}

@Composable
private fun sleepLabel(s: Sleep, series: Boolean): String {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(s) { while (s is Sleep.At) { delay(15_000); tick++ } }
    @Suppress("UNUSED_EXPRESSION") tick
    return when (s) {
        Sleep.Off -> "Aus"
        Sleep.EndOfMedium -> if (series) "Ende der Folge" else "Ende des Films"
        is Sleep.At -> {
            val n = ((s.atMillis - System.currentTimeMillis()) / 60_000 + 1).coerceAtLeast(1)
            "noch " + if (n >= 60) "${n / 60} h ${n % 60} Min" else "$n Min"
        }
    }
}

/** Auswahlzeile: wie eine Zeile der Konfiguration, die gewählte ist grün (wie der Auswahl-Chip). */
@Composable
private fun OptionRow(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(24.dp)
    val bg = when { selected -> ChoiceGreen; focused -> Ink; else -> Ink.copy(alpha = .04f) }
    val fg = when { selected -> LauncherColors.TextOnLight; focused -> InkInverse; else -> Ink }
    Box(
        modifier.fillMaxWidth().padding(bottom = 8.dp).height(48.dp).clip(shape).background(bg)
            .border(if (selected && focused) 2.dp else 1.dp, if (selected && focused) Ink else if (selected || focused) Color.Transparent else Ink.copy(alpha = .1f), shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(start = 20.dp, end = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, style = LauncherType.Body.copy(fontSize = 15.sp), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 300.dp))
    }
}

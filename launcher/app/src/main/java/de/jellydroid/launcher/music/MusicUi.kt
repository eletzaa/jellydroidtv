package de.jellydroid.launcher.music

import android.graphics.Bitmap
import android.view.KeyEvent as AKey
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Text
import de.jellydroid.launcher.home.HaEntity
import de.jellydroid.launcher.jellyfin.ImageCache
import de.jellydroid.launcher.music.Music.artist
import de.jellydroid.launcher.music.Music.canSeek
import de.jellydroid.launcher.music.Music.cover
import de.jellydroid.launcher.music.Music.durationSec
import de.jellydroid.launcher.music.Music.positionSec
import de.jellydroid.launcher.music.Music.quality
import de.jellydroid.launcher.music.Music.title
import de.jellydroid.launcher.ui.BackIcon
import de.jellydroid.launcher.ui.DisplayFont
import de.jellydroid.launcher.ui.Ink
import de.jellydroid.launcher.ui.InkInverse
import de.jellydroid.launcher.ui.NextTrackIcon
import de.jellydroid.launcher.ui.PauseIcon
import de.jellydroid.launcher.ui.PlayIcon
import de.jellydroid.launcher.ui.PrevTrackIcon
import de.jellydroid.launcher.ui.TextFont
import kotlinx.coroutines.delay

private val EaseOutQuint = CubicBezierEasing(.22f, 1f, .36f, 1f)
private val Ease = CubicBezierEasing(.4f, 0f, .2f, 1f)

/** Content of the music capsule in the bar (the bar provides the glass surface): cover 34, previous, play/pause, next. */
@Composable
fun MusicCapsuleContent(e: HaEntity) {
    val context = LocalContext.current
    Row(Modifier.padding(5.dp), verticalAlignment = Alignment.CenterVertically) {
        CoverButton(e.cover(context)) { Music.fullscreen = true }
        Spacer(Modifier.size(2.dp))
        BarButton({ Music.prev(e) }) { PrevTrackIcon(it) }
        BarButton({ Music.playPause(e) }) { if (e.state == "playing") PauseIcon(it) else PlayIcon(it) }
        BarButton({ Music.next(e) }) { NextTrackIcon(it) }
    }
}

/** Round cover 34, also the button for the full screen player; focus = ring 3 inside. */
@Composable
private fun CoverButton(url: String?, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        Modifier.size(34.dp).clip(CircleShape).background(Ink.copy(alpha = .12f))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Cover(url, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().border(if (focused) 3.dp else 1.dp, if (focused) Ink else Ink.copy(alpha = .14f), CircleShape))
    }
}

/** Icon button like in the system bar: 34 round, focus full ink. */
@Composable
private fun BarButton(onClick: () -> Unit, icon: @Composable (Color) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        Modifier.size(34.dp).clip(CircleShape).background(if (focused) Ink else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { icon(if (focused) InkInverse else Ink) }
}

@Composable
private fun Cover(url: String?, modifier: Modifier) {
    var bmp by remember(url) { mutableStateOf(url?.let { ImageCache.peek(it) }) }
    LaunchedEffect(url) { if (url != null && bmp == null) bmp = ImageCache.load(url) }
    bmp?.let { Image(it, null, contentScale = ContentScale.Crop, modifier = modifier) }
}

/** Blurred copy of the cover: heavily scaled down and up again (blur is not available as an effect on Android 11). */
private fun blurred(src: ImageBitmap): ImageBitmap {
    val b = src.asAndroidBitmap().let { if (it.config == Bitmap.Config.HARDWARE) it.copy(Bitmap.Config.ARGB_8888, false) else it }
    val tiny = Bitmap.createScaledBitmap(b, 8, 8, true)
    val mid = Bitmap.createScaledBitmap(tiny, 48, 48, true)
    return mid.asImageBitmap()
}

/** Saturation 1.9 and brightness 1.25 as in the UI workshop. */
private val GlowFilter: ColorFilter = run {
    val m = ColorMatrix().apply { setToSaturation(1.9f) }
    val b = ColorMatrix(floatArrayOf(1.25f, 0f, 0f, 0f, 0f, 0f, 1.25f, 0f, 0f, 0f, 0f, 0f, 1.25f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))
    m.timesAssign(b)
    ColorFilter.colorMatrix(m)
}

/**
 * Full screen player: deep black, cover on the left (340, radius 32) with a glow of its colors,
 * receiver, title, artist, quality chips, timeline and buttons on the right.
 * After 10 s without a key, back and the button row fade out, the glow gets weaker (.55 -> .22);
 * any key wakes it up and works as usual.
 */
@Composable
fun MusicFullscreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val e = Music.active(context)
    // If nothing plays via the receiver any more, the player closes
    LaunchedEffect(e == null) { if (e == null) { delay(1500); if (Music.active(context) == null) onClose() } }
    // With Music Assistant, quality comes via get_queue (not as an attribute)
    LaunchedEffect(e?.id, e?.title) { e?.let { Music.loadQuality(it) } }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        if (e == null) { Box(Modifier.fillMaxSize().background(Color.Black)); return@Dialog }
        var idle by remember { mutableStateOf(false) }
        var activity by remember { mutableIntStateOf(0) }
        var last by remember { mutableStateOf("play") }
        val back = remember { FocusRequester() }
        val prev = remember { FocusRequester() }
        val play = remember { FocusRequester() }
        val next = remember { FocusRequester() }
        val timeline = remember { FocusRequester() }
        val holder = remember { FocusRequester() }
        val focusManager = LocalFocusManager.current
        fun req(k: String) = when (k) { "back" -> back; "prev" -> prev; "next" -> next; "timeline" -> timeline; else -> play }
        var focusTo by remember { mutableStateOf<String?>("play") }
        var moveAfter by remember { mutableStateOf<FocusDirection?>(null) }
        LaunchedEffect(focusTo) {
            val k = focusTo ?: return@LaunchedEffect
            repeat(4) { withFrameNanos { }; runCatching { req(k).requestFocus() } }
            moveAfter?.let { runCatching { focusManager.moveFocus(it) } }
            moveAfter = null; focusTo = null
        }
        LaunchedEffect(activity, idle) {
            if (idle) return@LaunchedEffect
            delay(10_000)
            idle = true
            // Faded-out buttons are not focusable: park the focus (except on the timeline)
            if (last != "timeline") repeat(3) { withFrameNanos { }; runCatching { holder.requestFocus() } }
        }
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(Unit) { while (true) { delay(500); now = System.currentTimeMillis() } }

        val glow by animateFloatAsState(if (idle) .22f else .55f, tween(2400), label = "glow")
        val btnAlpha by animateFloatAsState(if (idle) 0f else 1f, tween(if (idle) 1200 else 600), label = "btn")
        // Idle state: buttons fade out in place, the whole info block glides as one
        // down by half the button row (22 + 80) / 2 = 51, centered to the cover (graphics layer only, no layout)
        val shift by animateDpAsState(if (idle) 51.dp else 0.dp, tween(1600, easing = Ease), label = "shift")
        val url = e.cover(context)

        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .onPreviewKeyEvent { k ->
                    if (k.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val code = k.nativeKeyEvent.keyCode
                    activity++
                    if (code == AKey.KEYCODE_MEDIA_PLAY_PAUSE) { Music.playPause(e); return@onPreviewKeyEvent true }
                    if (code == AKey.KEYCODE_MEDIA_NEXT) { Music.next(e); return@onPreviewKeyEvent true }
                    if (code == AKey.KEYCODE_MEDIA_PREVIOUS) { Music.prev(e); return@onPreviewKeyEvent true }
                    if (!idle) return@onPreviewKeyEvent false
                    idle = false
                    if (last == "timeline") return@onPreviewKeyEvent false
                    // Woken up: the key still works (OK = play/pause, arrows move from the last button)
                    when (code) {
                        AKey.KEYCODE_DPAD_CENTER, AKey.KEYCODE_ENTER, AKey.KEYCODE_NUMPAD_ENTER -> { Music.playPause(e); focusTo = last; true }
                        AKey.KEYCODE_DPAD_LEFT -> { moveAfter = FocusDirection.Left; focusTo = last; true }
                        AKey.KEYCODE_DPAD_RIGHT -> { moveAfter = FocusDirection.Right; focusTo = last; true }
                        AKey.KEYCODE_DPAD_UP -> { moveAfter = FocusDirection.Up; focusTo = last; true }
                        AKey.KEYCODE_DPAD_DOWN -> { moveAfter = FocusDirection.Down; focusTo = last; true }
                        else -> false
                    }
                },
        ) {
            Box(Modifier.size(1.dp).focusRequester(holder).focusProperties { canFocus = idle }.focusable())
            Row(
                Modifier.fillMaxSize().padding(horizontal = 80.dp),
                horizontalArrangement = Arrangement.spacedBy(72.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(340.dp), contentAlignment = Alignment.Center) {
                    // Glow: blurred, saturated copy of the cover (880), fading radially into black
                    Crossfade(url, animationSpec = tween(800), label = "glow") { u ->
                        var bmp by remember(u) { mutableStateOf<ImageBitmap?>(null) }
                        LaunchedEffect(u) { bmp = u?.let { ImageCache.load(it) }?.let { runCatching { blurred(it) }.getOrNull() } }
                        Box(Modifier.requiredSize(880.dp).graphicsLayer { alpha = glow }) {
                            bmp?.let { Image(it, null, contentScale = ContentScale.Crop, filterQuality = FilterQuality.High, colorFilter = GlowFilter, modifier = Modifier.fillMaxSize()) }
                            Box(Modifier.fillMaxSize().background(Brush.radialGradient(.25f to Color.Transparent, 1f to Color.Black)))
                        }
                    }
                    Box(Modifier.size(340.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xFF15171C))) {
                        Crossfade(url, animationSpec = tween(600), label = "cover") { u -> Cover(u, Modifier.fillMaxSize()) }
                        Box(Modifier.fillMaxSize().border(1.dp, Color.White.copy(alpha = .14f), RoundedCornerShape(32.dp)))
                    }
                }
                Column(Modifier.weight(1f, fill = false).widthIn(max = 520.dp).graphicsLayer { translationY = shift.toPx() }) {
                    val rcv = e.attrs.optString("friendly_name").ifBlank { e.id.substringAfter('.') }
                    Text(rcv, style = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp), color = Dim)
                    Spacer(Modifier.height(10.dp))
                    Text(e.title, style = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.02).em), color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (e.artist.isNotBlank()) Text(e.artist, style = TextStyle(fontFamily = TextFont, fontSize = 17.sp, lineHeight = 22.sp), color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                    val q = e.quality()
                    if (q.isNotEmpty()) Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        q.forEachIndexed { i, t -> QualityChip(t, highlight = i == 0) }
                    }
                    // No timeline without a duration; focusable (seeking) only if the player supports SEEK
                    if (e.durationSec > 0) MusicTimeline(e, now, idle, e.canSeek, Modifier.padding(top = 14.dp).focusRequester(timeline).onFocusChanged { if (it.isFocused) last = "timeline" })
                    Box(Modifier.padding(top = 22.dp).height(80.dp).graphicsLayer { alpha = btnAlpha }) {
                        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            RoundButton(56.dp, false, Modifier.focusRequester(prev).focusProperties { canFocus = !idle }.onFocusChanged { if (it.isFocused) last = "prev" }, { Music.prev(e) }) { PrevTrackIcon(it, Modifier.size(26.dp)) }
                            RoundButton(72.dp, true, Modifier.focusRequester(play).focusProperties { canFocus = !idle }.onFocusChanged { if (it.isFocused) last = "play" }, { Music.playPause(e) }) {
                                if (e.state == "playing") PauseIcon(it, Modifier.size(32.dp)) else PlayIcon(it, Modifier.size(32.dp))
                            }
                            RoundButton(56.dp, false, Modifier.focusRequester(next).focusProperties { canFocus = !idle }.onFocusChanged { if (it.isFocused) last = "next" }, { Music.next(e) }) { NextTrackIcon(it, Modifier.size(26.dp)) }
                        }
                    }
                }
            }
            // Back button 48 at the top left (margin 32)
            Box(Modifier.padding(32.dp).graphicsLayer { alpha = btnAlpha }) {
                RoundButton(48.dp, false, Modifier.focusRequester(back).focusProperties { canFocus = !idle }.onFocusChanged { if (it.isFocused) last = "back" }, onClose) { BackIcon(it, Modifier.size(20.dp)) }
            }
        }
    }
}

private val Dim = Color.White.copy(alpha = .66f)

@Composable
private fun QualityChip(text: String, highlight: Boolean) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.height(24.dp).clip(shape).background(if (highlight) Color.White.copy(alpha = .14f) else Color.Transparent)
            .border(1.dp, Color.White.copy(alpha = .35f), shape).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = TextStyle(fontFamily = DisplayFont, fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Medium, fontSize = 12.sp, lineHeight = 14.sp), color = Color.White)
    }
}

/** Timeline: 6 high; focused 12 high with a ring (none in the idle state). Left/right = ∓10 s, OK = play/pause. Display only without SEEK. */
@Composable
private fun MusicTimeline(e: HaEntity, now: Long, idle: Boolean, seekable: Boolean, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val dur = e.durationSec
    val pos = e.positionSec(now)
    val ring = focused && !idle
    val h by animateDpAsState(if (ring) 12.dp else 6.dp, tween(600), label = "tlH")
    Column(
        modifier
            .fillMaxWidth()
            .onPreviewKeyEvent { k ->
                if (k.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (k.nativeKeyEvent.keyCode) {
                    AKey.KEYCODE_DPAD_LEFT -> { Music.seek(e, pos - 10); true }
                    AKey.KEYCODE_DPAD_RIGHT -> { Music.seek(e, pos + 10); true }
                    AKey.KEYCODE_DPAD_CENTER, AKey.KEYCODE_ENTER, AKey.KEYCODE_NUMPAD_ENTER -> { Music.playPause(e); true }
                    else -> false
                }
            }
            .focusProperties { canFocus = seekable }
            .focusable(interactionSource = interaction),
    ) {
        Box(Modifier.height(12.dp), contentAlignment = Alignment.CenterStart) {
            val shape = RoundedCornerShape(h / 2)
            Box(
                Modifier.fillMaxWidth().height(h)
                    .then(if (ring) Modifier.border(3.dp, Color.White.copy(alpha = .9f), shape) else Modifier)
                    .clip(shape).background(Color.White.copy(alpha = .18f)),
            ) {
                val f = if (dur > 0) (pos / dur).toFloat().coerceIn(0f, 1f) else 0f
                Box(Modifier.fillMaxHeight().fillMaxWidth(f).clip(shape).background(Color.White))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            val st = TextStyle(fontFamily = TextFont, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum")
            Text(Music.mmss(pos), style = st, color = Dim)
            Text(if (dur > 0) Music.mmss(dur) else "", style = st, color = Dim)
        }
    }
}

/** Round button of the full screen player: ink 10 % (play 22 %) + border 25 %, focus full. */
@Composable
private fun RoundButton(size: Dp, big: Boolean, modifier: Modifier, onClick: () -> Unit, icon: @Composable (Color) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        modifier.size(size).clip(CircleShape)
            .background(if (focused) Color.White else Color.White.copy(alpha = if (big) .22f else .10f))
            .border(1.dp, if (focused) Color.Transparent else Color.White.copy(alpha = .25f), CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { icon(if (focused) Color(0xFF0D1220) else Color.White) }
}

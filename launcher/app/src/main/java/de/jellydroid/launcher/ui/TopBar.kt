package de.jellydroid.launcher.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import de.jellydroid.launcher.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.border
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import de.jellydroid.launcher.data.SystemActions
import de.jellydroid.launcher.glass.glass
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.tv.material3.Text

@Composable
fun TopBar(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    hidden: Boolean,
    actions: SystemActions,
    search: SearchState,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var rowW by remember { mutableIntStateOf(0) }
    var sysW by remember { mutableIntStateOf(0) }
    // When scrolling down, the bar glides up and away so tiles never lie under the glass.
    val hideOffset by animateFloatAsState(if (hidden) -140f else 0f, appleSpring(), label = "bar")
    // Some remotes (Chromecast with Google TV) deliver one press as several
    // right/left events. So only one step per press counts in the bar.
    var lastStep by remember { mutableStateOf(0L) }
    Row(
        modifier
            .fillMaxWidth()
            .onPreviewKeyEvent { e ->
                val k = e.nativeKeyEvent
                if (search.open || e.type != KeyEventType.KeyDown ||
                    (k.keyCode != android.view.KeyEvent.KEYCODE_DPAD_LEFT && k.keyCode != android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
                ) return@onPreviewKeyEvent false
                if (k.repeatCount > 0 || k.eventTime - lastStep < 150) return@onPreviewKeyEvent true
                lastStep = k.eventTime
                false
            }
            .offset { IntOffset(0, with(density) { hideOffset.dp.roundToPx() }) }
            .onSizeChanged { rowW = it.width },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // When open, the search field reaches the right capsule (12 dp spacing)
        val openW = if (rowW > 0 && sysW > 0) rowW - sysW - with(density) { 12.dp.roundToPx() } else 0
        TabCapsule(tabs, selected, onSelect, actions, search, openW)
        Row(verticalAlignment = Alignment.CenterVertically) {
            MusicCapsule(visible = !search.open)
            SystemCapsule(actions, Modifier.onSizeChanged { sysW = it.width })
        }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun TabCapsule(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    actions: SystemActions,
    search: SearchState,
    openW: Int,
) {
    var rowFocused by remember { mutableStateOf(false) }
    var magnifierFocused by remember { mutableStateOf(false) }
    // White only if a tab itself has the focus. Otherwise (magnifier, page) the visible page stays gray.
    val tabFocused = rowFocused && !magnifierFocused && !search.open
    // Spacing between magnifier and tabs only appears when the magnifier is focused
    val magnifierGap by androidx.compose.animation.core.animateDpAsState(if (magnifierFocused && !search.open) 8.dp else 0.dp, appleSpring(), label = "magnifierGap")
    var fieldFocused by remember { mutableStateOf(false) }
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    // 0 = tabs, 1 = search field. A bit softer than the default spring so the expansion is visible.
    val p by animateFloatAsState(if (search.open) 1f else 0f, androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 140f), label = "search")
    var closedW by remember { mutableIntStateOf(0) }
    LaunchedEffect(search.open) {
        if (search.open) {
            delay(60); runCatching { search.field.requestFocus() }; keyboard?.show()
        } else if (closedW > 0) {
            runCatching { search.magnifier.requestFocus() }
        }
    }
    val tabX = remember { mutableStateMapOf<Int, Float>() }
    val tabW = remember { mutableStateMapOf<Int, Float>() }
    val density = LocalDensity.current

    // If the focus enters the bar from below, it always lands on the active tab
    // instead of the closest one (which used to switch the tab unintentionally).
    val tabFocus = remember(tabs.size) { List(tabs.size) { FocusRequester() } }

    val lensX by animateFloatAsState(tabX[selected] ?: 0f, appleSpring(), label = "lensX")
    val lensW by animateFloatAsState(tabW[selected] ?: 0f, appleSpring(), label = "lensW")

    val capsuleShape = androidx.compose.foundation.shape.RoundedCornerShape(50)
    Row(
        Modifier
            .onSizeChanged { if (p == 0f) closedW = it.width }
            .then(
                if (p > 0f && closedW > 0 && openW > closedW) Modifier.width(with(density) { (closedW + (openW - closedW) * p).toDp() })
                else Modifier,
            )
            .glass()
            .clip(capsuleShape)
            .then(if (fieldFocused) Modifier.border(2.dp, Ink.copy(alpha = .85f), capsuleShape) else Modifier)
            .padding(5.dp)
            .onFocusChanged { rowFocused = it.hasFocus }
            // From below (and from the system capsule) always to the active tab, never to the magnifier
            .focusProperties { enter = { if (search.open) FocusRequester.Default else tabFocus.getOrNull(selected) ?: FocusRequester.Default } }
            .focusGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Magnifier(search, onFocused = { magnifierFocused = it }, onOpen = { search.open = true })
        androidx.compose.foundation.layout.Spacer(Modifier.width(magnifierGap))
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = if (p > 0f) Modifier.weight(1f) else Modifier,
        ) {
            if (p > 0f) {
                SearchField(
                    search,
                    onFocused = { fieldFocused = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .graphicsLayer { alpha = ((p - .3f) / .5f).coerceIn(0f, 1f) },
                )
            }
            if (lensW > 0f && p < 1f) {
                Box(
                    Modifier
                        .offset { IntOffset(lensX.roundToInt(), 0) }
                        .width(with(density) { lensW.toDp() })
                        .height(34.dp)
                        .graphicsLayer { alpha = (1f - p * 2.5f).coerceIn(0f, 1f) }
                        .then(
                            // Focus on a tab: lens full ink. Otherwise (also with the magnifier focused) gray with a light border.
                            if (tabFocused) Modifier.background(Ink.copy(alpha = (1f - p * 2.5f).coerceIn(0f, 1f)), CircleShape)
                            else Modifier.glass(tint = 0.06f, alpha = (1f - p * 2.5f).coerceIn(0f, 1f)),
                        ),
                )
            }
            if (p < 1f) Row(
                Modifier
                    .wrapContentWidth(Alignment.Start, unbounded = true)
                    .focusProperties { enter = { if (search.open) FocusRequester.Cancel else tabFocus.getOrNull(selected) ?: FocusRequester.Default } }
                    .focusGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { i, title ->
                    // "Startseite" disappears first, then "Entdecken", then "Apps"
                    val a = (1f - (p - i * 0.12f) / 0.45f).coerceIn(0f, 1f)
                    TabItem(
                        title = title,
                        active = i == selected,
                        lensBright = tabFocused && i == selected,
                        onFocus = { onSelect(i) },
                        modifier = Modifier
                            .focusRequester(tabFocus[i])
                            .focusProperties { canFocus = !search.open }
                            .graphicsLayer {
                                alpha = a
                                translationX = -14.dp.toPx() * (1f - a)
                                scaleX = .9f + .1f * a; scaleY = scaleX
                            }
                            .onGloballyPositioned {
                                tabX[i] = it.positionInParent().x
                                tabW[i] = it.size.width.toFloat()
                            },
                    )
                }
            }
        }
    }
}

/** Magnifier to the left of the tabs. When focused, "Suchen" slides out next to it. Focus alone opens nothing, only OK does. */
@Composable
private fun Magnifier(search: SearchState, onFocused: (Boolean) -> Unit, onOpen: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    LaunchedEffect(focused) { onFocused(focused) }
    val active = focused && !search.open
    val bg by animateColorAsState(if (active) Ink else Color.Transparent, label = "magnifier")
    val fg = if (active) InkInverse else Ink
    val endPad by androidx.compose.animation.core.animateDpAsState(if (active) 16.dp else 8.5.dp, appleSpring(), label = "magnifierPad")
    Row(
        Modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bg)
            .focusRequester(search.magnifier)
            .focusProperties { canFocus = !search.open }
            .clickable(interactionSource = interaction, indication = null, onClick = onOpen)
            .padding(start = 8.5.dp, end = endPad),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchIcon(fg, Modifier.size(17.dp))
        androidx.compose.animation.AnimatedVisibility(
            visible = active,
            enter = androidx.compose.animation.expandHorizontally(appleSpring()) + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.shrinkHorizontally(appleSpring()) + androidx.compose.animation.fadeOut(),
        ) {
            Text(
                "Suchen",
                style = LauncherType.Tab.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun TabItem(title: String, active: Boolean, lensBright: Boolean, onFocus: () -> Unit, modifier: Modifier) {
    val color by animateColorAsState(
        when {
            lensBright -> InkInverse
            active -> Ink
            else -> Ink.copy(alpha = .78f)
        },
        label = "tabColor",
    )
    Box(
        modifier
            .height(34.dp)
            .clip(CircleShape)
            .onFocusChanged { if (it.isFocused && de.jellydroid.launcher.NavKeys.recent()) onFocus() }
            // without the default focus shimmer: it briefly flashed dark on tab changes
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFocus)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(title, style = LauncherType.Tab.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium), color = color)
    }
}

/**
 * Music capsule to the left of the system bar while music plays via the receiver (not with the search open).
 * Appears from the right (scale .92 > 1, 0.5 s), only when appearing, not on play/pause.
 */
@Composable
private fun MusicCapsule(visible: Boolean) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val e = de.jellydroid.launcher.music.Music.active(context)
    var last by remember { mutableStateOf(e) }
    if (e != null) last = e
    val ease = androidx.compose.animation.core.CubicBezierEasing(.22f, 1f, .36f, 1f)
    androidx.compose.animation.AnimatedVisibility(
        visible = visible && e != null,
        enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(500, easing = ease)) +
            androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(500, easing = ease)) { with(density()) { 22.dp.roundToPx() } } +
            androidx.compose.animation.scaleIn(androidx.compose.animation.core.tween(500, easing = ease), initialScale = .92f),
        exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(250)) +
            androidx.compose.animation.shrinkHorizontally(androidx.compose.animation.core.tween(300), shrinkTowards = Alignment.End),
    ) {
        Row(Modifier.padding(end = 10.dp)) {
            Box(Modifier.glass()) { last?.let { de.jellydroid.launcher.music.MusicCapsuleContent(it) } }
        }
    }
}

private fun density() = androidx.compose.ui.unit.Density(android.content.res.Resources.getSystem().displayMetrics.density)

@Composable
private fun SystemCapsule(actions: SystemActions, modifier: Modifier = Modifier) {
    Row(
        modifier
            .glass()
            .padding(start = 14.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Clock()
        Box(
            Modifier
                .padding(start = 8.dp, end = 6.dp)
                .size(4.dp)
                .background(Ink.copy(alpha = .55f), CircleShape),
        )
        CircleButton(onClick = actions::openAccount) { color ->
            // The installer stores the profile image: /sdcard/Android/data/de.jellydroid.launcher/files/avatar.jpg
            // (or .png). Without a file a neutral icon appears.
            val context = androidx.compose.ui.platform.LocalContext.current
            val avatar = rememberAvatar(context)
            if (avatar != null) {
                Image(
                    bitmap = avatar,
                    contentDescription = "Konto",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(26.dp).clip(CircleShape),
                )
            } else {
                Box(Modifier.size(26.dp).clip(CircleShape).background(color.copy(alpha = .22f)), contentAlignment = Alignment.Center) {
                    Text("•", style = LauncherType.Tab, color = color)
                }
            }
        }
        // Sidebar (settings, source, Wi-Fi, AirPlay) and Home Assistant directly
        CircleButton(onClick = { de.jellydroid.launcher.sidebar.SidebarController.open(de.jellydroid.launcher.sidebar.SideView.Main) }) { color -> SidebarIcon(color) }
        CircleButton(onClick = { de.jellydroid.launcher.sidebar.SidebarController.open(de.jellydroid.launcher.sidebar.SideView.Ha) }) { color -> HouseIcon(color) }
    }
}

@Composable
private fun CircleButton(onClick: () -> Unit, content: @Composable (Color) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val bg by animateColorAsState(if (focused) Ink else Color.Transparent, label = "btn")
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content(if (focused) InkInverse else Ink)
    }
}

@Composable
private fun Clock() {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }
    Text(
        SimpleDateFormat("HH:mm", Locale.GERMANY).format(now),
        style = LauncherType.Clock,
        color = Ink,
    )
}

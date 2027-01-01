@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package de.jellydroid.launcher.ui

import android.view.KeyEvent as AKey
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.tv.material3.Text
import de.jellydroid.launcher.sidebar.S
import kotlinx.coroutines.launch

/**
 * Dropdowns like the room selection of the sidebar (configuration, player season).
 * At most one list is open; Back only closes the list.
 */
object Dropdowns {
    var open by mutableStateOf<String?>(null)
}

private val OptionText = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp)

/**
 * List: radius 24, padding 8, row spacing 4, rows radius 16 (Display 500 13).
 * Selected green, focused full (sidebar colors), selected + focus green with a 2 dp ring. Scrolls along while moving.
 */
@Composable
fun DropdownList(
    options: List<String>,
    current: Int,
    onPick: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    maxHeight: Dp = 250.dp,
    /** Up from the first row: back to the pill (player season); otherwise the focus stays in the list. */
    upFromFirst: FocusRequester? = null,
) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { repeat(4) { withFrameNanos { }; runCatching { first.requestFocus() } } }
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .heightIn(max = maxHeight)
            .clip(shape)
            .background(S.Panel.copy(alpha = 1f))
            .background(S.Tile)
            .border(1.dp, S.Edge, shape)
            .onPreviewKeyEvent { e ->
                val code = e.nativeKeyEvent.keyCode
                if (code == AKey.KEYCODE_BACK || code == AKey.KEYCODE_ESCAPE) {
                    if (e.type == KeyEventType.KeyUp) onClose()
                    true
                } else false
            }
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val start = current.takeIf { it in options.indices } ?: 0
        options.forEachIndexed { i, label ->
            DropdownOption(
                label, i == current,
                Modifier
                    .then(if (i == start) Modifier.focusRequester(first) else Modifier)
                    .focusProperties {
                        left = FocusRequester.Cancel; right = FocusRequester.Cancel
                        if (i == 0) up = upFromFirst ?: FocusRequester.Cancel
                        if (i == options.lastIndex) down = FocusRequester.Cancel
                    },
            ) { onPick(i) }
        }
    }
}

@Composable
private fun DropdownOption(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    selected -> ChoiceGreen
                    focused -> S.Selected
                    else -> Color.Transparent
                },
            )
            .then(if (selected && focused) Modifier.border(2.dp, S.Selected, shape) else Modifier)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            label,
            style = OptionText.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
            color = when {
                selected -> OnText
                focused -> S.OnSelected
                else -> S.Text
            },
            maxLines = 1, softWrap = false,
            // Long names only scroll slowly on the focused row
            overflow = if (focused) TextOverflow.Clip else TextOverflow.Ellipsis,
            modifier = if (focused) Modifier.basicMarquee(iterations = Int.MAX_VALUE, spacing = MarqueeSpacing(24.dp), velocity = 28.dp) else Modifier,
        )
    }
}

/**
 * Value pill of a dropdown row: 32 high, arrow in a circle 24, turns when opening.
 * As wide as the text itself; if it is longer than the free space, it scrolls slowly (single line).
 */
@Composable
fun DropdownValue(text: String, rowFocused: Boolean, open: Boolean) {
    val fg = if (rowFocused) InkInverse else Ink
    val turn by animateFloatAsState(if (open) 180f else 0f, label = "ddTurn")
    Row(
        Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (rowFocused) OnFocusCircle else Ink.copy(alpha = .10f))
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text, style = ChipText, color = fg, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip,
            modifier = Modifier.weight(1f, fill = false).basicMarquee(iterations = Int.MAX_VALUE, spacing = MarqueeSpacing(32.dp), velocity = 28.dp),
        )
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(if (rowFocused) OnFocusCircle else Ink.copy(alpha = .12f)),
            contentAlignment = Alignment.Center,
        ) { ChevronDownIcon(fg, Modifier.size(12.dp).graphicsLayer { rotationZ = turn }) }
    }
}

/**
 * Row with a dropdown (replaces the steppers of the configuration). OK opens, selecting closes,
 * Back closes without a change. The list overlays the fields below (346 wide, 8 from the right edge).
 */
@Composable
fun DropdownRow(key: String, label: String, options: List<String>, current: Int, modifier: Modifier = Modifier, fullWidth: Boolean = false, onPick: (Int) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val open = Dropdowns.open == key
    val self = remember { FocusRequester() }
    var wasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(open) {
        if (open) wasOpen = true
        else if (wasOpen) { wasOpen = false; repeat(3) { withFrameNanos { }; runCatching { self.requestFocus() } } }
    }
    val fg = rowInk(focused)
    Box(Modifier.zIndex(if (open) 5f else 0f)) {
        RowFrame(
            focused,
            modifier
                .focusRequester(self)
                .revealAbove()
                .clickable(interactionSource = interaction, indication = null) {
                    if (options.isNotEmpty()) Dropdowns.open = if (open) null else key
                },
        ) {
            // Name of the row always on one line with a safe distance to the pill; the pill takes the rest
            Text(label, style = RowLabel, color = fg, maxLines = 1, softWrap = false)
            Box(Modifier.weight(1f).padding(start = 16.dp), contentAlignment = Alignment.CenterEnd) {
                DropdownValue(options.getOrNull(current) ?: "–", focused, open)
            }
        }
        if (open) {
            DropdownList(
                options, current,
                onPick = { i -> Dropdowns.open = null; if (i != current) onPick(i) },
                onClose = { Dropdowns.open = null },
                modifier = Modifier.layout { m, c ->
                    // Configuration 346 wide right-aligned, full width in the player side panel
                    val w = if (fullWidth) c.maxWidth else minOf(346.dp.roundToPx(), c.maxWidth)
                    val p = m.measure(Constraints(minWidth = w, maxWidth = w, maxHeight = Constraints.Infinity))
                    // Size 0: the row keeps its height, the list lies above the fields below
                    layout(0, 0) { p.place(if (fullWidth) 0 else c.maxWidth - w - 8.dp.roundToPx(), 44.dp.roundToPx()) }
                },
            )
        }
    }
}

/**
 * On focus also show some space above it (section title) so nothing stays half cut off
 * when scrolling up.
 */
@Composable
fun Modifier.revealAbove(above: Dp = 56.dp): Modifier {
    val req = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    var h by remember { mutableStateOf(0f) }
    return this
        .bringIntoViewRequester(req)
        .layout { m, c ->
            val p = m.measure(c)
            h = p.height.toFloat()
            layout(p.width, p.height) { p.place(0, 0) }
        }
        .onFocusChanged { st ->
            if (st.isFocused) scope.launch {
                withFrameNanos { }
                req.bringIntoView(Rect(0f, -above.toPx(), 1f, h))
            }
        }
}

private fun Dp.toPx(): Float = value * android.content.res.Resources.getSystem().displayMetrics.density

package de.jellydroid.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text

/*
 * Shared components (V1.17): same function = same look.
 * The size follows the surface (radius rule); shape, colors, font and focus are the same per function.
 * No component grows on focus, the focus fills the surface with ink.
 */

/** Selected selection chip or selected row. */
val ChoiceGreen = Color(0xFF5FD39A)
/** Switch "An" on a focused row. */
val ToggleOnFocused = Color(0xFF1E7A3A)

/** Fill for circles on a full (focused) surface: inverse with 16 %. */
val OnFocusCircle: Color get() = InkInverse.copy(alpha = .16f)

/** Font of the text buttons: Display Medium 15. */
val ButtonText get() = LauncherType.Tab
/** Font of the selection chips and value pills: Display Medium 14. */
val ChipText get() = LauncherType.Tab.copy(fontSize = 14.sp)

/** Symbol at the start of a button text ("▶  Abspielen") that is drawn in its own circle. */
@Composable
private fun LeadingGlyph(glyph: Char, color: Color, size: Dp) {
    val m = Modifier.size(size)
    when (glyph) {
        '▶' -> PlayIcon(color, m.offset(x = 1.dp)) // Triangle optically centered
        '＋' -> PlusIcon(color, m)
        '◷' -> ClockIcon(color, m)
        '✓' -> CheckIcon(color, m)
        '⏭' -> NextIcon(color, m.offset(x = 1.dp))
        '⊘' -> EyeOffIcon(color, m)
        '⏯' -> YouTubeIcon(color, Modifier.size(20.dp))
    }
}

private val GLYPHS = setOf('▶', '＋', '◷', '✓', '⏭', '⊘', '⏯')

/** Splits a leading symbol from the text, e.g. "▶  Abspielen" -> ('▶', "Abspielen"). */
fun splitGlyph(text: String): Pair<Char?, String> {
    val c = text.firstOrNull()
    return if (c != null && c in GLYPHS) c to text.drop(1).trimStart() else null to text
}

/**
 * Text button: 40 high, round, inner 0/20, Display Medium 15, fill ink 10 % (primary 22 %), border ink 25 %.
 * Focus full ink, text inverted, no border. A leading symbol sits in its own circle 30
 * (ink 14 %, on focus inverse 16 %), inner 5 on the symbol side.
 */
@Composable
fun PillButton(text: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, fill: Boolean = false) {
    val interaction = remember { MutableInteractionSource() }
    // Not via interaction: that misses the focus if the button gets it right when appearing
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    val bg = when {
        focused -> Ink
        primary -> Ink.copy(alpha = .22f)
        else -> Ink.copy(alpha = .10f)
    }
    val fg = if (focused) InkInverse else Ink
    val (glyph, label) = splitGlyph(text)
    Row(
        modifier
            .onFocusChanged { focused = it.isFocused }
            .height(40.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, Ink.copy(alpha = if (focused) 0f else .25f), shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(if (glyph != null) PaddingValues(start = 5.dp, end = 22.dp) else PaddingValues(horizontal = if (fill) 0.dp else 20.dp)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
    ) {
        if (glyph != null) {
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(if (focused) OnFocusCircle else Ink.copy(alpha = .14f)),
                contentAlignment = Alignment.Center,
            ) { LeadingGlyph(glyph, fg, 14.dp) }
        }
        Text(label, style = ButtonText, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Icon button: round, fill ink 10 %, border ink 25 %, focus full ink, no growing.
 * The size follows the surface (configuration back 48, close 40).
 */
@Composable
fun IconButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 40.dp, ink: Color = Ink, inverse: Color = InkInverse, content: @Composable (Color) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(if (focused) ink else ink.copy(alpha = .10f))
            .border(1.dp, ink.copy(alpha = if (focused) 0f else .25f), CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content(if (focused) inverse else ink) }
}

/** Round close button with a cross (popups at the top right), icon button 40. */
@Composable
fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    IconButton(onClick, modifier, size) { CloseIcon(it, Modifier.size(16.dp)) }
}

/**
 * Selection chip: 32 high, round, Display Medium 14, fill ink 10 %. Selected green with dark text,
 * focus full ink, selected + focus green with a 2 dp border in ink.
 */
@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(16.dp)
    val bg = when {
        selected -> ChoiceGreen
        focused -> Ink
        else -> Ink.copy(alpha = .10f)
    }
    val fg = when {
        selected -> LauncherColors.TextOnLight
        focused -> InkInverse
        else -> Ink
    }
    Box(
        modifier
            .height(32.dp)
            .clip(shape)
            .background(bg)
            .then(if (selected && focused) Modifier.border(2.dp, Ink, shape) else Modifier)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = ChipText, color = fg, maxLines = 1) }
}

/** Input field: 48 high, round, ink 8 % + border ink 20 %; focus ink 14 % + border 2 dp ink 90 %. */
fun Modifier.inputFrame(focused: Boolean): Modifier {
    val shape = RoundedCornerShape(24.dp)
    return this
        .height(48.dp)
        .clip(shape)
        .background(Ink.copy(alpha = if (focused) .14f else .08f))
        .border(if (focused) 2.dp else 1.dp, Ink.copy(alpha = if (focused) .9f else .2f), shape)
        .padding(horizontal = 20.dp)
}

/** Text style in the input field: 17. */
val InputText get() = androidx.compose.ui.text.TextStyle(fontFamily = TextFont, fontWeight = FontWeight.Normal, fontSize = 17.sp)

/**
 * Stepper value: pill 32 with the arrows ‹ › each in its own circle 24 (spacing 4, concentric).
 * Circle ink 12 %, on a focused row inverse 16 %.
 */
@Composable
fun StepperValue(value: String, rowFocused: Boolean, minWidth: Dp = 120.dp) {
    val fg = if (rowFocused) InkInverse else Ink
    val circle = if (rowFocused) OnFocusCircle else Ink.copy(alpha = .12f)
    Row(
        Modifier
            .height(32.dp)
            .widthIn(min = minWidth)
            .clip(RoundedCornerShape(16.dp))
            .background(if (rowFocused) OnFocusCircle else Ink.copy(alpha = .10f))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(circle), contentAlignment = Alignment.Center) { ChevronLeftIcon(fg, Modifier.size(12.dp)) }
        Box(Modifier.weight(1f, fill = false).widthIn(min = minWidth - 72.dp), contentAlignment = Alignment.Center) {
            Text(value, style = ChipText, color = fg, maxLines = 1)
        }
        Box(Modifier.size(24.dp).clip(CircleShape).background(circle), contentAlignment = Alignment.Center) { ChevronRightIcon(fg, Modifier.size(12.dp)) }
    }
}

/** Extend sideways by [h] beyond the padding (buttons 12 instead of 16 from the card edge, concentric 32 = 12 + 20). */
fun Modifier.bleed(h: Dp): Modifier = this.then(
    androidx.compose.ui.Modifier.layout { m, c ->
        val extra = (h * 2).roundToPx()
        val p = m.measure(c.copy(minWidth = (c.minWidth + extra).coerceAtLeast(0), maxWidth = if (c.hasBoundedWidth) c.maxWidth + extra else c.maxWidth))
        val w = (p.width - extra).coerceAtLeast(0)
        layout(w, p.height) { p.place(-h.roundToPx(), 0) }
    },
)

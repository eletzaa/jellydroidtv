package de.jellydroid.launcher.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.jellydroid.launcher.ui.GlassBase
import de.jellydroid.launcher.ui.GlassEdge
import de.jellydroid.launcher.ui.Pal

/** Matte, halbtransparente Kapsel für die obere Leiste. */
fun Modifier.glass(tint: Float = 0f, alpha: Float = 1f): Modifier {
    val shape = RoundedCornerShape(percent = 50)
    // Die Linse (tint) ist im dunklen Modus hell, im hellen Modus dunkel, damit die Schrift darauf (InkInverse) lesbar bleibt.
    val lens = if (Pal.light) Color(0xFF14171C) else Color.White
    return this
        .background(GlassBase.copy(alpha = 0.55f * alpha), shape)
        .background(lens.copy(alpha = (if (Pal.light) 0.04f else 0.10f) + tint * 0.75f * alpha), shape)
        .border(1.dp, GlassEdge.copy(alpha = GlassEdge.alpha * alpha), shape)
}

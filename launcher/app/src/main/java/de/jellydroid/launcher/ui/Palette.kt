package de.jellydroid.launcher.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Light/dark switching (configuration › Design). The colors are getters on a
 * Compose state, so the whole UI recolors immediately.
 */
object Pal {
    var light by mutableStateOf(false)
}

/** Text and line color: white in dark mode, almost black in light mode. */
val Ink: Color get() = if (Pal.light) Color(0xFF14171C) else Color.White
/** Text on focused (full) surfaces. */
val InkInverse: Color get() = if (Pal.light) Color.White else LauncherColors.TextOnLight
val InkDim: Color get() = if (Pal.light) Color(0xB314171C) else LauncherColors.TextDim
/** Base tone behind hero images (gradients) and for windows. */
val Base: Color get() = if (Pal.light) Color(0xFFD6DBE1) else Color(0xFF0B0E16)
val Surface: Color get() = if (Pal.light) Color(0xF5E6E9EE) else Color(0xF0161A24)
val TilePlaceholder: Color get() = if (Pal.light) Color(0xFFC6CCD4) else Color(0xFF1E2330)
/** Shadow of focused tiles: just a hint in light mode. */
val ShadowColor: Color get() = if (Pal.light) Color(0x40000000) else Color.Black
/** Glass (bar, tab lens) in matte mode. */
val GlassBase: Color get() = if (Pal.light) Color(0xFFF4F6F8) else Color(0xFF1C1F26)
val GlassEdge: Color get() = if (Pal.light) Color(0x1F000000) else Color(0x38FFFFFF)

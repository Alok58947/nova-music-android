package com.novamusic.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.novamusic.app.core.model.AccentColor

val NovaBlack = Color(0xFF000000)
val NovaDeep = Color(0xFF07080D)
val NovaSurface = Color(0xFF141722)
val NovaSurfaceHigh = Color(0xFF1C2030)
val NovaBorder = Color(0xFF2A3040)
val NovaWhite = Color(0xFFF5F6FA)
val NovaMuted = Color(0xFFA7ACBD)

// Liquid-glass palette: ink background, milky translucent panels, cool highlights.
val GlassInk = Color(0xFF08090F)
val GlassSurface = Color(0xFF141722)
val GlassSurfaceHigh = Color(0xFF1C2030)
val GlassMuted = Color(0xFFB4B9C9)
val GlassHairline = Color(0x2EFFFFFF)
val GlassHighlight = Color(0x18FFFFFF)

val VioletA = Color(0xFF8B5CF6)
val VioletB = Color(0xFFC084FC)
val MagentaA = Color(0xFFEC4899)
val MagentaB = Color(0xFFFF5FA2)
val CyanA = Color(0xFF06B6D4)
val CyanB = Color(0xFF67E8F9)
val LimeA = Color(0xFF65A30D)
val LimeB = Color(0xFFBEF264)

data class NovaAccent(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val gradient: List<Color>,
    val glow: Color,
)

fun AccentColor.palette(): NovaAccent = when (this) {
    AccentColor.VIOLET -> NovaAccent(
        primary = Color(0xFFB388FF),
        secondary = Color(0xFFFF4D9E),
        tertiary = Color(0xFF38E8FF),
        gradient = listOf(VioletA, MagentaA, CyanA),
        glow = Color(0xFF8B5CF6),
    )
    AccentColor.MAGENTA -> NovaAccent(
        primary = Color(0xFFFF5FA2),
        secondary = Color(0xFFC084FC),
        tertiary = Color(0xFFFFC46B),
        gradient = listOf(MagentaA, Color(0xFFB026FF), Color(0xFFFF8A3D)),
        glow = MagentaA,
    )
    AccentColor.CYAN -> NovaAccent(
        primary = Color(0xFF5EE7FF),
        secondary = Color(0xFF7C9CFF),
        tertiary = Color(0xFFB388FF),
        gradient = listOf(CyanA, Color(0xFF3B82F6), VioletA),
        glow = CyanA,
    )
    AccentColor.LIME -> NovaAccent(
        primary = Color(0xFFC6F26B),
        secondary = Color(0xFF5EE7C0),
        tertiary = Color(0xFF8B5CF6),
        gradient = listOf(LimeA, Color(0xFF22C55E), CyanA),
        glow = LimeA,
    )
}

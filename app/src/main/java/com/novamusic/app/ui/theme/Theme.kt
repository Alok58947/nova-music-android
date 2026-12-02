package com.novamusic.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.novamusic.app.core.model.AccentColor
import com.novamusic.app.core.model.AppTheme

/** True while the Liquid Glass theme is active. Components use it to switch to milky panels. */
val LocalNovaGlass = staticCompositionLocalOf { false }

private val NovaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun NovaTheme(
    appTheme: AppTheme,
    accentColor: AccentColor,
    content: @Composable () -> Unit,
) {
    val accent = accentColor.palette()
    val glass = appTheme == AppTheme.GLASS
    val scheme = darkColorScheme(
        primary = accent.primary,
        onPrimary = Color(0xFF15121D),
        primaryContainer = accent.primary.copy(alpha = 0.18f),
        onPrimaryContainer = Color(0xFFF4E9FF),
        secondary = accent.secondary,
        onSecondary = Color(0xFF210715),
        tertiary = accent.tertiary,
        background = when (appTheme) {
            AppTheme.AMOLED -> NovaBlack
            AppTheme.GLASS -> GlassInk
            AppTheme.DARK -> Color(0xFF08050D)
        },
        onBackground = NovaWhite,
        surface = when (appTheme) {
            AppTheme.AMOLED -> Color(0xFF070409)
            AppTheme.GLASS -> GlassSurface
            AppTheme.DARK -> NovaSurface
        },
        onSurface = NovaWhite,
        surfaceVariant = when (appTheme) {
            AppTheme.AMOLED -> Color(0xFF120B1A)
            AppTheme.GLASS -> GlassSurfaceHigh
            AppTheme.DARK -> NovaSurfaceHigh
        },
        onSurfaceVariant = if (glass) GlassMuted else NovaMuted,
        outline = if (glass) Color(0xFF3B4052) else NovaBorder,
        outlineVariant = if (glass) Color(0xFF242836) else Color(0xFF1D1229),
        error = Color(0xFFFF6B8A),
        onError = Color(0xFF2A0710),
        surfaceTint = accent.primary,
    )
    CompositionLocalProvider(LocalNovaGlass provides glass) {
        MaterialTheme(
            colorScheme = scheme,
            typography = NovaTypography,
            shapes = NovaShapes,
            content = content,
        )
    }
}

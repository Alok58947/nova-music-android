package com.novamusic.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.novamusic.app.core.model.AccentColor
import com.novamusic.app.core.model.AppTheme

private val NovaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun NovaTheme(
    appTheme: AppTheme,
    accentColor: AccentColor,
    content: @Composable () -> Unit,
) {
    val accent = accentColor.palette()
    val scheme = darkColorScheme(
        primary = accent.primary,
        onPrimary = Color(0xFF1A0B26),
        primaryContainer = accent.primary.copy(alpha = 0.18f),
        onPrimaryContainer = Color(0xFFF4E9FF),
        secondary = accent.secondary,
        onSecondary = Color(0xFF210715),
        tertiary = accent.tertiary,
        background = if (appTheme == AppTheme.AMOLED) NovaBlack else Color(0xFF08050D),
        onBackground = NovaWhite,
        surface = if (appTheme == AppTheme.AMOLED) Color(0xFF070409) else NovaSurface,
        onSurface = NovaWhite,
        surfaceVariant = if (appTheme == AppTheme.AMOLED) Color(0xFF120B1A) else NovaSurfaceHigh,
        onSurfaceVariant = NovaMuted,
        outline = NovaBorder,
        outlineVariant = Color(0xFF1D1229),
        error = Color(0xFFFF6B8A),
        onError = Color(0xFF2A0710),
        surfaceTint = accent.primary,
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = NovaTypography,
        shapes = NovaShapes,
        content = content,
    )
}

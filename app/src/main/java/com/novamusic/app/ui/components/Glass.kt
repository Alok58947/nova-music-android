package com.novamusic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.novamusic.app.ui.theme.LocalNovaGlass

/**
 * A simulated frosted-glass panel. Real backdrop blur is expensive on low-end devices,
 * so this uses layered translucency, a hairline highlight and a soft shadow instead.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    strong: Boolean = false,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalNovaGlass.current
    val scheme = MaterialTheme.colorScheme
    val fill = if (glass) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (strong) 0.14f else 0.085f),
                Color.White.copy(alpha = if (strong) 0.06f else 0.03f),
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                scheme.surfaceVariant.copy(alpha = 0.94f),
                scheme.surface.copy(alpha = 0.9f),
            )
        )
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (glass) 18.dp else 0.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.42f),
                spotColor = Color.Black.copy(alpha = 0.5f),
            )
            .clip(shape)
            .background(fill)
            .border(
                width = 1.dp,
                color = borderColor ?: if (glass) Color.White.copy(alpha = 0.14f)
                else scheme.outline.copy(alpha = 0.5f),
                shape = shape,
            )
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val glass = LocalNovaGlass.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (glass) Color.White.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
            )
            .border(
                1.dp,
                if (glass) Color.White.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

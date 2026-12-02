package com.novamusic.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novamusic.app.ui.theme.Outfit

@Composable
fun NovaMark(
    modifier: Modifier = Modifier,
    sizeDp: Int = 38,
    showTile: Boolean = true,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Canvas(modifier = modifier.size(sizeDp.dp)) {
        val w = this.size.width
        val h = this.size.height
        if (showTile) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF150A22), Color(0xFF08040D)),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
                cornerRadius = CornerRadius(w * 0.28f, h * 0.28f),
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(primary.copy(alpha = 0.6f), secondary.copy(alpha = 0.25f), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
                cornerRadius = CornerRadius(w * 0.28f, h * 0.28f),
                style = Stroke(width = w * 0.018f),
            )
        }
        val left = w * 0.30f
        val right = w * 0.70f
        val top = h * 0.30f
        val bottom = h * 0.70f
        val path = Path().apply {
            moveTo(left, bottom)
            lineTo(left, top)
            lineTo(right, bottom)
            lineTo(right, top)
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(primary, secondary, tertiary),
                start = Offset(left, top),
                end = Offset(right, bottom),
            ),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round),
        )
        drawCircle(
            color = secondary,
            radius = w * 0.045f,
            center = Offset(w * 0.76f, h * 0.24f),
        )
        drawCircle(
            color = secondary.copy(alpha = 0.25f),
            radius = w * 0.11f,
            center = Offset(w * 0.76f, h * 0.24f),
        )
    }
}

@Composable
fun NovaWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        NovaMark(sizeDp = if (compact) 30 else 40)
        Spacer(Modifier.width(if (compact) 9.dp else 12.dp))
        androidx.compose.foundation.layout.Column {
            Text(
                text = "NOVA",
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 17.sp else 22.sp,
                letterSpacing = 3.2.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "MUSIC",
                fontFamily = Outfit,
                fontWeight = FontWeight.Medium,
                fontSize = if (compact) 7.5.sp else 9.sp,
                letterSpacing = 3.6.sp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
            )
        }
    }
}

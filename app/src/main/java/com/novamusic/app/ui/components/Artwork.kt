package com.novamusic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.novamusic.app.core.util.initialsOf
import kotlin.math.absoluteValue

@Composable
fun Artwork(
    url: String?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val seed = remember(fallbackText) { fallbackText.hashCode() and Int.MAX_VALUE }
    val palettes = remember(primary, secondary, tertiary) {
        listOf(
            listOf(Color(0xFF4C1D95), Color(0xFFBE185D)),
            listOf(Color(0xFF0E7490), Color(0xFF6D28D9)),
            listOf(Color(0xFF9D174D), Color(0xFFF59E0B)),
            listOf(Color(0xFF065F46), Color(0xFF0E7490)),
            listOf(Color(0xFF4338CA), Color(0xFFDB2777)),
        )
    }
    val brush = remember(seed) {
        Brush.linearGradient(palettes[seed % palettes.size])
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initialsOf(fallbackText),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.82f),
        )
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.18f)),
                    )
                )
        )
    }
}

@Composable
fun SquareArtwork(
    url: String?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    shape: Shape = RoundedCornerShape(20.dp),
) = Artwork(
    url = url,
    fallbackText = fallbackText,
    modifier = modifier,
    shape = shape,
    contentDescription = contentDescription,
)

@Composable
fun RoundArtwork(
    url: String?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) = Artwork(
    url = url,
    fallbackText = fallbackText,
    modifier = modifier,
    shape = androidx.compose.foundation.shape.CircleShape,
    contentDescription = contentDescription,
)

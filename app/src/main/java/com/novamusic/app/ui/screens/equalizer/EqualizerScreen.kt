package com.novamusic.app.ui.screens.equalizer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novamusic.app.playback.EqualizerBand
import com.novamusic.app.ui.components.FilterPill
import com.novamusic.app.ui.components.WarningNote
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface
import com.novamusic.app.ui.theme.NovaSurfaceHigh

@Composable
fun EqualizerScreen(
    onBack: () -> Unit,
    viewModel: EqualizerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val engine = state.engine
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        item {
            Column(
                Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
                Text(
                    "AUDIO ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Shape your\nsound.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Effects run on the real audio session. Unsupported outputs are reported instead of faked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    NovaSurface.copy(alpha = 0.8f),
                                )
                            )
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            RoundedCornerShape(20.dp),
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Equalizer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Equalizer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            if (engine.available) "Bound to the current player session"
                            else "Start a track to attach the audio session",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaMuted,
                        )
                    }
                    Switch(
                        checked = state.masterEnabled,
                        onCheckedChange = viewModel::setMasterEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF160A22),
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = NovaMuted,
                            uncheckedTrackColor = NovaSurfaceHigh,
                        ),
                    )
                }
                if (engine.message != null) {
                    Spacer(Modifier.height(10.dp))
                    WarningNote(engine.message ?: "")
                }
                Spacer(Modifier.height(20.dp))
            }
        }

        if (!engine.available) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(NovaSurface.copy(alpha = 0.6f))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Rounded.Speaker,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Equalizer not attached",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Play a track first. NOVA creates the equalizer on the player's audio session and " +
                            "closes it when the service stops. Bluetooth and some USB outputs may not support effects.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            return@LazyColumn
        }

        if (engine.presets.isNotEmpty()) {
            item {
                Text(
                    "PRESETS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(engine.presets) { preset ->
                        FilterPill(
                            text = preset,
                            selected = engine.selectedPreset == engine.presets.indexOf(preset),
                            onClick = { viewModel.applyPreset(engine.presets.indexOf(preset)) },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        item {
            Column(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NovaSurface.copy(alpha = 0.72f))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        RoundedCornerShape(22.dp),
                    )
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "BANDS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(NovaSurfaceHigh)
                            .clickable { viewModel.flatten() }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = NovaMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Flatten",
                            style = MaterialTheme.typography.labelSmall,
                            color = NovaMuted,
                            modifier = Modifier.padding(2.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    engine.bands.forEach { band ->
                        BandControl(
                            band = band,
                            enabled = state.masterEnabled,
                            onChange = { level -> viewModel.setBandLevel(band.index, level) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    engine.bands.forEach { band ->
                        Text(
                            formatFrequency(band.frequencyHz),
                            style = MaterialTheme.typography.labelSmall,
                            color = NovaMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Slider positions are in decibels (dB) and come from the device equalizer.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaMuted.copy(alpha = 0.65f),
                )
            }
        }

        if (engine.bassAvailable) {
            item {
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(NovaSurface.copy(alpha = 0.72f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            RoundedCornerShape(22.dp),
                        )
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "BASS BOOST",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${engine.bassStrength}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = NovaMuted,
                        )
                    }
                    Slider(
                        value = engine.bassStrength.toFloat(),
                        onValueChange = { viewModel.setBassStrength(it.toInt()) },
                        valueRange = 0f..1000f,
                        enabled = state.masterEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = NovaSurfaceHigh,
                        ),
                    )
                    Text(
                        "Bass boost is applied independently of the band levels. High values can distort on small speakers.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaMuted.copy(alpha = 0.7f),
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            Text(
                "Bluetooth codecs and speaker DSPs can override system effects. " +
                    "NOVA only reports what the device accepts.",
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}

@Composable
private fun BandControl(
    band: EqualizerBand,
    enabled: Boolean,
    onChange: (Short) -> Unit,
    modifier: Modifier = Modifier,
) {
    val min = band.minMb.toInt()
    val max = band.maxMb.toInt()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            String.format(java.util.Locale.US, "%+.0f", band.levelMb / 100f),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier
                .height(168.dp)
                .width(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Slider(
                value = band.levelMb.toFloat(),
                onValueChange = { onChange(it.toInt().toShort()) },
                valueRange = min.toFloat()..max.toFloat(),
                enabled = enabled,
                modifier = Modifier
                    .width(150.dp)
                    .graphicsLayer { rotationZ = -90f },
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = NovaSurfaceHigh,
                ),
            )
        }
    }
}

private fun formatFrequency(hz: Int): String = when {
    hz >= 1000 -> {
        val khz = hz / 1000f
        if (khz >= 10 && khz % 1f == 0f) "${khz.toInt()}k"
        else String.format(java.util.Locale.US, "%.1fk", khz)
    }
    else -> "$hz"
}

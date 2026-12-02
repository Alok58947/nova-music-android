package com.novamusic.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novamusic.app.BuildConfig
import com.novamusic.app.core.model.AccentColor
import com.novamusic.app.core.model.AppTheme
import com.novamusic.app.core.model.AudioQuality
import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSummary
import com.novamusic.app.data.prefs.AppSettings
import com.novamusic.app.ui.components.SectionHeader
import com.novamusic.app.ui.components.providerAccent
import com.novamusic.app.ui.components.providerDisplayName
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface
import com.novamusic.app.ui.theme.NovaSurfaceHigh
import java.util.Locale

@Composable
fun SettingsScreen(
    onOpenEqualizer: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenUrl: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings = state.settings
    val context = LocalContext.current

    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.dismissMessage()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 190.dp),
    ) {
        item {
            Column(
                Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp),
            ) {
                Text(
                    "SETTINGS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Make it\nyours.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "NOVA stores your preferences and library on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted,
                )
            }
        }

        item {
            SectionHeader(
                title = "Appearance",
                eyebrow = "Look and feel",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Theme",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTheme.entries.forEach { theme ->
                        ChoicePill(
                            text = theme.label,
                            selected = settings.theme == theme,
                            onClick = { viewModel.setTheme(theme) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Accent",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AccentColor.entries.forEach { accent ->
                        AccentSwatch(
                            accent = accent,
                            selected = settings.accent == accent,
                            onClick = { viewModel.setAccent(accent) },
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Playback",
                eyebrow = "Sound and data",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Streaming quality",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Used where a provider supports multiple formats. Auto adapts to the source.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioQuality.entries.forEach { quality ->
                        ChoicePill(
                            text = quality.label,
                            selected = settings.quality == quality,
                            onClick = { viewModel.setQuality(quality) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                ToggleRow(
                    title = "Equalizer enabled",
                    subtitle = "Bind the device equalizer to the player audio session",
                    checked = settings.equalizerEnabled,
                    onCheckedChange = viewModel::setEqualizerEnabled,
                )
                SettingsLinkRow(
                    title = "Open equalizer",
                    subtitle = "Bands, presets and bass boost",
                    icon = Icons.Rounded.Equalizer,
                    onClick = onOpenEqualizer,
                )
                ToggleRow(
                    title = "Dynamic artwork",
                    subtitle = "Use current track artwork for player visuals",
                    checked = settings.dynamicArtwork,
                    onCheckedChange = viewModel::setDynamicArtwork,
                )
            }
        }

        item {
            SectionHeader(
                title = "Providers",
                eyebrow = "Choose your sources",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        items(state.providers.size) { index ->
            val provider = state.providers[index]
            ProviderCard(
                provider = provider,
                settings = settings,
                onToggle = { enabled -> viewModel.setProviderEnabled(provider.id, enabled) },
                onSaveJamendoKey = viewModel::saveJamendoKey,
                onOpenJamendo = { onOpenUrl(BuildConfig.JAMENDO_SIGNUP_URL) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
            )
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = NovaMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Only official APIs and openly licensed audio are used. No DRM bypassing.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaMuted,
                )
            }
        }

        item {
            SectionHeader(
                title = "Downloads",
                eyebrow = "Offline listening",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                ToggleRow(
                    title = "Wi-Fi only",
                    subtitle = "Prevent downloads on mobile data",
                    checked = settings.wifiOnlyDownloads,
                    onCheckedChange = viewModel::setWifiOnly,
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NovaSurfaceHigh.copy(alpha = 0.7f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${state.downloadCount} offline tracks",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            if (state.downloadBytes > 0) {
                                formatBytes(state.downloadBytes) + " stored in app storage"
                            } else {
                                "Downloads live in the app's private folder"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaMuted,
                        )
                    }
                    Text(
                        "Clear",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.downloadCount > 0) MaterialTheme.colorScheme.primary else NovaMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = state.downloadCount > 0) {
                                viewModel.clearFinishedDownloads()
                            }
                            .padding(6.dp),
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "About",
                eyebrow = "NOVA MUSIC",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                SettingsLinkRow(
                    title = "About NOVA MUSIC",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}",
                    icon = Icons.Rounded.Info,
                    onClick = onOpenAbout,
                )
                SettingsLinkRow(
                    title = "Privacy policy",
                    subtitle = "No tracking, no accounts, no ads",
                    icon = Icons.Rounded.PrivacyTip,
                    onClick = onOpenPrivacy,
                )
                SettingsLinkRow(
                    title = "View source",
                    subtitle = "github.com/Alok58947/nova-music-android",
                    icon = Icons.Rounded.OpenInNew,
                    onClick = { onOpenUrl(BuildConfig.GITHUB_URL) },
                )
                SettingsLinkRow(
                    title = "Refresh provider status",
                    subtitle = "Recheck which sources are available",
                    icon = Icons.Rounded.Refresh,
                    onClick = viewModel::refreshProviders,
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "NOVA MUSIC • ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaMuted.copy(alpha = 0.6f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Built for legal, open listening.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted.copy(alpha = 0.5f),
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NovaSurface.copy(alpha = 0.75f))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                RoundedCornerShape(22.dp),
            )
            .padding(16.dp),
        content = content,
    )
}

@Composable
private fun ChoicePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (selected) primary.copy(alpha = 0.18f)
                else NovaSurfaceHigh.copy(alpha = 0.6f)
            )
            .border(
                1.dp,
                if (selected) primary.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                RoundedCornerShape(11.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) primary else NovaMuted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AccentSwatch(
    accent: AccentColor,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = when (accent) {
        AccentColor.VIOLET -> listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))
        AccentColor.MAGENTA -> listOf(Color(0xFFFF5FA2), Color(0xFFB026FF))
        AccentColor.CYAN -> listOf(Color(0xFF06B6D4), Color(0xFF6366F1))
        AccentColor.LIME -> listOf(Color(0xFFBEF264), Color(0xFF22C55E))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors))
                .border(
                    width = if (selected) 3.dp else 1.dp,
                    color = if (selected) Color.White.copy(alpha = 0.9f)
                    else Color.White.copy(alpha = 0.12f),
                    shape = CircleShape,
                )
                .clickable(onClick = onClick)
        )
        Spacer(Modifier.height(5.dp))
        Text(
            accent.label.split(" ").last(),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else NovaMuted,
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
                maxLines = 2,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF160A22),
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = NovaMuted,
                uncheckedTrackColor = NovaSurfaceHigh,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            ),
        )
    }
}

@Composable
private fun SettingsLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = NovaMuted,
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun ProviderCard(
    provider: ProviderSummary,
    settings: AppSettings,
    onToggle: (Boolean) -> Unit,
    onSaveJamendoKey: (String) -> Unit,
    onOpenJamendo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isJamendo = provider.id == ProviderIds.JAMENDO
    val enabled = if (isJamendo) settings.jamendoEnabled else settings.isProviderEnabled(provider.id)
    var keyDraft by remember(settings.jamendoClientId) { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NovaSurface.copy(alpha = 0.7f))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                RoundedCornerShape(20.dp),
            )
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(providerAccent(provider.id).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    when (provider.id) {
                        ProviderIds.LOCAL -> Icons.Rounded.Storage
                        ProviderIds.RADIO -> Icons.Rounded.Radio
                        ProviderIds.JAMENDO -> Icons.Rounded.Palette
                        else -> Icons.Rounded.VerifiedUser
                    },
                    contentDescription = null,
                    tint = providerAccent(provider.id),
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        provider.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (provider.requiresApiKey) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "KEY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f))
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
                Text(
                    provider.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                enabled = !provider.requiresApiKey || provider.keyConfigured || settings.jamendoClientId.isNotBlank() || !enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF160A22),
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = NovaMuted,
                    uncheckedTrackColor = NovaSurfaceHigh,
                ),
            )
        }
        if (isJamendo) {
            Spacer(Modifier.height(10.dp))
            if (settings.jamendoClientId.isNotBlank()) {
                Text(
                    "Saved on this device: ${maskedKey(settings.jamendoClientId)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaMuted,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it.trim().take(80) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Paste free Jamendo Client ID") },
                singleLine = true,
                visualTransformation = if (showKey) androidx.compose.ui.text.input.VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    Text(
                        if (showKey) "Hide" else "Show",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { showKey = !showKey }
                            .padding(10.dp),
                    )
                },
                shape = RoundedCornerShape(12.dp),
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onOpenJamendo,
                ) { Text("Get a free key", style = MaterialTheme.typography.labelSmall) }
                Spacer(Modifier.weight(1f))
                TextButton(
                    enabled = keyDraft.isNotBlank(),
                    onClick = {
                        onSaveJamendoKey(keyDraft)
                        keyDraft = ""
                    },
                ) { Text("Save key", style = MaterialTheme.typography.labelSmall) }
            }
            Text(
                "Jamendo requires your own free developer key. It is stored only in app-private storage and never committed to source.",
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted.copy(alpha = 0.8f),
            )
        }
        if (!provider.requiresApiKey && provider.id == ProviderIds.RADIO) {
            Spacer(Modifier.height(4.dp))
            Text(
                "HTTPS stations only. Radio is live and cannot be downloaded.",
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted.copy(alpha = 0.8f),
            )
        }
    }
}

private fun maskedKey(key: String): String =
    if (key.length <= 6) "••••" else "••••" + key.takeLast(4)

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> String.format(Locale.US, "%.1f GB", bytes / 1_000_000_000.0)
    bytes >= 1_000_000 -> String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
    bytes >= 1_000 -> String.format(Locale.US, "%.0f KB", bytes / 1_000.0)
    else -> "$bytes B"
}

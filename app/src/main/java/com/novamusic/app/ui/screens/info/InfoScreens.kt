package com.novamusic.app.ui.screens.info

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novamusic.app.BuildConfig
import com.novamusic.app.ui.components.NovaWordmark
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 22.dp),
    ) {
        InfoTopBar(onBack = onBack)
        Spacer(Modifier.height(14.dp))
        NovaWordmark()
        Spacer(Modifier.height(14.dp))
        Text(
            "NOVA MUSIC",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.bodySmall,
            color = NovaMuted,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "A native Android music player for local files, community radio and openly licensed music. " +
                "Built with Kotlin, Jetpack Compose and Media3.",
            style = MaterialTheme.typography.bodyMedium,
            color = NovaMuted,
        )
        Spacer(Modifier.height(24.dp))
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Legal by design",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "NOVA does not bypass DRM, subscriptions, paywalls or regional restrictions. " +
                    "Spotify and YouTube Music open in their own apps; they cannot legally stream their " +
                    "full catalogues through a third-party player. JioSaavn is not integrated because " +
                    "no official public playback API exists.",
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
            )
        }
        Spacer(Modifier.height(12.dp))
        InfoCard {
            Text(
                "Open source",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Application source is available under the Apache License 2.0. " +
                    "Bundled Outfit font is used under the SIL Open Font License 1.1.",
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
            )
            Spacer(Modifier.height(12.dp))
            LinkRow(
                icon = Icons.Rounded.Code,
                label = "github.com/Alok58947/nova-music-android",
                onClick = { onOpenUrl(BuildConfig.GITHUB_URL) },
            )
        }
        Spacer(Modifier.height(12.dp))
        InfoCard {
            Text(
                "Music sources",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            CreditLine("Radio Browser", "Community radio directory, no key required.")
            CreditLine("Openverse", "Openly licensed audio aggregated by WordPress.")
            CreditLine("Jamendo", "Independent Creative Commons music via the official API.")
            CreditLine("Android MediaStore", "Your own local audio files.")
        }
        Spacer(Modifier.height(12.dp))
        InfoCard {
            Text(
                "Libraries",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Jetpack Compose, Material 3, AndroidX Media3 / ExoPlayer, Hilt, Room, DataStore, " +
                    "Retrofit, OkHttp, kotlinx.serialization, Coil, Palette. " +
                    "Each library remains under its own license.",
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            "Made for listening that respects artists and the people who share their work.",
            style = MaterialTheme.typography.bodySmall,
            color = NovaMuted.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 22.dp),
    ) {
        InfoTopBar(onBack = onBack)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Privacy",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Plain language, no dark patterns.",
            style = MaterialTheme.typography.bodyMedium,
            color = NovaMuted,
        )
        Spacer(Modifier.height(20.dp))
        PolicyCard(
            title = "What NOVA stores",
            body = "Theme and accent choices, provider switches, your optional Jamendo Client ID, " +
                "favorites, playlists, playback history, downloads and the catalogue metadata needed " +
                "to show those items. All of it lives in app-private storage on your device.",
        )
        PolicyCard(
            title = "What leaves your device",
            body = "Search terms and catalogue requests go to the providers you enable: Radio Browser, " +
                "Openverse and Jamendo. Streams are requested directly from the provider or broadcaster. " +
                "NOVA has no analytics, ads, crash-reporting SDK, user account or tracking identifier.",
        )
        PolicyCard(
            title = "Permissions",
            body = "Audio read access is used only to list and play local files. Microphone permission is " +
                "optional and only used by the live visualizer to capture the player's own audio session. " +
                "Network access is required for streaming and metadata. Notification permission is used for " +
                "the playback notification.",
        )
        PolicyCard(
            title = "Your Jamendo key",
            body = "If you add a Jamendo Client ID, it is stored in app-private DataStore. It is never " +
                "committed to the source repository, logged, or shared with anyone other than Jamendo.",
        )
        PolicyCard(
            title = "Deleting your data",
            body = "Clear app storage in Android settings to remove every setting, playlist, favorite and " +
                "download. Removing a download in NOVA deletes the saved audio file. Uninstalling the app " +
                "removes all app-private data.",
        )
        PolicyCard(
            title = "Third-party content",
            body = "Radio streams and Creative Commons tracks belong to their broadcasters and creators. " +
                "Their own privacy policies and license terms apply. Attribution is shown in track info " +
                "where the provider supplies it.",
        )
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NovaSurface.copy(alpha = 0.6f))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Questions or corrections? Open an issue on the GitHub repository.",
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
            )
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun InfoTopBar(onBack: () -> Unit) {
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
}

@Composable
private fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NovaSurface.copy(alpha = 0.7f))
            .padding(16.dp),
        content = content,
    )
}

@Composable
private fun PolicyCard(title: String, body: String) {
    InfoCard {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodySmall,
            color = NovaMuted,
        )
        Spacer(Modifier.height(2.dp))
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun CreditLine(name: String, detail: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = NovaMuted,
        )
    }
}

@Composable
private fun LinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.weight(1f))
        Icon(
            Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = NovaMuted,
            modifier = Modifier.size(15.dp),
        )
    }
}

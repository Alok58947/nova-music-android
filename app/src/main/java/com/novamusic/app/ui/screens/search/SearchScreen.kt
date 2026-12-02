package com.novamusic.app.ui.screens.search

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novamusic.app.core.model.Album
import com.novamusic.app.core.model.Artist
import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSearchSection
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.audioReadPermission
import com.novamusic.app.core.util.hasAudioPermission
import com.novamusic.app.ui.components.AlbumCard
import com.novamusic.app.ui.components.ArtistCard
import com.novamusic.app.ui.components.EmptyState
import com.novamusic.app.ui.components.FilterPill
import com.novamusic.app.ui.components.LoadingRows
import com.novamusic.app.ui.components.SectionHeader
import com.novamusic.app.ui.components.TrackRow
import com.novamusic.app.ui.components.WarningNote
import com.novamusic.app.ui.components.providerDisplayName
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface

private val suggestions = listOf(
    "synthwave", "ambient", "lofi", "jazz", "acoustic", "electronic", "classical", "indie",
)

@Composable
fun SearchScreen(
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.submit()
    }
    val hasPermission = hasAudioPermission(context)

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
                    "SEARCH",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Find your next\nfavourite.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Songs, artists, stations, moods") },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChange("") }) {
                                Icon(
                                    Icons.Rounded.Clear,
                                    contentDescription = "Clear search",
                                    tint = NovaMuted,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            viewModel.submit()
                            keyboard?.hide()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NovaSurface.copy(alpha = 0.7f),
                        unfocusedContainerColor = NovaSurface.copy(alpha = 0.5f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterPill(
                            text = "All providers",
                            selected = state.providerFilter == null,
                            onClick = { viewModel.setProviderFilter(null) },
                        )
                    }
                    item {
                        FilterPill(
                            text = "On device",
                            selected = state.providerFilter == ProviderIds.LOCAL,
                            onClick = {
                                if (!hasPermission) {
                                    permissionLauncher.launch(audioReadPermission())
                                } else {
                                    viewModel.setProviderFilter(ProviderIds.LOCAL)
                                }
                            },
                        )
                    }
                    item {
                        FilterPill(
                            text = "Radio",
                            selected = state.providerFilter == ProviderIds.RADIO,
                            onClick = { viewModel.setProviderFilter(ProviderIds.RADIO) },
                        )
                    }
                    item {
                        FilterPill(
                            text = "Openverse",
                            selected = state.providerFilter == ProviderIds.OPENVERSE,
                            onClick = { viewModel.setProviderFilter(ProviderIds.OPENVERSE) },
                        )
                    }
                    item {
                        FilterPill(
                            text = "Jamendo",
                            selected = state.providerFilter == ProviderIds.JAMENDO,
                            onClick = { viewModel.setProviderFilter(ProviderIds.JAMENDO) },
                        )
                    }
                }
            }
        }

        if (state.query.isBlank()) {
            item {
                SectionHeader(
                    title = "Try a mood",
                    eyebrow = "Search suggestions",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    suggestions.chunked(3).forEach { row ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { suggestion ->
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                                                    NovaSurface.copy(alpha = 0.6f),
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                            RoundedCornerShape(14.dp),
                                        )
                                        .clickable { viewModel.onQueryChange(suggestion) }
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        suggestion,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            item {
                EmptyState(
                    icon = Icons.Rounded.LibraryMusic,
                    title = "One search, every legal source",
                    message = "NOVA queries your device, Radio Browser, Openverse and Jamendo together. " +
                        "Turn providers on or off in Settings.",
                )
            }
            return@LazyColumn
        }

        if (state.searching) {
            item {
                LoadingRows(
                    rows = 5,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                )
            }
        }

        if (state.error != null) {
            item {
                WarningNote(
                    state.error ?: "",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
        }

        if (!state.searching && state.searchedOnce && state.result.isEmpty && state.error == null) {
            item {
                EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = "Nothing matched “${state.query}”",
                    message = if (!hasPermission) {
                        "Local files are hidden until you allow audio access. " +
                            "Radio and Openverse need a network connection."
                    } else {
                        "Try a broader phrase, a genre, or an artist name. " +
                            "Provider outages are reported above."
                    },
                    actionLabel = if (!hasPermission) "Allow audio access" else "Try “ambient”",
                    onAction = {
                        if (!hasPermission) {
                            permissionLauncher.launch(audioReadPermission())
                        } else {
                            viewModel.onQueryChange("ambient")
                        }
                    },
                )
            }
        }

        state.result.sections.forEach { section ->
            if (section.tracks.isNotEmpty() || section.albums.isNotEmpty() || section.artists.isNotEmpty()) {
                item(key = "header-${section.providerId}") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 22.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                providerDisplayName(section.providerId).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                when {
                                    section.tracks.isNotEmpty() ->
                                        "${section.tracks.size} results from ${section.providerName}"
                                    section.albums.isNotEmpty() ->
                                        "${section.albums.size} albums from ${section.providerName}"
                                    else ->
                                        "${section.artists.size} artists from ${section.providerName}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaMuted,
                            )
                        }
                        if (section.tracks.isNotEmpty()) {
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .clickable { viewModel.playAll(section) }
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Play",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
                if (section.tracks.isNotEmpty()) {
                    items(section.tracks, key = { "track-${section.providerId}-${it.key}" }) { track ->
                        TrackRow(
                            track = track,
                            onClick = { viewModel.play(track, section) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
                if (section.albums.isNotEmpty()) {
                    item(key = "albums-${section.providerId}") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            items(section.albums, key = { "album-${section.providerId}-${it.id}" }) { album ->
                                AlbumCard(album = album, onClick = { onOpenAlbum(album) })
                            }
                        }
                    }
                }
                if (section.artists.isNotEmpty()) {
                    item(key = "artists-${section.providerId}") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            items(section.artists, key = { "artist-${section.providerId}-${it.name}" }) { artist ->
                                ArtistCard(artist = artist, onClick = { onOpenArtist(artist) })
                            }
                        }
                    }
                }
            }
        }

        if (!state.searching && state.result.warnings.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    state.result.warnings.take(4).forEach { warning ->
                        WarningNote(warning, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }
        }

        if (state.searchedOnce && !state.searching && !state.result.isEmpty) {
            item {
                Text(
                    "Results are grouped by source. Licences and attribution are shown in track info.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                )
            }
        }
    }
}

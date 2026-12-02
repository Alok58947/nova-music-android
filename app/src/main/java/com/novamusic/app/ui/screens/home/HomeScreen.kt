package com.novamusic.app.ui.screens.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.novamusic.app.core.model.Album
import com.novamusic.app.core.model.Artist
import com.novamusic.app.core.model.NovaMix
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.greetingForHour
import com.novamusic.app.ui.components.AlbumCard
import com.novamusic.app.ui.components.ArtistCard
import com.novamusic.app.ui.components.GlassIconButton
import com.novamusic.app.ui.components.LoadingRows
import com.novamusic.app.ui.components.MixTile
import com.novamusic.app.ui.components.NovaWordmark
import com.novamusic.app.ui.components.PlaylistTile
import com.novamusic.app.ui.components.SectionHeader
import com.novamusic.app.ui.components.StationCard
import com.novamusic.app.ui.components.TrackCard
import com.novamusic.app.ui.components.WarningNote
import com.novamusic.app.ui.theme.LocalNovaGlass
import com.novamusic.app.ui.theme.NovaMuted
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenMix: (NovaMix) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val data = state.data
    val greeting = greetingForHour(java.time.LocalTime.now().hour)
    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    if (state.loading) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp),
        ) {
            NovaWordmark()
            Spacer(Modifier.height(28.dp))
            LoadingRows(rows = 8)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 190.dp),
    ) {
        item {
            HomeHeader(
                greeting = greeting,
                date = date,
                refreshing = state.refreshing,
                onSearch = onOpenSearch,
                onRefresh = { viewModel.refresh() },
            )
        }
        if (state.error != null) {
            item {
                WarningNote(
                    text = state.error ?: "",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }
        val heroTracks = (data.freshTracks + data.newTracks + data.localTracks)
            .filter { !it.playableUri.isNullOrBlank() }
        item {
            HeroCard(
                track = heroTracks.firstOrNull(),
                onPlay = { heroTracks.firstOrNull()?.let(viewModel::play) },
                onExplore = onOpenSearch,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
        if (data.recent.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recently played",
                    eyebrow = "Pick up where you left off",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.recent, key = { it.key }) { track ->
                        TrackCard(track = track, onClick = { viewModel.play(track) })
                    }
                }
            }
        }
        if (data.curatedMixes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "NOVA mixes",
                    eyebrow = "Curated for every mood",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            items(data.curatedMixes.chunked(2)) { rowMixes ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowMixes.forEachIndexed { index, mix ->
                        MixTile(
                            mix = mix,
                            index = data.curatedMixes.indexOf(mix),
                            loading = state.mixLoadingId == mix.id,
                            onClick = { onOpenMix(mix) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowMixes.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        if (data.trendingStations.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Live radio",
                    eyebrow = "Stations from Radio Browser",
                    actionLabel = "See all",
                    onAction = onOpenSearch,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.trendingStations, key = { it.key }) { station ->
                        StationCard(track = station, onClick = { viewModel.play(station) })
                    }
                }
            }
        }
        if (data.freshTracks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Fresh finds",
                    eyebrow = "New Creative Commons audio",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.freshTracks, key = { it.key }) { track ->
                        TrackCard(track = track, onClick = { viewModel.play(track) })
                    }
                }
            }
        }
        if (data.newReleases.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "New releases",
                    eyebrow = "Independent albums",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.newReleases, key = { it.providerId + it.id }) { album ->
                        AlbumCard(album = album, onClick = { onOpenAlbum(album) })
                    }
                }
            }
        }
        if (data.featuredAlbums.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "From your collection",
                    eyebrow = "Albums on this device",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.featuredAlbums, key = { it.providerId + it.id }) { album ->
                        AlbumCard(album = album, onClick = { onOpenAlbum(album) })
                    }
                }
            }
        }
        if (data.popularArtists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Artists to follow",
                    eyebrow = "Voices worth hearing",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.popularArtists, key = { it.providerId + it.name }) { artist ->
                        ArtistCard(artist = artist, onClick = { onOpenArtist(artist) })
                    }
                }
            }
        }
        if (data.newTracks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Latest drops",
                    eyebrow = "Newly published",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.newTracks, key = { it.key }) { track ->
                        TrackCard(track = track, onClick = { viewModel.play(track) })
                    }
                }
            }
        }
        if (state.playlists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Your playlists",
                    eyebrow = "Built by you",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            items(state.playlists.take(3), key = { it.playlist.id }) { playlist ->
                PlaylistTile(
                    name = playlist.playlist.name,
                    trackCount = playlist.trackCount,
                    onClick = { onOpenPlaylist(playlist.playlist.id) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
            item {
                Text(
                    "Manage all playlists",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenLibrary),
                )
            }
        }
        if (data.warnings.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Text(
                        "Some sources could not be reached",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaMuted,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                    data.warnings.take(3).forEach { warning ->
                        WarningNote(warning, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            Text(
                "NOVA MUSIC • Legal, open and independent audio",
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HomeHeader(
    greeting: String,
    date: String,
    refreshing: Boolean,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
) {
    val glass = LocalNovaGlass.current
    Column(
        Modifier
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NovaWordmark(compact = true)
            Spacer(Modifier.weight(1f))
            if (refreshing) {
                Box(
                    Modifier
                        .size(42.dp)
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
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                GlassIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    onClick = onRefresh,
                )
            }
            Spacer(Modifier.width(8.dp))
            GlassIconButton(
                icon = Icons.Rounded.Search,
                contentDescription = "Search",
                onClick = onSearch,
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "$greeting.",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            date,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroCard(
    track: Track?,
    onPlay: () -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNovaGlass.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val artUrl = track?.artworkUrl
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(238.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF23293A), Color(0xFF12151F), Color(0xFF08090F)),
                )
            )
            .border(
                1.dp,
                Color.White.copy(alpha = if (glass) 0.16f else 0.08f),
                RoundedCornerShape(32.dp),
            ),
    ) {
        if (!artUrl.isNullOrBlank()) {
            AsyncImage(
                model = artUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(26.dp)
                    .alpha(0.58f),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.58f),
                                Color(0xFF07080D).copy(alpha = 0.82f),
                            )
                        )
                    )
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.12f),
                    radius = size.width * 0.55f,
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.88f, size.height * 0.12f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(secondary.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 1.05f),
                    radius = size.width * 0.6f,
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.08f, size.height * 1.05f),
            )
            drawCircle(
                color = tertiary.copy(alpha = 0.18f),
                radius = size.width * 0.2f,
                center = Offset(size.width * 0.8f, size.height * 0.3f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.13f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color.White.copy(alpha = 0.18f),
                    ),
                ) {
                    Text(
                        "NOVA SELECTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Sound without\nlimits.",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    lineHeight = androidx.compose.ui.unit.TextUnit(42f, androidx.compose.ui.unit.TextUnitType.Sp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    track?.let { "Start with ${it.title}" }
                        ?: "Local files, live radio and open music in one player.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (track != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.94f),
                        contentColor = Color(0xFF14151C),
                        onClick = onPlay,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color.White.copy(alpha = 0.5f),
                        ),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 17.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Play now",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.10f),
                    contentColor = Color.White,
                    onClick = onExplore,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color.White.copy(alpha = 0.16f),
                    ),
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Explore",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

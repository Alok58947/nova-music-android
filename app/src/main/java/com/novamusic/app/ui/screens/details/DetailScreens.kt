package com.novamusic.app.ui.screens.details

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.audioReadPermission
import com.novamusic.app.core.util.hasAudioPermission
import com.novamusic.app.data.db.DownloadStatus
import com.novamusic.app.ui.components.Artwork
import com.novamusic.app.ui.components.EmptyState
import com.novamusic.app.ui.components.LoadingRows
import com.novamusic.app.ui.components.SquareArtwork
import com.novamusic.app.ui.components.WarningNote
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface
import com.novamusic.app.ui.theme.Outfit

@Composable
fun DetailTrackPage(
    eyebrow: String,
    title: String,
    subtitle: String,
    artworkUrl: String?,
    loading: Boolean,
    error: String?,
    tracks: List<Track>,
    onBack: () -> Unit,
    onPlay: (Int) -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onAddToQueue: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onRemove: ((Track) -> Unit)? = null,
    removeLabel: String = "Remove",
    showIndex: Boolean = false,
    emptyTitle: String = "Nothing here yet",
    emptyMessage: String = "Tracks will appear here when available.",
) {
    val heroSeed = title.hashCode().ushr(1) % 4
    val heroPalettes = listOf(
        listOf(Color(0xFF3B0764), Color(0xFF831843), Color(0xFF12061F)),
        listOf(Color(0xFF0C4A6E), Color(0xFF312E81), Color(0xFF080B18)),
        listOf(Color(0xFF4A1D1D), Color(0xFF7C2D12), Color(0xFF160A0A)),
        listOf(Color(0xFF064E3B), Color(0xFF164E63), Color(0xFF06110F)),
    )
    val gradient = heroPalettes[heroSeed]
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 190.dp),
    ) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)))
                    .statusBarsPadding(),
            ) {
                Column(Modifier.padding(horizontal = 20.dp).padding(top = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.weight(1f))
                        Spacer(Modifier.size(48.dp))
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(gradient))
                        .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(28.dp)),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(primary.copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(size.width * 0.92f, 0f),
                                radius = size.width * 0.6f,
                            ),
                            radius = size.width * 0.6f,
                            center = Offset(size.width * 0.92f, 0f),
                        )
                    }
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        SquareArtwork(
                            url = artworkUrl,
                            fallbackText = title,
                            modifier = Modifier.size(118.dp),
                            contentDescription = title,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.66f),
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White,
                                    contentColor = Color(0xFF170A25),
                                    enabled = tracks.isNotEmpty(),
                                    onClick = onPlayAll,
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            "Play",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                Box(
                                    Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable(enabled = tracks.isNotEmpty(), onClick = onShuffle),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (loading) {
            item {
                LoadingRows(
                    rows = 6,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                )
            }
        }
        if (error != null && !loading) {
            item {
                EmptyState(
                    icon = Icons.Rounded.QueueMusic,
                    title = emptyTitle,
                    message = error,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }
        }
        if (!loading && error == null && tracks.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Rounded.QueueMusic,
                    title = emptyTitle,
                    message = emptyMessage,
                )
            }
        }
        if (tracks.isNotEmpty()) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${tracks.size} tracks",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaMuted,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Tap to play",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaMuted.copy(alpha = 0.6f),
                    )
                }
            }
            itemsIndexed(tracks, key = { _, track -> track.key }) { index, track ->
                DetailTrackRow(
                    track = track,
                    index = index,
                    showIndex = showIndex,
                    onClick = { onPlay(index) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToQueue = { onAddToQueue(track) },
                    onRemove = onRemove?.let { remove -> { remove(track) } },
                    removeLabel = removeLabel,
                )
            }
        }
    }
}

@Composable
private fun DetailTrackRow(
    track: Track,
    index: Int,
    showIndex: Boolean,
    onClick: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onRemove: (() -> Unit)?,
    removeLabel: String,
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showIndex) {
            Text(
                index.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted.copy(alpha = 0.7f),
                fontFamily = Outfit,
                modifier = Modifier.width(28.dp),
            )
        }
        SquareArtwork(
            url = track.artworkUrl,
            fallbackText = track.title,
            modifier = Modifier.size(50.dp),
            contentDescription = null,
        )
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                listOf(track.artist, track.album).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            if (track.isLive) "LIVE" else com.novamusic.app.core.util.formatDuration(track.durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = if (track.isLive) Color(0xFFFF8095) else NovaMuted,
        )
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Rounded.MoreVert,
                    contentDescription = "Track options",
                    tint = NovaMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Play next") },
                    leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null) },
                    onClick = {
                        menu = false
                        onPlayNext()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Add to queue") },
                    leadingIcon = { Icon(Icons.Rounded.QueueMusic, null) },
                    onClick = {
                        menu = false
                        onAddToQueue()
                    },
                )
                if (onRemove != null) {
                    DropdownMenuItem(
                        text = { Text(removeLabel) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null) },
                        onClick = {
                            menu = false
                            onRemove()
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    onBack: () -> Unit,
    viewModel: AlbumDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailTrackPage(
        eyebrow = "Album",
        title = state.title.ifBlank { "Album" },
        subtitle = state.subtitle.ifBlank { "Loading album…" },
        artworkUrl = state.tracks.firstOrNull()?.artworkUrl,
        loading = state.loading,
        error = state.error,
        tracks = state.tracks,
        onBack = onBack,
        onPlay = viewModel::play,
        onPlayAll = { viewModel.playAll(false) },
        onShuffle = { viewModel.playAll(true) },
        onAddToQueue = viewModel::addToQueue,
        onPlayNext = { },
        onRemove = null,
        showIndex = true,
        emptyTitle = "Album unavailable",
        emptyMessage = "This album returned no playable tracks. It may be region-restricted or removed.",
    )
}

@Composable
fun ArtistDetailScreen(
    onBack: () -> Unit,
    viewModel: ArtistDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailTrackPage(
        eyebrow = "Artist",
        title = state.title.ifBlank { "Artist" },
        subtitle = state.subtitle,
        artworkUrl = state.tracks.firstOrNull()?.artworkUrl,
        loading = state.loading,
        error = state.error,
        tracks = state.tracks,
        onBack = onBack,
        onPlay = viewModel::play,
        onPlayAll = { viewModel.playAll(false) },
        onShuffle = { viewModel.playAll(true) },
        onAddToQueue = viewModel::addToQueue,
        onPlayNext = { },
        emptyTitle = "No tracks found",
        emptyMessage = "This artist has no playable tracks in the enabled providers.",
    )
}

@Composable
fun MixDetailScreen(
    onBack: () -> Unit,
    viewModel: MixDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailTrackPage(
        eyebrow = "NOVA MIX",
        title = state.title,
        subtitle = state.subtitle,
        artworkUrl = state.tracks.firstOrNull()?.artworkUrl,
        loading = state.loading,
        error = state.error,
        tracks = state.tracks,
        onBack = onBack,
        onPlay = viewModel::play,
        onPlayAll = { viewModel.playAll(false) },
        onShuffle = { viewModel.playAll(true) },
        onAddToQueue = viewModel::addToQueue,
        onPlayNext = { },
        emptyTitle = "Mix is empty",
        emptyMessage = "Enable a music provider or try again when the network is available.",
    )
}

@Composable
fun PlaylistDetailScreen(
    onBack: () -> Unit,
    viewModel: PlaylistDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailTrackPage(
        eyebrow = "Playlist",
        title = state.title,
        subtitle = state.subtitle,
        artworkUrl = state.tracks.firstOrNull()?.artworkUrl,
        loading = state.loading,
        error = state.error?.takeIf { state.tracks.isEmpty() },
        tracks = state.tracks,
        onBack = onBack,
        onPlay = viewModel::play,
        onPlayAll = { viewModel.playAll(false) },
        onShuffle = { viewModel.playAll(true) },
        onAddToQueue = viewModel::addToQueue,
        onPlayNext = { },
        onRemove = viewModel::remove,
        removeLabel = "Remove from playlist",
        emptyTitle = "Empty playlist",
        emptyMessage = "Add tracks from any track menu to fill this playlist.",
    )
}

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    viewModel: com.novamusic.app.ui.screens.library.LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailTrackPage(
        eyebrow = "Favorites",
        title = "Loved tracks",
        subtitle = "${state.favorites.size} favorites",
        artworkUrl = state.favorites.firstOrNull()?.artworkUrl,
        loading = false,
        error = null,
        tracks = state.favorites,
        onBack = onBack,
        onPlay = { index -> viewModel.play(state.favorites, index) },
        onPlayAll = { viewModel.play(state.favorites, 0) },
        onShuffle = { viewModel.play(state.favorites.shuffled(), 0) },
        onAddToQueue = { },
        onPlayNext = { },
        onRemove = viewModel::toggleFavorite,
        removeLabel = "Remove favorite",
        emptyTitle = "No favorites yet",
        emptyMessage = "Tap the heart on a track to keep it here.",
    )
}

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: com.novamusic.app.ui.screens.library.LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailTrackPage(
        eyebrow = "History",
        title = "Recently played",
        subtitle = "${state.history.size} tracks",
        artworkUrl = state.history.firstOrNull()?.artworkUrl,
        loading = false,
        error = null,
        tracks = state.history,
        onBack = onBack,
        onPlay = { index -> viewModel.play(state.history, index) },
        onPlayAll = { viewModel.play(state.history, 0) },
        onShuffle = { viewModel.play(state.history.shuffled(), 0) },
        onAddToQueue = { },
        onPlayNext = { },
        emptyTitle = "No history yet",
        emptyMessage = "Tracks you play will be listed here. Clear history from the Library screen.",
    )
}

@Composable
fun DownloadsScreen(
    onBack: () -> Unit,
    viewModel: com.novamusic.app.ui.screens.library.LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val tracks = state.downloads
        .filter { it.download.status == DownloadStatus.COMPLETED }
        .mapNotNull { it.track?.toTrack() }
    DetailTrackPage(
        eyebrow = "Offline",
        title = "Downloads",
        subtitle = "${tracks.size} saved tracks",
        artworkUrl = tracks.firstOrNull()?.artworkUrl,
        loading = false,
        error = null,
        tracks = tracks,
        onBack = onBack,
        onPlay = { index -> viewModel.play(tracks, index) },
        onPlayAll = { viewModel.play(tracks, 0) },
        onShuffle = { viewModel.play(tracks.shuffled(), 0) },
        onAddToQueue = { },
        onPlayNext = { },
        onRemove = { track ->
            viewModel.deleteDownload(track.key)
            Toast.makeText(context, "Download removed", Toast.LENGTH_SHORT).show()
        },
        removeLabel = "Delete download",
        emptyTitle = "No downloads yet",
        emptyMessage = "Jamendo tracks that allow downloads can be saved from the player or track menu. " +
            "Other providers are streamed legally and cannot be saved.",
    )
}

@Composable
fun LocalLibraryScreen(
    onBack: () -> Unit,
    viewModel: LocalLibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hasPermission = hasAudioPermission(context)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.load(granted)
        if (!granted) {
            Toast.makeText(context, "Audio access is required for local files.", Toast.LENGTH_SHORT).show()
        }
    }
    androidx.compose.runtime.LaunchedEffect(hasPermission) {
        viewModel.load(hasPermission)
    }
    DetailTrackPage(
        eyebrow = "On device",
        title = "Local music",
        subtitle = state.subtitle.ifBlank { if (hasPermission) "Scanning your library" else "Permission needed" },
        artworkUrl = state.tracks.firstOrNull()?.artworkUrl,
        loading = state.loading,
        error = state.error,
        tracks = state.tracks,
        onBack = onBack,
        onPlay = viewModel::play,
        onPlayAll = { viewModel.play(0) },
        onShuffle = { viewModel.play(0) },
        onAddToQueue = { },
        onPlayNext = { },
        emptyTitle = if (!hasPermission) "Audio access is off" else "No local files",
        emptyMessage = if (!hasPermission) {
            "NOVA needs read access to play audio stored on this device. Nothing is uploaded."
        } else {
            "Copy music to this device, then rescan. Only files indexed by Android MediaStore appear here."
        },
    )
    if (!hasPermission) {
        Box(
            Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(bottom = 90.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                onClick = { launcher.launch(audioReadPermission()) },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(20.dp),
            ) {
                Text(
                    "Allow audio access",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

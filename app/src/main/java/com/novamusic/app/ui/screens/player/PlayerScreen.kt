package com.novamusic.app.ui.screens.player

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.novamusic.app.core.util.formatDuration
import com.novamusic.app.playback.VisualizerState
import com.novamusic.app.ui.components.AddToPlaylistDialog
import com.novamusic.app.ui.components.LiveBadge
import com.novamusic.app.ui.components.SleepTimerDialog
import com.novamusic.app.ui.components.SquareArtwork
import com.novamusic.app.ui.components.TrackInfoDialog
import com.novamusic.app.ui.components.formatCountdown
import com.novamusic.app.ui.components.providerDisplayName
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface
import com.novamusic.app.ui.theme.NovaSurfaceHigh

@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSource: (String) -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val extras by viewModel.extras.collectAsStateWithLifecycle()
    val sleepRemaining by viewModel.sleepRemainingMs.collectAsStateWithLifecycle()
    val visualizer by viewModel.visualizerState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val dynamicArtwork by viewModel.dynamicArtwork.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val track = playback.current

    var showSleepDialog by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.setVisualizerEnabled(true)
        else Toast.makeText(context, "Microphone permission is required for the live visualizer.", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(extras.message) {
        extras.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.dismissMessage()
        }
    }

    if (track == null) {
        Box(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.QueueMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                )
                Spacer(Modifier.height(14.dp))
                Text("Nothing playing", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Pick a track, station or mix to start listening.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NovaMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    "Close player",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack)
                        .padding(12.dp),
                )
            }
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val artSize = minOf(maxWidth - 64.dp, maxHeight * 0.44f, 400.dp).coerceAtLeast(160.dp)
        PlayerBackdrop(artUrl = track.artworkUrl, dynamicArtwork = dynamicArtwork)
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            TopBar(
                source = track.providerId,
                onBack = onBack,
                onMore = { showMenu = true },
            )
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(6.dp))
                ArtworkStage(
                    artUrl = track.artworkUrl,
                    title = track.title,
                    isPlaying = playback.isPlaying,
                    size = artSize,
                    visualizer = visualizer,
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                track.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (track.isLive) {
                                Spacer(Modifier.width(8.dp))
                                LiveBadge()
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            track.artist,
                            style = MaterialTheme.typography.bodyLarge,
                            color = NovaMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                providerDisplayName(track.providerId).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            if (!track.licenseLabel.isNullOrBlank()) {
                                Text(
                                    "  •  ${track.licenseLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            if (extras.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (extras.isFavorite) "Remove favorite" else "Add favorite",
                            tint = if (extras.isFavorite) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                SeekBar(
                    positionMs = playback.positionMs,
                    durationMs = playback.durationMs.takeIf { it > 0 } ?: track.durationMs,
                    live = track.isLive,
                    onSeek = viewModel::seekTo,
                )
                Spacer(Modifier.height(6.dp))
                TransportControls(
                    isPlaying = playback.isPlaying,
                    isBuffering = playback.isBuffering,
                    shuffle = playback.shuffle,
                    repeatMode = playback.repeatMode,
                    onTogglePlay = viewModel::togglePlayPause,
                    onNext = viewModel::next,
                    onPrevious = viewModel::previous,
                    onShuffle = viewModel::toggleShuffle,
                    onRepeat = viewModel::cycleRepeat,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    UtilityButton(
                        icon = Icons.Rounded.QueueMusic,
                        label = "Queue",
                        onClick = onOpenQueue,
                    )
                    UtilityButton(
                        icon = Icons.Rounded.Subtitles,
                        label = "Lyrics",
                        onClick = { showLyrics = true },
                    )
                    UtilityButton(
                        icon = Icons.Rounded.Equalizer,
                        label = "EQ",
                        onClick = onOpenEqualizer,
                    )
                    UtilityButton(
                        icon = Icons.Rounded.Timer,
                        label = if (sleepRemaining != null) formatCountdown(sleepRemaining ?: 0L) else "Sleep",
                        onClick = { showSleepDialog = true },
                    )
                }
                if (visualizer.enabled) {
                    Spacer(Modifier.height(16.dp))
                    VisualizerPanel(visualizer)
                }
                Spacer(Modifier.height(20.dp))
            }
            Box(Modifier.navigationBarsPadding())
        }
    }

    if (showMenu) {
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = { Text("Play next") },
                leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null) },
                onClick = {
                    showMenu = false
                    viewModel.playNext()
                },
            )
            DropdownMenuItem(
                text = { Text("Add to queue") },
                leadingIcon = { Icon(Icons.Rounded.Add, null) },
                onClick = {
                    showMenu = false
                    viewModel.addToQueue()
                },
            )
            DropdownMenuItem(
                text = { Text("Add to playlist") },
                leadingIcon = { Icon(Icons.Rounded.QueueMusic, null) },
                onClick = {
                    showMenu = false
                    showPlaylistDialog = true
                },
            )
            if (track.downloadable && !track.downloadUrl.isNullOrBlank()) {
                DropdownMenuItem(
                    text = { Text("Download for offline") },
                    leadingIcon = { Icon(Icons.Rounded.Download, null) },
                    onClick = {
                        showMenu = false
                        viewModel.downloadCurrent()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text("Track info") },
                leadingIcon = { Icon(Icons.Rounded.Info, null) },
                onClick = {
                    showMenu = false
                    showInfo = true
                },
            )
            DropdownMenuItem(
                text = { Text(if (visualizer.enabled) "Hide visualizer" else "Show visualizer") },
                leadingIcon = { Icon(Icons.Rounded.GraphicEq, null) },
                onClick = {
                    showMenu = false
                    if (visualizer.enabled) {
                        viewModel.setVisualizerEnabled(false)
                    } else if (
                        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        viewModel.setVisualizerEnabled(true)
                    } else {
                        recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
            )
        }
    }

    if (showSleepDialog) {
        SleepTimerDialog(
            remainingMs = sleepRemaining,
            onDismiss = { showSleepDialog = false },
            onSelect = { minutes ->
                viewModel.setSleepTimer(minutes)
                showSleepDialog = false
            },
        )
    }

    if (showPlaylistDialog) {
        AddToPlaylistDialog(
            track = track,
            playlists = playlists,
            onDismiss = { showPlaylistDialog = false },
            onPick = { id ->
                viewModel.addToPlaylist(id)
                showPlaylistDialog = false
            },
            onCreate = { name ->
                viewModel.createPlaylistAndAdd(name)
                showPlaylistDialog = false
            },
        )
    }

    if (showInfo) {
        TrackInfoDialog(
            track = track,
            isFavorite = extras.isFavorite,
            onDismiss = { showInfo = false },
            onToggleFavorite = {
                viewModel.toggleFavorite()
            },
            onOpenSource = track.sourceUrl?.let { url -> { onOpenSource(url) } },
            onLicense = track.licenseUrl?.let { url -> { onOpenSource(url) } },
        )
    }

    if (showLyrics) {
        LyricsSheet(
            title = track.title,
            lyrics = extras.lyrics,
            loading = extras.lyricsLoading,
            positionMs = playback.positionMs,
            onRetry = viewModel::retryLyrics,
            onDismiss = { showLyrics = false },
        )
    }
}

@Composable
private fun PlayerBackdrop(
    artUrl: String?,
    dynamicArtwork: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val background = MaterialTheme.colorScheme.background
    Box(Modifier.fillMaxSize().background(background)) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF1B0A2C),
                        Color(0xFF0B0612),
                        background,
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.75f,
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.85f, size.height * 0.08f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(secondary.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 0.42f),
                    radius = size.width * 0.8f,
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.05f, size.height * 0.42f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(tertiary.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 1.05f),
                    radius = size.width * 0.9f,
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.5f, size.height * 1.05f),
            )
        }
        if (dynamicArtwork && !artUrl.isNullOrBlank()) {
            AsyncImage(
                model = artUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(64.dp)
                    .alpha(0.24f),
            )
        }
    }
}

@Composable
private fun TopBar(
    source: String,
    onBack: () -> Unit,
    onMore: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Close player",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(30.dp),
            )
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "NOW PLAYING",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                providerDisplayName(source),
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
            )
        }
        IconButton(onClick = onMore) {
            Icon(
                Icons.Rounded.MoreHoriz,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun ArtworkStage(
    artUrl: String?,
    title: String,
    isPlaying: Boolean,
    size: Dp,
    visualizer: VisualizerState,
) {
    val transition = rememberInfiniteTransition(label = "art-pulse")
    val glow by transition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(2_400), RepeatMode.Reverse),
        label = "glow",
    )
    Box(contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(size + 22.dp)
                .clip(RoundedCornerShape(40.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isPlaying) glow else 0.18f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                            Color.Transparent,
                        )
                    )
                )
        )
        SquareArtwork(
            url = artUrl,
            fallbackText = title,
            modifier = Modifier
                .size(size)
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.12f),
                    RoundedCornerShape(30.dp),
                ),
            contentDescription = title,
        )
    }
}

@Composable
private fun SeekBar(
    positionMs: Long,
    durationMs: Long,
    live: Boolean,
    onSeek: (Long) -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableStateOf(0f) }
    if (live) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF4D6D))
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Live stream • no seeking",
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted,
            )
        }
        return
    }
    val max = durationMs.coerceAtLeast(1L).toFloat()
    val current = if (dragging) dragValue else positionMs.coerceIn(0L, durationMs).toFloat()
    Column(Modifier.fillMaxWidth()) {
        Slider(
            value = current.coerceIn(0f, max),
            onValueChange = {
                dragging = true
                dragValue = it
            },
            onValueChangeFinished = {
                onSeek(dragValue.toLong())
                dragging = false
            },
            valueRange = 0f..max,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
            ),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Text(
                formatDuration(if (dragging) dragValue.toLong() else positionMs),
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                formatDuration(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted,
            )
        }
    }
}

@Composable
private fun TransportControls(
    isPlaying: Boolean,
    isBuffering: Boolean,
    shuffle: Boolean,
    repeatMode: Int,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onShuffle) {
            Icon(
                Icons.Rounded.Shuffle,
                contentDescription = if (shuffle) "Shuffle on" else "Shuffle off",
                tint = if (shuffle) MaterialTheme.colorScheme.primary else NovaMuted,
                modifier = Modifier.size(22.dp),
            )
        }
        IconButton(onClick = onPrevious, modifier = Modifier.size(52.dp)) {
            Icon(
                Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(34.dp),
            )
        }
        Box(
            Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                        )
                    )
                )
                .clickable(onClick = onTogglePlay),
            contentAlignment = Alignment.Center,
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = Color(0xFF160A22),
                )
            } else {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color(0xFF160A22),
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
            Icon(
                Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(34.dp),
            )
        }
        IconButton(onClick = onRepeat) {
            Icon(
                if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                contentDescription = when (repeatMode) {
                    1 -> "Repeat one"
                    2 -> "Repeat all"
                    else -> "Repeat off"
                },
                tint = if (repeatMode != 0) MaterialTheme.colorScheme.primary else NovaMuted,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun UtilityButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(NovaSurface.copy(alpha = 0.75f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = NovaMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun VisualizerPanel(visualizer: VisualizerState) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NovaSurface.copy(alpha = 0.5f))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Mic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "LIVE VISUALIZER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (visualizer.available) "From the audio session" else "Unavailable",
                style = MaterialTheme.typography.labelSmall,
                color = NovaMuted,
            )
        }
        Spacer(Modifier.height(10.dp))
        if (visualizer.available) {
            val bars = visualizer.bars
            val primary = MaterialTheme.colorScheme.primary
            val secondary = MaterialTheme.colorScheme.secondary
            Canvas(Modifier.fillMaxWidth().height(48.dp)) {
                if (bars.isEmpty()) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.1f),
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width, size.height / 2),
                        strokeWidth = 2f,
                    )
                } else {
                    val gap = 3f
                    val barWidth = (size.width - gap * (bars.size - 1)) / bars.size
                    bars.forEachIndexed { index, value ->
                        val h = (value * size.height).coerceAtLeast(2f)
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(
                                    primary,
                                    secondary,
                                )
                            ),
                            start = Offset(index * (barWidth + gap), size.height / 2 - h / 2),
                            end = Offset(index * (barWidth + gap), size.height / 2 + h / 2),
                            strokeWidth = barWidth,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            if (bars.isEmpty()) {
                Text(
                    "Waiting for audio…",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaMuted,
                )
            }
        } else {
            Text(
                visualizer.message ?: "This output does not support waveform capture.",
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
            )
        }
    }
}

@Composable
private fun LyricsSheet(
    title: String,
    lyrics: com.novamusic.app.core.model.Lyrics?,
    loading: Boolean,
    positionMs: Long,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeIndex = lyrics?.lines?.indexOfLast { it.timeMs <= positionMs + 200 } ?: -1
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NovaSurfaceHigh,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .navigationBarsPadding(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "LYRICS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close lyrics", tint = NovaMuted)
                }
            }
            Spacer(Modifier.height(8.dp))
            when {
                loading -> {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 30.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                lyrics == null || lyrics.lines.isEmpty() -> {
                    Column(Modifier.padding(vertical = 22.dp)) {
                        Text(
                            "No timed lyrics were found for this track.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaMuted,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "NOVA only reads .lrc files stored next to local or downloaded audio, " +
                                "so lyrics stay legal and offline. Streaming lyrics are not scraped.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaMuted.copy(alpha = 0.75f),
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Check again",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onRetry)
                                .padding(vertical = 8.dp),
                        )
                    }
                }
                else -> {
                    LazyColumn(Modifier.height(420.dp)) {
                        itemsIndexed(lyrics.lines) { index, line ->
                            val active = index == activeIndex
                            Text(
                                line.text,
                                style = if (active) MaterialTheme.typography.titleMedium
                                else MaterialTheme.typography.bodyLarge,
                                color = if (active) MaterialTheme.colorScheme.primary else NovaMuted,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = if (active) 9.dp else 6.dp),
                            )
                        }
                        item { Spacer(Modifier.height(28.dp)) }
                    }
                }
            }
        }
    }
}

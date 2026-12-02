package com.novamusic.app.ui.screens.queue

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novamusic.app.core.util.formatDuration
import com.novamusic.app.ui.components.EmptyState
import com.novamusic.app.ui.components.SquareArtwork
import com.novamusic.app.ui.screens.player.PlayerViewModel
import com.novamusic.app.ui.theme.NovaMuted
import com.novamusic.app.ui.theme.NovaSurface

@Composable
fun QueueScreen(
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val queue = playback.queue

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "PLAYING NEXT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "${queue.size} items in queue",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (playback.shuffle) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        else NovaSurface
                    )
                    .clickable { viewModel.toggleShuffle() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Shuffle,
                    contentDescription = "Toggle shuffle",
                    tint = if (playback.shuffle) MaterialTheme.colorScheme.primary
                    else NovaMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        if (queue.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.GraphicEq,
                title = "Queue is empty",
                message = "Start a track, album or mix and the upcoming songs will appear here.",
            )
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(queue, key = { index, track -> "$index-${track.key}" }) { index, track ->
                val isCurrent = index == playback.queueIndex
                QueueRow(
                    index = index,
                    title = track.title,
                    artist = track.artist,
                    artworkUrl = track.artworkUrl,
                    duration = if (track.isLive) "LIVE" else formatDuration(track.durationMs),
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playback.isPlaying,
                    canMoveUp = index > 0,
                    canMoveDown = index < queue.lastIndex,
                    onClick = { viewModel.skipToQueueIndex(index) },
                    onMoveUp = { viewModel.moveQueueItem(index, index - 1) },
                    onMoveDown = { viewModel.moveQueueItem(index, index + 1) },
                    onRemove = { viewModel.removeFromQueue(index) },
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    index: Int,
    title: String,
    artist: String,
    artworkUrl: String?,
    duration: String,
    isCurrent: Boolean,
    isPlaying: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else NovaSurface.copy(alpha = 0.45f)
            )
            .then(
                if (isCurrent) Modifier.border(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                    RoundedCornerShape(16.dp),
                ) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareArtwork(
            url = artworkUrl,
            fallbackText = title,
            modifier = Modifier.size(48.dp),
            contentDescription = null,
        )
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isCurrent) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPlaying) MaterialTheme.colorScheme.primary else NovaMuted
                            )
                    )
                }
            }
            Text(
                if (isCurrent) "Now playing • $artist" else artist,
                style = MaterialTheme.typography.bodySmall,
                color = NovaMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            duration,
            style = MaterialTheme.typography.labelSmall,
            color = NovaMuted,
        )
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Rounded.MoreVert,
                    contentDescription = "Queue options",
                    tint = NovaMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Move up") },
                    leadingIcon = { Icon(Icons.Rounded.ArrowUpward, null) },
                    enabled = canMoveUp,
                    onClick = {
                        menu = false
                        onMoveUp()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Move down") },
                    leadingIcon = { Icon(Icons.Rounded.ArrowDownward, null) },
                    enabled = canMoveDown,
                    onClick = {
                        menu = false
                        onMoveDown()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Remove") },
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

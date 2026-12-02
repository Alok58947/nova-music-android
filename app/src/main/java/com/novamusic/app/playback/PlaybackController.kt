package com.novamusic.app.playback

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.novamusic.app.MainActivity
import com.novamusic.app.core.model.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val connected: Boolean = false,
    val current: Track? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val queue: List<Track> = emptyList(),
    val queueIndex: Int = -1,
    val error: String? = null,
)

@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val _sleepRemainingMs = MutableStateFlow<Long?>(null)
    val sleepRemainingMs: StateFlow<Long?> = _sleepRemainingMs.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var sleepJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            syncFromController()
        }

        override fun onPlayerError(error: PlaybackException) {
            val detail = buildString {
                append(error.errorCodeName)
                error.message?.takeIf { it.isNotBlank() }?.let { append(": ").append(it.take(180)) }
            }
            _state.update { it.copy(error = detail) }
        }
    }

    private val connectionListener = object : MediaController.Listener {
        override fun onDisconnected(controller: MediaController) {
            this@PlaybackController.controller?.removeListener(playerListener)
            this@PlaybackController.controller = null
            controllerFuture = null
            _state.value = _state.value.copy(connected = false, isPlaying = false, isBuffering = false)
        }
    }

    init {
        connect()
        scope.launch {
            while (isActive) {
                delay(500)
                val c = controller ?: continue
                val current = _state.value.current
                val position = c.currentPosition.coerceAtLeast(0L)
                val duration = if (current?.isLive == true) 0L else c.duration.coerceAtLeast(0L)
                _state.update {
                    it.copy(
                        connected = true,
                        positionMs = position,
                        durationMs = duration,
                        isBuffering = c.playbackState == Player.STATE_BUFFERING,
                        isPlaying = c.isPlaying,
                    )
                }
            }
        }
    }

    fun connect() {
        if (controller != null || controllerFuture != null) return
        val token = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java),
        )
        val future = MediaController.Builder(context, token)
            .setListener(connectionListener)
            .buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { mediaController ->
                        controller = mediaController
                        mediaController.addListener(playerListener)
                        syncFromController()
                    }
                    .onFailure { error ->
                        controllerFuture = null
                        _state.update {
                            it.copy(
                                connected = false,
                                error = "Could not connect to the playback service: ${error.message.orEmpty().take(120)}",
                            )
                        }
                    }
            },
            mainExecutor,
        )
    }

    fun ensureConnected() = connect()

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        val playable = tracks.filter { !it.playableUri.isNullOrBlank() }
        if (playable.isEmpty()) {
            _state.update { it.copy(error = "This item has no playable stream.") }
            return
        }
        val desiredKey = tracks.getOrNull(startIndex)?.key
        val index = playable.indexOfFirst { it.key == desiredKey }.takeIf { it >= 0 } ?: 0
        val items = playable.mapNotNull { it.toMediaItem() }
        if (items.isEmpty()) {
            _state.update { it.copy(error = "This item has no playable stream.") }
            return
        }
        val c = controller
        if (c == null) {
            connect()
            _state.update { it.copy(error = "Player is still connecting. Try again in a moment.") }
            return
        }
        runCatching {
            c.setMediaItems(items, index.coerceIn(0, items.lastIndex), 0L)
            c.prepare()
            c.play()
            _state.update { it.copy(error = null) }
        }.onFailure { error ->
            _state.update { it.copy(error = "Could not start playback: ${error.message.orEmpty().take(120)}") }
        }
    }

    fun togglePlayPause() {
        val c = controller ?: return
        runCatching {
            if (c.isPlaying) {
                c.pause()
            } else {
                if (c.mediaItemCount == 0) return@runCatching
                if (c.playbackState == Player.STATE_IDLE) c.prepare()
                c.play()
            }
        }.onFailure { error ->
            _state.update { it.copy(error = "Playback error: ${error.message.orEmpty().take(120)}") }
        }
    }

    fun next() {
        controller?.let { runCatching { it.seekToNextMediaItem() } }
    }

    fun previous() {
        controller?.let { runCatching { it.seekToPreviousMediaItem() } }
    }

    fun seekTo(positionMs: Long) {
        val c = controller ?: return
        if (_state.value.current?.isLive == true) return
        runCatching { c.seekTo(positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() {
        val c = controller ?: return
        c.shuffleModeEnabled = !c.shuffleModeEnabled
        syncFromController()
    }

    fun cycleRepeat() {
        val c = controller ?: return
        c.repeatMode = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        syncFromController()
    }

    fun addToQueue(track: Track) {
        val item = track.toMediaItem() ?: return
        val c = controller ?: return
        if (c.mediaItemCount == 0) {
            c.setMediaItem(item)
            c.prepare()
        } else {
            c.addMediaItem(item)
        }
        syncFromController()
    }

    fun playNext(track: Track) {
        val item = track.toMediaItem() ?: return
        val c = controller ?: return
        if (c.mediaItemCount == 0) {
            c.setMediaItem(item)
            c.prepare()
            c.play()
        } else {
            val index = (c.currentMediaItemIndex + 1).coerceIn(0, c.mediaItemCount)
            c.addMediaItem(index, item)
        }
        syncFromController()
    }

    fun removeFromQueue(index: Int) {
        val c = controller ?: return
        if (index in 0 until c.mediaItemCount) {
            c.removeMediaItem(index)
            syncFromController()
        }
    }

    fun moveQueueItem(from: Int, to: Int) {
        val c = controller ?: return
        if (from !in 0 until c.mediaItemCount || to !in 0 until c.mediaItemCount) return
        c.moveMediaItem(from, to)
        syncFromController()
    }

    fun skipToQueueIndex(index: Int) {
        val c = controller ?: return
        if (index in 0 until c.mediaItemCount) {
            c.seekTo(index, 0L)
            c.play()
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _sleepRemainingMs.value = null
            return
        }
        val end = System.currentTimeMillis() + minutes * 60_000L
        _sleepRemainingMs.value = end - System.currentTimeMillis()
        sleepJob = scope.launch {
            while (isActive) {
                val remaining = end - System.currentTimeMillis()
                if (remaining <= 0) {
                    controller?.pause()
                    _sleepRemainingMs.value = null
                    break
                }
                _sleepRemainingMs.value = remaining
                delay(1000)
            }
        }
    }

    fun cancelSleepTimer() {
        sleepJob?.cancel()
        sleepJob = null
        _sleepRemainingMs.value = null
    }

    private fun syncFromController() {
        val c = controller ?: return
        val item = c.currentMediaItem
        val track = item?.toTrack()
        val queue = (0 until c.mediaItemCount).mapNotNull { index ->
            c.getMediaItemAt(index).toTrack()
        }
        _state.update {
            it.copy(
                connected = true,
                current = track,
                isPlaying = c.isPlaying,
                isBuffering = c.playbackState == Player.STATE_BUFFERING,
                positionMs = c.currentPosition.coerceAtLeast(0L),
                durationMs = if (track?.isLive == true) 0L else c.duration.coerceAtLeast(0L),
                shuffle = c.shuffleModeEnabled,
                repeatMode = c.repeatMode,
                queue = queue,
                queueIndex = c.currentMediaItemIndex,
            )
        }
    }

    companion object {
        const val SERVICE_NOTIFICATION_ID = 1101
    }
}

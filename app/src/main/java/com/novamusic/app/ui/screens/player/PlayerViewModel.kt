package com.novamusic.app.ui.screens.player

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.core.model.Lyrics
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.db.PlaylistWithCount
import com.novamusic.app.data.download.DownloadService
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.data.repository.LibraryRepository
import com.novamusic.app.playback.PlaybackController
import com.novamusic.app.playback.PlaybackUiState
import com.novamusic.app.playback.VisualizerController
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

data class PlayerExtrasState(
    val isFavorite: Boolean = false,
    val lyrics: Lyrics? = null,
    val lyricsLoading: Boolean = false,
    val playlists: List<PlaylistWithCount> = emptyList(),
    val message: String? = null,
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playback: PlaybackController,
    private val library: LibraryRepository,
    private val visualizerController: VisualizerController,
    private val settings: SettingsRepository,
    @ApplicationContext private val context: Context,
    private val json: Json,
) : ViewModel() {

    val playbackState: StateFlow<PlaybackUiState> = playback.state
    val sleepRemainingMs: StateFlow<Long?> = playback.sleepRemainingMs
    val visualizerState = visualizerController.state

    val dynamicArtwork: StateFlow<Boolean> = settings.settings
        .map { it.dynamicArtwork }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    private val _extras = MutableStateFlow(PlayerExtrasState())
    val extras: StateFlow<PlayerExtrasState> = _extras.asStateFlow()

    val playlists: StateFlow<List<PlaylistWithCount>> = library.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var loadedLyricsFor: String? = null

    init {
        playback.ensureConnected()
        viewModelScope.launch {
            playlists.collect { list -> _extras.update { it.copy(playlists = list) } }
        }
        viewModelScope.launch {
            playback.state
                .map { it.current?.key }
                .distinctUntilChanged()
                .flatMapLatest { key ->
                    if (key == null) flowOf(false) else library.observeIsFavorite(key)
                }
                .collect { favorite ->
                    _extras.update { it.copy(isFavorite = favorite) }
                }
        }
        viewModelScope.launch {
            playback.state
                .map { it.current }
                .distinctUntilChanged { old, new -> old?.key == new?.key }
                .collect { track -> loadLyrics(track) }
        }
    }

    val currentTrack: Track?
        get() = playback.state.value.current

    private fun loadLyrics(track: Track?) {
        if (track == null) {
            _extras.update { it.copy(lyrics = null, lyricsLoading = false) }
            return
        }
        if (loadedLyricsFor == track.key) return
        loadedLyricsFor = track.key
        _extras.update { it.copy(lyrics = null, lyricsLoading = true) }
        viewModelScope.launch {
            val lyrics = library.loadLyrics(track)
            _extras.update {
                if (it.lyricsLoading) it.copy(lyrics = lyrics, lyricsLoading = false) else it
            }
        }
    }

    fun retryLyrics() {
        loadedLyricsFor = null
        loadLyrics(currentTrack)
    }

    fun toggleFavorite() {
        val track = currentTrack ?: return
        viewModelScope.launch {
            val added = library.toggleFavorite(track)
            _extras.update {
                it.copy(
                    isFavorite = added,
                    message = if (added) "Added to favorites" else "Removed from favorites",
                )
            }
        }
    }

    fun addToPlaylist(playlistId: Long) {
        val track = currentTrack ?: return
        viewModelScope.launch {
            val added = library.addToPlaylist(playlistId, track)
            _extras.update {
                it.copy(message = if (added) "Added to playlist" else "Already in this playlist")
            }
        }
    }

    fun createPlaylistAndAdd(name: String) {
        val track = currentTrack ?: return
        viewModelScope.launch {
            val id = library.createPlaylist(name)
            library.addToPlaylist(id, track)
            _extras.update { it.copy(message = "Playlist created and track added") }
        }
    }

    fun playNext() {
        currentTrack?.let(playback::playNext)
    }

    fun addToQueue() {
        currentTrack?.let(playback::addToQueue)
    }

    fun downloadCurrent() {
        val track = currentTrack ?: return
        if (!track.downloadable || track.downloadUrl.isNullOrBlank()) {
            _extras.update {
                it.copy(message = "This provider does not allow downloading this track.")
            }
            return
        }
        runCatching { DownloadService.start(context, track, json) }
            .onSuccess {
                _extras.update { it.copy(message = "Download started. Check Library → Downloads.") }
            }
            .onFailure { error ->
                _extras.update {
                    it.copy(message = "Could not start the download: ${error.message.orEmpty().take(120)}")
                }
            }
    }

    fun dismissMessage() = _extras.update { it.copy(message = null) }

    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun previous() = playback.previous()
    fun seekTo(position: Long) = playback.seekTo(position)
    fun toggleShuffle() = playback.toggleShuffle()
    fun cycleRepeat() = playback.cycleRepeat()
    fun skipToQueueIndex(index: Int) = playback.skipToQueueIndex(index)
    fun removeFromQueue(index: Int) = playback.removeFromQueue(index)
    fun moveQueueItem(from: Int, to: Int) = playback.moveQueueItem(from, to)
    fun setSleepTimer(minutes: Int) = playback.setSleepTimer(minutes)

    fun setVisualizerEnabled(enabled: Boolean) = visualizerController.setEnabled(enabled)

    fun setPlaybackErrorSeen() = playback.clearError()
}

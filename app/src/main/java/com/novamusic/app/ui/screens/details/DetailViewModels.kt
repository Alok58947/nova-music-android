package com.novamusic.app.ui.screens.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.repository.LibraryRepository
import com.novamusic.app.data.repository.MusicRepository
import com.novamusic.app.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrackListUiState(
    val loading: Boolean = true,
    val title: String = "",
    val subtitle: String = "",
    val tracks: List<Track> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val library: LibraryRepository,
    private val playback: PlaybackController,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val providerId: String = savedStateHandle["providerId"] ?: ""
    private val albumId: String = savedStateHandle["albumId"] ?: ""
    private val titleArg: String = savedStateHandle["title"] ?: ""

    private val _state = MutableStateFlow(TrackListUiState(title = titleArg))
    val state: StateFlow<TrackListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (providerId.isBlank() || albumId.isBlank()) {
            _state.update { it.copy(loading = false, error = "This album link is incomplete.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val tracks = musicRepository.albumTracks(providerId, albumId)
            _state.update {
                it.copy(
                    loading = false,
                    tracks = tracks,
                    subtitle = tracks.firstOrNull()?.artist.orEmpty(),
                    error = if (tracks.isEmpty()) {
                        "No tracks were returned for this album. It may be region-restricted or unavailable."
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun play(index: Int) {
        playback.playQueue(_state.value.tracks.filter { !it.playableUri.isNullOrBlank() }, index)
    }

    fun playAll(shuffle: Boolean = false) {
        val tracks = _state.value.tracks.filter { !it.playableUri.isNullOrBlank() }
        if (shuffle) {
            playback.playQueue(tracks.shuffled(), 0)
        } else {
            playback.playQueue(tracks, 0)
        }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { library.toggleFavorite(track) }
    }

    fun addToQueue(track: Track) = playback.addToQueue(track)
}

@HiltViewModel
class ArtistDetailViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val library: LibraryRepository,
    private val playback: PlaybackController,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val providerId: String? = savedStateHandle["providerId"]
    private val name: String = savedStateHandle["name"] ?: ""

    private val _state = MutableStateFlow(TrackListUiState(title = name, subtitle = "Artist"))
    val state: StateFlow<TrackListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (name.isBlank()) {
            _state.update { it.copy(loading = false, error = "Artist name is missing.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val tracks = musicRepository.artistTracks(name, providerId?.takeIf { it.isNotBlank() })
            _state.update {
                it.copy(
                    loading = false,
                    tracks = tracks,
                    subtitle = if (tracks.isEmpty()) "Artist" else "${tracks.size} tracks",
                    error = if (tracks.isEmpty()) {
                        "No tracks were found for this artist right now."
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun play(index: Int) {
        playback.playQueue(_state.value.tracks.filter { !it.playableUri.isNullOrBlank() }, index)
    }

    fun playAll(shuffle: Boolean = false) {
        val tracks = _state.value.tracks.filter { !it.playableUri.isNullOrBlank() }
        playback.playQueue(if (shuffle) tracks.shuffled() else tracks, 0)
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { library.toggleFavorite(track) }
    }

    fun addToQueue(track: Track) = playback.addToQueue(track)
}

@HiltViewModel
class MixDetailViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val library: LibraryRepository,
    private val playback: PlaybackController,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val mixId: String = savedStateHandle["mixId"] ?: ""
    private val mix = com.novamusic.app.core.model.NovaMixes.all.firstOrNull { it.id == mixId }

    private val _state = MutableStateFlow(
        TrackListUiState(title = mix?.title ?: "NOVA MIX", subtitle = mix?.subtitle.orEmpty())
    )
    val state: StateFlow<TrackListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val tracks = musicRepository.mixTracks(mixId)
            _state.update {
                it.copy(
                    loading = false,
                    tracks = tracks,
                    error = if (tracks.isEmpty()) "This mix is empty right now." else null,
                )
            }
        }
    }

    fun play(index: Int) {
        playback.playQueue(_state.value.tracks.filter { !it.playableUri.isNullOrBlank() }, index)
    }

    fun playAll(shuffle: Boolean = false) {
        val tracks = _state.value.tracks.filter { !it.playableUri.isNullOrBlank() }
        playback.playQueue(if (shuffle) tracks.shuffled() else tracks, 0)
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { library.toggleFavorite(track) }
    }

    fun addToQueue(track: Track) = playback.addToQueue(track)
}

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    private val library: LibraryRepository,
    private val playback: PlaybackController,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val playlistId: Long = savedStateHandle.get<String>("playlistId")?.toLongOrNull() ?: 0L

    val state: StateFlow<TrackListUiState> = combine(
        library.observePlaylistTracks(playlistId),
        library.observePlaylist(playlistId),
    ) { tracks, playlist ->
        TrackListUiState(
            loading = false,
            title = playlist?.name ?: "Playlist",
            subtitle = "${tracks.size} tracks",
            tracks = tracks,
            error = if (tracks.isEmpty()) "This playlist is empty. Add tracks from any track menu." else null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TrackListUiState(),
    )

    fun play(index: Int) {
        val tracks = state.value.tracks
        val playable = tracks.filter { !it.playableUri.isNullOrBlank() }
        val key = tracks.getOrNull(index)?.key
        val target = playable.indexOfFirst { it.key == key }.coerceAtLeast(0)
        playback.playQueue(playable, target)
    }

    fun playAll(shuffle: Boolean = false) {
        val tracks = state.value.tracks.filter { !it.playableUri.isNullOrBlank() }
        playback.playQueue(if (shuffle) tracks.shuffled() else tracks, 0)
    }

    fun remove(track: Track) {
        viewModelScope.launch { library.removeFromPlaylist(playlistId, track.key) }
    }

    fun addToQueue(track: Track) = playback.addToQueue(track)
}

@HiltViewModel
class LocalLibraryViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playback: PlaybackController,
) : ViewModel() {
    private val _state = MutableStateFlow(TrackListUiState(title = "On this device", loading = false))
    val state: StateFlow<TrackListUiState> = _state.asStateFlow()

    fun load(hasPermission: Boolean) {
        if (!hasPermission) {
            _state.update {
                it.copy(
                    loading = false,
                    error = "Allow audio access to see music stored on this device.",
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val tracks = musicRepository.localTracks()
            _state.update {
                it.copy(
                    loading = false,
                    tracks = tracks,
                    subtitle = "${tracks.size} songs",
                    error = if (tracks.isEmpty()) "No audio files were found on this device." else null,
                )
            }
        }
    }

    fun play(index: Int) {
        val tracks = _state.value.tracks.filter { !it.playableUri.isNullOrBlank() }
        playback.playQueue(tracks, index)
    }
}

package com.novamusic.app.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.db.DownloadWithTrack
import com.novamusic.app.data.db.PlaylistWithCount
import com.novamusic.app.data.repository.LibraryRepository
import com.novamusic.app.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val favorites: List<Track> = emptyList(),
    val history: List<Track> = emptyList(),
    val playlists: List<PlaylistWithCount> = emptyList(),
    val downloads: List<DownloadWithTrack> = emptyList(),
    val message: String? = null,
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val library: LibraryRepository,
    private val playback: PlaybackController,
) : ViewModel() {

    private val transient = MutableStateFlow<String?>(null)

    val state: StateFlow<LibraryUiState> = combine(
        library.observeFavorites(),
        library.observeHistory(50),
        library.observePlaylists(),
        library.observeDownloads(),
        transient,
    ) { favorites, history, playlists, downloads, message ->
        LibraryUiState(
            favorites = favorites,
            history = history,
            playlists = playlists,
            downloads = downloads,
            message = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    fun play(tracks: List<Track>, index: Int = 0) {
        val playable = tracks.filter { !it.playableUri.isNullOrBlank() }
        if (playable.isEmpty()) {
            transient.value = "Nothing to play here yet."
            return
        }
        val key = tracks.getOrNull(index)?.key
        val target = playable.indexOfFirst { it.key == key }.coerceAtLeast(0)
        playback.playQueue(playable, target)
    }

    fun createPlaylist(name: String, onCreated: (Long) -> Unit = {}) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = library.createPlaylist(name)
            transient.value = "Playlist created"
            onCreated(id)
        }
    }

    fun renamePlaylist(id: Long, name: String) {
        viewModelScope.launch {
            library.renamePlaylist(id, name)
            transient.value = "Playlist renamed"
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            library.deletePlaylist(id)
            transient.value = "Playlist deleted"
        }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            val added = library.toggleFavorite(track)
            transient.value = if (added) "Added to favorites" else "Removed from favorites"
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            library.clearHistory()
            transient.value = "History cleared"
        }
    }

    fun deleteDownload(trackKey: String) {
        viewModelScope.launch {
            library.deleteDownload(trackKey)
            transient.value = "Download removed"
        }
    }

    fun dismissMessage() {
        transient.value = null
    }
}

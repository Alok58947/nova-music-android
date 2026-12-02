package com.novamusic.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.core.model.HomeData
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.db.PlaylistWithCount
import com.novamusic.app.data.repository.LibraryRepository
import com.novamusic.app.data.repository.MusicRepository
import com.novamusic.app.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val data: HomeData = HomeData(),
    val playlists: List<PlaylistWithCount> = emptyList(),
    val error: String? = null,
    val mixLoadingId: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val libraryRepository: LibraryRepository,
    private val playback: PlaybackController,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        refresh(initial = true)
        viewModelScope.launch {
            libraryRepository.observeHistory(12).collect { recent ->
                _state.update { current ->
                    current.copy(data = current.data.copy(recent = recent))
                }
            }
        }
        viewModelScope.launch {
            libraryRepository.observePlaylists().collect { playlists ->
                _state.update { it.copy(playlists = playlists) }
            }
        }
    }

    fun refresh(initial: Boolean = false) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    loading = initial && it.data.recent.isEmpty() && it.data.trendingStations.isEmpty(),
                    refreshing = !initial,
                    error = null,
                )
            }
            runCatching { musicRepository.loadHome() }
                .onSuccess { home ->
                    _state.update {
                        it.copy(
                            loading = false,
                            refreshing = false,
                            data = home.copy(recent = it.data.recent.ifEmpty { home.recent }),
                            error = null,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            refreshing = false,
                            error = error.message?.take(160) ?: "Could not load the home feed.",
                        )
                    }
                }
        }
    }

    fun play(track: Track) = playAll(listOf(track), 0)

    fun playAll(tracks: List<Track>, index: Int = 0) {
        playback.playQueue(tracks, index)
    }

    fun playMix(mixId: String) {
        if (_state.value.mixLoadingId != null) return
        viewModelScope.launch {
            _state.update { it.copy(mixLoadingId = mixId) }
            val tracks = musicRepository.mixTracks(mixId)
            _state.update { it.copy(mixLoadingId = null) }
            if (tracks.isEmpty()) {
                _state.update { it.copy(error = "No playable tracks were returned for this mix.") }
            } else {
                playback.playQueue(tracks, 0)
            }
        }
    }

    fun dismissError() = _state.update { it.copy(error = null) }
}

package com.novamusic.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.core.model.ProviderSearchSection
import com.novamusic.app.core.model.SearchAggregate
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.repository.MusicRepository
import com.novamusic.app.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val searching: Boolean = false,
    val result: SearchAggregate = SearchAggregate(),
    val error: String? = null,
    val providerFilter: String? = null,
    val searchedOnce: Boolean = false,
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playback: PlaybackController,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.update {
                it.copy(
                    result = SearchAggregate(),
                    searching = false,
                    searchedOnce = false,
                    error = null,
                )
            }
            return
        }
        searchJob = viewModelScope.launch {
            delay(420)
            execute(query, _state.value.providerFilter)
        }
    }

    fun submit() {
        val query = _state.value.query.trim()
        if (query.isBlank()) return
        searchJob?.cancel()
        viewModelScope.launch { execute(query, _state.value.providerFilter) }
    }

    fun setProviderFilter(providerId: String?) {
        if (_state.value.providerFilter == providerId) return
        _state.update { it.copy(providerFilter = providerId) }
        val query = _state.value.query.trim()
        if (query.isNotBlank()) {
            searchJob?.cancel()
            viewModelScope.launch { execute(query, providerId) }
        }
    }

    private suspend fun execute(query: String, providerFilter: String?) {
        _state.update { it.copy(searching = true, error = null, providerFilter = providerFilter) }
        runCatching { musicRepository.searchAll(query, providerFilter) }
            .onSuccess { result ->
                if (_state.value.query.trim() != query) return@onSuccess
                _state.update {
                    it.copy(
                        searching = false,
                        result = result,
                        searchedOnce = true,
                        error = null,
                    )
                }
            }
            .onFailure { error ->
                _state.update {
                    it.copy(
                        searching = false,
                        searchedOnce = true,
                        error = error.message?.take(160) ?: "Search failed.",
                    )
                }
            }
    }

    fun play(track: Track, section: ProviderSearchSection) {
        val queue = section.tracks.filter { !it.playableUri.isNullOrBlank() }
        val index = queue.indexOfFirst { it.key == track.key }.coerceAtLeast(0)
        playback.playQueue(queue, index)
    }

    fun playAll(section: ProviderSearchSection) {
        playback.playQueue(section.tracks.filter { !it.playableUri.isNullOrBlank() }, 0)
    }
}

package com.novamusic.app.ui

import androidx.lifecycle.ViewModel
import com.novamusic.app.playback.PlaybackController
import com.novamusic.app.playback.PlaybackUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class NovaShellViewModel @Inject constructor(
    private val playback: PlaybackController,
) : ViewModel() {
    val playbackState: StateFlow<PlaybackUiState> = playback.state

    init {
        playback.ensureConnected()
    }

    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun openErrorDismiss() = playback.clearError()
}

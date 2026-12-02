package com.novamusic.app.ui.screens.equalizer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.playback.EqualizerController
import com.novamusic.app.playback.EqualizerState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EqualizerUiState(
    val engine: EqualizerState = EqualizerState(),
    val masterEnabled: Boolean = false,
)

@HiltViewModel
class EqualizerViewModel @Inject constructor(
    private val controller: EqualizerController,
    private val settings: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<EqualizerUiState> = combine(
        controller.state,
        settings.settings,
    ) { engine, prefs ->
        EqualizerUiState(engine = engine, masterEnabled = prefs.equalizerEnabled)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EqualizerUiState(engine = controller.state.value),
    )

    fun setMasterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setEqualizerEnabled(enabled)
            controller.setEnabled(enabled)
        }
    }

    fun setBandLevel(index: Int, levelMb: Short) = controller.setBandLevel(index, levelMb)

    fun applyPreset(preset: Int) = controller.applyPreset(preset)

    fun setBassStrength(strength: Int) = controller.setBassStrength(strength)

    fun flatten() {
        val bands = controller.state.value.bands
        bands.forEach { band ->
            val neutral = 0.coerceIn(band.minMb.toInt(), band.maxMb.toInt()).toShort()
            controller.setBandLevel(band.index, neutral)
        }
    }
}

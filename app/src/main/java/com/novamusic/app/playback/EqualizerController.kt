package com.novamusic.app.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EqualizerBand(
    val index: Int,
    val frequencyHz: Int,
    val levelMb: Short,
    val minMb: Short,
    val maxMb: Short,
)

data class EqualizerState(
    val available: Boolean = false,
    val enabled: Boolean = false,
    val bands: List<EqualizerBand> = emptyList(),
    val presets: List<String> = emptyList(),
    val selectedPreset: Int = -1,
    val bassAvailable: Boolean = false,
    val bassStrength: Int = 0,
    val message: String? = null,
)

/**
 * Real device equalizer bound to the ExoPlayer audio session.
 * Effects are optional: unsupported devices return a clear message instead of a fake UI.
 */
@Singleton
class EqualizerController @Inject constructor() {
    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var sessionId: Int = 0
    private var desiredEnabled: Boolean = false

    @Synchronized
    fun attach(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == sessionId) return
        releaseEffects()
        sessionId = audioSessionId
        try {
            val effect = Equalizer(0, audioSessionId)
            effect.enabled = false
            equalizer = effect
            val range = effect.bandLevelRange
            val bands = (0 until effect.numberOfBands.toInt()).map { index ->
                EqualizerBand(
                    index = index,
                    frequencyHz = effect.getCenterFreq(index.toShort()) / 1000,
                    levelMb = effect.getBandLevel(index.toShort()),
                    minMb = range[0],
                    maxMb = range[1],
                )
            }
            val presets = (0 until effect.numberOfPresets.toInt()).map { effect.getPresetName(it.toShort()) }
            var bass: BassBoost? = null
            var bassStrength = 0
            runCatching {
                bass = BassBoost(0, audioSessionId)
                bassStrength = bass?.readStrength() ?: 0
            }
            bassBoost = bass
            _state.value = EqualizerState(
                available = true,
                enabled = desiredEnabled,
                bands = bands,
                presets = presets,
                selectedPreset = -1,
                bassAvailable = bass != null,
                bassStrength = bassStrength,
                message = null,
            )
            runCatching { effect.enabled = desiredEnabled }
            runCatching { bass?.enabled = desiredEnabled }
        } catch (error: Exception) {
            releaseEffects()
            _state.value = EqualizerState(
                available = false,
                message = "This device does not expose an equalizer for the player session.",
            )
        }
    }

    @Synchronized
    fun setEnabled(enabled: Boolean) {
        desiredEnabled = enabled
        val effect = equalizer
        if (effect == null) {
            _state.value = _state.value.copy(enabled = enabled)
            return
        }
        val result = runCatching {
            effect.enabled = enabled
            bassBoost?.enabled = enabled
        }
        _state.value = _state.value.copy(
            enabled = enabled && result.isSuccess,
            message = result.exceptionOrNull()?.let { "Equalizer is not supported on this audio output." },
        )
    }

    @Synchronized
    fun setBandLevel(index: Int, levelMb: Short) {
        val effect = equalizer ?: return
        runCatching {
            effect.setBandLevel(index.toShort(), levelMb)
            if (_state.value.enabled) {
                _state.value = _state.value.copy(
                    bands = _state.value.bands.map {
                        if (it.index == index) it.copy(levelMb = levelMb) else it
                    },
                    selectedPreset = -1,
                )
            }
        }.onFailure {
            _state.value = _state.value.copy(message = "Could not change this band on the current output.")
        }
    }

    @Synchronized
    fun applyPreset(preset: Int) {
        val effect = equalizer ?: return
        if (preset !in _state.value.presets.indices) return
        runCatching {
            effect.usePreset(preset.toShort())
            val bands = _state.value.bands.map { band ->
                band.copy(levelMb = effect.getBandLevel(band.index.toShort()))
            }
            _state.value = _state.value.copy(bands = bands, selectedPreset = preset)
        }.onFailure {
            _state.value = _state.value.copy(message = "Preset could not be applied on this device.")
        }
    }

    @Synchronized
    fun setBassStrength(strength: Int) {
        val effect = bassBoost ?: return
        val clamped = strength.coerceIn(0, 1000)
        runCatching {
            effect.setStrength(clamped.toShort())
            _state.value = _state.value.copy(bassStrength = clamped)
        }.onFailure {
            _state.value = _state.value.copy(message = "Bass boost is not supported on this output.")
        }
    }

    @Synchronized
    fun release() {
        releaseEffects()
        sessionId = 0
        _state.value = EqualizerState()
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
    }

    private fun BassBoost.readStrength(): Int =
        roundedStrength.toInt()
}

package com.novamusic.app.playback

import android.media.audiofx.Visualizer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VisualizerState(
    val enabled: Boolean = false,
    val available: Boolean = true,
    val bars: List<Float> = emptyList(),
    val message: String? = null,
)

/**
 * Real waveform capture from the active ExoPlayer audio session. Requires RECORD_AUDIO.
 * When the device refuses access, the UI is told and no decorative data is shown.
 */
@Singleton
class VisualizerController @Inject constructor() {
    private val _state = MutableStateFlow(VisualizerState())
    val state: StateFlow<VisualizerState> = _state.asStateFlow()

    private var visualizer: Visualizer? = null
    private var audioSessionId: Int = 0
    private var wantsVisualizer: Boolean = false

    fun attach(sessionId: Int) {
        if (sessionId <= 0 || sessionId == audioSessionId) return
        audioSessionId = sessionId
        if (wantsVisualizer) {
            releaseVisualizer()
            createVisualizer()
        }
    }

    @Synchronized
    fun setEnabled(enabled: Boolean) {
        wantsVisualizer = enabled
        if (!enabled) {
            releaseVisualizer()
            _state.value = VisualizerState(enabled = false, available = true)
            return
        }
        createVisualizer()
    }

    @Synchronized
    fun release() {
        wantsVisualizer = false
        releaseVisualizer()
        audioSessionId = 0
        _state.value = VisualizerState()
    }

    private fun createVisualizer() {
        if (audioSessionId <= 0) {
            _state.value = VisualizerState(
                enabled = false,
                available = false,
                message = "Start a track first, then enable the visualizer.",
            )
            return
        }
        releaseVisualizer()
        val result = runCatching {
            val effect = Visualizer(0, audioSessionId)
            val range = Visualizer.getCaptureSizeRange()
            runCatching { effect.captureSize = range[1].coerceAtMost(1024) }
            effect.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int,
                    ) {
                        if (waveform == null || waveform.isEmpty()) return
                        _state.value = _state.value.copy(
                            enabled = true,
                            available = true,
                            bars = downsample(waveform),
                            message = null,
                        )
                    }

                    override fun onFftDataCapture(
                        visualizer: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int,
                    ) = Unit
                },
                Visualizer.getMaxCaptureRate() / 2,
                true,
                false,
            )
            effect.enabled = true
            effect
        }
        visualizer = result.getOrNull()
        if (visualizer == null) {
            val reason = when (result.exceptionOrNull()) {
                is SecurityException -> "Microphone permission is required for the live visualizer."
                else -> "Live audio visualization is unavailable for this output."
            }
            _state.value = VisualizerState(enabled = false, available = false, message = reason)
        } else {
            _state.value = VisualizerState(enabled = true, available = true, bars = emptyList())
        }
    }

    private fun releaseVisualizer() {
        runCatching { visualizer?.enabled = false }
        runCatching { visualizer?.release() }
        visualizer = null
    }

    private fun downsample(waveform: ByteArray, bars: Int = 48): List<Float> {
        val bucket = (waveform.size / bars).coerceAtLeast(1)
        return (0 until bars).map { index ->
            val start = index * bucket
            val end = (start + bucket).coerceAtMost(waveform.size)
            if (start >= end) return@map 0f
            var sum = 0L
            for (i in start until end) sum += abs(waveform[i].toInt())
            (sum.toFloat() / (end - start) / 128f).coerceIn(0f, 1f)
        }
    }
}

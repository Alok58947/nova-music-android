package com.novamusic.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamusic.app.core.model.AccentColor
import com.novamusic.app.core.model.AppTheme
import com.novamusic.app.core.model.AudioQuality
import com.novamusic.app.core.model.ProviderSummary
import com.novamusic.app.data.db.DownloadStatus
import com.novamusic.app.data.prefs.AppSettings
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.data.providers.ProviderRegistry
import com.novamusic.app.data.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val providers: List<ProviderSummary> = emptyList(),
    val downloadCount: Int = 0,
    val downloadBytes: Long = 0,
    val message: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val registry: ProviderRegistry,
    private val library: LibraryRepository,
) : ViewModel() {

    private val transient = MutableStateFlow<String?>(null)
    private val providers = MutableStateFlow<List<ProviderSummary>>(emptyList())

    val state: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        providers,
        library.observeDownloads(),
        transient,
    ) { prefs, providerList, downloads, message ->
        val completed = downloads.filter { it.download.status == DownloadStatus.COMPLETED }
        SettingsUiState(
            settings = prefs,
            providers = providerList,
            downloadCount = completed.size,
            downloadBytes = completed.sumOf { it.download.totalBytes.coerceAtLeast(0) },
            message = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    init {
        refreshProviders()
    }

    fun refreshProviders() {
        viewModelScope.launch {
            providers.value = registry.summaries()
        }
    }

    fun setTheme(theme: AppTheme) = launchSetting { settingsRepository.setTheme(theme) }

    fun setAccent(accent: AccentColor) = launchSetting { settingsRepository.setAccent(accent) }

    fun setQuality(quality: AudioQuality) = launchSetting { settingsRepository.setQuality(quality) }

    fun setWifiOnly(enabled: Boolean) =
        launchSetting { settingsRepository.setWifiOnlyDownloads(enabled) }

    fun setEqualizerEnabled(enabled: Boolean) =
        launchSetting { settingsRepository.setEqualizerEnabled(enabled) }

    fun setDynamicArtwork(enabled: Boolean) =
        launchSetting { settingsRepository.setDynamicArtwork(enabled) }

    fun setProviderEnabled(providerId: String, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setProviderEnabled(providerId, enabled)
            refreshProviders()
            transient.value = if (enabled) "Provider enabled" else "Provider disabled"
        }
    }

    fun saveJamendoKey(value: String) {
        viewModelScope.launch {
            settingsRepository.setJamendoClientId(value)
            refreshProviders()
            transient.value = if (value.isBlank()) "Jamendo key removed" else "Jamendo key saved on device"
        }
    }

    fun clearFinishedDownloads() {
        viewModelScope.launch {
            val downloads = library.pendingDownloads()
            downloads.filter { it.download.status == DownloadStatus.COMPLETED }
                .forEach { library.deleteDownload(it.download.trackKey) }
            transient.value = "Finished downloads removed"
        }
    }

    fun dismissMessage() {
        transient.value = null
    }

    private fun launchSetting(block: suspend () -> Unit) {
        viewModelScope.launch { runCatching { block() } }
    }
}

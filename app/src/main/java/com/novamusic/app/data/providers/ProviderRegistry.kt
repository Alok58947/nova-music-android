package com.novamusic.app.data.providers

import com.novamusic.app.core.model.ProviderSummary
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.data.providers.jamendo.JamendoProvider
import com.novamusic.app.data.providers.local.LocalMusicProvider
import com.novamusic.app.data.providers.openverse.OpenverseProvider
import com.novamusic.app.data.providers.radio.RadioBrowserProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class ProviderRegistry @Inject constructor(
    private val local: LocalMusicProvider,
    private val radio: RadioBrowserProvider,
    private val openverse: OpenverseProvider,
    private val jamendo: JamendoProvider,
    private val settings: SettingsRepository,
) {
    private val providers: List<MusicProvider> = listOf(local, radio, openverse, jamendo)
    private val byId: Map<String, MusicProvider> = providers.associateBy { it.id }

    fun get(providerId: String): MusicProvider? = byId[providerId]

    fun all(): List<MusicProvider> = providers

    suspend fun enabled(): List<MusicProvider> {
        val prefs = settings.settings.first()
        return providers.filter { prefs.isProviderEnabled(it.id) }
    }

    suspend fun summaries(): List<ProviderSummary> {
        val prefs = settings.settings.first()
        return providers.map { provider ->
            ProviderSummary(
                id = provider.id,
                name = provider.name,
                description = provider.description,
                requiresApiKey = provider.requiresApiKey,
                keyConfigured = !provider.requiresApiKey || prefs.jamendoClientId.isNotBlank(),
                supportsDownload = provider.supportsDownloads,
            )
        }
    }
}

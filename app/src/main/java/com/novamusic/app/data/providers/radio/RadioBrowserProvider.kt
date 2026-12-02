package com.novamusic.app.data.providers.radio

import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSearchResult
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.cleanText
import com.novamusic.app.data.providers.MusicProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

@Singleton
class RadioBrowserProvider @Inject constructor(
    private val api: RadioBrowserApi,
) : MusicProvider {
    override val id: String = ProviderIds.RADIO
    override val name: String = "Radio Browser"
    override val description: String = "Community-maintained directory of public internet radio stations."

    override suspend fun search(query: String, limit: Int): ProviderSearchResult {
        if (query.isBlank()) return ProviderSearchResult()
        val stations = coroutineScope {
            val byName = async { runCatching { api.search(name = query, limit = limit) }.getOrDefault(emptyList()) }
            val byTag = async { runCatching { api.search(tag = query, limit = limit) }.getOrDefault(emptyList()) }
            (byName.await() + byTag.await())
                .filter { it.name.isNotBlank() }
                .distinctBy { it.uuid }
        }
        return ProviderSearchResult(tracks = stations.mapNotNull(::mapStation).take(limit))
    }

    override suspend fun trending(limit: Int): List<Track> =
        runCatching { api.search(limit = limit) }
            .getOrDefault(emptyList())
            .filter { it.name.isNotBlank() }
            .distinctBy { it.uuid }
            .mapNotNull(::mapStation)
            .take(limit)

    private fun mapStation(dto: RadioStationDto): Track? {
        val stream = secureUrl(dto.urlResolved.ifBlank { dto.url }) ?: return null
        if (dto.uuid.isBlank()) return null
        return Track(
            providerId = id,
            id = dto.uuid,
            title = cleanText(dto.name) ?: "Unknown station",
            artist = cleanText(dto.country) ?: "Internet radio",
            album = listOfNotNull(
                cleanText(dto.codec)?.uppercase(),
                dto.bitrate?.takeIf { it > 0 }?.let { "$it kbps" },
            ).joinToString(" • ").ifBlank { "Live radio" },
            artworkUrl = secureUrl(dto.favicon),
            streamUrl = stream,
            durationMs = 0L,
            isLive = true,
            licenseLabel = "Public station stream",
            sourceUrl = secureUrl(dto.homepage),
        )
    }

    private fun secureUrl(value: String?): String? {
        val text = value?.trim().orEmpty()
        if (text.isBlank()) return null
        return text.substringBefore(" ")
            .takeIf { it.startsWith("https://", ignoreCase = true) }
    }
}

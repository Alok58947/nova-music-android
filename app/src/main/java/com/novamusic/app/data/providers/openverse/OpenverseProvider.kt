package com.novamusic.app.data.providers.openverse

import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSearchResult
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.cleanText
import com.novamusic.app.data.providers.MusicProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenverseProvider @Inject constructor(
    private val api: OpenverseApi,
) : MusicProvider {
    override val id: String = ProviderIds.OPENVERSE
    override val name: String = "Openverse"
    override val description: String =
        "Creative Commons and public-domain audio aggregated by the Openverse project."

    override suspend fun search(query: String, limit: Int): ProviderSearchResult {
        if (query.isBlank()) return ProviderSearchResult()
        val response = api.searchAudio(query = query, pageSize = limit)
        return ProviderSearchResult(tracks = response.results.mapNotNull(::mapAudio).take(limit))
    }

    override suspend fun trending(limit: Int): List<Track> =
        search(query = "electronic", limit = limit).tracks

    private fun mapAudio(dto: OpenverseAudioDto): Track? {
        val stream = secureUrl(dto.url) ?: return null
        val id = dto.id.ifBlank { stream }
        val supported = dto.filetype?.lowercase() in setOf(
            "mp3", "mp32", "mp31", "ogg", "oga", "opus", "wav", "flac", "m4a", "aac", null,
        )
        if (!supported) return null
        val artist = cleanText(dto.creator) ?: "Openverse artist"
        return Track(
            providerId = this.id,
            id = id,
            title = cleanText(dto.title) ?: "Untitled track",
            artist = artist,
            album = cleanText(dto.audioSet?.title).orEmpty(),
            artworkUrl = secureUrl(dto.thumbnail),
            streamUrl = stream,
            durationMs = dto.duration?.takeIf { it > 0 } ?: 0L,
            licenseLabel = licenseLabel(dto),
            licenseUrl = dto.licenseUrl,
            sourceUrl = dto.foreignLandingUrl,
        )
    }

    private fun licenseLabel(dto: OpenverseAudioDto): String? {
        val license = dto.license?.lowercase()?.trim() ?: return null
        val version = dto.licenseVersion?.trim().orEmpty()
        val base = when (license) {
            "cc0" -> "CC0"
            "pd", "pdm" -> "Public domain"
            "by" -> "CC BY"
            "by-sa" -> "CC BY-SA"
            "by-nd" -> "CC BY-ND"
            "by-nc" -> "CC BY-NC"
            "by-nc-sa" -> "CC BY-NC-SA"
            "by-nc-nd" -> "CC BY-NC-ND"
            else -> "Creative Commons"
        }
        return listOf(base, version).filter { it.isNotBlank() }.joinToString(" ")
    }

    private fun secureUrl(value: String?): String? {
        val text = value?.trim().orEmpty()
        if (text.isBlank()) return null
        if (text.startsWith("http://", ignoreCase = true)) {
            return "https://" + text.substringAfter("://")
        }
        return text.takeIf { it.startsWith("https://", ignoreCase = true) }
    }
}

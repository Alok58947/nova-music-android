package com.novamusic.app.data.providers.jamendo

import com.novamusic.app.core.model.Album
import com.novamusic.app.core.model.Artist
import com.novamusic.app.core.model.AudioQuality
import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSearchResult
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.cleanText
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.data.providers.MusicProvider
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class JamendoProvider @Inject constructor(
    private val api: JamendoApi,
    private val settings: SettingsRepository,
) : MusicProvider {
    override val id: String = ProviderIds.JAMENDO
    override val name: String = "Jamendo"
    override val description: String =
        "Independent music published under Creative Commons, using the official Jamendo API."
    override val requiresApiKey: Boolean = true
    override val supportsDownloads: Boolean = true

    override suspend fun search(query: String, limit: Int): ProviderSearchResult {
        if (query.isBlank()) return ProviderSearchResult()
        val prefs = settings.settings.first()
        val key = prefs.jamendoClientId
        if (key.isBlank()) return ProviderSearchResult()
        val response = api.tracks(
            clientId = key,
            limit = limit,
            search = query,
            audioFormat = audioFormat(prefs.quality),
        )
        checkResponse(response.headers, response.results.size)
        return ProviderSearchResult(tracks = response.results.mapNotNull(::mapTrack))
    }

    override suspend fun trending(limit: Int): List<Track> {
        val prefs = settings.settings.first()
        val key = prefs.jamendoClientId
        if (key.isBlank()) return emptyList()
        val response = api.tracks(
            clientId = key,
            limit = limit,
            order = "popularity_total",
            audioFormat = audioFormat(prefs.quality),
        )
        checkResponse(response.headers, response.results.size)
        return response.results.mapNotNull(::mapTrack)
    }

    override suspend fun latestTracks(limit: Int): List<Track> {
        val prefs = settings.settings.first()
        val key = prefs.jamendoClientId
        if (key.isBlank()) return emptyList()
        val response = api.tracks(
            clientId = key,
            limit = limit,
            order = "releasedate_desc",
            audioFormat = audioFormat(prefs.quality),
        )
        checkResponse(response.headers, response.results.size)
        return response.results.mapNotNull(::mapTrack)
    }

    override suspend fun newReleaseAlbums(limit: Int): List<Album> {
        val key = settings.settings.first().jamendoClientId
        if (key.isBlank()) return emptyList()
        val response = api.albums(clientId = key, limit = limit)
        checkResponse(response.headers, response.results.size)
        return response.results.mapNotNull { dto ->
            if (dto.id.isBlank()) return@mapNotNull null
            Album(
                providerId = id,
                id = dto.id,
                title = cleanText(dto.name) ?: "Untitled album",
                artist = cleanText(dto.artistName) ?: "Jamendo artist",
                artworkUrl = secureUrl(dto.image),
                year = dto.releasedate?.take(4),
                trackCount = dto.trackCount,
            )
        }
    }

    override suspend fun popularArtists(limit: Int): List<Artist> {
        val key = settings.settings.first().jamendoClientId
        if (key.isBlank()) return emptyList()
        val response = api.artists(clientId = key, limit = limit)
        checkResponse(response.headers, response.results.size)
        return response.results.mapNotNull { dto ->
            if (dto.id.isBlank() || dto.name.isBlank()) return@mapNotNull null
            Artist(
                providerId = id,
                id = dto.id,
                name = cleanText(dto.name) ?: dto.name,
                imageUrl = secureUrl(dto.image),
                trackCount = dto.trackCount,
            )
        }
    }

    override suspend fun albumTracks(albumId: String): List<Track> {
        val prefs = settings.settings.first()
        val key = prefs.jamendoClientId
        if (key.isBlank()) return emptyList()
        val response = api.tracks(
            clientId = key,
            limit = 100,
            albumId = albumId,
            audioFormat = audioFormat(prefs.quality),
        )
        checkResponse(response.headers, response.results.size)
        return response.results.mapNotNull(::mapTrack)
    }

    private fun audioFormat(quality: AudioQuality): String = when (quality) {
        AudioQuality.DATA_SAVER -> "mp31"
        else -> "mp32"
    }

    private fun checkResponse(headers: JamendoHeaders?, size: Int) {
        if (headers?.status == "failed") {
            throw IOException(headers.errorMessage ?: "Jamendo request failed")
        }
        if (size == 0 && headers?.warnings?.isNotBlank() == true) {
            throw IOException(headers.warnings)
        }
    }

    private fun mapTrack(dto: JamendoTrackDto): Track? {
        val stream = secureUrl(dto.audio) ?: return null
        if (dto.id.isBlank()) return null
        val downloadAllowed = dto.downloadAllowed && !dto.audiodownload.isNullOrBlank()
        return Track(
            providerId = id,
            id = dto.id,
            title = cleanText(dto.name) ?: "Untitled track",
            artist = cleanText(dto.artistName) ?: "Jamendo artist",
            album = cleanText(dto.albumName).orEmpty(),
            albumId = dto.albumId.takeIf { it.isNotBlank() },
            artworkUrl = secureUrl(dto.albumImage ?: dto.image),
            streamUrl = stream,
            durationMs = dto.duration.coerceAtLeast(0) * 1000L,
            licenseLabel = licenseLabel(dto.licenseUrl),
            licenseUrl = dto.licenseUrl,
            sourceUrl = dto.shareurl,
            downloadable = downloadAllowed,
            downloadUrl = if (downloadAllowed) secureUrl(dto.audiodownload) else null,
        )
    }

    private fun licenseLabel(url: String?): String {
        if (url.isNullOrBlank()) return "Creative Commons"
        val compact = url.lowercase()
        val type = when {
            "/by-nc-nd/" in compact -> "BY-NC-ND"
            "/by-nc-sa/" in compact -> "BY-NC-SA"
            "/by-nc/" in compact -> "BY-NC"
            "/by-nd/" in compact -> "BY-ND"
            "/by-sa/" in compact -> "BY-SA"
            "/by/" in compact -> "BY"
            "/cc0/" in compact -> "CC0"
            else -> "Creative Commons"
        }
        val version = Regex("/(\\d+\\.\\d+)/?$").find(compact)?.groupValues?.getOrNull(1)
        return if (type == "CC0") "CC0" else listOf("CC", type, version.orEmpty())
            .filter { it.isNotBlank() }.joinToString(" ")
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

package com.novamusic.app.data.repository

import com.novamusic.app.core.model.Album
import com.novamusic.app.core.model.Artist
import com.novamusic.app.core.model.HomeData
import com.novamusic.app.core.model.NovaMixes
import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSearchSection
import com.novamusic.app.core.model.ProviderSummary
import com.novamusic.app.core.model.SearchAggregate
import com.novamusic.app.core.model.Track
import com.novamusic.app.data.prefs.SettingsRepository
import com.novamusic.app.data.providers.ProviderRegistry
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Singleton
class MusicRepository @Inject constructor(
    private val registry: ProviderRegistry,
    private val settings: SettingsRepository,
    private val library: LibraryRepository,
) {
    suspend fun loadHome(): HomeData = coroutineScope {
        val prefs = settings.settings.first()
        val warnings = mutableListOf<String>()

        val recent = async { runCatching { library.observeHistory(12).first() }.getOrDefault(emptyList()) }
        val stations = async {
            if (!prefs.radioEnabled) emptyList() else runCatching {
                registry.get(ProviderIds.RADIO)?.trending(10).orEmpty()
            }.onFailure { warnings += "Radio Browser: ${it.readable()}" }.getOrDefault(emptyList())
        }
        val fresh = async {
            if (!prefs.openverseEnabled) emptyList() else runCatching {
                registry.get(ProviderIds.OPENVERSE)?.search("electronic", 10)?.tracks.orEmpty()
            }.onFailure { warnings += "Openverse: ${it.readable()}" }.getOrDefault(emptyList())
        }
        val chill = async {
            if (!prefs.openverseEnabled) emptyList() else runCatching {
                registry.get(ProviderIds.OPENVERSE)?.search("acoustic", 10)?.tracks.orEmpty()
            }.onFailure { warnings += "Openverse: ${it.readable()}" }.getOrDefault(emptyList())
        }
        val jamendoAlbums = async {
            if (!prefs.isProviderEnabled(ProviderIds.JAMENDO)) emptyList() else runCatching {
                registry.get(ProviderIds.JAMENDO)?.newReleaseAlbums(10).orEmpty()
            }.onFailure { warnings += "Jamendo: ${it.readable()}" }.getOrDefault(emptyList())
        }
        val jamendoTracks = async {
            if (!prefs.isProviderEnabled(ProviderIds.JAMENDO)) emptyList() else runCatching {
                registry.get(ProviderIds.JAMENDO)?.latestTracks(10).orEmpty()
            }.onFailure { warnings += "Jamendo: ${it.readable()}" }.getOrDefault(emptyList())
        }
        val jamendoArtists = async {
            if (!prefs.isProviderEnabled(ProviderIds.JAMENDO)) emptyList() else runCatching {
                registry.get(ProviderIds.JAMENDO)?.popularArtists(10).orEmpty()
            }.onFailure { warnings += "Jamendo: ${it.readable()}" }.getOrDefault(emptyList())
        }
        val localAlbums = async {
            if (!prefs.localEnabled) emptyList() else runCatching {
                registry.get(ProviderIds.LOCAL)?.newReleaseAlbums(10).orEmpty()
            }.getOrDefault(emptyList())
        }
        val localTracks = async {
            if (!prefs.localEnabled) emptyList() else runCatching {
                registry.get(ProviderIds.LOCAL)?.trending(10).orEmpty()
            }.getOrDefault(emptyList())
        }

        val freshTracks = fresh.await()
        val chillTracks = chill.await()
        val jamendoTrackList = jamendoTracks.await()
        val local = localTracks.await()
        val artists = jamendoArtists.await().ifEmpty {
            (freshTracks + chillTracks + jamendoTrackList + local)
                .filter { it.artist.isNotBlank() && !it.artist.equals("Unknown artist", true) }
                .distinctBy { it.artist.lowercase() }
                .take(10)
                .map {
                    Artist(
                        providerId = it.providerId,
                        id = it.artist,
                        name = it.artist,
                        imageUrl = it.artworkUrl,
                    )
                }
        }
        HomeData(
            recent = recent.await(),
            trendingStations = stations.await(),
            freshTracks = freshTracks,
            chillTracks = chillTracks,
            popularArtists = artists,
            featuredAlbums = localAlbums.await(),
            newReleases = jamendoAlbums.await(),
            newTracks = jamendoTrackList.ifEmpty { local },
            curatedMixes = NovaMixes.all,
            localTracks = local,
            localAlbums = localAlbums.await(),
            warnings = warnings.distinct(),
        )
    }

    suspend fun searchAll(query: String, providerFilter: String? = null): SearchAggregate =
        coroutineScope {
            if (query.isBlank()) return@coroutineScope SearchAggregate(query = query)
            val enabled = registry.enabled()
                .filter { providerFilter == null || it.id == providerFilter }
            val deferred = enabled.map { provider ->
                provider to async(Dispatchers.IO) {
                    runCatching { provider.search(query.trim(), 20) }
                }
            }
            val sections = deferred.map { (provider, result) ->
                val value = result.await()
                ProviderSearchSection(
                    providerId = provider.id,
                    providerName = provider.name,
                    tracks = value.getOrNull()?.tracks.orEmpty(),
                    albums = value.getOrNull()?.albums.orEmpty(),
                    artists = value.getOrNull()?.artists.orEmpty(),
                    error = value.exceptionOrNull()?.readable(),
                )
            }.filter { it.error == null || it.tracks.isNotEmpty() || it.albums.isNotEmpty() || it.artists.isNotEmpty() }
            SearchAggregate(
                query = query,
                sections = sections,
                warnings = sections.mapNotNull { section ->
                    section.error?.let { "${section.providerName}: $it" }
                },
            )
        }

    suspend fun albumTracks(providerId: String, albumId: String): List<Track> =
        withContext(Dispatchers.IO) {
            runCatching { registry.get(providerId)?.albumTracks(albumId).orEmpty() }
                .getOrDefault(emptyList())
        }

    suspend fun mixTracks(mixId: String): List<Track> {
        val mix = NovaMixes.all.firstOrNull { it.id == mixId } ?: return emptyList()
        val prefs = settings.settings.first()
        if (prefs.openverseEnabled) {
            val tracks = withContext(Dispatchers.IO) {
                runCatching { registry.get(ProviderIds.OPENVERSE)?.search(mix.query, 30)?.tracks.orEmpty() }
                    .getOrDefault(emptyList())
            }
            if (tracks.isNotEmpty()) return tracks
        }
        if (prefs.isProviderEnabled(ProviderIds.JAMENDO)) {
            val tracks = withContext(Dispatchers.IO) {
                runCatching { registry.get(ProviderIds.JAMENDO)?.search(mix.query, 30)?.tracks.orEmpty() }
                    .getOrDefault(emptyList())
            }
            if (tracks.isNotEmpty()) return tracks
        }
        if (prefs.radioEnabled) {
            return withContext(Dispatchers.IO) {
                runCatching { registry.get(ProviderIds.RADIO)?.search(mix.query, 20)?.tracks.orEmpty() }
                    .getOrDefault(emptyList())
            }
        }
        return emptyList()
    }

    suspend fun providerSummaries(): List<ProviderSummary> = registry.summaries()

    suspend fun localTracks(): List<Track> = withContext(Dispatchers.IO) {
        runCatching { registry.get(ProviderIds.LOCAL)?.trending(1000).orEmpty() }
            .getOrDefault(emptyList())
    }

    suspend fun artistTracks(artist: String, providerId: String? = null): List<Track> {
        val filters = if (providerId != null) listOfNotNull(registry.get(providerId)) else registry.enabled()
        return withContext(Dispatchers.IO) {
            filters.mapNotNull { provider ->
                runCatching { provider.search(artist, 20) }.getOrNull()?.tracks
                    ?.filter { it.artist.equals(artist, ignoreCase = true) }
            }.flatten().distinctBy { it.key }.take(50)
        }
    }

    private fun Throwable.readable(): String =
        message?.take(140)?.ifBlank { null } ?: this::class.simpleName.orEmpty()
}

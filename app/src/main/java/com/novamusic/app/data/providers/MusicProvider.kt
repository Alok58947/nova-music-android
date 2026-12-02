package com.novamusic.app.data.providers

import com.novamusic.app.core.model.Album
import com.novamusic.app.core.model.Artist
import com.novamusic.app.core.model.ProviderSearchResult
import com.novamusic.app.core.model.Track

interface MusicProvider {
    val id: String
    val name: String
    val description: String
    val requiresApiKey: Boolean get() = false
    val supportsDownloads: Boolean get() = false

    suspend fun search(query: String, limit: Int = 20): ProviderSearchResult
    suspend fun trending(limit: Int = 10): List<Track> = emptyList()
    suspend fun latestTracks(limit: Int = 10): List<Track> = emptyList()
    suspend fun newReleaseAlbums(limit: Int = 12): List<Album> = emptyList()
    suspend fun popularArtists(limit: Int = 10): List<Artist> = emptyList()
    suspend fun albumTracks(albumId: String): List<Track> = emptyList()
}

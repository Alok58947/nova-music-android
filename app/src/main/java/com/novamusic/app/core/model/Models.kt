package com.novamusic.app.core.model

import kotlinx.serialization.Serializable

/** Stable provider identifiers used in the database and media extras. */
object ProviderIds {
    const val LOCAL = "local"
    const val RADIO = "radio"
    const val OPENVERSE = "openverse"
    const val JAMENDO = "jamendo"
}

/**
 * A playable item. All providers map their catalogue into this single model.
 * `key` is derived so it is stable across process restarts and database rows.
 */
@Serializable
data class Track(
    val providerId: String,
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val albumId: String? = null,
    val artworkUrl: String? = null,
    val streamUrl: String? = null,
    val durationMs: Long = 0L,
    val isLive: Boolean = false,
    val licenseLabel: String? = null,
    val licenseUrl: String? = null,
    val sourceUrl: String? = null,
    val localUri: String? = null,
    val downloadable: Boolean = false,
    val downloadUrl: String? = null,
) {
    val key: String get() = "$providerId:$id"
    val playableUri: String? get() = localUri ?: streamUrl
}

@Serializable
data class Album(
    val providerId: String,
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String? = null,
    val year: String? = null,
    val trackCount: Int = 0,
)

@Serializable
data class Artist(
    val providerId: String,
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val trackCount: Int = 0,
)

data class ProviderSearchResult(
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
)

data class ProviderSummary(
    val id: String,
    val name: String,
    val description: String,
    val requiresApiKey: Boolean = false,
    val keyConfigured: Boolean = false,
    val supportsDownload: Boolean = false,
)

enum class AudioQuality(val storageKey: String, val label: String) {
    AUTO("auto", "Auto"),
    HIGH("high", "High"),
    DATA_SAVER("saver", "Data saver");

    companion object {
        fun from(value: String?): AudioQuality =
            entries.firstOrNull { it.storageKey == value } ?: AUTO
    }
}

enum class AppTheme(val storageKey: String, val label: String) {
    GLASS("glass", "Glass"),
    AMOLED("amoled", "AMOLED"),
    DARK("dark", "Dark");

    companion object {
        fun from(value: String?): AppTheme =
            entries.firstOrNull { it.storageKey == value } ?: GLASS
    }
}

enum class AccentColor(val storageKey: String, val label: String) {
    VIOLET("violet", "Neon violet"),
    MAGENTA("magenta", "Hot magenta"),
    CYAN("cyan", "Electric cyan"),
    LIME("lime", "Acid lime");

    companion object {
        fun from(value: String?): AccentColor =
            entries.firstOrNull { it.storageKey == value } ?: VIOLET
    }
}

data class ProviderSearchSection(
    val providerId: String,
    val providerName: String,
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val error: String? = null,
)

data class SearchAggregate(
    val query: String = "",
    val sections: List<ProviderSearchSection> = emptyList(),
    val warnings: List<String> = emptyList(),
) {
    val totalTracks: Int get() = sections.sumOf { it.tracks.size }
    val isEmpty: Boolean get() = sections.all {
        it.tracks.isEmpty() && it.albums.isEmpty() && it.artists.isEmpty()
    }
}

data class NovaMix(
    val id: String,
    val title: String,
    val subtitle: String,
    val query: String,
    val tagline: String,
)

object NovaMixes {
    val all: List<NovaMix> = listOf(
        NovaMix(
            id = "neon-nights",
            title = "Neon Nights",
            subtitle = "Synthwave after dark",
            query = "synthwave",
            tagline = "Retro-future glow for late drives.",
        ),
        NovaMix(
            id = "focus-flow",
            title = "Focus Flow",
            subtitle = "Ambient deep work",
            query = "ambient",
            tagline = "Long horizons, soft edges, no vocals.",
        ),
        NovaMix(
            id = "electric-pulse",
            title = "Electric Pulse",
            subtitle = "High-voltage electronic",
            query = "electronic",
            tagline = "Club energy without the club.",
        ),
        NovaMix(
            id = "acoustic-dawn",
            title = "Acoustic Dawn",
            subtitle = "Warm strings, slow coffee",
            query = "acoustic",
            tagline = "Sunlight on wood and strings.",
        ),
        NovaMix(
            id = "lofi-orbit",
            title = "Lo-Fi Orbit",
            subtitle = "Bedroom beats",
            query = "lofi",
            tagline = "Dusty drums for drifting thoughts.",
        ),
        NovaMix(
            id = "indie-radar",
            title = "Indie Radar",
            subtitle = "New voices, no algorithm",
            query = "indie",
            tagline = "Creative Commons finds worth sharing.",
        ),
    )
}


data class HomeData(
    val recent: List<Track> = emptyList(),
    val trendingStations: List<Track> = emptyList(),
    val freshTracks: List<Track> = emptyList(),
    val chillTracks: List<Track> = emptyList(),
    val popularArtists: List<Artist> = emptyList(),
    val featuredAlbums: List<Album> = emptyList(),
    val newReleases: List<Album> = emptyList(),
    val newTracks: List<Track> = emptyList(),
    val curatedMixes: List<NovaMix> = emptyList(),
    val localTracks: List<Track> = emptyList(),
    val localAlbums: List<Album> = emptyList(),
    val warnings: List<String> = emptyList(),
)

data class LyricsLine(val timeMs: Long, val text: String)

data class Lyrics(val lines: List<LyricsLine>)

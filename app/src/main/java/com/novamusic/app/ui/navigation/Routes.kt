package com.novamusic.app.ui.navigation

import android.net.Uri

sealed class NovaRoute(val path: String) {
    data object Home : NovaRoute("home")
    data object Search : NovaRoute("search")
    data object Library : NovaRoute("library")
    data object Settings : NovaRoute("settings")
    data object Player : NovaRoute("player")
    data object Queue : NovaRoute("queue")
    data object Equalizer : NovaRoute("equalizer")
    data object About : NovaRoute("about")
    data object Privacy : NovaRoute("privacy")
    data object Downloads : NovaRoute("downloads")
    data object History : NovaRoute("history")
    data object Favorites : NovaRoute("favorites")

    data object Playlist : NovaRoute("playlist/{playlistId}") {
        fun of(id: Long) = "playlist/$id"
    }

    data object Mix : NovaRoute("mix/{mixId}") {
        fun of(id: String) = "mix/${Uri.encode(id)}"
    }

    data object AlbumDetail : NovaRoute("album?providerId={providerId}&albumId={albumId}&title={title}") {
        fun of(providerId: String, albumId: String, title: String): String =
            "album?providerId=${Uri.encode(providerId)}&albumId=${Uri.encode(albumId)}&title=${Uri.encode(title)}"
    }

    data object ArtistDetail : NovaRoute("artist?providerId={providerId}&name={name}") {
        fun of(providerId: String, name: String): String =
            "artist?providerId=${Uri.encode(providerId)}&name=${Uri.encode(name)}"
    }

    data object Lyrics : NovaRoute("lyrics")

    companion object {
        val tabs = listOf(Home, Search, Library, Settings)
    }
}

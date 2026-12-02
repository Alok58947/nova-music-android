package com.novamusic.app.data.providers.jamendo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class JamendoHeaders(
    val status: String? = null,
    val code: Int? = null,
    @SerialName("error_message") val errorMessage: String? = null,
    @SerialName("warnings") val warnings: String? = null,
    @SerialName("results_count") val resultsCount: Int? = null,
)

@Serializable
data class JamendoTracksResponse(
    val headers: JamendoHeaders? = null,
    val results: List<JamendoTrackDto> = emptyList(),
)

@Serializable
data class JamendoTrackDto(
    val id: String = "",
    val name: String = "",
    val duration: Int = 0,
    @SerialName("artist_id") val artistId: String = "",
    @SerialName("artist_name") val artistName: String = "",
    @SerialName("artist_image") val artistImage: String? = null,
    @SerialName("album_id") val albumId: String = "",
    @SerialName("album_name") val albumName: String = "",
    @SerialName("album_image") val albumImage: String? = null,
    val image: String? = null,
    val audio: String? = null,
    val audiodownload: String? = null,
    @SerialName("audiodownload_allowed") val downloadAllowed: Boolean = false,
    @SerialName("license_ccurl") val licenseUrl: String? = null,
    val releasedate: String? = null,
    val shareurl: String? = null,
)

@Serializable
data class JamendoAlbumsResponse(
    val headers: JamendoHeaders? = null,
    val results: List<JamendoAlbumDto> = emptyList(),
)

@Serializable
data class JamendoAlbumDto(
    val id: String = "",
    val name: String = "",
    @SerialName("artist_id") val artistId: String = "",
    @SerialName("artist_name") val artistName: String = "",
    val image: String? = null,
    val releasedate: String? = null,
    @SerialName("track_count") val trackCount: Int = 0,
)

@Serializable
data class JamendoArtistsResponse(
    val headers: JamendoHeaders? = null,
    val results: List<JamendoArtistDto> = emptyList(),
)

@Serializable
data class JamendoArtistDto(
    val id: String = "",
    val name: String = "",
    val image: String? = null,
    @SerialName("track_count") val trackCount: Int = 0,
)

interface JamendoApi {
    @GET("v3.0/tracks/")
    suspend fun tracks(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("search") search: String? = null,
        @Query("order") order: String? = null,
        @Query("album_id") albumId: String? = null,
        @Query("audioformat") audioFormat: String = "mp32",
        @Query("include") include: String = "musicinfo",
    ): JamendoTracksResponse

    @GET("v3.0/albums/")
    suspend fun albums(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 12,
        @Query("order") order: String = "releasedate_desc",
        @Query("imagesize") imageSize: Int = 600,
    ): JamendoAlbumsResponse

    @GET("v3.0/artists/")
    suspend fun artists(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 12,
        @Query("order") order: String = "popularity_total",
        @Query("imagesize") imageSize: Int = 400,
    ): JamendoArtistsResponse
}

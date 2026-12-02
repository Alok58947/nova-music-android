package com.novamusic.app.data.providers.openverse

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class OpenverseResponse(
    @SerialName("result_count") val resultCount: Int = 0,
    val page: Int = 1,
    @SerialName("page_count") val pageCount: Int = 0,
    val results: List<OpenverseAudioDto> = emptyList(),
)

@Serializable
data class OpenverseAudioDto(
    val id: String = "",
    val title: String? = null,
    val creator: String? = null,
    val url: String? = null,
    val thumbnail: String? = null,
    val duration: Long? = null,
    val license: String? = null,
    @SerialName("license_version") val licenseVersion: String? = null,
    @SerialName("license_url") val licenseUrl: String? = null,
    @SerialName("foreign_landing_url") val foreignLandingUrl: String? = null,
    val source: String? = null,
    val attribution: String? = null,
    val filetype: String? = null,
    val genres: List<String>? = null,
    @SerialName("audio_set") val audioSet: OpenverseAudioSet? = null,
)

@Serializable
data class OpenverseAudioSet(
    val title: String? = null,
    @SerialName("foreign_landing_url") val foreignLandingUrl: String? = null,
)

interface OpenverseApi {
    @GET("v1/audio/")
    suspend fun searchAudio(
        @Query("q") query: String,
        @Query("page_size") pageSize: Int = 20,
        @Query("page") page: Int = 1,
    ): OpenverseResponse
}

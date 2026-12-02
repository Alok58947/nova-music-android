package com.novamusic.app.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.novamusic.app.core.model.Track

private object Extras {
    const val PROVIDER = "nova.provider"
    const val REMOTE_ID = "nova.remoteId"
    const val STREAM_URL = "nova.streamUrl"
    const val LOCAL_URI = "nova.localUri"
    const val ALBUM_ID = "nova.albumId"
    const val DURATION = "nova.duration"
    const val LIVE = "nova.live"
    const val LICENSE = "nova.license"
    const val LICENSE_URL = "nova.licenseUrl"
    const val SOURCE_URL = "nova.sourceUrl"
    const val DOWNLOADABLE = "nova.downloadable"
    const val DOWNLOAD_URL = "nova.downloadUrl"
}

fun Track.toMediaItem(): MediaItem? {
    val uri = playableUri?.takeIf { it.isNotBlank() } ?: return null
    val extras = Bundle().apply {
        putString(Extras.PROVIDER, providerId)
        putString(Extras.REMOTE_ID, id)
        putString(Extras.STREAM_URL, streamUrl)
        putString(Extras.LOCAL_URI, localUri)
        putString(Extras.ALBUM_ID, albumId)
        putLong(Extras.DURATION, durationMs)
        putBoolean(Extras.LIVE, isLive)
        putString(Extras.LICENSE, licenseLabel)
        putString(Extras.LICENSE_URL, licenseUrl)
        putString(Extras.SOURCE_URL, sourceUrl)
        putBoolean(Extras.DOWNLOADABLE, downloadable)
        putString(Extras.DOWNLOAD_URL, downloadUrl)
    }
    val metadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setAlbumTitle(album)
        .setArtworkUri(artworkUrl?.let(Uri::parse))
        .setIsPlayable(true)
        .setIsBrowsable(false)
        .setExtras(extras)
        .apply {
            if (durationMs > 0) setDurationMs(durationMs)
        }
        .build()
    return MediaItem.Builder()
        .setMediaId(key)
        .setUri(uri)
        .setMediaMetadata(metadata)
        .build()
}

fun MediaItem.toTrack(): Track? {
    val extras = mediaMetadata.extras
    val providerId = extras?.getString(Extras.PROVIDER)
        ?: mediaId.substringBefore(':', missingDelimiterValue = "")
    val remoteId = extras?.getString(Extras.REMOTE_ID)
        ?: mediaId.substringAfter(':', missingDelimiterValue = mediaId)
    if (providerId.isBlank() || remoteId.isBlank()) return null
    return Track(
        providerId = providerId,
        id = remoteId,
        title = mediaMetadata.title?.toString().orEmpty().ifBlank { "Unknown track" },
        artist = mediaMetadata.artist?.toString().orEmpty().ifBlank { "Unknown artist" },
        album = mediaMetadata.albumTitle?.toString().orEmpty(),
        albumId = extras?.getString(Extras.ALBUM_ID),
        artworkUrl = mediaMetadata.artworkUri?.toString(),
        streamUrl = extras?.getString(Extras.STREAM_URL) ?: localConfiguration?.uri?.toString(),
        durationMs = extras?.getLong(Extras.DURATION, 0L) ?: mediaMetadata.durationMs ?: 0L,
        isLive = extras?.getBoolean(Extras.LIVE, false) ?: false,
        licenseLabel = extras?.getString(Extras.LICENSE),
        licenseUrl = extras?.getString(Extras.LICENSE_URL),
        sourceUrl = extras?.getString(Extras.SOURCE_URL),
        localUri = extras?.getString(Extras.LOCAL_URI),
        downloadable = extras?.getBoolean(Extras.DOWNLOADABLE, false) ?: false,
        downloadUrl = extras?.getString(Extras.DOWNLOAD_URL),
    )
}

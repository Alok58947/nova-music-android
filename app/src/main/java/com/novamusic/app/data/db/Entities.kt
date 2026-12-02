package com.novamusic.app.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.novamusic.app.core.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val key: String,
    val providerId: String,
    val remoteId: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: String?,
    val artworkUrl: String?,
    val streamUrl: String?,
    val durationMs: Long,
    val isLive: Boolean,
    val licenseLabel: String?,
    val licenseUrl: String?,
    val sourceUrl: String?,
    val localUri: String?,
    val downloadable: Boolean,
    val downloadUrl: String?,
) {
    fun toTrack(): Track = Track(
        providerId = providerId,
        id = remoteId,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        artworkUrl = artworkUrl,
        streamUrl = streamUrl,
        durationMs = durationMs,
        isLive = isLive,
        licenseLabel = licenseLabel,
        licenseUrl = licenseUrl,
        sourceUrl = sourceUrl,
        localUri = localUri,
        downloadable = downloadable,
        downloadUrl = downloadUrl,
    )
}

fun Track.toEntity(localUriOverride: String? = null): TrackEntity = TrackEntity(
    key = key,
    providerId = providerId,
    remoteId = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationMs = durationMs,
    isLive = isLive,
    licenseLabel = licenseLabel,
    licenseUrl = licenseUrl,
    sourceUrl = sourceUrl,
    localUri = localUriOverride ?: localUri,
    downloadable = downloadable,
    downloadUrl = downloadUrl,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val trackKey: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val coverUrl: String? = null,
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackKey"],
)
data class PlaylistTrackEntity(
    val playlistId: Long,
    val trackKey: String,
    val position: Int,
)

@Entity(tableName = "history", indices = [Index("playedAt"), Index("trackKey")])
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackKey: String,
    val playedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val trackKey: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val fileName: String,
    val filePath: String?,
    val totalBytes: Long = 0,
    val downloadedBytes: Long = 0,
    val status: String = DownloadStatus.ENQUEUED,
    val createdAt: Long = System.currentTimeMillis(),
    val error: String? = null,
)

object DownloadStatus {
    const val ENQUEUED = "enqueued"
    const val RUNNING = "running"
    const val COMPLETED = "completed"
    const val FAILED = "failed"
}

data class PlaylistWithCount(
    @Embedded val playlist: PlaylistEntity,
    val trackCount: Int,
)

data class DownloadWithTrack(
    @Embedded val download: DownloadEntity,
    @Relation(parentColumn = "trackKey", entityColumn = "key")
    val tracks: List<TrackEntity>,
) {
    val track: TrackEntity? get() = tracks.firstOrNull()
}

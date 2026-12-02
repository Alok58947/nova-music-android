package com.novamusic.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(track: TrackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tracks: List<TrackEntity>)

    @Query("SELECT * FROM tracks WHERE key = :key LIMIT 1")
    suspend fun get(key: String): TrackEntity?

    @Query("DELETE FROM tracks WHERE key = :key")
    suspend fun delete(key: String)
}

@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE trackKey = :key")
    suspend fun remove(key: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE trackKey = :key)")
    fun observeIsFavorite(key: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE trackKey = :key)")
    suspend fun isFavorite(key: String): Boolean

    @Query(
        """
        SELECT t.* FROM tracks t
        INNER JOIN favorites f ON f.trackKey = t.key
        ORDER BY f.addedAt DESC
        """
    )
    fun observeFavoriteTracks(): Flow<List<TrackEntity>>
}

@Dao
interface PlaylistDao {
    @Insert
    suspend fun insert(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: Long)

    @Query(
        """
        SELECT p.*, (SELECT COUNT(*) FROM playlist_tracks pt WHERE pt.playlistId = p.id) AS trackCount
        FROM playlists p
        ORDER BY p.createdAt DESC
        """
    )
    fun observePlaylists(): Flow<List<PlaylistWithCount>>

    @Query("SELECT * FROM playlists WHERE id = :id LIMIT 1")
    fun observePlaylist(id: Long): Flow<PlaylistEntity?>

    @Query("SELECT * FROM playlists WHERE id = :id LIMIT 1")
    suspend fun get(id: Long): PlaylistEntity?
}

@Dao
interface PlaylistTrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<PlaylistTrackEntity>)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackKey = :trackKey")
    suspend fun remove(playlistId: Long, trackKey: String)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun deleteForPlaylist(playlistId: Long)

    @Query("SELECT COALESCE(MAX(position), -1) FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun maxPosition(playlistId: Long): Int

    @Query("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = :playlistId AND trackKey = :trackKey")
    suspend fun contains(playlistId: Long, trackKey: String): Int

    @Query(
        """
        SELECT t.* FROM tracks t
        INNER JOIN playlist_tracks pt ON pt.trackKey = t.key
        WHERE pt.playlistId = :playlistId
        ORDER BY pt.position ASC
        """
    )
    fun observeTracks(playlistId: Long): Flow<List<TrackEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM playlist_tracks pt
        INNER JOIN tracks t ON t.key = pt.trackKey
        WHERE pt.playlistId = :playlistId
        """
    )
    fun observeCount(playlistId: Long): Flow<Int>
}

@Dao
interface HistoryDao {
    @Insert
    suspend fun insert(history: HistoryEntity)

    @Query(
        """
        SELECT t.* FROM tracks t
        INNER JOIN history h ON h.trackKey = t.key
        GROUP BY t.key
        ORDER BY MAX(h.playedAt) DESC
        LIMIT :limit
        """
    )
    fun observeRecent(limit: Int = 30): Flow<List<TrackEntity>>

    @Query("DELETE FROM history")
    suspend fun clear()

    @Query(
        """
        DELETE FROM history WHERE id NOT IN (
            SELECT id FROM history ORDER BY playedAt DESC LIMIT 300
        )
        """
    )
    suspend fun trim()
}

@Dao
interface DownloadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(download: DownloadEntity)

    @Query("SELECT * FROM downloads WHERE trackKey = :trackKey LIMIT 1")
    suspend fun get(trackKey: String): DownloadEntity?

    @Query("DELETE FROM downloads WHERE trackKey = :trackKey")
    suspend fun delete(trackKey: String)

    @Transaction
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeDownloads(): Flow<List<DownloadWithTrack>>

    @Query("UPDATE downloads SET status = :status, downloadedBytes = :bytes, totalBytes = :total, error = :error WHERE trackKey = :key")
    suspend fun updateProgress(
        key: String,
        status: String,
        bytes: Long,
        total: Long,
        error: String? = null,
    )

    @Query("UPDATE downloads SET status = :status, error = :error WHERE trackKey = :key")
    suspend fun updateStatus(key: String, status: String, error: String? = null)

    @Query("UPDATE downloads SET filePath = :path, status = :status, downloadedBytes = :total, totalBytes = :total WHERE trackKey = :key")
    suspend fun markCompleted(
        key: String,
        path: String,
        total: Long,
        status: String = DownloadStatus.COMPLETED,
    )
}

package com.novamusic.app.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.novamusic.app.core.model.Lyrics
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.LrcParser
import com.novamusic.app.data.db.DownloadDao
import com.novamusic.app.data.db.DownloadStatus
import com.novamusic.app.data.db.DownloadWithTrack
import com.novamusic.app.data.db.FavoriteDao
import com.novamusic.app.data.db.FavoriteEntity
import com.novamusic.app.data.db.HistoryDao
import com.novamusic.app.data.db.HistoryEntity
import com.novamusic.app.data.db.PlaylistDao
import com.novamusic.app.data.db.PlaylistEntity
import com.novamusic.app.data.db.PlaylistTrackDao
import com.novamusic.app.data.db.PlaylistTrackEntity
import com.novamusic.app.data.db.PlaylistWithCount
import com.novamusic.app.data.db.TrackDao
import com.novamusic.app.data.db.toEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class LibraryRepository @Inject constructor(
    private val trackDao: TrackDao,
    private val favoriteDao: FavoriteDao,
    private val playlistDao: PlaylistDao,
    private val playlistTrackDao: PlaylistTrackDao,
    private val historyDao: HistoryDao,
    private val downloadDao: DownloadDao,
    @ApplicationContext private val context: Context,
) {
    fun observeFavorites(): Flow<List<Track>> =
        favoriteDao.observeFavoriteTracks().map { list -> list.map { it.toTrack() } }

    fun observeHistory(limit: Int = 30): Flow<List<Track>> =
        historyDao.observeRecent(limit).map { list -> list.map { it.toTrack() } }

    fun observeIsFavorite(key: String): Flow<Boolean> = favoriteDao.observeIsFavorite(key)

    fun observePlaylists(): Flow<List<PlaylistWithCount>> = playlistDao.observePlaylists()

    fun observePlaylistTracks(playlistId: Long): Flow<List<Track>> =
        playlistTrackDao.observeTracks(playlistId).map { list -> list.map { it.toTrack() } }

    fun observePlaylist(playlistId: Long): Flow<PlaylistEntity?> = playlistDao.observePlaylist(playlistId)

    fun observeDownloads(): Flow<List<DownloadWithTrack>> = downloadDao.observeDownloads()

    suspend fun saveTrack(track: Track) = trackDao.upsert(track.toEntity())

    suspend fun getTrack(key: String): Track? = trackDao.get(key)?.toTrack()

    suspend fun toggleFavorite(track: Track): Boolean = withContext(Dispatchers.IO) {
        trackDao.upsert(track.toEntity())
        val exists = favoriteDao.isFavorite(track.key)
        if (exists) {
            favoriteDao.remove(track.key)
            false
        } else {
            favoriteDao.add(FavoriteEntity(track.key))
            true
        }
    }

    suspend fun recordPlayed(track: Track) = withContext(Dispatchers.IO) {
        if (track.playableUri.isNullOrBlank()) return@withContext
        trackDao.upsert(track.toEntity())
        historyDao.insert(HistoryEntity(trackKey = track.key))
        historyDao.trim()
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) { historyDao.clear() }

    suspend fun createPlaylist(name: String): Long = withContext(Dispatchers.IO) {
        playlistDao.insert(PlaylistEntity(name = name.trim().take(80)))
    }

    suspend fun renamePlaylist(id: Long, name: String) = withContext(Dispatchers.IO) {
        if (name.isNotBlank()) playlistDao.rename(id, name.trim().take(80))
    }

    suspend fun deletePlaylist(id: Long) = withContext(Dispatchers.IO) {
        playlistTrackDao.deleteForPlaylist(id)
        playlistDao.delete(id)
    }

    suspend fun addToPlaylist(playlistId: Long, track: Track): Boolean = withContext(Dispatchers.IO) {
        trackDao.upsert(track.toEntity())
        if (playlistTrackDao.contains(playlistId, track.key) > 0) return@withContext false
        val next = playlistTrackDao.maxPosition(playlistId) + 1
        playlistTrackDao.insertAll(
            listOf(PlaylistTrackEntity(playlistId, track.key, next))
        )
        true
    }

    suspend fun removeFromPlaylist(playlistId: Long, trackKey: String) = withContext(Dispatchers.IO) {
        playlistTrackDao.remove(playlistId, trackKey)
    }

    suspend fun deleteDownload(trackKey: String) = withContext(Dispatchers.IO) {
        val download = downloadDao.get(trackKey)
        download?.filePath?.let { path -> runCatching { File(path).delete() } }
        downloadDao.delete(trackKey)
        trackDao.get(trackKey)?.let { entity ->
            trackDao.upsert(entity.copy(localUri = null))
        }
    }

    suspend fun markDownloadComplete(track: Track, filePath: String, totalBytes: Long) =
        withContext(Dispatchers.IO) {
            val fileUri = Uri.fromFile(File(filePath)).toString()
            trackDao.upsert(track.toEntity(localUriOverride = fileUri))
            downloadDao.markCompleted(track.key, filePath, totalBytes)
        }

    suspend fun markDownloadFailed(trackKey: String, message: String) = withContext(Dispatchers.IO) {
        downloadDao.updateStatus(trackKey, DownloadStatus.FAILED, message)
    }

    suspend fun pendingDownloads(): List<DownloadWithTrack> = downloadDao.observeDownloads().first()

    suspend fun loadLyrics(track: Track): Lyrics? = withContext(Dispatchers.IO) {
        val path = localFilePath(track) ?: return@withContext null
        val audio = File(path)
        val base = audio.name.substringBeforeLast('.', audio.name)
        val candidates = listOf(
            File(audio.parentFile, "$base.lrc"),
            File(audio.parentFile, "$base.LRC"),
            File(audio.parentFile, "$base.txt"),
        )
        val lrc = candidates.firstOrNull { it.isFile && it.canRead() } ?: return@withContext null
        val parsed = runCatching { LrcParser.parse(lrc.readText()) }.getOrNull()
        parsed?.takeIf { it.lines.isNotEmpty() }
    }

    private fun localFilePath(track: Track): String? {
        val local = track.localUri ?: track.streamUrl ?: return null
        if (local.startsWith("file://")) return Uri.parse(local).path
        if (!local.startsWith("content://")) return local
        return runCatching {
            val id = ContentUris.parseId(Uri.parse(local))
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Audio.Media.DATA),
                "${MediaStore.Audio.Media._ID} = ?",
                arrayOf(id.toString()),
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}

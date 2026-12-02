package com.novamusic.app.data.providers.local

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.novamusic.app.core.model.Album
import com.novamusic.app.core.model.Artist
import com.novamusic.app.core.model.ProviderIds
import com.novamusic.app.core.model.ProviderSearchResult
import com.novamusic.app.core.model.Track
import com.novamusic.app.core.util.cleanText
import com.novamusic.app.core.util.hasAudioPermission
import com.novamusic.app.data.providers.MusicProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalMusicProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : MusicProvider {
    override val id: String = ProviderIds.LOCAL
    override val name: String = "On this device"
    override val description: String = "Your own audio files, read locally through Android MediaStore."

    private val resolver: ContentResolver get() = context.contentResolver

    private val trackProjection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM,
        MediaStore.Audio.Media.ALBUM_ID,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.DATE_ADDED,
        MediaStore.Audio.Media.DATA,
    )

    fun hasAccess(): Boolean = hasAudioPermission(context)

    override suspend fun search(query: String, limit: Int): ProviderSearchResult {
        if (!hasAccess() || query.isBlank()) return ProviderSearchResult()
        val like = "%${query.trim()}%"
        val selection = "((${MediaStore.Audio.Media.IS_MUSIC} != 0) AND (" +
            "${MediaStore.Audio.Media.TITLE} LIKE ? OR ${MediaStore.Audio.Media.ARTIST} LIKE ? OR " +
            "${MediaStore.Audio.Media.ALBUM} LIKE ?))"
        val items = queryTracks(selection, arrayOf(like, like, like), limit)
        return ProviderSearchResult(tracks = items)
    }

    override suspend fun trending(limit: Int): List<Track> {
        if (!hasAccess()) return emptyList()
        return queryTracks(
            selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0",
            args = null,
            limit = limit,
            sort = "${MediaStore.Audio.Media.DATE_ADDED} DESC",
        )
    }

    override suspend fun latestTracks(limit: Int): List<Track> = trending(limit)

    override suspend fun newReleaseAlbums(limit: Int): List<Album> {
        if (!hasAccess()) return emptyList()
        val tracks = queryTracks(
            selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0",
            args = null,
            limit = 120,
            sort = "${MediaStore.Audio.Media.DATE_ADDED} DESC",
        )
        return tracks.mapNotNull { track ->
            val albumId = track.albumId ?: return@mapNotNull null
            Album(
                providerId = id,
                id = albumId,
                title = track.album.ifBlank { "Unknown album" },
                artist = track.artist.ifBlank { "Unknown artist" },
                artworkUrl = track.artworkUrl,
            )
        }.distinctBy { it.id }.take(limit)
    }

    override suspend fun popularArtists(limit: Int): List<Artist> {
        if (!hasAccess()) return emptyList()
        val projection = arrayOf(
            MediaStore.Audio.Artists._ID,
            MediaStore.Audio.Artists.ARTIST,
            MediaStore.Audio.Artists.NUMBER_OF_TRACKS,
        )
        return runCatching {
            resolver.query(
                MediaStore.Audio.Artists.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Audio.Artists.NUMBER_OF_TRACKS} DESC",
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists.ARTIST)
                val countCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_TRACKS)
                buildList {
                    while (cursor.moveToNext() && size < limit) {
                        val artistName = cleanText(cursor.getString(nameCol)) ?: continue
                        add(
                            Artist(
                                providerId = id,
                                id = cursor.getLong(idCol).toString(),
                                name = artistName,
                                trackCount = cursor.getInt(countCol),
                            )
                        )
                    }
                }
            } ?: emptyList()
        }.getOrDefault(emptyList())
    }

    override suspend fun albumTracks(albumId: String): List<Track> {
        if (!hasAccess()) return emptyList()
        return queryTracks(
            selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.ALBUM_ID} = ?",
            args = arrayOf(albumId),
            limit = 200,
            sort = "${MediaStore.Audio.Media.TRACK} ASC",
        )
    }

    private fun queryTracks(
        selection: String?,
        args: Array<String>?,
        limit: Int,
        sort: String = MediaStore.Audio.Media.DEFAULT_SORT_ORDER,
    ): List<Track> = runCatching {
        val items = mutableListOf<Track>()
        resolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            trackProjection,
            selection,
            args,
            sort,
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (cursor.moveToNext() && items.size < limit) {
                val trackId = cursor.getLong(idCol)
                val albumId = cursor.getLong(albumIdCol)
                val title = cleanText(cursor.getString(titleCol)) ?: "Unknown track"
                val artist = cleanText(cursor.getString(artistCol)) ?: "Unknown artist"
                items += Track(
                    providerId = id,
                    id = trackId.toString(),
                    title = title,
                    artist = artist,
                    album = cleanText(cursor.getString(albumCol)).orEmpty(),
                    albumId = albumId.toString(),
                    artworkUrl = albumArtUri(albumId).toString(),
                    streamUrl = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        trackId,
                    ).toString(),
                    durationMs = cursor.getLong(durationCol),
                )
            }
        }
        items
    }.getOrDefault(emptyList())

    private fun albumArtUri(albumId: Long): Uri =
        ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId)
}

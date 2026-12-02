package com.novamusic.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Database(
    entities = [
        TrackEntity::class,
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        HistoryEntity::class,
        DownloadEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistTrackDao(): PlaylistTrackDao
    abstract fun historyDao(): HistoryDao
    abstract fun downloadDao(): DownloadDao
}

@Singleton
class DatabaseProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val database: NovaDatabase by lazy {
        Room.databaseBuilder(context, NovaDatabase::class.java, "nova-music.db")
            .fallbackToDestructiveMigration()
            .build()
    }
}

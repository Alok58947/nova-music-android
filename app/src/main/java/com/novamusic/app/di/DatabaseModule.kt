package com.novamusic.app.di

import com.novamusic.app.data.db.DatabaseProvider
import com.novamusic.app.data.db.DownloadDao
import com.novamusic.app.data.db.FavoriteDao
import com.novamusic.app.data.db.HistoryDao
import com.novamusic.app.data.db.NovaDatabase
import com.novamusic.app.data.db.PlaylistDao
import com.novamusic.app.data.db.PlaylistTrackDao
import com.novamusic.app.data.db.TrackDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(provider: DatabaseProvider): NovaDatabase = provider.database

    @Provides fun trackDao(db: NovaDatabase): TrackDao = db.trackDao()
    @Provides fun favoriteDao(db: NovaDatabase): FavoriteDao = db.favoriteDao()
    @Provides fun playlistDao(db: NovaDatabase): PlaylistDao = db.playlistDao()
    @Provides fun playlistTrackDao(db: NovaDatabase): PlaylistTrackDao = db.playlistTrackDao()
    @Provides fun historyDao(db: NovaDatabase): HistoryDao = db.historyDao()
    @Provides fun downloadDao(db: NovaDatabase): DownloadDao = db.downloadDao()
}

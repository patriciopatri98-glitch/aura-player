package com.auraplayer.di

import android.content.Context
import androidx.room.Room
import com.auraplayer.data.local.database.AuraPlayerDatabase
import com.auraplayer.data.local.dao.*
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
    fun provideDatabase(@ApplicationContext context: Context): AuraPlayerDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AuraPlayerDatabase::class.java,
            "aura_player.db"
        )
            .fallbackToDestructiveMigration() // For dev; replace with migrations in prod
            .build()
    }

    @Provides
    @Singleton
    fun provideMusicTrackDao(db: AuraPlayerDatabase): MusicTrackDao = db.musicTrackDao()

    @Provides
    @Singleton
    fun provideAlbumDao(db: AuraPlayerDatabase): AlbumDao = db.albumDao()

    @Provides
    @Singleton
    fun provideArtistDao(db: AuraPlayerDatabase): ArtistDao = db.artistDao()

    @Provides
    @Singleton
    fun providePlaylistDao(db: AuraPlayerDatabase): PlaylistDao = db.playlistDao()

    @Provides
    @Singleton
    fun providePlaylistTrackDao(db: AuraPlayerDatabase): PlaylistTrackDao = db.playlistTrackDao()

    @Provides
    @Singleton
    fun providePodcastShowDao(db: AuraPlayerDatabase): PodcastShowDao = db.podcastShowDao()

    @Provides
    @Singleton
    fun providePodcastEpisodeDao(db: AuraPlayerDatabase): PodcastEpisodeDao = db.podcastEpisodeDao()

    @Provides
    @Singleton
    fun provideDownloadTaskDao(db: AuraPlayerDatabase): DownloadTaskDao = db.downloadTaskDao()

    @Provides
    @Singleton
    fun provideQueueDao(db: AuraPlayerDatabase): QueueDao = db.queueDao()

    @Provides
    @Singleton
    fun provideQueueItemDao(db: AuraPlayerDatabase): QueueItemDao = db.queueItemDao()

    @Provides
    @Singleton
    fun providePlaybackStateDao(db: AuraPlayerDatabase): PlaybackStateDao = db.playbackStateDao()

    @Provides
    @Singleton
    fun provideLibraryScanDao(db: AuraPlayerDatabase): LibraryScanDao = db.libraryScanDao()
}
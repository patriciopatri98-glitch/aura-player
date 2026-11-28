package com.auraplayer.di

import com.auraplayer.data.repository.*
import com.auraplayer.domain.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideMusicRepository(impl: MusicRepositoryImpl): MusicRepository = impl

    @Provides
    @Singleton
    fun providePodcastRepository(impl: PodcastRepositoryImpl): PodcastRepository = impl

    @Provides
    @Singleton
    fun provideDownloadRepository(impl: DownloadRepositoryImpl): DownloadRepository = impl

    @Provides
    @Singleton
    fun providePlaybackRepository(impl: PlaybackRepositoryImpl): PlaybackRepository = impl

    @Provides
    @Singleton
    fun provideSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository = impl
}
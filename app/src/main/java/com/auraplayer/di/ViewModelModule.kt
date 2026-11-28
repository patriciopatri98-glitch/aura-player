package com.auraplayer.di

import com.auraplayer.presentation.ui.screen.home.HomeViewModel
import com.auraplayer.presentation.ui.screen.library.LibraryViewModel
import com.auraplayer.presentation.ui.screen.search.SearchViewModel
import com.auraplayer.presentation.ui.screen.downloads.DownloadsViewModel
import com.auraplayer.presentation.ui.screen.settings.SettingsViewModel
import com.auraplayer.presentation.ui.screen.podcasts.PodcastsViewModel
import com.auraplayer.presentation.ui.main.MainViewModel
import com.auraplayer.presentation.ui.splash.SplashViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ViewModelModule {

    @Provides
    @Singleton
    fun provideHomeViewModel(vm: HomeViewModel): HomeViewModel = vm

    @Provides
    @Singleton
    fun provideLibraryViewModel(vm: LibraryViewModel): LibraryViewModel = vm

    @Provides
    @Singleton
    fun provideSearchViewModel(vm: SearchViewModel): SearchViewModel = vm

    @Provides
    @Singleton
    fun provideDownloadsViewModel(vm: DownloadsViewModel): DownloadsViewModel = vm

    @Provides
    @Singleton
    fun provideSettingsViewModel(vm: SettingsViewModel): SettingsViewModel = vm

    @Provides
    @Singleton
    fun providePodcastsViewModel(vm: PodcastsViewModel): PodcastsViewModel = vm

    @Provides
    @Singleton
    fun provideMainViewModel(vm: MainViewModel): MainViewModel = vm

    @Provides
    @Singleton
    fun provideSplashViewModel(vm: SplashViewModel): SplashViewModel = vm
}
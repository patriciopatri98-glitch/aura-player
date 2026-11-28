package com.auraplayer.di

import com.auraplayer.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides @Singleton fun provideRequestPermissionsUseCase(uc: RequestPermissionsUseCase) = uc
    @Provides @Singleton fun provideGetAllTracksUseCase(uc: GetAllTracksUseCase) = uc
    @Provides @Singleton fun provideGetFavoriteTracksUseCase(uc: GetFavoriteTracksUseCase) = uc
    @Provides @Singleton fun provideGetRecentlyPlayedUseCase(uc: GetRecentlyPlayedUseCase) = uc
    @Provides @Singleton fun provideSearchMusicUseCase(uc: SearchMusicUseCase) = uc
    @Provides @Singleton fun provideSearchPodcastsUseCase(uc: SearchPodcastsUseCase) = uc
    @Provides @Singleton fun provideGetAllArtistsUseCase(uc: GetAllArtistsUseCase) = uc
    @Provides @Singleton fun provideGetAllAlbumsUseCase(uc: GetAllAlbumsUseCase) = uc
    @Provides @Singleton fun provideGetAllPlaylistsUseCase(uc: GetAllPlaylistsUseCase) = uc
    @Provides @Singleton fun provideToggleFavoriteUseCase(uc: ToggleFavoriteUseCase) = uc
    @Provides @Singleton fun provideIncrementPlayCountUseCase(uc: IncrementPlayCountUseCase) = uc
    @Provides @Singleton fun provideGetAllArtistsUseCase(uc: GetAllArtistsUseCase) = uc
    @Provides @Singleton fun provideGetArtistTracksUseCase(uc: GetArtistTracksUseCase) = uc
    @Provides @Singleton fun provideGetAllAlbumsUseCase(uc: GetAllAlbumsUseCase) = uc
    @Provides @Singleton fun provideGetAlbumTracksUseCase(uc: GetAlbumTracksUseCase) = uc
    @Provides @Singleton fun provideGetAllPlaylistsUseCase(uc: GetAllPlaylistsUseCase) = uc
    @Provides @Singleton fun provideCreatePlaylistUseCase(uc: CreatePlaylistUseCase) = uc
    @Provides @Singleton fun provideAddTracksToPlaylistUseCase(uc: AddTracksToPlaylistUseCase) = uc
    @Provides @Singleton fun provideScanMediaLibraryUseCase(uc: ScanMediaLibraryUseCase) = uc
    @Provides @Singleton fun provideGetAllGenresUseCase(uc: GetAllGenresUseCase) = uc

    @Provides @Singleton fun provideGetSubscribedPodcastsUseCase(uc: GetSubscribedPodcastsUseCase) = uc
    @Provides @Singleton fun provideSearchPodcastsUseCase(uc: SearchPodcastsUseCase) = uc
    @Provides @Singleton fun provideSubscribeToPodcastUseCase(uc: SubscribeToPodcastUseCase) = uc
    @Provides @Singleton fun provideUnsubscribeFromPodcastUseCase(uc: UnsubscribeFromPodcastUseCase) = uc
    @Provides @Singleton fun provideGetPodcastEpisodesUseCase(uc: GetPodcastEpisodesUseCase) = uc
    @Provides @Singleton fun provideRefreshPodcastUseCase(uc: RefreshPodcastUseCase) = uc
    @Provides @Singleton fun provideUpdatePodcastSettingsUseCase(uc: UpdatePodcastSettingsUseCase) = uc

    @Provides @Singleton fun provideGetAllDownloadsUseCase(uc: GetAllDownloadsUseCase) = uc
    @Provides @Singleton fun provideGetActiveDownloadsUseCase(uc: GetActiveDownloadsUseCase) = uc
    @Provides @Singleton fun provideDownloadMusicTrackUseCase(uc: DownloadMusicTrackUseCase) = uc
    @Provides @Singleton fun provideDownloadPodcastEpisodeUseCase(uc: DownloadPodcastEpisodeUseCase) = uc
    @Provides @Singleton fun providePauseDownloadUseCase(uc: PauseDownloadUseCase) = uc
    @Provides @Singleton fun provideResumeDownloadUseCase(uc: ResumeDownloadUseCase) = uc
    @Provides @Singleton fun provideCancelDownloadUseCase(uc: CancelDownloadUseCase) = uc
    @Provides @Singleton fun provideGetStorageUsageUseCase(uc: GetStorageUsageUseCase) = uc

    @Provides @Singleton fun provideGetPlaybackStateUseCase(uc: GetPlaybackStateUseCase) = uc
    @Provides @Singleton fun provideGetCurrentQueueUseCase(uc: GetCurrentQueueUseCase) = uc
    @Provides @Singleton fun provideSetPlaybackQueueUseCase(uc: SetPlaybackQueueUseCase) = uc
    @Provides @Singleton fun provideAddToQueueUseCase(uc: AddToQueueUseCase) = uc
    @Provides @Singleton fun provideRemoveFromQueueUseCase(uc: RemoveFromQueueUseCase) = uc
    @Provides @Singleton fun provideSetPlaybackSpeedUseCase(uc: SetPlaybackSpeedUseCase) = uc
    @Provides @Singleton fun provideSetRepeatModeUseCase(uc: SetRepeatModeUseCase) = uc
    @Provides @Singleton fun provideSetShuffleUseCase(uc: SetShuffleUseCase) = uc
    @Provides @Singleton fun provideSetSleepTimerUseCase(uc: SetSleepTimerUseCase) = uc

    @Provides @Singleton fun provideGetSettingsUseCase(uc: GetSettingsUseCase) = uc
    @Provides @Singleton fun provideUpdateSettingsUseCase(uc: UpdateSettingsUseCase) = uc
    @Provides @Singleton fun provideResetSettingsUseCase(uc: ResetSettingsUseCase) = uc
}
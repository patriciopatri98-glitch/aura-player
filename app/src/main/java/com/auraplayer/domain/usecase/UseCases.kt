package com.auraplayer.domain.usecase

import com.auraplayer.domain.repository.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

// =============================================================================
// Permission Use Cases
// =============================================================================
@Singleton
class RequestPermissionsUseCase @Inject constructor() {
    operator fun invoke() {
        // TODO: Implement permission requesting via ActivityResultContracts
        // This will be called from MainViewModel
    }
}

// =============================================================================
// Music Use Cases
// =============================================================================
@Singleton
class GetAllTracksUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(): Flow<List<MusicTrack>> = musicRepo.getAllTracks()
}

@Singleton
class GetFavoriteTracksUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(): Flow<List<MusicTrack>> = musicRepo.getFavorites()
}

@Singleton
class GetRecentlyPlayedUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(limit: Int = 20): Flow<List<MusicTrack>> = musicRepo.getRecentlyPlayed(limit)
}

@Singleton
class SearchMusicUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(query: String): Flow<List<MusicTrack>> = musicRepo.searchTracks(query)
}

@Singleton
class ToggleFavoriteUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(trackId: Long) = musicRepo.toggleFavorite(trackId)
}

@Singleton
class IncrementPlayCountUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(trackId: Long) = musicRepo.incrementPlayCount(trackId)
}

@Singleton
class GetAllArtistsUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(): Flow<List<Artist>> = musicRepo.getAllArtists()
}

@Singleton
class GetArtistTracksUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(artistId: Long): Flow<List<MusicTrack>> = musicRepo.getTracksByArtist(artistId)
}

@Singleton
class GetAllAlbumsUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(): Flow<List<Album>> = musicRepo.getAllAlbums()
}

@Singleton
class GetAlbumTracksUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(albumId: Long): Flow<List<MusicTrack>> = musicRepo.getTracksByAlbum(albumId)
}

@Singleton
class GetAllPlaylistsUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(): Flow<List<Playlist>> = musicRepo.getAllPlaylists()
}

@Singleton
class CreatePlaylistUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(name: String, trackIds: List<Long>) = musicRepo.createPlaylist(name, trackIds)
}

@Singleton
class AddTracksToPlaylistUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(playlistId: Long, trackIds: List<Long>) = musicRepo.addTracksToPlaylist(playlistId, trackIds)
}

@Singleton
class ScanMediaLibraryUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(paths: List<String>) = musicRepo.scanMediaFolders(paths)
}

@Singleton
class GetAllGenresUseCase @Inject constructor(
    private val musicRepo: MusicRepository
) {
    operator fun invoke(): Flow<List<String>> = musicRepo.getAllGenres()
}

// =============================================================================
// Podcast Use Cases
// =============================================================================
@Singleton
class GetSubscribedPodcastsUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(): Flow<List<PodcastShow>> = podcastRepo.getSubscribedShows()
}

@Singleton
class SearchPodcastsUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(query: String): Flow<List<PodcastShow>> = podcastRepo.searchShows(query)
}

@Singleton
class SubscribeToPodcastUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(feedUrl: String) = podcastRepo.subscribe(feedUrl)
}

@Singleton
class UnsubscribeFromPodcastUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(showId: Long) = podcastRepo.unsubscribe(showId)
}

@Singleton
class GetPodcastEpisodesUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(showId: Long, filter: EpisodeFilter): Flow<List<PodcastEpisode>> =
        podcastRepo.getEpisodes(showId, filter)
}

@Singleton
class RefreshPodcastUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(showId: Long) = podcastRepo.refreshShow(showId)
}

@Singleton
class UpdatePodcastSettingsUseCase @Inject constructor(
    private val podcastRepo: PodcastRepository
) {
    operator fun invoke(showId: Long, settings: ShowSettings) = podcastRepo.updateShowSettings(showId, settings)
}

// =============================================================================
// Download Use Cases
// =============================================================================
@Singleton
class GetAllDownloadsUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(): Flow<List<DownloadTask>> = downloadRepo.getAllDownloads()
}

@Singleton
class GetActiveDownloadsUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(): Flow<List<DownloadTask>> = downloadRepo.getActiveDownloads()
}

@Singleton
class DownloadMusicTrackUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(trackId: Long, quality: String) = downloadRepo.enqueueMusicDownload(trackId, quality)
}

@Singleton
class DownloadPodcastEpisodeUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(episodeId: Long, quality: String) = downloadRepo.enqueuePodcastDownload(episodeId, quality)
}

@Singleton
class PauseDownloadUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(taskId: Long) = downloadRepo.pauseDownload(taskId)
}

@Singleton
class ResumeDownloadUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(taskId: Long) = downloadRepo.resumeDownload(taskId)
}

@Singleton
class CancelDownloadUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(taskId: Long) = downloadRepo.cancelDownload(taskId)
}

@Singleton
class GetStorageUsageUseCase @Inject constructor(
    private val downloadRepo: DownloadRepository
) {
    operator fun invoke(): Flow<StorageUsage> = downloadRepo.getStorageUsage()
}

// =============================================================================
// Playback Use Cases
// =============================================================================
@Singleton
class GetPlaybackStateUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(): Flow<PlaybackState> = playbackRepo.getPlaybackState()
}

@Singleton
class GetCurrentQueueUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke() = playbackRepo.getCurrentQueue()
}

@Singleton
class SetPlaybackQueueUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(queue: PlaybackQueue) = playbackRepo.setQueue(queue)
}

@Singleton
class AddToQueueUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(items: List<QueueItem>, at: Int?) = playbackRepo.addToQueue(items, at)
}

@Singleton
class RemoveFromQueueUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(position: Int) = playbackRepo.removeFromQueue(position)
}

@Singleton
class SetPlaybackSpeedUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(speed: Float) = playbackRepo.setPlaybackSpeed(speed)
}

@Singleton
class SetRepeatModeUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(mode: RepeatMode) = playbackRepo.setRepeatMode(mode)
}

@Singleton
class SetShuffleUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(enabled: Boolean) = playbackRepo.setShuffle(enabled)
}

@Singleton
class SetSleepTimerUseCase @Inject constructor(
    private val playbackRepo: PlaybackRepository
) {
    operator fun invoke(endTimeMs: Long?) = playbackRepo.setSleepTimer(endTimeMs)
}

// =============================================================================
// Settings Use Cases
// =============================================================================
@Singleton
class GetSettingsUseCase @Inject constructor(
    private val settingsRepo: SettingsRepository
) {
    operator fun invoke(): Flow<UserSettings> = settingsRepo.getSettings()
}

@Singleton
class UpdateSettingsUseCase @Inject constructor(
    private val settingsRepo: SettingsRepository
) {
    operator fun invoke(block: UserSettings.() -> Unit) = settingsRepo.updateSettings(block)
}

@Singleton
class ResetSettingsUseCase @Inject constructor(
    private val settingsRepo: SettingsRepository
) {
    operator fun invoke() = settingsRepo.resetToDefaults()
}
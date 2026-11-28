package com.auraplayer.domain.repository

import com.auraplayer.data.local.entity.*
import kotlinx.coroutines.flow.Flow

// Domain enums
enum class RepeatMode {
    OFF, ONE, ALL
}

// =============================================================================
// Music Repository
// =============================================================================
interface MusicRepository {
    // Tracks
    fun getAllTracks(): Flow<List<MusicTrack>>
    suspend fun getTrack(id: Long): MusicTrack?
    fun getTracksByArtist(artistId: Long): Flow<List<MusicTrack>>
    fun getTracksByAlbum(albumId: Long): Flow<List<MusicTrack>>
    fun getFavorites(): Flow<List<MusicTrack>>
    fun getRecentlyPlayed(limit: Int): Flow<List<MusicTrack>>
    fun searchTracks(query: String): Flow<List<MusicTrack>>
    fun getTracksByGenre(genre: String): Flow<List<MusicTrack>>
    fun getAllGenres(): Flow<List<String>>
    suspend fun insertTracks(tracks: List<MusicTrack>)
    suspend fun updateTrack(track: MusicTrack)
    suspend fun incrementPlayCount(id: Long)
    suspend fun toggleFavorite(id: Long)
    suspend fun setRating(id: Long, rating: Int?)
    suspend fun count(): Int

    // Artists
    fun getAllArtists(): Flow<List<Artist>>
    suspend fun getArtist(id: Long): Artist?
    fun searchArtists(query: String): Flow<List<Artist>>
    suspend fun insertArtists(artists: List<Artist>)
    suspend fun updateArtist(artist: Artist)

    // Albums
    fun getAllAlbums(): Flow<List<Album>>
    fun getAlbumsByArtist(artistId: Long): Flow<List<Album>>
    suspend fun getAlbum(id: Long): Album?
    fun searchAlbums(query: String): Flow<List<Album>>
    suspend fun insertAlbums(albums: List<Album>)
    suspend fun updateAlbum(album: Album)
    suspend fun updateAlbumStats(id: Long, trackCount: Int, durationMs: Long)

    // Playlists
    fun getAllPlaylists(): Flow<List<Playlist>>
    fun getUserPlaylists(): Flow<List<Playlist>>
    fun getSmartPlaylists(): Flow<List<Playlist>>
    suspend fun getPlaylist(id: Long): Playlist?
    suspend fun createPlaylist(name: String, trackIds: List<Long>): Long
    suspend fun createSmartPlaylist(name: String, criteria: String): Long
    suspend fun updatePlaylist(playlist: Playlist)
    suspend fun deletePlaylist(id: Long)
    fun getPlaylistTracks(playlistId: Long): Flow<List<MusicTrack>>
    suspend fun addTracksToPlaylist(playlistId: Long, trackIds: List<Long>)
    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long)
    suspend fun reorderPlaylistTracks(playlistId: Long, from: Int, to: Int)

    // Scanning
    suspend fun scanMediaFolders(paths: List<String>): ScanResult
    fun getLastScan(): Flow<LibraryScan?>
}

// =============================================================================
// Podcast Repository
// =============================================================================
interface PodcastRepository {
    // Shows
    fun getSubscribedShows(): Flow<List<PodcastShow>>
    fun getAllShows(): Flow<List<PodcastShow>>
    fun getAutoDownloadShows(): Flow<List<PodcastShow>>
    suspend fun getShow(id: Long): PodcastShow?
    suspend fun getShowByFeedUrl(url: String): PodcastShow?
    fun searchShows(query: String): Flow<List<PodcastShow>>
    suspend fun subscribe(feedUrl: String): Result<PodcastShow>
    suspend fun unsubscribe(showId: Long)
    suspend fun refreshShow(showId: Long): RefreshResult
    suspend fun refreshAllSubscribed(): List<RefreshResult>
    suspend fun updateShowSettings(showId: Long, settings: ShowSettings)
    suspend fun importOpml(opmlContent: String): Int
    suspend fun exportOpml(): String

    // Episodes
    fun getEpisodes(showId: Long, filter: EpisodeFilter): Flow<List<PodcastEpisode>>
    suspend fun getEpisode(id: Long): PodcastEpisode?
    fun getAllDownloadedEpisodes(): Flow<List<PodcastEpisode>>
    suspend fun markPlayed(episodeId: Long, position: Long)
    suspend fun updatePlaybackPosition(episodeId: Long, position: Long)
    suspend fun toggleDownload(episodeId: Long, quality: String)
    suspend fun setDownloadPriority(episodeId: Long, priority: Int)
}

// =============================================================================
// Download Repository
// =============================================================================
interface DownloadRepository {
    fun getAllDownloads(): Flow<List<DownloadTask>>
    fun getActiveDownloads(): Flow<List<DownloadTask>>
    fun getDownloadsByType(type: String): Flow<List<DownloadTask>>
    suspend fun enqueueMusicDownload(trackId: Long, quality: String): DownloadTask
    suspend fun enqueuePodcastDownload(episodeId: Long, quality: String): DownloadTask
    suspend fun pauseDownload(taskId: Long)
    suspend fun resumeDownload(taskId: Long)
    suspend fun cancelDownload(taskId: Long)
    suspend fun retryDownload(taskId: Long)
    suspend fun updateProgress(taskId: Long, downloaded: Long, total: Long)
    suspend fun completeDownload(taskId: Long, filePath: String)
    suspend fun failDownload(taskId: Long, error: String)
    suspend fun cleanupCompleted(olderThanDays: Int)
    fun getStorageUsage(): Flow<StorageUsage>
    suspend fun getActiveCount(): Int
    suspend fun getBySourceSync(type: String, id: Long): DownloadTask?
}

// =============================================================================
// Playback Repository
// =============================================================================
interface PlaybackRepository {
    // Queue
    suspend fun getCurrentQueue(): PlaybackQueue?
    suspend fun setQueue(queue: PlaybackQueue)
    suspend fun addToQueue(items: List<QueueItem>, at: Int?)
    suspend fun removeFromQueue(position: Int)
    suspend fun reorderQueue(from: Int, to: Int)
    suspend fun clearQueue(keepCurrent: Boolean)

    // State
    fun getPlaybackState(): Flow<PlaybackState>
    suspend fun updatePlaybackState(state: PlaybackState)
    suspend fun setCurrentIndex(index: Int)
    suspend fun setRepeatMode(mode: RepeatMode)
    suspend fun setShuffle(enabled: Boolean)
    suspend fun setPlaybackSpeed(speed: Float)
    suspend fun setSleepTimer(endTimeMs: Long?)
}

// =============================================================================
// Settings Repository
// =============================================================================
interface SettingsRepository {
    fun getSettings(): Flow<UserSettings>
    suspend fun getSettingsSync(): UserSettings?
    suspend fun updateSettings(block: UserSettings.() -> Unit)
    suspend fun resetToDefaults()

    // Individual settings
    suspend fun setTheme(theme: String)
    suspend fun setAccentColor(color: Int)
    suspend fun setFontScale(scale: Float)
    suspend fun setCompactMode(enabled: Boolean)
    suspend fun setNowPlayingStyle(style: String)
    suspend fun setCrossfadeMs(ms: Int)
    suspend fun setGaplessEnabled(enabled: Boolean)
    suspend fun setEqualizer(enabled: Boolean, preset: String, bands: String?)
    suspend fun setVolumeNormalization(enabled: Boolean)
    suspend fun setDownloadQualityMusic(quality: String)
    suspend fun setDownloadQualityPodcast(quality: String)
    suspend fun setWifiOnlyDownloads(enabled: Boolean)
    suspend fun setMaxStoragePercent(percent: Int)
    suspend fun setAutoDeletePlayed(enabled: Boolean)
    suspend fun setDownloadOnCharge(enabled: Boolean)
    suspend fun setPodcastAutoDownload(enabled: Boolean)
    suspend fun setPodcastSkipSilence(enabled: Boolean)
    suspend fun setPodcastSpeedDefault(speed: Float)
    suspend fun setTranscriptLanguage(language: String?)
    suspend fun setMediaFolderPaths(paths: List<String>)
}

// =============================================================================
// Domain Models for Repository Results
// =============================================================================
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
}

data class ScanResult(
    val tracksFound: Int,
    val albumsFound: Int,
    val artistsFound: Int,
    val errors: List<String>
)

data class RefreshResult(
    val showId: Long,
    val newEpisodes: Int,
    val updatedEpisodes: Int,
    val error: String?
)

data class ShowSettings(
    val autoDownload: Boolean,
    val keepUnplayed: Boolean,
    val keepLastN: Int?,
    val skipSilence: Boolean,
    val playbackSpeed: Float
)

enum class EpisodeFilter {
    ALL, DOWNLOADED, UNPLAYED, NEW
}

data class StorageUsage(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val musicBytes: Long,
    val podcastBytes: Long,
    val cacheBytes: Long
)
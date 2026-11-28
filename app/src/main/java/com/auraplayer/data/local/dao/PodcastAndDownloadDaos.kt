package com.auraplayer.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// =============================================================================
// Podcast Show DAO
// =============================================================================
@Dao
interface PodcastShowDao {
    @Query("SELECT * FROM podcast_shows WHERE id = :id")
    suspend fun getById(id: Long): PodcastShow?

    @Query("SELECT * FROM podcast_shows WHERE id = :id")
    suspend fun getByIdSync(id: Long): PodcastShow?

    @Query("SELECT * FROM podcast_shows WHERE feed_url = :url")
    suspend fun getByFeedUrl(url: String): PodcastShow?

    @Query("SELECT * FROM podcast_shows WHERE feed_url = :url")
    suspend fun getByFeedUrlSync(url: String): PodcastShow?

    @Query("SELECT * FROM podcast_shows WHERE is_subscribed = 1 ORDER BY title COLLATE NOCASE")
    fun getSubscribed(): Flow<List<PodcastShow>>

    @Query("SELECT * FROM podcast_shows WHERE is_subscribed = 1 ORDER BY title COLLATE NOCASE")
    suspend fun getSubscribedSync(): List<PodcastShow>

    @Query("SELECT * FROM podcast_shows ORDER BY title COLLATE NOCASE")
    fun getAll(): Flow<List<PodcastShow>>

    @Query("SELECT * FROM podcast_shows WHERE auto_download = 1 AND is_subscribed = 1")
    fun getAutoDownloadShows(): Flow<List<PodcastShow>>

    @Query("SELECT * FROM podcast_shows WHERE auto_download = 1 AND is_subscribed = 1")
    suspend fun getAutoDownloadShowsSync(): List<PodcastShow>

    @Query("SELECT * FROM podcast_shows WHERE title LIKE :query OR author LIKE :query ORDER BY title COLLATE NOCASE")
    fun search(query: String): Flow<List<PodcastShow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(show: PodcastShow): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(shows: List<PodcastShow>)

    @Update
    suspend fun update(show: PodcastShow)

    @Query("DELETE FROM podcast_shows WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE podcast_shows SET episode_count = :count, last_refreshed = :now, updated_at = :now WHERE id = :id")
    suspend fun updateEpisodeCount(id: Long, count: Int, now: Long)

    @Query("UPDATE podcast_shows SET is_subscribed = :subscribed, updated_at = :now WHERE id = :id")
    suspend fun setSubscribed(id: Long, subscribed: Boolean, now: Long)

    @Query("UPDATE podcast_shows SET auto_download = :enabled, updated_at = :now WHERE id = :id")
    suspend fun setAutoDownload(id: Long, enabled: Boolean, now: Long)

    @Query("UPDATE podcast_shows SET keep_unplayed = :keep, keep_last_n = :n, updated_at = :now WHERE id = :id")
    suspend fun setRetentionPolicy(id: Long, keep: Boolean, n: Int?, now: Long)

    @Query("UPDATE podcast_shows SET skip_silence = :skip, playback_speed = :speed, updated_at = :now WHERE id = :id")
    suspend fun setPlaybackSettings(id: Long, skip: Boolean, speed: Float, now: Long)

    // FTS Search
    @RawQuery(observedEntities = [PodcastShow::class])
    fun searchFts(query: String): Flow<List<PodcastShow>> =
        "SELECT s.* FROM podcast_shows s JOIN shows_fts f ON s.id = f.rowid WHERE shows_fts MATCH :query ORDER BY rank"
}

// =============================================================================
// Podcast Episode DAO
// =============================================================================
@Dao
interface PodcastEpisodeDao {
    @Query("SELECT * FROM podcast_episodes WHERE id = :id")
    suspend fun getById(id: Long): PodcastEpisode?

    @Query("SELECT * FROM podcast_episodes WHERE show_id = :showId AND guid = :guid")
    suspend fun getByGuid(showId: Long, guid: String): PodcastEpisode?

    @Query("SELECT * FROM podcast_episodes WHERE show_id = :showId ORDER BY pub_date DESC")
    fun getByShow(showId: Long): Flow<List<PodcastEpisode>>

    @Query("SELECT * FROM podcast_episodes WHERE show_id = :showId ORDER BY pub_date DESC")
    suspend fun getByShowSync(showId: Long): List<PodcastEpisode>

    @Query("SELECT * FROM podcast_episodes WHERE show_id = :showId AND is_downloaded = 1 ORDER BY pub_date DESC")
    fun getDownloadedByShow(showId: Long): Flow<List<PodcastEpisode>>

    @Query("SELECT * FROM podcast_episodes WHERE show_id = :showId AND is_played = 0 ORDER BY pub_date DESC")
    fun getUnplayedByShow(showId: Long): Flow<List<PodcastEpisode>>

    @Query("SELECT * FROM podcast_episodes WHERE show_id = :showId AND is_played = 0 ORDER BY pub_date DESC")
    suspend fun getUnplayedByShowSync(showId: Long): List<PodcastEpisode>

    @Query("SELECT * FROM podcast_episodes WHERE is_downloaded = 1 ORDER BY date_downloaded DESC")
    fun getAllDownloaded(): Flow<List<PodcastEpisode>>

    @Query("SELECT * FROM podcast_episodes WHERE title LIKE :query OR description LIKE :query ORDER BY pub_date DESC")
    fun search(query: String): Flow<List<PodcastEpisode>>

    @Query("SELECT * FROM podcast_episodes WHERE status = 'new' ORDER BY pub_date DESC LIMIT :limit")
    fun getNewEpisodes(limit: Int): Flow<List<PodcastEpisode>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(episode: PodcastEpisode): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(episodes: List<PodcastEpisode>)

    @Update
    suspend fun update(episode: PodcastEpisode)

    @Update
    suspend fun updateAll(episodes: List<PodcastEpisode>)

    @Query("DELETE FROM podcast_episodes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM podcast_episodes WHERE show_id = :showId")
    suspend fun deleteByShow(showId: Long)

    @Query("UPDATE podcast_episodes SET is_played = 1, playback_position_ms = :pos, updated_at = :now WHERE id = :id")
    suspend fun markPlayed(id: Long, pos: Long, now: Long)

    @Query("UPDATE podcast_episodes SET playback_position_ms = :pos, updated_at = :now WHERE id = :id")
    suspend fun updatePlaybackPosition(id: Long, pos: Long, now: Long)

    @Query("UPDATE podcast_episodes SET is_downloaded = 1, download_path = :path, download_quality = :quality, date_downloaded = :now WHERE id = :id")
    suspend fun markDownloaded(id: Long, path: String, quality: String, now: Long)

    @Query("UPDATE podcast_episodes SET is_downloaded = 0, download_path = NULL, download_quality = NULL, date_downloaded = NULL WHERE id = :id")
    suspend fun markNotDownloaded(id: Long)

    @Query("UPDATE podcast_episodes SET download_priority = :priority WHERE id = :id")
    suspend fun setDownloadPriority(id: Long, priority: Int)

    // FTS Search
    @RawQuery(observedEntities = [PodcastEpisode::class])
    fun searchFts(query: String): Flow<List<PodcastEpisode>> =
        "SELECT e.* FROM podcast_episodes e JOIN episodes_fts f ON e.id = f.rowid WHERE episodes_fts MATCH :query ORDER BY rank"
}

// =============================================================================
// Download Task DAO
// =============================================================================
@Dao
interface DownloadTaskDao {
    @Query("SELECT * FROM download_tasks WHERE id = :id")
    suspend fun getById(id: Long): DownloadTask?

    @Query("SELECT * FROM download_tasks WHERE source_type = :type AND source_id = :id")
    suspend fun getBySource(type: String, id: Long): DownloadTask?

    @Query("SELECT * FROM download_tasks WHERE source_type = :type AND source_id = :id")
    suspend fun getBySourceSync(type: String, id: Long): DownloadTask?

    @Query("SELECT * FROM download_tasks ORDER BY priority DESC, created_at ASC")
    fun getAll(): Flow<List<DownloadTask>>

    @Query("SELECT * FROM download_tasks WHERE status IN ('queued', 'downloading') ORDER BY priority DESC, created_at ASC")
    fun getActive(): Flow<List<DownloadTask>>

    @Query("SELECT * FROM download_tasks WHERE status = 'completed' ORDER BY completed_at DESC")
    fun getCompleted(): Flow<List<DownloadTask>>

    @Query("SELECT * FROM download_tasks WHERE status = 'completed' ORDER BY completed_at DESC")
    suspend fun getCompletedSync(): List<DownloadTask>

    @Query("SELECT * FROM download_tasks WHERE status = 'failed' ORDER BY created_at DESC")
    fun getFailed(): Flow<List<DownloadTask>>

    @Query("SELECT * FROM download_tasks WHERE source_type = :type ORDER BY priority DESC, created_at ASC")
    fun getByType(type: String): Flow<List<DownloadTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: DownloadTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<DownloadTask>)

    @Update
    suspend fun update(task: DownloadTask)

    @Query("DELETE FROM download_tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE download_tasks SET status = :status, downloaded_bytes = :downloaded, total_bytes = :total, updated_at = :now WHERE id = :id")
    suspend fun updateProgress(id: Long, status: String, downloaded: Long, total: Long, now: Long)

    @Query("UPDATE download_tasks SET status = 'completed', completed_at = :now, downloaded_bytes = total_bytes WHERE id = :id")
    suspend fun complete(id: Long, now: Long)

    @Query("UPDATE download_tasks SET status = 'failed', error_message = :error, retry_count = retry_count + 1 WHERE id = :id")
    suspend fun fail(id: Long, error: String)

    @Query("UPDATE download_tasks SET status = 'paused' WHERE id = :id")
    suspend fun pause(id: Long)

    @Query("UPDATE download_tasks SET status = 'queued', started_at = NULL WHERE id = :id")
    suspend fun requeue(id: Long)

    @Query("UPDATE download_tasks SET status = 'cancelled' WHERE id = :id")
    suspend fun cancel(id: Long)

    @Query("DELETE FROM download_tasks WHERE status = 'completed' AND completed_at < :cutoff")
    suspend fun cleanupCompleted(cutoff: Long)

    @Query("SELECT COALESCE(SUM(total_bytes), 0) FROM download_tasks WHERE status IN ('queued', 'downloading', 'completed')")
    suspend fun getTotalDownloadSize(): Long

    @Query("SELECT COALESCE(SUM(total_bytes), 0) FROM download_tasks WHERE status IN ('queued', 'downloading', 'completed')")
    suspend fun getTotalDownloadSizeSync(): Long

    @Query("SELECT COUNT(*) FROM download_tasks WHERE status IN ('queued', 'downloading')")
    suspend fun getActiveCount(): Int
}

// =============================================================================
// Queue DAO
// =============================================================================
@Dao
interface QueueDao {
    @Query("SELECT * FROM playback_queue WHERE id = :id")
    suspend fun getById(id: Long): PlaybackQueue?

    @Query("SELECT * FROM playback_queue ORDER BY created_at DESC LIMIT 1")
    suspend fun getLatest(): PlaybackQueue?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(queue: PlaybackQueue): Long

    @Update
    suspend fun update(queue: PlaybackQueue)

    @Query("DELETE FROM playback_queue WHERE id = :id")
    suspend fun deleteById(id: Long)
}

// =============================================================================
// Queue Item DAO
// =============================================================================
@Dao
interface QueueItemDao {
    @Query("SELECT * FROM queue_items WHERE queue_id = :queueId ORDER BY position")
    fun getByQueue(queueId: Long): Flow<List<QueueItem>>

    @Query("SELECT * FROM queue_items WHERE queue_id = :queueId AND position = :position")
    suspend fun getAtPosition(queueId: Long, position: Int): QueueItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<QueueItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: QueueItem)

    @Query("DELETE FROM queue_items WHERE queue_id = :queueId AND position = :position")
    suspend fun deleteAtPosition(queueId: Long, position: Int)

    @Query("DELETE FROM queue_items WHERE queue_id = :queueId")
    suspend fun clearQueue(queueId: Long)

    @Query("UPDATE queue_items SET position = position + 1 WHERE queue_id = :queueId AND position >= :position")
    suspend fun shiftRight(queueId: Long, position: Int)

    @Query("UPDATE queue_items SET position = position - 1 WHERE queue_id = :queueId AND position > :position")
    suspend fun shiftLeft(queueId: Long, position: Int)

    @Query("UPDATE queue_items SET position = :newPosition WHERE queue_id = :queueId AND position = :oldPosition")
    suspend fun move(queueId: Long, oldPosition: Int, newPosition: Int)
}

// =============================================================================
// Playback State DAO
// =============================================================================
@Dao
interface PlaybackStateDao {
    @Query("SELECT * FROM playback_state WHERE id = 1")
    suspend fun get(): PlaybackState?

    @Query("SELECT * FROM playback_state WHERE id = 1")
    fun observe(): Flow<PlaybackState>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: PlaybackState)

    @Update
    suspend fun update(state: PlaybackState)

    @Query("UPDATE playback_state SET queue_id = :queueId, last_updated = :now WHERE id = 1")
    suspend fun setQueueId(queueId: Long?, now: Long)

    @Query("UPDATE playback_state SET current_index = :index, last_updated = :now WHERE id = 1")
    suspend fun setCurrentIndex(index: Int, now: Long)

    @Query("UPDATE playback_state SET repeat_mode = :mode, last_updated = :now WHERE id = 1")
    suspend fun setRepeatMode(mode: String, now: Long)

    @Query("UPDATE playback_state SET shuffle_enabled = :enabled, last_updated = :now WHERE id = 1")
    suspend fun setShuffle(enabled: Boolean, now: Long)

    @Query("UPDATE playback_state SET playback_speed = :speed, last_updated = :now WHERE id = 1")
    suspend fun setPlaybackSpeed(speed: Float, now: Long)

    @Query("UPDATE playback_state SET sleep_timer_end_ms = :endMs, last_updated = :now WHERE id = 1")
    suspend fun setSleepTimer(endMs: Long?, now: Long)
}

// =============================================================================
// Library Scan DAO
// =============================================================================
@Dao
interface LibraryScanDao {
    @Query("SELECT * FROM library_scans WHERE folder_path = :path")
    suspend fun getByPath(path: String): LibraryScan?

    @Query("SELECT * FROM library_scans ORDER BY last_scanned DESC")
    fun getAll(): Flow<List<LibraryScan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scan: LibraryScan): Long

    @Update
    suspend fun update(scan: LibraryScan)
}
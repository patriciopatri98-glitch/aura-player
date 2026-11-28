package com.auraplayer.data.local.entity

import androidx.room.*

// =============================================================================
// Download Task
// =============================================================================
@Entity(
    tableName = "download_tasks",
    indices = [
        Index("status"),
        Index("sourceType", "sourceId"),
        Index("priority", "createdAt"),
    ]
)
data class DownloadTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "source_type") val sourceType: String, // "music" or "podcast"
    @ColumnInfo(name = "source_id") val sourceId: Long,
    val url: String? = null,
    @ColumnInfo(name = "destination_path") val destinationPath: String,
    @ColumnInfo(name = "total_bytes") val totalBytes: Long = 0,
    @ColumnInfo(name = "downloaded_bytes") val downloadedBytes: Long = 0,
    val status: String = "queued", // queued, downloading, paused, completed, failed, cancelled
    @ColumnInfo(name = "error_message") val errorMessage: String? = null,
    val priority: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "started_at") val startedAt: Long? = null,
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null,
    @ColumnInfo(name = "retry_count") val retryCount: Int = 0
)

// =============================================================================
// Playback Queue
// =============================================================================
@Entity(
    tableName = "playback_queue",
    indices = [Index("sourceType", "sourceId")]
)
data class PlaybackQueue(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // "auto", "playlist_12", "album_45", "search", "radio"
    @ColumnInfo(name = "source_type") val sourceType: String? = null, // "playlist","album","artist","search","radio"
    @ColumnInfo(name = "source_id") val sourceId: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Queue Item
// =============================================================================
@Entity(
    tableName = "queue_items",
    primaryKeys = ["queueId", "position"],
    indices = [Index("queueId", "position")],
    foreignKeys = [
        ForeignKey(
            entity = PlaybackQueue::class,
            parentColumns = ["id"],
            childColumns = ["queueId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class QueueItem(
    @ColumnInfo(name = "queue_id") val queueId: Long,
    val position: Int,
    @ColumnInfo(name = "item_type") val itemType: String, // "music" or "podcast"
    @ColumnInfo(name = "item_id") val itemId: Long,
    @ColumnInfo(name = "added_at") val addedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Playback State (Singleton)
// =============================================================================
@Entity(tableName = "playback_state")
data class PlaybackState(
    @PrimaryKey val id: Int = 1, // Singleton
    @ColumnInfo(name = "queue_id") val queueId: Long? = null,
    @ColumnInfo(name = "current_index") val currentIndex: Int = 0,
    @ColumnInfo(name = "repeat_mode") val repeatMode: String = "all", // off, one, all
    @ColumnInfo(name = "shuffle_enabled") val shuffleEnabled: Boolean = false,
    @ColumnInfo(name = "playback_speed") val playbackSpeed: Float = 1.0f,
    @ColumnInfo(name = "sleep_timer_end_ms") val sleepTimerEndMs: Long? = null,
    @ColumnInfo(name = "last_updated") val lastUpdated: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// User Settings (Singleton)
// =============================================================================
@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1, // Singleton
    // Appearance
    val theme: String = "system", // system, light, dark, amoled
    val accentColor: Int = -1, // -1 = dynamic
    val fontScale: Float = 1.0f,
    val compactMode: Boolean = false,
    val nowPlayingStyle: String = "full", // full, mini
    // Playback
    val crossfadeMs: Int = 0,
    val gaplessEnabled: Boolean = true,
    val equalizerEnabled: Boolean = false,
    val equalizerPreset: String = "flat",
    val equalizerBands: String? = null, // JSON
    val volumeNormalization: Boolean = false,
    // Downloads
    val downloadQualityMusic: String = "original", // original, 320, 256, 128
    val downloadQualityPodcast: String = "original", // original, 128, 64
    val wifiOnlyDownloads: Boolean = true,
    val maxStoragePercent: Int = 80,
    val autoDeletePlayed: Boolean = true,
    val downloadOnCharge: Boolean = false,
    // Podcasts
    val podcastAutoDownload: Boolean = true,
    val podcastSkipSilence: Boolean = false,
    val podcastSpeedDefault: Float = 1.0f,
    val transcriptLanguage: String? = null,
    // Storage
    val mediaFolderPaths: String? = null, // JSON array of SAF URIs
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Library Scan
// =============================================================================
@Entity(
    tableName = "library_scans",
    indices = [Index("folderPath")]
)
data class LibraryScan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "folder_path") val folderPath: String,
    @ColumnInfo(name = "last_scanned") val lastScanned: Long? = null,
    @ColumnInfo(name = "tracks_found") val tracksFound: Int = 0,
    @ColumnInfo(name = "albums_found") val albumsFound: Int = 0,
    @ColumnInfo(name = "artists_found") val artistsFound: Int = 0,
    val status: String = "pending", // pending, scanning, completed, failed
    @ColumnInfo(name = "error_message") val errorMessage: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis() / 1000
)
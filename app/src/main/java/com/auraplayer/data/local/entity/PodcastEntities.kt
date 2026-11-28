package com.auraplayer.data.local.entity

import androidx.room.*

// =============================================================================
// Podcast Show
// =============================================================================
@Entity(
    tableName = "podcast_shows",
    indices = [
        Index(value = ["feedUrl"], unique = true),
        Index("isSubscribed"),
        Index("autoDownload"),
    ]
)
data class PodcastShow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "feed_url") val feedUrl: String,
    val title: String,
    val author: String? = null,
    val description: String? = null,
    val artworkUrl: String? = null,
    val artworkPath: String? = null,
    val categories: String? = null, // JSON array
    val language: String? = null,
    val explicit: Boolean = false,
    val websiteUrl: String? = null,
    val email: String? = null,
    val copyright: String? = null,
    @ColumnInfo(name = "last_refreshed") val lastRefreshed: Long? = null,
    @ColumnInfo(name = "episode_count") val episodeCount: Int = 0,
    @ColumnInfo(name = "is_subscribed") val isSubscribed: Boolean = true,
    @ColumnInfo(name = "auto_download") val autoDownload: Boolean = false,
    @ColumnInfo(name = "keep_unplayed") val keepUnplayed: Boolean = true,
    @ColumnInfo(name = "keep_last_n") val keepLastN: Int? = null,
    @ColumnInfo(name = "skip_silence") val skipSilence: Boolean = false,
    @ColumnInfo(name = "playback_speed") val playbackSpeed: Float = 1.0f,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Podcast Episode
// =============================================================================
@Entity(
    tableName = "podcast_episodes",
    indices = [
        Index("showId"),
        Index("pubDate"),
        Index("isDownloaded"),
        Index("isPlayed"),
        Index("downloadPriority"),
    ],
    foreignKeys = [
        ForeignKey(
            entity = PodcastShow::class,
            parentColumns = ["id"],
            childColumns = ["showId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PodcastEpisode(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "show_id") val showId: Long,
    val guid: String, // globally unique per feed
    val title: String,
    val description: String? = null,
    @ColumnInfo(name = "pub_date") val pubDate: Long? = null,
    @ColumnInfo(name = "duration_ms") val durationMs: Long? = null,
    @ColumnInfo(name = "enclosure_url") val enclosureUrl: String? = null,
    @ColumnInfo(name = "enclosure_type") val enclosureType: String? = null,
    @ColumnInfo(name = "enclosure_size") val enclosureSize: Long? = null,
    val artworkUrl: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val episodeType: String? = null, // full, trailer, bonus
    val chapters: String? = null, // JSON
    @ColumnInfo(name = "transcript_url") val transcriptUrl: String? = null,
    @ColumnInfo(name = "transcript_path") val transcriptPath: String? = null,
    @ColumnInfo(name = "is_played") val isPlayed: Boolean = false,
    @ColumnInfo(name = "playback_position_ms") val playbackPositionMs: Long = 0,
    @ColumnInfo(name = "is_downloaded") val isDownloaded: Boolean = false,
    @ColumnInfo(name = "download_path") val downloadPath: String? = null,
    @ColumnInfo(name = "download_quality") val downloadQuality: String? = null,
    @ColumnInfo(name = "date_downloaded") val dateDownloaded: Long? = null,
    @ColumnInfo(name = "download_priority") val downloadPriority: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis() / 1000
) {
    // Unique constraint on showId + guid
    @Ignore
    companion object {
        const val UNIQUE_SHOW_GUID = "showId, guid"
    }
}
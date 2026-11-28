package com.auraplayer.data.local.database

import android.content.Context
import androidx.room.*
import com.auraplayer.data.local.dao.*
import com.auraplayer.data.local.entity.*

// =============================================================================
// Room Database
// =============================================================================
@Database(
    entities = [
        Artist::class,
        Album::class,
        MusicTrack::class,
        Playlist::class,
        PlaylistTrack::class,
        PodcastShow::class,
        PodcastEpisode::class,
        DownloadTask::class,
        PlaybackQueue::class,
        QueueItem::class,
        PlaybackState::class,
        UserSettings::class,
        LibraryScan::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AuraPlayerDatabase : RoomDatabase() {

    abstract fun musicTrackDao(): MusicTrackDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistTrackDao(): PlaylistTrackDao
    abstract fun podcastShowDao(): PodcastShowDao
    abstract fun podcastEpisodeDao(): PodcastEpisodeDao
    abstract fun downloadTaskDao(): DownloadTaskDao
    abstract fun queueDao(): QueueDao
    abstract fun queueItemDao(): QueueItemDao
    abstract fun playbackStateDao(): PlaybackStateDao
    abstract fun settingsDao(): SettingsDao
    abstract fun libraryScanDao(): LibraryScanDao

    companion object {
        @Volatile
        private var INSTANCE: AuraPlayerDatabase? = null

        fun getInstance(context: Context): AuraPlayerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AuraPlayerDatabase::class.java,
                    "aura_player.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// =============================================================================
// Migrations
// =============================================================================
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Future migrations go here
    }
}

// =============================================================================
// Type Converters
// =============================================================================
class Converters {
    @TypeConverter
    fun fromBoolean(value: Int?): Boolean? = value?.let { it != 0 }

    @TypeConverter
    fun toBoolean(value: Boolean?): Int? = value?.let { if (it) 1 else 0 }

    @TypeConverter
    fun fromRepeatMode(value: String?): RepeatMode? =
        value?.let { RepeatMode.valueOf(it.uppercase()) }

    @TypeConverter
    fun toRepeatMode(value: RepeatMode?): String? = value?.name.lowercase()
}

// RepeatMode enum for domain model
enum class RepeatMode {
    OFF, ONE, ALL
}
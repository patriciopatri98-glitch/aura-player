package com.auraplayer.data.local.entity

import androidx.room.*

// =============================================================================
// Artist
// =============================================================================
@Entity(
    tableName = "artists",
    indices = [Index("name")]
)
data class Artist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val artworkPath: String? = null,
    val albumCount: Int = 0,
    val trackCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis() / 1000,
    val updatedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Album
// =============================================================================
@Entity(
    tableName = "albums",
    indices = [
        Index("artistId"),
        Index("name"),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Artist::class,
            parentColumns = ["id"],
            childColumns = ["artistId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Album(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val artistId: Long,
    val artist: String, // denormalized for display
    val year: Int? = null,
    val genre: String? = null,
    val artworkPath: String? = null,
    val trackCount: Int = 0,
    val durationMs: Long = 0,
    val dateAdded: Long = System.currentTimeMillis() / 1000,
    val createdAt: Long = System.currentTimeMillis() / 1000,
    val updatedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Music Track
// =============================================================================
@Entity(
    tableName = "music_tracks",
    indices = [
        Index("artistId"),
        Index("albumId"),
        Index("title"),
        Index("isFavorite"),
        Index("lastPlayed"),
        Index(value = ["mediaStoreId"], unique = true),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Artist::class,
            parentColumns = ["id"],
            childColumns = ["artistId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Album::class,
            parentColumns = ["id"],
            childColumns = ["albumId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class MusicTrack(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "media_store_id") val mediaStoreId: Long? = null,
    val filePath: String,
    val title: String,
    val artist: String,
    @ColumnInfo(name = "artist_id") val artistId: Long? = null,
    val album: String,
    @ColumnInfo(name = "album_id") val albumId: Long? = null,
    val albumArtist: String? = null,
    val composer: String? = null,
    val genre: String? = null,
    val year: Int? = null,
    @ColumnInfo(name = "track_number") val trackNumber: Int? = null,
    @ColumnInfo(name = "disc_number") val discNumber: Int? = null,
    @ColumnInfo(name = "duration_ms") val durationMs: Long,
    val bitrate: Int? = null,
    @ColumnInfo(name = "sample_rate") val sampleRate: Int? = null,
    val channels: Int? = null,
    @ColumnInfo(name = "file_size") val fileSize: Long,
    @ColumnInfo(name = "date_added") val dateAdded: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "date_modified") val dateModified: Long = System.currentTimeMillis() / 1000,
    val artworkPath: String? = null,
    val lyricsPath: String? = null,
    @ColumnInfo(name = "play_count") val playCount: Int = 0,
    @ColumnInfo(name = "last_played") val lastPlayed: Long? = null,
    val rating: Int? = null,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Playlist
// =============================================================================
@Entity(
    tableName = "playlists",
    indices = [Index("name")]
)
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String? = null,
    val artworkPath: String? = null,
    val isSmart: Boolean = false,
    val smartCriteria: String? = null, // JSON
    val trackCount: Int = 0,
    val durationMs: Long = 0,
    val dateCreated: Long = System.currentTimeMillis() / 1000,
    val dateModified: Long = System.currentTimeMillis() / 1000,
    val createdAt: Long = System.currentTimeMillis() / 1000,
    val updatedAt: Long = System.currentTimeMillis() / 1000
)

// =============================================================================
// Playlist Track (Join Table)
// =============================================================================
@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    indices = [Index("playlistId", "position")],
    foreignKeys = [
        ForeignKey(
            entity = Playlist::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MusicTrack::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlaylistTrack(
    val playlistId: Long,
    val trackId: Long,
    val position: Int,
    val addedAt: Long = System.currentTimeMillis() / 1000
)
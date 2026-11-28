package com.auraplayer.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// =============================================================================
// Artist DAO
// =============================================================================
@Dao
interface ArtistDao {
    @Query("SELECT * FROM artists WHERE id = :id")
    suspend fun getById(id: Long): Artist?

    @Query("SELECT * FROM artists WHERE name = :name")
    suspend fun getByNameSync(name: String): Artist?

    @Query("SELECT * FROM artists ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Artist>>

    @Query("SELECT * FROM artists WHERE name LIKE :query ORDER BY name COLLATE NOCASE")
    fun search(query: String): Flow<List<Artist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(artists: List<Artist>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(artist: Artist): Long

    @Update
    suspend fun update(artist: Artist)

    @Query("DELETE FROM artists WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE artists SET album_count = :count, updated_at = :now WHERE id = :id")
    suspend fun updateAlbumCount(id: Long, count: Int, now: Long)

    @Query("UPDATE artists SET track_count = :count, updated_at = :now WHERE id = :id")
    suspend fun updateTrackCount(id: Long, count: Int, now: Long)

    @Query("UPDATE artists SET album_count = :albumCount, track_count = :trackCount, updated_at = :now WHERE id = :id")
    suspend fun updateStats(id: Long, albumCount: Int, trackCount: Int, now: Long)

    @Query("SELECT COUNT(*) FROM albums WHERE artist_id = :artistId")
    suspend fun countAlbumsByArtist(artistId: Long): Int
}

// =============================================================================
// Album DAO
// =============================================================================
@Dao
interface AlbumDao {
    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getById(id: Long): Album?

    @Query("SELECT * FROM albums WHERE name = :name AND artist_id = :artistId")
    suspend fun getByNameAndArtistSync(name: String, artistId: Long): Album?

    @Query("SELECT * FROM albums ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Album>>

    @Query("SELECT * FROM albums WHERE artist_id = :artistId ORDER BY year DESC, name COLLATE NOCASE")
    fun getByArtist(artistId: Long): Flow<List<Album>>

    @Query("SELECT * FROM albums WHERE name LIKE :query ORDER BY name COLLATE NOCASE")
    fun search(query: String): Flow<List<Album>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(albums: List<Album>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(album: Album): Long

    @Update
    suspend fun update(album: Album)

    @Query("DELETE FROM albums WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE albums SET track_count = :count, duration_ms = :duration, updated_at = :now WHERE id = :id")
    suspend fun updateStats(id: Long, count: Int, duration: Long, now: Long)

    @Query("SELECT COUNT(*) FROM music_tracks WHERE album_id = :albumId")
    suspend fun countTracksByAlbum(albumId: Long): Int
}

// =============================================================================
// Music Track DAO
// =============================================================================
@Dao
interface MusicTrackDao {
    @Query("SELECT * FROM music_tracks WHERE id = :id")
    suspend fun getById(id: Long): MusicTrack?

    @Query("SELECT * FROM music_tracks WHERE media_store_id = :id")
    suspend fun getByMediaStoreId(id: Long): MusicTrack?

    @Query("SELECT * FROM music_tracks WHERE media_store_id = :id")
    suspend fun getByMediaStoreIdSync(id: Long): MusicTrack?

    @Query("SELECT * FROM music_tracks ORDER BY title COLLATE NOCASE")
    fun getAll(): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks WHERE artist_id = :artistId ORDER BY year, album, track_number")
    fun getByArtist(artistId: Long): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks WHERE album_id = :albumId ORDER BY disc_number, track_number")
    fun getByAlbum(albumId: Long): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks WHERE album_id = :albumId ORDER BY disc_number, track_number")
    suspend fun getByAlbumSync(albumId: Long): List<MusicTrack>

    @Query("SELECT * FROM music_tracks WHERE is_favorite = 1 ORDER BY last_played DESC")
    fun getFavorites(): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks WHERE title LIKE :query OR artist LIKE :query OR album LIKE :query ORDER BY play_count DESC")
    fun search(query: String): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks ORDER BY last_played DESC NULLS LAST LIMIT :limit")
    fun getRecentlyPlayed(limit: Int): Flow<List<MusicTrack>>

    @Query("SELECT * FROM music_tracks WHERE genre = :genre ORDER BY artist, album, track_number")
    fun getByGenre(genre: String): Flow<List<MusicTrack>>

    @Query("SELECT DISTINCT genre FROM music_tracks WHERE genre IS NOT NULL ORDER BY genre COLLATE NOCASE")
    fun getAllGenres(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<MusicTrack>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(track: MusicTrack): Long

    @Update
    suspend fun update(track: MusicTrack)

    @Query("DELETE FROM music_tracks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE music_tracks SET play_count = play_count + 1, last_played = :now WHERE id = :id")
    suspend fun incrementPlayCount(id: Long, now: Long)

    @Query("UPDATE music_tracks SET is_favorite = NOT is_favorite, updated_at = :now WHERE id = :id")
    suspend fun toggleFavorite(id: Long, now: Long)

    @Query("UPDATE music_tracks SET rating = :rating, updated_at = :now WHERE id = :id")
    suspend fun setRating(id: Long, rating: Int?, now: Long)

    // FTS Search (requires FTS5 virtual table - defined in database)
    @RawQuery(observedEntities = [MusicTrack::class])
    fun searchFts(query: String): Flow<List<MusicTrack>> =
        "SELECT m.* FROM music_tracks m JOIN tracks_fts f ON m.id = f.rowid WHERE tracks_fts MATCH :query ORDER BY rank"

    // Count
    @Query("SELECT COUNT(*) FROM music_tracks")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM music_tracks WHERE artist_id = :artistId")
    suspend fun countByArtist(artistId: Long): Int

    @Query("SELECT COUNT(*) FROM music_tracks WHERE album_id = :albumId")
    suspend fun countByAlbum(albumId: Long): Int
}

// =============================================================================
// Playlist DAO
// =============================================================================
@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: Long): Playlist?

    @Query("SELECT * FROM playlists ORDER BY date_modified DESC")
    fun getAll(): Flow<List<Playlist>>

    @Query("SELECT * FROM playlists WHERE is_smart = 0 ORDER BY date_modified DESC")
    fun getUserPlaylists(): Flow<List<Playlist>>

    @Query("SELECT * FROM playlists WHERE is_smart = 1 ORDER BY date_modified DESC")
    fun getSmartPlaylists(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: Playlist): Long

    @Update
    suspend fun update(playlist: Playlist)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun createWithTracks(name: String, trackIds: List<Long>): Long {
        val playlistId = insert(Playlist(name = name, dateCreated = System.currentTimeMillis() / 1000))
        if (trackIds.isNotEmpty()) {
            val tracks = trackIds.mapIndexed { index, trackId ->
                PlaylistTrack(playlistId = playlistId, trackId = trackId, position = index)
            }
            playlistTrackDao.insertAll(tracks)
            updateTrackCount(playlistId)
        }
        return playlistId
    }

    // Playlist tracks
    @Query("SELECT t.* FROM music_tracks t JOIN playlist_tracks pt ON t.id = pt.track_id WHERE pt.playlist_id = :playlistId ORDER BY pt.position")
    fun getTracks(playlistId: Long): Flow<List<MusicTrack>>

    @Query("SELECT * FROM playlist_tracks WHERE playlist_id = :playlistId ORDER BY position")
    fun getTrackPositions(playlistId: Long): Flow<List<PlaylistTrack>>

    @Dao
    abstract fun playlistTrackDao(): PlaylistTrackDao

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTracks(tracks: List<PlaylistTrack>)

    @Query("DELETE FROM playlist_tracks WHERE playlist_id = :playlistId AND track_id = :trackId")
    suspend fun removeTrack(playlistId: Long, trackId: Long)

    @Query("UPDATE playlist_tracks SET position = :newPosition WHERE playlist_id = :playlistId AND track_id = :trackId")
    suspend fun moveTrack(playlistId: Long, trackId: Long, newPosition: Int)

    @Query("UPDATE playlists SET track_count = (SELECT COUNT(*) FROM playlist_tracks WHERE playlist_id = playlists.id), duration_ms = (SELECT COALESCE(SUM(t.duration_ms),0) FROM music_tracks t JOIN playlist_tracks pt ON t.id = pt.track_id WHERE pt.playlist_id = playlists.id), date_modified = :now WHERE id = :id")
    suspend fun updateTrackCount(id: Long, now: Long = System.currentTimeMillis() / 1000)
}

// =============================================================================
// Playlist Track DAO
// =============================================================================
@Dao
interface PlaylistTrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<PlaylistTrack>)

    @Query("DELETE FROM playlist_tracks WHERE playlist_id = :playlistId")
    suspend fun clearPlaylist(playlistId: Long)

    @Query("SELECT MAX(position) FROM playlist_tracks WHERE playlist_id = :playlistId")
    suspend fun getMaxPosition(playlistId: Long): Int?

    @Query("UPDATE playlist_tracks SET position = position + 1 WHERE playlist_id = :playlistId AND position >= :position")
    suspend fun shiftPositions(playlistId: Long, position: Int)
}
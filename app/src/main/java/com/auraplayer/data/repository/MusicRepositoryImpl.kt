package com.auraplayer.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import com.auraplayer.data.local.dao.*
import com.auraplayer.data.local.entity.*
import com.auraplayer.domain.model.*
import com.auraplayer.domain.repository.MusicRepository
import com.auraplayer.domain.repository.ScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val trackDao: MusicTrackDao,
    private val artistDao: ArtistDao,
    private val albumDao: AlbumDao,
    private val playlistDao: PlaylistDao,
    private val playlistTrackDao: PlaylistTrackDao,
    private val scanDao: LibraryScanDao,
    private val context: Context
) : MusicRepository {

    // ==================== Tracks ====================
    override fun getAllTracks(): Flow<List<MusicTrack>> = trackDao.getAll()

    override suspend fun getTrack(id: Long): MusicTrack? = trackDao.getById(id)

    override fun getTracksByArtist(artistId: Long): Flow<List<MusicTrack>> = trackDao.getByArtist(artistId)

    override fun getTracksByAlbum(albumId: Long): Flow<List<MusicTrack>> = trackDao.getByAlbum(albumId)

    override fun getFavorites(): Flow<List<MusicTrack>> = trackDao.getFavorites()

    override fun getRecentlyPlayed(limit: Int): Flow<List<MusicTrack>> = trackDao.getRecentlyPlayed(limit)

    override fun searchTracks(query: String): Flow<List<MusicTrack>> = trackDao.search("%$query%")

    override fun getTracksByGenre(genre: String): Flow<List<MusicTrack>> = trackDao.getByGenre(genre)

    override fun getAllGenres(): Flow<List<String>> = trackDao.getAllGenres()

    override suspend fun insertTracks(tracks: List<MusicTrack>) = trackDao.insertAll(tracks)

    override suspend fun updateTrack(track: MusicTrack) = trackDao.update(track)

    override suspend fun incrementPlayCount(id: Long) {
        trackDao.incrementPlayCount(id, System.currentTimeMillis() / 1000)
    }

    override suspend fun toggleFavorite(id: Long) {
        trackDao.toggleFavorite(id, System.currentTimeMillis() / 1000)
    }

    override suspend fun setRating(id: Long, rating: Int?) {
        trackDao.setRating(id, rating, System.currentTimeMillis() / 1000)
    }

    override suspend fun count(): Int = trackDao.count()

    // ==================== Artists ====================
    override fun getAllArtists(): Flow<List<Artist>> = artistDao.getAll()

    override suspend fun getArtist(id: Long): Artist? = artistDao.getById(id)

    override fun searchArtists(query: String): Flow<List<Artist>> = artistDao.search("%$query%")

    override suspend fun insertArtists(artists: List<Artist>) = artistDao.insertAll(artists)

    override suspend fun updateArtist(artist: Artist) = artistDao.update(artist)

    // ==================== Albums ====================
    override fun getAllAlbums(): Flow<List<Album>> = albumDao.getAll()

    override fun getAlbumsByArtist(artistId: Long): Flow<List<Album>> = albumDao.getByArtist(artistId)

    override suspend fun getAlbum(id: Long): Album? = albumDao.getById(id)

    override fun searchAlbums(query: String): Flow<List<Album>> = albumDao.search("%$query%")

    override suspend fun insertAlbums(albums: List<Album>) = albumDao.insertAll(albums)

    override suspend fun updateAlbum(album: Album) = albumDao.update(album)

    override suspend fun updateAlbumStats(id: Long, trackCount: Int, durationMs: Long) {
        albumDao.updateStats(id, trackCount, durationMs, System.currentTimeMillis() / 1000)
    }

    // ==================== Playlists ====================
    override fun getAllPlaylists(): Flow<List<Playlist>> = playlistDao.getAll()

    override fun getUserPlaylists(): Flow<List<Playlist>> = playlistDao.getUserPlaylists()

    override fun getSmartPlaylists(): Flow<List<Playlist>> = playlistDao.getSmartPlaylists()

    override suspend fun getPlaylist(id: Long): Playlist? = playlistDao.getById(id)

    override suspend fun createPlaylist(name: String, trackIds: List<Long>): Long =
        playlistDao.createWithTracks(name, trackIds)

    override suspend fun createSmartPlaylist(name: String, criteria: String): Long =
        playlistDao.insert(Playlist(name = name, isSmart = true, smartCriteria = criteria))

    override suspend fun updatePlaylist(playlist: Playlist) = playlistDao.update(playlist)

    override suspend fun deletePlaylist(id: Long) = playlistDao.deleteById(id)

    override fun getPlaylistTracks(playlistId: Long): Flow<List<MusicTrack>> =
        playlistDao.getTracks(playlistId)

    override suspend fun addTracksToPlaylist(playlistId: Long, trackIds: List<Long>) {
        val maxPos = playlistTrackDao.getMaxPosition(playlistId) ?: -1
        val tracks = trackIds.mapIndexed { index, trackId ->
            PlaylistTrack(playlistId = playlistId, trackId = trackId, position = maxPos + 1 + index)
        }
        playlistTrackDao.insertAll(tracks)
        playlistDao.updateTrackCount(playlistId)
    }

    override suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        playlistDao.removeTrack(playlistId, trackId)
        playlistDao.updateTrackCount(playlistId)
    }

    override suspend fun reorderPlaylistTracks(playlistId: Long, from: Int, to: Int) {
        // Simplified - in reality need to shift positions
        val track = playlistDao.getTrackPositions(playlistId).first().first { it.position == from }
        playlistDao.moveTrack(playlistId, track.trackId, to)
    }

    // ==================== Scanning ====================
    override suspend fun scanMediaFolders(paths: List<String>): ScanResult {
        return withContext(Dispatchers.IO) {
            val errors = mutableListOf<String>()
            var tracksFound = 0
            var albumsFound = 0
            var artistsFound = 0

            try {
                val contentResolver = context.contentResolver
                val projection = arrayOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.ALBUM_ID,
                    MediaStore.Audio.Media.ARTIST_ID,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.DATA,
                    MediaStore.Audio.Media.SIZE,
                    MediaStore.Audio.Media.DATE_ADDED,
                    MediaStore.Audio.Media.DATE_MODIFIED,
                    MediaStore.Audio.Media.TRACK,
                    MediaStore.Audio.Media.YEAR,
                    MediaStore.Audio.Media.GENRE,
                    MediaStore.Audio.Media.COMPOSER,
                    MediaStore.Audio.Media.ALBUM_ARTIST,
                    MediaStore.Audio.Media.DISC_NUMBER,
                    MediaStore.Audio.Media.BITRATE,
                    MediaStore.Audio.Media.SAMPLE_RATE
                )

                val selection = if (paths.isNotEmpty()) {
                    val placeholders = paths.map { "?" }.joinToString(", ")
                    "is_music = 1 AND (" + paths.map { "data LIKE ?" }.joinToString(" OR ") + ")"
                } else {
                    "is_music = 1"
                }

                val selectionArgs = if (paths.isNotEmpty()) {
                    paths.map { "%$it%" }.toTypedArray()
                } else {
                    emptyArray()
                }

                val cursor = contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    null
                )

                if (cursor != null) {
                    val artistCache = ConcurrentHashMap<String, Long>()
                    val albumCache = ConcurrentHashMap<String, Long>()

                    cursor.use { c ->
                        val idColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                        val titleColumn = c.getColumnIndex(MediaStore.Audio.Media.TITLE)
                        val artistColumn = c.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                        val albumColumn = c.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                        val albumIdColumn = c.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                        val artistIdColumn = c.getColumnIndex(MediaStore.Audio.Media.ARTIST_ID)
                        val durationColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                        val dataColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                        val sizeColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                        val dateAddedColumn = c.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                        val dateModifiedColumn = c.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED)
                        val trackNumberColumn = c.getColumnIndex(MediaStore.Audio.Media.TRACK)
                        val yearColumn = c.getColumnIndex(MediaStore.Audio.Media.YEAR)
                        val genreColumn = c.getColumnIndex(MediaStore.Audio.Media.GENRE)
                        val composerColumn = c.getColumnIndex(MediaStore.Audio.Media.COMPOSER)
                        val albumArtistColumn = c.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST)
                        val discNumberColumn = c.getColumnIndex(MediaStore.Audio.Media.DISC_NUMBER)
                        val bitrateColumn = c.getColumnIndex(MediaStore.Audio.Media.BITRATE)
                        val sampleRateColumn = c.getColumnIndex(MediaStore.Audio.Media.SAMPLE_RATE)

                        val tracksToInsert = mutableListOf<MusicTrack>()
                        val artistsToInsert = mutableListOf<Artist>()
                        val albumsToInsert = mutableListOf<Album>()

                        while (c.moveToNext()) {
                            try {
                                val mediaStoreId = c.getLong(idColumn)
                                val title = c.getString(titleColumn) ?: "Unknown"
                                val artistName = c.getString(artistColumn) ?: "Unknown Artist"
                                val albumName = c.getString(albumColumn) ?: "Unknown Album"
                                val durationMs = c.getLong(durationColumn)
                                val filePath = c.getString(dataColumn) ?: ""
                                val fileSize = c.getLong(sizeColumn)
                                val dateAdded = c.getLongOrDefault(dateAddedColumn, System.currentTimeMillis() / 1000)
                                val dateModified = c.getLongOrDefault(dateModifiedColumn, System.currentTimeMillis() / 1000)
                                val trackNumber = c.getIntOrDefault(trackNumberColumn, 0)
                                val year = c.getIntOrDefault(yearColumn, 0)
                                val genre = c.getString(genreColumn)
                                val composer = c.getString(composerColumn)
                                val albumArtist = c.getString(albumArtistColumn)
                                val discNumber = c.getIntOrDefault(discNumberColumn, 1)
                                val bitrate = c.getIntOrDefault(bitrateColumn, 0)
                                val sampleRate = c.getIntOrDefault(sampleRateColumn, 0)

                                // Skip very short tracks (likely ringtones/notifications)
                                if (durationMs < 10000) continue

                                // Get or create artist
                                var artistId = artistCache[artistName]
                                if (artistId == null) {
                                    val existingArtist = artistDao.getByNameSync(artistName)
                                    if (existingArtist != null) {
                                        artistId = existingArtist.id
                                    } else {
                                        artistId = artistDao.insertAndGetId(Artist(name = artistName))
                                        artistsFound++
                                    }
                                    artistCache[artistName] = artistId!!
                                }

                                // Get or create album
                                val albumKey = "$albumName|${artistName}"
                                var albumId = albumCache[albumKey]
                                if (albumId == null) {
                                    val existingAlbum = albumDao.getByNameAndArtistSync(albumName, artistId!!)
                                    if (existingAlbum != null) {
                                        albumId = existingAlbum.id
                                    } else {
                                        val artworkUri = ContentUris.withAppendedId(
                                            Uri.parse("content://media/external/audio/albumart"),
                                            c.getLong(albumIdColumn)
                                        ).toString()
                                        albumId = albumDao.insertAndGetId(Album(
                                            name = albumName,
                                            artistId = artistId!!,
                                            artist = artistName,
                                            artworkPath = artworkUri,
                                            dateAdded = dateAdded
                                        ))
                                        albumsFound++
                                    }
                                    albumCache[albumKey] = albumId!!
                                }

                                // Check if track already exists
                                val existingTrack = trackDao.getByMediaStoreIdSync(mediaStoreId)
                                if (existingTrack != null) {
                                    // Update existing track
                                    trackDao.update(existingTrack.copy(
                                        title = title,
                                        artist = artistName,
                                        album = albumName,
                                        artistId = artistId,
                                        albumId = albumId,
                                        durationMs = durationMs,
                                        fileSize = fileSize,
                                        dateModified = dateModified,
                                        trackNumber = if (trackNumber > 0) trackNumber else null,
                                        year = if (year > 0) year else null,
                                        genre = genre,
                                        composer = composer,
                                        albumArtist = albumArtist,
                                        discNumber = if (discNumber > 0) discNumber else null,
                                        bitrate = if (bitrate > 0) bitrate else null,
                                        sampleRate = if (sampleRate > 0) sampleRate else null,
                                        updatedAt = System.currentTimeMillis() / 1000
                                    ))
                                } else {
                                    // Insert new track
                                    tracksToInsert.add(MusicTrack(
                                        mediaStoreId = mediaStoreId,
                                        filePath = filePath,
                                        title = title,
                                        artist = artistName,
                                        artistId = artistId,
                                        album = albumName,
                                        albumId = albumId,
                                        albumArtist = albumArtist,
                                        composer = composer,
                                        genre = genre,
                                        year = if (year > 0) year else null,
                                        trackNumber = if (trackNumber > 0) trackNumber else null,
                                        discNumber = if (discNumber > 0) discNumber else null,
                                        durationMs = durationMs,
                                        bitrate = if (bitrate > 0) bitrate else null,
                                        sampleRate = if (sampleRate > 0) sampleRate else null,
                                        fileSize = fileSize,
                                        dateAdded = dateAdded,
                                        dateModified = dateModified,
                                        artworkPath = null, // Will be loaded separately
                                    ))
                                    tracksFound++
                                }
                            } catch (e: Exception) {
                                errors.add("Error processing track: ${e.message}")
                            }
                        }

                        if (tracksToInsert.isNotEmpty()) {
                            trackDao.insertAll(tracksToInsert)
                        }

                        // Update artist track/album counts
                        updateArtistStats(artistCache)
                        // Update album track counts and duration
                        updateAlbumStats(albumCache)
                    }
                }
            } catch (e: Exception) {
                errors.add("Scan failed: ${e.message}")
                Log.e("MusicRepository", "Scan error", e)
            }

            // Save scan record
            val scan = LibraryScan(
                scanDate = System.currentTimeMillis() / 1000,
                tracksFound = tracksFound,
                albumsFound = albumsFound,
                artistsFound = artistsFound,
                errors = errors.joinToString("; ")
            )
            scanDao.insert(scan)

            ScanResult(tracksFound, albumsFound, artistsFound, errors)
        }
    }

    private suspend fun updateArtistStats(artistCache: ConcurrentHashMap<String, Long>) {
        artistCache.values.forEach { artistId ->
            val trackCount = trackDao.countByArtist(artistId)
            val albumCount = albumDao.countByArtist(artistId)
            artistDao.updateStats(artistId, albumCount, trackCount, System.currentTimeMillis() / 1000)
        }
    }

    private suspend fun updateAlbumStats(albumCache: ConcurrentHashMap<String, Long>) {
        albumCache.values.forEach { albumId ->
            val tracks = trackDao.getByAlbumSync(albumId)
            val trackCount = tracks.size
            val durationMs = tracks.sumOf { it.durationMs }
            albumDao.updateStats(albumId, trackCount, durationMs, System.currentTimeMillis() / 1000)
        }
    }

    override fun getLastScan(): Flow<LibraryScan?> = scanDao.getAll().map { it.firstOrNull() }
}
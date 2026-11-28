package com.auraplayer.presentation.ui.screen.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.data.local.entity.Album
import com.auraplayer.data.local.entity.Artist
import com.auraplayer.data.local.entity.MusicTrack
import com.auraplayer.data.local.entity.Playlist
import com.auraplayer.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getAllArtistsUseCase: GetAllArtistsUseCase,
    private val getAllAlbumsUseCase: GetAllAlbumsUseCase,
    private val getAllTracksUseCase: GetAllTracksUseCase,
    private val getAllPlaylistsUseCase: GetAllPlaylistsUseCase,
    private val getAllGenresUseCase: GetAllGenresUseCase,
    private val scanMediaLibraryUseCase: ScanMediaLibraryUseCase
) : ViewModel() {

    private val _artists = MutableStateFlow(emptyList<Artist>())
    val artists = _artists.asStateFlow()

    private val _albums = MutableStateFlow(emptyList<Album>())
    val albums = _albums.asStateFlow()

    private val _tracks = MutableStateFlow(emptyList<MusicTrack>())
    val tracks = _tracks.asStateFlow()

    private val _playlists = MutableStateFlow(emptyList<Playlist>())
    val playlists = _playlists.asStateFlow()

    private val _genres = MutableStateFlow(emptyList<String>())
    val genres = _genres.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _lastScanResult = MutableStateFlow<String?>(null)
    val lastScanResult = _lastScanResult.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                getAllArtistsUseCase(),
                getAllAlbumsUseCase(),
                getAllTracksUseCase(),
                getAllPlaylistsUseCase(),
                getAllGenresUseCase()
            ) { artists, albums, tracks, playlists, genres ->
                _artists.value = artists
                _albums.value = albums
                _tracks.value = tracks
                _playlists.value = playlists
                _genres.value = genres
            }.distinctUntilChanged().collect()
        }
    }

    fun scanLibrary(paths: List<String>) {
        viewModelScope.launch {
            _isScanning.value = true
            _lastScanResult.value = null
            val result = scanMediaLibraryUseCase(paths)
            _lastScanResult.value = "Encontrados: ${result.tracksFound} canciones, ${result.albumsFound} álbumes, ${result.artistsFound} artistas"
            if (result.errors.isNotEmpty()) {
                _lastScanResult.value = _lastScanResult.value!! + "\nErrores: ${result.errors.joinToString(", ")}"
            }
            _isScanning.value = false
            loadData()
        }
    }
}
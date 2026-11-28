package com.auraplayer.presentation.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.data.local.entity.Album
import com.auraplayer.data.local.entity.Artist
import com.auraplayer.data.local.entity.MusicTrack
import com.auraplayer.data.local.entity.Playlist
import com.auraplayer.data.local.entity.PodcastEpisode
import com.auraplayer.data.local.entity.PodcastShow
import com.auraplayer.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchMusicUseCase: SearchMusicUseCase,
    private val searchPodcastsUseCase: SearchPodcastsUseCase,
    private val getAllArtistsUseCase: GetAllArtistsUseCase,
    private val getAllAlbumsUseCase: GetAllAlbumsUseCase,
    private val getAllPlaylistsUseCase: GetAllPlaylistsUseCase
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _results = MutableStateFlow(SearchResults.empty())
    val results = _results.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    init {
        observeQuery()
    }

    private fun observeQuery() {
        viewModelScope.launch {
            _query.distinctUntilChanged().debounce(300).collect { query ->
                if (query.isBlank()) {
                    _results.value = SearchResults.empty()
                    _isSearching.value = false
                    return@collect
                }
                _isSearching.value = true
                performSearch(query)
            }
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            val musicResults = searchMusicUseCase(query)
            val podcastResults = searchPodcastsUseCase(query)
            val artistResults = getAllArtistsUseCase() // filtered locally for now
            val albumResults = getAllAlbumsUseCase()
            val playlistResults = getAllPlaylistsUseCase()

            combine(musicResults, podcastResults, artistResults, albumResults, playlistResults) { tracks, podcasts, artists, albums, playlists ->
                _results.value = SearchResults(
                    tracks = tracks,
                    albums = albums.filter { it.name.contains(query, ignoreCase = true) },
                    artists = artists.filter { it.name.contains(query, ignoreCase = true) },
                    playlists = playlists.filter { it.name.contains(query, ignoreCase = true) },
                    podcasts = podcasts,
                    episodes = emptyList() // TODO: Implement episode search
                )
                _isSearching.value = false
            }.collect()
        }
    }

    fun search(query: String) {
        _query.value = query
    }

    fun clearSearch() {
        _query.value = ""
        _results.value = SearchResults.empty()
    }
}

// =============================================================================
// Search Results Data Class
// =============================================================================
data class SearchResults(
    val tracks: List<MusicTrack> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val podcasts: List<PodcastShow> = emptyList(),
    val episodes: List<PodcastEpisode> = emptyList()
) {
    val isEmpty: Boolean
        get() = tracks.isEmpty() && albums.isEmpty() && artists.isEmpty()
            && playlists.isEmpty() && podcasts.isEmpty() && episodes.isEmpty()

    companion object {
        fun empty() = SearchResults()
    }
}
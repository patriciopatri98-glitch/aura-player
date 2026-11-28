package com.auraplayer.presentation.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.data.local.entity.MusicTrack
import com.auraplayer.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecentlyPlayedUseCase: GetRecentlyPlayedUseCase,
    private val getFavoriteTracksUseCase: GetFavoriteTracksUseCase
) : ViewModel() {

    private val _recentTracks = MutableStateFlow(emptyList<MusicTrack>())
    val recentTracks = _recentTracks.asStateFlow()

    private val _favorites = MutableStateFlow(emptyList<MusicTrack>())
    val favorites = _favorites.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                getRecentlyPlayedUseCase(20),
                getFavoriteTracksUseCase()
            ) { recent, favorites ->
                _recentTracks.value = recent
                _favorites.value = favorites
            }.distinctUntilChanged().collect()
        }
    }
}
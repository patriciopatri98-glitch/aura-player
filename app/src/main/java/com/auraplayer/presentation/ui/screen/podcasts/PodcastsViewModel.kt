package com.auraplayer.presentation.ui.screen.podcasts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.data.local.entity.PodcastShow
import com.auraplayer.domain.repository.RefreshResult
import com.auraplayer.domain.repository.ShowSettings
import com.auraplayer.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class PodcastsViewModel @Inject constructor(
    private val getSubscribedPodcastsUseCase: GetSubscribedPodcastsUseCase,
    private val subscribeToPodcastUseCase: SubscribeToPodcastUseCase,
    private val unsubscribeFromPodcastUseCase: UnsubscribeFromPodcastUseCase,
    private val refreshPodcastUseCase: RefreshPodcastUseCase,
    private val updatePodcastSettingsUseCase: UpdatePodcastSettingsUseCase
) : ViewModel() {

    private val _shows = MutableStateFlow(emptyList<PodcastShow>())
    val shows = _shows.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _lastRefreshResult = MutableStateFlow<RefreshResult?>(null)
    val lastRefreshResult = _lastRefreshResult.asStateFlow()

    init {
        loadShows()
    }

    private fun loadShows() {
        viewModelScope.launch {
            getSubscribedPodcastsUseCase().collect { shows ->
                _shows.value = shows
            }
        }
    }

    fun subscribe(feedUrl: String) {
        viewModelScope.launch {
            subscribeToPodcastUseCase(feedUrl)
            loadShows()
        }
    }

    fun unsubscribe(showId: Long) {
        viewModelScope.launch {
            unsubscribeFromPodcastUseCase(showId)
            loadShows()
        }
    }

    fun refreshShow(showId: Long) {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = refreshPodcastUseCase(showId)
            _lastRefreshResult.value = result
            _isRefreshing.value = false
            loadShows()
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            // TODO: Implement batch refresh
            _isRefreshing.value = false
            loadShows()
        }
    }

    fun updateShowSettings(
        showId: Long,
        autoDownload: Boolean,
        keepUnplayed: Boolean,
        keepLastN: Int?,
        skipSilence: Boolean,
        playbackSpeed: Float
    ) {
        viewModelScope.launch {
            val settings = ShowSettings(
                autoDownload = autoDownload,
                keepUnplayed = keepUnplayed,
                keepLastN = keepLastN,
                skipSilence = skipSilence,
                playbackSpeed = playbackSpeed
            )
            updatePodcastSettingsUseCase(showId, settings)
        }
    }
}
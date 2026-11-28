package com.auraplayer.presentation.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.data.local.entity.UserSettings
import com.auraplayer.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val resetSettingsUseCase: ResetSettingsUseCase
) : ViewModel() {

    private val _settings = MutableStateFlow<UserSettings?>(null)
    val settings = _settings.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            getSettingsUseCase().collect { settings ->
                _settings.value = settings
            }
        }
    }

    fun updateTheme(theme: String) {
        updateSettingsUseCase { theme = theme }
    }

    fun updateAccentColor(color: Int) {
        updateSettingsUseCase { accentColor = color }
    }

    fun updateFontScale(scale: Float) {
        updateSettingsUseCase { fontScale = scale }
    }

    fun toggleCompactMode(enabled: Boolean) {
        updateSettingsUseCase { compactMode = enabled }
    }

    fun updateNowPlayingStyle(style: String) {
        updateSettingsUseCase { nowPlayingStyle = style }
    }

    fun updateCrossfadeMs(ms: Int) {
        updateSettingsUseCase { crossfadeMs = ms }
    }

    fun toggleGapless(enabled: Boolean) {
        updateSettingsUseCase { gaplessEnabled = enabled }
    }

    fun updateEqualizer(enabled: Boolean, preset: String, bands: String?) {
        updateSettingsUseCase {
            equalizerEnabled = enabled
            equalizerPreset = preset
            equalizerBands = bands
        }
    }

    fun toggleVolumeNormalization(enabled: Boolean) {
        updateSettingsUseCase { volumeNormalization = enabled }
    }

    fun updateDownloadQualityMusic(quality: String) {
        updateSettingsUseCase { downloadQualityMusic = quality }
    }

    fun updateDownloadQualityPodcast(quality: String) {
        updateSettingsUseCase { downloadQualityPodcast = quality }
    }

    fun toggleWifiOnlyDownloads(enabled: Boolean) {
        updateSettingsUseCase { wifiOnlyDownloads = enabled }
    }

    fun updateMaxStoragePercent(percent: Int) {
        updateSettingsUseCase { maxStoragePercent = percent }
    }

    fun toggleAutoDeletePlayed(enabled: Boolean) {
        updateSettingsUseCase { autoDeletePlayed = enabled }
    }

    fun toggleDownloadOnCharge(enabled: Boolean) {
        updateSettingsUseCase { downloadOnCharge = enabled }
    }

    fun togglePodcastAutoDownload(enabled: Boolean) {
        updateSettingsUseCase { podcastAutoDownload = enabled }
    }

    fun togglePodcastSkipSilence(enabled: Boolean) {
        updateSettingsUseCase { podcastSkipSilence = enabled }
    }

    fun updatePodcastSpeedDefault(speed: Float) {
        updateSettingsUseCase { podcastSpeedDefault = speed }
    }

    fun updateTranscriptLanguage(language: String?) {
        updateSettingsUseCase { transcriptLanguage = language }
    }

    fun updateMediaFolderPaths(paths: List<String>) {
        updateSettingsUseCase { mediaFolderPaths = paths }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            resetSettingsUseCase()
            loadSettings()
        }
    }
}
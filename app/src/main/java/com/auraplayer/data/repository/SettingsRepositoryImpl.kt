package com.auraplayer.data.repository

import com.auraplayer.data.local.dao.SettingsDao
import com.auraplayer.data.local.entity.UserSettings
import com.auraplayer.domain.model.StorageUsage
import com.auraplayer.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class MediaFolderPaths(val paths: List<String>)

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: SettingsDao
) : SettingsRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun getSettings(): Flow<UserSettings> = settingsDao.observe()

    override suspend fun getSettingsSync(): UserSettings? = settingsDao.getSync()

    override suspend fun updateSettings(block: UserSettings.() -> Unit) {
        val current = settingsDao.get() ?: UserSettings()
        val updated = current.apply(block).copy(updatedAt = System.currentTimeMillis() / 1000)
        settingsDao.update(updated)
    }

    override suspend fun resetToDefaults() {
        settingsDao.update(UserSettings())
    }

    // Individual settings
    override suspend fun setTheme(theme: String) {
        settingsDao.setTheme(theme, System.currentTimeMillis() / 1000)
    }

    override suspend fun setAccentColor(color: Int) {
        settingsDao.setAccentColor(color, System.currentTimeMillis() / 1000)
    }

    override suspend fun setFontScale(scale: Float) {
        settingsDao.setFontScale(scale, System.currentTimeMillis() / 1000)
    }

    override suspend fun setCompactMode(enabled: Boolean) {
        settingsDao.setCompactMode(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setNowPlayingStyle(style: String) {
        settingsDao.setNowPlayingStyle(style, System.currentTimeMillis() / 1000)
    }

    override suspend fun setCrossfadeMs(ms: Int) {
        settingsDao.setCrossfadeMs(ms, System.currentTimeMillis() / 1000)
    }

    override suspend fun setGaplessEnabled(enabled: Boolean) {
        settingsDao.setGaplessEnabled(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setEqualizer(enabled: Boolean, preset: String, bands: String?) {
        settingsDao.setEqualizer(enabled, preset, bands, System.currentTimeMillis() / 1000)
    }

    override suspend fun setVolumeNormalization(enabled: Boolean) {
        settingsDao.setVolumeNormalization(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setDownloadQualityMusic(quality: String) {
        settingsDao.setDownloadQualityMusic(quality, System.currentTimeMillis() / 1000)
    }

    override suspend fun setDownloadQualityPodcast(quality: String) {
        settingsDao.setDownloadQualityPodcast(quality, System.currentTimeMillis() / 1000)
    }

    override suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        settingsDao.setWifiOnlyDownloads(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setMaxStoragePercent(percent: Int) {
        settingsDao.setMaxStoragePercent(percent, System.currentTimeMillis() / 1000)
    }

    override suspend fun setAutoDeletePlayed(enabled: Boolean) {
        settingsDao.setAutoDeletePlayed(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setDownloadOnCharge(enabled: Boolean) {
        settingsDao.setDownloadOnCharge(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setPodcastAutoDownload(enabled: Boolean) {
        settingsDao.setPodcastAutoDownload(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setPodcastSkipSilence(enabled: Boolean) {
        settingsDao.setPodcastSkipSilence(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setPodcastSpeedDefault(speed: Float) {
        settingsDao.setPodcastSpeedDefault(speed, System.currentTimeMillis() / 1000)
    }

    override suspend fun setTranscriptLanguage(language: String?) {
        settingsDao.setTranscriptLanguage(language, System.currentTimeMillis() / 1000)
    }

    override suspend fun setMediaFolderPaths(paths: List<String>) {
        val jsonString = json.encodeToString(MediaFolderPaths(paths))
        settingsDao.setMediaFolderPaths(jsonString, System.currentTimeMillis() / 1000)
    }
}
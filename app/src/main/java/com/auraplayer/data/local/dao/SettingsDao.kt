package com.auraplayer.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// =============================================================================
// User Settings DAO
// =============================================================================
@Dao
interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun get(): UserSettings?

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getSync(): UserSettings?

    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun observe(): Flow<UserSettings>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(settings: UserSettings)

    @Update
    suspend fun update(settings: UserSettings)

    // Individual setting updates
    @Query("UPDATE user_settings SET theme = :value, updated_at = :now WHERE id = 1")
    suspend fun setTheme(value: String, now: Long)

    @Query("UPDATE user_settings SET accent_color = :value, updated_at = :now WHERE id = 1")
    suspend fun setAccentColor(value: Int, now: Long)

    @Query("UPDATE user_settings SET font_scale = :value, updated_at = :now WHERE id = 1")
    suspend fun setFontScale(value: Float, now: Long)

    @Query("UPDATE user_settings SET compact_mode = :value, updated_at = :now WHERE id = 1")
    suspend fun setCompactMode(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET now_playing_style = :value, updated_at = :now WHERE id = 1")
    suspend fun setNowPlayingStyle(value: String, now: Long)

    @Query("UPDATE user_settings SET crossfade_ms = :value, updated_at = :now WHERE id = 1")
    suspend fun setCrossfadeMs(value: Int, now: Long)

    @Query("UPDATE user_settings SET gapless_enabled = :value, updated_at = :now WHERE id = 1")
    suspend fun setGaplessEnabled(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET equalizer_enabled = :value, equalizer_preset = :preset, equalizer_bands = :bands, updated_at = :now WHERE id = 1")
    suspend fun setEqualizer(enabled: Boolean, preset: String, bands: String?, now: Long)

    @Query("UPDATE user_settings SET volume_normalization = :value, updated_at = :now WHERE id = 1")
    suspend fun setVolumeNormalization(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET download_quality_music = :value, updated_at = :now WHERE id = 1")
    suspend fun setDownloadQualityMusic(value: String, now: Long)

    @Query("UPDATE user_settings SET download_quality_podcast = :value, updated_at = :now WHERE id = 1")
    suspend fun setDownloadQualityPodcast(value: String, now: Long)

    @Query("UPDATE user_settings SET wifi_only_downloads = :value, updated_at = :now WHERE id = 1")
    suspend fun setWifiOnlyDownloads(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET max_storage_percent = :value, updated_at = :now WHERE id = 1")
    suspend fun setMaxStoragePercent(value: Int, now: Long)

    @Query("UPDATE user_settings SET auto_delete_played = :value, updated_at = :now WHERE id = 1")
    suspend fun setAutoDeletePlayed(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET download_on_charge = :value, updated_at = :now WHERE id = 1")
    suspend fun setDownloadOnCharge(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET podcast_auto_download = :value, updated_at = :now WHERE id = 1")
    suspend fun setPodcastAutoDownload(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET podcast_skip_silence = :value, updated_at = :now WHERE id = 1")
    suspend fun setPodcastSkipSilence(value: Boolean, now: Long)

    @Query("UPDATE user_settings SET podcast_speed_default = :value, updated_at = :now WHERE id = 1")
    suspend fun setPodcastSpeedDefault(value: Float, now: Long)

    @Query("UPDATE user_settings SET transcript_language = :value, updated_at = :now WHERE id = 1")
    suspend fun setTranscriptLanguage(value: String?, now: Long)

    @Query("UPDATE user_settings SET media_folder_paths = :value, updated_at = :now WHERE id = 1")
    suspend fun setMediaFolderPaths(value: String?, now: Long)

    @Query("UPDATE user_settings SET updated_at = :now WHERE id = 1")
    suspend fun touch(now: Long)
}
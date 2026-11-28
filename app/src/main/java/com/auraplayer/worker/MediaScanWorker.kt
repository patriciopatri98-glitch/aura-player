package com.auraplayer.worker

import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.CoroutineWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.auraplayer.data.repository.MusicRepositoryImpl
import com.auraplayer.domain.repository.ScanResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton

class MediaScanWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val musicRepository: MusicRepositoryImpl
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val paths = inputData.getStringArray("media_folder_paths")?.toList() ?: emptyList()
        val result = musicRepository.scanMediaFolders(paths)

        outputData = androidx.work.Data.Builder()
            .putInt("tracks_found", result.tracksFound)
            .putInt("albums_found", result.albumsFound)
            .putInt("artists_found", result.artistsFound)
            .putString("errors", result.errors.joinToString("; "))
            .build()

        if (result.errors.isNotEmpty()) {
            Result.retry()
        } else {
            Result.success()
        }
    } catch (e: Exception) {
        Result.failure()
    }

    @Singleton
    class Factory @Inject constructor(
        private val musicRepository: MusicRepositoryImpl
    ) : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): MediaScanWorker = MediaScanWorker(appContext, workerParameters, musicRepository)
    }

    companion object {
        const val WORK_NAME = "media_scan"
        const val KEY_MEDIA_FOLDER_PATHS = "media_folder_paths"
        const val KEY_TRACKS_FOUND = "tracks_found"
        const val KEY_ALBUMS_FOUND = "albums_found"
        const val KEY_ARTISTS_FOUND = "artists_found"
        const val KEY_ERRORS = "errors"
    }
}
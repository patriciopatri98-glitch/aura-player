package com.auraplayer.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.auraplayer.data.repository.DownloadRepositoryImpl
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton

class DownloadCleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val downloadRepository: DownloadRepositoryImpl
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val olderThanDays = inputData.getInt("older_than_days", 30)
        downloadRepository.cleanupCompleted(olderThanDays)

        outputData = androidx.work.Data.Builder()
            .putInt("cleaned_days", olderThanDays)
            .build()

        Result.success()
    } catch (e: Exception) {
        Result.failure()
    }

    @Singleton
    class Factory @Inject constructor(
        private val downloadRepository: DownloadRepositoryImpl
    ) : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): DownloadCleanupWorker = DownloadCleanupWorker(appContext, workerParameters, downloadRepository)
    }

    companion object {
        const val WORK_NAME = "download_cleanup"
        const val KEY_OLDER_THAN_DAYS = "older_than_days"
    }
}
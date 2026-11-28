package com.auraplayer.worker

import android.content.Context
import android.os.Environment
import androidx.work.CoroutineWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.auraplayer.data.local.dao.DownloadTaskDao
import com.auraplayer.data.local.entity.DownloadTask
import com.auraplayer.data.repository.DownloadRepositoryImpl
import com.auraplayer.data.repository.SettingsRepositoryImpl
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton

class StorageQuotaWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val downloadDao: DownloadTaskDao,
    private val downloadRepository: DownloadRepositoryImpl,
    private val settingsRepository: SettingsRepositoryImpl
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val settings = settingsRepository.getSettingsSync()
        val maxStoragePercent = settings.maxStoragePercent ?: 80

        // Get device storage
        val storageDir = Environment.getExternalStorageDirectory()
        val totalBytes = storageDir.totalSpace
        val usableBytes = storageDir.usableSpace
        val usedBytes = totalBytes - usableBytes

        val maxAllowedBytes = (totalBytes * maxStoragePercent / 100)
        val currentDownloadBytes = downloadDao.getTotalDownloadSizeSync()

        if (currentDownloadBytes > maxAllowedBytes) {
            // Need to free up space - delete oldest completed downloads
            val excessBytes = currentDownloadBytes - maxAllowedBytes
            var freedBytes = 0L

            val completedDownloads = downloadDao.getCompletedSync()
            for (download in completedDownloads) {
                if (freedBytes >= excessBytes) break
                // Delete the file and the download record
                download.destinationPath?.let { path ->
                    java.io.File(path).delete()
                }
                downloadDao.deleteById(download.id!!)
                freedBytes += download.totalBytes
            }
        }

        outputData = androidx.work.Data.Builder()
            .putLong("total_bytes", totalBytes)
            .putLong("used_bytes", usedBytes)
            .putLong("download_bytes", currentDownloadBytes)
            .putLong("max_allowed_bytes", maxAllowedBytes)
            .build()

        Result.success()
    } catch (e: Exception) {
        Result.failure()
    }

    @Singleton
    class Factory @Inject constructor(
        private val downloadDao: DownloadTaskDao,
        private val downloadRepository: DownloadRepositoryImpl,
        private val settingsRepository: SettingsRepositoryImpl
    ) : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): StorageQuotaWorker = StorageQuotaWorker(appContext, workerParameters, downloadDao, downloadRepository, settingsRepository)
    }

    companion object {
        const val WORK_NAME = "storage_quota"
        const val KEY_TOTAL_BYTES = "total_bytes"
        const val KEY_USED_BYTES = "used_bytes"
        const val KEY_DOWNLOAD_BYTES = "download_bytes"
        const val KEY_MAX_ALLOWED_BYTES = "max_allowed_bytes"
    }
}
package com.auraplayer.di

import androidx.hilt.work.HiltWorkerFactory
import androidx.work.WorkerFactory
import com.auraplayer.worker.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WorkerModule {

    @Provides
    @Singleton
    fun provideWorkerFactory(
        mediaScanWorkerFactory: MediaScanWorker.Factory,
        refreshPodcastsWorkerFactory: RefreshPodcastsWorker.Factory,
        autoDownloadWorkerFactory: AutoDownloadWorker.Factory,
        downloadCleanupWorkerFactory: DownloadCleanupWorker.Factory,
        storageQuotaWorkerFactory: StorageQuotaWorker.Factory
    ): WorkerFactory = HiltWorkerFactory(
        mapOf(
            MediaScanWorker::class.java to mediaScanWorkerFactory,
            RefreshPodcastsWorker::class.java to refreshPodcastsWorkerFactory,
            AutoDownloadWorker::class.java to autoDownloadWorkerFactory,
            DownloadCleanupWorker::class.java to downloadCleanupWorkerFactory,
            StorageQuotaWorker::class.java to storageQuotaWorkerFactory
        )
    )
}
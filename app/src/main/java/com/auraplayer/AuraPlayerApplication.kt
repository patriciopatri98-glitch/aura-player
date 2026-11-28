package com.auraplayer

import android.app.Application
import androidx.work.Configuration
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy
import com.auraplayer.worker.*
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import timber.log.Timber
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class AuraPlayerApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: androidx.work.WorkerFactory

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        // Schedule periodic workers after WorkManager is initialized
        schedulePeriodicWork()
    }

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    }

    private fun schedulePeriodicWork() {
        // Use a small delay to ensure WorkManager is ready
        androidx.lifecycle.ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : androidx.lifecycle.DefaultLifecycleObserver {
                override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                    owner.lifecycle.removeObserver(this)
                    val workManager = WorkManager.getInstance(applicationContext)

                    // Refresh podcasts every 6 hours
                    val refreshPodcastsRequest = PeriodicWorkRequest.Builder(RefreshPodcastsWorker::class.java, 6, TimeUnit.HOURS)
                        .setInitialDelay(1, TimeUnit.MINUTES)
                        .build()
                    workManager.enqueueUniquePeriodicWork(
                        RefreshPodcastsWorker.WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        refreshPodcastsRequest
                    )

                    // Auto-download every 2 hours
                    val autoDownloadRequest = PeriodicWorkRequest.Builder(AutoDownloadWorker::class.java, 2, TimeUnit.HOURS)
                        .setInitialDelay(5, TimeUnit.MINUTES)
                        .build()
                    workManager.enqueueUniquePeriodicWork(
                        AutoDownloadWorker.WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        autoDownloadRequest
                    )

                    // Download cleanup daily
                    val cleanupRequest = PeriodicWorkRequest.Builder(DownloadCleanupWorker::class.java, 1, TimeUnit.DAYS)
                        .setInitialDelay(30, TimeUnit.MINUTES)
                        .addInputData(androidx.work.Data.Builder().putInt("older_than_days", 30).build())
                        .build()
                    workManager.enqueueUniquePeriodicWork(
                        DownloadCleanupWorker.WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        cleanupRequest
                    )

                    // Storage quota check every 4 hours
                    val storageQuotaRequest = PeriodicWorkRequest.Builder(StorageQuotaWorker::class.java, 4, TimeUnit.HOURS)
                        .setInitialDelay(10, TimeUnit.MINUTES)
                        .build()
                    workManager.enqueueUniquePeriodicWork(
                        StorageQuotaWorker.WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        storageQuotaRequest
                    )
                }
            }
        )
    }

    // Entry point for getting settings in workers
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SettingsEntryPoint {
        fun settingsRepository(): SettingsRepository
    }
}
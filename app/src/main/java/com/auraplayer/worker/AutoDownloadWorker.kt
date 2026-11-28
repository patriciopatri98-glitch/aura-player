package com.auraplayer.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.auraplayer.data.local.dao.PodcastEpisodeDao
import com.auraplayer.data.local.dao.PodcastShowDao
import com.auraplayer.data.local.entity.DownloadTask
import com.auraplayer.data.local.entity.PodcastEpisode
import com.auraplayer.data.repository.DownloadRepositoryImpl
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton

class AutoDownloadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val showDao: PodcastShowDao,
    private val episodeDao: PodcastEpisodeDao,
    private val downloadRepository: DownloadRepositoryImpl
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val shows = showDao.getAutoDownloadShowsSync()
        var totalEnqueued = 0

        for (show in shows) {
            val episodes = episodeDao.getUnplayedByShowSync(show.id!!)
            val unplayedEpisodes = episodes.filter { !it.isDownloaded && it.enclosureUrl != null }
                .take(show.keepLastN ?: 5) // Limit to keepLastN episodes

            for (episode in unplayedEpisodes) {
                // Check if already queued or downloading
                val existing = downloadRepository.getBySourceSync("podcast", episode.id!!)
                if (existing == null) {
                    val task = downloadRepository.enqueuePodcastDownload(episode.id!!, "original")
                    totalEnqueued++
                }
            }
        }

        outputData = androidx.work.Data.Builder()
            .putInt("shows_processed", shows.size)
            .putInt("episodes_enqueued", totalEnqueued)
            .build()

        Result.success()
    } catch (e: Exception) {
        Result.failure()
    }

    @Singleton
    class Factory @Inject constructor(
        private val showDao: PodcastShowDao,
        private val episodeDao: PodcastEpisodeDao,
        private val downloadRepository: DownloadRepositoryImpl
    ) : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): AutoDownloadWorker = AutoDownloadWorker(appContext, workerParameters, showDao, episodeDao, downloadRepository)
    }

    companion object {
        const val WORK_NAME = "auto_download"
        const val KEY_SHOWS_PROCESSED = "shows_processed"
        const val KEY_EPISODES_ENQUEUED = "episodes_enqueued"
    }
}
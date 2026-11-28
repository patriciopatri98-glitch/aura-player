package com.auraplayer.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.auraplayer.data.repository.PodcastRepositoryImpl
import com.auraplayer.domain.repository.RefreshResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton

class RefreshPodcastsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val podcastRepository: PodcastRepositoryImpl
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val showId = inputData.getLong("show_id", -1)

        val results: List<RefreshResult>
        if (showId != -1) {
            results = listOf(podcastRepository.refreshShow(showId))
        } else {
            results = podcastRepository.refreshAllSubscribed()
        }

        val totalNewEpisodes = results.sumOf { it.newEpisodes }
        val totalUpdatedEpisodes = results.sumOf { it.updatedEpisodes }
        val errors = results.filter { it.error != null }.map { it.error!! }.joinToString("; ")

        outputData = androidx.work.Data.Builder()
            .putInt("shows_refreshed", results.size)
            .putInt("new_episodes", totalNewEpisodes)
            .putInt("updated_episodes", totalUpdatedEpisodes)
            .putString("errors", errors)
            .build()

        if (errors.isNotEmpty()) {
            Result.retry()
        } else {
            Result.success()
        }
    } catch (e: Exception) {
        Result.failure()
    }

    @Singleton
    class Factory @Inject constructor(
        private val podcastRepository: PodcastRepositoryImpl
    ) : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): RefreshPodcastsWorker = RefreshPodcastsWorker(appContext, workerParameters, podcastRepository)
    }

    companion object {
        const val WORK_NAME = "refresh_podcasts"
        const val KEY_SHOW_ID = "show_id"
        const val KEY_SHOWS_REFRESHED = "shows_refreshed"
        const val KEY_NEW_EPISODES = "new_episodes"
        const val KEY_UPDATED_EPISODES = "updated_episodes"
        const val KEY_ERRORS = "errors"
    }
}
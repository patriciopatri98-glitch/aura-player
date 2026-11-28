package com.auraplayer.data.repository

import com.auraplayer.data.local.dao.DownloadTaskDao
import com.auraplayer.data.local.entity.DownloadTask
import com.auraplayer.domain.model.StorageUsage
import com.auraplayer.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRepositoryImpl @Inject constructor(
    private val downloadDao: DownloadTaskDao
) : DownloadRepository {

    override fun getAllDownloads(): Flow<List<DownloadTask>> = downloadDao.getAll()

    override fun getActiveDownloads(): Flow<List<DownloadTask>> = downloadDao.getActive()

    override fun getDownloadsByType(type: String): Flow<List<DownloadTask>> = downloadDao.getByType(type)

    override suspend fun enqueueMusicDownload(trackId: Long, quality: String): DownloadTask {
        // TODO: Get track info and create download task
        return DownloadTask(
            sourceType = "music",
            sourceId = trackId,
            destinationPath = "", // Will be set when download starts
            status = "queued",
            priority = 0
        ).also { task ->
            downloadDao.insert(task)
        }
    }

    override suspend fun enqueuePodcastDownload(episodeId: Long, quality: String): DownloadTask {
        // TODO: Get episode info and create download task
        return DownloadTask(
            sourceType = "podcast",
            sourceId = episodeId,
            destinationPath = "",
            status = "queued",
            priority = 0
        ).also { task ->
            downloadDao.insert(task)
        }
    }

    override suspend fun pauseDownload(taskId: Long) {
        downloadDao.pause(taskId)
    }

    override suspend fun resumeDownload(taskId: Long) {
        downloadDao.requeue(taskId)
    }

    override suspend fun cancelDownload(taskId: Long) {
        downloadDao.cancel(taskId)
    }

    override suspend fun retryDownload(taskId: Long) {
        downloadDao.requeue(taskId)
    }

    override suspend fun updateProgress(taskId: Long, downloaded: Long, total: Long) {
        downloadDao.updateProgress(taskId, "downloading", downloaded, total, System.currentTimeMillis() / 1000)
    }

    override suspend fun completeDownload(taskId: Long, filePath: String) {
        downloadDao.complete(taskId, System.currentTimeMillis() / 1000)
        // TODO: Update source entity (MusicTrack or PodcastEpisode) with download path
    }

    override suspend fun failDownload(taskId: Long, error: String) {
        downloadDao.fail(taskId, error)
    }

    override suspend fun cleanupCompleted(olderThanDays: Int) {
        val cutoff = System.currentTimeMillis() / 1000 - (olderThanDays * 24 * 60 * 60)
        downloadDao.cleanupCompleted(cutoff)
    }

    override fun getStorageUsage(): Flow<StorageUsage> = downloadDao.getAll().map { tasks ->
        val total = tasks.filter { it.status != "cancelled" }.sumOf { it.totalBytes }
        val downloaded = tasks.filter { it.status == "completed" }.sumOf { it.totalBytes }
        val pending = tasks.filter { it.status in listOf("queued", "downloading") }.sumOf { it.totalBytes }
        StorageUsage(
            totalBytes = total,
            usedBytes = downloaded,
            freeBytes = 0, // Will be calculated from device storage
            musicBytes = tasks.filter { it.sourceType == "music" && it.status == "completed" }.sumOf { it.totalBytes },
            podcastBytes = tasks.filter { it.sourceType == "podcast" && it.status == "completed" }.sumOf { it.totalBytes },
            cacheBytes = 0
        )
    }

    override suspend fun getActiveCount(): Int = downloadDao.getActiveCount()

    override suspend fun getBySourceSync(type: String, id: Long): DownloadTask? = downloadDao.getBySourceSync(type, id)
}
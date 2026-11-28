package com.auraplayer.data.repository

import com.auraplayer.data.local.dao.*
import com.auraplayer.data.local.entity.*
import com.auraplayer.domain.model.*
import com.auraplayer.domain.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackRepositoryImpl @Inject constructor(
    private val queueDao: QueueDao,
    private val queueItemDao: QueueItemDao,
    private val stateDao: PlaybackStateDao
) : PlaybackRepository {

    // ==================== Queue ====================
    override suspend fun getCurrentQueue(): PlaybackQueue? = queueDao.getLatest()

    override suspend fun setQueue(queue: PlaybackQueue) {
        queueDao.insert(queue)
    }

    override suspend fun addToQueue(items: List<QueueItem>, at: Int?) {
        val queue = queueDao.getLatest() ?: PlaybackQueue(name = "auto").also { queueDao.insert(it) }
        val insertPos = at ?: queueItemDao.getByQueue(queue.id!!).first().size
        // Shift existing items
        queueItemDao.shiftRight(queue.id!!, insertPos)
        // Insert new items
        items.forEachIndexed { index, item ->
            queueItemDao.insert(item.copy(position = insertPos + index, queueId = queue.id!!))
        }
    }

    override suspend fun removeFromQueue(position: Int) {
        val queue = queueDao.getLatest() ?: return
        queueItemDao.deleteAtPosition(queue.id!!, position)
        queueItemDao.shiftLeft(queue.id!!, position)
    }

    override suspend fun reorderQueue(from: Int, to: Int) {
        val queue = queueDao.getLatest() ?: return
        if (from < to) {
            queueItemDao.move(queue.id!!, from, to)
        } else if (from > to) {
            queueItemDao.move(queue.id!!, from, to)
        }
    }

    override suspend fun clearQueue(keepCurrent: Boolean) {
        val queue = queueDao.getLatest() ?: return
        if (keepCurrent) {
            val state = stateDao.get() ?: return
            val currentItem = queueItemDao.getAtPosition(queue.id!!, state.currentIndex)
            queueItemDao.clearQueue(queue.id!!)
            if (currentItem != null) {
                queueItemDao.insert(currentItem.copy(position = 0))
                stateDao.setCurrentIndex(0, System.currentTimeMillis() / 1000)
            }
        } else {
            queueItemDao.clearQueue(queue.id!!)
            stateDao.setCurrentIndex(0, System.currentTimeMillis() / 1000)
        }
    }

    // ==================== State ====================
    override fun getPlaybackState(): Flow<PlaybackState> = stateDao.observe()

    override suspend fun updatePlaybackState(state: PlaybackState) {
        stateDao.update(state)
    }

    override suspend fun setCurrentIndex(index: Int) {
        stateDao.setCurrentIndex(index, System.currentTimeMillis() / 1000)
    }

    override suspend fun setRepeatMode(mode: RepeatMode) {
        stateDao.setRepeatMode(mode.name.lowercase(), System.currentTimeMillis() / 1000)
    }

    override suspend fun setShuffle(enabled: Boolean) {
        stateDao.setShuffle(enabled, System.currentTimeMillis() / 1000)
    }

    override suspend fun setPlaybackSpeed(speed: Float) {
        stateDao.setPlaybackSpeed(speed, System.currentTimeMillis() / 1000)
    }

    override suspend fun setSleepTimer(endTimeMs: Long?) {
        stateDao.setSleepTimer(endTimeMs, System.currentTimeMillis() / 1000)
    }
}
package com.auraplayer.data.repository

import com.auraplayer.data.local.dao.*
import com.auraplayer.data.local.entity.*
import com.auraplayer.data.network.FeedParser
import com.auraplayer.data.network.ParsedFeed
import com.auraplayer.domain.model.*
import com.auraplayer.domain.repository.PodcastRepository
import com.auraplayer.domain.repository.RefreshResult
import com.auraplayer.domain.repository.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PodcastRepositoryImpl @Inject constructor(
    private val showDao: PodcastShowDao,
    private val episodeDao: PodcastEpisodeDao,
    private val feedParser: FeedParser
) : PodcastRepository {

    // ==================== Shows ====================
    override fun getSubscribedShows(): Flow<List<PodcastShow>> = showDao.getSubscribed()

    override fun getAllShows(): Flow<List<PodcastShow>> = showDao.getAll()

    override fun getAutoDownloadShows(): Flow<List<PodcastShow>> = showDao.getAutoDownloadShows()

    override suspend fun getShow(id: Long): PodcastShow? = showDao.getById(id)

    override suspend fun getShowByFeedUrl(url: String): PodcastShow? = showDao.getByFeedUrl(url)

    override fun searchShows(query: String): Flow<List<PodcastShow>> = showDao.search("%$query%")

    override suspend fun subscribe(feedUrl: String): Result<PodcastShow> {
        return withContext(Dispatchers.IO) {
            try {
                // Check if already subscribed
                val existing = showDao.getByFeedUrlSync(feedUrl)
                if (existing != null) {
                    // Re-subscribe if was unsubscribed
                    if (!existing.isSubscribed) {
                        showDao.setSubscribed(existing.id, true, System.currentTimeMillis() / 1000)
                        return@withContext Result.Success(existing.copy(isSubscribed = true))
                    }
                    return@withContext Result.Success(existing)
                }

                // Parse feed
                val parseResult = feedParser.parseFeed(feedUrl)
                if (parseResult.isFailure) {
                    return@withContext Result.Error(parseResult.exceptionOrNull()!!)
                }

                val parsed = parseResult.getOrThrow()
                val now = System.currentTimeMillis() / 1000

                // Insert show
                val show = PodcastShow(
                    feedUrl = feedUrl,
                    title = parsed.title,
                    author = parsed.author,
                    description = parsed.description,
                    artworkUrl = parsed.artworkUrl,
                    categories = parsed.categories.joinToString(","),
                    language = parsed.language,
                    explicit = parsed.explicit,
                    websiteUrl = parsed.websiteUrl,
                    copyright = parsed.copyright,
                    lastRefreshed = now,
                    episodeCount = parsed.episodes.size,
                    isSubscribed = true,
                    createdAt = now,
                    updatedAt = now
                )
                val showId = showDao.insert(show)

                // Insert episodes
                val episodesToInsert = parsed.episodes.map { item ->
                    PodcastEpisode(
                        showId = showId,
                        guid = item.guid,
                        title = item.title,
                        description = item.description,
                        pubDate = item.pubDate,
                        durationMs = item.durationMs,
                        enclosureUrl = item.enclosureUrl,
                        enclosureType = item.enclosureType,
                        enclosureSize = item.enclosureSize,
                        artworkUrl = item.artworkUrl,
                        season = item.season,
                        episode = item.episode,
                        episodeType = item.episodeType,
                        chapters = item.chaptersJson,
                        transcriptUrl = item.transcriptUrl,
                        createdAt = now,
                        updatedAt = now
                    )
                }
                if (episodesToInsert.isNotEmpty()) {
                    episodeDao.insertAll(episodesToInsert)
                }

                Result.Success(showDao.getByIdSync(showId)!!)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun unsubscribe(showId: Long) {
        showDao.setSubscribed(showId, false, System.currentTimeMillis() / 1000)
    }

    override suspend fun refreshShow(showId: Long): RefreshResult {
        return withContext(Dispatchers.IO) {
            val show = showDao.getByIdSync(showId) ?: return@withContext RefreshResult(showId, 0, 0, "Show not found")
            val now = System.currentTimeMillis() / 1000

            try {
                val parseResult = feedParser.parseFeed(show.feedUrl)
                if (parseResult.isFailure) {
                    return@withContext RefreshResult(showId, 0, 0, parseResult.exceptionOrNull()?.message)
                }

                val parsed = parseResult.getOrThrow()
                var newEpisodes = 0
                var updatedEpisodes = 0

                // Build guid map for existing episodes
                val existingEpisodes = episodeDao.getByShowSync(showId)
                val existingGuidMap = existingEpisodes.associateBy { it.guid }

                val episodesToInsert = mutableListOf<PodcastEpisode>()
                val episodesToUpdate = mutableListOf<PodcastEpisode>()

                for (item in parsed.episodes) {
                    val existing = existingGuidMap[item.guid]
                    if (existing == null) {
                        episodesToInsert.add(PodcastEpisode(
                            showId = showId,
                            guid = item.guid,
                            title = item.title,
                            description = item.description,
                            pubDate = item.pubDate,
                            durationMs = item.durationMs,
                            enclosureUrl = item.enclosureUrl,
                            enclosureType = item.enclosureType,
                            enclosureSize = item.enclosureSize,
                            artworkUrl = item.artworkUrl,
                            season = item.season,
                            episode = item.episode,
                            episodeType = item.episodeType,
                            chapters = item.chaptersJson,
                            transcriptUrl = item.transcriptUrl,
                            createdAt = now,
                            updatedAt = now
                        ))
                        newEpisodes++
                    } else {
                        // Check if episode was updated
                        if (item.pubDate != null && item.pubDate != existing.pubDate ||
                            item.title != existing.title ||
                            item.description != existing.description) {
                            episodesToUpdate.add(existing.copy(
                                title = item.title,
                                description = item.description,
                                pubDate = item.pubDate,
                                durationMs = item.durationMs,
                                enclosureUrl = item.enclosureUrl,
                                enclosureType = item.enclosureType,
                                enclosureSize = item.enclosureSize,
                                artworkUrl = item.artworkUrl,
                                season = item.season,
                                episode = item.episode,
                                episodeType = item.episodeType,
                                chapters = item.chaptersJson,
                                transcriptUrl = item.transcriptUrl,
                                updatedAt = now
                            ))
                            updatedEpisodes++
                        }
                    }
                }

                if (episodesToInsert.isNotEmpty()) {
                    episodeDao.insertAll(episodesToInsert)
                }
                if (episodesToUpdate.isNotEmpty()) {
                    episodeDao.updateAll(episodesToUpdate)
                }

                // Update show
                showDao.updateEpisodeCount(showId, parsed.episodes.size, now)
                showDao.update(show.copy(lastRefreshed = now, updatedAt = now))

                RefreshResult(showId, newEpisodes, updatedEpisodes, null)
            } catch (e: Exception) {
                RefreshResult(showId, 0, 0, e.message)
            }
        }
    }

    override suspend fun refreshAllSubscribed(): List<RefreshResult> {
        val shows = showDao.getSubscribedSync()
        return shows.map { refreshShow(it.id) }
    }

    override suspend fun updateShowSettings(showId: Long, settings: ShowSettings) {
        val now = System.currentTimeMillis() / 1000
        showDao.setAutoDownload(showId, settings.autoDownload, now)
        showDao.setRetentionPolicy(showId, settings.keepUnplayed, settings.keepLastN, now)
        showDao.setPlaybackSettings(showId, settings.skipSilence, settings.playbackSpeed, now)
    }

    override suspend fun importOpml(opmlContent: String): Int {
        // TODO: Implement OPML parsing
        return 0
    }

    override suspend fun exportOpml(): String {
        // TODO: Implement OPML export
        return ""
    }

    // ==================== Episodes ====================
    override fun getEpisodes(showId: Long, filter: EpisodeFilter): Flow<List<PodcastEpisode>> = when (filter) {
        EpisodeFilter.ALL -> episodeDao.getByShow(showId)
        EpisodeFilter.DOWNLOADED -> episodeDao.getDownloadedByShow(showId)
        EpisodeFilter.UNPLAYED -> episodeDao.getUnplayedByShow(showId)
        EpisodeFilter.NEW -> episodeDao.getByShow(showId) // Filter in UI for now
    }

    override suspend fun getEpisode(id: Long): PodcastEpisode? = episodeDao.getById(id)

    override fun getAllDownloadedEpisodes(): Flow<List<PodcastEpisode>> = episodeDao.getAllDownloaded()

    override suspend fun markPlayed(episodeId: Long, position: Long) {
        episodeDao.markPlayed(episodeId, position, System.currentTimeMillis() / 1000)
    }

    override suspend fun updatePlaybackPosition(episodeId: Long, position: Long) {
        episodeDao.updatePlaybackPosition(episodeId, position, System.currentTimeMillis() / 1000)
    }

    override suspend fun toggleDownload(episodeId: Long, quality: String) {
        // TODO: Implement download toggling via DownloadRepository
    }

    override suspend fun setDownloadPriority(episodeId: Long, priority: Int) {
        episodeDao.setDownloadPriority(episodeId, priority)
    }
}
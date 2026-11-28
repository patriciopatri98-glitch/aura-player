package com.auraplayer.data.network

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.*
import kotlinx.coroutines.*
import kotlinx.serialization.*
import kotlinx.serialization.json.*
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// =============================================================================
// Feed Models (Internal Parsing)
// =============================================================================

sealed class Feed {
    data class Rss(
        val title: String,
        val description: String?,
        val link: String?,
        val imageUrl: String?,
        val author: String?,
        val language: String?,
        val copyright: String?,
        val categories: List<String>,
        val explicit: Boolean,
        val items: List<FeedItem>
    ) : Feed()

    data class Atom(
        val title: String,
        val subtitle: String?,
        val links: List<AtomLink>,
        val author: String?,
        val id: String?,
        val updated: String?,
        val entries: List<FeedItem>
    ) : Feed()

    data class JsonFeed(
        val version: String,
        val title: String,
        val description: String?,
        val homePageUrl: String?,
        val feedUrl: String?,
        val author: JsonFeedAuthor?,
        val language: String?,
        val artworkUrl: String?,
        val items: List<FeedItem>
    ) : Feed()

    data class FeedItem(
        val guid: String,
        val title: String,
        val description: String?,
        val link: String?,
        val pubDate: Long?,
        val durationMs: Long?,
        val enclosureUrl: String?,
        val enclosureType: String?,
        val enclosureSize: Long?,
        val artworkUrl: String?,
        val season: Int?,
        val episode: Int?,
        val episodeType: String?,
        val chaptersJson: String?,
        val transcriptUrl: String?
    )

    data class AtomLink(
        val href: String,
        val rel: String?,
        val type: String?
    )

    data class JsonFeedAuthor(
        val name: String?,
        val url: String?,
        val avatar: String?
    )
}

data class ParsedFeed(
    val title: String,
    val description: String?,
    val author: String?,
    val artworkUrl: String?,
    val categories: List<String>,
    val language: String?,
    val explicit: Boolean,
    val websiteUrl: String?,
    val copyright: String?,
    val episodes: List<Feed.FeedItem>
)

// =============================================================================
// Feed Parser
// =============================================================================

class FeedParser {

    private val httpClient = HttpClient(CIO) {
        install(Logging) {
            level = LogLevel.NONE
        }
        install(ContentNegotiation) {
            json()
        }
        expectSuccess = false
    }

    suspend fun parseFeed(feedUrl: String): Result<ParsedFeed> {
        return try {
            val response = httpClient.get<HttpResponse>(feedUrl) {
                followRedirects = true
            }

            if (response.status.isSuccess()) {
                val content = response.readText()
                val contentType = response.headers.contentType()?.toString().lowercase() ?: ""

                return when {
                    contentType.contains("json") || content.trim().startsWith("{") ->
                        parseJsonFeed(content)
                    contentType.contains("xml") || content.trim().startsWith("<") ->
                        parseXmlFeed(content)
                    else ->
                        // Try to detect by content
                        if (content.trim().startsWith("{")) parseJsonFeed(content)
                        else parseXmlFeed(content)
                }
            } else {
                Result.failure(Exception("HTTP ${response.status.value}: ${response.status.description}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseXmlFeed(xmlContent: String): Result<ParsedFeed> {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xmlContent))

            var eventType = parser.eventType
            var feedTitle = ""
            var feedDescription: String? = null
            var feedAuthor: String? = null
            var feedArtworkUrl: String? = null
            var feedCategories = mutableListOf<String>()
            var feedLanguage: String? = null
            var feedExplicit = false
            var feedWebsiteUrl: String? = null
            var feedCopyright: String? = null
            val episodes = mutableListOf<Feed.FeedItem>()

            var currentItem: MutableFeedItem? = null
            var currentText = ""
            var inItem = false
            var isRss = false
            var isAtom = false

            while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                val tagName = parser.name?.lowercase() ?: ""

                when (eventType) {
                    org.xmlpull.v1.XmlPullParser.START_TAG -> {
                        when (tagName) {
                            "rss" -> isRss = true
                            "feed" -> isAtom = true
                            "item", "entry" -> {
                                inItem = true
                                currentItem = MutableFeedItem()
                            }
                            "title" -> {}
                            "description", "summary", "subtitle", "content" -> {}
                            "author", "itunes:author", "dc:creator" -> {}
                            "link" -> {
                                if (inItem && currentItem != null) {
                                    val href = parser.getAttributeValue(null, "href")
                                    val rel = parser.getAttributeValue(null, "rel")
                                    val type = parser.getAttributeValue(null, "type")
                                    if (href != null && (rel == "enclosure" || type?.startsWith("audio/") == true)) {
                                        currentItem!!.enclosureUrl = href
                                        currentItem!!.enclosureType = type
                                    } else if (href != null && currentItem!!.link == null) {
                                        currentItem!!.link = href
                                    }
                                } else if (!inItem) {
                                    val href = parser.getAttributeValue(null, "href")
                                    val rel = parser.getAttributeValue(null, "rel")
                                    if (href != null && (rel == "self" || rel == "alternate" || rel == null)) {
                                        feedWebsiteUrl = href
                                    }
                                }
                            }
                            "enclosure" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.enclosureUrl = parser.getAttributeValue(null, "url")
                                    currentItem.enclosureType = parser.getAttributeValue(null, "type")
                                    val sizeStr = parser.getAttributeValue(null, "length")
                                    if (sizeStr != null) currentItem.enclosureSize = sizeStr.toLongOrNull()
                                }
                            }
                            "itunes:image", "image" -> {
                                val href = parser.getAttributeValue(null, "href") ?: parser.getAttributeValue(null, "url")
                                if (href != null) {
                                    if (inItem && currentItem != null) {
                                        currentItem.artworkUrl = href
                                    } else if (!inItem) {
                                        feedArtworkUrl = href
                                    }
                                }
                            }
                            "category", "itunes:category" -> {
                                val text = parser.nextText().trim()
                                if (text.isNotEmpty()) feedCategories.add(text)
                            }
                            "language" -> {}
                            "itunes:explicit" -> {}
                            "copyright" -> {}
                            "pubDate", "published", "updated", "dc:date" -> {}
                            "guid", "id" -> {}
                            "itunes:duration" -> {}
                            "itunes:season" -> {}
                            "itunes:episode" -> {}
                            "itunes:episodetype" -> {}
                            "psc:chapters", "chapters" -> {}
                            "transcript", "podcast:transcript" -> {}
                        }
                    }
                    org.xmlpull.v1.XmlPullParser.TEXT -> {
                        currentText = parser.text
                    }
                    org.xmlpull.v1.XmlPullParser.END_TAG -> {
                        when (tagName) {
                            "title" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.title = currentText.trim()
                                } else {
                                    feedTitle = currentText.trim()
                                }
                            }
                            "description", "summary", "subtitle", "content" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.description = currentText.trim()
                                } else {
                                    feedDescription = currentText.trim()
                                }
                            }
                            "author", "itunes:author", "dc:creator" -> {
                                if (inItem && currentItem != null) {
                                    // Item author (less common)
                                } else {
                                    feedAuthor = currentText.trim()
                                }
                            }
                            "link" -> {
                                if (!inItem && currentItem == null && feedWebsiteUrl == null) {
                                    // Already handled in START_TAG for Atom
                                }
                            }
                            "language" -> feedLanguage = currentText.trim()
                            "itunes:explicit" -> feedExplicit = currentText.trim().lowercase() == "true" || currentText.trim() == "yes"
                            "copyright" -> feedCopyright = currentText.trim()
                            "pubDate", "published", "updated", "dc:date" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.pubDate = parseDate(currentText.trim())
                                }
                            }
                            "guid", "id" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.guid = currentText.trim()
                                }
                            }
                            "itunes:duration" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.durationMs = parseDuration(currentText.trim())
                                }
                            }
                            "itunes:season" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.season = currentText.trim().toIntOrNull()
                                }
                            }
                            "itunes:episode" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.episode = currentText.trim().toIntOrNull()
                                }
                            }
                            "itunes:episodetype" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.episodeType = currentText.trim()
                                }
                            }
                            "psc:chapters", "chapters" -> {
                                if (inItem && currentItem != null) {
                                    currentItem.chaptersJson = currentText.trim()
                                }
                            }
                            "transcript", "podcast:transcript" -> {
                                if (inItem && currentItem != null) {
                                    val url = parser.getAttributeValue(null, "url") ?: currentText.trim()
                                    if (url.isNotEmpty()) currentItem.transcriptUrl = url
                                }
                            }
                            "item", "entry" -> {
                                if (currentItem != null && currentItem.guid.isNotEmpty() && currentItem.title.isNotEmpty()) {
                                    episodes.add(currentItem.toFeedItem())
                                }
                                inItem = false
                                currentItem = null
                            }
                        }
                    }
                }
                eventType = parser.next()
            }

            Result.success(ParsedFeed(
                title = feedTitle,
                description = feedDescription,
                author = feedAuthor,
                artworkUrl = feedArtworkUrl,
                categories = feedCategories,
                language = feedLanguage,
                explicit = feedExplicit,
                websiteUrl = feedWebsiteUrl,
                copyright = feedCopyright,
                episodes = episodes
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseJsonFeed(jsonContent: String): Result<ParsedFeed> {
        return try {
            val json = Json { ignoreUnknownKeys = true }
            val jsonFeed = json.decodeFromString<JsonFeedWrapper>(jsonContent)

            val episodes = jsonFeed.items.map { item ->
                Feed.FeedItem(
                    guid = item.id ?: item.url ?: item.title,
                    title = item.title,
                    description = item.content_html ?: item.content_text ?: item.summary,
                    link = item.url,
                    pubDate = parseDate(item.date_published ?: item.date_modified ?: ""),
                    durationMs = item.duration?.toLong(),
                    enclosureUrl = item.attachments?.firstOrNull { it.mime_type?.startsWith("audio/") == true }?.url,
                    enclosureType = item.attachments?.firstOrNull { it.mime_type?.startsWith("audio/") == true }?.mime_type,
                    enclosureSize = item.attachments?.firstOrNull { it.mime_type?.startsWith("audio/") == true }?.size_in_bytes?.toLong(),
                    artworkUrl = item.image ?: jsonFeed.artwork_url,
                    season = item.season?.number?.toInt(),
                    episode = item.season?.number?.toInt(),
                    episodeType = null,
                    chaptersJson = null,
                    transcriptUrl = null
                )
            }

            Result.success(ParsedFeed(
                title = jsonFeed.title,
                description = jsonFeed.description,
                author = jsonFeed.author?.name,
                artworkUrl = jsonFeed.artwork_url ?: jsonFeed.icon,
                categories = jsonFeed.categories ?: emptyList(),
                language = jsonFeed.language,
                explicit = false,
                websiteUrl = jsonFeed.home_page_url,
                copyright = null,
                episodes = episodes
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseDate(dateStr: String): Long? {
        if (dateStr.isBlank()) return null
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd",
            "dd MMM yyyy HH:mm:ss Z",
            "MMM dd, yyyy"
        )
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                return sdf.parse(dateStr).time
            } catch (e: Exception) {
                // Try next format
            }
        }
        return null
    }

    private fun parseDuration(durationStr: String): Long? {
        // Handle formats like "HH:MM:SS", "MM:SS", "SSSS", "1h30m"
        return try {
            if (durationStr.contains(":")) {
                val parts = durationStr.split(":").map { it.toLong() }
                when (parts.size) {
                    3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]) * 1000
                    2 -> (parts[0] * 60 + parts[1]) * 1000
                    else -> parts[0] * 1000
                }
            } else if (durationStr.matches(Regex("^\\d+[hms]"))) {
                // Parse ISO 8601 duration like "PT1H30M"
                var totalSeconds = 0L
                val regex = Regex("(\\d+)([hms])")
                regex.findAll(durationStr).forEach { match ->
                    val value = match.groupValues[1].toLong()
                    val unit = match.groupValues[2]
                    totalSeconds += when (unit) {
                        "h" -> value * 3600
                        "m" -> value * 60
                        "s" -> value
                        else -> 0
                    }
                }
                totalSeconds * 1000
            } else {
                durationStr.toLong() * 1000 // Assume seconds
            }
        } catch (e: Exception) {
            null
        }
    }

    fun close() {
        httpClient.close()
    }
}

// =============================================================================
// Mutable Feed Item (for parsing)
// =============================================================================

class MutableFeedItem {
    var guid = ""
    var title = ""
    var description: String? = null
    var link: String? = null
    var pubDate: Long? = null
    var durationMs: Long? = null
    var enclosureUrl: String? = null
    var enclosureType: String? = null
    var enclosureSize: Long? = null
    var artworkUrl: String? = null
    var season: Int? = null
    var episode: Int? = null
    var episodeType: String? = null
    var chaptersJson: String? = null
    var transcriptUrl: String? = null

    fun toFeedItem(): Feed.FeedItem = Feed.FeedItem(
        guid = guid,
        title = title,
        description = description,
        link = link,
        pubDate = pubDate,
        durationMs = durationMs,
        enclosureUrl = enclosureUrl,
        enclosureType = enclosureType,
        enclosureSize = enclosureSize,
        artworkUrl = artworkUrl,
        season = season,
        episode = episode,
        episodeType = episodeType,
        chaptersJson = chaptersJson,
        transcriptUrl = transcriptUrl
    )
}

// =============================================================================
// JSON Feed Models (for kotlinx.serialization)
// =============================================================================

@Serializable
data class JsonFeedWrapper(
    val version: String = "https://jsonfeed.org/version/1",
    val title: String,
    val description: String? = null,
    val home_page_url: String? = null,
    val feed_url: String? = null,
    val author: JsonFeedAuthorWrapper? = null,
    val language: String? = null,
    val artwork_url: String? = null,
    val icon: String? = null,
    val categories: List<String>? = null,
    val items: List<JsonFeedItem> = emptyList()
)

@Serializable
data class JsonFeedAuthorWrapper(
    val name: String? = null,
    val url: String? = null,
    val avatar: String? = null
)

@Serializable
data class JsonFeedItem(
    val id: String,
    val title: String,
    val url: String? = null,
    val content_html: String? = null,
    val content_text: String? = null,
    val summary: String? = null,
    val date_published: String? = null,
    val date_modified: String? = null,
    val duration: Int? = null,
    val image: String? = null,
    val banner_image: String? = null,
    val season: JsonFeedSeason? = null,
    val attachments: List<JsonFeedAttachment>? = null
)

@Serializable
data class JsonFeedSeason(
    val number: Int? = null,
    val name: String? = null
)

@Serializable
data class JsonFeedAttachment(
    val url: String,
    val mime_type: String? = null,
    val title: String? = null,
    val size_in_bytes: Long? = null,
    val duration_in_seconds: Int? = null
)
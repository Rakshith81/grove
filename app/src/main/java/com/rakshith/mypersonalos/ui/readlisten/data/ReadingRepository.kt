package com.rakshith.mypersonalos.ui.readlisten.data

import android.content.Context
import com.rakshith.mypersonalos.AppPreferences
import com.rakshith.mypersonalos.ui.readlisten.READING_KIND_NEWS
import com.rakshith.mypersonalos.ui.readlisten.READING_KIND_PODCAST
import com.rakshith.mypersonalos.ui.readlisten.RssParser
import java.net.URI
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

data class ReadingRefreshResult(
    val attempted: Int,
    val succeeded: Int,
    val failed: Int,
    val failures: List<String>
)

class ReadingRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao = ReadingDatabase.get(appContext).readingDao()
    private val preferences = AppPreferences(appContext)
    private val fetcher = FeedFetcher()

    fun observeSources() = dao.observeSources()
    fun observeItems() = dao.observeItems()
    suspend fun allSources(): List<ReadingSourceEntity> = dao.getAllSources()
    suspend fun lastFetchedAtMillis(): Long? = dao.lastFetchedAtMillis()

    suspend fun ensureSeeded() {
        if (!preferences.readingSeeded) {
            if (dao.sourceCount() == 0) dao.saveSources(ReadingDefaults.sources)
            preferences.readingSeeded = true
        }
    }

    suspend fun refreshAll(): ReadingRefreshResult = coroutineScope {
        val sources = dao.getEnabledSources()
        if (sources.isEmpty()) return@coroutineScope ReadingRefreshResult(0, 0, 0, emptyList())
        val gate = Semaphore(4)
        val results = sources.map { source ->
            async { gate.withPermit { refreshSourceInternal(source) } }
        }.awaitAll()
        val failures = results.mapNotNull { it.second }
        ReadingRefreshResult(
            attempted = sources.size,
            succeeded = results.count { it.second == null },
            failed = failures.size,
            failures = failures
        )
    }

    suspend fun refreshSource(sourceId: String): Result<Int> = runCatching {
        val source = dao.getAllSources().firstOrNull { it.id == sourceId }
            ?: error("That feed no longer exists.")
        val (count, error) = refreshSourceInternal(source)
        if (error != null) error(error)
        count
    }

    private suspend fun refreshSourceInternal(source: ReadingSourceEntity): Pair<Int, String?> {
        val startedAt = System.currentTimeMillis()
        return try {
            val xml = fetcher.fetch(source.url)
            val parsed = RssParser.parse(xml, source.url, source.id)
            val now = System.currentTimeMillis()
            val parsedItems = parsed.items
                .filter { if (source.kind == READING_KIND_PODCAST) it.audioUrl != null else true }
                .ifEmpty { error("No readable items were found in this feed.") }

            val ids = parsedItems.map { it.id }
            val existing = if (ids.isEmpty()) emptyList() else dao.getItemsByIds(ids)
            val existingById = existing.associateBy { it.id }
            val entities = parsedItems.map { item ->
                val old = existingById[item.id]
                ReadingItemEntity(
                    id = item.id,
                    sourceId = source.id,
                    sourceTitle = source.title,
                    kind = source.kind,
                    title = item.title,
                    link = item.link.ifBlank { source.url },
                    summary = item.summary,
                    imageUrl = item.imageUrl,
                    audioUrl = item.audioUrl,
                    durationSeconds = item.durationSeconds,
                    publishedAtMillis = if (item.publishedAtMillis > 0L) item.publishedAtMillis else now,
                    topics = source.topics,
                    isRead = old?.isRead ?: false,
                    isSaved = old?.isSaved ?: false,
                    isHidden = old?.isHidden ?: false,
                    listenedMillis = old?.listenedMillis ?: 0L
                )
            }
            // Hot files removed from the server will not be deleted from the cache
            // immediately; saved items always survive pruning.
            dao.saveItems(entities)
            dao.pruneSourceOlderThan(source.id, now - TimeUnit.DAYS.toMillis(45))
            dao.saveSource(
                source.copy(
                    lastFetchedAtMillis = startedAt,
                    lastError = null
                )
            )
            entities.size to null
        } catch (error: Throwable) {
            val message = friendlyError(error)
            runCatching {
                dao.saveSource(source.copy(lastFetchedAtMillis = startedAt, lastError = message))
            }
            0 to message
        }
    }

    suspend fun addSource(rawUrl: String, kind: String, rawTitle: String): ReadingSourceEntity {
        val url = normalizeFeedUrl(rawUrl)
        val title = rawTitle.trim().ifBlank {
            runCatching { URI(url).host.orEmpty().removePrefix("www.") }.getOrDefault("Custom feed")
                .replaceFirstChar { it.uppercase() }
        }
        val existing = dao.getAllSources()
        require(existing.none { it.url.equals(url, ignoreCase = true) }) { "That feed is already in your list." }
        val source = ReadingSourceEntity(
            id = "custom-${UUID.randomUUID()}",
            title = title.take(80),
            url = url,
            kind = if (kind == READING_KIND_PODCAST) READING_KIND_PODCAST else READING_KIND_NEWS,
            topics = if (kind == READING_KIND_PODCAST) "world" else "world,india",
            isEnabled = true,
            isBuiltIn = false,
            sortOrder = 100 + existing.size
        )
        dao.saveSource(source)
        return source
    }

    suspend fun deleteSource(source: ReadingSourceEntity) {
        if (source.isBuiltIn) {
            dao.setSourceEnabled(source.id, false)
        } else {
            dao.deleteItemsForSource(source.id)
            dao.deleteSource(source.id)
        }
    }

    suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) {
        dao.setSourceEnabled(sourceId, enabled)
    }

    suspend fun markRead(itemId: String) = dao.markRead(itemId)
    suspend fun setSaved(itemId: String, saved: Boolean) = dao.setSaved(itemId, saved)
    suspend fun hide(itemId: String) = dao.hide(itemId)
    suspend fun setListenedPosition(itemId: String, positionMillis: Long) =
        dao.setListenedPosition(itemId, positionMillis)

    suspend fun getItem(itemId: String): ReadingItemEntity? = dao.getItem(itemId)

    fun followedTopics(): Set<String> = preferences.readingTopics
    fun saveFollowedTopics(topics: Set<String>) {
        preferences.readingTopics = topics
    }

    private fun friendlyError(error: Throwable): String {
        val raw = error.message.orEmpty()
        return when {
            raw.contains("HTTP 404") -> "Feed not found (404)."
            raw.contains("HTTP 403") -> "The publisher blocked this feed request (403)."
            raw.contains("Unable to resolve host", true) ||
                raw.contains("Failed to connect", true) ||
                raw.contains("timeout", true) ||
                raw.contains("timed out", true) -> "Could not connect. Check your internet connection."
            raw.isNotBlank() -> raw.take(140)
            else -> "Could not refresh this feed."
        }
    }

    companion object {
        fun normalizeFeedUrl(raw: String): String {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "Enter a feed URL." }
            val uri = runCatching { URI(trimmed) }.getOrElse { error("That doesn't look like a valid URL.") }
            require(uri.scheme.equals("https", ignoreCase = true)) { "Use an https:// feed URL." }
            require(!uri.host.isNullOrBlank()) { "That doesn't look like a valid URL." }
            return uri.toString()
        }
    }
}

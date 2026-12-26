package com.rakshith.mypersonalos.ui.arena

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.rakshith.mypersonalos.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

object ArenaEndpoints {
    const val CRICKET_RSS = "https://www.espncricinfo.com/rss/livescores.xml"
    const val F1_NEXT = "https://api.jolpi.ca/ergast/f1/current/next.json"
    const val F1_LAST = "https://api.jolpi.ca/ergast/f1/current/last/results.json"
    const val F1_DRIVERS = "https://api.jolpi.ca/ergast/f1/current/driverStandings.json"
    const val F1_CONSTRUCTORS = "https://api.jolpi.ca/ergast/f1/current/constructorStandings.json"
    const val F1_NEWS_RSS = "https://www.formula1.com/en/latest/all.xml"
}

private const val RSS_ACCEPT = "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.1"
private const val JSON_ACCEPT = "application/json, */*;q=0.5"

/** Small public-feed HTTP client. No proxy, no account, no API key, no analytics. */
class ArenaFetcher(
    private val client: OkHttpClient = defaultClient()
) {
    suspend fun fetch(url: String, accept: String): String = withContext(Dispatchers.IO) {
        require(url.startsWith("https://")) { "Only https:// feeds are supported." }
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", arenaUserAgent(BuildConfig.VERSION_NAME))
            .header("Accept", accept)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("The feed returned HTTP ${response.code}.")
            }
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) throw IOException("The feed was empty.")
            body.take(MAX_BODY_CHARS)
        }
    }

    companion object {
        private const val MAX_BODY_CHARS = 2_000_000

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .callTimeout(35, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}

/** Last successful public-feed response, stored privately on this phone. */
class ArenaCache(context: Context) {
    data class Entry(val body: String, val at: Long)

    private val prefs = context.applicationContext
        .getSharedPreferences("arena_cache", Context.MODE_PRIVATE)

    fun get(key: String): Entry? {
        val body = prefs.getString("${key}_body", null) ?: return null
        val at = prefs.getLong("${key}_at", 0L)
        if (body.isBlank() || at <= 0L) return null
        return Entry(body = body, at = at)
    }

    fun put(key: String, body: String, at: Long) {
        prefs.edit()
            .putString("${key}_body", body)
            .putLong("${key}_at", at)
            .apply()
    }
}

data class ArenaFeedData(
    val cricket: List<CricketMatch> = emptyList(),
    val cricketFetchedAt: Long? = null,
    val cricketError: String? = null,
    val cricketFromCache: Boolean = false,
    val f1: F1Snapshot? = null,
    val f1FetchedAt: Long? = null,
    val f1Error: String? = null,
    val f1FromCache: Boolean = false,
    /** True when at least one feed returned a fresh network response on this pass. */
    val anyFresh: Boolean = false
)

/**
 * Loads cricket and F1 from public feeds when Arena opens or the user
 * refreshes, falling back to the last cached response when offline.
 */
class ArenaRepository(
    context: Context,
    private val fetcher: ArenaFetcher = ArenaFetcher()
) {
    private val appContext = context.applicationContext
    private val cache = ArenaCache(appContext)

    suspend fun loadCached(): ArenaFeedData? = withContext(Dispatchers.IO) {
        val cricketEntry = cache.get(KEY_CRICKET)
        val cricket = cricketEntry?.let { entry ->
            runCatching { CricketParser.parseFeed(entry.body) }.getOrNull()
        }

        val nextEntry = cache.get(KEY_NEXT)
        val lastEntry = cache.get(KEY_LAST)
        val driversEntry = cache.get(KEY_DRIVERS)
        val constructorsEntry = cache.get(KEY_CONSTRUCTORS)
        val newsEntry = cache.get(KEY_NEWS)
        val entries = listOf(nextEntry, lastEntry, driversEntry, constructorsEntry, newsEntry)
        val f1 = if (entries.any { it != null }) {
            val next = parseNextOrNull(nextEntry?.body)
            val last = lastEntry?.body?.let { runCatching { F1Parser.parseLastRace(it) }.getOrNull() }
            val drivers = driversEntry?.body
                ?.let { runCatching { F1Parser.parseDriverStandings(it) }.getOrNull() }
                .orEmpty()
            val constructors = constructorsEntry?.body
                ?.let { runCatching { F1Parser.parseConstructorStandings(it) }.getOrNull() }
                .orEmpty()
            val news = newsEntry?.body
                ?.let { runCatching { F1Parser.parseNews(it) }.getOrNull() }
                .orEmpty()
            F1Snapshot(
                season = last?.season ?: next?.season,
                round = next?.round ?: last?.round,
                nextRace = next,
                lastRace = last,
                drivers = drivers,
                constructors = constructors,
                news = news
            )
        } else {
            null
        }

        if (cricket == null && f1 == null) return@withContext null
        ArenaFeedData(
            cricket = cricket.orEmpty(),
            cricketFetchedAt = if (cricket != null) cricketEntry?.at else null,
            cricketFromCache = cricket != null,
            f1 = f1,
            f1FetchedAt = entries.mapNotNull { it?.at }.minOrNull(),
            f1FromCache = f1 != null,
            anyFresh = false
        )
    }

    suspend fun refresh(): ArenaFeedData = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()

        val cricketFeed = loadFeed(KEY_CRICKET, ArenaEndpoints.CRICKET_RSS, RSS_ACCEPT, now)
        val cricketParsed = cricketFeed.body?.let { runCatching { CricketParser.parseFeed(it) } }
        val cricket = cricketParsed?.getOrNull()
        val cricketError = when {
            cricketFeed.failed && cricket != null ->
                "Offline or feed unavailable · showing saved cricket scores"
            cricketFeed.failed ->
                "Couldn't load cricket scores. Check your connection and pull to refresh."
            cricketParsed?.isFailure == true ->
                "Couldn't read the cricket feed. Pull to refresh."
            else -> null
        }

        val (nextFeed, lastFeed, driversFeed, constructorsFeed, newsFeed) = coroutineScope {
            val next = async { loadFeed(KEY_NEXT, ArenaEndpoints.F1_NEXT, JSON_ACCEPT, now) }
            val last = async { loadFeed(KEY_LAST, ArenaEndpoints.F1_LAST, JSON_ACCEPT, now) }
            val drivers = async { loadFeed(KEY_DRIVERS, ArenaEndpoints.F1_DRIVERS, JSON_ACCEPT, now) }
            val constructors = async {
                loadFeed(KEY_CONSTRUCTORS, ArenaEndpoints.F1_CONSTRUCTORS, JSON_ACCEPT, now)
            }
            val news = async { loadFeed(KEY_NEWS, ArenaEndpoints.F1_NEWS_RSS, RSS_ACCEPT, now) }
            F1Feeds(
                next = next.await(),
                last = last.await(),
                drivers = drivers.await(),
                constructors = constructors.await(),
                news = news.await()
            )
        }

        val nextParsed = nextFeed.body?.let { runCatching { F1Parser.parseNext(it) } }
        val lastParsed = lastFeed.body?.let { runCatching { F1Parser.parseLastRace(it) } }
        val driversParsed = driversFeed.body?.let { runCatching { F1Parser.parseDriverStandings(it) } }
        val constructorsParsed = constructorsFeed.body
            ?.let { runCatching { F1Parser.parseConstructorStandings(it) } }
        val newsParsed = newsFeed.body?.let { runCatching { F1Parser.parseNews(it) } }

        val nextRace = nextParsed?.getOrNull()
        val lastRace = lastParsed?.getOrNull()
        val drivers = driversParsed?.getOrNull().orEmpty()
        val constructors = constructorsParsed?.getOrNull().orEmpty()
        val news = newsParsed?.getOrNull().orEmpty()

        val anyBody = listOf(nextFeed, lastFeed, driversFeed, constructorsFeed, newsFeed)
            .any { it.body != null }
        val f1 = if (anyBody) {
            F1Snapshot(
                season = lastRace?.season ?: nextRace?.season,
                round = nextRace?.round ?: lastRace?.round,
                nextRace = nextRace,
                lastRace = lastRace,
                drivers = drivers,
                constructors = constructors,
                news = news
            )
        } else {
            null
        }

        val anyFeedProblem = listOf(nextFeed, lastFeed, driversFeed, constructorsFeed, newsFeed)
            .any { it.failed } ||
            listOf(nextParsed, lastParsed, driversParsed, constructorsParsed, newsParsed)
                .any { it?.isFailure == true }
        // "Saved copy" means the displayed content actually includes cached feed bodies.
        val cricketFromCache = cricket != null && cricketFeed.fromCache
        val f1FromCache = f1 != null && listOf(nextFeed, lastFeed, driversFeed, constructorsFeed, newsFeed)
            .any { it.body != null && it.fromCache }
        val anyFresh = listOf(cricketFeed, nextFeed, lastFeed, driversFeed, constructorsFeed, newsFeed)
            .any { it.body != null && !it.fromCache && !it.failed }
        val f1Error = when {
            anyFeedProblem && f1 != null && !f1FromCache ->
                "Some F1 feeds couldn't refresh; showing available data"
            anyFeedProblem && f1 != null ->
                "Offline or feed issue · showing saved Formula 1 data"
            anyFeedProblem ->
                "Couldn't load Formula 1 updates. Check your connection and pull to refresh."
            else -> null
        }
        val f1Timestamps = listOf(nextFeed, lastFeed, driversFeed, constructorsFeed, newsFeed)
            .filter { it.body != null }
            .mapNotNull { it.at }
        val f1FetchedAt = if (f1 != null) f1Timestamps.minOrNull() else null

        ArenaFeedData(
            cricket = cricket.orEmpty(),
            cricketFetchedAt = if (cricket != null) cricketFeed.at else null,
            cricketError = cricketError,
            cricketFromCache = cricketFromCache,
            f1 = f1,
            f1FetchedAt = f1FetchedAt,
            f1Error = f1Error,
            f1FromCache = f1FromCache,
            anyFresh = anyFresh
        )
    }

    private data class F1Feeds(
        val next: FeedResult,
        val last: FeedResult,
        val drivers: FeedResult,
        val constructors: FeedResult,
        val news: FeedResult
    )

    private data class FeedResult(
        val body: String?,
        val at: Long?,
        val fromCache: Boolean,
        val failed: Boolean
    )

    private suspend fun loadFeed(
        key: String,
        url: String,
        accept: String,
        now: Long
    ): FeedResult {
        if (isOnline()) {
            try {
                val body = fetcher.fetch(url, accept)
                cache.put(key, body, now)
                return FeedResult(body = body, at = now, fromCache = false, failed = false)
            } catch (_: Exception) {
                // Fall through to the last cached copy, if there is one.
            }
        }
        val cached = cache.get(key)
        return FeedResult(
            body = cached?.body,
            at = cached?.at,
            fromCache = cached != null,
            failed = true
        )
    }

    private fun parseNextOrNull(body: String?): F1Race? =
        body?.let { runCatching { F1Parser.parseNext(it) }.getOrNull() }

    private fun isOnline(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return true
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private companion object {
        const val KEY_CRICKET = "cricket_rss"
        const val KEY_NEXT = "f1_next"
        const val KEY_LAST = "f1_last_results"
        const val KEY_DRIVERS = "f1_driver_standings"
        const val KEY_CONSTRUCTORS = "f1_constructor_standings"
        const val KEY_NEWS = "f1_news"
    }
}

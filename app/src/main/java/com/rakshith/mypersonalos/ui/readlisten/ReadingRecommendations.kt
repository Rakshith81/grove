package com.rakshith.mypersonalos.ui.readlisten

import com.rakshith.mypersonalos.ui.readlisten.data.ReadingItemEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Local, transparent ranking. No account, no server and no behavioural
 * advertising: followed topics, freshness and sources you already save are
 * enough to make a useful daily edition.
 */
object ReadingRecommendations {

    fun dailyBrief(
        items: List<ReadingItemEntity>,
        followedTopics: Set<String>,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DailyBrief {
        val candidates = items.filter { !it.isHidden && !it.isRead }
        val news = candidates.filterNot { it.isPodcast() }
            .sortedWith(ranking(followedTopics, items, nowMillis))
        val stories = diverse(news, limit = 5, maxPerSource = 1)
        val podcast = candidates.filter { it.isPodcast() }
            .sortedWith(ranking(followedTopics, items, nowMillis))
            .firstOrNull()
        val date = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        return DailyBrief(date = date, stories = stories, podcast = podcast)
    }

    fun forYou(
        items: List<ReadingItemEntity>,
        followedTopics: Set<String>,
        limit: Int = 5,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ReadingRecommendation> {
        val candidates = items.filter { !it.isHidden && !it.isRead }
        val ranked = candidates.sortedWith(ranking(followedTopics, items, nowMillis))
        return diverse(ranked, limit = limit, maxPerSource = 2).map { item ->
            ReadingRecommendation(item = item, reason = reasonFor(item, followedTopics, items))
        }
    }

    fun latest(items: List<ReadingItemEntity>, limit: Int = 80): List<ReadingItemEntity> =
        items.filter { !it.isHidden && !it.isPodcast() }
            .sortedByDescending { it.publishedAtMillis }
            .take(limit)

    fun podcasts(items: List<ReadingItemEntity>, limit: Int = 80): List<ReadingItemEntity> =
        items.filter { !it.isHidden && it.isPodcast() }
            .sortedByDescending { it.publishedAtMillis }
            .take(limit)

    private fun ranking(
        followedTopics: Set<String>,
        allItems: List<ReadingItemEntity>,
        nowMillis: Long
    ): Comparator<ReadingItemEntity> {
        val savedSources = allItems.asSequence()
            .filter { it.isSaved }
            .map { it.sourceId }
            .toSet()
        return compareByDescending<ReadingItemEntity> {
            score(it, followedTopics, savedSources, nowMillis)
        }.thenByDescending { it.publishedAtMillis }
            .thenBy { it.title.lowercase() }
    }

    private fun score(
        item: ReadingItemEntity,
        followedTopics: Set<String>,
        savedSources: Set<String>,
        nowMillis: Long
    ): Int {
        val ageHours = ((nowMillis - item.publishedAtMillis).coerceAtLeast(0L)) / 3_600_000L
        val recency = when {
            ageHours <= 6 -> 6
            ageHours <= 24 -> 5
            ageHours <= 48 -> 4
            ageHours <= 72 -> 3
            ageHours <= 168 -> 1
            else -> -2
        }
        val topicHits = item.topicKeys().count { it in followedTopics }
        val topicScore = minOf(topicHits, 2) * 4
        val sourceAffinity = if (item.sourceId in savedSources) 2 else 0
        return recency + topicScore + sourceAffinity
    }

    private fun reasonFor(
        item: ReadingItemEntity,
        followedTopics: Set<String>,
        allItems: List<ReadingItemEntity>
    ): String {
        val matching = item.topicKeys().firstOrNull { it in followedTopics }
            ?.let(ReadingTopic::fromKey)
        if (matching != null) return "Because you follow ${matching.label}"
        val savedSource = allItems.any { it.isSaved && it.sourceId == item.sourceId }
        if (savedSource) return "From a source you save"
        return "Latest from your feeds"
    }

    private fun diverse(
        items: List<ReadingItemEntity>,
        limit: Int,
        maxPerSource: Int
    ): List<ReadingItemEntity> {
        val counts = mutableMapOf<String, Int>()
        val result = mutableListOf<ReadingItemEntity>()
        for (item in items) {
            val used = counts[item.sourceId] ?: 0
            if (used >= maxPerSource) continue
            result += item
            counts[item.sourceId] = used + 1
            if (result.size >= limit) break
        }
        return result
    }
}

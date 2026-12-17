package com.rakshith.mypersonalos.ui.readlisten

import com.rakshith.mypersonalos.ui.readlisten.data.ReadingItemEntity
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingSourceEntity
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

const val READING_KIND_NEWS = "NEWS"
const val READING_KIND_PODCAST = "PODCAST"

enum class ReadingTopic(val key: String, val label: String) {
    WORLD("world", "World"),
    INDIA("india", "India"),
    BUSINESS("business", "Business"),
    TECHNOLOGY("technology", "Technology"),
    SCIENCE("science", "Science"),
    CULTURE("culture", "Culture"),
    SPORTS("sports", "Sports"),
    HEALTH("health", "Health");

    companion object {
        fun fromKey(key: String): ReadingTopic? = entries.firstOrNull { it.key == key }
    }
}

enum class ReadingFilter(val label: String) {
    FOR_YOU("For you"),
    LATEST("Latest"),
    PODCASTS("Podcasts"),
    SAVED("Saved")
}

data class ReadingRecommendation(
    val item: ReadingItemEntity,
    val reason: String
)

data class DailyBrief(
    val date: LocalDate,
    val stories: List<ReadingItemEntity>,
    val podcast: ReadingItemEntity?
)

fun ReadingItemEntity.topicKeys(): List<String> =
    topics.split(',').map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }

fun ReadingItemEntity.topicLabels(): List<String> =
    topicKeys().mapNotNull { ReadingTopic.fromKey(it)?.label }

fun ReadingItemEntity.isPodcast(): Boolean = kind == READING_KIND_PODCAST

fun ReadingSourceEntity.topicKeys(): List<String> =
    topics.split(',').map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }

fun ReadingItemEntity.publishedDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
    java.time.Instant.ofEpochMilli(publishedAtMillis).atZone(zoneId).toLocalDate()

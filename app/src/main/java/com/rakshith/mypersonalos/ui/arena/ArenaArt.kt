package com.rakshith.mypersonalos.ui.arena

import com.rakshith.mypersonalos.R
import java.net.URI

/** The six editorial Paddock-wire thumbnail topics, in A..F order. */
enum class F1NewsArt(val index: Int) {
    RACE_ACTION(0),
    DRIVER_HELMET(1),
    PIT_CREW(2),
    QUALIFYING(3),
    CALENDAR(4),
    TROPHY(5)
}

/**
 * Keyword groups for each thumbnail topic. The first matching group (A..F)
 * wins when a story title or summary mentions one of its topics.
 */
private val NEWS_ART_KEYWORDS: List<Pair<F1NewsArt, List<Regex>>> = listOf(
    F1NewsArt.RACE_ACTION to regexes(
        "race\\w*",
        "rac(?:ing|ed)\\w*",
        "grand\\s+prix\\b",
        "win(?:s|ner|ners|ning)?\\b",
        "overtak\\w*"
    ),
    F1NewsArt.DRIVER_HELMET to regexes(
        "driver\\w*",
        "helmet\\w*",
        "contract\\w*",
        "sign(?:s|ed|ing|ature)?\\b",
        "rookie\\w*",
        "debut\\w*"
    ),
    F1NewsArt.PIT_CREW to regexes(
        "pit(?:s|stop\\w*|lane\\w*|wall\\w*)?\\b",
        "garage\\w*",
        "strateg\\w*",
        "tyre\\w*",
        "tire\\w*",
        "team\\w*"
    ),
    F1NewsArt.QUALIFYING to regexes(
        "qualif\\w*",
        "pole\\w*",
        "lap\\w*",
        "sprint\\w*",
        "practice\\w*"
    ),
    F1NewsArt.CALENDAR to regexes(
        "calendar\\w*",
        "schedul\\w*",
        "circuit\\w*",
        "venue\\w*",
        "ticket\\w*"
    ),
    F1NewsArt.TROPHY to regexes(
        "title\\w*",
        "champion\\w*",
        "troph\\w*",
        "point\\w*",
        "standings?\\b",
        "award\\w*"
    )
)

private fun regexes(vararg patterns: String): List<Regex> =
    patterns.map { Regex("\\b(?:$it)", RegexOption.IGNORE_CASE) }

/** Returns the topic named by the story's title or summary, or null when none matches. */
fun f1NewsTopic(article: F1NewsItem): F1NewsArt? {
    val haystack = article.title + " " + article.summary
    for ((art, patterns) in NEWS_ART_KEYWORDS) {
        if (patterns.any { it.containsMatchIn(haystack) }) return art
    }
    return null
}

private fun fallbackF1NewsArt(id: String): F1NewsArt =
    F1NewsArt.entries[Math.floorMod(id.hashCode(), F1NewsArt.entries.size)]

/**
 * Maps a single story to its thumbnail topic. Keyword topics win; stories
 * without a keyword use a stable hash of their id so the same story always
 * keeps the same picture.
 */
fun f1NewsArt(article: F1NewsItem): F1NewsArt =
    f1NewsTopic(article) ?: fallbackF1NewsArt(article.id)

/** Drawable resource for a single story's thumbnail topic. */
fun f1NewsArtRes(article: F1NewsItem): Int = f1NewsArtRes(f1NewsArt(article))

/** Drawable resource for a Paddock-wire thumbnail topic. */
fun f1NewsArtRes(art: F1NewsArt): Int = when (art) {
    F1NewsArt.RACE_ACTION -> R.drawable.arena_f1_news_a
    F1NewsArt.DRIVER_HELMET -> R.drawable.arena_f1_news_b
    F1NewsArt.PIT_CREW -> R.drawable.arena_f1_news_c
    F1NewsArt.QUALIFYING -> R.drawable.arena_f1_news_d
    F1NewsArt.CALENDAR -> R.drawable.arena_f1_news_e
    F1NewsArt.TROPHY -> R.drawable.arena_f1_news_f
}

/**
 * Assigns thumbnails to a whole feed in display order. Keyword-matched stories
 * keep their topic; an unmatched story whose stable hash would repeat the
 * previous card's thumbnail is stepped forward one topic so adjacent fallbacks
 * do not show the same picture.
 */
fun f1NewsArtList(articles: List<F1NewsItem>): List<F1NewsArt> {
    val result = ArrayList<F1NewsArt>(articles.size)
    var previous: F1NewsArt? = null
    for (article in articles) {
        val topic = f1NewsTopic(article)
        var art = topic ?: fallbackF1NewsArt(article.id)
        if (topic == null && art == previous) {
            art = F1NewsArt.entries[(art.index + 1) % F1NewsArt.entries.size]
        }
        result += art
        previous = art
    }
    return result
}

/** User-Agent sent to public feeds; tracks BuildConfig.VERSION_NAME (e.g. Aranya/2.4). */
fun arenaUserAgent(versionName: String): String {
    // "2.4.0" -> "2.4"; a two-part or single-part version is already the series.
    val series = if (versionName.count { it == '.' } >= 2) {
        versionName.substringBeforeLast('.')
    } else {
        versionName
    }.trim()
    return "Aranya/${series.ifBlank { versionName.trim() }} (Android; Arena)"
}

/**
 * Accepts only absolute http/https links with a host. Anything else from a
 * public feed (javascript:, file:, intent:, blank, malformed) is rejected
 * before it ever reaches CustomTabs.
 */
fun isSafeFeedLink(link: String?): Boolean {
    val trimmed = link?.trim().orEmpty()
    if (trimmed.isEmpty()) return false
    val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
    val scheme = uri.scheme ?: return false
    if (!scheme.equals("http", ignoreCase = true) && !scheme.equals("https", ignoreCase = true)) {
        return false
    }
    return !uri.host.isNullOrBlank()
}

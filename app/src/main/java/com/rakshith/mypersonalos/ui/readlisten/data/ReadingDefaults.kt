package com.rakshith.mypersonalos.ui.readlisten.data

/**
 * A small, deliberately curated English starter pack. Every feed is public RSS.
 * Users can disable any of these and add their own feeds.
 */
object ReadingDefaults {
    val sources: List<ReadingSourceEntity> = listOf(
        source("news-bbc-world", "BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "NEWS", "world", 0),
        source("news-guardian-world", "The Guardian · World", "https://www.theguardian.com/world/rss", "NEWS", "world", 1),
        source("news-npr", "NPR News", "https://feeds.npr.org/1001/rss.xml", "NEWS", "world", 2),
        source("news-aljazeera", "Al Jazeera English", "https://www.aljazeera.com/xml/rss/all.xml", "NEWS", "world", 3),
        source("news-hindu-national", "The Hindu · National", "https://www.thehindu.com/news/national/feeder/default.rss", "NEWS", "india", 4),
        source("news-indianexpress-india", "The Indian Express · India", "https://indianexpress.com/section/india/feed/", "NEWS", "india", 5),
        source("news-guardian-business", "The Guardian · Business", "https://www.theguardian.com/business/rss", "NEWS", "business", 6),
        source("news-hindu-business", "The Hindu · Business", "https://www.thehindu.com/business/feeder/default.rss", "NEWS", "business", 7),
        source("news-guardian-science", "The Guardian · Science", "https://www.theguardian.com/science/rss", "NEWS", "science", 8),
        source("news-techcrunch", "TechCrunch", "https://techcrunch.com/feed/", "NEWS", "technology", 9),
        source("news-arstechnica", "Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "NEWS", "technology,science", 10),
        source("news-theverge", "The Verge", "https://www.theverge.com/rss/index.xml", "NEWS", "technology", 11),
        source("podcast-the-daily", "The Daily", "https://feeds.simplecast.com/54nAGcIl", "PODCAST", "world", 20),
        source("podcast-up-first", "NPR · Up First", "https://feeds.npr.org/510318/podcast.xml", "PODCAST", "world", 21),
        source("podcast-bbc-global", "BBC Global News Podcast", "https://podcasts.files.bbci.co.uk/p02nq0gn.rss", "PODCAST", "world", 22),
        source("podcast-today-in-focus", "The Guardian · Today in Focus", "https://www.theguardian.com/news/series/todayinfocus/rss", "PODCAST", "world", 23),
        source("podcast-hindu", "The Hindu Podcast", "https://www.thehindu.com/podcast/feeder/default.rss", "PODCAST", "india", 24)
    )

    val defaultTopics: Set<String> = setOf("world", "india", "business", "technology")

    private fun source(
        id: String,
        title: String,
        url: String,
        kind: String,
        topics: String,
        sortOrder: Int
    ) = ReadingSourceEntity(
        id = id,
        title = title,
        url = url,
        kind = kind,
        topics = topics,
        isEnabled = true,
        isBuiltIn = true,
        sortOrder = sortOrder
    )
}

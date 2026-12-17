package com.rakshith.mypersonalos.ui.readlisten

import java.net.URI
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource

data class ParsedFeed(
    val title: String?,
    val items: List<ParsedFeedItem>
)

data class ParsedFeedItem(
    val id: String,
    val title: String,
    val link: String,
    val summary: String,
    val imageUrl: String?,
    val audioUrl: String?,
    val durationSeconds: Int?,
    val publishedAtMillis: Long
)

/**
 * Small, dependency-free RSS 2.0 / Atom parser. It runs on the phone and is
 * intentionally limited to what a reader needs: title, link, short summary,
 * publication time, artwork and podcast enclosure.
 */
object RssParser {

    fun parse(xml: String, feedUrl: String, sourceId: String): ParsedFeed {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            isExpandEntityReferences = false
            runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        }
        val document = factory.newDocumentBuilder().parse(InputSource(xml.reader()))
        val root = document.documentElement ?: return ParsedFeed(null, emptyList())
        val feedTitle = when (root.localNameOrName()) {
            "rss", "RDF" -> root.directChild("channel")?.directChildText("title")
            "feed" -> root.directChildText("title")
            else -> null
        }?.let(::cleanText)?.takeIf { it.isNotBlank() }

        val itemElements = when (root.localNameOrName()) {
            "rss", "RDF" -> root.getElementsByTagName("item").asElements()
            "feed" -> root.getElementsByTagName("entry").asElements()
            else -> emptyList()
        }

        val baseUri = runCatching { URI(feedUrl) }.getOrNull()
        val items = itemElements.mapNotNull { element ->
            parseItem(element, baseUri, sourceId)
        }.distinctBy { it.id }

        return ParsedFeed(feedTitle, items)
    }

    private fun parseItem(element: Element, baseUri: URI?, sourceId: String): ParsedFeedItem? {
        val title = element.directChildText("title").let(::cleanText)
        if (title.isBlank()) return null

        val link = resolveUrl(
            baseUri,
            element.directChildText("link").trim().ifBlank {
                element.directChild("guid")?.takeIf {
                    it.getAttribute("isPermaLink").ifBlank { "true" } != "false"
                }?.textContent?.trim().orEmpty()
            }.ifBlank {
                element.directChildText("id").trim()
            }
        ).orEmpty()

        val summaryRaw = sequenceOf(
            element.directChildText("description"),
            element.directChildText("summary"),
            element.directChildText("encoded"),
            element.directChildText("content")
        ).firstOrNull { it.isNotBlank() }.orEmpty()
        val summary = cleanText(summaryRaw).take(600)

        val published = listOf("pubDate", "published", "updated", "date")
            .map { element.directChildText(it) }
            .firstOrNull { it.isNotBlank() }
            ?.let(::parseDateMillis) ?: 0L

        val audio = findAudioUrl(element, baseUri)
        val image = findImageUrl(element, baseUri)
        val duration = element.directChildText("duration").trim()
            .takeIf { it.isNotBlank() }
            ?.let(::parseDurationSeconds)

        val stableKey = link.ifBlank { "$sourceId|$title|$published" }
        return ParsedFeedItem(
            id = UUID.nameUUIDFromBytes(stableKey.toByteArray()).toString(),
            title = title,
            link = link,
            summary = summary,
            imageUrl = image,
            audioUrl = audio,
            durationSeconds = duration,
            publishedAtMillis = published
        )
    }

    private fun findAudioUrl(element: Element, baseUri: URI?): String? {
        // RSS enclosure / Atom link rel=enclosure.
        element.directChildren("enclosure").forEach { enclosure ->
            val url = enclosure.getAttribute("url").ifBlank { enclosure.getAttribute("href") }
            val type = enclosure.getAttribute("type").lowercase(Locale.ROOT)
            if (url.isNotBlank() && (type.startsWith("audio/") || looksLikeAudio(url))) {
                return resolveUrl(baseUri, url)
            }
        }
        element.directChildren("link").forEach { link ->
            val rel = link.getAttribute("rel")
            val type = link.getAttribute("type").lowercase(Locale.ROOT)
            if ((rel == "enclosure" || type.startsWith("audio/")) && link.getAttribute("href").isNotBlank()) {
                return resolveUrl(baseUri, link.getAttribute("href"))
            }
        }
        return null
    }

    private fun findImageUrl(element: Element, baseUri: URI?): String? {
        val media = element.directChildren("content") + element.directChildren("thumbnail")
        media.forEach { node ->
            val url = node.getAttribute("url")
            val medium = node.getAttribute("medium").lowercase(Locale.ROOT)
            val type = node.getAttribute("type").lowercase(Locale.ROOT)
            if (url.isNotBlank() && (medium == "image" || type.startsWith("image/") || node.localNameOrName() == "thumbnail")) {
                return resolveUrl(baseUri, url)
            }
        }
        element.directChildren("enclosure").forEach { enclosure ->
            val url = enclosure.getAttribute("url")
            val type = enclosure.getAttribute("type").lowercase(Locale.ROOT)
            if (url.isNotBlank() && type.startsWith("image/")) return resolveUrl(baseUri, url)
        }
        element.directChildren("image").forEach { image ->
            val href = image.getAttribute("href")
            if (href.isNotBlank()) return resolveUrl(baseUri, href)
            val url = image.directChildText("url")
            if (url.isNotBlank()) return resolveUrl(baseUri, url)
        }
        element.directChildren("link").forEach { link ->
            if (link.getAttribute("rel") == "image" && link.getAttribute("href").isNotBlank()) {
                return resolveUrl(baseUri, link.getAttribute("href"))
            }
        }
        return null
    }

    private fun looksLikeAudio(url: String): Boolean {
        val clean = url.substringBefore('?').lowercase(Locale.ROOT)
        return listOf(".mp3", ".m4a", ".aac", ".ogg", ".opus", ".wav").any(clean::endsWith)
    }

    private fun resolveUrl(base: URI?, raw: String): String? {
        if (raw.isBlank()) return null
        return runCatching {
            val value = URI(raw)
            if (value.isAbsolute) value.toString() else base?.resolve(value)?.toString()
        }.getOrNull()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    }

    private fun parseDateMillis(raw: String): Long {
        val text = raw.trim()
        val parsed = runCatching {
            OffsetDateTime.parse(text, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant()
        }.getOrNull()
            ?: runCatching { Instant.parse(text) }.getOrNull()
            ?: runCatching { LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toInstant(ZoneOffset.UTC) }.getOrNull()
            ?: runCatching { DateTimeFormatter.RFC_1123_DATE_TIME.parse(text, Instant::from) }.getOrNull()
            ?: runCatching {
                OffsetDateTime.parse(text, DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH))
            }.getOrNull()?.toInstant()
        return parsed?.toEpochMilli() ?: 0L
    }

    private fun parseDurationSeconds(raw: String): Int? {
        val parts = raw.trim().split(':').mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            1 -> parts[0]
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> null
        }?.takeIf { it in 1..86_400 }
    }

    private fun cleanText(raw: String): String {
        if (raw.isBlank()) return ""
        var text = raw
            .replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?i)<br\\s*/?>"), " ")
            .replace(Regex("(?i)</p\\s*>"), " ")
            .replace(Regex("(?s)<[^>]+>"), " ")
        text = decodeEntities(text)
        return text.replace(Regex("\\s+"), " ").trim()
    }

    private fun decodeEntities(text: String): String {
        var value = text
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
        value = Regex("&#(x?)([0-9a-fA-F]+);").replace(value) { match ->
            val radix = if (match.groupValues[1].isNotEmpty()) 16 else 10
            val codePoint = match.groupValues[2].toIntOrNull(radix)
            if (codePoint != null && Character.isValidCodePoint(codePoint)) {
                String(Character.toChars(codePoint))
            } else match.value
        }
        return value
    }

    private fun Element.localNameOrName(): String = localName ?: nodeName.substringAfter(':')

    private fun Element.directChildren(name: String): List<Element> {
        val result = mutableListOf<Element>()
        val children = childNodes
        for (index in 0 until children.length) {
            val child = children.item(index)
            if (child.nodeType == Node.ELEMENT_NODE && (child as Element).localNameOrName() == name) {
                result += child
            }
        }
        return result
    }

    private fun Element.directChild(name: String): Element? = directChildren(name).firstOrNull()

    private fun Element.directChildText(name: String): String = directChild(name)?.textContent.orEmpty()

    private fun org.w3c.dom.NodeList.asElements(): List<Element> =
        (0 until length).mapNotNull { item(it) as? Element }
}

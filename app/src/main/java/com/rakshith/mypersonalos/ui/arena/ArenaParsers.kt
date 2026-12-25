package com.rakshith.mypersonalos.ui.arena

import com.rakshith.mypersonalos.ui.readlisten.RssParser
import org.json.JSONArray
import org.json.JSONObject

/**
 * Turns ESPNcricinfo livescores RSS titles into two team lines. The feed gives
 * titles such as "Mumbai 233/3 * v Hyderabad (India) 230/10"; a trailing star
 * marks the side currently batting. National India sides are pinned by the
 * caller, while domestic sides that only carry "(India)" in their name are not.
 */
object CricketParser {
    private const val CRICKET_FEED_URL = "https://www.espncricinfo.com/rss/livescores.xml"
    private val splitPattern = Regex("\\s+v\\s+", RegexOption.IGNORE_CASE)
    private val scorePattern = Regex("^(.+?)\\s+(\\d+(?:/\\d+)?)\\s*$")
    private val parenthetical = Regex("\\([^)]*\\)")
    private val indiaWord = Regex("\\bIndia\\b", RegexOption.IGNORE_CASE)

    fun parseFeed(xml: String): List<CricketMatch> {
        val feed = RssParser.parse(xml, CRICKET_FEED_URL, "cricket")
        return feed.items
            .map { item ->
                val (a, b) = parseTitle(item.title)
                CricketMatch(
                    id = item.id,
                    rawTitle = item.title.trim(),
                    sideA = a,
                    sideB = b,
                    link = cleanLink(item.link),
                    isIndia = isIndiaSide(a) || isIndiaSide(b)
                )
            }
            .sortedWith(
                compareByDescending<CricketMatch> { it.isIndia }
                    .thenBy { it.rawTitle.lowercase() }
            )
    }

    fun parseTitle(rawTitle: String): Pair<CricketSide?, CricketSide?> {
        val title = rawTitle.trim()
        if (title.isEmpty()) return null to null
        val parts = title.split(splitPattern)
        return if (parts.size >= 2) {
            parseSide(parts[0]) to parseSide(parts.drop(1).joinToString(" v "))
        } else {
            parseSide(title) to null
        }
    }

    private fun parseSide(raw: String): CricketSide? {
        var text = raw.trim()
        if (text.isEmpty()) return null
        val batting = text.endsWith("*")
        if (batting) text = text.dropLast(1).trim()
        val match = scorePattern.matchEntire(text)
        val name: String
        val score: String?
        if (match != null) {
            name = match.groupValues[1].trim()
            score = match.groupValues[2]
        } else {
            name = text
            score = null
        }
        if (name.isEmpty()) return null
        return CricketSide(name = name, score = score, batting = batting)
    }

    private fun isIndiaSide(side: CricketSide?): Boolean {
        if (side == null) return false
        val cleaned = parenthetical.replace(side.name, " ").trim()
        return indiaWord.containsMatchIn(cleaned)
    }

    private fun cleanLink(raw: String): String {
        var link = raw.trim()
        if (link.startsWith("http://")) link = "https://" + link.removePrefix("http://")
        if (link.contains("CMP=OTC-RSS")) {
            link = link.substringBefore("?CMP=OTC-RSS")
        }
        return link
    }
}

/** Parses the Jolpica (Ergast-compatible) Formula 1 JSON and the official F1 RSS. */
object F1Parser {
    private const val F1_NEWS_URL = "https://www.formula1.com/en/latest/all.xml"

    fun parseNext(json: String): F1Race? {
        val races = raceArray(json) ?: return null
        if (races.length() == 0) return null
        return parseRace(races.optJSONObject(0)) ?: null
    }

    fun parseLastRace(json: String): F1LastRace? {
        val races = raceArray(json) ?: return null
        if (races.length() == 0) return null
        val race = races.optJSONObject(0) ?: return null
        val raceName = race.stringOrNull("raceName") ?: return null
        val circuit = race.optJSONObject("Circuit")
        val location = circuit?.optJSONObject("Location")
        val results = race.optJSONArray("Results")
        val podium = mutableListOf<F1PodiumEntry>()
        if (results != null) {
            for (index in 0 until results.length()) {
                val result = results.optJSONObject(index) ?: continue
                val position = result.optString("position").toIntOrNull() ?: (index + 1)
                if (position !in 1..3) continue
                val driver = result.optJSONObject("Driver")
                val driverName = listOfNotNull(
                    driver?.stringOrNull("givenName"),
                    driver?.stringOrNull("familyName")
                ).joinToString(" ").ifBlank { driver?.stringOrNull("driverId").orEmpty() }
                if (driverName.isBlank()) continue
                val code = driver?.stringOrNull("code")
                    ?: driverName.split(" ").lastOrNull().orEmpty().take(3).uppercase()
                val constructorName = result.optJSONObject("Constructor")
                    ?.stringOrNull("name")
                    .orEmpty()
                val time = result.optJSONObject("Time")?.stringOrNull("time")
                val status = result.stringOrNull("status")
                podium += F1PodiumEntry(
                    position = position,
                    driverName = driverName,
                    code = code,
                    constructorName = constructorName,
                    points = prettyPoints(result.optString("points")),
                    timeOrStatus = time ?: status ?: ""
                )
            }
        }
        podium.sortBy { it.position }
        return F1LastRace(
            raceName = raceName,
            circuitName = circuit?.stringOrNull("circuitName").orEmpty(),
            place = listOf(
                location?.stringOrNull("locality").orEmpty(),
                location?.stringOrNull("country").orEmpty()
            ).filter { it.isNotBlank() }.distinct().joinToString(", "),
            date = race.stringOrNull("date").orEmpty(),
            podium = podium,
            season = race.stringOrNull("season"),
            round = race.optString("round").toIntOrNull()
        )
    }

    fun parseDriverStandings(json: String): List<F1DriverStanding> {
        val list = standingsList(json, "DriverStandings") ?: return emptyList()
        val result = mutableListOf<F1DriverStanding>()
        for (index in 0 until list.length()) {
            val row = list.optJSONObject(index) ?: continue
            val driver = row.optJSONObject("Driver") ?: continue
            val name = listOfNotNull(
                driver.stringOrNull("givenName"),
                driver.stringOrNull("familyName")
            ).joinToString(" ").ifBlank { driver.stringOrNull("driverId").orEmpty() }
            if (name.isBlank()) continue
            val constructors = row.optJSONArray("Constructors")
            val constructorName = constructors?.optJSONObject(0)?.stringOrNull("name").orEmpty()
            result += F1DriverStanding(
                position = row.optString("position").toIntOrNull() ?: (index + 1),
                driverName = name,
                code = driver.stringOrNull("code")
                    ?: name.split(" ").lastOrNull().orEmpty().take(3).uppercase(),
                constructorName = constructorName,
                nationality = driver.stringOrNull("nationality").orEmpty(),
                points = prettyPoints(row.optString("points")),
                wins = row.optString("wins").toIntOrNull() ?: 0
            )
        }
        return result.sortedBy { it.position }
    }

    fun parseConstructorStandings(json: String): List<F1ConstructorStanding> {
        val list = standingsList(json, "ConstructorStandings") ?: return emptyList()
        val result = mutableListOf<F1ConstructorStanding>()
        for (index in 0 until list.length()) {
            val row = list.optJSONObject(index) ?: continue
            val constructor = row.optJSONObject("Constructor") ?: continue
            val name = constructor.stringOrNull("name") ?: continue
            result += F1ConstructorStanding(
                position = row.optString("position").toIntOrNull() ?: (index + 1),
                name = name,
                nationality = constructor.stringOrNull("nationality").orEmpty(),
                points = prettyPoints(row.optString("points")),
                wins = row.optString("wins").toIntOrNull() ?: 0
            )
        }
        return result.sortedBy { it.position }
    }

    fun parseNews(xml: String): List<F1NewsItem> {
        val feed = RssParser.parse(xml, F1_NEWS_URL, "f1news")
        return feed.items.take(8).map { item ->
            F1NewsItem(
                id = item.id,
                title = item.title,
                link = item.link,
                summary = item.summary,
                publishedAtMillis = item.publishedAtMillis
            )
        }
    }

    private fun raceArray(json: String): JSONArray? {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val mrData = root.optJSONObject("MRData") ?: return null
        val table = mrData.optJSONObject("RaceTable") ?: return null
        return table.optJSONArray("Races")
    }

    private fun parseRace(race: JSONObject?): F1Race? {
        race ?: return null
        val raceName = race.stringOrNull("raceName") ?: return null
        val circuit = race.optJSONObject("Circuit")
        val location = circuit?.optJSONObject("Location")
        return F1Race(
            season = race.stringOrNull("season").orEmpty(),
            round = race.optString("round").toIntOrNull() ?: 0,
            raceName = raceName,
            circuitName = circuit?.stringOrNull("circuitName").orEmpty(),
            locality = location?.stringOrNull("locality").orEmpty(),
            country = location?.stringOrNull("country").orEmpty(),
            date = race.stringOrNull("date").orEmpty(),
            timeUtc = race.stringOrNull("time"),
            url = race.stringOrNull("url")
        )
    }

    private fun standingsList(json: String, key: String): JSONArray? {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val mrData = root.optJSONObject("MRData") ?: return null
        val table = mrData.optJSONObject("StandingsTable") ?: return null
        val lists = table.optJSONArray("StandingsLists") ?: return null
        val first = lists.optJSONObject(0) ?: return null
        return first.optJSONArray(key)
    }

    private fun JSONObject.stringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).trim().takeIf { it.isNotEmpty() && it != "null" }
    }

    fun prettyPoints(raw: String): String {
        val value = raw.trim()
        if (value.isEmpty()) return "0"
        return if (value.contains('.')) {
            value.trimEnd('0').trimEnd('.')
        } else {
            value
        }
    }
}

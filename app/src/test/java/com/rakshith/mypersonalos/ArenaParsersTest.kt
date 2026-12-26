package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.ui.arena.CricketParser
import com.rakshith.mypersonalos.ui.arena.F1Parser
import com.rakshith.mypersonalos.ui.arena.F1Race
import com.rakshith.mypersonalos.ui.arena.formatRaceDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

class ArenaParsersTest {

    @Test
    fun cricketTitleSplitsTeamsScoresAndBattingStar() {
        val (left, right) = CricketParser.parseTitle("India 177/7 * v Sri Lanka")
        assertNotNull(left)
        assertNotNull(right)
        assertEquals("India", left!!.name)
        assertEquals("177/7", left.score)
        assertTrue(left.batting)
        assertEquals("Sri Lanka", right!!.name)
        assertNull(right.score)
        assertFalse(right.batting)

        val (a, b) = CricketParser.parseTitle("Bengal 424/8  v Keralam 276/10 *")
        assertEquals("424/8", a!!.score)
        assertFalse(a.batting)
        assertEquals("Keralam", b!!.name)
        assertEquals("276/10", b.score)
        assertTrue(b.batting)
    }

    @Test
    fun cricketFeedPinsNationalIndiaOnly() {
        val xml = """
            <rss version="2.0"><channel><title>Live Scores</title>
              <item>
                <title>Mumbai 233/3 * v Hyderabad (India) 230/10</title>
                <link>https://www.espncricinfo.com/series/a?CMP=OTC-RSS</link>
                <guid>m1</guid>
              </item>
              <item>
                <title>India 177/7 * v Sri Lanka</title>
                <link>https://www.espncricinfo.com/series/b?CMP=OTC-RSS</link>
                <guid>m2</guid>
              </item>
            </channel></rss>
        """.trimIndent()
        val matches = CricketParser.parseFeed(xml)
        assertEquals(2, matches.size)
        assertTrue(matches.first().isIndia)
        assertEquals("India", matches.first().sideA?.name)
        assertFalse(matches.last().isIndia)
        assertEquals(
            "https://www.espncricinfo.com/series/b",
            matches.first().link
        )
    }

    @Test
    fun f1NextRaceHandlesEmptyAndPopulatedRaceTable() {
        assertNull(F1Parser.parseNext("""{"MRData":{"RaceTable":{"Races":[]}}}"""))

        val json = """
            {"MRData":{"RaceTable":{"Races":[{
              "season":"2027","round":"1","raceName":"Australian Grand Prix",
              "date":"2027-03-07","time":"04:00:00Z",
              "url":"https://en.wikipedia.org/wiki/2027_Australian_Grand_Prix",
              "Circuit":{"circuitName":"Albert Park Circuit",
                "Location":{"locality":"Melbourne","country":"Australia"}}
            }]}}}
        """.trimIndent()
        val race = F1Parser.parseNext(json)
        assertNotNull(race)
        assertEquals("Australian Grand Prix", race!!.raceName)
        assertEquals("Melbourne, Australia", race.place)
        assertEquals(Instant.parse("2027-03-07T04:00:00Z"), race.startsAt)
        assertEquals("2027", race.season)
        assertEquals(1, race.round)
    }

    @Test
    fun f1DateOnlyRaceNeverInventsMidnightAndShowsOnlyDate() {
        val race = F1Race(
            season = "2027",
            round = 2,
            raceName = "Test GP",
            circuitName = "Circuit",
            locality = "City",
            country = "Country",
            date = "2027-03-21",
            timeUtc = null,
            url = null
        )
        assertFalse(race.hasTime)
        assertNull(race.startsAtOrNull)
        assertNull(race.startsAt)
        assertEquals(
            "Sun 21 Mar 2027",
            formatRaceDate(race, ZoneOffset.UTC, Locale.US)
        )

        // Blank and malformed times are treated exactly like a missing time.
        for (bad in listOf("", "   ", "not-a-time", "25:61:00Z", "04:00:00+bad")) {
            val malformed = race.copy(timeUtc = bad)
            assertFalse("timeUtc=$bad must not yield a start time", malformed.hasTime)
            assertNull(malformed.startsAtOrNull)
            assertEquals("Sun 21 Mar 2027", formatRaceDate(malformed, ZoneOffset.UTC, Locale.US))
        }
        // Malformed calendar dates also stay null instead of crashing.
        assertNull(race.copy(date = "not-a-date", timeUtc = "04:00:00Z").startsAtOrNull)
    }

    @Test
    fun f1TimedRaceKeepsLocalizedStartInstantAndCountdownTarget() {
        val timed = F1Race(
            season = "2027",
            round = 2,
            raceName = "Test GP",
            circuitName = "Circuit",
            locality = "City",
            country = "Country",
            date = "2027-03-21",
            timeUtc = "04:00:00Z",
            url = null
        )
        assertTrue(timed.hasTime)
        assertEquals(Instant.parse("2027-03-21T04:00:00Z"), timed.startsAtOrNull)
        assertEquals(timed.startsAtOrNull, timed.startsAt)
        assertEquals(
            "Sun 21 Mar · 04:00 local",
            formatRaceDate(timed, ZoneOffset.UTC, Locale.US)
        )
        // The same instant renders in the viewer's zone (e.g. IST = UTC+05:30).
        assertEquals(
            "Sun 21 Mar · 09:30 local",
            formatRaceDate(timed, ZoneOffset.ofHoursMinutes(5, 30), Locale.US)
        )
    }

    @Test
    fun f1ParseNextWithoutTimeStaysDateOnly() {
        val json = """
            {"MRData":{"RaceTable":{"Races":[{
              "season":"2027","round":"3","raceName":"Late Confirmed GP",
              "date":"2027-04-11",
              "Circuit":{"circuitName":"Night Circuit",
                "Location":{"locality":"Somewhere","country":"Elsewhere"}}
            }]}}}
        """.trimIndent()
        val race = F1Parser.parseNext(json)
        assertNotNull(race)
        assertFalse(race!!.hasTime)
        assertNull(race.startsAtOrNull)
        assertEquals("Sun 11 Apr 2027", formatRaceDate(race, ZoneOffset.UTC, Locale.US))
    }

    @Test
    fun f1LastRaceExtractsSortedPodium() {
        val json = """
            {"MRData":{"RaceTable":{"Races":[{
              "season":"2026","round":"23","raceName":"Abu Dhabi Grand Prix","date":"2026-12-06",
              "Circuit":{"circuitName":"Yas Marina Circuit",
                "Location":{"locality":"Abu Dhabi","country":"UAE"}},
              "Results":[
                {"position":"2","points":"18","status":"Finished",
                 "Time":{"time":"+2.511s"},
                 "Driver":{"givenName":"Max","familyName":"Verstappen","code":"VER"},
                 "Constructor":{"name":"Red Bull"}},
                {"position":"1","points":"25","status":"Finished",
                 "Time":{"time":"1:29:12.345"},
                 "Driver":{"givenName":"Andrea Kimi","familyName":"Antonelli","code":"ANT"},
                 "Constructor":{"name":"Mercedes"}},
                {"position":"3","points":"15","status":"Finished",
                 "Driver":{"givenName":"Charles","familyName":"Leclerc","code":"LEC"},
                 "Constructor":{"name":"Ferrari"}}
              ]
            }]}}}
        """.trimIndent()
        val last = F1Parser.parseLastRace(json)
        assertNotNull(last)
        assertEquals("Abu Dhabi Grand Prix", last!!.raceName)
        assertEquals("2026", last.season)
        assertEquals(23, last.round)
        assertEquals(listOf(1, 2, 3), last.podium.map { it.position })
        assertEquals("Andrea Kimi Antonelli", last.podium.first().driverName)
        assertEquals("ANT", last.podium.first().code)
        assertEquals("Mercedes", last.podium.first().constructorName)
        assertEquals("Finished", last.podium.last().timeOrStatus)
    }

    @Test
    fun f1StandingsParseDriversAndConstructors() {
        val drivers = """
            {"MRData":{"StandingsTable":{"StandingsLists":[{
              "season":"2026","round":"23",
              "DriverStandings":[
                {"position":"2","points":"398","wins":"5",
                 "Driver":{"givenName":"Max","familyName":"Verstappen","code":"VER","nationality":"Dutch"},
                 "Constructors":[{"name":"Red Bull"}]},
                {"position":"1","points":"442.0","wins":"10",
                 "Driver":{"givenName":"Andrea Kimi","familyName":"Antonelli","code":"ANT","nationality":"Italian"},
                 "Constructors":[{"name":"Mercedes"}]}
              ]}]}}}
        """.trimIndent()
        val parsedDrivers = F1Parser.parseDriverStandings(drivers)
        assertEquals(2, parsedDrivers.size)
        assertEquals(1, parsedDrivers.first().position)
        assertEquals("Andrea Kimi Antonelli", parsedDrivers.first().driverName)
        assertEquals("442", parsedDrivers.first().points)
        assertEquals("Mercedes", parsedDrivers.first().constructorName)
        assertEquals(10, parsedDrivers.first().wins)

        val constructors = """
            {"MRData":{"StandingsTable":{"StandingsLists":[{
              "season":"2026","round":"23",
              "ConstructorStandings":[
                {"position":"1","points":"736","wins":"13",
                 "Constructor":{"name":"Mercedes","nationality":"German"}},
                {"position":"2","points":"612","wins":"8",
                 "Constructor":{"name":"Red Bull","nationality":"Austrian"}}
              ]}]}}}
        """.trimIndent()
        val parsedConstructors = F1Parser.parseConstructorStandings(constructors)
        assertEquals(2, parsedConstructors.size)
        assertEquals("Mercedes", parsedConstructors.first().name)
        assertEquals("736", parsedConstructors.first().points)
        assertEquals(13, parsedConstructors.first().wins)
    }

    @Test
    fun f1NewsParsesOfficialRss() {
        val xml = """
            <rss version="2.0"><channel><title>Latest</title>
              <item>
                <title>Palmer hands out his awards</title>
                <link>https://www.formula1.com/en/latest/article/a.1</link>
                <description>Watching the 2026 season was a treat.</description>
                <pubDate>Mon, 07 Dec 2026 10:00:00 +0000</pubDate>
                <guid>n1</guid>
              </item>
            </channel></rss>
        """.trimIndent()
        val news = F1Parser.parseNews(xml)
        assertEquals(1, news.size)
        assertEquals("Palmer hands out his awards", news.first().title)
        assertEquals("https://www.formula1.com/en/latest/article/a.1", news.first().link)
        assertTrue(news.first().publishedAtMillis > 0L)
    }

    @Test
    fun prettyPointsTrimsTrailingZeros() {
        assertEquals("442", F1Parser.prettyPoints("442.0"))
        assertEquals("1.5", F1Parser.prettyPoints("1.50"))
        assertEquals("0", F1Parser.prettyPoints(""))
    }
}

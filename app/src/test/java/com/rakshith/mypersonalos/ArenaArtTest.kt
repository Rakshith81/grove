package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.ui.arena.F1NewsArt
import com.rakshith.mypersonalos.ui.arena.F1NewsItem
import com.rakshith.mypersonalos.ui.arena.arenaUserAgent
import com.rakshith.mypersonalos.ui.arena.f1NewsArt
import com.rakshith.mypersonalos.ui.arena.f1NewsArtList
import com.rakshith.mypersonalos.ui.arena.f1NewsTopic
import com.rakshith.mypersonalos.ui.arena.isSafeFeedLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArenaArtTest {

    private fun story(title: String, summary: String = "", id: String = title) =
        F1NewsItem(id = id, title = title, link = "https://www.formula1.com/x", summary = summary, publishedAtMillis = 0L)

    @Test
    fun everyTopicKeywordMapsToItsOwnThumbnail() {
        val cases = listOf(
            // a — race action
            "Race report" to F1NewsArt.RACE_ACTION,
            "Racing returns" to F1NewsArt.RACE_ACTION,
            "Grand Prix preview" to F1NewsArt.RACE_ACTION,
            "Team wins in the wet" to F1NewsArt.RACE_ACTION,
            "Late overtake seals the podium" to F1NewsArt.RACE_ACTION,
            // b — driver / helmet
            "Driver market opens" to F1NewsArt.DRIVER_HELMET,
            "New helmet revealed" to F1NewsArt.DRIVER_HELMET,
            "Contract extension confirmed" to F1NewsArt.DRIVER_HELMET,
            "He signs a long deal" to F1NewsArt.DRIVER_HELMET,
            "Rookie impresses on Friday" to F1NewsArt.DRIVER_HELMET,
            "Debut weekend in numbers" to F1NewsArt.DRIVER_HELMET,
            // c — pit / garage / team
            "Pit crew drills" to F1NewsArt.PIT_CREW,
            "Garage rebuild continues" to F1NewsArt.PIT_CREW,
            "Strategy call explained" to F1NewsArt.PIT_CREW,
            "Tyre allocation changed" to F1NewsArt.PIT_CREW,
            "Tire warm-up explained" to F1NewsArt.PIT_CREW,
            "Team radio highlights" to F1NewsArt.PIT_CREW,
            // d — qualifying
            "Qualifying report" to F1NewsArt.QUALIFYING,
            "Pole position claimed" to F1NewsArt.QUALIFYING,
            "Fastest lap of the weekend" to F1NewsArt.QUALIFYING,
            "Sprint format confirmed" to F1NewsArt.QUALIFYING,
            "Practice pace analysis" to F1NewsArt.QUALIFYING,
            // e — calendar / circuit
            "Calendar revealed" to F1NewsArt.CALENDAR,
            "Schedule update for next year" to F1NewsArt.CALENDAR,
            "Circuit guide" to F1NewsArt.CALENDAR,
            "Venue confirmed" to F1NewsArt.CALENDAR,
            "Tickets on sale" to F1NewsArt.CALENDAR,
            // f — championship / trophy
            "Title fight intensifies" to F1NewsArt.TROPHY,
            "Champion crowned" to F1NewsArt.TROPHY,
            "Trophy lift in pictures" to F1NewsArt.TROPHY,
            "Points haul reviewed" to F1NewsArt.TROPHY,
            "Standings tighten" to F1NewsArt.TROPHY,
            "Award announced for the season" to F1NewsArt.TROPHY
        )
        for ((title, expected) in cases) {
            assertEquals("title=$title", expected, f1NewsTopic(story(title)))
            assertEquals("title=$title", expected, f1NewsArt(story(title)))
        }
    }

    @Test
    fun keywordsAreCaseInsensitiveAndAlsoMatchTheSummary() {
        assertEquals(F1NewsArt.RACE_ACTION, f1NewsTopic(story("GRAND PRIX NOTEBOOK")))
        assertEquals(F1NewsArt.PIT_CREW, f1NewsTopic(story("Weekend notebook", "A look inside the GARAGE.")))
        assertEquals(F1NewsArt.DRIVER_HELMET, f1NewsTopic(story("Notebook", "The driver explains.")))
    }

    @Test
    fun firstMatchingGroupWins() {
        // race/win (a) comes before driver (b)
        assertEquals(F1NewsArt.RACE_ACTION, f1NewsTopic(story("Driver wins season opener")))
        // team (c) comes before qualifying (d)
        assertEquals(F1NewsArt.PIT_CREW, f1NewsTopic(story("Team principal on qualifying")))
        // circuit (e) comes before title (f)
        assertEquals(F1NewsArt.CALENDAR, f1NewsTopic(story("Title decider circuit confirmed")))
        // race (a) comes before calendar (e)
        assertEquals(F1NewsArt.RACE_ACTION, f1NewsTopic(story("Race schedule for Sunday")))
    }

    @Test
    fun storiesWithoutKeywordsFallBackToAStableIdHash() {
        val a = story("Notebook one", id = "story-42")
        val sameIdDifferentWording = story("Another headline entirely", id = "story-42")
        assertEquals(f1NewsArt(a), f1NewsArt(sameIdDifferentWording))
        assertEquals(f1NewsArt(a), f1NewsArt(a))
        // Repeated story keeps the same thumbnail when it reappears later in the feed.
        val list = f1NewsArtList(listOf(a, story("Grand Prix report", id = "x"), a))
        assertEquals(list[0], list[2])
    }

    @Test
    fun unknownStoriesSpreadAcrossAllSixTopics() {
        val unknown = (0 until 60).map { story("Paddock notebook $it", id = "unknown-$it") }
        assertTrue(unknown.all { f1NewsTopic(it) == null })
        val used = unknown.map { f1NewsArt(it) }.toSet()
        assertEquals(F1NewsArt.entries.toSet(), used)
    }

    @Test
    fun fallbackListAvoidsAdjacentRepeatsWhenAvoidable() {
        // Find two distinct keyword-free ids that individually hash to the same topic.
        val byArt = HashMap<F1NewsArt, String>()
        var first: String? = null
        var second: String? = null
        var collided: F1NewsArt? = null
        for (i in 0 until 500) {
            val id = "plain-$i"
            val art = f1NewsArt(F1NewsItem(id, "Paddock notebook", "", "", 0L))
            if (byArt.containsKey(art)) {
                first = byArt[art]
                second = id
                collided = art
                break
            }
            byArt[art] = id
        }
        assertTrue("expected a fallback hash collision in 500 ids", first != null && second != null)
        val one = F1NewsItem(first!!, "Paddock notebook", "", "", 0L)
        val two = F1NewsItem(second!!, "Paddock notebook", "", "", 0L)
        assertEquals(collided, f1NewsArt(one))
        assertEquals(collided, f1NewsArt(two))
        val assigned = f1NewsArtList(listOf(one, two, one, two))
        assertEquals(assigned.toSet().size, 2)
        for (i in 1 until assigned.size) {
            assertNotEquals("adjacent cards must differ", assigned[i - 1], assigned[i])
        }
        // The first card keeps its plain stable hash.
        assertEquals(f1NewsArt(one), assigned[0])
        assertNotEquals(f1NewsArt(two), assigned[1])
        assertNotEquals(assigned[2], assigned[1])
        // Keyword-matched neighbors may legitimately share their topic.
        val matched = f1NewsArtList(listOf(story("Race one"), story("Race two")))
        assertEquals(listOf(F1NewsArt.RACE_ACTION, F1NewsArt.RACE_ACTION), matched)
    }

    @Test
    fun userAgentTracksAppVersionSeries() {
        assertEquals("Aranya/2.4 (Android; Arena)", arenaUserAgent("2.4.0"))
        assertEquals("Aranya/2.3 (Android; Arena)", arenaUserAgent("2.3.1"))
        assertEquals("Aranya/2.4 (Android; Arena)", arenaUserAgent("2.4"))
        assertEquals("Aranya/3 (Android; Arena)", arenaUserAgent("3"))
        assertFalse(arenaUserAgent("2.4.0").contains("2.3"))
    }

    @Test
    fun feedLinksAcceptOnlyAbsoluteHttpAndHttps() {
        assertTrue(isSafeFeedLink("https://www.espncricinfo.com/series/a"))
        assertTrue(isSafeFeedLink("http://example.com/path?q=1"))
        assertTrue(isSafeFeedLink("  https://www.formula1.com/en/latest/article/a.1  "))
        assertTrue(isSafeFeedLink("HTTPS://EXAMPLE.COM/x"))
        for (bad in listOf(
            null, "", "   ", "example.com", "//example.com/x",
            "javascript:alert(1)", "JavaScript:alert(2)", "intent://scan/#Intent;scheme=zxing;end",
            "file:///etc/passwd", "ftp://example.com/a", "mailto:someone@example.com",
            "data:text/html,hi", "https://", "http:///path", "https://exa mple.com/a",
            "content://com.example/secret"
        )) {
            assertFalse("must reject: $bad", isSafeFeedLink(bad))
        }
    }
}

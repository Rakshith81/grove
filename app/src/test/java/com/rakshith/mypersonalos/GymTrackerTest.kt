package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.ui.gym.DEFAULT_GYM_TARGET
import com.rakshith.mypersonalos.ui.gym.GymStats
import com.rakshith.mypersonalos.ui.gym.gymNudge
import com.rakshith.mypersonalos.ui.gym.gymStats
import com.rakshith.mypersonalos.ui.gym.weekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GymTrackerTest {
    // Monday 21 Dec 2026 .. Sunday 27 Dec 2026
    private val today = LocalDate.of(2026, 12, 26)

    @Test
    fun emptyWeekStartsAtZeroAndTodayIsMarked() {
        val stats = gymStats(emptyList(), 4, today)
        assertEquals(4, stats.target)
        assertEquals(0, stats.sessionsThisWeek)
        assertEquals(4, stats.remaining)
        assertEquals(0f, stats.progress)
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.bestStreak)
        assertFalse(stats.hasSessionToday)
        assertEquals(7, stats.weekDays.size)
        assertEquals(1, stats.weekDays.count { it.state.name == "TODAY" })
        assertEquals(LocalDate.of(2026, 12, 21), stats.weekDays.first().date)
        assertEquals(LocalDate.of(2026, 12, 27), stats.weekDays.last().date)
        assertEquals(LocalDate.of(2026, 12, 21), weekStart(today))
    }

    @Test
    fun countsDistinctSessionsInTheMondayToSundayWeek() {
        val dates = listOf(
            "2026-12-20", // Sunday of the previous week
            "2026-12-21", "2026-12-23", "2026-12-25",
            "2026-12-25", // duplicate cannot double count
            "2026-12-27"  // future session must be ignored
        )
        val stats = gymStats(dates, 4, today)
        assertEquals(3, stats.sessionsThisWeek)
        assertEquals(1, stats.remaining)
        assertEquals(0.75f, stats.progress)
        assertEquals(4, stats.totalSessions) // 20, 21, 23, 25 (27 ignored as future)
        assertFalse(stats.hasSessionToday) // today (26th) has no session in this case
        assertEquals(3, stats.weekDays.count { it.state.name == "DONE" })
        assertEquals(1, stats.weekDays.count { it.state.name == "TODAY" })
        assertEquals(3, stats.weekDays.count { it.state.name == "REST" })
    }

    @Test
    fun inProgressWeekDoesNotBreakPreviousStreak() {
        // 4 sessions in each of the two previous weeks, only one so far this week.
        val dates = listOf(
            "2026-12-07", "2026-12-08", "2026-12-09", "2026-12-10",
            "2026-12-14", "2026-12-15", "2026-12-16", "2026-12-17",
            "2026-12-21"
        )
        val stats = gymStats(dates, 4, today)
        assertEquals(1, stats.sessionsThisWeek)
        assertEquals(2, stats.currentStreak)
        assertEquals(2, stats.bestStreak)
        assertFalse(stats.weekMet)
    }

    @Test
    fun meetingCurrentWeekExtendsStreak() {
        val dates = listOf(
            "2026-12-07", "2026-12-08", "2026-12-09", "2026-12-10",
            "2026-12-14", "2026-12-15", "2026-12-16", "2026-12-17",
            "2026-12-21", "2026-12-22", "2026-12-23", "2026-12-24"
        )
        val stats = gymStats(dates, 4, today)
        assertTrue(stats.weekMet)
        assertEquals(0, stats.remaining)
        assertEquals(1f, stats.progress)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
    }

    @Test
    fun missedWeekResetsAStreakAndBestIsKept() {
        // Met weeks: 9 Nov, 16 Nov, gap 23 Nov, met 30 Nov. Current week in progress.
        val dates = listOf(
            "2026-11-09", "2026-11-10", "2026-11-11", "2026-11-12",
            "2026-11-16", "2026-11-17", "2026-11-18", "2026-11-19",
            "2026-11-30", "2026-12-01", "2026-12-02", "2026-12-03"
        )
        val stats = gymStats(dates, 4, today)
        assertEquals(0, stats.currentStreak)
        assertEquals(2, stats.bestStreak)
    }

    @Test
    fun restDaysAreNeutralAndDoNotCount() {
        val stats = gymStats(listOf("2026-12-21", "2026-12-23", "2026-12-25"), 4, today)
        assertFalse(stats.weekMet)
        assertEquals(3, stats.sessionsThisWeek)
        // 3 sessions with rest days is still short of a 4-session week.
        assertEquals(0, stats.currentStreak)
    }

    @Test
    fun sundayStaysInTheSameMondayFirstWeek() {
        val sunday = LocalDate.of(2026, 12, 27)
        val stats = gymStats(
            listOf("2026-12-21", "2026-12-22", "2026-12-23", "2026-12-24"),
            4,
            sunday
        )
        assertEquals(LocalDate.of(2026, 12, 21), weekStart(sunday))
        assertEquals(4, stats.sessionsThisWeek)
        assertTrue(stats.weekMet)
        assertEquals(1, stats.currentStreak)
    }

    @Test
    fun historyHasTwelveWeeksEndingWithCurrent() {
        val stats = gymStats(emptyList(), 4, today)
        assertEquals(12, stats.history.size)
        assertTrue(stats.history.last().isCurrent)
        assertEquals(LocalDate.of(2026, 12, 21), stats.history.last().weekStart)
        assertEquals(LocalDate.of(2026, 10, 5), stats.history.first().weekStart)
    }

    @Test
    fun targetIsClampedToSupportedRange() {
        assertEquals(3, gymStats(emptyList(), 0, today).target)
        assertEquals(6, gymStats(emptyList(), 99, today).target)
    }

    @Test
    fun nudgeOnlyMentionsAStreakWhenOneExists() {
        val threeInAWeek = gymStats(listOf("2026-12-21", "2026-12-22", "2026-12-23"), 4, today)
        assertEquals("One more session to hit your weekly target.", gymNudge(threeInAWeek))

        val afterAQualifiedWeek = gymStats(
            listOf(
                "2026-12-14", "2026-12-15", "2026-12-16", "2026-12-17",
                "2026-12-21", "2026-12-22", "2026-12-23"
            ),
            4,
            today
        )
        assertEquals("One more gym day keeps the streak alive.", gymNudge(afterAQualifiedWeek))
    }
}

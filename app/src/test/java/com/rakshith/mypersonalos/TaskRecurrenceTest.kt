package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.ui.tasks.RepeatKind
import com.rakshith.mypersonalos.ui.tasks.TaskRecurrence
import com.rakshith.mypersonalos.ui.tasks.recurrenceDates
import com.rakshith.mypersonalos.ui.tasks.toWeekdayMask
import com.rakshith.mypersonalos.ui.tasks.toWeekdays
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskRecurrenceTest {
    private fun dates(
        start: String,
        kind: RepeatKind,
        interval: Int = 1,
        days: Set<DayOfWeek> = emptySet(),
        until: String? = null,
        horizon: String = "2026-12-31"
    ) = recurrenceDates(
        start = LocalDate.parse(start),
        recurrence = TaskRecurrence(kind, interval, days, until?.let(LocalDate::parse)),
        horizon = LocalDate.parse(horizon)
    )

    @Test
    fun dailyEveryTwoDays() {
        assertEquals(
            listOf("2026-01-01", "2026-01-03", "2026-01-05", "2026-01-07", "2026-01-09"),
            dates("2026-01-01", RepeatKind.DAILY, interval = 2, horizon = "2026-01-10")
                .map(LocalDate::toString)
        )
    }

    @Test
    fun weekdaysSkipTheWeekend() {
        assertEquals(
            listOf("2026-01-02", "2026-01-05", "2026-01-06", "2026-01-07", "2026-01-08", "2026-01-09"),
            dates("2026-01-02", RepeatKind.WEEKDAYS, horizon = "2026-01-09")
                .map(LocalDate::toString)
        )
    }

    @Test
    fun weeklySelectedDays() {
        assertEquals(
            listOf("2026-01-05", "2026-01-07", "2026-01-12", "2026-01-14"),
            dates(
                "2026-01-05",
                RepeatKind.WEEKLY,
                days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
                horizon = "2026-01-14"
            ).map(LocalDate::toString)
        )
    }

    @Test
    fun weeklyIntervalKeepsItsRhythm() {
        assertEquals(
            listOf("2026-01-05", "2026-01-07", "2026-01-19", "2026-01-21"),
            dates(
                "2026-01-05",
                RepeatKind.WEEKLY,
                interval = 2,
                days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
                horizon = "2026-01-31"
            ).map(LocalDate::toString)
        )
    }

    @Test
    fun monthlyClampsToShortMonths() {
        assertEquals(
            listOf("2026-01-31", "2026-02-28", "2026-03-31", "2026-04-30"),
            dates("2026-01-31", RepeatKind.MONTHLY, horizon = "2026-04-30")
                .map(LocalDate::toString)
        )
    }

    @Test
    fun yearlyClampsLeapDay() {
        assertEquals(
            listOf("2024-02-29", "2025-02-28", "2026-02-28"),
            dates("2024-02-29", RepeatKind.YEARLY, horizon = "2026-12-31")
                .map(LocalDate::toString)
        )
    }

    @Test
    fun endDateIsInclusive() {
        assertEquals(
            listOf("2026-01-01", "2026-01-02"),
            dates("2026-01-01", RepeatKind.DAILY, until = "2026-01-02", horizon = "2026-01-31")
                .map(LocalDate::toString)
        )
    }

    @Test
    fun weekdayMaskRoundTrips() {
        val days = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY)
        assertEquals(days, days.toWeekdayMask().toWeekdays())
    }
}

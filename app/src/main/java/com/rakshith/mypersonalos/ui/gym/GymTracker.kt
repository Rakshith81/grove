package com.rakshith.mypersonalos.ui.gym

import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/**
 * Pure weekly-gym tracker math shared by Tasks, Forge and Home.
 *
 * Rules (kept deliberately simple and transparent):
 *  - One session per calendar day (the session set is keyed by ISO date).
 *  - The week runs Monday..Sunday.
 *  - A week counts when it has at least [target] sessions. Rest days are neutral
 *    and never break a streak on their own.
 *  - Streaks are counted in complete/qualified weeks: the current week does not
 *    break a streak while it is still in progress; it extends the streak as
 *    soon as the target is met.
 */
const val DEFAULT_GYM_TARGET = 4
const val GYM_TARGET_MIN = 3
const val GYM_TARGET_MAX = 6
val GYM_TARGET_OPTIONS = listOf(3, 4, 5, 6)

fun normalizeGymTarget(target: Int): Int = target.coerceIn(GYM_TARGET_MIN, GYM_TARGET_MAX)

enum class GymDayState { DONE, TODAY, REST }

data class GymDayStatus(
    val date: LocalDate,
    /** Monday-first single-letter label (M T W T F S S). */
    val letter: String,
    val state: GymDayState
)

data class GymWeekBar(
    val weekStart: LocalDate,
    val sessions: Int,
    val metTarget: Boolean,
    val isCurrent: Boolean
)

data class GymStats(
    val today: LocalDate,
    val target: Int,
    val sessionsThisWeek: Int,
    val remaining: Int,
    val progress: Float,
    val currentStreak: Int,
    val bestStreak: Int,
    val hasSessionToday: Boolean,
    val weekDays: List<GymDayStatus>,
    val history: List<GymWeekBar>,
    val totalSessions: Int
) {
    val weekMet: Boolean get() = sessionsThisWeek >= target

    /** Forge plan day for today: Monday = 1 (Push) .. Sunday = 7 (Recovery). */
    val todayPlanIndex: Int get() = planDayIndex(today)
}

fun weekStart(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))

/** Monday-first day index matching Forge's WorkoutDays / ForgePhases order. */
fun planDayIndex(date: LocalDate): Int = date.dayOfWeek.value

/**
 * Build the weekly gym summary from recorded session dates. Unparseable or
 * future dates are ignored so a clock change or bad import cannot inflate the
 * count or streak.
 */
fun gymStats(
    sessionDates: Collection<String>,
    target: Int = DEFAULT_GYM_TARGET,
    today: LocalDate = LocalDate.now(),
    historyWeeks: Int = 12
): GymStats {
    val weeklyTarget = normalizeGymTarget(target)
    val weeks = historyWeeks.coerceAtLeast(1)
    val dates = sessionDates
        .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
        .filter { !it.isAfter(today) }
        .toSet()

    val currentWeekStart = weekStart(today)
    val counts = dates.groupingBy { weekStart(it) }.eachCount()

    fun count(week: LocalDate): Int = counts[week] ?: 0

    val thisWeek = count(currentWeekStart)
    val hasToday = today in dates
    val earliestWeek = dates.minOfOrNull { weekStart(it) } ?: currentWeekStart

    // Current streak: qualified weeks in a row ending this week (if met) or last week.
    var currentStreak = 0
    var cursor = if (thisWeek >= weeklyTarget) currentWeekStart else currentWeekStart.minusWeeks(1)
    while (cursor >= earliestWeek && count(cursor) >= weeklyTarget) {
        currentStreak++
        cursor = cursor.minusWeeks(1)
    }

    // Best streak over all recorded weeks. The in-progress current week is
    // skipped (neither counted nor treated as a break) until it is met.
    var bestStreak = 0
    var run = 0
    var week = earliestWeek
    while (!week.isAfter(currentWeekStart)) {
        val met = count(week) >= weeklyTarget
        if (week == currentWeekStart && !met) {
            // Still in progress: neutral.
        } else if (met) {
            run++
            if (run > bestStreak) bestStreak = run
        } else {
            run = 0
        }
        week = week.plusWeeks(1)
    }

    val history = (weeks - 1 downTo 0).map { back ->
        val start = currentWeekStart.minusWeeks(back.toLong())
        val sessions = count(start)
        GymWeekBar(
            weekStart = start,
            sessions = sessions,
            metTarget = sessions >= weeklyTarget,
            isCurrent = back == 0
        )
    }

    val weekDays = (0L..6L).map { offset ->
        val date = currentWeekStart.plusDays(offset)
        val state = when {
            date in dates -> GymDayState.DONE
            date == today -> GymDayState.TODAY
            else -> GymDayState.REST
        }
        GymDayStatus(
            date = date,
            letter = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.ROOT),
            state = state
        )
    }

    return GymStats(
        today = today,
        target = weeklyTarget,
        sessionsThisWeek = thisWeek,
        remaining = (weeklyTarget - thisWeek).coerceAtLeast(0),
        progress = (thisWeek.toFloat() / weeklyTarget).coerceIn(0f, 1f),
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        hasSessionToday = hasToday,
        weekDays = weekDays,
        history = history,
        totalSessions = dates.size
    )
}

/** Short human nudge that matches the weekly-target / streak model. */
fun gymNudge(stats: GymStats): String = when {
    stats.weekMet && stats.currentStreak > 0 ->
        "Target met. ${stats.currentStreak}-week streak is alive."
    stats.weekMet -> "Target met — strong week."
    stats.remaining == 1 && stats.currentStreak > 0 ->
        "One more gym day keeps the streak alive."
    stats.remaining == 1 -> "One more session to hit your weekly target."
    stats.sessionsThisWeek == 0 -> "${stats.target} sessions this week — start with today's plan."
    else -> "${stats.remaining} more sessions to hit your weekly target."
}

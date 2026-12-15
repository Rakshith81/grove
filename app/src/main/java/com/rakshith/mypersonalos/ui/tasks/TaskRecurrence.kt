package com.rakshith.mypersonalos.ui.tasks

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/** How a task repeats. Weekdays is a fixed Monday–Friday pattern. */
enum class RepeatKind {
    NONE,
    DAILY,
    WEEKDAYS,
    WEEKLY,
    MONTHLY,
    YEARLY;

    companion object {
        fun from(value: String?): RepeatKind =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NONE
    }
}

/**
 * A self-contained repeat rule.
 *
 * Instances are stored as ordinary tasks. Each copy keeps the same [seriesId]
 * and rule, which makes every occurrence editable, completable and removable
 * without a second table or a background scheduler.
 */
data class TaskRecurrence(
    val kind: RepeatKind = RepeatKind.NONE,
    val interval: Int = 1,
    /** Selected weekdays for WEEKLY. Empty means the start date's weekday. */
    val days: Set<DayOfWeek> = emptySet(),
    /** Inclusive last date for the series, or null for an open-ended series. */
    val until: LocalDate? = null
) {
    val repeats: Boolean get() = kind != RepeatKind.NONE

    fun normalized(): TaskRecurrence = copy(
        interval = interval.coerceIn(1, 99),
        days = if (kind == RepeatKind.WEEKLY) days else emptySet()
    )

    /** Compact chip text, e.g. "Daily" or "Every 2 weeks". */
    fun shortLabel(): String? = when (kind) {
        RepeatKind.NONE -> null
        RepeatKind.DAILY -> if (interval == 1) "Daily" else "Every $interval days"
        RepeatKind.WEEKDAYS -> "Weekdays"
        RepeatKind.WEEKLY -> if (interval == 1) "Weekly" else "Every $interval weeks"
        RepeatKind.MONTHLY -> if (interval == 1) "Monthly" else "Every $interval months"
        RepeatKind.YEARLY -> if (interval == 1) "Yearly" else "Every $interval years"
    }

    /** Full sentence shown under the repeat controls. */
    fun summary(start: LocalDate): String {
        val every = when (kind) {
            RepeatKind.NONE -> return "Does not repeat"
            RepeatKind.WEEKDAYS -> "Every weekday"
            RepeatKind.DAILY -> if (interval == 1) "Every day" else "Every $interval days"
            RepeatKind.WEEKLY -> {
                val chosen = if (days.isEmpty()) setOf(start.dayOfWeek) else days
                val names = chosen.sortedBy { it.value }.joinToString(", ") {
                    it.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
                }
                if (interval == 1) "Every week on $names" else "Every $interval weeks on $names"
            }
            RepeatKind.MONTHLY -> {
                val day = ordinal(start.dayOfMonth)
                if (interval == 1) "Every month on the $day" else "Every $interval months on the $day"
            }
            RepeatKind.YEARLY -> {
                val formatted = start.format(DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault()))
                if (interval == 1) "Every year on $formatted" else "Every $interval years on $formatted"
            }
        }
        return until?.let {
            "$every, until ${it.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))}"
        } ?: every
    }
}

/** Build a rule from the flat values stored in Room. */
fun taskRecurrence(
    kind: String,
    interval: Int,
    daysMask: Int,
    until: String?
): TaskRecurrence = TaskRecurrence(
    kind = RepeatKind.from(kind),
    interval = interval.coerceAtLeast(1),
    days = daysMask.toWeekdays(),
    until = until?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
)

fun Set<DayOfWeek>.toWeekdayMask(): Int =
    fold(0) { mask, day -> mask or (1 shl (day.value - 1)) }

fun Int.toWeekdays(): Set<DayOfWeek> =
    DayOfWeek.values().filterTo(mutableSetOf()) { day -> this and (1 shl (day.value - 1)) != 0 }

/**
 * Every date in a series from [start] through [horizon].
 *
 * The calendar is generated from the start date rather than by adding days to
 * "today", so a rule like "every 2 weeks" stays on its original rhythm even if
 * the app is not opened for a while. The result is bounded by the horizon and
 * by the optional end date.
 */
fun recurrenceDates(
    start: LocalDate,
    recurrence: TaskRecurrence,
    horizon: LocalDate
): List<LocalDate> {
    val rule = recurrence.normalized()
    val end = rule.until?.let { if (it.isBefore(horizon)) it else horizon } ?: horizon
    if (rule.kind == RepeatKind.NONE || end.isBefore(start)) return emptyList()
    val step = rule.interval.toLong()

    return when (rule.kind) {
        RepeatKind.NONE -> emptyList()

        RepeatKind.DAILY -> generateSequence(start) { it.plusDays(step) }
            .takeWhile { !it.isAfter(end) }
            .toList()

        RepeatKind.WEEKDAYS -> generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .filter {
                it == start ||
                    (it.dayOfWeek != DayOfWeek.SATURDAY && it.dayOfWeek != DayOfWeek.SUNDAY)
            }
            .toList()

        RepeatKind.WEEKLY -> {
            val weekdays = rule.days.ifEmpty { setOf(start.dayOfWeek) }
            val anchor = start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            generateSequence(start) { it.plusDays(1) }
                .takeWhile { !it.isAfter(end) }
                .filter { date ->
                    date == start || (
                        date.dayOfWeek in weekdays &&
                            ChronoUnit.WEEKS.between(
                                anchor,
                                date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                            ) % rule.interval == 0L
                        )
                }
                .toList()
        }

        RepeatKind.MONTHLY -> buildList {
            var month = YearMonth.from(start)
            val lastMonth = YearMonth.from(end)
            while (!month.isAfter(lastMonth)) {
                val gap = ChronoUnit.MONTHS.between(YearMonth.from(start), month)
                if (gap % rule.interval == 0L) {
                    val day = month.atDay(minOf(start.dayOfMonth, month.lengthOfMonth()))
                    if (!day.isBefore(start) && !day.isAfter(end)) add(day)
                }
                month = month.plusMonths(1)
            }
        }

        RepeatKind.YEARLY -> buildList {
            var year = start.year
            while (year <= end.year) {
                if ((year - start.year) % rule.interval == 0) {
                    val month = YearMonth.of(year, start.month)
                    val day = month.atDay(minOf(start.dayOfMonth, month.lengthOfMonth()))
                    if (!day.isBefore(start) && !day.isAfter(end)) add(day)
                }
                year += rule.interval
            }
        }
    }
}

private fun ordinal(value: Int): String {
    val suffix = when {
        value % 100 in 11..13 -> "th"
        value % 10 == 1 -> "st"
        value % 10 == 2 -> "nd"
        value % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$value$suffix"
}

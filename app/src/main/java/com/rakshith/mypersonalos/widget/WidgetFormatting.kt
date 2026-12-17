package com.rakshith.mypersonalos.widget

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Pure formatting helpers shared by the home-screen widgets. */
object WidgetFormatting {
    fun dayHeading(date: LocalDate = LocalDate.now()): String {
        val formatted = date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
            .uppercase(Locale.getDefault())
        return "TODAY · $formatted"
    }

    fun tasksSummary(totalToday: Int, doneToday: Int, overdue: Int): String {
        val base = when {
            totalToday == 0 && overdue == 0 -> "Nothing scheduled today"
            totalToday == 0 -> "$overdue overdue task${if (overdue == 1) "" else "s"}"
            totalToday == doneToday -> "All $totalToday done today"
            else -> "$doneToday of $totalToday done today"
        }
        return if (totalToday > 0 && overdue > 0) "$base · $overdue overdue" else base
    }
}

package com.rakshith.mypersonalos.ui.health

import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

data class HealthExercise(
    val id: String,
    val dayIndex: Int,
    val name: String,
    val sets: String,
    val reps: String,
    val tempo: String,
    val sortOrder: Int,
    val completedWeek: String?
)

data class DietMeal(
    val id: String,
    val name: String,
    val items: String,
    val proteinGrams: Int,
    val costPaise: Long,
    val sortOrder: Int,
    val completedDate: String?
)

data class WorkoutDay(val index: Int, val title: String, val focus: String)

val WorkoutDays = listOf(
    WorkoutDay(1, "Push", "Chest, shoulders, triceps"),
    WorkoutDay(2, "Pull", "Back, rear delts, biceps, abs"),
    WorkoutDay(3, "Legs", "Controlled volume"),
    WorkoutDay(4, "Upper body", "Chest, back, abs"),
    WorkoutDay(5, "Shoulders & arms", "Delts, biceps, triceps"),
    WorkoutDay(6, "Core & conditioning", "Abs, weak-point touch-up"),
    WorkoutDay(7, "Rest & recovery", "Hydration and sleep")
)

/** ISO week key, e.g. 2026-W50. Weekly checklists reset naturally when this changes. */
fun currentWeekKey(date: LocalDate = LocalDate.now()): String {
    val fields = WeekFields.of(Locale.ROOT)
    val year = date.get(fields.weekBasedYear())
    val week = date.get(fields.weekOfWeekBasedYear())
    return "$year-W${week.toString().padStart(2, '0')}"
}

package com.rakshith.mypersonalos.ui.health.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One exercise inside the weekly plan. The checklist is week-scoped: an
 * exercise stores the ISO week it was ticked in, so a new week starts clean
 * without losing the plan itself.
 */
@Entity(tableName = "workout_exercises", indices = [Index("dayIndex")])
data class WorkoutExerciseEntity(
    @PrimaryKey val id: String,
    val dayIndex: Int,
    val name: String,
    val sets: String,
    val reps: String,
    val tempo: String,
    val sortOrder: Int,
    val completedWeek: String? = null
)

/** One meal in the daily diet plan. Completion is tracked per calendar day. */
@Entity(tableName = "diet_meals", indices = [Index("sortOrder")])
data class DietMealEntity(
    @PrimaryKey val id: String,
    val name: String,
    val items: String,
    val proteinGrams: Int,
    val costPaise: Long,
    val sortOrder: Int,
    val completedDate: String? = null
)

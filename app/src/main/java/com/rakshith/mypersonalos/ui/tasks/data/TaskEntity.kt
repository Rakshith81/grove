package com.rakshith.mypersonalos.ui.tasks.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index("scheduledDate"),
        Index("isCompleted"),
        Index(value = ["seriesId", "scheduledDate"], unique = true)
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val scheduledDate: String,
    val scheduledMinute: Int?,
    val reminderEnabled: Boolean = false,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    /** NONE, DAILY, WEEKDAYS, WEEKLY, MONTHLY or YEARLY. */
    val repeatKind: String = "NONE",
    /** Daily/weekly/monthly/yearly spacing. Weekdays always use 1. */
    val repeatInterval: Int = 1,
    /** Weekly selected days as a Monday-first bit mask. 0 means the start date's weekday. */
    val repeatDays: Int = 0,
    /** ISO local date after which the series stops, or null for no end. */
    val repeatUntil: String? = null,
    /** Shared by every occurrence of one repeating task; null for a one-off. */
    val seriesId: String? = null
)

@Entity(tableName = "habits")
data class HabitEntity(@PrimaryKey val id: String, val title: String, val createdAtMillis: Long)

@Entity(tableName = "habit_check_ins", primaryKeys = ["habitId", "date"])
data class HabitCheckInEntity(val habitId: String, val date: String, val isComplete: Boolean, val completedAtMillis: Long?)

@Entity(tableName = "task_notes", indices = [Index("createdAtMillis")])
data class TaskNoteEntity(@PrimaryKey val id: String, val title: String, val body: String, val createdAtMillis: Long)

@Entity(tableName = "life_records", indices = [Index("spaceKey"), Index("createdAtMillis")])
data class LifeRecordEntity(
    @PrimaryKey val id: String,
    val spaceKey: String,
    val recordType: String,
    val title: String,
    val detail: String,
    val metricOne: Long?,
    val metricTwo: Double?,
    val createdAtMillis: Long
)

/**
 * One gym session per calendar day, shared by Tasks and Forge so ticking the
 * gym task and finishing a Forge session write the same record.
 */
@Entity(tableName = "gym_sessions")
data class GymSessionEntity(
    @PrimaryKey val date: String,
    val dayIndex: Int = 1,
    val completedAtMillis: Long
)

/** Single-row weekly gym target (sessions per week), shared by every screen. */
@Entity(tableName = "gym_settings")
data class GymSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val weeklyTarget: Int = 4
)

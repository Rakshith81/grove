package com.rakshith.mypersonalos.ui.tasks

enum class Priority { HIGH, MEDIUM, LOW }

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val priority: Priority,
    /** ISO local date, for example 2026-10-02. */
    val scheduledDate: String,
    /** Minutes after midnight, or null when the task has no set time. */
    val scheduledMinute: Int?,
    val reminderEnabled: Boolean,
    val isCompleted: Boolean,
    val completedAtMillis: Long?,
    val recurrence: TaskRecurrence = TaskRecurrence(),
    /** Shared by every occurrence of one repeating task; null for a one-off. */
    val seriesId: String? = null
)

data class Habit(val id: String, val title: String)
data class TaskNote(val id: String, val title: String, val body: String, val createdAtMillis: Long)

package com.rakshith.mypersonalos.ui.tasks.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tasks", indices = [Index("scheduledDate"), Index("isCompleted")])
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val scheduledDate: String,
    val scheduledMinute: Int?,
    val reminderEnabled: Boolean = false,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null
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

@Entity(tableName = "ai_chat_messages", indices = [Index(value = ["conversationKey", "createdAtMillis"])])
data class AiChatMessageEntity(
    @PrimaryKey val id: String,
    val conversationKey: String,
    val sender: String,
    val text: String,
    val createdAtMillis: Long
)

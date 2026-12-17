package com.rakshith.mypersonalos.ui.tasks.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY scheduledDate ASC, scheduledMinute ASC, title COLLATE NOCASE ASC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE scheduledDate = :today ORDER BY isCompleted ASC, scheduledMinute ASC, title COLLATE NOCASE ASC")
    suspend fun getTodayTasksForWidget(today: String): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE scheduledDate < :today AND isCompleted = 0 ORDER BY scheduledDate ASC, scheduledMinute ASC, title COLLATE NOCASE ASC")
    suspend fun getOverdueTasksForWidget(today: String): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTask(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE seriesId = :seriesId ORDER BY scheduledDate ASC")
    suspend fun tasksInSeries(seriesId: String): List<TaskEntity>

    @Query("SELECT scheduledDate FROM tasks WHERE seriesId = :seriesId")
    suspend fun datesInSeries(seriesId: String): List<String>

    @Query("SELECT * FROM tasks WHERE reminderEnabled = 1 AND isCompleted = 0")
    suspend fun getActiveReminderTasks(): List<TaskEntity>

    @Upsert
    suspend fun save(task: TaskEntity)

    @Upsert
    suspend fun saveTasks(tasks: List<TaskEntity>)

    @Query("UPDATE tasks SET isCompleted = :done, completedAtMillis = :completedAt WHERE id = :id")
    suspend fun setCompleted(id: String, done: Boolean, completedAt: Long?)

    @Query("UPDATE tasks SET isCompleted = 1, completedAtMillis = :completedAt WHERE scheduledDate = :date AND isCompleted = 0")
    suspend fun completeDay(date: String, completedAt: Long)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("SELECT * FROM habits ORDER BY createdAtMillis ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabits(): List<HabitEntity>

    @Upsert
    suspend fun saveHabit(habit: HabitEntity)

    @Upsert
    suspend fun saveHabits(habits: List<HabitEntity>)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: String)

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Query("SELECT * FROM habit_check_ins WHERE date = :date")
    fun observeCheckIns(date: String): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_check_ins")
    fun observeAllCheckIns(): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_check_ins")
    suspend fun getAllCheckIns(): List<HabitCheckInEntity>

    @Upsert
    suspend fun saveCheckIn(checkIn: HabitCheckInEntity)

    @Upsert
    suspend fun saveCheckIns(checkIns: List<HabitCheckInEntity>)

    @Query("DELETE FROM habit_check_ins")
    suspend fun deleteAllCheckIns()

    @Query("SELECT * FROM task_notes ORDER BY createdAtMillis DESC")
    fun observeNotes(): Flow<List<TaskNoteEntity>>

    @Query("SELECT * FROM task_notes")
    suspend fun getAllNotes(): List<TaskNoteEntity>

    @Upsert
    suspend fun saveNote(note: TaskNoteEntity)

    @Upsert
    suspend fun saveNotes(notes: List<TaskNoteEntity>)

    @Query("DELETE FROM task_notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("DELETE FROM task_notes")
    suspend fun deleteAllNotes()

    @Query("SELECT * FROM life_records WHERE spaceKey = :spaceKey ORDER BY createdAtMillis DESC")
    fun observeLifeRecords(spaceKey: String): Flow<List<LifeRecordEntity>>

    @Query("SELECT * FROM life_records")
    suspend fun getAllLifeRecords(): List<LifeRecordEntity>

    @Upsert
    suspend fun saveLifeRecord(record: LifeRecordEntity)

    @Upsert
    suspend fun saveLifeRecords(records: List<LifeRecordEntity>)

    @Query("DELETE FROM life_records WHERE id = :id")
    suspend fun deleteLifeRecord(id: String)

    @Query("DELETE FROM life_records")
    suspend fun deleteAllLifeRecords()

    @Query("SELECT * FROM ai_chat_messages WHERE conversationKey = :conversationKey ORDER BY createdAtMillis ASC")
    fun observeAiMessages(conversationKey: String): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages")
    suspend fun getAllAiMessages(): List<AiChatMessageEntity>

    @Upsert
    suspend fun saveAiMessage(message: AiChatMessageEntity)

    @Upsert
    suspend fun saveAiMessages(messages: List<AiChatMessageEntity>)

    @Query("DELETE FROM ai_chat_messages WHERE conversationKey = :conversationKey")
    suspend fun clearAiMessages(conversationKey: String)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun deleteAllAiMessages()

    /** Replace every task-side row inside one transaction when a backup is restored. */
    @Transaction
    suspend fun replaceAll(
        tasks: List<TaskEntity>,
        habits: List<HabitEntity>,
        checkIns: List<HabitCheckInEntity>,
        notes: List<TaskNoteEntity>,
        lifeRecords: List<LifeRecordEntity>,
        messages: List<AiChatMessageEntity>
    ) {
        deleteAllTasks()
        deleteAllHabits()
        deleteAllCheckIns()
        deleteAllNotes()
        deleteAllLifeRecords()
        deleteAllAiMessages()
        saveTasks(tasks)
        saveHabits(habits)
        saveCheckIns(checkIns)
        saveNotes(notes)
        saveLifeRecords(lifeRecords)
        saveAiMessages(messages)
    }
}

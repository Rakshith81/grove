package com.rakshith.mypersonalos.ui.tasks

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import com.rakshith.mypersonalos.ui.tasks.data.TaskEntity
import com.rakshith.mypersonalos.ui.tasks.data.HabitEntity
import com.rakshith.mypersonalos.ui.tasks.data.HabitCheckInEntity
import com.rakshith.mypersonalos.ui.tasks.data.TaskNoteEntity
import com.rakshith.mypersonalos.widget.TodayTasksWidgetProvider
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TaskDatabase.get(application).taskDao()
    private val _tasks = mutableStateListOf<Task>()
    private val _habits = mutableStateListOf<Habit>()
    private val _checkIns = mutableStateListOf<HabitCheckInEntity>()
    private val _allCheckIns = mutableStateListOf<HabitCheckInEntity>()
    private val _notes = mutableStateListOf<TaskNote>()
    private val checkInDate = MutableStateFlow(LocalDate.now().toString())
    val tasks: List<Task> get() = _tasks
    val habits: List<Habit> get() = _habits
    val checkIns: List<HabitCheckInEntity> get() = _checkIns
    val allCheckIns: List<HabitCheckInEntity> get() = _allCheckIns
    val notes: List<TaskNote> get() = _notes

    init {
        viewModelScope.launch {
            dao.observeTasks().collect { entries ->
                _tasks.clear()
                _tasks.addAll(entries.map { row ->
                    Task(
                        id = row.id,
                        title = row.title,
                        description = row.description,
                        priority = runCatching { Priority.valueOf(row.priority) }.getOrDefault(Priority.MEDIUM),
                        scheduledDate = row.scheduledDate,
                        scheduledMinute = row.scheduledMinute,
                        reminderEnabled = row.reminderEnabled,
                        isCompleted = row.isCompleted,
                        completedAtMillis = row.completedAtMillis
                    )
                })
            }
        }
        viewModelScope.launch {
            dao.observeHabits().collect { entries ->
                _habits.clear()
                _habits.addAll(entries.map { Habit(it.id, it.title) })
            }
        }
        viewModelScope.launch {
            checkInDate.flatMapLatest { dao.observeCheckIns(it) }.collect { entries ->
                _checkIns.clear()
                _checkIns.addAll(entries)
            }
        }
        viewModelScope.launch {
            dao.observeAllCheckIns().collect { entries ->
                _allCheckIns.clear()
                _allCheckIns.addAll(entries)
            }
        }
        viewModelScope.launch {
            dao.observeNotes().collect { entries ->
                _notes.clear()
                _notes.addAll(entries.map { TaskNote(it.id, it.title, it.body, it.createdAtMillis) })
            }
        }
    }

    fun showHabitDate(date: String) { checkInDate.value = date }

    fun tasksFor(date: String): List<Task> = _tasks.filter { it.scheduledDate == date }
    val completedTasks: List<Task> get() = _tasks.filter { it.isCompleted }
    fun pendingCount(date: String): Int = tasksFor(date).count { !it.isCompleted }
    fun doneCount(date: String): Int = tasksFor(date).count { it.isCompleted }

    val overdueTasks: List<Task>
        get() {
            val today = LocalDate.now().toString()
            return _tasks.filter { !it.isCompleted && it.scheduledDate < today }
        }

    fun habitCompleted(habitId: String, date: LocalDate): Boolean =
        _allCheckIns.any { it.habitId == habitId && it.date == date.toString() && it.isComplete }

    /**
     * Consecutive completed days ending on [endDate]. If today has not been
     * checked in yet, yesterday's run is shown instead of resetting to zero.
     */
    fun streakFor(habitId: String, endDate: LocalDate = LocalDate.now()): Int {
        val completedDates = _allCheckIns
            .asSequence()
            .filter { it.habitId == habitId && it.isComplete }
            .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
            .toSet()
        var day = if (completedDates.contains(endDate)) endDate else endDate.minusDays(1)
        var streak = 0
        while (completedDates.contains(day)) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }

    fun habitCompletionRate(habitId: String, days: Int = 30, endDate: LocalDate = LocalDate.now()): Int {
        if (days <= 0) return 0
        var done = 0
        repeat(days) { offset ->
            if (habitCompleted(habitId, endDate.minusDays(offset.toLong()))) done++
        }
        return ((done.toDouble() / days) * 100).toInt()
    }

    fun addTask(title: String, description: String, priority: Priority, date: String, time: String, reminderEnabled: Boolean = time.isNotBlank(), onSaved: (Boolean) -> Unit = {}) {
        if (title.isBlank()) { onSaved(false); return }
        val minute = time.takeIf { it.isNotBlank() }?.let { value ->
            runCatching {
                val parts = value.split(":")
                require(parts.size == 2)
                val hour = parts[0].toInt()
                val min = parts[1].toInt()
                require(hour in 0..23 && min in 0..59)
                hour * 60 + min
            }.getOrNull()
        }
        val scheduledDate = runCatching { LocalDate.parse(date).toString() }.getOrDefault(LocalDate.now().toString())
        val task = TaskEntity(
            id = java.util.UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            priority = priority.name,
            scheduledDate = scheduledDate,
            scheduledMinute = minute,
            reminderEnabled = reminderEnabled && minute != null
        )
        viewModelScope.launch(Dispatchers.IO) {
            val success = runCatching {
                dao.save(task)
                TaskReminderScheduler.schedule(getApplication(), task)
                TodayTasksWidgetProvider.updateAll(getApplication())
            }.isSuccess
            withContext(kotlinx.coroutines.Dispatchers.Main.immediate) { onSaved(success) }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        val done = !task.isCompleted
        viewModelScope.launch(Dispatchers.IO) {
            dao.setCompleted(task.id, done, if (done) System.currentTimeMillis() else null)
            if (done) TaskReminderScheduler.cancel(getApplication(), task.id)
            else TaskReminderScheduler.schedule(getApplication(), task.toEntity())
            TodayTasksWidgetProvider.updateAll(getApplication())
        }
    }

    fun updateTask(task: Task, title: String, description: String, priority: Priority, date: String, time: String, reminderEnabled: Boolean) {
        if (title.isBlank()) return
        val minute = time.takeIf { it.isNotBlank() }?.let { value ->
            runCatching {
                val parts = value.split(":")
                require(parts.size == 2)
                val hour = parts[0].toInt()
                val min = parts[1].toInt()
                require(hour in 0..23 && min in 0..59)
                hour * 60 + min
            }.getOrNull()
        }
        val scheduledDate = runCatching { LocalDate.parse(date).toString() }.getOrDefault(LocalDate.now().toString())
        val updated = TaskEntity(task.id, title.trim(), description.trim(), priority.name, scheduledDate, minute, reminderEnabled && minute != null, task.isCompleted, task.completedAtMillis)
        viewModelScope.launch(Dispatchers.IO) {
            TaskReminderScheduler.cancel(getApplication(), task.id)
            dao.save(updated)
            TaskReminderScheduler.schedule(getApplication(), updated)
            TodayTasksWidgetProvider.updateAll(getApplication())
        }
    }

    fun completeDay(date: String) {
        val ids = _tasks.filter { it.scheduledDate == date }.map { it.id }
        viewModelScope.launch(Dispatchers.IO) {
            dao.completeDay(date, System.currentTimeMillis())
            ids.forEach { TaskReminderScheduler.cancel(getApplication(), it) }
            TodayTasksWidgetProvider.updateAll(getApplication())
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(taskId)
            TaskReminderScheduler.cancel(getApplication(), taskId)
            TodayTasksWidgetProvider.updateAll(getApplication())
        }
    }

    fun addHabit(title: String) {
        if (title.isBlank()) return
        val habit = HabitEntity(java.util.UUID.randomUUID().toString(), title.trim(), System.currentTimeMillis())
        viewModelScope.launch(Dispatchers.IO) { dao.saveHabit(habit) }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteHabit(habitId) }
    }

    fun toggleHabit(habitId: String, date: String) {
        val current = _checkIns.firstOrNull { it.habitId == habitId && it.date == date }
        val complete = current?.isComplete != true
        viewModelScope.launch(Dispatchers.IO) {
            dao.saveCheckIn(HabitCheckInEntity(habitId, date, complete, if (complete) System.currentTimeMillis() else null))
        }
    }

    fun addNote(title: String, body: String) {
        if (title.isBlank() && body.isBlank()) return
        val note = TaskNoteEntity(java.util.UUID.randomUUID().toString(), title.trim().ifBlank { "Quick note" }, body.trim(), System.currentTimeMillis())
        viewModelScope.launch(Dispatchers.IO) { dao.saveNote(note) }
    }

    fun updateNote(note: TaskNote, title: String, body: String) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.saveNote(
                TaskNoteEntity(
                    note.id,
                    title.trim().ifBlank { "Quick note" },
                    body.trim(),
                    note.createdAtMillis
                )
            )
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteNote(noteId) }
    }

    fun scheduleAllReminders() {
        val reminders = _tasks.filter { it.reminderEnabled && !it.isCompleted }.map { it.toEntity() }
        viewModelScope.launch(Dispatchers.IO) {
            reminders.forEach { TaskReminderScheduler.schedule(getApplication(), it) }
        }
    }

    private fun Task.toEntity() = TaskEntity(id, title, description, priority.name, scheduledDate, scheduledMinute, reminderEnabled, isCompleted, completedAtMillis)
}

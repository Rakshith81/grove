package com.rakshith.mypersonalos.ui.tasks

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshith.mypersonalos.ui.gym.DEFAULT_GYM_TARGET
import com.rakshith.mypersonalos.ui.gym.GymStats
import com.rakshith.mypersonalos.ui.gym.gymStats
import com.rakshith.mypersonalos.ui.gym.normalizeGymTarget
import com.rakshith.mypersonalos.ui.gym.planDayIndex
import com.rakshith.mypersonalos.ui.tasks.data.GymSessionEntity
import com.rakshith.mypersonalos.ui.tasks.data.GymSettingsEntity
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
    private val _gymSessions = mutableStateListOf<GymSessionEntity>()
    private var _gymWeeklyTarget by mutableIntStateOf(DEFAULT_GYM_TARGET)
    private val checkInDate = MutableStateFlow(LocalDate.now().toString())
    private var recurringChecked = false
    val tasks: List<Task> get() = _tasks
    val habits: List<Habit> get() = _habits
    val checkIns: List<HabitCheckInEntity> get() = _checkIns
    val allCheckIns: List<HabitCheckInEntity> get() = _allCheckIns
    val notes: List<TaskNote> get() = _notes
    val gymSessions: List<GymSessionEntity> get() = _gymSessions
    val gymWeeklyTarget: Int get() = _gymWeeklyTarget
    val gymStats: GymStats
        get() = gymStats(_gymSessions.map { it.date }, _gymWeeklyTarget, LocalDate.now())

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
                        completedAtMillis = row.completedAtMillis,
                        recurrence = taskRecurrence(
                            row.repeatKind,
                            row.repeatInterval,
                            row.repeatDays,
                            row.repeatUntil
                        ),
                        seriesId = row.seriesId
                    )
                })
                if (!recurringChecked) {
                    recurringChecked = true
                    ensureRecurringTasks(entries)
                }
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
        viewModelScope.launch {
            dao.observeGymSessions().collect { rows ->
                _gymSessions.clear()
                _gymSessions.addAll(rows)
            }
        }
        viewModelScope.launch {
            dao.observeGymSettings().collect { row ->
                _gymWeeklyTarget = normalizeGymTarget(row?.weeklyTarget ?: DEFAULT_GYM_TARGET)
            }
        }
    }

    fun showHabitDate(date: String) { checkInDate.value = date }

    /** Tick or clear one calendar day's gym session (one session per day). */
    fun toggleGymSession(date: LocalDate = LocalDate.now()) {
        val key = date.toString()
        val dayIndex = planDayIndex(date)
        val exists = _gymSessions.any { it.date == key }
        viewModelScope.launch(Dispatchers.IO) {
            if (exists) {
                dao.deleteGymSession(key)
            } else {
                dao.saveGymSession(GymSessionEntity(key, dayIndex, System.currentTimeMillis()))
            }
        }
    }

    fun setGymWeeklyTarget(target: Int) {
        val normalized = normalizeGymTarget(target)
        viewModelScope.launch(Dispatchers.IO) {
            dao.saveGymSettings(GymSettingsEntity(weeklyTarget = normalized))
        }
    }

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

    fun addTask(
        title: String,
        description: String,
        priority: Priority,
        date: String,
        time: String,
        reminderEnabled: Boolean = time.isNotBlank(),
        recurrence: TaskRecurrence = TaskRecurrence(),
        onSaved: (Boolean) -> Unit = {}
    ) {
        if (title.isBlank()) { onSaved(false); return }
        val minute = parseMinute(time)
        val scheduledDate = runCatching { LocalDate.parse(date).toString() }.getOrDefault(LocalDate.now().toString())
        val rule = recurrence.normalized()
        val task = TaskEntity(
            id = java.util.UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            priority = priority.name,
            scheduledDate = scheduledDate,
            scheduledMinute = minute,
            reminderEnabled = reminderEnabled && minute != null,
            repeatKind = rule.kind.name,
            repeatInterval = rule.interval,
            repeatDays = rule.days.toWeekdayMask(),
            repeatUntil = rule.until?.toString(),
            seriesId = if (rule.repeats) java.util.UUID.randomUUID().toString() else null
        )
        viewModelScope.launch(Dispatchers.IO) {
            val success = runCatching {
                dao.save(task)
                TaskReminderScheduler.schedule(getApplication(), task)
                if (task.seriesId != null) generateSeries(task)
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

    fun updateTask(
        task: Task,
        title: String,
        description: String,
        priority: Priority,
        date: String,
        time: String,
        reminderEnabled: Boolean,
        recurrence: TaskRecurrence = task.recurrence
    ) {
        if (title.isBlank()) return
        val minute = parseMinute(time)
        val scheduledDate = runCatching { LocalDate.parse(date).toString() }.getOrDefault(LocalDate.now().toString())
        val rule = recurrence.normalized()
        val seriesId = when {
            !rule.repeats -> null
            task.seriesId != null -> task.seriesId
            else -> java.util.UUID.randomUUID().toString()
        }
        val updated = TaskEntity(
            id = task.id,
            title = title.trim(),
            description = description.trim(),
            priority = priority.name,
            scheduledDate = scheduledDate,
            scheduledMinute = minute,
            reminderEnabled = reminderEnabled && minute != null,
            isCompleted = task.isCompleted,
            completedAtMillis = task.completedAtMillis,
            repeatKind = rule.kind.name,
            repeatInterval = rule.interval,
            repeatDays = rule.days.toWeekdayMask(),
            repeatUntil = rule.until?.toString(),
            seriesId = seriesId
        )
        viewModelScope.launch(Dispatchers.IO) {
            TaskReminderScheduler.cancel(getApplication(), task.id)
            task.seriesId?.let { oldSeries ->
                val siblings = dao.tasksInSeries(oldSeries)
                val rebuildFrom = minOf(task.scheduledDate, scheduledDate)
                // Future occurrences are rebuilt from the edited task. Past
                // entries stay exactly as they were.
                siblings
                    .filter { it.id != task.id && it.scheduledDate >= rebuildFrom && !it.isCompleted }
                    .forEach { row ->
                        TaskReminderScheduler.cancel(getApplication(), row.id)
                        dao.delete(row.id)
                    }
                siblings
                    .filter { it.id != task.id && (it.isCompleted || it.scheduledDate < rebuildFrom) }
                    .forEach { row ->
                        dao.save(
                            if (seriesId == null) {
                                row.copy(repeatKind = "NONE", repeatInterval = 1, repeatDays = 0, repeatUntil = null, seriesId = null)
                            } else {
                                row.copy(
                                    repeatKind = rule.kind.name,
                                    repeatInterval = rule.interval,
                                    repeatDays = rule.days.toWeekdayMask(),
                                    repeatUntil = rule.until?.toString(),
                                    seriesId = seriesId
                                )
                            }
                        )
                    }
            }
            dao.save(updated)
            if (seriesId != null) {
                generateSeries(updated)
            } else {
                TaskReminderScheduler.schedule(getApplication(), updated)
            }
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

    /**
     * Delete one occurrence, or [futureOnly] to stop the series from this date
     * onward. Earlier entries stay in history and simply lose the repeat rule.
     */
    fun deleteTask(task: Task, futureOnly: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (futureOnly && task.seriesId != null) {
                val seriesRows = dao.tasksInSeries(task.seriesId)
                seriesRows
                    .filter { it.scheduledDate >= task.scheduledDate }
                    .forEach { row ->
                        TaskReminderScheduler.cancel(getApplication(), row.id)
                        dao.delete(row.id)
                    }
                // Earlier occurrences stay in history, but no longer carry a
                // rule that would recreate the series on the next app start.
                seriesRows
                    .filter { it.scheduledDate < task.scheduledDate }
                    .forEach { row ->
                        dao.save(
                            row.copy(
                                repeatKind = "NONE",
                                repeatInterval = 1,
                                repeatDays = 0,
                                repeatUntil = null,
                                seriesId = null
                            )
                        )
                    }
            } else {
                TaskReminderScheduler.cancel(getApplication(), task.id)
                dao.delete(task.id)
            }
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

    private fun parseMinute(time: String): Int? =
        time.takeIf { it.isNotBlank() }?.let { value ->
            runCatching {
                val parts = value.split(":")
                require(parts.size == 2)
                val hour = parts[0].toInt()
                val minute = parts[1].toInt()
                require(hour in 0..23 && minute in 0..59)
                hour * 60 + minute
            }.getOrNull()
        }

    /**
     * Fill the next [LOOKAHEAD_DAYS] of a series. Existing dates are skipped,
     * so this is safe to call on every app start. Only today and later are
     * generated; historical occurrences are never invented.
     */
    private suspend fun generateSeries(series: TaskEntity) {
        val seriesId = series.seriesId ?: return
        val rule = taskRecurrence(
            series.repeatKind,
            series.repeatInterval,
            series.repeatDays,
            series.repeatUntil
        )
        if (!rule.repeats) return
        val start = runCatching { LocalDate.parse(series.scheduledDate) }.getOrNull() ?: return
        val today = LocalDate.now()
        val existing = dao.datesInSeries(seriesId).toSet()
        val lastScheduled = existing.maxOrNull()
        // Only extend forward. A gap the user created by deleting one future
        // occurrence is not silently refilled.
        val from = when {
            lastScheduled == null -> today
            lastScheduled >= today.toString() -> LocalDate.parse(lastScheduled).plusDays(1)
            else -> today
        }
        val horizon = when (rule.kind) {
            RepeatKind.DAILY, RepeatKind.WEEKDAYS, RepeatKind.WEEKLY -> today.plusDays(LOOKAHEAD_DAYS)
            RepeatKind.MONTHLY -> today.plusMonths(14)
            RepeatKind.YEARLY -> today.plusYears(3)
            RepeatKind.NONE -> today
        }
        val dates = recurrenceDates(start, rule, horizon)
            .filter { !it.isBefore(from) }
        if (dates.isEmpty()) return
        val copies = dates
            .map { it.toString() }
            .filterNot { it in existing }
            .map { date ->
                series.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    scheduledDate = date,
                    isCompleted = false,
                    completedAtMillis = null
                )
            }
        if (copies.isNotEmpty()) {
            dao.saveTasks(copies)
            copies.filter { it.reminderEnabled }.forEach {
                TaskReminderScheduler.schedule(getApplication(), it)
            }
        }
    }

    private suspend fun ensureRecurringTasks(entries: List<TaskEntity>) {
        entries
            .filter { it.seriesId != null && RepeatKind.from(it.repeatKind) != RepeatKind.NONE }
            .groupBy { it.seriesId!! }
            .values
            .forEach { rows ->
                rows.minByOrNull { it.scheduledDate }?.let { generateSeries(it) }
            }
    }

    private fun Task.toEntity() = TaskEntity(
        id = id,
        title = title,
        description = description,
        priority = priority.name,
        scheduledDate = scheduledDate,
        scheduledMinute = scheduledMinute,
        reminderEnabled = reminderEnabled,
        isCompleted = isCompleted,
        completedAtMillis = completedAtMillis,
        repeatKind = recurrence.kind.name,
        repeatInterval = recurrence.interval,
        repeatDays = recurrence.days.toWeekdayMask(),
        repeatUntil = recurrence.until?.toString(),
        seriesId = seriesId
    )

    private companion object {
        /** Enough to fill the calendar ahead without turning a daily task into hundreds of rows. */
        const val LOOKAHEAD_DAYS = 42L
    }
}

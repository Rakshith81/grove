package com.rakshith.mypersonalos.ui.tasks

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.common.GroveTextField
import com.rakshith.mypersonalos.ui.common.TagPill
import com.rakshith.mypersonalos.ui.common.epochToUtcDateMillis
import com.rakshith.mypersonalos.ui.common.formatTime
import com.rakshith.mypersonalos.ui.common.humanDate
import com.rakshith.mypersonalos.ui.common.localDateToEpochMillis
import com.rakshith.mypersonalos.ui.common.safePercent
import com.rakshith.mypersonalos.ui.common.utcDateMillisToLocalDate
import androidx.activity.compose.BackHandler
import com.rakshith.mypersonalos.ui.health.WorkoutDays
import com.rakshith.mypersonalos.ui.gym.GymTaskRow
import com.rakshith.mypersonalos.ui.gym.GymTasksCard
import com.rakshith.mypersonalos.ui.theme.GlyphTone
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomEmptyState
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomHero
import com.rakshith.mypersonalos.ui.theme.RoomSectionHeader
import com.rakshith.mypersonalos.ui.theme.RoomTopBarTitle
import com.rakshith.mypersonalos.ui.theme.expenseColor
import com.rakshith.mypersonalos.ui.theme.glyphToneColor
import com.rakshith.mypersonalos.ui.theme.incomeColor
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.roomSettle
import com.rakshith.mypersonalos.ui.theme.warningColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

private val TaskAccent = Color(0xFFB0563B)
private val TaskAccentDark = Color(0xFFEAA58D)

enum class TaskSection(val label: String, val subtitle: String, val icon: ImageVector) {
    TODAY("To-do", "Plan it · do it · close the day", Icons.Default.TaskAlt),
    CALENDAR("Calendar", "See the month at a glance", Icons.Default.CalendarMonth),
    REMINDERS("Reminders", "Timed tasks and recurring nudges", Icons.Default.NotificationsActive),
    HABITS("Habits", "Small things, done daily", Icons.Default.LocalFireDepartment),
    NOTES("Notes", "Loose thoughts, kept nearby", Icons.Default.EditNote)
}

private data class TaskDraft(
    val title: String,
    val description: String,
    val priority: Priority,
    val date: String,
    val time: String,
    val recurrence: TaskRecurrence = TaskRecurrence(),
    val existing: Task? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskManagerScreen(
    viewModel: TaskViewModel,
    initialSection: TaskSection = TaskSection.TODAY,
    sectionRequestId: Int = 0,
    openAddRequest: Boolean = false,
    onOpenAddConsumed: () -> Unit = {},
    onOpenMenu: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    onOpenForge: (() -> Unit)? = null
) {
    var sectionName by rememberSaveable(initialSection, sectionRequestId) {
        mutableStateOf(initialSection.name)
    }
    val section = runCatching { TaskSection.valueOf(sectionName) }.getOrDefault(TaskSection.TODAY)

    fun openSection(target: TaskSection) {
        sectionName = target.name
    }

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddHabit by remember { mutableStateOf(false) }
    var showAddNote by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var confirmFinishDay by remember { mutableStateOf(false) }
    var pendingReminderTask by remember { mutableStateOf<TaskDraft?>(null) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var editingNote by remember { mutableStateOf<TaskNote?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }
    var noteToDelete by remember { mutableStateOf<TaskNote?>(null) }
    var reminderPermissionMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    fun openTaskEditor(task: Task?) {
        editingTask = task
        showAddDialog = true
    }

    LaunchedEffect(openAddRequest) {
        if (openAddRequest) {
            when (section) {
                TaskSection.HABITS -> showAddHabit = true
                TaskSection.NOTES -> { editingNote = null; showAddNote = true }
                else -> {
                    openSection(TaskSection.TODAY)
                    openTaskEditor(null)
                }
            }
            onOpenAddConsumed()
        }
    }

    BackHandler(enabled = section != TaskSection.TODAY) {
        openSection(TaskSection.TODAY)
    }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        pendingReminderTask?.let { draft ->
            if (draft.existing == null) {
                viewModel.addTask(
                    draft.title, draft.description, draft.priority, draft.date, draft.time,
                    reminderEnabled = granted, recurrence = draft.recurrence
                )
            } else {
                viewModel.updateTask(
                    draft.existing, draft.title, draft.description, draft.priority, draft.date, draft.time,
                    reminderEnabled = granted, recurrence = draft.recurrence
                )
            }
            selectedDate = runCatching { LocalDate.parse(draft.date) }.getOrDefault(selectedDate)
            openSection(TaskSection.TODAY)
            showAddDialog = false
            reminderPermissionMessage = if (granted) {
                "Reminder scheduled. Android may adjust delivery time to save battery."
            } else {
                "Task saved, but notifications are off. Allow notifications in Android settings to receive alerts."
            }
            if (granted) viewModel.scheduleAllReminders()
        }
        pendingReminderTask = null
    }

    val selectedDateText = selectedDate.toString()
    LaunchedEffect(selectedDateText) { viewModel.showHabitDate(selectedDateText) }
    val dayTasks = viewModel.tasksFor(selectedDateText).sortedWith(
        compareBy<Task> { it.isCompleted }
            .thenBy { it.priority.ordinal }
            .thenBy { it.scheduledMinute ?: Int.MAX_VALUE }
            .thenBy { it.title.lowercase() }
    )
    val pending = dayTasks.count { !it.isCompleted }
    val done = dayTasks.count { it.isCompleted }
    LaunchedEffect(viewModel.tasks.size) { viewModel.scheduleAllReminders() }

    val library = roomPalette(Room.LIBRARY)
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    RoomTopBarTitle(
                        room = Room.LIBRARY,
                        title = "Tasks",
                        eyebrowSuffix = section.label
                    )
                },
                navigationIcon = {
                    when {
                        section != TaskSection.TODAY -> IconButton(
                            onClick = { openSection(TaskSection.TODAY) }
                        ) {
                            Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back to to-do")
                        }
                        onOpenMenu != null -> IconButton(onClick = onOpenMenu) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                        }
                        onBackClick != null -> IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    when (section) {
                        TaskSection.HABITS -> showAddHabit = true
                        TaskSection.NOTES -> { editingNote = null; showAddNote = true }
                        else -> openTaskEditor(null)
                    }
                },
                containerColor = library.accent,
                contentColor = library.onAccent,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = {
                    Text(
                        when (section) {
                            TaskSection.HABITS -> "Add habit"
                            TaskSection.NOTES -> "Add note"
                            else -> "Add task"
                        }
                    )
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (section) {
                TaskSection.TODAY -> TodoPage(
                    viewModel = viewModel,
                    selectedDate = selectedDate,
                    dayTasks = dayTasks,
                    done = done,
                    pending = pending,
                    onPickDate = { showDatePicker = true },
                    onFinishDay = { confirmFinishDay = true },
                    onToggle = { viewModel.toggleTaskCompletion(it) },
                    onEdit = { openTaskEditor(it) },
                    onDelete = { taskToDelete = it },
                    onAdd = { openTaskEditor(null) },
                    onOpenSection = { openSection(it) },
                    onOpenForge = onOpenForge
                )
                TaskSection.CALENDAR -> CalendarPage(
                    viewModel = viewModel,
                    selectedDate = selectedDate,
                    onPreviousMonth = { selectedDate = selectedDate.minusMonths(1).withDayOfMonth(1) },
                    onNextMonth = { selectedDate = selectedDate.plusMonths(1).withDayOfMonth(1) },
                    onSelectDate = { date -> selectedDate = date; openSection(TaskSection.TODAY) },
                    onToggle = { viewModel.toggleTaskCompletion(it) },
                    onEdit = { openTaskEditor(it) },
                    onDelete = { taskToDelete = it },
                    onAdd = { openTaskEditor(null) }
                )
                TaskSection.REMINDERS -> RemindersPage(
                    viewModel = viewModel,
                    permissionMessage = reminderPermissionMessage,
                    onToggle = { viewModel.toggleTaskCompletion(it) },
                    onEdit = { openTaskEditor(it) },
                    onDelete = { taskToDelete = it },
                    onAdd = { openTaskEditor(null) }
                )
                TaskSection.HABITS -> HabitsPage(
                    viewModel = viewModel,
                    selectedDate = selectedDate,
                    onPickDate = { showDatePicker = true },
                    onToggle = { habitId -> viewModel.toggleHabit(habitId, selectedDateText) },
                    onDelete = { habitToDelete = it },
                    onAdd = { showAddHabit = true }
                )
                TaskSection.NOTES -> NotesPage(
                    viewModel = viewModel,
                    onEdit = { editingNote = it; showAddNote = true },
                    onDelete = { noteToDelete = it },
                    onAdd = { editingNote = null; showAddNote = true }
                )
            }
        }
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = epochToUtcDateMillis(localDateToEpochMillis(selectedDate))
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { selectedDate = utcDateMillisToLocalDate(it) }
                    showDatePicker = false
                }) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = dateState) }
    }

    if (showAddDialog) {
        AddTaskDialog(
            initialDate = selectedDateText,
            initialTask = editingTask,
            onDismiss = { showAddDialog = false; editingTask = null },
            onAdd = { draft ->
                val existing = draft.existing
                val needsPermission = draft.time.isNotBlank() && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    pendingReminderTask = draft
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    if (existing == null) {
                        viewModel.addTask(
                            draft.title, draft.description, draft.priority, draft.date, draft.time,
                            reminderEnabled = draft.time.isNotBlank(), recurrence = draft.recurrence
                        )
                    } else {
                        viewModel.updateTask(
                            existing, draft.title, draft.description, draft.priority, draft.date, draft.time,
                            reminderEnabled = draft.time.isNotBlank(), recurrence = draft.recurrence
                        )
                    }
                    selectedDate = runCatching { LocalDate.parse(draft.date) }.getOrDefault(selectedDate)
                    openSection(TaskSection.TODAY)
                    showAddDialog = false
                    editingTask = null
                }
            }
        )
    }

    if (confirmFinishDay) {
        AlertDialog(
            onDismissRequest = { confirmFinishDay = false },
            title = { Text("Finish this day?") },
            text = { Text("Mark all $pending remaining tasks for ${shortDate(selectedDate)} as complete. You can undo individual checkboxes later.") },
            confirmButton = {
                Button(onClick = { viewModel.completeDay(selectedDateText); confirmFinishDay = false }) {
                    Text("Complete remaining")
                }
            },
            dismissButton = { TextButton(onClick = { confirmFinishDay = false }) { Text("Keep open") } }
        )
    }

    taskToDelete?.let { task ->
        if (task.seriesId != null) {
            AlertDialog(
                onDismissRequest = { taskToDelete = null },
                title = { Text("Delete repeating task?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(task.title)
                        Text(
                            "Choose whether this one date leaves the schedule or the whole series stops here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { viewModel.deleteTask(task); taskToDelete = null },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("This task only") }
                        OutlinedButton(
                            onClick = { viewModel.deleteTask(task, futureOnly = true); taskToDelete = null },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("This and all future repeats") }
                    }
                },
                confirmButton = { TextButton(onClick = { taskToDelete = null }) { Text("Cancel") } }
            )
        } else {
            AlertDialog(
                onDismissRequest = { taskToDelete = null },
                title = { Text("Delete this task?") },
                text = { Text(task.title) },
                confirmButton = {
                    TextButton(onClick = { viewModel.deleteTask(task); taskToDelete = null }) { Text("Delete") }
                },
                dismissButton = { TextButton(onClick = { taskToDelete = null }) { Text("Cancel") } }
            )
        }
    }

    habitToDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text("Delete this habit?") },
            text = { Text("${habit.title} and its check-in history will be removed.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteHabit(habit.id); habitToDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { habitToDelete = null }) { Text("Cancel") } }
        )
    }

    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("Delete this note?") },
            text = { Text(note.title) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteNote(note.id); noteToDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { noteToDelete = null }) { Text("Cancel") } }
        )
    }

    if (showAddHabit) {
        AddSingleFieldDialog(
            title = "Create a habit",
            fieldLabel = "Habit name",
            onDismiss = { showAddHabit = false },
            onSave = { viewModel.addHabit(it); showAddHabit = false }
        )
    }

    if (showAddNote) {
        AddNoteDialog(
            initialNote = editingNote,
            onDismiss = { showAddNote = false; editingNote = null },
            onSave = { title, body ->
                val existing = editingNote
                if (existing == null) viewModel.addNote(title, body)
                else viewModel.updateNote(existing, title, body)
                showAddNote = false
                editingNote = null
            }
        )
    }
}

@Composable
private fun TodoPage(
    viewModel: TaskViewModel,
    selectedDate: LocalDate,
    dayTasks: List<Task>,
    done: Int,
    pending: Int,
    onPickDate: () -> Unit,
    onFinishDay: () -> Unit,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onAdd: () -> Unit,
    onOpenSection: (TaskSection) -> Unit,
    onOpenForge: (() -> Unit)? = null
) {
    val gymStats = viewModel.gymStats
    val gymPlan = WorkoutDays.firstOrNull { it.index == gymStats.todayPlanIndex }
    val isToday = selectedDate == LocalDate.now()
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    val filtered = dayTasks.filter { task ->
        (query.isBlank() || task.title.contains(query, true) || task.description.contains(query, true)) &&
            (statusFilter == "All" || (statusFilter == "Open" && !task.isCompleted) || (statusFilter == "Done" && task.isCompleted))
    }
    val overdue = viewModel.overdueTasks.sortedWith(
        compareBy<Task> { it.priority.ordinal }.thenBy { it.scheduledDate }
    )

    val library = roomPalette(Room.LIBRARY)
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val total = dayTasks.size
            val progress = if (total == 0) 0f else done.toFloat() / total
            RoomHero(room = Room.LIBRARY, settleModifier = Modifier.roomSettle(listState)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (selectedDate == LocalDate.now()) "TODAY'S SHELF" else shortDate(selectedDate).uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = library.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (total == 0) "Nothing scheduled yet"
                            else if (pending == 0) "All $total done for today"
                            else "$done of $total tasks complete",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onPickDate) {
                        Surface(shape = MaterialTheme.shapes.medium, color = library.accent.copy(alpha = 0.13f)) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = "Change date",
                                tint = library.accent,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = if (total > 0 && pending == 0) library.altAccent else library.accent,
                    trackColor = library.accent.copy(alpha = 0.12f)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        when {
                            total == 0 -> "A clear page to plan"
                            pending == 0 -> "Every task closed"
                            else -> "$pending still open"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (total == 0) "—" else "${(done * 100) / total}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = library.accent
                    )
                }
            }
        }
        item(key = "gym-week") {
            GymTasksCard(
                stats = gymStats,
                onToggleToday = { viewModel.toggleGymSession() },
                onSelectTarget = { viewModel.setGymWeeklyTarget(it) }
            )
        }
        item { TaskSectionShortcuts(onOpenSection = onOpenSection) }
        item {
            DayProgress(
                done = done,
                total = dayTasks.size,
                pending = pending,
                onFinish = onFinishDay
            )
        }
        if (overdue.isNotEmpty() && selectedDate == LocalDate.now()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = library.soft),
                    border = BorderStroke(1.dp, library.accent.copy(alpha = 0.22f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${overdue.size} overdue ${if (overdue.size == 1) "task" else "tasks"}",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TagPill("Pick up", library.accent)
                        }
                        overdue.take(3).forEach { task ->
                            OverdueRow(task = task, onToggle = { onToggle(task) }, onClick = { onEdit(task) })
                        }
                        if (overdue.size > 3) {
                            Text(
                                "Open Calendar to see the rest.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item {
            GroveTextField(
                value = query,
                onValueChange = { query = it },
                label = "Search",
                placeholder = "Search this day",
                leadingIcon = Icons.Default.Search,
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                } else null
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Open", "Done").forEach { option ->
                    FilterChip(
                        selected = statusFilter == option,
                        onClick = { statusFilter = option },
                        label = { Text(option) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = library.accent.copy(alpha = 0.16f),
                            selectedLabelColor = library.accent
                        )
                    )
                }
            }
        }
        item {
            RoomSectionHeader(
                title = if (query.isBlank() && statusFilter == "All") {
                    if (selectedDate == LocalDate.now()) "Today's actions" else "Actions for ${shortDate(selectedDate)}"
                } else {
                    "${filtered.size} matching ${if (filtered.size == 1) "task" else "tasks"}"
                },
                room = Room.LIBRARY,
                actionLabel = if (dayTasks.isNotEmpty()) "Add" else null,
                onAction = if (dayTasks.isNotEmpty()) onAdd else null
            )
        }
        if (isToday && query.isBlank() && statusFilter == "All") {
            item(key = "gym-task-row") {
                GymTaskRow(
                    stats = gymStats,
                    dayTitle = gymPlan?.title ?: "Training",
                    focus = gymPlan?.focus ?: "Strength session",
                    onToggleToday = { viewModel.toggleGymSession() },
                    onStartWorkout = onOpenForge
                )
            }
        }
        if (filtered.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_tasks,
                        title = if (query.isNotBlank() || statusFilter != "All") "Nothing here" else "A clear page",
                        message = if (query.isNotBlank() || statusFilter != "All") "Try another search or filter."
                        else "Add an action and choose the day and time that work for you.",
                        actionLabel = if (query.isBlank() && statusFilter == "All") "Add first task" else null,
                        onAction = if (query.isBlank() && statusFilter == "All") onAdd else null
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { task ->
                TaskRow(
                    task = task,
                    onToggle = { onToggle(task) },
                    onEdit = { onEdit(task) },
                    onDelete = { onDelete(task) }
                )
            }
        }
    }
}

@Composable
private fun TaskSectionShortcuts(onOpenSection: (TaskSection) -> Unit) {
    val library = roomPalette(Room.LIBRARY)
    val sections = listOf(
        TaskSection.CALENDAR to library.accent,
        TaskSection.REMINDERS to library.altAccent,
        TaskSection.HABITS to glyphToneColor(GlyphTone.CLAY),
        TaskSection.NOTES to glyphToneColor(GlyphTone.BLUE)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sections.forEach { (section, tint) ->
            Surface(
                onClick = { onOpenSection(section) },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, tint.copy(alpha = 0.22f))
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = MaterialTheme.shapes.small, color = tint.copy(alpha = 0.13f)) {
                        Icon(
                            section.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.padding(6.dp).size(18.dp)
                        )
                    }
                    Text(
                        section.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarPage(
    viewModel: TaskViewModel,
    selectedDate: LocalDate,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onAdd: () -> Unit
) {
    val tasks = viewModel.tasksFor(selectedDate.toString()).sortedWith(
        compareBy<Task> { it.isCompleted }.thenBy { it.scheduledMinute ?: Int.MAX_VALUE }
    )
    val library = roomPalette(Room.LIBRARY)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthCalendar(
                date = selectedDate,
                tasks = viewModel.tasks,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                onSelect = onSelectDate
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        shortDate(selectedDate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${tasks.size} scheduled · ${tasks.count { it.isCompleted }} done",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onAdd) { Text("Add task", color = library.accent, fontWeight = FontWeight.SemiBold) }
            }
        }
        if (tasks.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_tasks,
                        title = "Nothing on this day",
                        message = "Select another date or add a task here.",
                        actionLabel = "Add task",
                        onAction = onAdd
                    )
                }
            }
        } else {
            items(tasks, key = { "cal-${it.id}" }) { task ->
                TaskRow(
                    task = task,
                    onToggle = { onToggle(task) },
                    onEdit = { onEdit(task) },
                    onDelete = { onDelete(task) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun RemindersPage(
    viewModel: TaskViewModel,
    permissionMessage: String?,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onAdd: () -> Unit
) {
    val today = LocalDate.now()
    val reminders = viewModel.tasks
        .filter { it.reminderEnabled && it.scheduledMinute != null && !it.isCompleted }
        .sortedWith(compareBy({ it.scheduledDate }, { it.scheduledMinute }))
    val groups = reminders.groupBy { task ->
        val date = runCatching { LocalDate.parse(task.scheduledDate) }.getOrDefault(today)
        when {
            date.isBefore(today) -> "Overdue"
            date == today -> "Today"
            date == today.plusDays(1) -> "Tomorrow"
            date.isBefore(today.plusDays(8)) -> "This week"
            else -> "Later"
        }
    }
    val groupOrder = listOf("Overdue", "Today", "Tomorrow", "This week", "Later")
    val library = roomPalette(Room.LIBRARY)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = library.soft),
                border = BorderStroke(1.dp, library.accent.copy(alpha = 0.18f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    RoomGlyphBadge(RoomGlyphs.habit.copy(tone = GlyphTone.BRASS), size = 36.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Scheduled reminders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Timed tasks trigger an Android notification when permission is allowed. Android may adjust delivery to save battery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        permissionMessage?.let { message ->
            item {
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = library.accent
                )
            }
        }
        if (reminders.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_tasks,
                        title = "No reminders scheduled",
                        message = "Give a task a time and allow notifications to be reminded.",
                        actionLabel = "Add timed task",
                        onAction = onAdd
                    )
                }
            }
        } else {
            groupOrder.forEach { group ->
                val entries = groups[group].orEmpty()
                if (entries.isNotEmpty()) {
                    item(key = "rem-$group") {
                        RoomSectionHeader(title = group, room = Room.LIBRARY)
                    }
                    items(entries, key = { "rem-${it.id}" }) { task ->
                        TaskRow(
                            task = task,
                            onToggle = { onToggle(task) },
                            onEdit = { onEdit(task) },
                            onDelete = { onDelete(task) },
                            showDate = true
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun HabitsPage(
    viewModel: TaskViewModel,
    selectedDate: LocalDate,
    onPickDate: () -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (Habit) -> Unit,
    onAdd: () -> Unit
) {
    val recentDays = (6 downTo 0).map { selectedDate.minusDays(it.toLong()) }
    val library = roomPalette(Room.LIBRARY)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DateHeader(selectedDate, showDatePicker = onPickDate) }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = library.soft),
                border = BorderStroke(1.dp, library.altAccent.copy(alpha = 0.2f))
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    RoomGlyphBadge(RoomGlyphs.habit, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Daily check-ins", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${viewModel.habits.count { viewModel.habitCompleted(it.id, selectedDate) }} of ${viewModel.habits.size} complete on ${shortDate(selectedDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        if (viewModel.habits.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_tasks,
                        title = "Build a small routine",
                        message = "Create a habit and tick it each day. Streaks are calculated from your check-ins.",
                        actionLabel = "Create habit",
                        onAction = onAdd
                    )
                }
            }
        } else {
            items(viewModel.habits, key = { "habit-${it.id}" }) { habit ->
                HabitCard(
                    habit = habit,
                    checked = viewModel.habitCompleted(habit.id, selectedDate),
                    streak = viewModel.streakFor(habit.id, selectedDate),
                    completionRate = viewModel.habitCompletionRate(habit.id, 30, selectedDate),
                    recentDays = recentDays,
                    isDoneOn = { date -> viewModel.habitCompleted(habit.id, date) },
                    onToggle = { onToggle(habit.id) },
                    onDelete = { onDelete(habit) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun NotesPage(
    viewModel: TaskViewModel,
    onEdit: (TaskNote) -> Unit,
    onDelete: (TaskNote) -> Unit,
    onAdd: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val notes = viewModel.notes.filter {
        query.isBlank() || it.title.contains(query, true) || it.body.contains(query, true)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GroveTextField(
                value = query,
                onValueChange = { query = it },
                label = "Search",
                placeholder = "Search notes",
                leadingIcon = Icons.Default.Search,
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                } else null
            )
        }
        if (notes.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_tasks,
                        title = if (query.isBlank()) "No notes yet" else "No matching notes",
                        message = if (query.isBlank()) "Capture a thought, a link or a small plan. Notes stay on this device."
                        else "Try another search.",
                        actionLabel = if (query.isBlank()) "Write a note" else null,
                        onAction = if (query.isBlank()) onAdd else null
                    )
                }
            }
        } else {
            items(notes, key = { it.id }) { note ->
                NoteCard(note = note, onEdit = { onEdit(note) }, onDelete = { onDelete(note) })
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun DateHeader(date: LocalDate, showDatePicker: () -> Unit) {
    val library = roomPalette(Room.LIBRARY)
    Card(
        onClick = showDatePicker,
        colors = CardDefaults.cardColors(containerColor = library.soft),
        border = BorderStroke(1.dp, library.accent.copy(alpha = 0.18f))
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = MaterialTheme.shapes.medium, color = library.accent.copy(alpha = 0.13f)) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = library.accent,
                    modifier = Modifier.padding(10.dp).size(23.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (date == LocalDate.now()) "Today" else date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("Change", style = MaterialTheme.typography.labelLarge, color = library.accent, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DayProgress(done: Int, total: Int, pending: Int, onFinish: () -> Unit) {
    val library = roomPalette(Room.LIBRARY)
    val progress = if (total == 0) 0f else done.toFloat() / total
    Card(
        colors = CardDefaults.cardColors(containerColor = library.soft),
        border = BorderStroke(1.dp, library.accent.copy(alpha = 0.16f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (pending == 0 && total > 0) "Day wrapped up" else "Your day, at a glance",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "$done done · $pending left",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (pending > 0) {
                    FilledTonalButton(
                        onClick = onFinish,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = library.accent,
                            contentColor = library.onAccent
                        )
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Finish day")
                    }
                } else if (total > 0) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = library.altAccent)
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = if (pending == 0 && total > 0) library.altAccent else library.accent,
                trackColor = library.accent.copy(alpha = 0.12f)
            )
        }
    }
}

@Composable
private fun MonthCalendar(
    date: LocalDate,
    tasks: List<Task>,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: (LocalDate) -> Unit
) {
    val library = roomPalette(Room.LIBRARY)
    val month = YearMonth.from(date)
    val firstOffset = month.atDay(1).dayOfWeek.value - 1
    val cells: List<LocalDate?> = List(firstOffset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    val rows = cells.chunked(7)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, library.accent.copy(alpha = 0.14f))
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .padding(end = 8.dp)
                        .width(4.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(library.accent)
                )
                Text(
                    month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Previous month", modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = "Next month", modifier = Modifier.size(17.dp))
                }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(
                        it,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            rows.forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        val isSelected = day == date
                        val isToday = day == LocalDate.now()
                        val count = day?.let { d -> tasks.count { it.scheduledDate == d.toString() && !it.isCompleted } } ?: 0
                        Box(
                            Modifier
                                .weight(1f)
                                .height(42.dp)
                                .padding(2.dp)
                                .then(if (day != null) Modifier.clickable { onSelect(day) } else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day != null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isSelected -> library.accent
                                            isToday -> library.accent.copy(alpha = 0.16f)
                                            else -> Color.Transparent
                                        }
                                    ) {
                                        Text(
                                            day.dayOfMonth.toString(),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            color = when {
                                                isSelected -> library.onAccent
                                                isToday -> library.accent
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    if (count > 0) {
                                        Box(
                                            Modifier
                                                .size(4.dp)
                                                .background(
                                                    if (isSelected) library.onAccent else library.altAccent,
                                                    CircleShape
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    showDate: Boolean = false
) {
    var menuOpen by remember { mutableStateOf(false) }
    val library = roomPalette(Room.LIBRARY)
    val priorityColor = when (task.priority) {
        Priority.HIGH -> library.accent
        Priority.MEDIUM -> library.altAccent
        Priority.LOW -> glyphToneColor(GlyphTone.BLUE)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (task.isCompleted) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            else library.accent.copy(alpha = 0.14f)
        )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .padding(start = 4.dp)
                    .width(4.dp)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(priorityColor.copy(alpha = if (task.isCompleted) 0.3f else 0.9f))
            )
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = library.accent)
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    if (task.scheduledMinute != null) {
                        TagPill(
                            formatTime(task.scheduledMinute),
                            if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else library.accent
                        )
                    }
                    if (showDate) {
                        Text(
                            humanDate(
                                runCatching {
                                    localDateToEpochMillis(LocalDate.parse(task.scheduledDate))
                                }.getOrDefault(System.currentTimeMillis())
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TagPill(
                        task.priority.name.lowercase().replaceFirstChar { it.uppercase() },
                        priorityColor
                    )
                    task.recurrence.shortLabel()?.let { label ->
                        TagPill(
                            label,
                            if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                            else library.altAccent
                        )
                    }
                    if (task.reminderEnabled) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Reminder on",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Task options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit task") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun OverdueRow(task: Task, onToggle: () -> Unit, onClick: () -> Unit) {
    val library = roomPalette(Room.LIBRARY)
    val priorityColor = when (task.priority) {
        Priority.HIGH -> library.accent
        Priority.MEDIUM -> library.altAccent
        Priority.LOW -> glyphToneColor(GlyphTone.BLUE)
    }
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .padding(start = 4.dp)
                .width(4.dp)
                .height(30.dp)
                .clip(CircleShape)
                .background(priorityColor)
        )
        Checkbox(
            checked = false,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = library.accent)
        )
        Column(Modifier.weight(1f)) {
            Text(
                task.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "Was due ${shortDate(LocalDate.parse(task.scheduledDate))}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HabitCard(
    habit: Habit,
    checked: Boolean,
    streak: Int,
    completionRate: Int,
    recentDays: List<LocalDate>,
    isDoneOn: (LocalDate) -> Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val library = roomPalette(Room.LIBRARY)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, library.altAccent.copy(alpha = 0.16f))
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(checkedColor = library.accent)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        habit.title,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (streak > 0) warningColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            if (streak > 0) "$streak-day streak" else "No streak yet",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "· $completionRate% in 30 days",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Habit options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete habit") },
                            leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 48.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recentDays.forEach { day ->
                    val done = isDoneOn(day)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        done -> library.accent
                                        day == LocalDate.now() -> library.accent.copy(alpha = 0.25f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                        )
                        Text(
                            day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCard(note: TaskNote, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Card(
        onClick = onEdit,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, glyphToneColor(GlyphTone.BLUE).copy(alpha = 0.16f))
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.Top) {
            RoomGlyphBadge(RoomGlyphs.note.copy(tone = GlyphTone.PLUM), size = 38.dp)
            Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(note.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (note.body.isNotBlank()) {
                    Text(
                        note.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    humanDate(note.createdAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Note options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit note") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddSingleFieldDialog(title: String, fieldLabel: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            GroveTextField(
                value = value,
                onValueChange = { value = it },
                label = fieldLabel,
                singleLine = true
            )
        },
        confirmButton = { Button(enabled = value.isNotBlank(), onClick = { onSave(value) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddNoteDialog(initialNote: TaskNote? = null, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember(initialNote?.id) { mutableStateOf(initialNote?.title.orEmpty()) }
    var body by remember(initialNote?.id) { mutableStateOf(initialNote?.body.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialNote == null) "New note" else "Edit note") },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GroveTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title",
                    singleLine = true
                )
                GroveTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = "Note",
                    singleLine = false,
                    minLines = 4,
                    maxLines = 10
                )
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() || body.isNotBlank(),
                onClick = { onSave(title, body) }
            ) { Text("Save note") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddTaskDialog(
    initialDate: String,
    initialTask: Task? = null,
    onDismiss: () -> Unit,
    onAdd: (TaskDraft) -> Unit
) {
    var title by remember(initialTask?.id) { mutableStateOf(initialTask?.title.orEmpty()) }
    var description by remember(initialTask?.id) { mutableStateOf(initialTask?.description.orEmpty()) }
    var priority by remember(initialTask?.id) { mutableStateOf(initialTask?.priority ?: Priority.MEDIUM) }
    var date by remember(initialTask?.id) { mutableStateOf(initialTask?.scheduledDate ?: initialDate) }
    var time by remember(initialTask?.id) {
        mutableStateOf(
            initialTask?.scheduledMinute?.let { String.format(Locale.ROOT, "%02d:%02d", it / 60, it % 60) }.orEmpty()
        )
    }
    var repeatKind by remember(initialTask?.id) {
        mutableStateOf(initialTask?.recurrence?.kind ?: RepeatKind.NONE)
    }
    var repeatInterval by remember(initialTask?.id) {
        mutableStateOf((initialTask?.recurrence?.interval ?: 1).toString())
    }
    var repeatDays by remember(initialTask?.id) {
        mutableStateOf(initialTask?.recurrence?.days ?: emptySet<DayOfWeek>())
    }
    var repeatUntil by remember(initialTask?.id) {
        mutableStateOf(initialTask?.recurrence?.until?.toString())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showRepeatUntilPicker by remember { mutableStateOf(false) }
    val dateState = key(date) {
        rememberDatePickerState(
            initialSelectedDateMillis = runCatching {
                LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }.getOrNull()
        )
    }
    val untilDateState = key(repeatUntil ?: date) {
        rememberDatePickerState(
            initialSelectedDateMillis = runCatching {
                LocalDate.parse(repeatUntil ?: date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }.getOrNull()
        )
    }
    val dateValid = runCatching { LocalDate.parse(date) }.isSuccess
    val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull()
    val parsedUntil = repeatUntil?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val repeatUntilValid = repeatUntil == null ||
        (parsedUntil != null && parsedDate != null && !parsedUntil.isBefore(parsedDate))
    val timeValid = time.isBlank() || Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$").matches(time)
    val today = LocalDate.now()
    val intervalValue = repeatInterval.toIntOrNull()?.coerceIn(1, 99)
    val intervalUnit = when (repeatKind) {
        RepeatKind.DAILY -> "days"
        RepeatKind.WEEKLY -> "weeks"
        RepeatKind.MONTHLY -> "months"
        RepeatKind.YEARLY -> "years"
        else -> null
    }
    fun buildRecurrence() = TaskRecurrence(
        kind = repeatKind,
        interval = intervalValue ?: 1,
        days = if (repeatKind == RepeatKind.WEEKLY) repeatDays else emptySet(),
        until = if (repeatKind == RepeatKind.NONE) null else parsedUntil
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTask == null) "Add a task" else "Edit task") },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                GroveTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "What needs doing?",
                    singleLine = true
                )
                GroveTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Notes (optional)",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = date == today.toString(),
                        onClick = { date = today.toString() },
                        label = { Text("Today") }
                    )
                    FilterChip(
                        selected = date == today.plusDays(1).toString(),
                        onClick = { date = today.plusDays(1).toString() },
                        label = { Text("Tomorrow") }
                    )
                    OutlinedButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            if (dateValid) LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
                            else "Pick date"
                        )
                    }
                }
                GroveTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = "Time (HH:mm, optional)",
                    placeholder = "09:30",
                    isError = !timeValid,
                    supportingText = if (!timeValid) "Use 24-hour time, for example 09:30" else null
                )
                Text("Priority", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Priority.entries.forEach { option ->
                        FilterChip(
                            selected = priority == option,
                            onClick = { priority = option },
                            label = { Text(option.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }

                HorizontalDivider()
                Text("Repeat", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        RepeatKind.NONE to "Once",
                        RepeatKind.DAILY to "Daily",
                        RepeatKind.WEEKDAYS to "Weekdays",
                        RepeatKind.WEEKLY to "Weekly",
                        RepeatKind.MONTHLY to "Monthly",
                        RepeatKind.YEARLY to "Yearly"
                    ).forEach { (kind, label) ->
                        FilterChip(
                            selected = repeatKind == kind,
                            onClick = {
                                repeatKind = kind
                                if (kind == RepeatKind.WEEKLY && repeatDays.isEmpty()) {
                                    parsedDate?.let { repeatDays = setOf(it.dayOfWeek) }
                                }
                            },
                            label = { Text(label) }
                        )
                    }
                }

                if (repeatKind != RepeatKind.NONE) {
                    if (intervalUnit != null) {
                        GroveTextField(
                            value = repeatInterval,
                            onValueChange = { raw ->
                                repeatInterval = raw.filter { it.isDigit() }.take(2)
                            },
                            label = "Repeat every",
                            supportingText = "Number of $intervalUnit between repeats, 1 to 99.",
                            isError = intervalValue == null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    if (repeatKind == RepeatKind.WEEKLY) {
                        Text("On these days", style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DayOfWeek.values().forEach { day ->
                                val chosen = day in repeatDays
                                FilterChip(
                                    selected = chosen,
                                    onClick = {
                                        repeatDays = if (chosen) {
                                            if (repeatDays.size <= 1) repeatDays else repeatDays - day
                                        } else {
                                            repeatDays + day
                                        }
                                    },
                                    label = {
                                        Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                                    }
                                )
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { showRepeatUntilPicker = true }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                parsedUntil?.let {
                                    "Until " + it.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
                                } ?: "No end date"
                            )
                        }
                        if (repeatUntil != null) {
                            TextButton(onClick = { repeatUntil = null }) { Text("Clear") }
                        }
                    }
                    if (!repeatUntilValid) {
                        Text(
                            "The end date cannot be before the task date.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    parsedDate?.let { start ->
                        Text(
                            if (repeatUntilValid) buildRecurrence().summary(start)
                            else "Choose a valid end date to see the repeat summary.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (initialTask?.seriesId != null) {
                        Text(
                            "Edits apply to this task and future repeats. Past entries stay as they were.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    "A timed task can send an Android notification. Delivery may be adjusted to save battery.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && dateValid && timeValid && repeatUntilValid &&
                    (repeatKind != RepeatKind.WEEKLY || repeatDays.isNotEmpty()) &&
                    (intervalUnit == null || intervalValue != null),
                onClick = {
                    onAdd(TaskDraft(title, description, priority, date, time, buildRecurrence(), initialTask))
                }
            ) { Text("Save task") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { date = LocalDate.ofEpochDay(it / 86_400_000L).toString() }
                    showDatePicker = false
                }) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = dateState) }
    }

    if (showRepeatUntilPicker) {
        DatePickerDialog(
            onDismissRequest = { showRepeatUntilPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    untilDateState.selectedDateMillis?.let {
                        repeatUntil = LocalDate.ofEpochDay(it / 86_400_000L).toString()
                    }
                    showRepeatUntilPicker = false
                }) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { showRepeatUntilPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = untilDateState) }
    }
}

private fun shortDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))

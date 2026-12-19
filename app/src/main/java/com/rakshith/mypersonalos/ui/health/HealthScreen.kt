package com.rakshith.mypersonalos.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.common.GroveTextField
import com.rakshith.mypersonalos.ui.common.formatMoney
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomEmptyState
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomHero
import com.rakshith.mypersonalos.ui.theme.RoomSectionHeader
import com.rakshith.mypersonalos.ui.theme.RoomTopBarTitle
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.roomSettle
import com.rakshith.mypersonalos.ui.theme.warningColor
import java.time.LocalDate

enum class HealthSection { WORKOUT, DIET }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(
    viewModel: HealthViewModel,
    onOpenMenu: (() -> Unit)? = null
) {
    var sectionName by rememberSaveable { mutableStateOf(HealthSection.WORKOUT.name) }
    val section = runCatching { HealthSection.valueOf(sectionName) }.getOrDefault(HealthSection.WORKOUT)

    BackHandler(enabled = section == HealthSection.DIET) {
        sectionName = HealthSection.WORKOUT.name
    }

    val studio = roomPalette(Room.STUDIO)
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    RoomTopBarTitle(
                        room = Room.STUDIO,
                        title = if (section == HealthSection.WORKOUT) "Fitness" else "Diet plan",
                        eyebrowSuffix = if (section == HealthSection.WORKOUT) "Workout" else "Meal plan"
                    )
                },
                navigationIcon = {
                    when {
                        section == HealthSection.DIET -> IconButton(
                            onClick = { sectionName = HealthSection.WORKOUT.name }
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Back to workout")
                        }
                        onOpenMenu != null -> IconButton(onClick = onOpenMenu) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                        }
                    }
                },
                actions = {
                    if (section == HealthSection.WORKOUT) {
                        TextButton(
                            onClick = { sectionName = HealthSection.DIET.name },
                            colors = ButtonDefaults.textButtonColors(contentColor = studio.altAccent)
                        ) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Diet plan", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (section) {
                HealthSection.WORKOUT -> WorkoutTab(viewModel)
                HealthSection.DIET -> DietTab(viewModel)
            }
        }
    }
}

/* ------------------------------------------------------------------ workout */

@Composable
private fun WorkoutTab(viewModel: HealthViewModel) {
    var editingExercise by remember { mutableStateOf<HealthExercise?>(null) }
    var dialogDay by remember { mutableIntStateOf(1) }
    var showExerciseDialog by remember { mutableStateOf(false) }
    var deletingExercise by remember { mutableStateOf<HealthExercise?>(null) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmRestore by remember { mutableStateOf(false) }

    val studio = roomPalette(Room.STUDIO)
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RoomHero(room = Room.STUDIO, settleModifier = Modifier.roomSettle(listState)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "THIS WEEK",
                            style = MaterialTheme.typography.labelSmall,
                            color = studio.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${viewModel.weekDone} of ${viewModel.weekTotal} exercises done",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Checks clear automatically every Monday",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RoomGlyphBadge(RoomGlyphs.health, size = 38.dp, tintOverride = studio.accent)
                }
                LinearProgressIndicator(
                    progress = {
                        if (viewModel.weekTotal == 0) 0f
                        else viewModel.weekDone.toFloat() / viewModel.weekTotal
                    },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = studio.accent,
                    trackColor = studio.accent.copy(alpha = 0.12f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { confirmReset = true },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) { Text("Reset week", color = studio.accent, fontWeight = FontWeight.SemiBold) }
                    TextButton(
                        onClick = { confirmRestore = true },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) { Text("Restore plan", color = studio.accent, fontWeight = FontWeight.SemiBold) }
                }
            }
        }

        WorkoutDays.forEach { day ->
            val dayExercises = viewModel.exercises
                .filter { it.dayIndex == day.index }
                .sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .padding(end = 9.dp)
                            .width(4.dp)
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(studio.accent.copy(alpha = 0.85f))
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            "DAY ${day.index}",
                            style = MaterialTheme.typography.labelSmall,
                            color = studio.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            day.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            day.focus,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = {
                            dialogDay = day.index
                            editingExercise = null
                            showExerciseDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = studio.accent)
                        Spacer(Modifier.width(4.dp))
                        Text("Add", color = studio.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, studio.accent.copy(alpha = 0.14f))
                ) {
                    if (dayExercises.isEmpty()) {
                        Text(
                            "No exercises yet. Add the first one.",
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column {
                            dayExercises.forEachIndexed { index, exercise ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 52.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                                ExerciseRow(
                                    exercise = exercise,
                                    done = exercise.completedWeek == viewModel.weekKey,
                                    onToggle = { viewModel.toggleExercise(exercise) },
                                    onEdit = {
                                        dialogDay = exercise.dayIndex
                                        editingExercise = exercise
                                        showExerciseDialog = true
                                    },
                                    onDelete = { deletingExercise = exercise }
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showExerciseDialog) {
        val day = WorkoutDays.first { it.index == dialogDay }
        ExerciseDialog(
            day = day,
            existing = editingExercise,
            onDismiss = { showExerciseDialog = false },
            onSave = { name, sets, reps, tempo ->
                viewModel.saveExercise(editingExercise?.id, dialogDay, name, sets, reps, tempo)
                showExerciseDialog = false
            }
        )
    }

    deletingExercise?.let { exercise ->
        AlertDialog(
            onDismissRequest = { deletingExercise = null },
            title = { Text("Delete exercise?") },
            text = { Text("‘${exercise.name}’ will be removed from Day ${exercise.dayIndex}.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteExercise(exercise.id)
                    deletingExercise = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deletingExercise = null }) { Text("Cancel") } }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset this week?") },
            text = { Text("All exercise ticks will be cleared. The exercises themselves stay.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetWeek()
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text("Restore the default plan?") },
            text = { Text("Your current exercises and this week's ticks will be replaced with the original seven-day plan.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.restoreDefaultWorkout()
                    confirmRestore = false
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ExerciseRow(
    exercise: HealthExercise,
    done: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val studio = roomPalette(Room.STUDIO)
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .padding(start = 4.dp)
                .width(4.dp)
                .height(32.dp)
                .clip(CircleShape)
                .background(if (done) studio.accent else studio.accent.copy(alpha = 0.35f))
        )
        Checkbox(
            checked = done,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = studio.accent)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                exercise.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
            val volumeLine = when {
                exercise.sets == "—" && exercise.reps == "—" -> exercise.tempo
                exercise.sets == "1" -> exercise.reps
                else -> "${exercise.sets} sets × ${exercise.reps}"
            }
            if (volumeLine.isNotBlank() && volumeLine != "—") {
                Text(
                    volumeLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (exercise.tempo.isNotBlank() && exercise.tempo != "—" && exercise.tempo != volumeLine) {
                Text(
                    "Tempo ${exercise.tempo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Exercise options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Edit") },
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

@Composable
private fun ExerciseDialog(
    day: WorkoutDay,
    existing: HealthExercise?,
    onDismiss: () -> Unit,
    onSave: (name: String, sets: String, reps: String, tempo: String) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var sets by remember(existing) { mutableStateOf(existing?.sets.orEmpty()) }
    var reps by remember(existing) { mutableStateOf(existing?.reps.orEmpty()) }
    var tempo by remember(existing) {
        mutableStateOf(existing?.tempo?.takeIf { it != "—" }.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add exercise" else "Edit exercise") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Day ${day.index} · ${day.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GroveTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Exercise name",
                    placeholder = "Incline DB Press"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroveTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        label = "Sets",
                        placeholder = "3–4",
                        modifier = Modifier.weight(1f)
                    )
                    GroveTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        label = "Reps",
                        placeholder = "8–10",
                        modifier = Modifier.weight(1f)
                    )
                }
                GroveTextField(
                    value = tempo,
                    onValueChange = { tempo = it },
                    label = "Tempo / notes",
                    placeholder = "3:1:2:1"
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onSave(name, sets, reps, tempo) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/* --------------------------------------------------------------------- diet */

@Composable
private fun DietTab(viewModel: HealthViewModel) {
    var editingMeal by remember { mutableStateOf<DietMeal?>(null) }
    var showMealDialog by remember { mutableStateOf(false) }
    var deletingMeal by remember { mutableStateOf<DietMeal?>(null) }
    var showTargets by remember { mutableStateOf(false) }
    var confirmRestore by remember { mutableStateOf(false) }

    var plan by remember { mutableStateOf<PlanResult?>(null) }

    val target = viewModel.proteinTargetGrams
    val protein = viewModel.proteinToday
    val plannedCost = viewModel.plannedMonthlyCostPaise
    val budget = viewModel.foodBudgetPaise
    var request by rememberSaveable(target, budget) {
        mutableStateOf("$target" + "g protein under " + formatMoney(budget))
    }

    val studio = roomPalette(Room.STUDIO)
    val kitchen = studio.altAccent
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RoomHero(room = Room.STUDIO, settleModifier = Modifier.roomSettle(listState)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "PROTEIN TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = kitchen,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "$protein g",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                " of $target g target",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Text(
                            "Tick each meal as you eat it. The checklist starts fresh every day.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { showTargets = true }) {
                        Text("Targets", color = kitchen, fontWeight = FontWeight.SemiBold)
                    }
                }
                LinearProgressIndicator(
                    progress = { if (target <= 0) 0f else (protein.toFloat() / target).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = if (target > 0 && protein >= target) studio.accent else kitchen,
                    trackColor = kitchen.copy(alpha = 0.12f)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = studio.altSoft),
                border = BorderStroke(1.dp, kitchen.copy(alpha = 0.2f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "FOOD BUDGET",
                                style = MaterialTheme.typography.labelSmall,
                                color = kitchen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${formatMoney(plannedCost)} estimated / month",
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Budget ${formatMoney(budget)} · meal costs are estimates",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = MaterialTheme.shapes.medium, color = kitchen.copy(alpha = 0.13f)) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = kitchen,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (budget <= 0L) 0f
                            else (plannedCost.toFloat() / budget).coerceIn(0f, 1f)
                        },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = if (budget > 0 && plannedCost > budget) warningColor() else kitchen,
                        trackColor = kitchen.copy(alpha = 0.12f)
                    )
                    if (budget > 0L && plannedCost > budget) {
                        Text(
                            "${formatMoney(plannedCost - budget)} above the monthly food budget",
                            style = MaterialTheme.typography.labelSmall,
                            color = warningColor()
                        )
                    }
                }
            }
        }

        item {
            RoomSectionHeader(
                title = "Today's meals",
                room = Room.STUDIO,
                actionLabel = "Add meal",
                onAction = {
                    editingMeal = null
                    showMealDialog = true
                }
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, kitchen.copy(alpha = 0.16f))
            ) {
                if (viewModel.meals.isEmpty()) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_fitness,
                        title = "No meals yet",
                        message = "Add one or build a plan below.",
                        actionLabel = "Add meal",
                        onAction = {
                            editingMeal = null
                            showMealDialog = true
                        }
                    )
                } else {
                    Column {
                        viewModel.meals.sortedBy { it.sortOrder }.forEachIndexed { index, meal ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 52.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                            MealRow(
                                meal = meal,
                                done = meal.completedDate == LocalDate.now().toString(),
                                onToggle = { viewModel.toggleMeal(meal) },
                                onEdit = {
                                    editingMeal = meal
                                    showMealDialog = true
                                },
                                onDelete = { deletingMeal = meal }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, kitchen.copy(alpha = 0.14f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = kitchen.copy(alpha = 0.13f)
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = kitchen,
                                modifier = Modifier.padding(8.dp).size(18.dp)
                            )
                        }
                        Column(Modifier.padding(start = 10.dp).weight(1f)) {
                            Text(
                                "Local plan builder",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Runs on this phone from a fixed food catalogue",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "Set a protein target and a monthly food budget. The builder picks the closest combination of five meals without using a network or a cloud model.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GroveTextField(
                        value = request,
                        onValueChange = { request = it },
                        label = "What do you want?",
                        placeholder = "70g protein under ₹5,000",
                        supportingText = "Protein in grams and a monthly rupee limit."
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                val targets = parsePlanRequest(request, target, budget)
                                plan = buildDietPlan(targets.proteinGrams, targets.monthlyBudgetPaise)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = kitchen,
                                contentColor = studio.altOnAccent
                            )
                        ) { Text("Build plan") }
                        TextButton(
                            onClick = { plan = buildDietPlan(target, budget) },
                            colors = ButtonDefaults.textButtonColors(contentColor = kitchen)
                        ) { Text("Use current targets") }
                    }
                    plan?.let { result ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            "${result.totalProtein} g protein · ${formatMoney(result.monthlyCostPaise)} / month estimated",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!result.withinBudget) {
                            Text(
                                "Closest match — this is above the requested monthly budget.",
                                style = MaterialTheme.typography.labelSmall,
                                color = warningColor()
                            )
                        }
                        result.meals.forEach { meal ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "${meal.proteinGrams}g",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = kitchen,
                                    modifier = Modifier.width(30.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(meal.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        meal.items,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    viewModel.applyPlan(result)
                                    plan = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = kitchen,
                                    contentColor = studio.altOnAccent
                                )
                            ) { Text("Apply to checklist") }
                            TextButton(
                                onClick = { plan = null },
                                colors = ButtonDefaults.textButtonColors(contentColor = kitchen)
                            ) { Text("Discard") }
                        }
                    }
                    TextButton(
                        onClick = { confirmRestore = true },
                        modifier = Modifier.align(Alignment.Start),
                        colors = ButtonDefaults.textButtonColors(contentColor = kitchen)
                    ) { Text("Restore default 68g plan") }
                }
            }
        }

        item {
            Text(
                "Protein values and costs are estimates for planning, not medical or financial advice. Prices vary by brand and city.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showMealDialog) {
        MealDialog(
            existing = editingMeal,
            onDismiss = { showMealDialog = false },
            onSave = { name, items, proteinGrams, costPaise ->
                viewModel.saveMeal(editingMeal?.id, name, items, proteinGrams, costPaise)
                showMealDialog = false
            }
        )
    }

    deletingMeal?.let { meal ->
        AlertDialog(
            onDismissRequest = { deletingMeal = null },
            title = { Text("Delete meal?") },
            text = { Text("‘${meal.name}’ will be removed from the daily checklist.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMeal(meal.id)
                    deletingMeal = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deletingMeal = null }) { Text("Cancel") } }
        )
    }

    if (showTargets) {
        TargetsDialog(
            proteinTarget = target,
            foodBudgetPaise = budget,
            onDismiss = { showTargets = false },
            onSave = { grams, budgetPaise ->
                viewModel.updateTargets(grams, budgetPaise)
                showTargets = false
            }
        )
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text("Restore the default diet?") },
            text = { Text("The five-meal 68g plan will replace the current checklist. Today's ticks will clear.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.restoreDefaultDiet()
                    confirmRestore = false
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun MealRow(
    meal: DietMeal,
    done: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val kitchen = roomPalette(Room.STUDIO).altAccent
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .padding(start = 4.dp)
                .width(4.dp)
                .height(32.dp)
                .clip(CircleShape)
                .background(if (done) kitchen else kitchen.copy(alpha = 0.35f))
        )
        Checkbox(
            checked = done,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = kitchen)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                meal.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
            Text(
                meal.items,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${meal.proteinGrams} g protein · ${formatMoney(meal.costPaise)} / day",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else kitchen
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Meal options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Edit") },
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

@Composable
private fun MealDialog(
    existing: DietMeal?,
    onDismiss: () -> Unit,
    onSave: (name: String, items: String, proteinGrams: Int, costPaise: Long) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var items by remember(existing) { mutableStateOf(existing?.items.orEmpty()) }
    var protein by remember(existing) { mutableStateOf(existing?.proteinGrams?.takeIf { it > 0 }?.toString().orEmpty()) }
    var rupees by remember(existing) {
        mutableStateOf(existing?.costPaise?.takeIf { it > 0 }?.let { (it / 100).toString() }.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add meal" else "Edit meal") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GroveTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Meal",
                    placeholder = "Breakfast"
                )
                GroveTextField(
                    value = items,
                    onValueChange = { items = it },
                    label = "Food items and portions",
                    placeholder = "2 eggs + 60g oats + 1 banana",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroveTextField(
                        value = protein,
                        onValueChange = { protein = it.filter(Char::isDigit).take(3) },
                        label = "Protein (g)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    GroveTextField(
                        value = rupees,
                        onValueChange = { rupees = it.filter(Char::isDigit).take(5) },
                        label = "Cost (₹ / day)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && items.isNotBlank(),
                onClick = {
                    onSave(
                        name,
                        items,
                        protein.toIntOrNull() ?: 0,
                        (rupees.toLongOrNull() ?: 0L) * 100L
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TargetsDialog(
    proteinTarget: Int,
    foodBudgetPaise: Long,
    onDismiss: () -> Unit,
    onSave: (proteinGrams: Int, budgetPaise: Long) -> Unit
) {
    var protein by remember { mutableStateOf(proteinTarget.toString()) }
    var budget by remember { mutableStateOf((foodBudgetPaise / 100).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily targets") },
        text = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GroveTextField(
                    value = protein,
                    onValueChange = { protein = it.filter(Char::isDigit).take(3) },
                    label = "Protein target (g)",
                    supportingText = "The daily protein the plan should aim for.",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                GroveTextField(
                    value = budget,
                    onValueChange = { budget = it.filter(Char::isDigit).take(6) },
                    label = "Monthly food budget (₹)",
                    supportingText = "Meal costs are estimates, not live prices.",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = (protein.toIntOrNull() ?: 0) in 30..150,
                onClick = {
                    onSave(
                        protein.toIntOrNull() ?: proteinTarget,
                        (budget.toLongOrNull() ?: 0L) * 100L
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

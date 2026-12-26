package com.rakshith.mypersonalos.ui.health

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.rakshith.mypersonalos.ui.common.formatMoney
import com.rakshith.mypersonalos.ui.gym.ForgeGymEntryRow
import com.rakshith.mypersonalos.ui.gym.ForgeGymStreakCard
import com.rakshith.mypersonalos.ui.gym.ForgeGymWeekCard
import com.rakshith.mypersonalos.ui.gym.ForgeTodaySessionCard
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class HealthSection { WORKOUT, GYM, DIET }

@Composable
fun HealthScreen(
    viewModel: HealthViewModel,
    onOpenMenu: (() -> Unit)? = null
) {
    var sectionName by rememberSaveable { mutableStateOf(HealthSection.WORKOUT.name) }
    val section = runCatching { HealthSection.valueOf(sectionName) }
        .getOrDefault(HealthSection.WORKOUT)
    var showTargets by remember { mutableStateOf(false) }
    var pendingPlanRequest by remember { mutableIntStateOf(0) }

    BackHandler(enabled = section != HealthSection.WORKOUT) {
        sectionName = HealthSection.WORKOUT.name
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Forge.Obsidian)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x21FFA03C), 0.62f to Color.Transparent),
                        center = Offset(size.width * 0.88f, 0f),
                        radius = size.width * 1.2f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x1280A0C8), 0.62f to Color.Transparent),
                        center = Offset(0f, size.height * 0.08f),
                        radius = size.width * 0.9f
                    )
                )
            }
    ) {
        Column(Modifier.fillMaxSize()) {
            when (section) {
                HealthSection.WORKOUT -> {
                    ForgeTopBar(
                        eyebrow = "The Studio · Gym",
                        title = "The Forge",
                        backLabel = "Back to home",
                        onBack = onOpenMenu,
                        actionLabel = "Diet plan",
                        actionIcon = ForgeIcons.Fork,
                        onAction = { sectionName = HealthSection.DIET.name }
                    )
                    WorkoutTab(
                        viewModel = viewModel,
                        openPlanRequest = pendingPlanRequest,
                        onOpenPlanRequestConsumed = { pendingPlanRequest = 0 },
                        onOpenGymTracker = { sectionName = HealthSection.GYM.name }
                    )
                }
                HealthSection.GYM -> {
                    ForgeTopBar(
                        eyebrow = "The Studio · Streak",
                        title = "Gym tracker",
                        backLabel = "Back to Forge",
                        onBack = { sectionName = HealthSection.WORKOUT.name }
                    )
                    GymTrackerTab(
                        viewModel = viewModel,
                        onOpenPlan = {
                            pendingPlanRequest += 1
                            sectionName = HealthSection.WORKOUT.name
                        }
                    )
                }
                HealthSection.DIET -> {
                    ForgeTopBar(
                        eyebrow = "The Studio · Fuel",
                        title = "Fuel",
                        backLabel = "Back to workout",
                        onBack = { sectionName = HealthSection.WORKOUT.name },
                        actionLabel = "Targets",
                        actionIcon = ForgeIcons.Target,
                        onAction = { showTargets = true }
                    )
                    DietTab(viewModel)
                }
            }
        }
    }

    if (showTargets) {
        TargetsDialog(
            proteinTarget = viewModel.proteinTargetGrams,
            foodBudgetPaise = viewModel.foodBudgetPaise,
            onDismiss = { showTargets = false },
            onSave = { grams, budgetPaise ->
                viewModel.updateTargets(grams, budgetPaise)
                showTargets = false
            }
        )
    }
}

@Composable
private fun ForgeTopBar(
    eyebrow: String,
    title: String,
    backLabel: String,
    onBack: (() -> Unit)?,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 15.dp, end = 15.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val circle = CircleShape
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(circle)
                .background(Color(0x0AFFFFFF))
                .border(1.dp, Color(0x1AFFFFFF), circle)
                .clickable(enabled = onBack != null, role = Role.Button) { onBack?.invoke() }
                .semantics { contentDescription = backLabel },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ForgeIcons.Back,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color(0xFFEDE9E2)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                fontSize = 8.5.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold,
                color = Forge.Amber,
                maxLines = 1
            )
            Text(
                text = title.uppercase(),
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 29.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.6.sp,
                color = Color(0xFFF7F3EC),
                maxLines = 1
            )
        }
        if (actionLabel != null && actionIcon != null && onAction != null) {
            Spacer(Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(circle)
                    .background(
                        Brush.verticalGradient(listOf(Color(0x2EFFB547), Color(0x0FFFB547))),
                        circle
                    )
                    .border(1.dp, Color(0x57FFB547), circle)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = Color(0xFFFFC15A)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = actionLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFC15A),
                    maxLines = 1
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ workout */

@Composable
private fun WorkoutTab(
    viewModel: HealthViewModel,
    openPlanRequest: Int = 0,
    onOpenPlanRequestConsumed: () -> Unit = {},
    onOpenGymTracker: () -> Unit = {}
) {
    var editingExercise by remember { mutableStateOf<HealthExercise?>(null) }
    var dialogDay by remember { mutableIntStateOf(1) }
    var showExerciseDialog by remember { mutableStateOf(false) }
    var deletingExercise by remember { mutableStateOf<HealthExercise?>(null) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmRestore by remember { mutableStateOf(false) }
    var expandedMask by rememberSaveable { mutableIntStateOf(0) }

    // Start every phase collapsed; reset when returning to The Forge.
    DisposableEffect(Unit) {
        onDispose { viewModel.markWorkoutLeft() }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val weekKey = viewModel.weekKey
    val exercises = viewModel.exercises
    val weekDone = viewModel.weekDone
    val weekTotal = viewModel.weekTotal
    val gymStats = viewModel.gymStats
    val planIndex = gymStats.todayPlanIndex
    val phaseCount = exercises.count { it.dayIndex in 1..6 }
    val recoveryExercises = exercises
        .filter { it.dayIndex == 7 }
        .sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))

    LaunchedEffect(openPlanRequest) {
        val reset = viewModel.consumeWorkoutReset()
        if (openPlanRequest > 0) {
            onOpenPlanRequestConsumed()
            // Indexes: 0 hero, 1 gym tracker entry, 2 training-week header,
            // 3..8 the six Forge phases, 9.. the recovery items.
            if (planIndex in 1..6) {
                expandedMask = (if (reset) 0 else expandedMask) or (1 shl (planIndex - 1))
                scope.launch { listState.animateScrollToItem(2 + planIndex) }
            } else {
                if (reset) expandedMask = 0
                scope.launch { listState.animateScrollToItem(3 + ForgePhases.size) }
            }
        } else if (reset) {
            expandedMask = 0
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item(key = "hero") {
            ForgeHero(
                weekKey = weekKey,
                done = weekDone,
                total = weekTotal,
                onReset = { confirmReset = true },
                onRestore = { confirmRestore = true }
            )
        }
        item(key = "gym-entry") {
            ForgeGymEntryRow(onClick = onOpenGymTracker)
        }
        item(key = "training-week") {
            ForgeSectionRow(
                title = "Training week",
                count = "6 phases · $phaseCount lifts",
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(items = ForgePhases, key = { "phase-${it.number}" }) { phase ->
            val phaseExercises = exercises
                .filter { it.dayIndex == phase.day }
                .sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))
            val expanded = (expandedMask and (1 shl (phase.number - 1))) != 0
            PhaseCard(
                phase = phase,
                exercises = phaseExercises,
                weekKey = weekKey,
                expanded = expanded,
                listState = listState,
                onToggleExpand = {
                    expandedMask = expandedMask xor (1 shl (phase.number - 1))
                },
                onAdd = {
                    dialogDay = phase.day
                    editingExercise = null
                    showExerciseDialog = true
                },
                onToggle = { viewModel.toggleExercise(it) },
                onEdit = { exercise ->
                    dialogDay = exercise.dayIndex
                    editingExercise = exercise
                    showExerciseDialog = true
                },
                onDelete = { deletingExercise = it },
                onReorder = { orderedIds ->
                    viewModel.reorderExercises(phase.day, orderedIds)
                }
            )
        }
        itemsIndexed(
            items = recoveryExercises,
            key = { _, exercise -> "recovery-${exercise.id}" }
        ) { index, exercise ->
            RecoveryCard(
                exercise = exercise,
                variant = index,
                done = exercise.completedWeek == weekKey,
                onToggle = { viewModel.toggleExercise(exercise) },
                onEdit = {
                    dialogDay = 7
                    editingExercise = exercise
                    showExerciseDialog = true
                },
                onDelete = { deletingExercise = exercise }
            )
        }
        item(key = "recovery-add") {
            ForgeAddRow(
                label = "Add recovery item",
                accent = Forge.Steel,
                onClick = {
                    dialogDay = 7
                    editingExercise = null
                    showExerciseDialog = true
                }
            )
        }
    }

    if (showExerciseDialog) {
        val phase = phaseForDay(dialogDay)
        val subtitle = phase?.let {
            "Phase ${it.number.toString().padStart(2, '0')} · ${it.title}"
        } ?: "Day 7 · Recovery"
        ExerciseDialog(
            subtitle = subtitle,
            existing = editingExercise,
            recommendations = if (editingExercise == null) {
                ExerciseCatalog.forDay(dialogDay)
            } else {
                emptyList()
            },
            existingNames = if (editingExercise == null) {
                viewModel.exercises
                    .filter { it.dayIndex == dialogDay }
                    .map { it.name.trim().lowercase() }
                    .toSet()
            } else {
                emptySet()
            },
            onQuickAdd = { recommendation ->
                viewModel.addRecommendedExercise(dialogDay, recommendation)
            },
            onDismiss = { showExerciseDialog = false },
            onSave = { name, sets, reps, tempo ->
                viewModel.saveExercise(editingExercise?.id, dialogDay, name, sets, reps, tempo)
                showExerciseDialog = false
            }
        )
    }

    deletingExercise?.let { exercise ->
        val phase = phaseForDay(exercise.dayIndex)
        val where = phase?.let {
            "Phase ${it.number.toString().padStart(2, '0')} · ${it.title}"
        } ?: "Day 7 · Recovery"
        ForgeAlertDialog(
            title = "Delete exercise?",
            onDismiss = { deletingExercise = null },
            confirmButton = {
                ForgeDangerButton(
                    text = "Delete",
                    onClick = {
                        viewModel.deleteExercise(exercise.id)
                        deletingExercise = null
                    }
                )
            },
            dismissButton = { ForgeGhostButton("Cancel", onClick = { deletingExercise = null }) }
        ) {
            ForgeDialogMessage("‘${exercise.name}’ will be removed from $where.")
        }
    }

    if (confirmReset) {
        ForgeAlertDialog(
            title = "Reset this week?",
            onDismiss = { confirmReset = false },
            confirmButton = {
                ForgePrimaryButton(
                    text = "Reset",
                    onClick = {
                        viewModel.resetWeek()
                        confirmReset = false
                    }
                )
            },
            dismissButton = { ForgeGhostButton("Cancel", onClick = { confirmReset = false }) }
        ) {
            ForgeDialogMessage("All exercise ticks will be cleared. The exercises themselves stay.")
        }
    }

    if (confirmRestore) {
        ForgeAlertDialog(
            title = "Restore the default plan?",
            onDismiss = { confirmRestore = false },
            confirmButton = {
                ForgePrimaryButton(
                    text = "Restore",
                    onClick = {
                        viewModel.restoreDefaultWorkout()
                        confirmRestore = false
                    }
                )
            },
            dismissButton = { ForgeGhostButton("Cancel", onClick = { confirmRestore = false }) }
        ) {
            ForgeDialogMessage(
                "Your current exercises and this week's ticks will be replaced with the original six-phase plan and recovery day."
            )
        }
    }
}

@Composable
private fun GymTrackerTab(
    viewModel: HealthViewModel,
    onOpenPlan: () -> Unit
) {
    val gymStats = viewModel.gymStats
    val exercises = viewModel.exercises
    val planIndex = gymStats.todayPlanIndex
    val plan = WorkoutDays.firstOrNull { it.index == planIndex }
    val planExerciseCount = exercises.count { it.dayIndex == planIndex }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item(key = "gym-week") {
            ForgeGymWeekCard(
                stats = gymStats,
                onSelectTarget = { viewModel.setGymWeeklyTarget(it) }
            )
        }
        item(key = "gym-streak") {
            ForgeGymStreakCard(stats = gymStats)
        }
        item(key = "gym-today") {
            ForgeTodaySessionCard(
                stats = gymStats,
                dayTitle = plan?.title ?: "Training",
                focus = plan?.focus ?: "Strength session",
                exerciseCount = planExerciseCount,
                onToggleToday = { viewModel.toggleGymSession() },
                onOpenPlan = onOpenPlan
            )
        }
    }
}

@Composable
private fun ForgeHero(
    weekKey: String,
    done: Int,
    total: Int,
    onReset: () -> Unit,
    onRestore: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val fraction = if (total == 0) 0f else done.toFloat() / total
    val pct = (fraction * 100f).roundToInt()
    val weekNumber = weekKey.substringAfter("-W", "").toIntOrNull() ?: 1
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .drawBehind {
                drawAngledGradient(
                    140f,
                    arrayOf(0f to Color(0xFF181512), 0.55f to Color(0xFF0E1013), 1f to Color(0xFF090A0C))
                )
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x52FFA032), 0.58f to Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width * 0.95f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x33825032), 0.60f to Color.Transparent),
                        center = Offset(0f, size.height),
                        radius = size.width * 0.75f
                    )
                )
                clipRect(right = size.width * 0.74f) {
                    stripes(118f, 16.dp.toPx(), Color.White.copy(alpha = 0.045f))
                }
            }
            .border(1.dp, Color(0x17FFFFFF), shape)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Week ${weekNumber.toString().padStart(2, '0')} · Block A".uppercase(),
                        fontSize = 9.sp,
                        letterSpacing = 1.7.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forge.Amber
                    )
                    Text(
                        text = buildAnnotatedString {
                            append("6-DAY ")
                            withStyle(SpanStyle(color = Forge.Amber)) { append("SPLIT") }
                        },
                        modifier = Modifier.padding(top = 4.dp),
                        fontFamily = ForgeDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp,
                        lineHeight = 36.sp,
                        letterSpacing = 0.4.sp,
                        color = Color(0xFFF7F3EC)
                    )
                    Text(
                        text = "Six phases. One recovery day. Tick each lift as you train.",
                        modifier = Modifier.padding(top = 5.dp),
                        fontSize = 11.sp,
                        lineHeight = 15.5.sp,
                        color = Color(0xB8F4F1EC)
                    )
                }
                Spacer(Modifier.width(10.dp))
                ForgeRing(
                    progress = fraction,
                    size = 86.dp,
                    startAngle = -90f,
                    accentStart = Color(0xFFFFC15A),
                    accentEnd = Color(0xFFC97A12),
                    inner = Color(0xFF0C0D0F)
                ) {
                    Text(
                        text = "$pct%",
                        fontFamily = ForgeDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        lineHeight = 27.sp,
                        color = Color(0xFFF6F2EA),
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "$done of $total",
                        modifier = Modifier.padding(top = 3.dp),
                        fontSize = 6.8.sp,
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0x94F4F1EC)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.5.dp)
                        .clip(CircleShape)
                        .background(Color(0x1AFFFFFF))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFC97A12), Color(0xFFFFC15A))
                                )
                            )
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$done of $total exercises done",
                    fontSize = 9.5.sp,
                    color = Color(0x9EF4F1EC),
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1
                )
            }
            Row(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ForgeGhostButton("Reset week", onReset)
                ForgeGhostButton("Restore plan", onRestore)
            }
        }
    }
}

@Composable
private fun PhaseCard(
    phase: ForgePhase,
    exercises: List<HealthExercise>,
    weekKey: String,
    expanded: Boolean,
    listState: LazyListState,
    onToggleExpand: () -> Unit,
    onAdd: () -> Unit,
    onToggle: (HealthExercise) -> Unit,
    onEdit: (HealthExercise) -> Unit,
    onDelete: (HealthExercise) -> Unit,
    onReorder: (List<String>) -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val family = phase.family
    val accent = family.accent
    val total = exercises.size
    val doneCount = exercises.count { it.completedWeek == weekKey }
    val progress = if (total == 0) 0f else doneCount.toFloat() / total
    val setsTotal = exercises.sumOf { setsLower(it.sets) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "phaseChevron"
    )
    val phasePhotos = remember(exercises) {
        exercises
            .sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))
            .mapNotNull { exercise ->
                exerciseArtKeys(exercise.name).firstOrNull()?.let { forgeArtRes(it) }
            }
            .distinct()
    }

    var reorderMode by remember(phase.number) { mutableStateOf(false) }
    val reorderIds = remember(phase.number) { mutableStateListOf<String>() }
    var draggingId by remember(phase.number) { mutableStateOf<String?>(null) }
    var dragOffsetY by remember(phase.number) { mutableFloatStateOf(0f) }
    var dragPointerY by remember(phase.number) { mutableFloatStateOf(0f) }
    var orderChanged by remember(phase.number) { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val viewHeightPx = LocalView.current.height.toFloat().takeIf { it > 0f }
        ?: with(density) { 800.dp.toPx() }
    val stepPx = with(density) { (ReorderRowHeight + ReorderRowGap).toPx() }
    val scrollScope = rememberCoroutineScope()
    val orderedBySort = remember(exercises) {
        exercises.sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))
    }

    LaunchedEffect(exercises.map { it.id }, reorderMode) {
        if (reorderMode && draggingId == null) {
            reorderIds.clear()
            reorderIds.addAll(orderedBySort.map { it.id })
        }
    }

    // Keep scrolling the outer list while a dragged handle sits near the edges.
    LaunchedEffect(draggingId) {
        if (draggingId == null) return@LaunchedEffect
        val edge = with(density) { 120.dp.toPx() }
        while (isActive) {
            val y = dragPointerY
            if (y > 0f) {
                val delta = when {
                    y > viewHeightPx - edge ->
                        ((y - (viewHeightPx - edge)) / edge).coerceIn(0.25f, 1f) * 24f
                    y < edge -> -(((edge - y) / edge).coerceIn(0.25f, 1f) * 24f)
                    else -> 0f
                }
                if (delta != 0f) listState.scrollBy(delta)
            }
            delay(16)
        }
    }

    fun persistOrder(ids: List<String>) {
        if (orderChanged || ids != orderedBySort.map { it.id }) {
            orderChanged = false
            onReorder(ids)
        }
    }

    fun moveByOne(id: String, delta: Int) {
        val from = reorderIds.indexOf(id)
        if (from < 0) return
        val to = (from + delta).coerceIn(0, reorderIds.lastIndex)
        if (to == from) return
        reorderIds.removeAt(from)
        reorderIds.add(to, id)
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onReorder(reorderIds.toList())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Forge.PhaseBody)
            .border(1.dp, Color(0x16FFFFFF), shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .drawBehind {
                    drawPhaseBackdrop(family)
                    drawPhasePattern(family)
                }
                .clickable(
                    role = Role.Button,
                    onClickLabel = if (expanded) "Collapse ${phase.title}" else "Expand ${phase.title}",
                    onClick = onToggleExpand
                )
        ) {
            Icon(
                imageVector = ForgeMotifs.of(family),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 14.dp, y = 9.dp)
                    .height(if (expanded) 158.dp else 140.dp)
                    .aspectRatio(200f / 220f),
                tint = accent.copy(alpha = if (phasePhotos.isNotEmpty()) 0.16f else 0.6f)
            )
            Text(
                text = phase.number.toString().padStart(2, '0'),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 30.dp, end = 14.dp),
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 72.sp,
                lineHeight = 68.sp,
                letterSpacing = (-1).sp,
                color = Color.White.copy(alpha = 0.075f)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 15.dp,
                        end = 15.dp,
                        top = 15.dp,
                        bottom = if (phasePhotos.isNotEmpty()) 78.dp else 14.dp
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(11.dp)
                            .height(1.5.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Phase ${phase.number.toString().padStart(2, '0')} · Day ${phase.number} of 6".uppercase(),
                        fontSize = 9.5.sp,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                Text(
                    text = phase.title.uppercase(),
                    modifier = Modifier.fillMaxWidth(0.82f).padding(top = 5.dp),
                    fontFamily = ForgeDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (expanded) 38.sp else 34.sp,
                    lineHeight = if (expanded) 36.sp else 32.sp,
                    letterSpacing = 0.4.sp,
                    color = Color(0xFFF7F4EE),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        shadow = Shadow(Color(0x8C000000), Offset(0f, 2f), blurRadius = 12f)
                    )
                )
                Text(
                    text = phase.focus,
                    modifier = Modifier.fillMaxWidth(0.82f).padding(top = 4.dp),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = Color(0xB8F4F1EC)
                )
                Text(
                    text = "$total ${if (total == 1) "exercise" else "exercises"} · $setsTotal working ${if (setsTotal == 1) "set" else "sets"}",
                    modifier = Modifier.padding(top = 3.dp),
                    fontSize = 9.5.sp,
                    letterSpacing = 0.1.sp,
                    color = Color(0x80F4F1EC),
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color(0x24FFFFFF))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = when {
                            total > 0 && doneCount == total -> "Phase complete · $doneCount / $total this week"
                            total == 0 -> "0 / 0 done this week"
                            else -> "$doneCount / $total done this week"
                        },
                        fontSize = 9.5.sp,
                        color = Color(0x9EF4F1EC),
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 12.dp)
                    .size(26.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
                    .clip(CircleShape)
                    .background(Color(0x6B08090B))
                    .border(1.dp, if (expanded) accent else Color(0x24FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ForgeIcons.Chevron,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (expanded) accent else Color(0xCCF4F1EC)
                )
            }
            if (phasePhotos.isNotEmpty()) {
                val shown = phasePhotos.take(5)
                val extra = phasePhotos.size - shown.size
                val stripShape = RoundedCornerShape(9.dp)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 15.dp, end = 15.dp, bottom = 14.dp)
                        .height(46.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    shown.forEachIndexed { index, res ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(stripShape)
                        ) {
                            Image(
                                painter = painterResource(res),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (index == shown.lastIndex && extra > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x9E07080A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+$extra",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF7F4EE)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(1.dp, Color(0x30FFFFFF), stripShape)
                            )
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0x3808090B), Color(0xC7050608))))
                    .drawBehind {
                        drawLine(
                            color = Color(0x11FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(start = 11.dp, end = 11.dp, top = 11.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            total == 0 -> "No lifts yet · Add recommended"
                            else -> if (total == 1) "1 lift in this phase" else "$total lifts in this phase"
                        },
                        modifier = Modifier.weight(1f),
                        fontSize = 9.5.sp,
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Forge.Muted
                    )
                    if (total > 1) {
                        ForgeLinkButton(
                            text = if (reorderMode) "Done" else "Reorder",
                            onClick = {
                                if (reorderMode) {
                                    draggingId = null
                                    dragOffsetY = 0f
                                    reorderMode = false
                                } else {
                                    reorderIds.clear()
                                    reorderIds.addAll(orderedBySort.map { it.id })
                                    orderChanged = false
                                    reorderMode = true
                                }
                            }
                        )
                    }
                }
                if (reorderMode) {
                    Text(
                        text = "Drag the handle to reorder. TalkBack users can use Move up / Move down actions. Order saves automatically.",
                        modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 2.dp),
                        fontSize = 9.5.sp,
                        lineHeight = 13.5.sp,
                        color = Color(0x80F4F1EC)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(ReorderRowGap)) {
                        reorderIds.forEachIndexed { index, id ->
                            val exercise = exercises.firstOrNull { it.id == id } ?: return@forEachIndexed
                            key(exercise.id) {
                                ReorderExerciseRow(
                                    exercise = exercise,
                                    index = index,
                                    accent = accent,
                                    isDragging = draggingId == exercise.id,
                                    dragOffsetY = if (draggingId == exercise.id) dragOffsetY else 0f,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < reorderIds.lastIndex,
                                    onMoveUp = { moveByOne(exercise.id, -1) },
                                    onMoveDown = { moveByOne(exercise.id, 1) },
                                    onDragStart = {
                                        draggingId = exercise.id
                                        dragOffsetY = 0f
                                        orderChanged = false
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDrag = { dy, pointerY ->
                                        if (draggingId == exercise.id) {
                                            dragOffsetY += dy
                                            dragPointerY = pointerY
                                            val current = reorderIds.indexOf(exercise.id)
                                            if (current >= 0) {
                                                val steps = (dragOffsetY / stepPx).roundToInt()
                                                if (steps != 0) {
                                                    val target = (current + steps)
                                                        .coerceIn(0, reorderIds.lastIndex)
                                                    if (target != current) {
                                                        reorderIds.removeAt(current)
                                                        reorderIds.add(target, exercise.id)
                                                        dragOffsetY -= (target - current) * stepPx
                                                        orderChanged = true
                                                        haptic.performHapticFeedback(
                                                            HapticFeedbackType.TextHandleMove
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        if (draggingId == exercise.id) {
                                            draggingId = null
                                            dragOffsetY = 0f
                                            dragPointerY = 0f
                                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            persistOrder(reorderIds.toList())
                                        }
                                    },
                                    onDragCancel = {
                                        if (draggingId == exercise.id) {
                                            draggingId = null
                                            dragOffsetY = 0f
                                            dragPointerY = 0f
                                            orderChanged = false
                                            reorderIds.clear()
                                            reorderIds.addAll(orderedBySort.map { it.id })
                                        }
                                    }
                                )
                            }
                        }
                    }
                    ForgeGhostButton(
                        text = "Done reordering",
                        onClick = {
                            draggingId = null
                            dragOffsetY = 0f
                            reorderMode = false
                        },
                        modifier = Modifier.padding(top = 2.dp)
                    )
                } else {
                    if (exercises.isEmpty()) {
                        ForgeEmptyBox("No lifts yet · Add recommended")
                    } else {
                        exercises.forEachIndexed { index, exercise ->
                            ExerciseRow(
                                exercise = exercise,
                                family = family,
                                variant = index,
                                done = exercise.completedWeek == weekKey,
                                onToggle = { onToggle(exercise) },
                                onEdit = { onEdit(exercise) },
                                onDelete = { onDelete(exercise) }
                            )
                        }
                    }
                    ForgeAddRow(
                        label = if (exercises.isEmpty()) {
                            "Add recommended to ${phase.title}"
                        } else {
                            "Add exercise to ${phase.title}"
                        },
                        accent = accent,
                        onClick = onAdd
                    )
                }
            }
        }
    }
}

private val ReorderRowHeight = 54.dp
private val ReorderRowGap = 4.dp

@Composable
private fun ReorderExerciseRow(
    exercise: HealthExercise,
    index: Int,
    accent: Color,
    isDragging: Boolean,
    dragOffsetY: Float,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (dy: Float, pointerY: Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var handleY by remember { mutableFloatStateOf(0f) }
    val rowShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ReorderRowHeight)
            .zIndex(if (isDragging) 1f else 0f)
            .graphicsLayer { translationY = dragOffsetY }
            .clip(rowShape)
            .background(
                if (isDragging) Color(0xFF1B222B) else Color(0xB30B0E12)
            )
            .border(
                1.dp,
                if (isDragging) accent.copy(alpha = 0.75f) else Color(0x17FFFFFF),
                rowShape
            )
            .padding(start = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = (index + 1).toString().padStart(2, '0'),
            fontFamily = ForgeDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = if (isDragging) accent else Color(0x66F4F1EC),
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(
                text = exercise.name,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Forge.OnCard,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = volumePlain(exercise.sets, exercise.reps, exercise.tempo).ifBlank {
                    listOf(exercise.sets, exercise.reps).filter { it != "—" }.joinToString(" × ")
                }.ifBlank { "No volume set" },
                modifier = Modifier.padding(top = 1.dp),
                fontSize = 9.5.sp,
                color = Color(0x8CF4F1EC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(48.dp)
                .onGloballyPositioned { handleY = it.positionInRoot().y }
                .pointerInput(exercise.id) {
                    detectDragGestures(
                        onDragStart = { onDragStart() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.y, handleY + change.position.y)
                        },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragCancel() }
                    )
                }
                .semantics {
                    contentDescription = "Reorder ${exercise.name}"
                    customActions = listOf(
                        CustomAccessibilityAction("Move up") {
                            if (canMoveUp) {
                                onMoveUp()
                                true
                            } else {
                                false
                            }
                        },
                        CustomAccessibilityAction("Move down") {
                            if (canMoveDown) {
                                onMoveDown()
                                true
                            } else {
                                false
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isDragging) accent.copy(alpha = 0.22f) else Color(0x14FFFFFF))
                    .border(
                        1.dp,
                        if (isDragging) accent.copy(alpha = 0.7f) else Color(0x24FFFFFF),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ForgeIcons.Drag,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = if (isDragging) accent else Color(0xB8F4F1EC)
                )
            }
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: HealthExercise,
    family: ForgeFamily,
    variant: Int,
    done: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val glyph = remember(exercise.name) { exerciseGlyph(exercise.name) }
    val artKeys = remember(exercise.name, glyph) {
        exerciseArtKeys(exercise.name).ifEmpty {
            if (glyph == ForgeGlyph.RECOVERY) listOf("recovery") else emptyList()
        }
    }
    val meta = remember(exercise.sets, exercise.reps, exercise.tempo, family) {
        exerciseMeta(exercise.sets, exercise.reps, exercise.tempo, family.accent)
    }
    ForgeCardShell(
        family = family,
        variant = variant,
        done = done,
        kind = ForgeCardKind.EXERCISE
    ) {
        ForgePhotoThumb(
            artKeys = artKeys,
            glyph = glyph,
            accent = family.accent,
            dimmed = done
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f).padding(end = 2.dp)) {
            ForgeCardTitle(text = exercise.name, done = done)
            if (meta.text.isNotEmpty()) {
                Text(
                    text = meta,
                    modifier = Modifier.padding(top = 2.dp),
                    fontSize = 10.2.sp,
                    lineHeight = 14.5.sp,
                    color = Forge.OnCardMeta,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        ForgeCheck(
            checked = done,
            accent = family.accent,
            glow = family.glow,
            onToggle = onToggle,
            label = "Toggle ${exercise.name} done"
        )
        ForgeMoreButton(
            optionsLabel = "Exercise options",
            onEdit = onEdit,
            onDelete = onDelete
        )
    }
}

@Composable
private fun RecoveryCard(
    exercise: HealthExercise,
    variant: Int,
    done: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val glyph = remember(exercise.name) { exerciseGlyph(exercise.name) }
    val artKeys = remember(exercise.name) {
        exerciseArtKeys(exercise.name).ifEmpty { listOf("recovery") }
    }
    val metaText = remember(exercise.name, exercise.sets, exercise.reps, exercise.tempo) {
        val volume = volumePlain(exercise.sets, exercise.reps, exercise.tempo)
        if (exercise.name == RECOVERY_EXERCISE_NAME || volume.isBlank()) RECOVERY_META else volume
    }
    ForgeCardShell(
        family = ForgeFamily.TITANIUM,
        variant = variant,
        done = done,
        kind = ForgeCardKind.RECOVERY
    ) {
        ForgePhotoThumb(
            artKeys = artKeys,
            glyph = glyph,
            accent = Forge.Steel,
            dimmed = done
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f).padding(end = 2.dp)) {
            Text(
                text = "Recovery · Day 7 · not a phase".uppercase(),
                fontSize = 8.5.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Bold,
                color = Forge.Steel
            )
            Text(
                text = exercise.name,
                modifier = Modifier.padding(top = 3.dp),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 15.5.sp,
                color = Forge.OnCard,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    shadow = Shadow(Color(0xCC000000), Offset(0f, 2f), blurRadius = 7f)
                )
            )
            Text(
                text = metaText,
                modifier = Modifier.padding(top = 2.dp),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = Forge.OnCardMeta
            )
        }
        ForgeCheck(
            checked = done,
            accent = Forge.Steel,
            glow = ForgeFamily.TITANIUM.glow,
            onToggle = onToggle,
            label = "Toggle ${exercise.name} done"
        )
        ForgeMoreButton(
            optionsLabel = "Recovery options",
            onEdit = onEdit,
            onDelete = onDelete
        )
    }
}

@Composable
private fun ExerciseDialog(
    subtitle: String,
    existing: HealthExercise?,
    recommendations: List<RecommendedExercise>,
    existingNames: Set<String>,
    onQuickAdd: (RecommendedExercise) -> Unit,
    onDismiss: () -> Unit,
    onSave: (name: String, sets: String, reps: String, tempo: String) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var sets by remember(existing) {
        mutableStateOf(existing?.sets?.takeIf { it != "—" }.orEmpty())
    }
    var reps by remember(existing) {
        mutableStateOf(existing?.reps?.takeIf { it != "—" }.orEmpty())
    }
    var tempo by remember(existing) {
        mutableStateOf(existing?.tempo?.takeIf { it != "—" }.orEmpty())
    }
    val haptic = LocalHapticFeedback.current

    ForgeAlertDialog(
        title = if (existing == null) "Add exercise" else "Edit exercise",
        subtitle = subtitle,
        onDismiss = onDismiss,
        confirmButton = {
            ForgePrimaryButton(
                text = "Save",
                enabled = name.isNotBlank(),
                onClick = { onSave(name, sets, reps, tempo) }
            )
        },
        dismissButton = { ForgeGhostButton("Cancel", onClick = onDismiss) }
    ) {
        if (existing == null && recommendations.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Recommended · one tap to add",
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forge.Amber
                )
                recommendations.forEach { rec ->
                    val added = rec.name.trim().lowercase() in existingNames
                    val rowShape = RoundedCornerShape(10.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(if (added) Color(0x08FFFFFF) else Color(0x12FFFFFF))
                            .border(1.dp, if (added) Color(0x14FFFFFF) else Color(0x28FFFFFF), rowShape)
                            .clickable(enabled = !added, role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onQuickAdd(rec)
                            }
                            .padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (added) Color(0x14FFFFFF) else Color(0x29FFB547)
                                )
                                .border(
                                    1.dp,
                                    if (added) Color(0x24FFFFFF) else Color(0x66FFB547),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (added) ForgeIcons.Check else ForgeIcons.Plus,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (added) Forge.Muted else Forge.Amber
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = rec.name,
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (added) Forge.Dim else Forge.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = recommendedMeta(rec),
                                modifier = Modifier.padding(top = 1.dp),
                                fontSize = 9.sp,
                                lineHeight = 12.sp,
                                color = Forge.Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (added) "Added" else "Add",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = if (added) Forge.Dim else Forge.Amber
                        )
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp)
                        .height(1.dp)
                        .background(Color(0x17FFFFFF))
                )
                Text(
                    text = "Or add a custom lift",
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0x80F4F1EC)
                )
            }
        }
        ForgeTextField(
            value = name,
            onValueChange = { name = it },
            label = "Exercise name",
            placeholder = "Incline DB Press"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ForgeTextField(
                value = sets,
                onValueChange = { sets = it },
                label = "Sets",
                placeholder = "3–4",
                modifier = Modifier.weight(1f)
            )
            ForgeTextField(
                value = reps,
                onValueChange = { reps = it },
                label = "Reps",
                placeholder = "8–10",
                modifier = Modifier.weight(1f)
            )
        }
        ForgeTextField(
            value = tempo,
            onValueChange = { tempo = it },
            label = "Tempo / notes",
            placeholder = "3:1:2:1"
        )
    }
}

private fun recommendedMeta(rec: RecommendedExercise): String = buildString {
    if (rec.sets.isNotBlank() && rec.sets != "—") append(rec.sets)
    if (rec.reps.isNotBlank() && rec.reps != "—") {
        if (isNotEmpty()) append(" × ")
        append(rec.reps)
    }
    if (rec.tempo.isNotBlank() && rec.tempo != "—") {
        if (isNotEmpty()) append("  ·  ")
        append(rec.tempo)
    }
}

/* --------------------------------------------------------------------- diet */

@Composable
private fun DietTab(viewModel: HealthViewModel) {
    var editingMeal by remember { mutableStateOf<DietMeal?>(null) }
    var showMealDialog by remember { mutableStateOf(false) }
    var deletingMeal by remember { mutableStateOf<DietMeal?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }
    var plan by remember { mutableStateOf<PlanResult?>(null) }

    val target = viewModel.proteinTargetGrams
    val protein = viewModel.proteinToday
    val plannedCost = viewModel.plannedMonthlyCostPaise
    val budget = viewModel.foodBudgetPaise
    val today = LocalDate.now().toString()
    val meals = viewModel.meals.sortedBy { it.sortOrder }
    val mealsDone = meals.count { it.completedDate == today }
    var request by rememberSaveable(target, budget) {
        mutableStateOf("$target" + "g protein under " + formatMoney(budget))
    }
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item(key = "fuel-hero") {
            FuelHero(
                protein = protein,
                target = target,
                mealsDone = mealsDone,
                mealsTotal = meals.size
            )
        }
        item(key = "budget") {
            FuelBudgetCard(
                plannedCostPaise = plannedCost,
                budgetPaise = budget,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
        item(key = "meals-section") {
            ForgeSectionRow(
                title = "Today's meals",
                count = "$mealsDone of ${meals.size} ticked",
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (meals.isEmpty()) {
            item(key = "meals-empty") {
                ForgeEmptyBox("No meals yet. Add one or build a plan below.")
            }
        } else {
            itemsIndexed(items = meals, key = { _, meal -> "meal-${meal.id}" }) { _, meal ->
                MealRow(
                    meal = meal,
                    done = meal.completedDate == today,
                    onToggle = { viewModel.toggleMeal(meal) },
                    onEdit = {
                        editingMeal = meal
                        showMealDialog = true
                    },
                    onDelete = { deletingMeal = meal }
                )
            }
        }
        item(key = "meal-add") {
            ForgeAddRow(
                label = "Add meal",
                accent = Forge.Amber,
                onClick = {
                    editingMeal = null
                    showMealDialog = true
                }
            )
        }
        item(key = "builder") {
            DietBuilderCard(
                request = request,
                onRequestChange = { request = it },
                plan = plan,
                onBuild = {
                    val targets = parsePlanRequest(request, target, budget)
                    plan = buildDietPlan(targets.proteinGrams, targets.monthlyBudgetPaise)
                },
                onUseCurrentTargets = { plan = buildDietPlan(target, budget) },
                onApply = { result ->
                    viewModel.applyPlan(result)
                    plan = null
                },
                onDiscard = { plan = null },
                onRestore = { confirmRestore = true },
                modifier = Modifier.padding(top = 4.dp)
            )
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
        ForgeAlertDialog(
            title = "Delete meal?",
            onDismiss = { deletingMeal = null },
            confirmButton = {
                ForgeDangerButton(
                    text = "Delete",
                    onClick = {
                        viewModel.deleteMeal(meal.id)
                        deletingMeal = null
                    }
                )
            },
            dismissButton = { ForgeGhostButton("Cancel", onClick = { deletingMeal = null }) }
        ) {
            ForgeDialogMessage("‘${meal.name}’ will be removed from the daily checklist.")
        }
    }

    if (confirmRestore) {
        ForgeAlertDialog(
            title = "Restore the default diet?",
            onDismiss = { confirmRestore = false },
            confirmButton = {
                ForgePrimaryButton(
                    text = "Restore",
                    onClick = {
                        viewModel.restoreDefaultDiet()
                        confirmRestore = false
                    }
                )
            },
            dismissButton = { ForgeGhostButton("Cancel", onClick = { confirmRestore = false }) }
        ) {
            ForgeDialogMessage(
                "The five-meal 68g plan will replace the current checklist. Today's ticks will clear."
            )
        }
    }
}

@Composable
private fun FuelHero(protein: Int, target: Int, mealsDone: Int, mealsTotal: Int) {
    val shape = RoundedCornerShape(18.dp)
    val fraction = if (target <= 0) 0f else (protein.toFloat() / target).coerceIn(0f, 1f)
    val pct = if (target <= 0) 0 else ((protein * 100f) / target).roundToInt().coerceIn(0, 100)
    val remaining = (target - protein).coerceAtLeast(0)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .drawBehind {
                drawAngledGradient(
                    140f,
                    arrayOf(0f to Color(0xFF1B1410), 0.55f to Color(0xFF111013), 1f to Color(0xFF0A0A0C))
                )
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x5CE07A3F), 0.58f to Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width * 0.95f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x24FFAA46), 0.60f to Color.Transparent),
                        center = Offset(0f, size.height),
                        radius = size.width * 0.75f
                    )
                )
                clipRect(left = size.width * 0.42f, top = 0f, right = size.width, bottom = size.height) {
                    val spacing = 15.dp.toPx()
                    val maxRadius = kotlin.math.hypot(size.width.toDouble(), size.height.toDouble()).toFloat()
                    var radius = spacing
                    while (radius <= maxRadius) {
                        drawCircle(
                            color = Color(0x14FFC88C),
                            radius = radius,
                            center = Offset(size.width, 0f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        radius += spacing
                    }
                }
            }
            .border(1.dp, Color(0x17FFFFFF), shape)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForgeRing(
                    progress = fraction,
                    size = 92.dp,
                    startAngle = 120f,
                    accentStart = Color(0xFFFFC15A),
                    accentEnd = Color(0xFFF09A1E),
                    inner = Color(0xFF0E0D0F)
                ) {
                    Text(
                        text = "$pct%",
                        fontFamily = ForgeDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 26.sp,
                        color = Color(0xFFF6F2EA),
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "OF DAILY",
                        modifier = Modifier.padding(top = 3.dp),
                        fontSize = 6.5.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0x94F4F1EC)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Protein today".uppercase(),
                        fontSize = 8.5.sp,
                        letterSpacing = 1.7.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB86B)
                    )
                    Row(Modifier.padding(top = 3.dp)) {
                        Text(
                            text = "$protein",
                            modifier = Modifier.alignByBaseline(),
                            fontFamily = ForgeDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp,
                            lineHeight = 36.sp,
                            color = Color(0xFFF7F3EC)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "g",
                            modifier = Modifier.alignByBaseline(),
                            fontFamily = ForgeDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp,
                            lineHeight = 36.sp,
                            color = Forge.Amber
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "of $target g target",
                            modifier = Modifier.alignByBaseline().padding(bottom = 2.dp),
                            fontSize = 10.sp,
                            color = Color(0x9EF4F1EC)
                        )
                    }
                    Text(
                        text = "Tick each meal as you eat it. Resets every day.",
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = 10.sp,
                        lineHeight = 14.5.sp,
                        color = Color(0x94F4F1EC)
                    )
                    Row(
                        modifier = Modifier.padding(top = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ForgeChip("$mealsDone of $mealsTotal meals")
                        ForgeChip(
                            if (target > 0 && protein >= target) "Target hit" else "$remaining g to go"
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(Color(0x1AFFFFFF))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFD9821B), Color(0xFFFFC15A))
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun FuelBudgetCard(
    plannedCostPaise: Long,
    budgetPaise: Long,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val fraction = if (budgetPaise <= 0L) 0f
    else (plannedCostPaise.toFloat() / budgetPaise).coerceIn(0f, 1f)
    val over = budgetPaise > 0L && plannedCostPaise > budgetPaise
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .drawBehind {
                drawAngledGradient(140f, arrayOf(0f to Color(0xFF19130F), 1f to Color(0xFF0E0D0F)))
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(0f to Color(0x29FFA03C), 0.60f to Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width
                    )
                )
            }
            .border(1.dp, Color(0x16FFFFFF), shape)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Food budget".uppercase(),
                    fontSize = 8.5.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB86B)
                )
                Row(Modifier.padding(top = 3.dp)) {
                    Text(
                        text = formatMoney(plannedCostPaise),
                        modifier = Modifier.alignByBaseline(),
                        fontFamily = ForgeDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 23.sp,
                        letterSpacing = 0.3.sp,
                        color = Color(0xFFF7F3EC),
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "estimated / month",
                        modifier = Modifier.alignByBaseline(),
                        fontSize = 9.sp,
                        color = Color(0x8CF4F1EC)
                    )
                }
                Text(
                    text = "Budget ${formatMoney(budgetPaise)} · meal costs are estimates",
                    modifier = Modifier.padding(top = 3.dp),
                    fontSize = 9.5.sp,
                    color = Color(0x80F4F1EC)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0x1AFFFFFF))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    if (over) listOf(Color(0xFFC98A5E), Color(0xFFF0B58A))
                                    else listOf(Color(0xFFD9821B), Color(0xFFFFC15A))
                                )
                            )
                    )
                }
                if (over) {
                    Text(
                        text = "${formatMoney(plannedCostPaise - budgetPaise)} above the monthly food budget",
                        modifier = Modifier.padding(top = 6.dp),
                        fontSize = 9.5.sp,
                        color = Forge.Warning
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x1CFFB547))
                    .border(1.dp, Color(0x38FFB547), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ForgeIcons.Fork,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Forge.Amber
                )
            }
        }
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
    val look = remember(meal.name, meal.sortOrder) { mealLook(meal.name, meal.sortOrder) }
    ForgeCardShell(
        family = look.family,
        variant = look.variant,
        done = done,
        kind = ForgeCardKind.MEAL
    ) {
        ForgePhotoThumb(
            artKeys = listOf(look.artKey),
            glyph = look.glyph,
            accent = look.family.accent,
            dimmed = done
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f).padding(end = 4.dp)) {
            ForgeCardTitle(text = meal.name, done = done)
            Text(
                text = meal.items,
                modifier = Modifier.padding(top = 2.dp),
                fontSize = 10.2.sp,
                lineHeight = 14.5.sp,
                color = if (done) Forge.OnCardDone else Forge.OnCardMeta,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("${meal.proteinGrams} g")
                    }
                    append(" protein · ${formatMoney(meal.costPaise)} / day")
                },
                modifier = Modifier.padding(top = 3.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (done) Forge.OnCardSoft else look.family.accent,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
        ForgeCheck(
            checked = done,
            accent = look.family.accent,
            glow = look.family.glow,
            onToggle = onToggle,
            label = "Toggle ${meal.name} eaten"
        )
        ForgeMoreButton(
            optionsLabel = "Meal options",
            onEdit = onEdit,
            onDelete = onDelete
        )
    }
}

@Composable
private fun DietBuilderCard(
    request: String,
    onRequestChange: (String) -> Unit,
    plan: PlanResult?,
    onBuild: () -> Unit,
    onUseCurrentTargets: () -> Unit,
    onApply: (PlanResult) -> Unit,
    onDiscard: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0x0EFFFFFF), Color(0x05FFFFFF))))
            .border(1.dp, Color(0x16FFFFFF), shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0x21FFB547))
                    .border(1.dp, Color(0x40FFB547), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ForgeIcons.Sparkle,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = Forge.Amber
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Local plan builder".uppercase(),
                    fontFamily = ForgeDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFFF5F1EA)
                )
                Text(
                    text = "Runs on this phone from a fixed food catalogue",
                    modifier = Modifier.padding(top = 2.dp),
                    fontSize = 9.5.sp,
                    color = Color(0x85F4F1EC)
                )
            }
        }
        Text(
            text = "Set a protein target and a monthly food budget. The builder picks the closest combination of five meals without using a network or a cloud model.",
            fontSize = 10.sp,
            lineHeight = 15.sp,
            color = Color(0x9EF4F1EC)
        )
        ForgeTextField(
            value = request,
            onValueChange = onRequestChange,
            label = "What do you want?",
            placeholder = "70g protein under ₹5,000",
            supportingText = "Protein in grams and a monthly rupee limit."
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ForgePrimaryButton(text = "Build plan", onClick = onBuild)
            ForgeGhostButton(text = "Use current targets", onClick = onUseCurrentTargets)
        }
        plan?.let { result ->
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x17FFFFFF)))
            Text(
                text = "${result.totalProtein} g protein · ${formatMoney(result.monthlyCostPaise)} / month estimated",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Forge.Text,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            if (!result.withinBudget) {
                Text(
                    text = "Closest match — this is above the requested monthly budget.",
                    fontSize = 9.5.sp,
                    color = Forge.Warning
                )
            }
            result.meals.forEach { meal ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${meal.proteinGrams}g",
                        modifier = Modifier.width(30.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Forge.Amber,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = meal.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Forge.Text
                        )
                        Text(
                            text = meal.items,
                            fontSize = 9.5.sp,
                            lineHeight = 13.5.sp,
                            color = Forge.Muted
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ForgePrimaryButton(
                    text = "Apply to checklist",
                    onClick = { onApply(result) }
                )
                ForgeGhostButton(text = "Discard", onClick = onDiscard)
            }
        }
        ForgeLinkButton(text = "Restore default 68g plan", onClick = onRestore)
        Text(
            text = "Protein values and costs are estimates for planning, not medical or financial advice. Prices vary by brand and city.",
            fontSize = 9.sp,
            lineHeight = 13.5.sp,
            color = Color(0x6BF4F1EC)
        )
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
    var protein by remember(existing) {
        mutableStateOf(existing?.proteinGrams?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var rupees by remember(existing) {
        mutableStateOf(
            existing?.costPaise?.takeIf { it > 0 }?.let { (it / 100).toString() }.orEmpty()
        )
    }

    ForgeAlertDialog(
        title = if (existing == null) "Add meal" else "Edit meal",
        subtitle = "Fuel · today's meals",
        onDismiss = onDismiss,
        confirmButton = {
            ForgePrimaryButton(
                text = "Save",
                enabled = name.isNotBlank() && items.isNotBlank(),
                onClick = {
                    onSave(
                        name,
                        items,
                        protein.toIntOrNull() ?: 0,
                        (rupees.toLongOrNull() ?: 0L) * 100L
                    )
                }
            )
        },
        dismissButton = { ForgeGhostButton("Cancel", onClick = onDismiss) }
    ) {
        ForgeTextField(
            value = name,
            onValueChange = { name = it },
            label = "Meal",
            placeholder = "Breakfast"
        )
        ForgeTextField(
            value = items,
            onValueChange = { items = it },
            label = "Food items and portions",
            placeholder = "2 eggs + 60g oats + 1 banana",
            singleLine = false,
            minLines = 2,
            maxLines = 4
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ForgeTextField(
                value = protein,
                onValueChange = { protein = it.filter(Char::isDigit).take(3) },
                label = "Protein (g)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            ForgeTextField(
                value = rupees,
                onValueChange = { rupees = it.filter(Char::isDigit).take(5) },
                label = "Cost (₹ / day)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
    }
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

    ForgeAlertDialog(
        title = "Daily targets",
        subtitle = "Fuel · protein & budget",
        onDismiss = onDismiss,
        confirmButton = {
            ForgePrimaryButton(
                text = "Save",
                enabled = (protein.toIntOrNull() ?: 0) in 30..150,
                onClick = {
                    onSave(
                        protein.toIntOrNull() ?: proteinTarget,
                        (budget.toLongOrNull() ?: 0L) * 100L
                    )
                }
            )
        },
        dismissButton = { ForgeGhostButton("Cancel", onClick = onDismiss) }
    ) {
        ForgeTextField(
            value = protein,
            onValueChange = { protein = it.filter(Char::isDigit).take(3) },
            label = "Protein target (g)",
            supportingText = "The daily protein the plan should aim for.",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        ForgeTextField(
            value = budget,
            onValueChange = { budget = it.filter(Char::isDigit).take(6) },
            label = "Monthly food budget (₹)",
            supportingText = "Meal costs are estimates, not live prices.",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

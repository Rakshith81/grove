package com.rakshith.mypersonalos.ui.gym

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakshith.mypersonalos.ui.health.Forge
import com.rakshith.mypersonalos.ui.health.ForgeDisplay
import com.rakshith.mypersonalos.ui.health.ForgeGhostButton
import com.rakshith.mypersonalos.ui.health.ForgePrimaryButton
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.roomPalette
import kotlin.math.roundToInt

/* ------------------------------------------------------------ shared bits */

/** Small 3 / 4 / 5 / 6 weekly-target selector used by Tasks and Forge. */
@Composable
internal fun GymTargetPicker(
    selected: Int,
    onSelect: (Int) -> Unit,
    accent: Color,
    onAccent: Color,
    idleBackground: Color,
    idleText: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "Weekly target",
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        GYM_TARGET_OPTIONS.forEach { option ->
            val active = option == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (active) accent else idleBackground)
                    .clickable(role = Role.Button) { onSelect(option) }
                    .semantics {
                        contentDescription = "Set weekly gym target to $option days"
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (active) onAccent else idleText
                )
            }
        }
    }
}

private fun completedCount(stats: GymStats): Int = stats.weekDays.count { it.state == GymDayState.DONE }

/* --------------------------------------------------------------- light UI */

/**
 * “GYM · THIS WEEK” hero for the Tasks (light) tab. Reads the shared gym
 * stats and writes today's session through the same ViewModel as Forge.
 */
@Composable
fun GymTasksCard(
    stats: GymStats,
    onToggleToday: () -> Unit,
    onSelectTarget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val library = roomPalette(Room.LIBRARY)
    val accent = library.accent
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onMuted = MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(22.dp)
    val pct = (stats.progress * 100f).roundToInt()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.20f))
    ) {
        Column(Modifier.fillMaxWidth()) {
            // Header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.07f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "GYM · THIS WEEK",
                    modifier = Modifier.weight(1f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = accent,
                    maxLines = 1
                )
                GymStreakPill(stats = stats, accent = accent, soft = accent.copy(alpha = 0.09f))
            }

            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${stats.sessionsThisWeek}",
                                fontFamily = ForgeDisplay,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = onSurface
                            )
                            Text(
                                text = " / ${stats.target} sessions",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = onMuted,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Text(
                            text = gymNudge(stats),
                            fontSize = 11.sp,
                            lineHeight = 14.5.sp,
                            color = onMuted
                        )
                    }
                    GymProgressRing(
                        progress = stats.progress,
                        pct = pct,
                        accent = accent,
                        track = accent.copy(alpha = 0.12f),
                        textColor = onSurface,
                        captionColor = onMuted
                    )
                }

                GymDayStripLight(stats = stats, accent = accent, onToggleToday = onToggleToday)

                // 12-week mini history + best
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${stats.history.size} weeks",
                        fontSize = 9.sp,
                        color = onMuted
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stats.history.forEach { bar ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (bar.metTarget) accent
                                        else accent.copy(alpha = if (bar.isCurrent) 0.28f else 0.14f)
                                    )
                            )
                        }
                    }
                    Text(
                        text = "Best ${stats.bestStreak} wks",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = onMuted,
                        maxLines = 1
                    )
                }

                GymTargetPicker(
                    selected = stats.target,
                    onSelect = onSelectTarget,
                    accent = accent,
                    onAccent = library.onAccent,
                    idleBackground = accent.copy(alpha = 0.08f),
                    idleText = onMuted,
                    labelColor = onMuted
                )
            }
        }
    }
}

@Composable
private fun GymStreakPill(stats: GymStats, accent: Color, soft: Color) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(soft)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Default.LocalFireDepartment,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = if (stats.currentStreak > 0) "${stats.currentStreak}-week streak" else "Start a streak",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun GymProgressRing(
    progress: Float,
    pct: Int,
    accent: Color,
    track: Color,
    textColor: Color,
    captionColor: Color,
    size: androidx.compose.ui.unit.Dp = 64.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .semantics { contentDescription = "$pct percent of weekly gym target" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 5.5.dp.toPx()
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (progress > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$pct%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = "of target",
                fontSize = 7.5.sp,
                color = captionColor
            )
        }
    }
}

@Composable
private fun GymDayStripLight(stats: GymStats, accent: Color, onToggleToday: () -> Unit) {
    val onMuted = MaterialTheme.colorScheme.onSurfaceVariant
    val onAccent = roomPalette(Room.LIBRARY).onAccent
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        stats.weekDays.forEach { day ->
            val isToday = day.date == stats.today
            val done = day.state == GymDayState.DONE
            val circleModifier = Modifier
                .size(27.dp)
                .clip(CircleShape)
                .background(
                    when (day.state) {
                        GymDayState.DONE -> accent
                        GymDayState.TODAY -> accent.copy(alpha = 0.06f)
                        GymDayState.REST -> accent.copy(alpha = 0.09f)
                    }
                )
                .then(
                    if (isToday && !done) {
                        Modifier.border(1.2.dp, accent, CircleShape)
                    } else Modifier
                )
                .then(
                    if (isToday) {
                        Modifier
                            .clickable(role = Role.Button, onClick = onToggleToday)
                            .semantics {
                                contentDescription = if (done) {
                                    "Undo today's gym session"
                                } else {
                                    "Log gym session for today"
                                }
                            }
                    } else Modifier
                )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(circleModifier, contentAlignment = Alignment.Center) {
                    when {
                        done -> Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = onAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        day.state == GymDayState.TODAY -> Text(
                            text = day.letter,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        else -> Text(
                            text = "–",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = onMuted.copy(alpha = 0.65f)
                        )
                    }
                }
                Text(
                    text = when {
                        done && isToday -> "today"
                        done -> "done"
                        day.state == GymDayState.TODAY -> "today"
                        else -> "rest"
                    },
                    fontSize = 7.5.sp,
                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isToday) accent else onMuted
                )
            }
        }
    }
}

/**
 * "Gym — Push day" task-style row at the top of today's Tasks list. It is a
 * view onto the shared gym record, not a separate task row in the database.
 */
@Composable
fun GymTaskRow(
    stats: GymStats,
    dayTitle: String,
    focus: String,
    onToggleToday: () -> Unit,
    onStartWorkout: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val library = roomPalette(Room.LIBRARY)
    val accent = library.accent
    val done = stats.hasSessionToday
    val shape = RoundedCornerShape(18.dp)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (done) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f) else accent.copy(alpha = 0.30f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Custom round tick, matching the Tasks gym mockup.
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (done) accent else Color.Transparent)
                    .border(
                        width = 1.8.dp,
                        color = if (done) accent else accent.copy(alpha = 0.55f),
                        shape = CircleShape
                    )
                    .clickable(role = Role.Checkbox, onClick = onToggleToday)
                    .semantics {
                        contentDescription = if (done) "Undo today's gym session" else "Mark today's gym session done"
                    },
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = library.onAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Gym — $dayTitle",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Weekly goal · ${stats.sessionsThisWeek}/${stats.target} · Mon / Wed / Fri / Sat",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.10f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FORGE",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = accent
                        )
                    }
                    Text(
                        text = focus,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onStartWorkout != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent)
                        .clickable(role = Role.Button, onClick = onStartWorkout)
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Start workout",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = library.onAccent,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/* ---------------------------------------------------------------- dark UI */

/** Forge-styled “Gym week” card with 7-day dots and target selector. */
@Composable
fun ForgeGymWeekCard(
    stats: GymStats,
    onSelectTarget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF17191D), Color(0xFF101216))
                )
            )
            .border(1.dp, Forge.CardBorder, shape)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(
                text = "GYM WEEK",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.3.sp,
                color = Forge.Amber
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${stats.sessionsThisWeek}",
                    fontFamily = ForgeDisplay,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forge.Title
                )
                Text(
                    text = " / ${stats.target} sessions",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Forge.Muted,
                    modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    val pct = (stats.progress * 100f).roundToInt()
                    Text(
                        text = "$pct%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (stats.weekMet) Forge.Amber else Forge.OnCardMeta
                    )
                    Text(
                        text = "of target",
                        fontSize = 8.sp,
                        color = Forge.Dim
                    )
                }
            }

            // Seven day dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                stats.weekDays.forEach { day ->
                    val done = day.state == GymDayState.DONE
                    val isToday = day.date == stats.today
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(27.dp)
                                .clip(CircleShape)
                                .background(
                                    when (day.state) {
                                        GymDayState.DONE -> Forge.Amber
                                        GymDayState.TODAY -> Color(0x1AFFB547)
                                        GymDayState.REST -> Color(0x14FFFFFF)
                                    }
                                )
                                .then(
                                    if (isToday) Modifier.border(1.4.dp, Forge.Amber, CircleShape)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                done -> Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Gym day done",
                                    tint = Forge.AmberInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                day.state == GymDayState.TODAY -> Text(
                                    text = day.letter,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Forge.Amber
                                )
                                else -> Text(
                                    text = "–",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Forge.OnCardPlaceholder
                                )
                            }
                        }
                        Text(
                            text = day.letter,
                            fontSize = 8.5.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (isToday) Forge.Amber else Forge.Dim
                        )
                    }
                }
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0x1FFFFFFF))
            ) {
                if (stats.progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(stats.progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Forge.AmberSoft, Forge.AmberHot)))
                    )
                }
            }

            Text(
                text = gymNudge(stats),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = Forge.OnCardMeta
            )

            GymTargetPicker(
                selected = stats.target,
                onSelect = onSelectTarget,
                accent = Forge.Amber,
                onAccent = Forge.AmberInk,
                idleBackground = Color(0x14FFFFFF),
                idleText = Forge.OnCardMeta,
                labelColor = Forge.Dim
            )
        }
    }
}

/** Forge-styled streak card with the last six weekly bars and best run. */
@Composable
fun ForgeGymStreakCard(stats: GymStats, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF181614), Color(0xFF0F1012))
                )
            )
            .border(1.dp, Forge.CardBorder, shape)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = Forge.Amber,
                    modifier = Modifier.size(24.dp)
                )
                Column(
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (stats.currentStreak > 0) "${stats.currentStreak}-week streak" else "No streak yet",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forge.Title
                    )
                    Text(
                        text = "Weeks in a row hitting ${stats.target}+ gym days",
                        fontSize = 9.5.sp,
                        color = Forge.Muted
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Best", fontSize = 8.5.sp, color = Forge.Dim)
                    Text(
                        text = "${stats.bestStreak} wks",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forge.Gold
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stats.history.takeLast(6).forEach { bar ->
                    val fraction = (bar.sessions.toFloat() / stats.target).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x16FFFFFF))
                    ) {
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction.coerceAtLeast(0.16f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (bar.metTarget) Forge.Amber
                                        else Forge.Amber.copy(alpha = 0.35f)
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Forge-styled today's session card with the shared mark-done action. */
@Composable
fun ForgeTodaySessionCard(
    stats: GymStats,
    dayTitle: String,
    focus: String,
    exerciseCount: Int,
    onToggleToday: () -> Unit,
    onOpenPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val done = stats.hasSessionToday
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF16191D), Color(0xFF0E1013))
                )
            )
            .border(1.dp, Forge.CardBorder, shape)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = "TODAY · ${dayTitle.uppercase()}",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = Forge.Amber
            )
            Text(
                text = focus,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Forge.OnCard,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    exerciseCount > 0 -> "$exerciseCount ${if (exerciseCount == 1) "exercise" else "exercises"} planned"
                    stats.todayPlanIndex == 7 -> "Recovery day · no lifts planned"
                    else -> "No exercises planned yet"
                },
                fontSize = 10.5.sp,
                color = Forge.OnCardMeta
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (done) {
                    ForgeGhostButton(
                        text = "Session done ✓",
                        onClick = onToggleToday,
                        modifier = Modifier.weight(1.3f)
                    )
                } else {
                    ForgePrimaryButton(
                        text = "Mark session done",
                        onClick = onToggleToday,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                ForgeGhostButton(
                    text = "Open plan",
                    onClick = onOpenPlan,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

/* ---------------------------------------------------------------- home UI */

/** Compact shared gym summary card for the Home dashboard. */
@Composable
fun HomeGymCard(
    stats: GymStats,
    onOpenForge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val library = roomPalette(Room.LIBRARY)
    val accent = library.accent
    val shape = RoundedCornerShape(20.dp)
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onMuted = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, library.line.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 142.dp)
        ) {
            // Dark summary tile
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3B241B), Color(0xFF1D1512))
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "GYM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = Color(0xFFF0BE86)
                    )
                    Text(
                        text = "${stats.sessionsThisWeek}/${stats.target}",
                        fontFamily = ForgeDisplay,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBF4EA)
                    )
                    Text(
                        text = "this week",
                        fontSize = 9.sp,
                        color = Color(0xFFCDB9A8)
                    )
                }
            }

            // Light side
            Column(
                modifier = Modifier.weight(1f).padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Gym this week",
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurface,
                        maxLines = 1
                    )
                    GymStreakPill(stats = stats, accent = accent, soft = library.soft)
                }
                HomeGymDots(stats = stats, accent = accent)
                Text(
                    text = gymNudge(stats),
                    fontSize = 10.sp,
                    lineHeight = 13.5.sp,
                    color = onMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent)
                            .clickable(role = Role.Button, onClick = onOpenForge)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Open gym tracker",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = library.onAccent,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "Forge →",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onOpenForge)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeGymDots(stats: GymStats, accent: Color) {
    val onMuted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        stats.weekDays.forEach { day ->
            val done = day.state == GymDayState.DONE
            val isToday = day.state == GymDayState.TODAY && !done
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            done -> accent
                            isToday -> accent.copy(alpha = 0.06f)
                            else -> accent.copy(alpha = 0.13f)
                        }
                    )
                    .then(
                        if (isToday) Modifier.border(1.dp, accent, CircleShape) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    done -> Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Gym day done",
                        tint = roomPalette(Room.LIBRARY).onAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    day.state == GymDayState.TODAY -> Text(
                        text = day.letter,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    else -> Text(
                        text = "–",
                        fontSize = 9.sp,
                        color = onMuted.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

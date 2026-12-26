package com.rakshith.mypersonalos.ui.gym

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.rakshith.mypersonalos.ui.health.ForgeIcons
import com.rakshith.mypersonalos.ui.health.ForgePrimaryButton
import kotlin.math.roundToInt

/* ------------------------------------------------------------ shared bits */

/** Small 3 / 4 / 5 / 6 weekly-target selector used by the Forge gym tracker. */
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

/** Compact Forge entry row that opens the dedicated gym tracker page. */
@Composable
fun ForgeGymEntryRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF1A1612), Color(0xFF111317))
                )
            )
            .border(1.dp, Color(0x33FFB547), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0x24FFB547))
                .border(1.dp, Color(0x4DFFB547), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ForgeIcons.Flame,
                contentDescription = null,
                tint = Forge.Amber,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f).padding(start = 10.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "Gym tracker",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Forge.Title,
                maxLines = 1
            )
            Text(
                text = "Weekly streak, target & today's session",
                fontSize = 10.sp,
                color = Forge.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = ForgeIcons.Back,
            contentDescription = null,
            tint = Forge.Amber,
            modifier = Modifier
                .padding(start = 8.dp)
                .size(16.dp)
                .rotate(180f)
        )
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

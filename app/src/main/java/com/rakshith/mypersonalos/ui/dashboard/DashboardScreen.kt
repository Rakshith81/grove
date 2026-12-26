package com.rakshith.mypersonalos.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.common.MiniBarChart
import com.rakshith.mypersonalos.ui.common.ProgressRing
import com.rakshith.mypersonalos.ui.common.formatMoney
import com.rakshith.mypersonalos.ui.common.formatSignedMoney
import com.rakshith.mypersonalos.ui.common.greetingForHour
import com.rakshith.mypersonalos.ui.common.humanDate
import com.rakshith.mypersonalos.ui.common.safePercent
import com.rakshith.mypersonalos.ui.common.todayLong
import com.rakshith.mypersonalos.ui.gym.GymStats
import com.rakshith.mypersonalos.ui.gym.HomeGymCard
import com.rakshith.mypersonalos.ui.money.DailySpend
import com.rakshith.mypersonalos.ui.money.Transaction
import com.rakshith.mypersonalos.ui.tasks.Priority
import com.rakshith.mypersonalos.ui.tasks.Task
import com.rakshith.mypersonalos.ui.theme.GlyphTone
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomEmptyState
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomMiniArt
import com.rakshith.mypersonalos.ui.theme.RoomSectionHeader
import com.rakshith.mypersonalos.ui.theme.categoryGlyph
import com.rakshith.mypersonalos.ui.theme.eyebrow
import com.rakshith.mypersonalos.ui.theme.expenseColor
import com.rakshith.mypersonalos.ui.theme.glyphToneColor
import com.rakshith.mypersonalos.ui.theme.heroBrush
import com.rakshith.mypersonalos.ui.theme.heroLineColor
import com.rakshith.mypersonalos.ui.theme.heroMutedColor
import com.rakshith.mypersonalos.ui.theme.heroTextColor
import com.rakshith.mypersonalos.ui.theme.incomeColor
import com.rakshith.mypersonalos.ui.theme.investmentColor
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.warningColor
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HabitSummary(val title: String, val done: Boolean)

@Composable
fun DashboardScreen(
    displayName: String,
    todayTasks: List<Task>,
    habits: List<HabitSummary>,
    transactions: List<Transaction>,
    weeklyExpenses: List<DailySpend>,
    monthIncomePaise: Long,
    monthExpensePaise: Long,
    monthBudgetPaise: Long,
    monthInvestedPaise: Long,
    balanceHidden: Boolean,
    onToggleBalance: () -> Unit,
    onToggleTask: (Task) -> Unit,
    onNavigateToMoney: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToArena: () -> Unit,
    onNavigateToReadListen: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onAddTask: () -> Unit,
    briefStoryTitle: String? = null,
    briefPodcastTitle: String? = null,
    onNavigateToHabits: () -> Unit = onNavigateToTasks,
    gymStats: GymStats? = null
) {
    val done = todayTasks.count { it.isCompleted }
    val total = todayTasks.size
    val net = monthIncomePaise - monthExpensePaise
    val weeksTotal = weeklyExpenses.sumOf { it.amountPaise }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            DashboardHeader(
                displayName = displayName,
                onOpenSettings = onNavigateToSettings
            )
        }

        if (gymStats != null) {
            item(key = "gym-summary") {
                HomeGymCard(
                    stats = gymStats,
                    onOpenForge = onNavigateToFitness
                )
            }
        }

        item {
            ReadListenCard(
                storyTitle = briefStoryTitle,
                podcastTitle = briefPodcastTitle,
                onClick = onNavigateToReadListen
            )
        }

        item {
            BalanceHero(
                netPaise = net,
                incomePaise = monthIncomePaise,
                expensePaise = monthExpensePaise,
                budgetPaise = monthBudgetPaise,
                investedPaise = monthInvestedPaise,
                hidden = balanceHidden,
                onToggleHidden = onToggleBalance,
                onOpenMoney = onNavigateToMoney
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickAddChip(
                    icon = Icons.Default.ArrowUpward,
                    label = "Expense",
                    tint = expenseColor(),
                    onClick = onAddExpense,
                    modifier = Modifier.weight(1f)
                )
                QuickAddChip(
                    icon = Icons.Default.ArrowDownward,
                    label = "Income",
                    tint = incomeColor(),
                    onClick = onAddIncome,
                    modifier = Modifier.weight(1f)
                )
                QuickAddChip(
                    icon = Icons.Default.Add,
                    label = "Task",
                    tint = roomPalette(Room.LIBRARY).accent,
                    onClick = onAddTask,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RoomSectionHeader(title = "Your spaces", room = Room.HALLWAY)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpaceTile(
                        room = Room.LIBRARY,
                        label = "Tasks",
                        onClick = onNavigateToTasks,
                        modifier = Modifier.weight(1f)
                    )
                    SpaceTile(
                        room = Room.STUDIO,
                        label = "Fitness",
                        onClick = onNavigateToFitness,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpaceTile(
                        room = Room.ARENA,
                        label = "Arena",
                        onClick = onNavigateToArena,
                        modifier = Modifier.weight(1f)
                    )
                    SpaceTile(
                        room = Room.WORKSHOP,
                        label = "Settings",
                        onClick = onNavigateToSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            val library = roomPalette(Room.LIBRARY)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, library.accent.copy(alpha = 0.16f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoomGlyphBadge(RoomGlyphs.task, size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (total == 0) "Today's plan" else if (done == total) "Day complete" else "Today's plan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (total == 0) "No tasks scheduled" else "$done of $total complete",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ProgressRing(
                            progress = if (total == 0) 0f else done.toFloat() / total,
                            size = 46.dp,
                            strokeWidth = 5.dp,
                            color = if (total > 0 && done == total) library.altAccent else library.accent
                        ) {
                            Text(
                                if (total == 0) "—" else "$done/$total",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (todayTasks.isEmpty()) {
                        RoomEmptyState(
                            artRes = R.drawable.empty_tasks,
                            title = "Plan one small thing",
                            message = "A single clear task is enough to start the day.",
                            actionLabel = "Add a task",
                            onAction = onAddTask
                        )
                    } else {
                        todayTasks.take(4).forEach { task ->
                            DashboardTaskRow(task = task, onToggle = { onToggleTask(task) })
                        }
                        TextButton(
                            onClick = onNavigateToTasks,
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = library.accent)
                        ) {
                            Text(if (total > 4) "See all $total tasks" else "Open tasks")
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (habits.isNotEmpty()) {
            item {
                val library = roomPalette(Room.LIBRARY)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, library.accent.copy(alpha = 0.16f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoomGlyphBadge(RoomGlyphs.habit, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Habits today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(
                                "${habits.count { it.done }} of ${habits.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = library.altAccent
                            )
                        }
                        habits.take(4).forEach { habit ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Box(
                                    Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(if (habit.done) library.altAccent else MaterialTheme.colorScheme.surfaceVariant)
                                )
                                Text(
                                    habit.title,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (habit.done) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (habit.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (habit.done) {
                                    Text("Done", style = MaterialTheme.typography.labelSmall, color = library.altAccent)
                                }
                            }
                        }
                        TextButton(
                            onClick = onNavigateToHabits,
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = library.accent)
                        ) {
                            Text("Open habits")
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            val money = roomPalette(Room.MONEY)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, money.accent.copy(alpha = 0.14f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("This week", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${formatMoney(weeksTotal)} spent in the last 7 days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = MaterialTheme.shapes.medium, color = money.soft) {
                            Icon(
                                Icons.Default.Insights,
                                contentDescription = null,
                                tint = money.accent,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                    }
                    MiniBarChart(
                        values = weeklyExpenses.map { it.amountPaise },
                        labels = weeklyExpenses.map {
                            it.date.format(DateTimeFormatter.ofPattern("EE", Locale.getDefault())).take(2)
                        },
                        tint = money.accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            RoomSectionHeader(
                title = "Recent activity",
                room = Room.MONEY,
                actionLabel = if (transactions.isNotEmpty()) "See all" else null,
                onAction = onNavigateToMoney
            )
        }
        if (transactions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = "Your money story starts here",
                        message = "Add income and expenses manually. Nothing leaves this phone.",
                        actionLabel = "Add expense",
                        onAction = onAddExpense
                    )
                }
            }
        } else {
            items(transactions.take(3), key = { "home-tx-${it.id}" }) { entry ->
                RecentTransactionRow(entry, onClick = onNavigateToMoney)
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(5.dp))
                Text(
                    "Private and local · no account needed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    displayName: String,
    onOpenSettings: () -> Unit
) {
    val hour = LocalTime.now().hour
    val hallway = roomPalette(Room.HALLWAY)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                painter = painterResource(R.drawable.ic_aranya_sunrise),
                contentDescription = null,
                modifier = Modifier.size(34.dp)
            )
            Text(
                "Aranya",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onOpenSettings) {
                Surface(shape = CircleShape, color = hallway.soft) {
                    Text(
                        displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hallway.accent
                    )
                }
            }
        }
        Column {
            Text(
                "${greetingForHour(hour)},",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                displayName.removeSuffix(".").ifBlank { "there" },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                todayLong(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BalanceHero(
    netPaise: Long,
    incomePaise: Long,
    expensePaise: Long,
    budgetPaise: Long,
    investedPaise: Long,
    hidden: Boolean,
    onToggleHidden: () -> Unit,
    onOpenMoney: () -> Unit
) {
    val heroInk = heroTextColor()
    val heroMuted = heroMutedColor()
    val heroLine = heroLineColor()
    val money = roomPalette(Room.MONEY)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        border = BorderStroke(1.dp, heroLine)
    ) {
        Column(
            Modifier.background(heroBrush()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "NET BALANCE · THIS MONTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = heroMuted
                    )
                    Text(
                        "Money at a glance",
                        style = MaterialTheme.typography.titleMedium,
                        color = heroInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Image(
                    painter = painterResource(R.drawable.mini_money),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.width(76.dp).height(54.dp)
                )
                IconButton(onClick = onToggleHidden) {
                    Icon(
                        if (hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (hidden) "Show balances" else "Hide balances",
                        tint = heroMuted
                    )
                }
            }
            Text(
                if (hidden) "₹ ••••••" else formatMoney(netPaise),
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                color = heroInk,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                HeroValue(
                    label = "Income",
                    value = if (hidden) "••••" else formatMoney(incomePaise),
                    icon = Icons.Default.TrendingUp,
                    tint = incomeColor()
                )
                HeroValue(
                    label = "Expenses",
                    value = if (hidden) "••••" else formatMoney(expensePaise),
                    icon = Icons.Default.TrendingDown,
                    tint = expenseColor()
                )
                HeroValue(
                    label = "Invested",
                    value = if (hidden) "••••" else formatMoney(investedPaise),
                    icon = Icons.Default.AccountBalanceWallet,
                    tint = investmentColor()
                )
            }
            if (budgetPaise > 0L) {
                val progress = safePercent(expensePaise, budgetPaise)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            if (hidden) "Budget ••••" else "${formatMoney(budgetPaise - expensePaise)} budget left",
                            style = MaterialTheme.typography.labelSmall,
                            color = heroMuted
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = heroInk
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = if (progress >= 0.85f) warningColor() else money.accent,
                        trackColor = heroInk.copy(alpha = 0.12f)
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "No budget set for this month",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = heroMuted
                    )
                    TextButton(
                        onClick = onOpenMoney,
                        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = heroInk)
                    ) {
                        Text("Open money", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroValue(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color
) {
    val heroInk = heroTextColor()
    val heroMuted = heroMutedColor()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = heroMuted)
            Text(
                value,
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                color = heroInk,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ReadListenCard(
    storyTitle: String?,
    podcastTitle: String?,
    onClick: () -> Unit
) {
    val nook = roomPalette(Room.NOOK)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = nook.soft,
        border = BorderStroke(1.dp, nook.accent.copy(alpha = 0.22f))
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoomGlyphBadge(RoomGlyphs.books, size = 36.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        "READ & LISTEN · TODAY'S BRIEF",
                        style = MaterialTheme.typography.labelSmall,
                        color = nook.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Today's brief",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = nook.accent)
            }
            Text(
                storyTitle ?: "Open your calm daily edition of English news and podcasts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (storyTitle != null) FontWeight.Medium else FontWeight.Normal
            )
            if (podcastTitle != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Headphones,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = nook.accent
                    )
                    Text(
                        podcastTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SpaceTile(
    room: Room,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = roomPalette(room)
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoomMiniArt(
                room = room,
                modifier = Modifier.fillMaxWidth().height(78.dp),
                corner = 14.dp
            )
            Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    room.eyebrow,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardTaskRow(task: Task, onToggle: () -> Unit) {
    val library = roomPalette(Room.LIBRARY)
    val priorityTint = when (task.priority) {
        Priority.HIGH -> glyphToneColor(GlyphTone.CLAY)
        Priority.MEDIUM -> glyphToneColor(GlyphTone.BRASS)
        Priority.LOW -> glyphToneColor(GlyphTone.BLUE)
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(priorityTint.copy(alpha = if (task.isCompleted) 0.32f else 0.9f))
        )
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = library.accent)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                task.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(priorityTint))
                Text(
                    task.scheduledMinute?.let { String.format(Locale.getDefault(), "%02d:%02d", it / 60, it % 60) } ?: "Any time",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (task.description.isNotBlank()) {
                    Text(
                        "· ${task.description}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionRow(entry: Transaction, onClick: () -> Unit) {
    val glyph = categoryGlyph(entry.category)
    val tint = if (entry.isIncome) incomeColor() else expenseColor()
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomGlyphBadge(glyph, size = 38.dp)
            Column(Modifier.weight(1f)) {
                Text(entry.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${entry.category} · ${humanDate(entry.dateMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                formatSignedMoney(entry.amountPaise, entry.isIncome),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tint
            )
        }
    }
}

package com.rakshith.mypersonalos.ui.dashboard

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.ui.common.EmptyState
import com.rakshith.mypersonalos.ui.common.MiniBarChart
import com.rakshith.mypersonalos.ui.common.ProgressRing
import com.rakshith.mypersonalos.ui.common.SectionHeader
import com.rakshith.mypersonalos.ui.common.categoryVisual
import com.rakshith.mypersonalos.ui.common.formatMoney
import com.rakshith.mypersonalos.ui.common.formatSignedMoney
import com.rakshith.mypersonalos.ui.common.greetingForHour
import com.rakshith.mypersonalos.ui.common.humanDate
import com.rakshith.mypersonalos.ui.common.safePercent
import com.rakshith.mypersonalos.ui.common.todayLong
import com.rakshith.mypersonalos.ui.money.DailySpend
import com.rakshith.mypersonalos.ui.money.Transaction
import com.rakshith.mypersonalos.ui.tasks.Priority
import com.rakshith.mypersonalos.ui.tasks.Task
import com.rakshith.mypersonalos.ui.theme.expenseColor
import com.rakshith.mypersonalos.ui.theme.heroBrush
import com.rakshith.mypersonalos.ui.theme.heroLineColor
import com.rakshith.mypersonalos.ui.theme.heroMutedColor
import com.rakshith.mypersonalos.ui.theme.heroTextColor
import com.rakshith.mypersonalos.ui.theme.incomeColor
import com.rakshith.mypersonalos.ui.theme.investmentColor
import com.rakshith.mypersonalos.ui.theme.skyColor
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
    onNavigateToAssistant: () -> Unit,
    onNavigateToReadListen: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onAddTask: () -> Unit,
    briefStoryTitle: String? = null,
    briefPodcastTitle: String? = null,
    onNavigateToHabits: () -> Unit = onNavigateToTasks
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
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onAddTask,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Your spaces")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpaceTile(
                        icon = Icons.Default.Checklist,
                        label = "Tasks",
                        hint = "Plan & habits",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToTasks,
                        modifier = Modifier.weight(1f)
                    )
                    SpaceTile(
                        icon = Icons.Default.FitnessCenter,
                        label = "Fitness",
                        hint = "Body & meals",
                        tint = skyColor(),
                        onClick = onNavigateToFitness,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpaceTile(
                        icon = Icons.Default.AutoAwesome,
                        label = "Assistant",
                        hint = "Ask & reflect",
                        tint = investmentColor(),
                        onClick = onNavigateToAssistant,
                        modifier = Modifier.weight(1f)
                    )
                    SpaceTile(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        hint = "Theme & backup",
                        tint = MaterialTheme.colorScheme.secondary,
                        onClick = onNavigateToSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                            color = if (total > 0 && done == total) incomeColor() else MaterialTheme.colorScheme.primary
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
                        EmptyState(
                            icon = Icons.Default.Checklist,
                            title = "Plan one small thing",
                            message = "A single clear task is enough to start the day.",
                            actionLabel = "Add a task",
                            onAction = onAddTask
                        )
                    } else {
                        todayTasks.take(4).forEach { task ->
                            DashboardTaskRow(task = task, onToggle = { onToggleTask(task) })
                        }
                        TextButton(onClick = onNavigateToTasks, modifier = Modifier.fillMaxWidth()) {
                            Text(if (total > 4) "See all $total tasks" else "Open tasks")
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (habits.isNotEmpty()) {
            item {
                Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Habits today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(
                                "${habits.count { it.done }} of ${habits.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        habits.take(4).forEach { habit ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Box(
                                    Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(if (habit.done) incomeColor() else MaterialTheme.colorScheme.surfaceVariant)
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
                                    Text("Done", style = MaterialTheme.typography.labelSmall, color = incomeColor())
                                }
                            }
                        }
                        TextButton(onClick = onNavigateToHabits, modifier = Modifier.fillMaxWidth()) {
                            Text("Open habits")
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                            Icon(
                                Icons.Default.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                    }
                    MiniBarChart(
                        values = weeklyExpenses.map { it.amountPaise },
                        labels = weeklyExpenses.map {
                            it.date.format(DateTimeFormatter.ofPattern("EE", Locale.getDefault())).take(2)
                        },
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Recent activity",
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
                    EmptyState(
                        icon = Icons.Default.AccountBalanceWallet,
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
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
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
        IconButton(onClick = onOpenSettings) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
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
                        style = MaterialTheme.typography.bodySmall,
                        color = heroMuted
                    )
                }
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
                style = MaterialTheme.typography.displaySmall,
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
                        color = if (progress >= 0.85f) warningColor() else MaterialTheme.colorScheme.primary,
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
            Text(value, style = MaterialTheme.typography.titleSmall, color = heroInk, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ReadListenCard(
    storyTitle: String?,
    podcastTitle: String?,
    onClick: () -> Unit
) {
    val heroInk = heroTextColor()
    val heroMuted = heroMutedColor()
    val heroLine = heroLineColor()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        border = BorderStroke(1.dp, heroLine)
    ) {
        Column(
            Modifier.background(heroBrush()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f)) {
                    Icon(
                        Icons.Default.AutoStories,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp).size(19.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "READ & LISTEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = heroMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Today's brief",
                        style = MaterialTheme.typography.titleMedium,
                        color = heroInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = heroMuted)
            }
            Text(
                storyTitle ?: "Open your calm daily edition of English news and podcasts.",
                style = MaterialTheme.typography.bodyMedium,
                color = heroInk,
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
                        tint = heroMuted
                    )
                    Text(
                        podcastTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = heroMuted,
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
    icon: ImageVector,
    label: String,
    hint: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(shape = RoundedCornerShape(13.dp), color = tint.copy(alpha = 0.14f)) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.padding(9.dp).size(21.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardTaskRow(task: Task, onToggle: () -> Unit) {
    val priorityTint = when (task.priority) {
        Priority.HIGH -> expenseColor()
        Priority.MEDIUM -> androidx.compose.material3.MaterialTheme.colorScheme.secondary
        Priority.LOW -> incomeColor()
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = incomeColor())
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
    val visual = categoryVisual(entry.category)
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
            Surface(shape = MaterialTheme.shapes.medium, color = visual.tint.copy(alpha = 0.13f)) {
                Icon(visual.icon, contentDescription = null, tint = visual.tint, modifier = Modifier.padding(9.dp).size(19.dp))
            }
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

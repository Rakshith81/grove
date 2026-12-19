package com.rakshith.mypersonalos.ui.money

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.common.ChartBar
import com.rakshith.mypersonalos.ui.common.GroveTextField
import com.rakshith.mypersonalos.ui.common.GroupedBarChart
import com.rakshith.mypersonalos.ui.common.TagPill
import com.rakshith.mypersonalos.ui.common.epochToLocalDate
import com.rakshith.mypersonalos.ui.common.formatMoney
import com.rakshith.mypersonalos.ui.common.formatSignedMoney
import com.rakshith.mypersonalos.ui.common.humanDate
import com.rakshith.mypersonalos.ui.common.longDate
import com.rakshith.mypersonalos.ui.common.monthTitle
import com.rakshith.mypersonalos.ui.common.safePercent
import com.rakshith.mypersonalos.ui.theme.GlyphTone
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomEmptyState
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomHero
import com.rakshith.mypersonalos.ui.theme.RoomSectionHeader
import com.rakshith.mypersonalos.ui.theme.RoomTopBarTitle
import com.rakshith.mypersonalos.ui.theme.categoryGlyph
import com.rakshith.mypersonalos.ui.theme.expenseColor
import com.rakshith.mypersonalos.ui.theme.glyphToneColor
import com.rakshith.mypersonalos.ui.theme.incomeColor
import com.rakshith.mypersonalos.ui.theme.investmentColor
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.roomSettle
import com.rakshith.mypersonalos.ui.theme.skyColor
import com.rakshith.mypersonalos.ui.theme.warningColor
import androidx.activity.compose.BackHandler
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class MoneyQuickAdd { EXPENSE, INCOME }

enum class MoneySection(val label: String, val subtitle: String) {
    OVERVIEW("Overview", "Manual, private and on this device"),
    ACTIVITY("Activity", "Every entry, in one calm list"),
    BUDGET("Budget", "Limits for this month"),
    INSIGHTS("Insights", "Patterns, not predictions"),
    INVEST("Invest", "What you set aside")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyManagerScreen(
    viewModel: MoneyViewModel,
    quickAdd: MoneyQuickAdd? = null,
    onQuickAddConsumed: () -> Unit = {},
    onOpenMenu: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null
) {
    var sectionName by rememberSaveable { mutableStateOf(MoneySection.OVERVIEW.name) }
    val section = runCatching { MoneySection.valueOf(sectionName) }.getOrDefault(MoneySection.OVERVIEW)

    fun openSection(target: MoneySection) {
        sectionName = target.name
    }

    var showEntryDialog by remember { mutableStateOf(false) }
    var entryIncome by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    var initialDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showInvestmentDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var budgetCategory by remember { mutableStateOf<String?>(null) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }
    var investmentToDelete by remember { mutableStateOf<InvestmentContribution?>(null) }

    fun openNewEntry(income: Boolean) {
        entryIncome = income
        editingTransaction = null
        initialDateMillis = System.currentTimeMillis()
        showEntryDialog = true
    }

    LaunchedEffect(quickAdd) {
        if (quickAdd != null) {
            openSection(MoneySection.ACTIVITY)
            openNewEntry(quickAdd == MoneyQuickAdd.INCOME)
            onQuickAddConsumed()
        }
    }

    BackHandler(enabled = section != MoneySection.OVERVIEW) {
        openSection(MoneySection.OVERVIEW)
    }

    val money = roomPalette(Room.MONEY)
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    RoomTopBarTitle(
                        room = Room.MONEY,
                        title = "Money",
                        eyebrowSuffix = section.label
                    )
                },
                navigationIcon = {
                    when {
                        section != MoneySection.OVERVIEW -> IconButton(
                            onClick = { openSection(MoneySection.OVERVIEW) }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to overview")
                        }
                        onOpenMenu != null -> IconButton(onClick = onOpenMenu) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                        }
                        onBackClick != null -> IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            when (section) {
                MoneySection.OVERVIEW, MoneySection.ACTIVITY -> ExtendedFloatingActionButton(
                    onClick = { openNewEntry(false) },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Add expense") },
                    containerColor = money.accent,
                    contentColor = money.onAccent
                )
                MoneySection.BUDGET -> ExtendedFloatingActionButton(
                    onClick = { budgetCategory = null; showBudgetDialog = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Set budget") },
                    containerColor = money.accent,
                    contentColor = money.onAccent
                )
                MoneySection.INVEST -> ExtendedFloatingActionButton(
                    onClick = { showInvestmentDialog = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Log investment") },
                    containerColor = money.accent,
                    contentColor = money.onAccent
                )
                MoneySection.INSIGHTS -> Unit
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            MonthSwitcher(viewModel)
            when (section) {
                MoneySection.OVERVIEW -> MoneyOverview(
                    viewModel = viewModel,
                    onAddEntry = { openNewEntry(false) },
                    onSetBudget = { budgetCategory = null; showBudgetDialog = true },
                    onSeeActivity = { openSection(MoneySection.ACTIVITY) },
                    onSeeBudget = { openSection(MoneySection.BUDGET) },
                    onSeeInsights = { openSection(MoneySection.INSIGHTS) },
                    onSeeInvestments = { openSection(MoneySection.INVEST) },
                    onEdit = { editingTransaction = it },
                    onDelete = { transactionToDelete = it }
                )
                MoneySection.ACTIVITY -> MoneyActivity(
                    viewModel = viewModel,
                    onEdit = { editingTransaction = it },
                    onDelete = { transactionToDelete = it },
                    onAddExpense = { openNewEntry(false) },
                    onAddIncome = { openNewEntry(true) }
                )
                MoneySection.BUDGET -> MoneyBudget(
                    viewModel = viewModel,
                    onEditBudget = { budgetCategory = null; showBudgetDialog = true },
                    onEditCategory = { budgetCategory = it; showBudgetDialog = true }
                )
                MoneySection.INSIGHTS -> MoneyInsights(
                    viewModel = viewModel,
                    onEdit = { editingTransaction = it },
                    onDelete = { transactionToDelete = it }
                )
                MoneySection.INVEST -> MoneyInvestments(
                    viewModel = viewModel,
                    onAdd = { showInvestmentDialog = true },
                    onDelete = { investmentToDelete = it }
                )
            }
        }
    }

    if (showEntryDialog || editingTransaction != null) {
        QuickAddTransactionSheet(
            initialIncome = editingTransaction?.isIncome ?: entryIncome,
            initialTransaction = editingTransaction,
            initialDateMillis = initialDateMillis,
            categorySuggestions = { income -> viewModel.suggestedCategories(income) },
            onDismiss = { showEntryDialog = false; editingTransaction = null },
            onSave = { title, amount, category, income, dateMillis, note ->
                val existing = editingTransaction
                if (existing == null) {
                    viewModel.addTransaction(title, amount, category, income, dateMillis, note)
                } else {
                    viewModel.updateTransaction(existing, title, amount, category, income, dateMillis, note)
                }
                showEntryDialog = false
                editingTransaction = null
            }
        )
    }

    if (showInvestmentDialog) {
        InvestmentDialog(
            onDismiss = { showInvestmentDialog = false },
            onSave = { name, category, amount, dateMillis, note ->
                viewModel.addInvestment(name, category, amount, dateMillis, note)
                showInvestmentDialog = false
            }
        )
    }

    if (showBudgetDialog) {
        val category = budgetCategory
        BudgetDialog(
            title = if (category == null) "${monthTitle(viewModel.selectedMonth)} budget" else "$category budget",
            initialPaise = if (category == null) viewModel.monthBudgetPaise else viewModel.categoryBudgets[category] ?: 0L,
            supportingText = "This limit is saved only for ${monthTitle(viewModel.selectedMonth)}.",
            onDismiss = { showBudgetDialog = false },
            onRemove = if (category != null) {
                { viewModel.removeCategoryBudget(category); showBudgetDialog = false }
            } else null,
            onSave = { amount ->
                if (category == null) viewModel.setMonthlyBudget(amount)
                else viewModel.setCategoryBudget(category, amount)
                showBudgetDialog = false
            }
        )
    }

    transactionToDelete?.let { transaction ->
        ConfirmDeleteDialog(
            title = "Delete this entry?",
            message = "${transaction.title} · ${formatMoney(transaction.amountPaise, showPaise = true)}",
            onDismiss = { transactionToDelete = null },
            onConfirm = {
                viewModel.deleteTransaction(transaction.id)
                transactionToDelete = null
            }
        )
    }

    investmentToDelete?.let { investment ->
        ConfirmDeleteDialog(
            title = "Delete this investment record?",
            message = "${investment.name} · ${formatMoney(investment.amountPaise, showPaise = true)}",
            onDismiss = { investmentToDelete = null },
            onConfirm = {
                viewModel.deleteInvestment(investment.id)
                investmentToDelete = null
            }
        )
    }
}

@Composable
private fun MonthSwitcher(viewModel: MoneyViewModel) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::previousMonth) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
            }
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    monthTitle(viewModel.selectedMonth),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (viewModel.isCurrentMonthSelected) "This month" else "Tap arrows to browse",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = viewModel::nextMonth, enabled = !viewModel.isCurrentMonthSelected) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Next month",
                    tint = if (viewModel.isCurrentMonthSelected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MoneyOverview(
    viewModel: MoneyViewModel,
    onAddEntry: () -> Unit,
    onSetBudget: () -> Unit,
    onSeeActivity: () -> Unit,
    onSeeBudget: () -> Unit,
    onSeeInsights: () -> Unit,
    onSeeInvestments: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    val spent = viewModel.monthExpensePaise
    val income = viewModel.monthIncomePaise
    val net = viewModel.monthNetPaise
    val budget = viewModel.monthBudgetPaise
    val categories = viewModel.spendingByCategory()
    val listState = rememberLazyListState()
    val money = roomPalette(Room.MONEY)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MonthHeroCard(
                month = viewModel.selectedMonth,
                netPaise = net,
                incomePaise = income,
                expensePaise = spent,
                budgetPaise = budget,
                onSetBudget = onSetBudget,
                settleModifier = Modifier.roomSettle(listState)
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionCard(
                    icon = Icons.Default.ArrowUpward,
                    label = "Expense",
                    tint = money.accent,
                    onClick = onAddEntry,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Default.PieChart,
                    label = "Insights",
                    tint = glyphToneColor(GlyphTone.BLUE),
                    onClick = onSeeInsights,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Default.Savings,
                    label = "Invest",
                    tint = money.altAccent,
                    onClick = onSeeInvestments,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, money.accent.copy(alpha = 0.14f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RoomGlyphBadge(RoomGlyphs.home.copy(tone = GlyphTone.BRASS), size = 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text("Monthly budget", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (budget > 0L) "${formatMoney(spent)} of ${formatMoney(budget)} used"
                                else "No limit set for ${monthTitle(viewModel.selectedMonth, short = true)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onSetBudget) {
                            Text(if (budget > 0L) "Edit" else "Set", color = money.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (budget > 0L) {
                        BudgetProgress(spent = spent, budget = budget)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                if (spent > budget) "Over by ${formatMoney(spent - budget)}"
                                else "${formatMoney(budget - spent)} left",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (spent > budget) expenseColor() else money.accent
                            )
                            Text(
                                "${((spent.toDouble() / budget) * 100).toInt()}% used",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onSeeBudget) {
                            Text("Open budget", color = money.accent)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = money.accent)
                        }
                    }
                }
            }
        }

        item {
            RoomSectionHeader(
                title = "Where it went",
                room = Room.MONEY,
                actionLabel = if (categories.isNotEmpty()) "Insights" else null,
                onAction = onSeeInsights
            )
        }
        if (categories.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, money.accent.copy(alpha = 0.12f))
                ) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = "No spending yet",
                        message = "Add your first expense to see where this month's money went."
                    )
                }
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, money.accent.copy(alpha = 0.12f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        categories.take(4).forEach { category ->
                            CategoryBreakdownRow(category = category, totalSpent = spent)
                        }
                    }
                }
            }
        }

        item {
            RoomSectionHeader(title = "Recent activity", room = Room.MONEY, actionLabel = "See all", onAction = onSeeActivity)
        }
        if (viewModel.monthTransactions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, money.accent.copy(alpha = 0.12f))
                ) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = "A clean slate",
                        message = "Income and expenses you add will appear here.",
                        actionLabel = "Add entry",
                        onAction = onAddEntry
                    )
                }
            }
        } else {
            items(viewModel.monthTransactions.take(4), key = { "recent-${it.id}" }) { entry ->
                TransactionRow(entry, onEdit = { onEdit(entry) }, onDelete = { onDelete(entry) })
            }
        }

        item {
            Card(
                onClick = onSeeInvestments,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, money.altAccent.copy(alpha = 0.16f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = MaterialTheme.shapes.medium, color = money.altAccent.copy(alpha = 0.13f)) {
                        Icon(
                            Icons.Default.Savings,
                            contentDescription = null,
                            tint = money.altAccent,
                            modifier = Modifier.padding(10.dp).size(22.dp)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Investment contributions", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${formatMoney(viewModel.monthInvestedPaise)} added this month · ${formatMoney(viewModel.totalInvestedPaise)} all time",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Manual tracking only. No bank, UPI, SMS or live price connections.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun MonthHeroCard(
    month: YearMonth,
    netPaise: Long,
    incomePaise: Long,
    expensePaise: Long,
    budgetPaise: Long,
    onSetBudget: () -> Unit,
    settleModifier: Modifier = Modifier
) {
    val money = roomPalette(Room.MONEY)
    RoomHero(room = Room.MONEY, settleModifier = settleModifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "NET BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing
                )
                Text(
                    monthTitle(month),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(shape = MaterialTheme.shapes.medium, color = money.accent.copy(alpha = 0.13f)) {
                Icon(
                    Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = money.accent,
                    modifier = Modifier.padding(8.dp).size(20.dp)
                )
            }
        }
        Text(
            formatMoney(netPaise),
            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            HeroStat("Income", incomePaise, Icons.Default.TrendingUp, incomeColor())
            HeroStat("Expense", expensePaise, Icons.Default.TrendingDown, expenseColor())
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        if (budgetPaise > 0L) {
            val progress = safePercent(expensePaise, budgetPaise)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "Budget used",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${formatMoney(expensePaise)} / ${formatMoney(budgetPaise)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = if (progress >= 0.85f) warningColor() else money.accent,
                    trackColor = money.accent.copy(alpha = 0.12f)
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Set a budget to keep this month on track",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onSetBudget) {
                    Text("Set budget", fontWeight = FontWeight.SemiBold, color = money.accent)
                }
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, paise: Long, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                formatMoney(paise),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.18f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Surface(shape = MaterialTheme.shapes.medium, color = tint.copy(alpha = 0.13f)) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CategoryBreakdownRow(category: CategorySpend, totalSpent: Long) {
    val glyph = categoryGlyph(category.category)
    val tint = glyphToneColor(glyph.tone)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RoomGlyphBadge(glyph, size = 36.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(category.category, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(formatMoney(category.amountPaise), style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.SemiBold)
            }
            LinearProgressIndicator(
                progress = { safePercent(category.amountPaise, totalSpent) },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = tint,
                trackColor = tint.copy(alpha = 0.12f)
            )
        }
    }
}

@Composable
private fun BudgetProgress(spent: Long, budget: Long) {
    val progress = safePercent(spent, budget)
    val money = roomPalette(Room.MONEY)
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        color = when {
            progress >= 1f -> expenseColor()
            progress >= 0.8f -> warningColor()
            else -> money.accent
        },
        trackColor = money.accent.copy(alpha = 0.12f)
    )
}

@Composable
private fun MoneyActivity(
    viewModel: MoneyViewModel,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val rows = viewModel.monthTransactions.filter { entry ->
        (query.isBlank() || entry.title.contains(query, true) || entry.category.contains(query, true) || entry.note.contains(query, true)) &&
            (filter == "All" || (filter == "Income" && entry.isIncome) || (filter == "Expense" && !entry.isIncome))
    }
    val grouped = rows.groupBy { epochToLocalDate(it.dateMillis) }
        .toSortedMap(compareByDescending { it })

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryTile("Income", viewModel.monthIncomePaise, incomeColor(), Modifier.weight(1f))
                SummaryTile("Expenses", viewModel.monthExpensePaise, expenseColor(), Modifier.weight(1f))
            }
        }
        item {
            GroveTextField(
                value = query,
                onValueChange = { query = it },
                label = "Search",
                placeholder = "Search ${monthTitle(viewModel.selectedMonth, short = true)} entries",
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
                listOf("All", "Expense", "Income").forEach { option ->
                    FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option) })
                }
            }
        }
        if (rows.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = if (query.isBlank()) "No entries in this view" else "No matches",
                        message = if (query.isBlank()) "Add an expense or income entry for ${monthTitle(viewModel.selectedMonth)}."
                        else "Try a different search term or filter.",
                        actionLabel = if (query.isBlank()) "Add expense" else null,
                        onAction = if (query.isBlank()) onAddExpense else null
                    )
                }
            }
        } else {
            grouped.forEach { (date, entries) ->
                item(key = "day-$date") {
                    val dayExpense = entries.filterNot { it.isIncome }.sumOf { it.amountPaise }
                    val dayIncome = entries.filter { it.isIncome }.sumOf { it.amountPaise }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            longDate(entries.first().dateMillis),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (dayIncome > 0L) TagPill("+${formatMoney(dayIncome)}", incomeColor())
                        if (dayExpense > 0L) {
                            Spacer(Modifier.width(6.dp))
                            TagPill("−${formatMoney(dayExpense)}", expenseColor())
                        }
                    }
                }
                items(entries, key = { it.id }) { entry ->
                    TransactionRow(entry, onEdit = { onEdit(entry) }, onDelete = { onDelete(entry) })
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onAddExpense, modifier = Modifier.weight(1f)) { Text("Add expense") }
                androidx.compose.material3.OutlinedButton(onClick = onAddIncome, modifier = Modifier.weight(1f)) { Text("Add income") }
            }
        }
    }
}

@Composable
private fun SummaryTile(label: String, paise: Long, tint: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.10f))
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatMoney(paise), style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold, color = tint)
        }
    }
}

@Composable
private fun MoneyBudget(
    viewModel: MoneyViewModel,
    onEditBudget: () -> Unit,
    onEditCategory: (String) -> Unit
) {
    val spent = viewModel.monthExpensePaise
    val budget = viewModel.monthBudgetPaise
    val month = viewModel.selectedMonth
    val money = roomPalette(Room.MONEY)
    val daysInMonth = month.lengthOfMonth()
    val daysLeft = when {
        month == YearMonth.now() -> daysInMonth - LocalDate.now().dayOfMonth + 1
        month.isBefore(YearMonth.now()) -> 0
        else -> daysInMonth
    }
    val avg = viewModel.dailyAverageExpense()
    val projected = avg * daysInMonth
    val categories = viewModel.spendingByCategory()
    val extraBudgetCategories = viewModel.categoryBudgets.keys.filter { key ->
        categories.none { it.category == key }
    }
    val categoryRows = (categories.map { it.category } + extraBudgetCategories).distinct()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = money.soft),
                border = BorderStroke(1.dp, money.accent.copy(alpha = 0.18f))
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "MONTHLY LIMIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                if (budget > 0L) formatMoney(budget) else "Not set",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = onEditBudget) {
                            Text(if (budget > 0L) "Edit" else "Set budget", color = money.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (budget > 0L) {
                        LinearProgressIndicator(
                            progress = { safePercent(spent, budget) },
                            modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                            color = when {
                                spent >= budget -> expenseColor()
                                spent >= budget * 0.8 -> warningColor()
                                else -> money.accent
                            },
                            trackColor = money.accent.copy(alpha = 0.12f)
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "${formatMoney(spent)} spent",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (spent > budget) "${formatMoney(spent - budget)} over" else "${formatMoney(budget - spent)} remaining",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                color = if (spent > budget) expenseColor() else money.accent
                            )
                        }
                    } else {
                        Text(
                            "Set a limit for ${monthTitle(month)} to see progress, remaining money and a daily allowance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (budget > 0L) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MiniStat(
                        label = if (month == YearMonth.now()) "Days left" else "Month closed",
                        value = if (month == YearMonth.now()) daysLeft.toString() else "—",
                        modifier = Modifier.weight(1f)
                    )
                    MiniStat(
                        label = "Daily average",
                        value = formatMoney(avg),
                        modifier = Modifier.weight(1f)
                    )
                    MiniStat(
                        label = if (month == YearMonth.now()) "Projected" else "Spent",
                        value = formatMoney(if (month == YearMonth.now()) projected else spent),
                        modifier = Modifier.weight(1f),
                        tint = if (month == YearMonth.now() && projected > budget) expenseColor() else money.accent
                    )
                }
            }
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, money.accent.copy(alpha = 0.14f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (spent > budget) Icons.Default.Info else Icons.Default.Insights,
                            contentDescription = null,
                            tint = if (spent > budget) expenseColor() else money.accent
                        )
                        Text(
                            when {
                                spent > budget -> "You have crossed this month's limit. Review the biggest categories below."
                                spent >= budget * 0.8 -> "You're close to the limit. Keep the remaining days light."
                                month == YearMonth.now() && projected > budget -> "At this pace you may exceed the budget by ${formatMoney(projected - budget)}."
                                else -> "You're on track. About ${formatMoney(if (daysLeft > 0) (budget - spent).coerceAtLeast(0) / daysLeft else 0)} is available per remaining day."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            RoomSectionHeader(
                title = "Category limits",
                room = Room.MONEY,
                actionLabel = if (categoryRows.isNotEmpty()) "Set from spending" else null,
                onAction = if (categoryRows.isNotEmpty()) {
                    { onEditCategory(categoryRows.first()) }
                } else null
            )
        }
        if (categoryRows.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = "Category limits live here",
                        message = "Add expenses first, then give each category its own monthly cap.",
                        actionLabel = "Set overall budget",
                        onAction = onEditBudget
                    )
                }
            }
        } else {
            items(categoryRows, key = { "cat-$it" }) { category ->
                val row = categories.firstOrNull { it.category == category }
                val spentInCategory = row?.amountPaise ?: 0L
                val limit = viewModel.categoryBudgets[category] ?: 0L
                CategoryBudgetRow(
                    category = category,
                    spentPaise = spentInCategory,
                    limitPaise = limit,
                    onClick = { onEditCategory(category) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.onSurface) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold, color = tint, maxLines = 1)
        }
    }
}

@Composable
private fun CategoryBudgetRow(category: String, spentPaise: Long, limitPaise: Long, onClick: () -> Unit) {
    val glyph = categoryGlyph(category)
    val tint = glyphToneColor(glyph.tone)
    val money = roomPalette(Room.MONEY)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomGlyphBadge(glyph, size = 38.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(category, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(
                        if (limitPaise > 0L) "${formatMoney(spentPaise)} / ${formatMoney(limitPaise)}" else "${formatMoney(spentPaise)} spent",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (limitPaise > 0L && spentPaise > limitPaise) expenseColor() else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (limitPaise > 0L) {
                    LinearProgressIndicator(
                        progress = { safePercent(spentPaise, limitPaise) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                        color = if (spentPaise > limitPaise) expenseColor() else tint,
                        trackColor = tint.copy(alpha = 0.12f)
                    )
                } else {
                    Text("Tap to set a category limit", style = MaterialTheme.typography.labelSmall, color = money.accent)
                }
            }
        }
    }
}

@Composable
private fun MoneyInsights(
    viewModel: MoneyViewModel,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    val month = viewModel.selectedMonth
    val totals = viewModel.monthlyTotals(6)
    val categories = viewModel.spendingByCategory()
    val previousMonth = month.minusMonths(1)
    val previousExpense = viewModel.transactions
        .filterNot { it.isIncome }
        .filter { YearMonth.from(epochToLocalDate(it.dateMillis)) == previousMonth }
        .sumOf { it.amountPaise }
    val change = if (previousExpense > 0L) {
        ((viewModel.monthExpensePaise - previousExpense).toDouble() / previousExpense * 100).toInt()
    } else null
    val biggest = viewModel.monthTransactions.filterNot { it.isIncome }.maxByOrNull { it.amountPaise }
    val avg = viewModel.dailyAverageExpense()
    val spendingDays = viewModel.monthTransactions
        .filterNot { it.isIncome }
        .map { epochToLocalDate(it.dateMillis) }
        .distinct()
        .size
    val insights = buildSpendingInsights(
        month = month,
        transactions = viewModel.transactions,
        budgetPaise = viewModel.monthBudgetPaise,
        investedPaise = viewModel.monthInvestedPaise
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryTile("Income", viewModel.monthIncomePaise, incomeColor(), Modifier.weight(1f))
                SummaryTile("Expense", viewModel.monthExpensePaise, expenseColor(), Modifier.weight(1f))
            }
        }
        if (insights.isNotEmpty()) {
            item { InsightReadingCard(insights) }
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
                            Text("Cash flow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Last 6 months", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot("Income", incomeColor())
                            LegendDot("Expense", expenseColor())
                        }
                    }
                    GroupedBarChart(
                        bars = totals.map {
                            ChartBar(
                                label = it.month.format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault())),
                                primaryPaise = it.incomePaise,
                                secondaryPaise = it.expensePaise
                            )
                        },
                        primaryColor = incomeColor().copy(alpha = 0.9f),
                        secondaryColor = expenseColor().copy(alpha = 0.9f),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Image(
                        painter = painterResource(R.drawable.chart_coins),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.align(Alignment.End).width(124.dp).height(56.dp)
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MiniStat("Daily average", formatMoney(avg), Modifier.weight(1f))
                MiniStat(
                    "Vs last month",
                    change?.let { if (it >= 0) "+$it%" else "$it%" } ?: "—",
                    Modifier.weight(1f),
                    tint = when {
                        change == null -> MaterialTheme.colorScheme.onSurface
                        change > 0 -> expenseColor()
                        change < 0 -> incomeColor()
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                MiniStat("Active days", spendingDays.toString(), Modifier.weight(1f))
            }
        }
        if (biggest != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, roomPalette(Room.MONEY).accent.copy(alpha = 0.12f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoomGlyphBadge(categoryGlyph(biggest.category), size = 40.dp)
                        Column(Modifier.weight(1f)) {
                            Text("BIGGEST EXPENSE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(biggest.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${biggest.category} · ${humanDate(biggest.dateMillis)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            formatMoney(biggest.amountPaise),
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = expenseColor()
                        )
                    }
                }
            }
        }

        item { RoomSectionHeader(title = "Expense breakdown", room = Room.MONEY) }
        if (categories.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = "No expenses to analyse",
                        message = "Insights are built only from entries you add."
                    )
                }
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, roomPalette(Room.MONEY).accent.copy(alpha = 0.12f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        categories.forEach { category ->
                            CategoryBreakdownRow(category = category, totalSpent = viewModel.monthExpensePaise)
                        }
                    }
                }
            }
        }

        if (viewModel.monthTransactions.isNotEmpty()) {
            item { RoomSectionHeader(title = "Entries this month", room = Room.MONEY) }
            items(viewModel.monthTransactions, key = { "insight-${it.id}" }) { entry ->
                TransactionRow(entry, onEdit = { onEdit(entry) }, onDelete = { onDelete(entry) })
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun InsightReadingCard(insights: List<MoneyInsight>) {
    val money = roomPalette(Room.MONEY)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, money.accent.copy(alpha = 0.16f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoomGlyphBadge(RoomGlyphs.note.copy(tone = GlyphTone.BLUE), size = 38.dp)
                Column(Modifier.padding(start = 11.dp).weight(1f)) {
                    Text(
                        "Reading your month",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Built from your entries · not financial advice",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            insights.take(4).forEach { insight ->
                val tint = when (insight.tone) {
                    InsightTone.WATCH -> warningColor()
                    InsightTone.POSITIVE -> incomeColor()
                    InsightTone.NEUTRAL -> skyColor()
                }
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .padding(top = 6.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(tint)
                    )
                    Column(Modifier.padding(start = 10.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            insight.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            insight.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MoneyInvestments(
    viewModel: MoneyViewModel,
    onAdd: () -> Unit,
    onDelete: (InvestmentContribution) -> Unit
) {
    var showAll by remember { mutableStateOf(false) }
    val rows = if (showAll) viewModel.investments else viewModel.investments.filter {
        YearMonth.from(epochToLocalDate(it.dateMillis)) == viewModel.selectedMonth
    }
    val byType = viewModel.investments.groupBy { it.category }
        .mapValues { (_, entries) -> entries.sumOf { it.amountPaise } }
        .toList()
        .sortedByDescending { it.second }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val money = roomPalette(Room.MONEY)
            Card(
                colors = CardDefaults.cardColors(containerColor = money.altSoft),
                border = BorderStroke(1.dp, money.altAccent.copy(alpha = 0.22f))
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "TOTAL CONTRIBUTED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatMoney(viewModel.totalInvestedPaise),
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(shape = MaterialTheme.shapes.medium, color = money.altAccent.copy(alpha = 0.14f)) {
                            Icon(
                                Icons.Default.Savings,
                                contentDescription = null,
                                tint = money.altAccent,
                                modifier = Modifier.padding(9.dp).size(22.dp)
                            )
                        }
                    }
                    Text(
                        "${formatMoney(viewModel.monthInvestedPaise)} added in ${monthTitle(viewModel.selectedMonth, short = true)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (byType.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("By type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        byType.forEach { (type, amount) ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(type, style = MaterialTheme.typography.bodySmall)
                                        Text(formatMoney(amount), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { safePercent(amount, viewModel.totalInvestedPaise) },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                        color = roomPalette(Room.MONEY).altAccent,
                                        trackColor = roomPalette(Room.MONEY).altAccent.copy(alpha = 0.12f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = !showAll, onClick = { showAll = false }, label = { Text(monthTitle(viewModel.selectedMonth, short = true)) })
                FilterChip(selected = showAll, onClick = { showAll = true }, label = { Text("All time") })
            }
        }
        if (rows.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    RoomEmptyState(
                        artRes = R.drawable.empty_money,
                        title = if (showAll) "No investments logged" else "Nothing added this month",
                        message = "Record contributions you make to funds, deposits, gold or other assets. This is a manual log — not live market value.",
                        actionLabel = "Log investment",
                        onAction = onAdd
                    )
                }
            }
        } else {
            items(rows, key = { it.id }) { entry ->
                InvestmentRow(entry, onDelete = { onDelete(entry) })
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Contribution totals only — no valuations, returns or price lookups.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TransactionRow(
    entry: Transaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val tint = if (entry.isIncome) incomeColor() else expenseColor()
    Card(
        onClick = onEdit,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomGlyphBadge(categoryGlyph(entry.category), size = 40.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(entry.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (entry.category.equals(entry.title, ignoreCase = true)) humanDate(entry.dateMillis)
                    else "${entry.category} · ${humanDate(entry.dateMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    formatSignedMoney(entry.amountPaise, entry.isIncome),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = tint
                )
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Entry options", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit entry") },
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
}

@Composable
private fun InvestmentRow(entry: InvestmentContribution, onDelete: () -> Unit) {
    val money = roomPalette(Room.MONEY)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomGlyphBadge(RoomGlyphs.note.copy(tone = GlyphTone.BRASS), size = 40.dp)
            Column(Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${entry.category} · ${humanDate(entry.dateMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Text(
                formatMoney(entry.amountPaise),
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = money.altAccent
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete investment", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
    }
}

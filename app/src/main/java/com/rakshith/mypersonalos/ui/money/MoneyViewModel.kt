package com.rakshith.mypersonalos.ui.money

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshith.mypersonalos.ui.common.epochToLocalDate
import com.rakshith.mypersonalos.ui.money.data.FinanceDatabase
import com.rakshith.mypersonalos.ui.money.data.FinanceRepository
import com.rakshith.mypersonalos.ui.money.data.InvestmentContributionEntity
import com.rakshith.mypersonalos.ui.money.data.MoneyTransactionEntity
import com.rakshith.mypersonalos.ui.money.data.MonthlyBudgetEntity
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(FinanceDatabase.getInstance(application).financeDao())
    private val _transactions = mutableStateListOf<Transaction>()
    private val _investments = mutableStateListOf<InvestmentContribution>()
    private val budgetMonth = MutableStateFlow(YearMonth.now().toString())

    val transactions: List<Transaction> get() = _transactions
    val investments: List<InvestmentContribution> get() = _investments

    /** The month currently shown by the Money screens. */
    var selectedMonth by mutableStateOf(YearMonth.now())
        private set

    var monthBudgetPaise by mutableLongStateOf(0L)
        private set

    var categoryBudgets by mutableStateOf<Map<String, Long>>(emptyMap())
        private set

    val isCurrentMonthSelected: Boolean get() = selectedMonth == YearMonth.now()

    val monthTransactions: List<Transaction>
        get() = _transactions.filter { epochToLocalDate(it.dateMillis).let(YearMonth::from) == selectedMonth }

    val monthIncomePaise: Long
        get() = monthTransactions.filter { it.isIncome }.sumOf { it.amountPaise }

    val monthExpensePaise: Long
        get() = monthTransactions.filterNot { it.isIncome }.sumOf { it.amountPaise }

    val monthNetPaise: Long get() = monthIncomePaise - monthExpensePaise

    val monthInvestedPaise: Long
        get() = _investments.filter { epochToLocalDate(it.dateMillis).let(YearMonth::from) == selectedMonth }.sumOf { it.amountPaise }

    // Total and current-month values used by the dashboard and assistant.
    val totalIncomePaise: Long get() = _transactions.filter { it.isIncome }.sumOf { it.amountPaise }
    val totalExpensePaise: Long get() = _transactions.filterNot { it.isIncome }.sumOf { it.amountPaise }
    val totalInvestedPaise: Long get() = _investments.sumOf { it.amountPaise }

    val currentMonthTransactions: List<Transaction>
        get() = _transactions.filter { isCurrentMonth(it.dateMillis) }

    val currentMonthIncomePaise: Long get() = currentMonthTransactions.filter { it.isIncome }.sumOf { it.amountPaise }
    val currentMonthExpensePaise: Long get() = currentMonthTransactions.filterNot { it.isIncome }.sumOf { it.amountPaise }
    val currentMonthInvestedPaise: Long get() = _investments.filter { isCurrentMonth(it.dateMillis) }.sumOf { it.amountPaise }

    init {
        viewModelScope.launch {
            repository.observeTransactions().collect { entries ->
                _transactions.clear()
                _transactions.addAll(entries.map {
                    Transaction(
                        id = it.id,
                        title = it.title,
                        amountPaise = it.amountPaise,
                        category = it.category,
                        isIncome = it.isIncome,
                        date = formatDate(it.occurredAtMillis),
                        dateMillis = it.occurredAtMillis,
                        note = it.note
                    )
                })
            }
        }
        viewModelScope.launch {
            repository.observeInvestments().collect { entries ->
                _investments.clear()
                _investments.addAll(entries.map {
                    InvestmentContribution(
                        id = it.id,
                        name = it.name,
                        category = it.category,
                        amountPaise = it.amountPaise,
                        date = formatDate(it.investedAtMillis),
                        dateMillis = it.investedAtMillis,
                        note = it.note
                    )
                })
            }
        }
        viewModelScope.launch {
            budgetMonth.flatMapLatest { repository.observeBudgets(it) }.collect { budgets ->
                val limits = budgets.associate { it.categoryKey to it.limitPaise }
                categoryBudgets = limits
                monthBudgetPaise = limits[OVERALL_BUDGET_KEY] ?: 0L
            }
        }
    }

    fun selectMonth(month: YearMonth) {
        val target = month.coerceAtMost(YearMonth.now())
        if (target == selectedMonth) return
        selectedMonth = target
        budgetMonth.value = target.toString()
    }

    fun previousMonth() = selectMonth(selectedMonth.minusMonths(1))
    fun nextMonth() = selectMonth(selectedMonth.plusMonths(1))
    fun goToCurrentMonth() = selectMonth(YearMonth.now())

    fun addTransaction(
        title: String,
        amount: Double,
        category: String,
        isIncome: Boolean,
        occurredAtMillis: Long = System.currentTimeMillis(),
        note: String = ""
    ) {
        val amountPaise = amount.toPaiseOrNull() ?: return
        if (title.isBlank() || amountPaise <= 0L) return
        val entity = MoneyTransactionEntity(
            id = java.util.UUID.randomUUID().toString(),
            title = title.trim(),
            amountPaise = amountPaise,
            category = category.trim().ifBlank { "Other" },
            isIncome = isIncome,
            occurredAtMillis = occurredAtMillis,
            note = note.trim()
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTransaction(entity)
        }
        selectMonth(epochToLocalDate(occurredAtMillis).let(YearMonth::from))
    }

    fun updateTransaction(
        existing: Transaction,
        title: String,
        amount: Double,
        category: String,
        isIncome: Boolean,
        occurredAtMillis: Long = existing.dateMillis,
        note: String = existing.note
    ) {
        val amountPaise = amount.toPaiseOrNull() ?: return
        if (title.isBlank() || amountPaise <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTransaction(
                MoneyTransactionEntity(
                    existing.id,
                    title.trim(),
                    amountPaise,
                    category.trim().ifBlank { "Other" },
                    isIncome,
                    occurredAtMillis,
                    note.trim()
                )
            )
        }
        selectMonth(epochToLocalDate(occurredAtMillis).let(YearMonth::from))
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(id)
        }
    }

    fun addInvestment(
        name: String,
        category: String,
        amount: Double,
        investedAtMillis: Long = System.currentTimeMillis(),
        note: String = ""
    ) {
        val amountPaise = amount.toPaiseOrNull() ?: return
        if (name.isBlank() || amountPaise <= 0L) return
        val entity = InvestmentContributionEntity(
            id = java.util.UUID.randomUUID().toString(),
            name = name.trim(),
            category = category.trim().ifBlank { "Other" },
            amountPaise = amountPaise,
            investedAtMillis = investedAtMillis,
            note = note.trim()
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveInvestment(entity)
        }
        selectMonth(epochToLocalDate(investedAtMillis).let(YearMonth::from))
    }

    fun deleteInvestment(id: String) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteInvestment(id) }
    }

    fun setMonthlyBudget(amount: Double) {
        val amountPaise = amount.toPaiseOrNull() ?: return
        if (amountPaise <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveBudget(
                MonthlyBudgetEntity(
                    monthKey = selectedMonth.toString(),
                    categoryKey = OVERALL_BUDGET_KEY,
                    limitPaise = amountPaise
                )
            )
        }
    }

    fun setCategoryBudget(category: String, amount: Double) {
        val amountPaise = amount.toPaiseOrNull() ?: return
        if (category.isBlank() || amountPaise <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveBudget(
                MonthlyBudgetEntity(
                    monthKey = selectedMonth.toString(),
                    categoryKey = category.trim(),
                    limitPaise = amountPaise
                )
            )
        }
    }

    fun removeCategoryBudget(category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBudget(selectedMonth.toString(), category)
        }
    }

    fun spendingByCategory(): List<CategorySpend> =
        monthTransactions
            .filterNot { it.isIncome }
            .groupBy { it.category }
            .map { (category, entries) ->
                CategorySpend(
                    category = category,
                    amountPaise = entries.sumOf { it.amountPaise },
                    budgetPaise = categoryBudgets[category] ?: 0L
                )
            }
            .sortedByDescending { it.amountPaise }

    /**
     * Categories ordered for fast entry: the two most recent, then the most
     * frequent, then sensible defaults. "Other" always stays last.
     */
    fun suggestedCategories(isIncome: Boolean): List<String> {
        val history = _transactions.filter { it.isIncome == isIncome }
        val recent = history
            .sortedByDescending { it.dateMillis }
            .map { it.category.trim() }
            .filter { it.isNotBlank() }
        val frequent = history
            .groupingBy { it.category.trim() }
            .eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key }
            .filter { it.isNotBlank() }
        val defaults = categoryDefaults(isIncome)
        val ordered = (recent.take(2) + frequent + recent + defaults)
            .filterNot { it == "Other" }
            .distinct()
        return ordered + "Other"
    }

    /** The category that should be selected before the user taps anything. */
    fun defaultCategory(isIncome: Boolean): String =
        suggestedCategories(isIncome).firstOrNull { it != "Other" } ?: "Other"

    fun monthlyTotals(count: Int = 6): List<MonthlyTotal> {
        val end = selectedMonth
        return (count - 1 downTo 0).map { offset ->
            val month = end.minusMonths(offset.toLong())
            val entries = _transactions.filter { epochToLocalDate(it.dateMillis).let(YearMonth::from) == month }
            MonthlyTotal(
                month = month,
                incomePaise = entries.filter { it.isIncome }.sumOf { it.amountPaise },
                expensePaise = entries.filterNot { it.isIncome }.sumOf { it.amountPaise }
            )
        }
    }

    fun lastSevenDaysExpenses(): List<DailySpend> {
        val today = LocalDate.now()
        return (6 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            DailySpend(
                date = day,
                amountPaise = _transactions
                    .filterNot { it.isIncome }
                    .filter { epochToLocalDate(it.dateMillis) == day }
                    .sumOf { it.amountPaise }
            )
        }
    }

    fun dailyAverageExpense(): Long {
        val month = selectedMonth
        val daysElapsed = if (month == YearMonth.now()) LocalDate.now().dayOfMonth else month.lengthOfMonth()
        return if (daysElapsed <= 0) 0L else monthExpensePaise / daysElapsed
    }

    private fun Double.toPaiseOrNull(): Long? =
        runCatching {
            BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2).longValueExact()
        }.getOrNull()

    private fun isCurrentMonth(epochMillis: Long): Boolean =
        YearMonth.from(epochToLocalDate(epochMillis)) == YearMonth.now()

    private fun formatDate(epochMillis: Long): String =
        DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(Date(epochMillis))

    companion object {
        const val OVERALL_BUDGET_KEY = "*"
    }
}

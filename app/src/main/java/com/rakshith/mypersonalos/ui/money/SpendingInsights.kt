package com.rakshith.mypersonalos.ui.money

import com.rakshith.mypersonalos.ui.common.epochToLocalDate
import com.rakshith.mypersonalos.ui.common.formatMoney
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/**
 * Deterministic reading of a month's entries.
 *
 * Everything here is arithmetic over records already on the phone: no model,
 * no network, no stored derived data. The assistant and the Insights tab both
 * use it, so advice and the chart above it can never disagree.
 */
enum class InsightTone { POSITIVE, NEUTRAL, WATCH }

data class MoneyInsight(
    val id: String,
    val title: String,
    val detail: String,
    val tone: InsightTone
)

fun buildSpendingInsights(
    month: YearMonth,
    transactions: List<Transaction>,
    budgetPaise: Long,
    investedPaise: Long,
    today: LocalDate = LocalDate.now()
): List<MoneyInsight> {
    val monthEntries = transactions.filter {
        YearMonth.from(epochToLocalDate(it.dateMillis)) == month
    }
    val expenseEntries = monthEntries.filterNot { it.isIncome }
    val incomePaise = monthEntries.filter { it.isIncome }.sumOf { it.amountPaise }
    val expensePaise = expenseEntries.sumOf { it.amountPaise }
    val insights = mutableListOf<MoneyInsight>()

    if (monthEntries.isEmpty()) {
        return listOf(
            MoneyInsight(
                id = "empty",
                title = "A quiet page",
                detail = "No entries in this month yet. Add one and the reading builds itself.",
                tone = InsightTone.NEUTRAL
            )
        )
    }

    val isCurrentMonth = month == YearMonth.from(today)
    val elapsedDays = if (isCurrentMonth) today.dayOfMonth else month.lengthOfMonth()
    val daysInMonth = month.lengthOfMonth()
    val dailyPace = if (elapsedDays > 0) expensePaise / elapsedDays else 0L
    val projectedPaise = dailyPace * daysInMonth

    if (expensePaise > 0L && budgetPaise > 0L) {
        val remaining = budgetPaise - expensePaise
        when {
            expensePaise > budgetPaise -> insights += MoneyInsight(
                id = "budget-over",
                title = "The limit is already behind you",
                detail = "You have spent ${formatMoney(expensePaise)}, which is " +
                    "${formatMoney(expensePaise - budgetPaise)} beyond the " +
                    "${formatMoney(budgetPaise)} limit for this month.",
                tone = InsightTone.WATCH
            )
            projectedPaise > budgetPaise -> insights += MoneyInsight(
                id = "budget-pace",
                title = "This pace ends above the limit",
                detail = "At ${formatMoney(dailyPace)} a day, the month lands near " +
                    "${formatMoney(projectedPaise)} — about " +
                    "${formatMoney(projectedPaise - budgetPaise)} over the limit.",
                tone = InsightTone.WATCH
            )
            else -> insights += MoneyInsight(
                id = "budget-fine",
                title = "Still inside the limit",
                detail = "${formatMoney(expensePaise)} of ${formatMoney(budgetPaise)} is used, " +
                    "leaving ${formatMoney(remaining)}. At this pace the month closes near " +
                    "${formatMoney(projectedPaise)}.",
                tone = InsightTone.POSITIVE
            )
        }
    } else if (expensePaise > 0L) {
        insights += MoneyInsight(
            id = "budget-none",
            title = "No monthly limit yet",
            detail = "A limit turns these totals into pace guidance. Set one in the Budget tab.",
            tone = InsightTone.NEUTRAL
        )
    }

    if (incomePaise > 0L) {
        val keptPaise = incomePaise - expensePaise - investedPaise
        val keptPercent = ((keptPaise * 100) / incomePaise).toInt()
        insights += when {
            keptPercent >= 20 -> MoneyInsight(
                id = "saving-good",
                title = "You are keeping $keptPercent% of income",
                detail = "${formatMoney(keptPaise)} stayed after spending and investments. " +
                    "A fifth or more is a steady margin.",
                tone = InsightTone.POSITIVE
            )
            keptPercent >= 0 -> MoneyInsight(
                id = "saving-thin",
                title = "The margin is thin",
                detail = "Only $keptPercent% of recorded income is left after spending and " +
                    "investments. One larger expense would erase it.",
                tone = InsightTone.NEUTRAL
            )
            else -> MoneyInsight(
                id = "saving-negative",
                title = "Spending is ahead of income",
                detail = "${formatMoney(-keptPaise)} more went out than came in this month.",
                tone = InsightTone.WATCH
            )
        }
    } else if (expensePaise > 0L) {
        insights += MoneyInsight(
            id = "income-missing",
            title = "No income recorded",
            detail = "Expenses are tracked but income is not, so the month cannot show a true margin.",
            tone = InsightTone.WATCH
        )
    }

    if (expensePaise > 0L) {
        val currentByCategory = expenseEntries.groupBy { it.category }
            .mapValues { (_, entries) -> entries.sumOf { it.amountPaise } }
        val previousMonth = month.minusMonths(1)
        val previousByCategory = transactions
            .filterNot { it.isIncome }
            .filter { YearMonth.from(epochToLocalDate(it.dateMillis)) == previousMonth }
            .groupBy { it.category }
            .mapValues { (_, entries) -> entries.sumOf { it.amountPaise } }

        if (previousByCategory.isNotEmpty()) {
            val biggestMove = currentByCategory
                .map { (category, current) -> Triple(category, current, current - (previousByCategory[category] ?: 0L)) }
                .maxByOrNull { abs(it.third) }
            if (biggestMove != null && abs(biggestMove.third) > expensePaise / 10) {
                val (category, _, change) = biggestMove
                insights += if (change > 0L) {
                    MoneyInsight(
                        id = "category-up",
                        title = "$category is carrying more this month",
                        detail = "It is ${formatMoney(change)} above last month. Worth checking whether " +
                            "that was planned or drift.",
                        tone = InsightTone.WATCH
                    )
                } else {
                    MoneyInsight(
                        id = "category-down",
                        title = "$category eased off",
                        detail = "It is ${formatMoney(-change)} below last month.",
                        tone = InsightTone.POSITIVE
                    )
                }
            }
        }

        val topCategory = currentByCategory.maxByOrNull { it.value }
        if (topCategory != null && expensePaise > 0L) {
            val share = ((topCategory.value * 100) / expensePaise).toInt()
            if (share >= 35) {
                insights += MoneyInsight(
                    id = "category-share",
                    title = "${topCategory.key} is $share% of spending",
                    detail = "${formatMoney(topCategory.value)} of ${formatMoney(expensePaise)}. " +
                        "One category this large decides how the month feels.",
                    tone = InsightTone.NEUTRAL
                )
            }
        }

        val byDay = expenseEntries.groupBy { epochToLocalDate(it.dateMillis) }
            .mapValues { (_, entries) -> entries.sumOf { it.amountPaise } }
        val heaviestDay = byDay.maxByOrNull { it.value }
        if (heaviestDay != null && byDay.size > 1) {
            val share = ((heaviestDay.value * 100) / expensePaise).toInt()
            if (share >= 40) {
                insights += MoneyInsight(
                    id = "day-heavy",
                    title = "One day did the heavy lifting",
                    detail = "${heaviestDay.key.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))} " +
                        "held $share% of the month's spending.",
                    tone = InsightTone.NEUTRAL
                )
            }
        }

        val previousEntries = transactions
            .filterNot { it.isIncome }
            .filter { YearMonth.from(epochToLocalDate(it.dateMillis)) == previousMonth }
        val currentRecurring = expenseEntries.map { it.title.trim().lowercase(Locale.ROOT) to it.amountPaise }.toSet()
        val previousRecurring = previousEntries.map { it.title.trim().lowercase(Locale.ROOT) to it.amountPaise }.toSet()
        val repeated = currentRecurring.intersect(previousRecurring).firstOrNull()
        if (repeated != null) {
            val (name, amount) = repeated
            insights += MoneyInsight(
                id = "recurring",
                title = "Looks like a repeating charge",
                detail = "“${name.replaceFirstChar { it.titlecase(Locale.getDefault()) }}” at " +
                    "${formatMoney(amount)} appears in both months. Confirm it is still wanted.",
                tone = InsightTone.NEUTRAL
            )
        }
    }

    if (investedPaise > 0L) {
        val share = if (incomePaise > 0L) ((investedPaise * 100) / incomePaise).toInt() else null
        insights += MoneyInsight(
            id = "invested",
            title = "Invested ${formatMoney(investedPaise)}",
            detail = if (share != null) "$share% of recorded income went into investments."
            else "Investments are logged separately from spending.",
            tone = InsightTone.POSITIVE
        )
    }

    return insights
        .distinctBy { it.id }
        .sortedBy {
            when (it.tone) {
                InsightTone.WATCH -> 0
                InsightTone.POSITIVE -> 1
                InsightTone.NEUTRAL -> 2
            }
        }
        .take(6)
}

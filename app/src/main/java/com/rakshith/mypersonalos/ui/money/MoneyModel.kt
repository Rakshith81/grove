package com.rakshith.mypersonalos.ui.money

import java.time.LocalDate
import java.time.YearMonth

data class Transaction(
    val id: String,
    val title: String,
    val amountPaise: Long,
    val category: String,
    val isIncome: Boolean,
    val date: String,
    val dateMillis: Long,
    val note: String = ""
) {
    val amount: Double get() = amountPaise / 100.0
}

data class InvestmentContribution(
    val id: String,
    val name: String,
    val category: String,
    val amountPaise: Long,
    val date: String,
    val dateMillis: Long,
    val note: String = ""
) {
    val amount: Double get() = amountPaise / 100.0
}

data class MonthlyTotal(
    val month: YearMonth,
    val incomePaise: Long,
    val expensePaise: Long
) {
    val netPaise: Long get() = incomePaise - expensePaise
}

data class CategorySpend(
    val category: String,
    val amountPaise: Long,
    val budgetPaise: Long = 0L
)

data class DailySpend(
    val date: LocalDate,
    val amountPaise: Long
)

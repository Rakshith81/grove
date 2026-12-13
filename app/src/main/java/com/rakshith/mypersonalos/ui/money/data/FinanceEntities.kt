package com.rakshith.mypersonalos.ui.money.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "money_transactions",
    indices = [Index(value = ["occurredAtMillis"]), Index(value = ["category"])]
)
data class MoneyTransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    /** Paise are stored as an integer to avoid floating-point currency errors. */
    val amountPaise: Long,
    val category: String,
    val isIncome: Boolean,
    val occurredAtMillis: Long,
    val note: String = ""
)

@Entity(
    tableName = "investment_contributions",
    indices = [Index(value = ["investedAtMillis"]), Index(value = ["category"])]
)
data class InvestmentContributionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val amountPaise: Long,
    val investedAtMillis: Long,
    val note: String = ""
)

@Entity(tableName = "monthly_budgets", primaryKeys = ["monthKey", "categoryKey"])
data class MonthlyBudgetEntity(
    val monthKey: String,
    /** "*" means overall monthly budget; otherwise this is a category budget. */
    val categoryKey: String,
    val limitPaise: Long
)

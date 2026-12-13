package com.rakshith.mypersonalos.ui.money.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM money_transactions ORDER BY occurredAtMillis DESC")
    fun observeTransactions(): Flow<List<MoneyTransactionEntity>>

    @Query("SELECT * FROM money_transactions")
    suspend fun getTransactionsForWidget(): List<MoneyTransactionEntity>

    @Query("SELECT * FROM money_transactions")
    suspend fun getAllTransactions(): List<MoneyTransactionEntity>

    @Upsert
    suspend fun upsertTransaction(transaction: MoneyTransactionEntity)

    @Upsert
    suspend fun upsertTransactions(transactions: List<MoneyTransactionEntity>)

    @Query("DELETE FROM money_transactions WHERE id = :id")
    suspend fun deleteTransaction(id: String)

    @Query("DELETE FROM money_transactions")
    suspend fun deleteAllTransactions()

    @Query("SELECT * FROM investment_contributions ORDER BY investedAtMillis DESC")
    fun observeInvestments(): Flow<List<InvestmentContributionEntity>>

    @Query("SELECT * FROM investment_contributions")
    suspend fun getAllInvestments(): List<InvestmentContributionEntity>

    @Upsert
    suspend fun upsertInvestment(investment: InvestmentContributionEntity)

    @Upsert
    suspend fun upsertInvestments(investments: List<InvestmentContributionEntity>)

    @Query("DELETE FROM investment_contributions WHERE id = :id")
    suspend fun deleteInvestment(id: String)

    @Query("DELETE FROM investment_contributions")
    suspend fun deleteAllInvestments()

    @Query("SELECT * FROM monthly_budgets WHERE monthKey = :monthKey")
    fun observeBudgets(monthKey: String): Flow<List<MonthlyBudgetEntity>>

    @Query("SELECT * FROM monthly_budgets")
    suspend fun getAllBudgets(): List<MonthlyBudgetEntity>

    @Upsert
    suspend fun upsertBudget(budget: MonthlyBudgetEntity)

    @Upsert
    suspend fun upsertBudgets(budgets: List<MonthlyBudgetEntity>)

    @Query("DELETE FROM monthly_budgets WHERE monthKey = :monthKey AND categoryKey = :categoryKey")
    suspend fun deleteBudget(monthKey: String, categoryKey: String)

    @Query("DELETE FROM monthly_budgets")
    suspend fun deleteAllBudgets()

    /** Replace every finance row inside one transaction when a backup is restored. */
    @Transaction
    suspend fun replaceAll(
        transactions: List<MoneyTransactionEntity>,
        investments: List<InvestmentContributionEntity>,
        budgets: List<MonthlyBudgetEntity>
    ) {
        deleteAllTransactions()
        deleteAllInvestments()
        deleteAllBudgets()
        upsertTransactions(transactions)
        upsertInvestments(investments)
        upsertBudgets(budgets)
    }
}

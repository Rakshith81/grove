package com.rakshith.mypersonalos.ui.money.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val dao: FinanceDao) {
    fun observeTransactions(): Flow<List<MoneyTransactionEntity>> = dao.observeTransactions()
    suspend fun saveTransaction(transaction: MoneyTransactionEntity) = dao.upsertTransaction(transaction)
    suspend fun deleteTransaction(id: String) = dao.deleteTransaction(id)

    fun observeInvestments(): Flow<List<InvestmentContributionEntity>> = dao.observeInvestments()
    suspend fun saveInvestment(investment: InvestmentContributionEntity) = dao.upsertInvestment(investment)
    suspend fun deleteInvestment(id: String) = dao.deleteInvestment(id)

    fun observeBudgets(monthKey: String): Flow<List<MonthlyBudgetEntity>> = dao.observeBudgets(monthKey)
    suspend fun saveBudget(budget: MonthlyBudgetEntity) = dao.upsertBudget(budget)
    suspend fun deleteBudget(monthKey: String, categoryKey: String) = dao.deleteBudget(monthKey, categoryKey)
}

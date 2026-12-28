package com.example.financeapp.data

import com.example.financeapp.util.Dates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

/** Единая точка доступа к данным. ViewModel'и ничего не знают о Room. */
class FinanceRepository(db: AppDatabase) {
    val incomes = db.incomeDao()
    val expenses = db.expenseDao()
    val accounts = db.accountDao()
    val goals = db.goalDao()
    val budgets = db.budgetDao()

    /** Счета; эмитит заново при каждом обновлении курсов, чтобы пересчитались итоги. */
    val accountsWithRates: Flow<List<Account>> =
        combine(accounts.observeAll(), CurrencyRates.updatedAt) { list, _ -> list }

    /** Лимиты + траты за текущий месяц по каждой категории (считается на Dispatchers.Default). */
    val budgetItems: Flow<List<BudgetItem>> =
        combine(budgets.observeAll(), expenses.observeAll()) { budgets, expenses ->
            val from = Dates.monthStart(0)
            val to = Dates.monthStart(1)
            budgets.map { budget ->
                val spent = expenses
                    .filter { it.category == budget.category && it.dueDate in from until to }
                    .sumOf { it.amount }
                BudgetItem(budget, spent)
            }
        }.flowOn(Dispatchers.Default)
}

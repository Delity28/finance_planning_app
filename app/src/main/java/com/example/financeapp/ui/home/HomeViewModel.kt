package com.example.financeapp.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.CurrencyRates
import com.example.financeapp.data.Goal
import com.example.financeapp.data.PlannedExpense
import com.example.financeapp.util.Fmt

/** Главная: сводка по всем остальным разделам. */
class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = getApplication<FinanceApp>().repository

    private val accounts = repo.accountsWithRates.asLiveData() // пересчёт при обновлении курсов
    private val incomes = repo.incomes.observeAll().asLiveData()
    private val expenses = repo.expenses.observeAll().asLiveData()
    private val goals = repo.goals.observeAll().asLiveData()
    private val budgetItems = repo.budgetItems.asLiveData()

    val totalBalance: LiveData<Double> =
        accounts.map { l -> l.sumOf { CurrencyRates.toBase(it.balance, it.currency) } }
    val savings: LiveData<Double> =
        accounts.map { l -> l.filter { it.savings }.sumOf { CurrencyRates.toBase(it.balance, it.currency) } }

    val monthlyIncome: LiveData<Double> = incomes.map { l -> l.sumOf { it.amount } }
    val unpaidTotal: LiveData<Double> = expenses.map { l -> l.filter { !it.paid }.sumOf { it.amount } }
    val nextExpense: LiveData<PlannedExpense?> =
        expenses.map { l -> l.filter { !it.paid }.minByOrNull { it.dueDate } }

    val budgetLimit: LiveData<Double> = budgetItems.map { l -> l.sumOf { it.budget.limitAmount } }
    val budgetSpent: LiveData<Double> = budgetItems.map { l -> l.sumOf { it.spent } }
    val budgetPercent: LiveData<Int> = budgetItems.map { l ->
        Fmt.percent(l.sumOf { it.spent }, l.sumOf { it.budget.limitAmount })
    }

    /** Ближайшая по сроку цель, которая ещё не достигнута. */
    val topGoal: LiveData<Goal?> = goals.map { l -> l.firstOrNull { it.saved < it.target } }
}

package com.example.financeapp.ui.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.Budget
import com.example.financeapp.data.BudgetItem
import kotlinx.coroutines.launch

class BudgetViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = getApplication<FinanceApp>().repository

    val items: LiveData<List<BudgetItem>> = repo.budgetItems.asLiveData()
    val totalLimit: LiveData<Double> = items.map { l -> l.sumOf { it.budget.limitAmount } }
    val totalSpent: LiveData<Double> = items.map { l -> l.sumOf { it.spent } }
    val listEmpty: LiveData<Boolean> = items.map { it.isEmpty() }

    fun save(item: Budget) = viewModelScope.launch { repo.budgets.upsert(item) }
    fun delete(item: Budget) = viewModelScope.launch { repo.budgets.delete(item) }
}

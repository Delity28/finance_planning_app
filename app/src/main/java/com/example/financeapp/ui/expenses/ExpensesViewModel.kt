package com.example.financeapp.ui.expenses

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.PlannedExpense
import kotlinx.coroutines.launch

class ExpensesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = getApplication<FinanceApp>().repository.expenses

    val expenses: LiveData<List<PlannedExpense>> = dao.observeAll().asLiveData()
    val total: LiveData<Double> = expenses.map { list -> list.filter { !it.paid }.sumOf { it.amount } }
    val listEmpty: LiveData<Boolean> = expenses.map { it.isEmpty() }

    fun save(item: PlannedExpense) = viewModelScope.launch { dao.upsert(item) }
    fun delete(item: PlannedExpense) = viewModelScope.launch { dao.delete(item) }
}

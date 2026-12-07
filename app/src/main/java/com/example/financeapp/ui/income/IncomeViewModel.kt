package com.example.financeapp.ui.income

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.IncomeSource
import kotlinx.coroutines.launch

class IncomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = getApplication<FinanceApp>().repository.incomes

    val sources: LiveData<List<IncomeSource>> = dao.observeAll().asLiveData()
    val total: LiveData<Double> = sources.map { list -> list.sumOf { it.amount } }
    val listEmpty: LiveData<Boolean> = sources.map { it.isEmpty() }

    fun save(item: IncomeSource) = viewModelScope.launch { dao.upsert(item) }
    fun delete(item: IncomeSource) = viewModelScope.launch { dao.delete(item) }
}

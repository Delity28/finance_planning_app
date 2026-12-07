package com.example.financeapp.ui.goals

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.Goal
import kotlinx.coroutines.launch

class GoalsViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = getApplication<FinanceApp>().repository.goals

    val goals: LiveData<List<Goal>> = dao.observeAll().asLiveData()
    val totalSaved: LiveData<Double> = goals.map { l -> l.sumOf { it.saved } }
    val totalTarget: LiveData<Double> = goals.map { l -> l.sumOf { it.target } }
    val listEmpty: LiveData<Boolean> = goals.map { it.isEmpty() }

    fun save(item: Goal) = viewModelScope.launch { dao.upsert(item) }
    fun delete(item: Goal) = viewModelScope.launch { dao.delete(item) }
}

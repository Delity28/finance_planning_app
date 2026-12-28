package com.example.financeapp.ui.accounts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.Account
import com.example.financeapp.data.CurrencyRates
import kotlinx.coroutines.launch

class AccountsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = getApplication<FinanceApp>().repository
    private val dao = repo.accounts

    val accounts: LiveData<List<Account>> = dao.observeAll().asLiveData()

    // итоги пересчитываются и при обновлении курсов
    private val converted = repo.accountsWithRates.asLiveData()
    val total: LiveData<Double> = converted.map { l -> l.sumOf { CurrencyRates.toBase(it.balance, it.currency) } }
    val savingsTotal: LiveData<Double> = converted.map { l ->
        l.filter { it.savings }.sumOf { CurrencyRates.toBase(it.balance, it.currency) }
    }
    val listEmpty: LiveData<Boolean> = accounts.map { it.isEmpty() }

    fun save(item: Account) = viewModelScope.launch { dao.upsert(item) }
    fun delete(item: Account) = viewModelScope.launch { dao.delete(item) }
}

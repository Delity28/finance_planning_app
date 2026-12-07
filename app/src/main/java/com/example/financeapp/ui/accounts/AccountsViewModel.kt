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
    private val dao = getApplication<FinanceApp>().repository.accounts

    val accounts: LiveData<List<Account>> = dao.observeAll().asLiveData()
    val total: LiveData<Double> = accounts.map { l -> l.sumOf { CurrencyRates.toBase(it.balance, it.currency) } }
    val savingsTotal: LiveData<Double> = accounts.map { l ->
        l.filter { it.savings }.sumOf { CurrencyRates.toBase(it.balance, it.currency) }
    }
    val listEmpty: LiveData<Boolean> = accounts.map { it.isEmpty() }

    fun save(item: Account) = viewModelScope.launch { dao.upsert(item) }
    fun delete(item: Account) = viewModelScope.launch { dao.delete(item) }
}

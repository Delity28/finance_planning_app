package com.example.financeapp.ui.forecast

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.financeapp.FinanceApp
import com.example.financeapp.data.CurrencyRates
import com.example.financeapp.util.Dates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ForecastMonth(val label: String, val income: Double, val expenses: Double, val balance: Double)

/**
 * Прогноз баланса на [HORIZON] месяцев:
 * текущий баланс + ежемесячные доходы − неоплаченные плановые расходы, попадающие в месяц.
 * Просроченные неоплаченные расходы относятся к первому месяцу.
 * Расчёт идёт на Dispatchers.Default и пересчитывается при любом изменении данных или курсов.
 */
class ForecastViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = getApplication<FinanceApp>().repository

    val months: LiveData<List<ForecastMonth>> = combine(
        repo.accountsWithRates, repo.incomes.observeAll(), repo.expenses.observeAll()
    ) { accounts, incomes, expenses ->
        val monthlyIncome = incomes.sumOf { it.amount }
        var balance = accounts.sumOf { CurrencyRates.toBase(it.balance, it.currency) }
        val unpaid = expenses.filter { !it.paid }
        val labelFormat = SimpleDateFormat("LLLL yyyy", Locale("ru", "RU"))

        (0 until HORIZON).map { k ->
            val from = if (k == 0) Long.MIN_VALUE else Dates.monthStart(k)
            val to = Dates.monthStart(k + 1)
            val spend = unpaid.filter { it.dueDate in from until to }.sumOf { it.amount }
            balance += monthlyIncome - spend
            val label = labelFormat.format(Date(Dates.monthStart(k)))
                .replaceFirstChar { it.uppercase() }
            ForecastMonth(label, monthlyIncome, spend, balance)
        }
    }.flowOn(Dispatchers.Default).asLiveData()

    private companion object {
        const val HORIZON = 6
    }
}

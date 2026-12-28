package com.example.financeapp.ui.analytics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import com.example.financeapp.FinanceApp
import com.example.financeapp.util.Dates
import com.example.financeapp.util.Fmt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

data class CategoryStat(val category: String, val amount: Double, val percent: Int)

data class AnalyticsState(val income: Double, val expenses: Double, val stats: List<CategoryStat>) {
    val net: Double get() = income - expenses
}

/** Аналитика за текущий месяц: доходы vs расходы и структура расходов по категориям. */
class AnalyticsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = getApplication<FinanceApp>().repository

    val state: LiveData<AnalyticsState> =
        combine(repo.incomes.observeAll(), repo.expenses.observeAll()) { incomes, expenses ->
            val from = Dates.monthStart(0)
            val to = Dates.monthStart(1)
            val month = expenses.filter { it.dueDate in from until to }
            val total = month.sumOf { it.amount }
            val stats = month.groupBy { it.category }
                .map { (cat, list) ->
                    val sum = list.sumOf { it.amount }
                    CategoryStat(cat, sum, Fmt.percent(sum, total))
                }
                .sortedByDescending { it.amount }
            AnalyticsState(incomes.sumOf { it.amount }, total, stats)
        }.flowOn(Dispatchers.Default) // агрегация не на главном потоке
            .asLiveData()

    val stats: LiveData<List<CategoryStat>> = state.map { it.stats }
    val listEmpty: LiveData<Boolean> = state.map { it.stats.isEmpty() }
}

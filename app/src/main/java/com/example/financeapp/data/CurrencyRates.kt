package com.example.financeapp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Актуальные курсы в памяти. Сначала — локальные приблизительные значения,
 * затем их заменяют кэш и данные из сети (см. [RatesRepository]).
 */
object CurrencyRates {
    const val BASE = "RUB"

    val supported = listOf("RUB", "USD", "EUR", "CNY", "GBP", "KZT")

    // сколько рублей стоит 1 единица валюты
    @Volatile
    private var rubPerUnit: Map<String, Double> = mapOf(
        "RUB" to 1.0, "USD" to 90.0, "EUR" to 98.0,
        "CNY" to 12.5, "GBP" to 115.0, "KZT" to 0.19
    )

    private val _updatedAt = MutableStateFlow(0L)
    /** Время последнего обновления курсов (0 — используются встроенные). Подписчики пересчитывают суммы. */
    val updatedAt: StateFlow<Long> = _updatedAt

    fun update(newRates: Map<String, Double>, timestamp: Long) {
        rubPerUnit = rubPerUnit + newRates
        _updatedAt.value = timestamp
    }

    fun convert(amount: Double, from: String, to: String): Double {
        val f = rubPerUnit[from] ?: return amount
        val t = rubPerUnit[to] ?: return amount
        return amount * f / t
    }

    fun toBase(amount: Double, from: String): Double = convert(amount, from, BASE)
}

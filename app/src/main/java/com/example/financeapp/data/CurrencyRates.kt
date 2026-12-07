package com.example.financeapp.data

/**
 * Курсы валют.
 * достаточно реализовать [refreshFromNetwork] и вызвать [update].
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

    fun update(newRates: Map<String, Double>) {
        rubPerUnit = rubPerUnit + newRates
    }

    fun convert(amount: Double, from: String, to: String): Double {
        val f = rubPerUnit[from] ?: return amount
        val t = rubPerUnit[to] ?: return amount
        return amount * f / t
    }

    fun toBase(amount: Double, from: String): Double = convert(amount, from, BASE)

    /** TODO: запрос к API валютных курсов. true — курсы обновлены.  Пока что не доделал*/
    suspend fun refreshFromNetwork(): Boolean = false
}

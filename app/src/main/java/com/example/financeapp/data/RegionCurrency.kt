package com.example.financeapp.data

/** Регион из настроек → базовая валюта сетевого запроса. */
object RegionCurrency {
    private val euro = "DE FR IT ES NL BE AT PT IE FI GR".split(" ")
    private val map: Map<String, String> = buildMap {
        put("RU", "RUB"); put("US", "USD"); put("GB", "GBP"); put("CN", "CNY"); put("KZ", "KZT")
        euro.forEach { put(it, "EUR") }
    }

    fun forRegion(code: String): String? = map[code.trim().uppercase()]
}

package com.example.financeapp.data

import com.example.financeapp.data.remote.RatesApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RatesRepository(private val api: RatesApi, private val settings: SettingsStore) {

    /** Читает кэш курсов с диска (быстро, без сети). */
    suspend fun loadCache() = withContext(Dispatchers.IO) {
        val map = settings.ratesCache.split(";")
            .mapNotNull { it.split("=").takeIf { p -> p.size == 2 } }
            .mapNotNull { (k, v) -> v.toDoubleOrNull()?.let { k to it } }
            .toMap()
        if (map.isNotEmpty()) CurrencyRates.update(map, settings.ratesTimestamp)
    }

    fun isStale(): Boolean = System.currentTimeMillis() - settings.ratesTimestamp > STALE_MS

    /** Запрос в сеть на IO-диспетчере. true — курсы обновлены и сохранены в кэш. */
    suspend fun refresh(): Boolean = withContext(Dispatchers.IO) {
        try {
            val base = RegionCurrency.forRegion(settings.region) ?: CurrencyRates.BASE
            val response = api.latest(base)
            val rates = response.rates
            if (response.result != "success" || rates == null) return@withContext false
            val rub = rates[CurrencyRates.BASE] ?: return@withContext false
            // 1 единица валюты c в рублях = rates[RUB] / rates[c]
            val rubPerUnit = CurrencyRates.supported
                .mapNotNull { c -> rates[c]?.takeIf { it > 0 }?.let { c to rub / it } }
                .toMap()
            val now = System.currentTimeMillis()
            settings.ratesCache = rubPerUnit.entries.joinToString(";") { "${it.key}=${it.value}" }
            settings.ratesTimestamp = now
            CurrencyRates.update(rubPerUnit, now)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false // нет сети, таймаут, HTTP-ошибка, битый JSON
        }
    }

    private companion object {
        const val STALE_MS = 6 * 60 * 60 * 1000L
    }
}

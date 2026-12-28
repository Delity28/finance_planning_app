package com.example.financeapp.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var themeMode: Int
        get() = prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) = prefs.edit { putInt(KEY_THEME, value) }

    /** Код страны; влияет только на сетевой запрос курсов. */
    var region: String
        get() = prefs.getString(KEY_REGION, "RU") ?: "RU"
        set(value) = prefs.edit { putString(KEY_REGION, value) }

    /** Кэш курсов вида "USD=90.1;EUR=98.0" и время его получения. */
    var ratesCache: String
        get() = prefs.getString(KEY_RATES, "") ?: ""
        set(value) = prefs.edit { putString(KEY_RATES, value) }

    var ratesTimestamp: Long
        get() = prefs.getLong(KEY_RATES_TS, 0L)
        set(value) = prefs.edit { putLong(KEY_RATES_TS, value) }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_REGION = "region"
        const val KEY_RATES = "rates_cache"
        const val KEY_RATES_TS = "rates_ts"
    }
}

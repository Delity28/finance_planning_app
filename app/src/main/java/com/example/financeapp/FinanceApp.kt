package com.example.financeapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.financeapp.data.AppDatabase
import com.example.financeapp.data.FinanceRepository
import com.example.financeapp.data.SettingsStore

class FinanceApp : Application() {

    val database by lazy { AppDatabase.create(this) }
    val repository by lazy { FinanceRepository(database) }
    val settings by lazy { SettingsStore(this) }

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(settings.themeMode)
    }
}

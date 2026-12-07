package com.example.financeapp.ui.settings

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.financeapp.FinanceApp

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val store = getApplication<FinanceApp>().settings

    private val _themeMode = MutableLiveData(store.themeMode)
    val themeMode: LiveData<Int> = _themeMode

    fun setThemeMode(mode: Int) {
        if (mode == store.themeMode) return
        store.themeMode = mode
        _themeMode.value = mode
        AppCompatDelegate.setDefaultNightMode(mode) // пересоздаст Activity с новой темой
    }
}

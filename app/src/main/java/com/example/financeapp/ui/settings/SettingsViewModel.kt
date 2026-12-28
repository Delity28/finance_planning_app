package com.example.financeapp.ui.settings

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.financeapp.FinanceApp
import com.example.financeapp.R
import com.example.financeapp.data.RegionCurrency
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val store = getApplication<FinanceApp>().settings
    private val ratesRepository = getApplication<FinanceApp>().ratesRepository

    private val _themeMode = MutableLiveData(store.themeMode)
    val themeMode: LiveData<Int> = _themeMode

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    val region: String get() = store.region

    fun setThemeMode(mode: Int) {
        if (mode == store.themeMode) return
        store.themeMode = mode
        _themeMode.value = mode
        AppCompatDelegate.setDefaultNightMode(mode) // пересоздаст Activity с новой темой
    }

    /** Сохраняет регион и сразу перезапрашивает курсы. [onDone] получает id строки-сообщения. */
    fun saveRegion(input: String, onDone: (Int) -> Unit) {
        val code = input.trim().uppercase()
        if (RegionCurrency.forRegion(code) == null) {
            onDone(R.string.settings_region_unknown)
            return
        }
        store.region = code
        viewModelScope.launch {
            _loading.value = true
            val ok = try {
                ratesRepository.refresh()
            } finally {
                _loading.value = false
            }
            onDone(if (ok) R.string.settings_region_saved else R.string.converter_refresh_failed)
        }
    }
}

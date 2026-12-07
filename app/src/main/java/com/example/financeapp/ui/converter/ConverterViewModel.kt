package com.example.financeapp.ui.converter

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.financeapp.R
import com.example.financeapp.data.CurrencyRates
import com.example.financeapp.util.Fmt
import kotlinx.coroutines.launch

class ConverterViewModel(app: Application) : AndroidViewModel(app) {

    val currencies: List<String> = CurrencyRates.supported

    val amount = MutableLiveData("1")
    val from = MutableLiveData("USD")
    val to = MutableLiveData("RUB")

    val result = MediatorLiveData<String>()
    private val _rateInfo = MutableLiveData<String>()
    val rateInfo: LiveData<String> = _rateInfo

    init {
        result.addSource(amount) { recalculate() }
        result.addSource(from) { recalculate() }
        result.addSource(to) { recalculate() }
        // <<include>> «Конвертировать валюты» → «Обновлять курсы валют»
        refreshRates()
    }

    private fun recalculate() {
        val f = from.value ?: return
        val t = to.value ?: return
        val value = amount.value?.replace(',', '.')?.toDoubleOrNull()
        result.value = if (value == null) "—" else Fmt.moneyIn(CurrencyRates.convert(value, f, t), t)
        _rateInfo.value = getApplication<Application>()
            .getString(R.string.converter_rate_fmt, f, Fmt.rate(CurrencyRates.convert(1.0, f, t)), t)
    }

    fun swap() {
        val f = from.value
        from.value = to.value
        to.value = f
    }

    /** Загрузка курсов из сети (пока заглушка). [onDone] получает true, если курсы обновились. */
    fun refreshRates(onDone: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val ok = CurrencyRates.refreshFromNetwork()
            if (ok) recalculate()
            onDone?.invoke(ok)
        }
    }
}

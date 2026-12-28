package com.example.financeapp.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

/** Форматтеры, которые вызываются прямо из data binding выражений: @{Fmt.money(item.amount)} */
object Fmt {
    private val ru = Locale("ru", "RU")

    private val moneyFormat get() = NumberFormat.getNumberInstance(ru).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    private val rateFormat get() = NumberFormat.getNumberInstance(ru).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 4
    }
    private val dateFormat get() = SimpleDateFormat("d MMM yyyy", ru)
    private val dateTimeFormat get() = SimpleDateFormat("d MMM, HH:mm", ru)

    @JvmStatic fun money(value: Double): String = moneyFormat.format(value) + " ₽"

    @JvmStatic fun moneyIn(value: Double, currency: String): String =
        moneyFormat.format(value) + " " + currency

    @JvmStatic fun rate(value: Double): String = rateFormat.format(value)

    @JvmStatic fun dateTime(millis: Long): String = dateTimeFormat.format(Date(millis))

    @JvmStatic fun date(millis: Long): String = dateFormat.format(Date(millis))

    @JvmStatic fun percent(part: Double, total: Double): Int =
        if (total <= 0) 0 else min(100, (part / total * 100).toInt())

    /** Число для подстановки в поле ввода: 1500.0 -> "1500", 12.5 -> "12.5" */
    @JvmStatic fun plain(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}

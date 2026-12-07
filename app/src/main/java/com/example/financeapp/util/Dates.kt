package com.example.financeapp.util

import java.util.Calendar

object Dates {
    /** Начало месяца (локальное время) со сдвигом [offset] месяцев от текущего. */
    fun monthStart(offset: Int = 0): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.DAY_OF_MONTH, 1)
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        c.add(Calendar.MONTH, offset)
        return c.timeInMillis
    }
}

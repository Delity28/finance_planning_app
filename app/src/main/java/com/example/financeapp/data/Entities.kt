package com.example.financeapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Источник дохода (ежемесячная сумма). */
@Entity(tableName = "income_sources")
data class IncomeSource(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Double
)

/** Планируемый расход. */
@Entity(tableName = "planned_expenses")
data class PlannedExpense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val dueDate: Long,
    val paid: Boolean = false
)

/** Счёт или накопление. */
@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val balance: Double,
    val currency: String = "RUB",
    val savings: Boolean = false
)

/** Финансовая цель. */
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val target: Double,
    val saved: Double,
    val deadline: Long
)

/** Лимит бюджета на категорию (на месяц). */
@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val limitAmount: Double
)

/** Бюджет + сколько уже потрачено в текущем месяце (считается, в БД не хранится). */
data class BudgetItem(val budget: Budget, val spent: Double) {
    val over: Boolean get() = spent > budget.limitAmount
}

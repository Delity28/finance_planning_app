package com.example.financeapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Query("SELECT * FROM income_sources ORDER BY name")
    fun observeAll(): Flow<List<IncomeSource>>
    @Upsert suspend fun upsert(item: IncomeSource)
    @Delete suspend fun delete(item: IncomeSource)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM planned_expenses ORDER BY paid, dueDate")
    fun observeAll(): Flow<List<PlannedExpense>>
    @Upsert suspend fun upsert(item: PlannedExpense)
    @Delete suspend fun delete(item: PlannedExpense)
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY savings, name")
    fun observeAll(): Flow<List<Account>>
    @Upsert suspend fun upsert(item: Account)
    @Delete suspend fun delete(item: Account)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY deadline")
    fun observeAll(): Flow<List<Goal>>
    @Upsert suspend fun upsert(item: Goal)
    @Delete suspend fun delete(item: Goal)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets ORDER BY category")
    fun observeAll(): Flow<List<Budget>>
    @Upsert suspend fun upsert(item: Budget)
    @Delete suspend fun delete(item: Budget)
}

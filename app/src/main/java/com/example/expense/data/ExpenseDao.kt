package com.example.expense.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: Expense)

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpensesFlow(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    suspend fun getExpensesBetween(start: Long, end: Long): List<Expense>

    @Query("SELECT * FROM expenses WHERE groupName = :group ORDER BY date DESC")
    suspend fun getExpensesForGroup(group: String): List<Expense>
}

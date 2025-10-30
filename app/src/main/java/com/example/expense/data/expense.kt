package com.example.expense.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.Date

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName: String,
    val groupName: String?,    // null for personal expenses
    val description: String,
    val amount: Double,
    val type: String,          // "Income" or "Expense"
    val date: Date
)

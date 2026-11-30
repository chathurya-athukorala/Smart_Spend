package com.example.spendwise.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "budgets", indices = [Index(value = ["category", "month"], unique = true)])
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val month: String,        // 2026-11
    val limitAmount: Double
)
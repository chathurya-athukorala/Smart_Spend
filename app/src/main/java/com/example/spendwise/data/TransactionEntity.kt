package com.example.spendwise.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,      // "income" හෝ "expense"
    val amount: Double,
    val category: String,  // Food, Transport, Bills, Fun, Other
    val date: String,      // 2026-11-15
    val note: String
)
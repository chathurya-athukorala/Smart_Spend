package com.example.spendwise.data

import android.content.Context
import androidx.room.*

@Database(entities = [TransactionEntity::class, BudgetEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "spendwise.db")
                    .build().also { INSTANCE = it }
            }
    }
}
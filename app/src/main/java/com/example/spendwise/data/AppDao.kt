package com.example.spendwise.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(
    val category: String,
    val total: Double
)

@Dao
interface AppDao {
    @Insert
    suspend fun insertTransaction(t: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(t: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(CASE WHEN type='income' THEN amount ELSE -amount END), 0) FROM transactions")
    fun getBalance(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setBudget(b: BudgetEntity)

    @Query("SELECT * FROM budgets WHERE month = :month")
    fun getBudgets(month: String): Flow<List<BudgetEntity>>

    @Query(
        "SELECT category, SUM(amount) AS total FROM transactions " +
                "WHERE type = 'expense' AND date LIKE :monthPrefix GROUP BY category"
    )
    fun getCategoryTotals(monthPrefix: String): Flow<List<CategoryTotal>>
}
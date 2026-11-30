package com.example.spendwise

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.AppDatabase
import com.example.spendwise.data.BudgetEntity
import com.example.spendwise.data.TransactionEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()

    // මේ මාසය, උදා: "2026-11"
    private val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    val transactions = dao.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val balance = dao.getBalance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val budgets = dao.getBudgets(month)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryTotals = dao.getCategoryTotals("$month%")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTransaction(t: TransactionEntity) = viewModelScope.launch { dao.insertTransaction(t) }
    fun deleteTransaction(t: TransactionEntity) = viewModelScope.launch { dao.deleteTransaction(t) }

    fun setBudget(category: String, limit: Double) = viewModelScope.launch {
        dao.setBudget(BudgetEntity(category = category, month = month, limitAmount = limit))
    }
}
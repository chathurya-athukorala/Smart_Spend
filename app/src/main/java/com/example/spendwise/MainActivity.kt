package com.example.spendwise

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spendwise.ui.theme.SpendWiseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }

            // 0 = Auto (phone එකේ theme එක), 1 = Light, 2 = Dark
            var themeMode by remember { mutableIntStateOf(prefs.getInt("theme_mode", 0)) }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                1 -> false
                2 -> true
                else -> systemDark
            }

            SpendWiseTheme(darkTheme = darkTheme) {
                val vm: MainViewModel = viewModel()
                val balance by vm.balance.collectAsState()
                val list by vm.transactions.collectAsState()
                val budgets by vm.budgets.collectAsState()
                val totals by vm.categoryTotals.collectAsState()

                var tab by remember { mutableIntStateOf(0) }
                var alertMessage by remember { mutableStateOf<String?>(null) }
                val names = listOf("Home", "Add", "Budget", "Stats", "Goals")
                val icons = listOf("🏠", "➕", "💰", "📊", "🎯")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            names.forEachIndexed { i, name ->
                                NavigationBarItem(
                                    selected = tab == i,
                                    onClick = { tab = i },
                                    icon = { Text(icons[i]) },
                                    label = { Text(name) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Column(Modifier.padding(innerPadding)) {
                        // Theme toggle button එක
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                themeMode = (themeMode + 1) % 3
                                prefs.edit().putInt("theme_mode", themeMode).apply()
                            }) {
                                Text(
                                    when (themeMode) {
                                        1 -> "☀️ Light"
                                        2 -> "🌙 Dark"
                                        else -> "⚙️ Auto"
                                    }
                                )
                            }
                        }

                        Box(Modifier.weight(1f)) {
                            when (tab) {
                                0 -> HomeScreen(
                                    balance = balance,
                                    transactions = list,
                                    onDelete = { vm.deleteTransaction(it) }
                                )
                                1 -> AddTransactionScreen(
                                    onSave = { t ->
                                        vm.addTransaction(t)
                                        if (t.type == "expense") {
                                            val limit = budgets.find { it.category == t.category }?.limitAmount
                                            if (limit != null && limit > 0) {
                                                val spent = (totals.find { it.category == t.category }?.total ?: 0.0) + t.amount
                                                val pct = (spent / limit * 100).toInt()
                                                if (pct >= 100) {
                                                    alertMessage = "⚠ ${t.category} budget exceeded ($pct%)"
                                                } else if (pct >= 80) {
                                                    alertMessage = "${t.category} budget is at $pct%"
                                                }
                                            }
                                        }
                                        tab = 0
                                    }
                                )

                                2 -> BudgetScreen(
                                    budgets = budgets,
                                    totals = totals,
                                    onSetBudget = { cat, limit -> vm.setBudget(cat, limit) }
                                )

                                3 -> StatsScreen(
                                    transactions = list,
                                    categoryTotals = totals
                                )

                                4 -> SavingsGoalScreen()
                            }
                        }
                    }
                }

                alertMessage?.let { msg ->
                    AlertDialog(
                        onDismissRequest = { alertMessage = null },
                        title = { Text("Budget alert") },
                        text = { Text(msg) },
                        confirmButton = {
                            TextButton(onClick = { alertMessage = null }) { Text("OK") }
                        }
                    )
                }
            }
        }
    }
}
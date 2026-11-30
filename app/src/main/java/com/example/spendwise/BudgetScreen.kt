package com.example.spendwise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.spendwise.data.BudgetEntity
import com.example.spendwise.data.CategoryTotal
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun BudgetScreen(
    budgets: List<BudgetEntity>,
    totals: List<CategoryTotal>,
    onSetBudget: (String, Double) -> Unit
) {
    val categories = listOf("Food", "Transport", "Bills", "Fun", "Other")
    var editing by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Monthly Budget", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(categories) { cat ->
                val limit = budgets.find { it.category == cat }?.limitAmount ?: 0.0
                val spent = totals.find { it.category == cat }?.total ?: 0.0
                val ratio = if (limit > 0) (spent / limit).toFloat() else 0f
                val barColor = when {
                    ratio > 1f -> Color(0xFFC0392B)      // රතු
                    ratio >= 0.8f -> Color(0xFFE67E22)   // තැඹිලි
                    else -> Color(0xFF2E8B57)            // කොළ
                }

                Column(Modifier.padding(vertical = 8.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${categoryEmoji(cat)}  $cat", style = MaterialTheme.typography.bodyLarge)
                        Text(if (limit > 0) "${(ratio * 100).toInt()}%" else "No budget")
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { ratio.coerceIn(0f, 1f) },
                        color = barColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Spent Rs. ${"%,.0f".format(spent)} of Rs. ${"%,.0f".format(limit)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = {
                            editing = cat
                            input = if (limit > 0) limit.toInt().toString() else ""
                        }) { Text("Set") }
                    }
                    if (limit > 0 && ratio > 1f) {
                        Text("⚠ Over budget!", color = Color(0xFFC0392B))
                    }
                }
                HorizontalDivider()
            }
        }
    }

    editing?.let { cat ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Set budget for $cat") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = cleanAmount(it) },
                    label = { Text("Monthly limit (LKR)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = ThousandsTransformation()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = input.toDoubleOrNull()
                    if (v != null && v > 0) {
                        onSetBudget(cat, v)
                        editing = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text("Cancel") }
            }
        )
    }
}
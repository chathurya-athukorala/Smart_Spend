package com.example.spendwise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.spendwise.data.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

private val expenseCategories = listOf("Food", "Transport", "Bills", "Fun", "Other")
private val incomeCategories = listOf("Allowance", "Salary", "Freelance", "Gift", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(onSave: (TransactionEntity) -> Unit) {
    var type by remember { mutableStateOf("expense") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(expenseCategories[0]) }
    var note by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var date by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var showPicker by remember { mutableStateOf(false) }

    val categories = if (type == "income") incomeCategories else expenseCategories

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = type == "expense",
                onClick = { type = "expense"; category = expenseCategories[0] },
                label = { Text("Expense") }
            )
            FilterChip(
                selected = type == "income",
                onClick = { type = "income"; category = incomeCategories[0] },
                label = { Text("Income") }
            )
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = cleanAmount(it) },
            label = { Text("Amount (LKR)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            visualTransformation = ThousandsTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = category, onValueChange = {}, readOnly = true,
                label = { Text(if (type == "income") "Income source" else "Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                categories.forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { category = it; expanded = false })
                }
            }
        }

        // Date picker
        OutlinedTextField(
            value = date, onValueChange = {}, readOnly = true,
            label = { Text("Date") },
            trailingIcon = { TextButton(onClick = { showPicker = true }) { Text("Pick") } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = note, onValueChange = { note = it },
            label = { Text("Note") }, modifier = Modifier.fillMaxWidth()
        )

        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

        Button(
            onClick = {
                val value = amount.toDoubleOrNull()
                if (value == null || value <= 0) {
                    error = "Please enter a valid amount"
                } else {
                    error = ""
                    onSave(
                        TransactionEntity(
                            type = type, amount = value, category = category,
                            date = date, note = note
                        )
                    )
                    amount = ""; note = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("SAVE") }
    }

    if (showPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        f.timeZone = TimeZone.getTimeZone("UTC")
                        date = f.format(Date(ms))
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = state) }
    }
}
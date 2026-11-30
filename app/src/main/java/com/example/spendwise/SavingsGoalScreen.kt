package com.example.spendwise

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun SavingsGoalScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("goal", Context.MODE_PRIVATE) }

    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var target by remember {
        mutableDoubleStateOf(prefs.getString("target", "0")?.toDoubleOrNull() ?: 0.0)
    }
    var saved by remember {
        mutableDoubleStateOf(prefs.getString("saved", "0")?.toDoubleOrNull() ?: 0.0)
    }

    var showGoalDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var targetInput by remember { mutableStateOf("") }
    var addInput by remember { mutableStateOf("") }

    fun persist() {
        prefs.edit()
            .putString("name", name)
            .putString("target", target.toString())
            .putString("saved", saved.toString())
            .apply()
    }

    val hasGoal = target > 0
    val ratio = if (hasGoal) (saved / target).toFloat() else 0f
    val reached = hasGoal && saved >= target
    val remaining = (target - saved).coerceAtLeast(0.0)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("🎯 Savings goal", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        if (!hasGoal) {
            // ඉලක්කයක් නැති වෙලාවේ
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("No goal yet ✨", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Set something you want to save for, like a laptop, a trip or an emergency fund.")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        nameInput = ""
                        targetInput = ""
                        showGoalDialog = true
                    }) { Text("Set a goal") }
                }
            }
        } else {
            // ඉලක්කය තියෙන වෙලාවේ
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "🎯 $name",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { ratio.coerceIn(0f, 1f) },
                        color = if (reached) Color(0xFF2E9E6F) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rs. ${"%,.0f".format(saved)} saved")
                        Text("${(ratio * 100).toInt()}%", fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "Goal: Rs. ${"%,.0f".format(target)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    if (reached) {
                        Text(
                            "🎉 Goal reached! Well done!",
                            color = Color(0xFF2E9E6F),
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text("Rs. ${"%,.0f".format(remaining)} to go")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { addInput = ""; showAddDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("➕ Add savings") }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    nameInput = name
                    targetInput = target.toInt().toString()
                    showGoalDialog = true
                }) { Text("Edit goal") }
                TextButton(onClick = {
                    name = ""; target = 0.0; saved = 0.0
                    persist()
                }) { Text("Delete goal") }
            }
        }
    }

    // Goal එක හදන / වෙනස් කරන dialog එක
    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("Savings goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput, onValueChange = { nameInput = it },
                        label = { Text("What are you saving for?") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = cleanAmount(it) },
                        label = { Text("Target amount (LKR)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        visualTransformation = ThousandsTransformation()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val t = targetInput.toDoubleOrNull()
                    if (nameInput.isNotBlank() && t != null && t > 0) {
                        name = nameInput.trim()
                        target = t
                        persist()
                        showGoalDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Savings එකතු කරන dialog එක
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add savings") },
            text = {
                OutlinedTextField(
                    value = addInput,
                    onValueChange = { addInput = cleanAmount(it) },
                    label = { Text("Amount (LKR)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = ThousandsTransformation()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = addInput.toDoubleOrNull()
                    if (v != null && v > 0) {
                        saved += v
                        persist()
                        showAddDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
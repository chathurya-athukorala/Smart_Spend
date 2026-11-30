package com.example.spendwise

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spendwise.data.TransactionEntity

private fun buildCsv(list: List<TransactionEntity>): String {
    val sb = StringBuilder("Date,Type,Category,Amount,Note\n")
    list.forEach { t ->
        val note = t.note.replace("\"", "\"\"")
        sb.append("${t.date},${t.type},${t.category},${t.amount},\"$note\"\n")
    }
    return sb.toString()
}

@Composable
private fun BalanceCard(balance: Double) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF7C9CF5), Color(0xFFB59CF0), Color(0xFFF0A6CA))
                )
            )
    ) {
        // සුදු විනිවිද පෙනෙන අලංකාර රවුම්
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(110.dp)
                .background(Color.White.copy(alpha = 0.15f), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 70.dp)
                .size(50.dp)
                .background(Color.White.copy(alpha = 0.12f), CircleShape)
        )
        Column(Modifier.padding(20.dp)) {
            Text("💰 Total balance", color = Color.White.copy(alpha = 0.9f))
            Spacer(Modifier.height(4.dp))
            Text(
                "Rs. ${"%,.2f".format(balance)}",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HomeScreen(
    balance: Double,
    transactions: List<TransactionEntity>,
    onDelete: (TransactionEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val context = LocalContext.current

    val filtered = transactions.filter { t ->
        val typeOk = when (filter) {
            "Income" -> t.type == "income"
            "Expense" -> t.type == "expense"
            else -> true
        }
        val q = query.trim()
        val textOk = q.isEmpty() ||
                t.note.contains(q, ignoreCase = true) ||
                t.category.contains(q, ignoreCase = true)
        typeOk && textOk
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(buildCsv(filtered).toByteArray())
            }
            Toast.makeText(context, "CSV exported", Toast.LENGTH_SHORT).show()
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        BalanceCard(balance)

        Spacer(Modifier.height(16.dp))
        Text("📋 History", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Search note or category") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("All", "Income", "Expense").forEach { f ->
                FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { exportLauncher.launch("spendwise_report.csv") },
            enabled = filtered.isNotEmpty(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Export CSV") }

        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Text(
                if (transactions.isEmpty()) "No transactions yet. Tap Add to create one. ✨"
                else "No matching transactions."
            )
        }

        LazyColumn {
            items(filtered, key = { it.id }) { t ->
                val isIncome = t.type == "income"
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryBadge(t.category)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.category, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${t.date}  ${t.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7A7690)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                (if (isIncome) "+" else "-") + "%,.2f".format(t.amount),
                                color = if (isIncome) Color(0xFF2E9E6F) else Color(0xFFE06666),
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(onClick = { onDelete(t) }) {
                                Text("Delete", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
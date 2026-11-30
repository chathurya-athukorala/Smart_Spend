package com.example.spendwise

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.spendwise.data.CategoryTotal
import com.example.spendwise.data.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun categoryColor(category: String): Color = softCategoryColor(category)

// ලොකු අගයන් කෙටි කරලා පෙන්නන්න: 12500 -> "12.5k"
private fun compact(v: Double): String = when {
    v >= 1_000_000 -> "%.1fM".format(v / 1_000_000)
    v >= 1_000 -> "%.1fk".format(v / 1_000)
    v > 0 -> "%.0f".format(v)
    else -> "0"
}

@Composable
fun StatsScreen(
    transactions: List<TransactionEntity>,
    categoryTotals: List<CategoryTotal>
) {
    val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US)
    val labelFmt = SimpleDateFormat("MMM", Locale.US)
    val thisMonth = monthFmt.format(Calendar.getInstance().time)
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val currentMonthIndex = Calendar.getInstance().get(Calendar.MONTH) // 0..11

    val primary = MaterialTheme.colorScheme.primary
    val primarySoft = primary.copy(alpha = 0.4f)

    // ---------- මේ මාසේ income සහ expense ----------
    val income = transactions
        .filter { it.type == "income" && it.date.startsWith(thisMonth) }
        .sumOf { it.amount }
    val expense = transactions
        .filter { it.type == "expense" && it.date.startsWith(thisMonth) }
        .sumOf { it.amount }

    // ---------- Pie chart කාල සීමාව: 0 = This month, 1 = This year, 2 = All time ----------
    var pieMode by remember { mutableIntStateOf(0) }
    val pieData: List<CategoryTotal> = transactions
        .filter { it.type == "expense" }
        .filter {
            when (pieMode) {
                0 -> it.date.startsWith(thisMonth)
                1 -> it.date.startsWith("$currentYear")
                else -> true
            }
        }
        .groupBy { it.category }
        .map { (cat, list) -> CategoryTotal(cat, list.sumOf { it.amount }) }
        .sortedByDescending { it.total }
    val pieTotal = pieData.sumOf { it.total }
    val topCategory = pieData.maxByOrNull { it.total }?.category

    // ---------- Monthly trend (අන්තිම මාස 5) ----------
    val months = (4 downTo 0).map { back ->
        val c = Calendar.getInstance()
        c.add(Calendar.MONTH, -back)
        monthFmt.format(c.time) to labelFmt.format(c.time)
    }
    val monthTotals = months.map { (key, _) ->
        transactions
            .filter { it.type == "expense" && it.date.startsWith(key) }
            .sumOf { it.amount }
    }

    // ---------- Yearly trend (තෝරපු අවුරුද්දේ මාස 12) ----------
    var selectedYear by remember { mutableIntStateOf(currentYear) }
    val yearLabels = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    val yearTotals = (1..12).map { m ->
        val key = "%04d-%02d".format(selectedYear, m)
        transactions
            .filter { it.type == "expense" && it.date.startsWith(key) }
            .sumOf { it.amount }
    }
    val yearSum = yearTotals.sum()
    val peakIndex = yearTotals.indices.maxByOrNull { yearTotals[it] } ?: 0
    val hasYearData = yearSum > 0.0

    // ---------- All time ----------
    val allIncome = transactions.filter { it.type == "income" }.sumOf { it.amount }
    val expenseTx = transactions.filter { it.type == "expense" }
    val allExpense = expenseTx.sumOf { it.amount }
    val netSavings = allIncome - allExpense
    val savingsRate = if (allIncome > 0) (netSavings / allIncome * 100).toInt() else 0
    val activeMonths = expenseTx.map { it.date.take(7) }.distinct().size
    val avgMonthly = if (activeMonths > 0) allExpense / activeMonths else 0.0
    val biggest = expenseTx.maxByOrNull { it.amount }
    val perYear = expenseTx
        .groupBy { it.date.take(4) }
        .map { (y, list) -> y to list.sumOf { it.amount } }
        .sortedBy { it.first }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("📊 Statistics", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        // Income / Expense cards
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Income (this month)", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Rs. ${"%,.0f".format(income)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF2E9E6F)
                    )
                }
            }
            Card(Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Expense (this month)", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Rs. ${"%,.0f".format(expense)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFE06666)
                    )
                }
            }
        }

        // ---------- මේ මාසේ ඉතුරු කළ ගාණ ----------
        Spacer(Modifier.height(12.dp))
        val saved = income - expense
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("💰 Saved this month", style = MaterialTheme.typography.bodySmall)
                Text(
                    "Rs. ${"%,.0f".format(saved)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (saved >= 0) Color(0xFF2E9E6F) else Color(0xFFE06666)
                )
                if (income > 0) {
                    Text(
                        if (saved >= 0) "${(saved / income * 100).toInt()}% of your income saved"
                        else "You spent more than you earned this month",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // ---------- Pie chart ----------
        Spacer(Modifier.height(20.dp))
        Text("Spending by category", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("This month", "This year", "All time").forEachIndexed { i, label ->
                FilterChip(
                    selected = pieMode == i,
                    onClick = { pieMode = i },
                    label = { Text(label) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        if (pieTotal <= 0.0) {
            Text("No expenses in this period yet.")
        } else {
            if (topCategory != null) {
                Text("Top spending: $topCategory", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(180.dp)) {
                    var start = -90f
                    pieData.forEach { ct ->
                        val sweep = (ct.total / pieTotal * 360.0).toFloat()
                        drawArc(
                            color = categoryColor(ct.category),
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = true
                        )
                        start += sweep
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            pieData.forEach { ct ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .background(categoryColor(ct.category), CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${ct.category}  ${(ct.total / pieTotal * 100).toInt()}%  " +
                                "(Rs. ${"%,.0f".format(ct.total)})"
                    )
                }
            }
        }

        // ---------- "This month" තෝරලා නම් Monthly trend ----------
        if (pieMode == 0) {
            Spacer(Modifier.height(24.dp))
            Text("Monthly trend (expenses)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            val maxMonth = (monthTotals.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
            Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                val slot = size.width / monthTotals.size
                val barWidth = slot * 0.5f
                monthTotals.forEachIndexed { i, v ->
                    val h = (v / maxMonth).toFloat() * size.height
                    drawRect(
                        color = if (i == monthTotals.lastIndex) primary else primarySoft,
                        topLeft = Offset(i * slot + (slot - barWidth) / 2f, size.height - h),
                        size = Size(barWidth, h)
                    )
                }
            }
            Row(Modifier.fillMaxWidth()) {
                monthTotals.forEach { v ->
                    Text(
                        "%,.0f".format(v),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Row(Modifier.fillMaxWidth()) {
                months.forEach { (_, label) ->
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // ---------- "This year" තෝරලා නම් Yearly trend ----------
        if (pieMode == 1) {
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Yearly trend (expenses)", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { selectedYear -= 1 }) { Text("◀") }
                    Text("$selectedYear", style = MaterialTheme.typography.titleSmall)
                    TextButton(
                        onClick = { selectedYear += 1 },
                        enabled = selectedYear < currentYear
                    ) { Text("▶") }
                }
            }
            Spacer(Modifier.height(4.dp))

            if (!hasYearData) {
                Text("No expenses recorded in $selectedYear.")
            } else {
                Text(
                    "Total: Rs. ${"%,.0f".format(yearSum)}   •   " +
                            "Highest: ${yearLabels[peakIndex]} (Rs. ${"%,.0f".format(yearTotals[peakIndex])})",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))

                val maxYear = (yearTotals.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
                Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                    val slot = size.width / 12f
                    val barWidth = slot * 0.6f
                    yearTotals.forEachIndexed { i, v ->
                        val h = (v / maxYear).toFloat() * size.height
                        val isCurrent = selectedYear == currentYear && i == currentMonthIndex
                        drawRect(
                            color = if (isCurrent) primary else primarySoft,
                            topLeft = Offset(i * slot + (slot - barWidth) / 2f, size.height - h),
                            size = Size(barWidth, h)
                        )
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    yearTotals.forEach { v ->
                        Text(
                            compact(v),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    yearLabels.forEach { label ->
                        Text(
                            label.take(1),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // ---------- "All time" තෝරලා නම් summary ----------
        if (pieMode == 2) {
            Spacer(Modifier.height(24.dp))
            Text("All-time summary", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Total income", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Rs. ${"%,.0f".format(allIncome)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF2E9E6F)
                        )
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Total expense", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Rs. ${"%,.0f".format(allExpense)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFE06666)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Net savings", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Rs. ${"%,.0f".format(netSavings)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (netSavings >= 0) Color(0xFF2E9E6F) else Color(0xFFE06666)
                        )
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Savings rate", style = MaterialTheme.typography.bodySmall)
                        Text(
                            if (allIncome > 0) "$savingsRate%" else "–",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "Average monthly spending: Rs. ${"%,.0f".format(avgMonthly)}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (biggest != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Biggest expense: ${categoryEmoji(biggest.category)} ${biggest.category} " +
                            "– Rs. ${"%,.0f".format(biggest.amount)} (${biggest.date})",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // අවුරුදු අතර සංසන්දනය
            if (perYear.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text("Year-by-year (expenses)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                val maxYearly = (perYear.maxOf { it.second }).coerceAtLeast(1.0)
                Canvas(Modifier.fillMaxWidth().height(140.dp)) {
                    val slot = size.width / perYear.size
                    val barWidth = (slot * 0.5f).coerceAtMost(90f)
                    perYear.forEachIndexed { i, (_, v) ->
                        val h = (v / maxYearly).toFloat() * size.height
                        drawRect(
                            color = if (i == perYear.lastIndex) primary else primarySoft,
                            topLeft = Offset(i * slot + (slot - barWidth) / 2f, size.height - h),
                            size = Size(barWidth, h)
                        )
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    perYear.forEach { (_, v) ->
                        Text(
                            compact(v),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    perYear.forEach { (y, _) ->
                        Text(
                            y,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
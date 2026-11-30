package com.example.spendwise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun categoryEmoji(category: String): String = when (category) {
    "Food" -> "🍔"
    "Transport" -> "🚌"
    "Bills" -> "🧾"
    "Fun" -> "🎮"
    "Allowance" -> "🎒"
    "Salary" -> "💼"
    "Freelance" -> "💻"
    "Gift" -> "🎁"
    else -> "✨"
}

fun softCategoryColor(category: String): Color = when (category) {
    "Food" -> Color(0xFFF4A261)
    "Transport" -> Color(0xFF6BCB9B)
    "Bills" -> Color(0xFF7FA8F5)
    "Fun" -> Color(0xFFF08BBF)
    "Allowance" -> Color(0xFF9B8CF2)
    "Salary" -> Color(0xFF5CC0B5)
    "Freelance" -> Color(0xFF7DB7F0)
    "Gift" -> Color(0xFFF6B26B)
    else -> Color(0xFFA0AEC0)
}

@Composable
fun CategoryBadge(category: String, size: Dp = 44.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(softCategoryColor(category).copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(categoryEmoji(category))
    }
}
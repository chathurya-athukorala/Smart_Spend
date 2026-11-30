package com.example.spendwise

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// ඉලක්කම් සහ එක දශම ලක්ෂ්‍යයක් විතරක් තියාගන්නවා
fun cleanAmount(input: String): String {
    val sb = StringBuilder()
    var hasDot = false
    for (c in input) {
        if (c.isDigit()) {
            sb.append(c)
        } else if (c == '.' && !hasDot) {
            sb.append(c)
            hasDot = true
        }
    }
    return sb.toString()
}

// 40000 -> 40,000 විදිහට පෙන්නන්න (ඇතුළේ තියෙන්නේ 40000 ම)
class ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val parts = raw.split(".", limit = 2)
        val intPart = parts[0]
        val decPart = if (parts.size > 1) "." + parts[1] else ""
        val formattedInt = intPart.reversed().chunked(3).joinToString(",").reversed()
        val out = formattedInt + decPart

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var count = 0
                for (i in out.indices) {
                    if (count == offset) return i
                    if (out[i] != ',') count++
                }
                return out.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                var count = 0
                for (i in 0 until minOf(offset, out.length)) {
                    if (out[i] != ',') count++
                }
                return count
            }
        }
        return TransformedText(AnnotatedString(out), mapping)
    }
}
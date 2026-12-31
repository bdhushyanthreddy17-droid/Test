package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Formats pure 12-digit Aadhaar input as "XXXX XXXX XXXX" visually without inserting
 * spaces into the backing state string, preventing cursor jumps on Android keyboards.
 */
class AadhaarVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text.take(12)
        val formatted = buildString {
            raw.forEachIndexed { index, ch ->
                append(ch)
                if ((index == 3 || index == 7) && index != raw.lastIndex) {
                    append(' ')
                }
            }
        }
        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                return when {
                    clamped <= 4 -> clamped
                    clamped <= 8 -> clamped + 1
                    else -> clamped + 2
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                return when {
                    clamped <= 4 -> clamped
                    clamped <= 9 -> clamped - 1
                    else -> clamped - 2
                }.coerceIn(0, raw.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetTranslator)
    }
}

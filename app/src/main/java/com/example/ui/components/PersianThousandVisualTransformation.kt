package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.domain.PersianFormatter

/**
 * Formats raw ASCII digits ("123456") into comma-separated Persian digits ("۱۲۳,۴۵۶")
 * with exact cursor offset mapping so typing, deleting, and middle-cursor edits never jump.
 */
class PersianThousandVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val out = StringBuilder(raw.length + raw.length / 3)
        val origToTrans = IntArray(raw.length + 1)

        for (i in raw.indices) {
            if (i > 0 && (raw.length - i) % 3 == 0) {
                out.append(',')
            }
            origToTrans[i] = out.length
            out.append(PersianFormatter.toPersianDigits(raw[i].toString()))
        }
        origToTrans[raw.length] = out.length

        val transformed = out.toString()
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, raw.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, transformed.length)
                var digitsBefore = 0
                for (idx in 0 until clamped) {
                    if (transformed[idx] != ',') {
                        digitsBefore++
                    }
                }
                return digitsBefore.coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(transformed), mapping)
    }
}

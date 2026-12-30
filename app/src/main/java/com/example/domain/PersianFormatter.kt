package com.example.domain

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.ULocale
import com.example.data.local.HalfYearPeriod
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object PersianFormatter {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                in '\u0660'..'\u0669' -> sb.append(persianDigits[ch - '\u0660'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeDigitsToAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                '٫', '،' -> sb.append('.')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun parseLongAmount(input: String): Long? {
        val ascii = normalizeDigitsToAscii(input)
            .replace(",", "")
            .replace(" ", "")
            .trim()
        if (ascii.isEmpty()) return null
        return ascii.toLongOrNull()?.takeIf { it >= 0L }
    }

    fun parseDoubleValue(input: String): Double? {
        val ascii = normalizeDigitsToAscii(input)
            .replace(",", "")
            .replace(" ", "")
            .trim()
        if (ascii.isEmpty()) return null
        return ascii.toDoubleOrNull()?.takeIf { !it.isNaN() && !it.isInfinite() && it >= 0.0 }
    }

    fun formatInteger(value: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
        }
        val formatter = DecimalFormat("#,###", symbols)
        return toPersianDigits(formatter.format(value))
    }

    fun formatToman(amount: Long): String = "${formatInteger(amount)} تومان"

    fun formatRate(rate: Double): String {
        val rounded = rate.roundToLong()
        return if (abs(rate - rounded.toDouble()) < 0.05 || rate >= 100.0) {
            formatInteger(rounded)
        } else {
            val symbols = DecimalFormatSymbols(Locale.US).apply {
                groupingSeparator = ','
                decimalSeparator = '/'
            }
            val formatter = DecimalFormat("#,##0.#", symbols)
            toPersianDigits(formatter.format(rate))
        }
    }

    fun formatArea(areaSqm: Double): String {
        val rounded = areaSqm.roundToLong()
        return if (abs(areaSqm - rounded.toDouble()) < 0.01) {
            toPersianDigits(rounded.toString())
        } else {
            val symbols = DecimalFormatSymbols(Locale.US).apply {
                decimalSeparator = '/'
            }
            val formatter = DecimalFormat("0.#", symbols)
            toPersianDigits(formatter.format(areaSqm))
        }
    }

    fun formatPercent(percent: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            decimalSeparator = '/'
        }
        val formatter = DecimalFormat("0.#", symbols)
        return "${toPersianDigits(formatter.format(percent))}٪"
    }

    fun formatRawNumberInput(rawDigits: String): String {
        val digitsOnly = normalizeDigitsToAscii(rawDigits).filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return ""
        val value = digitsOnly.toLongOrNull() ?: return toPersianDigits(digitsOnly)
        return formatInteger(value)
    }

    fun currentJalaliHalfYear(): HalfYearPeriod {
        return try {
            val locale = ULocale("fa_IR@calendar=persian")
            val cal = Calendar.getInstance(locale)
            val monthIndex = cal.get(Calendar.MONTH) // 0..5 = Farvardin..Shahrivar
            if (monthIndex < 6) HalfYearPeriod.FIRST_HALF else HalfYearPeriod.SECOND_HALF
        } catch (_: Exception) {
            HalfYearPeriod.FIRST_HALF
        }
    }

    fun formatJalaliDate(timestampMillis: Long): String {
        return try {
            val locale = ULocale("fa_IR@calendar=persian")
            val sdf = SimpleDateFormat("d MMMM yyyy", locale)
            toPersianDigits(sdf.format(Date(timestampMillis)))
        } catch (_: Exception) {
            toPersianDigits(
                java.text.SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(timestampMillis)),
            )
        }
    }
}

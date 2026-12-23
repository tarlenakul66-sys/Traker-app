package com.example.util

import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.roundToLong

object InrFormatter {
    fun format(amount: Double, showSymbol: Boolean = true): String {
        val isNeg = amount < 0
        val rounded = abs(amount).roundToLong()
        val formatted = formatIndianInteger(rounded)
        val prefix = buildString {
            if (isNeg) append("-")
            if (showSymbol) append("₹")
        }
        return "$prefix$formatted"
    }

    fun formatCompact(amount: Double): String {
        val isNeg = amount < 0
        val v = abs(amount)
        val sign = if (isNeg) "-" else ""
        val df = DecimalFormat("0.##")
        return when {
            v >= 1_00_00_000 -> "${sign}₹${df.format(v / 1_00_00_000)} Cr"
            v >= 1_00_000 -> "${sign}₹${df.format(v / 1_00_000)} L"
            v >= 1_000 -> "${sign}₹${df.format(v / 1_000)}k"
            else -> "${sign}₹${v.roundToLong()}"
        }
    }

    private fun formatIndianInteger(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in rest.length - 1 downTo 0) {
            sb.append(rest[i])
            count++
            if (count == 2 && i != 0) {
                sb.append(',')
                count = 0
            }
        }
        return "${sb.reverse()},$lastThree"
    }

    fun formatDecimal(value: Double, decimals: Int = 1): String {
        val pattern = if (decimals <= 0) "0" else "0." + "0".repeat(decimals)
        return DecimalFormat(pattern).format(value)
    }
}

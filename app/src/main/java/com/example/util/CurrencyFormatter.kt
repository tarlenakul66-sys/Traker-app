package com.example.util

import androidx.compose.runtime.compositionLocalOf
import com.example.data.finance.GlobalLocaleCatalog
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

data class ActiveCurrencyConfig(
    val code: String = "INR",
    val symbol: String = "₹",
    /** Conversion multiplier: 1 INR = inrToTargetRate units of target currency (null if unavailable). */
    val inrToTargetRate: Double? = 1.0
)

val LocalActiveCurrency = compositionLocalOf { ActiveCurrencyConfig() }

object CurrencyFormatter {

    fun format(
        amountInCurrency: Double,
        currencyCode: String = "INR",
        decimals: Int = 0
    ): String {
        val upper = currencyCode.uppercase(Locale.US)
        if (upper == "INR" && decimals == 0) {
            return InrFormatter.format(amountInCurrency)
        }
        val info = GlobalLocaleCatalog.currencyByCode(upper)
        val isNeg = amountInCurrency < 0
        val absVal = abs(amountInCurrency)
        val formatted = if (upper == "INR") {
            val intPart = InrFormatter.format(absVal.toLong().toDouble(), showSymbol = false)
            val fracPart = DecimalFormat("0." + "0".repeat(decimals)).format(absVal - absVal.toLong())
                .substringAfter('.', "")
            if (fracPart.isNotEmpty()) "$intPart.$fracPart" else intPart
        } else {
            val nf = NumberFormat.getNumberInstance(Locale.US).apply {
                minimumFractionDigits = decimals
                maximumFractionDigits = decimals
            }
            nf.format(absVal)
        }
        val sign = if (isNeg) "-" else ""
        return "$sign${info.symbol}$formatted"
    }

    fun formatCompact(
        amountInCurrency: Double,
        currencyCode: String = "INR"
    ): String {
        val upper = currencyCode.uppercase(Locale.US)
        if (upper == "INR") return InrFormatter.formatCompact(amountInCurrency)
        val info = GlobalLocaleCatalog.currencyByCode(upper)
        val isNeg = amountInCurrency < 0
        val v = abs(amountInCurrency)
        val sign = if (isNeg) "-" else ""
        val df = DecimalFormat("0.##")
        return when {
            v >= 1_000_000_000 -> "$sign${info.symbol}${df.format(v / 1_000_000_000)}B"
            v >= 1_000_000 -> "$sign${info.symbol}${df.format(v / 1_000_000)}M"
            v >= 1_000 -> "$sign${info.symbol}${df.format(v / 1_000)}K"
            else -> "$sign${info.symbol}${v.roundToLong()}"
        }
    }

    /**
     * Converts an amount from one currency to another using a rates map relative to a shared base currency.
     * Returns null when either currency rate is unavailable (never invents fake exchange rates).
     */
    fun convert(
        amount: Double,
        fromCode: String,
        toCode: String,
        baseCode: String,
        ratesFromBase: Map<String, Double>
    ): Double? {
        val from = fromCode.uppercase(Locale.US)
        val to = toCode.uppercase(Locale.US)
        val base = baseCode.uppercase(Locale.US)
        if (from == to) return amount
        val fromRate = if (from == base) 1.0 else ratesFromBase[from]
        val toRate = if (to == base) 1.0 else ratesFromBase[to]
        if (fromRate == null || toRate == null || fromRate <= 0.0 || toRate <= 0.0) return null
        return amount * (toRate / fromRate)
    }
}

package com.example.domain.finance

import com.example.domain.CalculatorResult
import com.example.domain.ChartBarPoint
import com.example.util.CurrencyFormatter
import com.example.util.InrFormatter
import kotlin.math.pow

object MarketRetailConverterEngines {

    fun calculateCagr(
        initialValue: Double,
        finalValue: Double,
        years: Double
    ): CalculatorResult {
        val init = initialValue.coerceAtLeast(0.01)
        val fin = finalValue.coerceAtLeast(0.0)
        val y = years.coerceIn(0.1, 100.0)
        val cagrPct = if (fin > 0) ((fin / init).pow(1.0 / y) - 1.0) * 100.0 else -100.0
        val absGain = ((fin - init) / init) * 100.0
        return CalculatorResult(
            headlineLabel = "CAGR (Annualized Growth)",
            headlineValue = "${InrFormatter.formatDecimal(cagrPct, 2)}% p.a.",
            metrics = listOf(
                "Absolute Return" to "${InrFormatter.formatDecimal(absGain, 1)}%",
                "Multiple" to "${InrFormatter.formatDecimal(fin / init, 2)}×",
                "Period" to "${InrFormatter.formatDecimal(y, 1)} yrs",
                "Profit / Loss" to InrFormatter.formatDecimal(fin - init, 0)
            ),
            steps = listOf(
                "CAGR = (Final Value ÷ Initial Value)^(1 ÷ Years) − 1.",
                "Smooths out year-to-year swings into one steady annual growth rate."
            ),
            bars = listOf(
                ChartBarPoint("Start", init, 0.0),
                ChartBarPoint("End", fin, 0.0)
            ),
            primaryLegend = "Value",
            summaryForHistory = "CAGR ${InrFormatter.formatDecimal(cagrPct, 2)}% over ${InrFormatter.formatDecimal(y, 1)} yrs"
        )
    }

    fun calculateStockAverage(
        qty1: Double,
        price1: Double,
        qty2: Double,
        price2: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val totalQty = (qty1 + qty2).coerceAtLeast(0.0001)
        val totalCost = (qty1.coerceAtLeast(0.0) * price1.coerceAtLeast(0.0)) +
            (qty2.coerceAtLeast(0.0) * price2.coerceAtLeast(0.0))
        val avg = totalCost / totalQty
        return CalculatorResult(
            headlineLabel = "New Average Buy Price",
            headlineValue = CurrencyFormatter.format(avg, currency, 2),
            metrics = listOf(
                "Total Shares" to InrFormatter.formatDecimal(totalQty, 2),
                "Total Invested" to CurrencyFormatter.format(totalCost, currency),
                "1st Buy" to CurrencyFormatter.format(price1, currency, 2),
                "2nd Buy" to CurrencyFormatter.format(price2, currency, 2)
            ),
            steps = listOf(
                "Weighted Average = (Qty1 × Price1 + Qty2 × Price2) ÷ (Qty1 + Qty2)."
            ),
            bars = listOf(
                ChartBarPoint("Lot 1", qty1 * price1, 0.0),
                ChartBarPoint("Lot 2", qty2 * price2, 0.0)
            ),
            primaryLegend = "Cost",
            summaryForHistory = "Avg price ${CurrencyFormatter.format(avg, currency, 2)} across ${InrFormatter.formatDecimal(totalQty, 0)} units"
        )
    }

    fun calculatePeRatio(sharePrice: Double, eps: Double): CalculatorResult {
        val pe = if (eps > 0.0001) sharePrice / eps else Double.NaN
        val yieldPct = if (sharePrice > 0.0001) (eps / sharePrice) * 100.0 else 0.0
        val zone = when {
            !pe.isFinite() -> "Negative / Zero EPS"
            pe < 15 -> "Value / Low P/E"
            pe <= 28 -> "Moderate / Fair P/E"
            else -> "High Growth / Expensive"
        }
        return CalculatorResult(
            headlineLabel = "P/E Ratio",
            headlineValue = if (pe.isFinite()) InrFormatter.formatDecimal(pe, 2) else "N/A",
            metrics = listOf(
                "Earnings Yield" to "${InrFormatter.formatDecimal(yieldPct, 2)}%",
                "Valuation Zone" to zone,
                "Share Price" to InrFormatter.formatDecimal(sharePrice, 2),
                "EPS" to InrFormatter.formatDecimal(eps, 2)
            ),
            steps = listOf(
                "P/E = Share Price ÷ Earnings Per Share (EPS). Always compare against industry peers, not in isolation."
            ),
            bars = listOf(ChartBarPoint("Price", sharePrice, 0.0), ChartBarPoint("EPS", eps.coerceAtLeast(0.0), 0.0)),
            primaryLegend = "Per Share",
            summaryForHistory = "P/E ${if (pe.isFinite()) InrFormatter.formatDecimal(pe, 1) else "N/A"} ($zone)"
        )
    }

    fun calculateBrokerageBreakeven(
        buyPrice: Double,
        qty: Double,
        feePctBothSides: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val turnover = buyPrice.coerceAtLeast(0.01) * qty.coerceAtLeast(1.0)
        val roundTripFees = turnover * (feePctBothSides.coerceIn(0.0, 5.0) / 100.0) * 2.0
        val breakeven = buyPrice + (roundTripFees / qty.coerceAtLeast(1.0))
        val movePct = if (buyPrice > 0) ((breakeven - buyPrice) / buyPrice) * 100.0 else 0.0
        return CalculatorResult(
            headlineLabel = "Breakeven Sell Price",
            headlineValue = CurrencyFormatter.format(breakeven, currency, 2),
            metrics = listOf(
                "Buy Turnover" to CurrencyFormatter.format(turnover, currency),
                "Est. Round-Trip Fees" to CurrencyFormatter.format(roundTripFees, currency, 2),
                "Min Move Needed" to "+${InrFormatter.formatDecimal(movePct, 2)}%",
                "Qty" to InrFormatter.formatDecimal(qty, 0)
            ),
            steps = listOf(
                "Calculates minimum exit price needed to cover brokerage, STT, GST & exchange charges on both buy and sell."
            ),
            bars = listOf(ChartBarPoint("Buy", turnover, 0.0), ChartBarPoint("Fees", roundTripFees, 0.0)),
            primaryLegend = "Amount",
            summaryForHistory = "Breakeven ${CurrencyFormatter.format(breakeven, currency, 2)} (+${InrFormatter.formatDecimal(movePct, 2)}%)"
        )
    }

    fun calculateGst(
        baseAmount: Double,
        gstPct: Double,
        removeGst: Boolean,
        currency: String = "INR"
    ): CalculatorResult {
        val r = gstPct.coerceIn(0.0, 40.0) / 100.0
        val netPrice = if (removeGst) baseAmount / (1.0 + r) else baseAmount
        val gstAmt = if (removeGst) baseAmount - netPrice else baseAmount * r
        val grossPrice = netPrice + gstAmt
        return CalculatorResult(
            headlineLabel = if (removeGst) "Price Before GST" else "Total Price (Incl. GST)",
            headlineValue = CurrencyFormatter.format(if (removeGst) netPrice else grossPrice, currency, 2),
            metrics = listOf(
                "Base / Net Price" to CurrencyFormatter.format(netPrice, currency, 2),
                "GST (${InrFormatter.formatDecimal(gstPct, 0)}%)" to CurrencyFormatter.format(gstAmt, currency, 2),
                "CGST / SGST (each)" to CurrencyFormatter.format(gstAmt / 2.0, currency, 2),
                "Total Price" to CurrencyFormatter.format(grossPrice, currency, 2)
            ),
            steps = listOf(
                if (removeGst) "Net = Total ÷ (1 + GST%)." else "Total = Base × (1 + GST%).",
                "For intra-state sales, GST splits equally into CGST + SGST."
            ),
            bars = listOf(ChartBarPoint("GST Split", netPrice, gstAmt)),
            primaryLegend = "Base",
            secondaryLegend = "GST",
            summaryForHistory = "GST ${InrFormatter.formatDecimal(gstPct, 0)}% → ${CurrencyFormatter.format(grossPrice, currency, 2)}"
        )
    }

    fun calculateDiscount(
        originalPrice: Double,
        discountPct: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val price = originalPrice.coerceAtLeast(0.0)
        val pct = discountPct.coerceIn(0.0, 100.0)
        val saved = price * (pct / 100.0)
        val finalPrice = price - saved
        return CalculatorResult(
            headlineLabel = "Final Payable Price",
            headlineValue = CurrencyFormatter.format(finalPrice, currency, 2),
            metrics = listOf(
                "You Save" to CurrencyFormatter.format(saved, currency, 2),
                "Original Price" to CurrencyFormatter.format(price, currency, 2),
                "Discount" to "${InrFormatter.formatDecimal(pct, 1)}%",
                "Pay Ratio" to "${InrFormatter.formatDecimal(100.0 - pct, 1)}%"
            ),
            steps = listOf("Savings = Original Price × Discount% ÷ 100."),
            bars = listOf(ChartBarPoint("Price", finalPrice, saved)),
            primaryLegend = "Payable",
            secondaryLegend = "Saved",
            summaryForHistory = "${InrFormatter.formatDecimal(pct, 0)}% off → ${CurrencyFormatter.format(finalPrice, currency)}"
        )
    }

    fun calculateMarkupVsMargin(
        costPrice: Double,
        sellingPrice: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val cost = costPrice.coerceAtLeast(0.01)
        val sell = sellingPrice.coerceAtLeast(0.0)
        val profit = sell - cost
        val markupPct = (profit / cost) * 100.0
        val marginPct = if (sell > 0) (profit / sell) * 100.0 else 0.0
        return CalculatorResult(
            headlineLabel = "Gross Profit Margin",
            headlineValue = "${InrFormatter.formatDecimal(marginPct, 2)}%",
            metrics = listOf(
                "Profit" to CurrencyFormatter.format(profit, currency, 2),
                "Markup %" to "${InrFormatter.formatDecimal(markupPct, 2)}%",
                "Cost" to CurrencyFormatter.format(cost, currency, 2),
                "Selling Price" to CurrencyFormatter.format(sell, currency, 2)
            ),
            steps = listOf(
                "Markup % = Profit ÷ Cost Price × 100.",
                "Margin % = Profit ÷ Selling Price × 100. Margin is always lower than Markup for profitable items."
            ),
            bars = listOf(ChartBarPoint("Sale", cost, profit.coerceAtLeast(0.0))),
            primaryLegend = "Cost",
            secondaryLegend = "Profit",
            summaryForHistory = "Margin ${InrFormatter.formatDecimal(marginPct, 1)}% / Markup ${InrFormatter.formatDecimal(markupPct, 1)}%"
        )
    }

    fun calculatePercentage(value: Double, percent: Double): CalculatorResult {
        val part = value * (percent / 100.0)
        return CalculatorResult(
            headlineLabel = "${InrFormatter.formatDecimal(percent, 1)}% of ${InrFormatter.formatDecimal(value, 2)}",
            headlineValue = InrFormatter.formatDecimal(part, 2),
            metrics = listOf(
                "After +${InrFormatter.formatDecimal(percent, 1)}%" to InrFormatter.formatDecimal(value + part, 2),
                "After −${InrFormatter.formatDecimal(percent, 1)}%" to InrFormatter.formatDecimal(value - part, 2),
                "Base Value" to InrFormatter.formatDecimal(value, 2),
                "Percentage" to "${InrFormatter.formatDecimal(percent, 1)}%"
            ),
            steps = listOf("Result = Value × (Percent ÷ 100)."),
            bars = listOf(ChartBarPoint("Base", value.coerceAtLeast(0.0), 0.0), ChartBarPoint("Part", part.coerceAtLeast(0.0), 0.0)),
            primaryLegend = "Value",
            summaryForHistory = "${InrFormatter.formatDecimal(percent, 1)}% of $value = ${InrFormatter.formatDecimal(part, 2)}"
        )
    }

    fun calculateRatioSplit(totalAmount: Double, partA: Double, partB: Double, currency: String = "INR"): CalculatorResult {
        val a = partA.coerceAtLeast(0.0)
        val b = partB.coerceAtLeast(0.0)
        val sum = (a + b).coerceAtLeast(0.0001)
        val shareA = totalAmount * (a / sum)
        val shareB = totalAmount * (b / sum)
        return CalculatorResult(
            headlineLabel = "Share A (${InrFormatter.formatDecimal(a / sum * 100, 1)}%)",
            headlineValue = CurrencyFormatter.format(shareA, currency, 2),
            metrics = listOf(
                "Share B (${InrFormatter.formatDecimal(b / sum * 100, 1)}%)" to CurrencyFormatter.format(shareB, currency, 2),
                "Total Pool" to CurrencyFormatter.format(totalAmount, currency, 2),
                "Ratio" to "${InrFormatter.formatDecimal(a, 1)} : ${InrFormatter.formatDecimal(b, 1)}",
                "Parts Sum" to InrFormatter.formatDecimal(sum, 1)
            ),
            steps = listOf("Each share = Total × (Part ÷ Sum of Parts)."),
            bars = listOf(ChartBarPoint("A", shareA, 0.0), ChartBarPoint("B", shareB, 0.0)),
            primaryLegend = "Share",
            summaryForHistory = "Split ${CurrencyFormatter.format(shareA, currency)} / ${CurrencyFormatter.format(shareB, currency)}"
        )
    }

    // ---- Unit Converters ----

    fun convertGoldWeight(grams: Double): CalculatorResult {
        val g = grams.coerceAtLeast(0.0)
        val indianTola = g / 10.0 // standard bullion 10g quote unit
        val traditionalTola = g / 11.6638038
        val troyOz = g / 31.1034768
        val mg = g * 1000.0
        return CalculatorResult(
            headlineLabel = "Troy Ounces (Global Gold)",
            headlineValue = "${InrFormatter.formatDecimal(troyOz, 4)} oz t",
            metrics = listOf(
                "Grams" to "${InrFormatter.formatDecimal(g, 3)} g",
                "10g Bullion Unit" to "${InrFormatter.formatDecimal(indianTola, 3)} × 10g",
                "Traditional Tola" to "${InrFormatter.formatDecimal(traditionalTola, 3)} tola",
                "Milligrams" to "${InrFormatter.formatDecimal(mg, 0)} mg"
            ),
            steps = listOf("1 Troy Ounce = 31.1035 grams. 1 traditional Indian tola = 11.6638 grams."),
            bars = listOf(ChartBarPoint("Grams", g, 0.0)),
            primaryLegend = "Grams",
            summaryForHistory = "${InrFormatter.formatDecimal(g, 2)} g = ${InrFormatter.formatDecimal(troyOz, 3)} oz t"
        )
    }

    fun convertAreaSqFt(sqFt: Double): CalculatorResult {
        val s = sqFt.coerceAtLeast(0.0)
        val sqM = s * 0.092903
        val acre = s / 43560.0
        val guntha = s / 1089.0
        val sqYd = s / 9.0
        return CalculatorResult(
            headlineLabel = "Square Meters",
            headlineValue = "${InrFormatter.formatDecimal(sqM, 2)} m²",
            metrics = listOf(
                "Sq Feet" to "${InrFormatter.formatDecimal(s, 1)} ft²",
                "Sq Yards (Gaj)" to "${InrFormatter.formatDecimal(sqYd, 2)} yd²",
                "Guntha" to "${InrFormatter.formatDecimal(guntha, 3)} guntha",
                "Acres" to "${InrFormatter.formatDecimal(acre, 4)} ac"
            ),
            steps = listOf("1 Sq Meter ≈ 10.764 Sq Ft • 1 Guntha = 1,089 Sq Ft • 1 Acre = 43,560 Sq Ft."),
            bars = listOf(ChartBarPoint("SqFt", s, 0.0)),
            primaryLegend = "Area",
            summaryForHistory = "${InrFormatter.formatDecimal(s, 0)} sq ft = ${InrFormatter.formatDecimal(sqM, 1)} m²"
        )
    }

    fun convertLengthKm(km: Double): CalculatorResult {
        val k = km.coerceAtLeast(0.0)
        val miles = k * 0.621371
        val meters = k * 1000.0
        val feet = k * 3280.84
        return CalculatorResult(
            headlineLabel = "Miles",
            headlineValue = "${InrFormatter.formatDecimal(miles, 3)} mi",
            metrics = listOf(
                "Kilometers" to "${InrFormatter.formatDecimal(k, 2)} km",
                "Meters" to "${InrFormatter.formatDecimal(meters, 0)} m",
                "Feet" to "${InrFormatter.formatDecimal(feet, 0)} ft",
                "Ratio" to "1 km ≈ 0.621 mi"
            ),
            steps = listOf("1 Mile = 1.60934 Kilometers."),
            bars = listOf(ChartBarPoint("km", k, 0.0)),
            primaryLegend = "Distance",
            summaryForHistory = "${InrFormatter.formatDecimal(k, 2)} km = ${InrFormatter.formatDecimal(miles, 2)} mi"
        )
    }
}

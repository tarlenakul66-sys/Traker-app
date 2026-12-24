package com.example.domain.finance

import com.example.domain.CalculatorResult
import com.example.domain.ChartBarPoint
import com.example.util.CurrencyFormatter
import com.example.util.InrFormatter
import kotlin.math.abs
import kotlin.math.pow

data class InvestmentComparisonRow(
    val id: String,
    val name: String,
    val isGuaranteed: Boolean,
    val rateLabel: String,
    val annualRatePct: Double,
    val totalInvested: Double,
    val estimatedGain: Double,
    val maturityValue: Double,
    val riskLevel: String,
    val lockInPeriod: String,
    val liquidity: String,
    val taxImplication: String,
    val simpleExplanation: String
)

object InvestmentEngines {

    fun calculateDividend(
        shares: Double,
        pricePerShare: Double,
        annualDividendPerShare: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val qty = shares.coerceAtLeast(1.0)
        val price = pricePerShare.coerceAtLeast(0.01)
        val divPerShare = annualDividendPerShare.coerceAtLeast(0.0)
        val invested = qty * price
        val annualDiv = qty * divPerShare
        val monthlyDiv = annualDiv / 12.0
        val yieldPct = if (price > 0) (divPerShare / price) * 100.0 else 0.0
        val bars = (1..5).map { yr ->
            ChartBarPoint("Y$yr", annualDiv * yr, invested * 0.0)
        }
        return CalculatorResult(
            headlineLabel = "Est. Annual Dividend",
            headlineValue = CurrencyFormatter.format(annualDiv, currency, 0),
            metrics = listOf(
                "Monthly Avg." to CurrencyFormatter.format(monthlyDiv, currency, 0),
                "Dividend Yield" to "${InrFormatter.formatDecimal(yieldPct, 2)}%",
                "Total Invested" to CurrencyFormatter.format(invested, currency, 0),
                "5-Yr Cumulative" to CurrencyFormatter.format(annualDiv * 5, currency, 0)
            ),
            steps = listOf(
                "Dividend Yield = Annual Dividend per Share ÷ Share Price × 100 = ${InrFormatter.formatDecimal(yieldPct, 2)}%.",
                "Annual Income = ${InrFormatter.formatDecimal(qty, 0)} shares × ${CurrencyFormatter.format(divPerShare, currency, 2)} = ${CurrencyFormatter.format(annualDiv, currency, 2)}.",
                "Note: Dividends are declared by companies from profits and are never guaranteed."
            ),
            bars = bars,
            primaryLegend = "Cumulative Dividend",
            summaryForHistory = "Dividend ${CurrencyFormatter.format(annualDiv, currency)}/yr (${InrFormatter.formatDecimal(yieldPct, 2)}% yield)"
        )
    }

    /**
     * Newton-Raphson XIRR calculation for cashflows paired with day offsets from the first cashflow.
     * Negative amounts represent outflows (investments); positive represent inflows (maturity/redemption).
     */
    fun solveXirrPct(cashflows: List<Pair<Double, Double>>): Double? {
        if (cashflows.size < 2) return null
        val hasNeg = cashflows.any { it.second < 0 }
        val hasPos = cashflows.any { it.second > 0 }
        if (!hasNeg || !hasPos) return null
        var rate = 0.12
        for (iter in 0 until 80) {
            var f = 0.0
            var df = 0.0
            for ((days, amount) in cashflows) {
                val t = days / 365.0
                val base = (1.0 + rate).coerceAtLeast(1e-6)
                f += amount / base.pow(t)
                df -= (t * amount) / base.pow(t + 1.0)
            }
            if (abs(df) < 1e-12) return null
            val next = (rate - f / df).coerceIn(-0.99, 10.0)
            if (!next.isFinite()) return null
            if (abs(next - rate) < 1e-7) return next * 100.0
            rate = next
        }
        return if (rate.isFinite()) rate * 100.0 else null
    }

    fun calculateSipXirrEstimate(
        monthlyInvestment: Double,
        months: Int,
        currentValue: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val m = months.coerceIn(1, 480)
        val sip = monthlyInvestment.coerceAtLeast(100.0)
        val finalVal = currentValue.coerceAtLeast(0.0)
        val totalInvested = sip * m
        val flows = mutableListOf<Pair<Double, Double>>()
        for (i in 0 until m) {
            flows.add((i * 30.4375) to -sip)
        }
        flows.add((m * 30.4375) to finalVal)
        val xirr = solveXirrPct(flows)
        val profit = finalVal - totalInvested
        val absReturnPct = if (totalInvested > 0) (profit / totalInvested) * 100.0 else 0.0
        return CalculatorResult(
            headlineLabel = "Estimated XIRR (p.a.)",
            headlineValue = xirr?.let { "${InrFormatter.formatDecimal(it, 2)}%" } ?: "N/A",
            metrics = listOf(
                "Total Invested" to CurrencyFormatter.format(totalInvested, currency),
                "Current Value" to CurrencyFormatter.format(finalVal, currency),
                "Net Profit / Loss" to CurrencyFormatter.format(profit, currency),
                "Absolute Return" to "${InrFormatter.formatDecimal(absReturnPct, 1)}%"
            ),
            steps = listOf(
                "XIRR (Extended Internal Rate of Return) finds the true annualized return when money is invested across multiple dates (like a monthly SIP).",
                "Outflows: $m monthly deposits of ${CurrencyFormatter.format(sip, currency)}; Inflow: ${CurrencyFormatter.format(finalVal, currency)} at end.",
                "Solved iteratively using Newton-Raphson method."
            ),
            bars = listOf(
                ChartBarPoint("Invested", totalInvested, 0.0),
                ChartBarPoint("Value", finalVal, maxOf(0.0, profit))
            ),
            primaryLegend = "Amount",
            secondaryLegend = "Profit",
            summaryForHistory = "SIP XIRR ${xirr?.let { InrFormatter.formatDecimal(it, 2) + "%" } ?: "N/A"} on ${CurrencyFormatter.formatCompact(totalInvested, currency)}"
        )
    }

    fun calculateCapitalGains(
        buyValue: Double,
        sellValue: Double,
        holdingMonths: Int,
        taxRatePct: Double,
        exemptionAmount: Double = 0.0,
        currency: String = "INR"
    ): CalculatorResult {
        val buy = buyValue.coerceAtLeast(0.0)
        val sell = sellValue.coerceAtLeast(0.0)
        val grossGain = sell - buy
        val isLongTerm = holdingMonths >= 12
        val exempt = if (grossGain > 0) exemptionAmount.coerceAtLeast(0.0) else 0.0
        val taxableGain = (grossGain - exempt).coerceAtLeast(0.0)
        val estTax = taxableGain * (taxRatePct.coerceIn(0.0, 50.0) / 100.0)
        val postTaxProceeds = sell - estTax
        return CalculatorResult(
            headlineLabel = "Post-Tax Net Gain",
            headlineValue = CurrencyFormatter.format(grossGain - estTax, currency),
            metrics = listOf(
                "Gross Gain/Loss" to CurrencyFormatter.format(grossGain, currency),
                "Holding Type" to if (isLongTerm) "Long-Term (≥12 mo)" else "Short-Term (<12 mo)",
                "Taxable Gain" to CurrencyFormatter.format(taxableGain, currency),
                "Est. Tax Payable" to CurrencyFormatter.format(estTax, currency)
            ),
            steps = listOf(
                "Capital Gain = Sell Value − Buy Value = ${CurrencyFormatter.format(grossGain, currency)}.",
                "Exemption applied: ${CurrencyFormatter.format(exempt, currency)} (editable for India equity LTCG or your country's rules).",
                "Tax Rate entered: ${InrFormatter.formatDecimal(taxRatePct, 1)}% → Estimated Tax = ${CurrencyFormatter.format(estTax, currency)}.",
                "Always verify latest capital gains tax rates for your country and asset class."
            ),
            bars = listOf(
                ChartBarPoint("Buy", buy, 0.0),
                ChartBarPoint("Sell", postTaxProceeds, estTax)
            ),
            primaryLegend = "Net Value",
            secondaryLegend = "Est. Tax",
            summaryForHistory = "Capital Gain ${CurrencyFormatter.format(grossGain - estTax, currency)} net after ${InrFormatter.formatDecimal(taxRatePct, 1)}% tax"
        )
    }

    fun calculateFd(
        principal: Double,
        annualRatePct: Double,
        years: Double,
        compoundingPerYear: Int = 4,
        currency: String = "INR"
    ): CalculatorResult {
        val p = principal.coerceAtLeast(500.0)
        val r = annualRatePct.coerceIn(0.5, 20.0) / 100.0
        val t = years.coerceIn(0.25, 40.0)
        val n = compoundingPerYear.coerceIn(1, 12)
        val maturity = p * (1.0 + r / n).pow(n * t)
        val gain = maturity - p
        val stepsCount = maxOf(1, t.toInt())
        val bars = (1..minOf(stepsCount, 6)).map { i ->
            val yr = t * (i.toDouble() / minOf(stepsCount, 6))
            val v = p * (1.0 + r / n).pow(n * yr)
            ChartBarPoint("Y${InrFormatter.formatDecimal(yr, 0)}", p, v - p)
        }
        return CalculatorResult(
            headlineLabel = "FD Maturity Value",
            headlineValue = CurrencyFormatter.format(maturity, currency),
            metrics = listOf(
                "Principal Deposited" to CurrencyFormatter.format(p, currency),
                "Interest Earned" to CurrencyFormatter.format(gain, currency),
                "Compounding" to "${n}× / year",
                "Rate (p.a.)" to "${InrFormatter.formatDecimal(annualRatePct, 2)}%"
            ),
            steps = listOf(
                "Formula: A = P × (1 + r/n)^(n × t), where n = $n compounding periods per year.",
                "Bank FD rates are typically guaranteed for the chosen tenure; interest is generally taxable at your income slab."
            ),
            bars = bars,
            primaryLegend = "Principal",
            secondaryLegend = "Interest",
            summaryForHistory = "FD ${CurrencyFormatter.format(maturity, currency)} on ${CurrencyFormatter.formatCompact(p, currency)} @ ${InrFormatter.formatDecimal(annualRatePct, 1)}%"
        )
    }

    fun calculateRd(
        monthlyDeposit: Double,
        annualRatePct: Double,
        years: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val m = monthlyDeposit.coerceAtLeast(100.0)
        val months = (years.coerceIn(0.5, 25.0) * 12.0).toInt().coerceAtLeast(1)
        val r = annualRatePct.coerceIn(0.5, 20.0) / 100.0 / 4.0
        var maturity = 0.0
        for (i in 1..months) {
            val quartersLeft = (months - i + 1) / 3.0
            maturity += m * (1.0 + r).pow(quartersLeft)
        }
        val invested = m * months
        val gain = maturity - invested
        return CalculatorResult(
            headlineLabel = "RD Maturity Value",
            headlineValue = CurrencyFormatter.format(maturity, currency),
            metrics = listOf(
                "Total Deposited" to CurrencyFormatter.format(invested, currency),
                "Interest Earned" to CurrencyFormatter.format(gain, currency),
                "Tenure" to "$months months",
                "Rate (p.a.)" to "${InrFormatter.formatDecimal(annualRatePct, 2)}%"
            ),
            steps = listOf(
                "Recurring Deposit uses quarterly compounding on each monthly installment.",
                "Good for building disciplined short-to-medium term savings with predictable interest."
            ),
            bars = listOf(
                ChartBarPoint("Deposited", invested, 0.0),
                ChartBarPoint("Maturity", invested, gain)
            ),
            primaryLegend = "Deposited",
            secondaryLegend = "Interest",
            summaryForHistory = "RD ${CurrencyFormatter.format(maturity, currency)} (${CurrencyFormatter.format(m, currency)}/mo @ ${InrFormatter.formatDecimal(annualRatePct, 1)}%)"
        )
    }

    fun calculateSip(
        monthlyAmount: Double,
        expectedAnnualReturnPct: Double,
        years: Double,
        stepUpAnnualPct: Double = 0.0,
        currency: String = "INR"
    ): CalculatorResult {
        val totalYears = years.coerceIn(1.0, 45.0).toInt()
        val monthlyRate = expectedAnnualReturnPct.coerceIn(0.1, 40.0) / 12.0 / 100.0
        val stepUp = stepUpAnnualPct.coerceIn(0.0, 50.0) / 100.0
        var balance = 0.0
        var invested = 0.0
        var currentSip = monthlyAmount.coerceAtLeast(100.0)
        val bars = mutableListOf<ChartBarPoint>()
        val step = maxOf(1, (totalYears + 5) / 6)

        for (yr in 1..totalYears) {
            repeat(12) {
                balance = (balance + currentSip) * (1.0 + monthlyRate)
                invested += currentSip
            }
            if (yr % step == 0 || yr == totalYears) {
                bars.add(ChartBarPoint("Y$yr", invested, (balance - invested).coerceAtLeast(0.0)))
            }
            currentSip *= (1.0 + stepUp)
        }
        val gain = (balance - invested).coerceAtLeast(0.0)
        return CalculatorResult(
            headlineLabel = if (stepUp > 0) "Step-Up SIP Est. Value" else "SIP Estimated Value",
            headlineValue = CurrencyFormatter.format(balance, currency),
            metrics = listOf(
                "Total Invested" to CurrencyFormatter.format(invested, currency),
                "Est. Wealth Gain" to CurrencyFormatter.format(gain, currency),
                "Assumed Return" to "${InrFormatter.formatDecimal(expectedAnnualReturnPct, 1)}% (Est.)",
                "Annual Step-Up" to "${InrFormatter.formatDecimal(stepUpAnnualPct, 0)}%"
            ),
            steps = listOf(
                "Assumes monthly compounding at ${InrFormatter.formatDecimal(expectedAnnualReturnPct, 1)}% p.a. (market-linked, NOT guaranteed).",
                if (stepUp > 0) "Monthly SIP increases by ${InrFormatter.formatDecimal(stepUpAnnualPct, 0)}% after every 12 months."
                else "Each monthly deposit compounds for the remaining months of the horizon.",
                "Actual mutual fund returns fluctuate with markets."
            ),
            bars = bars,
            primaryLegend = "Invested",
            secondaryLegend = "Est. Gain",
            summaryForHistory = "SIP ${CurrencyFormatter.formatCompact(balance, currency)} (${CurrencyFormatter.format(monthlyAmount, currency)}/mo × ${totalYears}y)"
        )
    }

    fun calculateLumpsum(
        amount: Double,
        expectedAnnualReturnPct: Double,
        years: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val p = amount.coerceAtLeast(100.0)
        val r = expectedAnnualReturnPct.coerceIn(0.1, 40.0) / 100.0
        val y = years.coerceIn(1.0, 45.0).toInt()
        val fv = p * (1.0 + r).pow(y)
        val gain = fv - p
        val step = maxOf(1, (y + 5) / 6)
        val bars = (1..y).filter { it % step == 0 || it == y }.map { yr ->
            val v = p * (1.0 + r).pow(yr)
            ChartBarPoint("Y$yr", p, v - p)
        }
        return CalculatorResult(
            headlineLabel = "Estimated Future Value",
            headlineValue = CurrencyFormatter.format(fv, currency),
            metrics = listOf(
                "Invested" to CurrencyFormatter.format(p, currency),
                "Est. Gain" to CurrencyFormatter.format(gain, currency),
                "Multiple" to "${InrFormatter.formatDecimal(fv / p, 2)}×",
                "Assumed Rate" to "${InrFormatter.formatDecimal(expectedAnnualReturnPct, 1)}% (Est.)"
            ),
            steps = listOf(
                "Future Value = Principal × (1 + r)^t = ${CurrencyFormatter.format(fv, currency)}.",
                "Market-linked lumpsum investments fluctuate and carry no guaranteed return."
            ),
            bars = bars,
            primaryLegend = "Principal",
            secondaryLegend = "Est. Gain",
            summaryForHistory = "Lumpsum ${CurrencyFormatter.formatCompact(fv, currency)} on ${CurrencyFormatter.formatCompact(p, currency)} for ${y}y"
        )
    }

    fun calculatePpf(
        yearlyDeposit: Double,
        annualRatePct: Double = 7.1,
        years: Int = 15,
        currency: String = "INR"
    ): CalculatorResult {
        val y = years.coerceIn(15, 50)
        val dep = yearlyDeposit.coerceIn(500.0, 150_000.0)
        val r = annualRatePct.coerceIn(1.0, 15.0) / 100.0
        var balance = 0.0
        val bars = mutableListOf<ChartBarPoint>()
        val step = maxOf(1, (y + 5) / 6)
        for (yr in 1..y) {
            balance = (balance + dep) * (1.0 + r)
            if (yr % step == 0 || yr == y) {
                val inv = dep * yr
                bars.add(ChartBarPoint("Y$yr", inv, (balance - inv).coerceAtLeast(0.0)))
            }
        }
        val invested = dep * y
        val interest = balance - invested
        return CalculatorResult(
            headlineLabel = "PPF Maturity (${y} yrs)",
            headlineValue = CurrencyFormatter.format(balance, currency),
            metrics = listOf(
                "Total Invested" to CurrencyFormatter.format(invested, currency),
                "Tax-Free Interest" to CurrencyFormatter.format(interest, currency),
                "Reference Rate" to "${InrFormatter.formatDecimal(annualRatePct, 2)}% (Govt.)",
                "Lock-in Period" to "15 years"
            ),
            steps = listOf(
                "Assumes deposit at start of each financial year for maximum interest. Annual Govt. cap is ₹1,50,000.",
                "Interest rate is reviewed quarterly by the Ministry of Finance (reference rate ${InrFormatter.formatDecimal(annualRatePct, 2)}%)."
            ),
            bars = bars,
            primaryLegend = "Invested",
            secondaryLegend = "Interest",
            summaryForHistory = "PPF ${CurrencyFormatter.formatCompact(balance, currency)} (${CurrencyFormatter.format(dep, currency)}/yr × ${y}y)"
        )
    }

    fun calculateSwp(
        initialCorpus: Double,
        monthlyWithdrawal: Double,
        annualReturnPct: Double,
        years: Int,
        currency: String = "INR"
    ): CalculatorResult {
        val r = annualReturnPct.coerceIn(0.0, 30.0) / 12.0 / 100.0
        val months = years.coerceIn(1, 40) * 12
        var balance = initialCorpus.coerceAtLeast(1000.0)
        var withdrawn = 0.0
        var depletedMonth: Int? = null
        val bars = mutableListOf<ChartBarPoint>()
        val stepYr = maxOf(1, (years + 5) / 6)

        for (m in 1..months) {
            balance = balance * (1.0 + r) - monthlyWithdrawal
            if (balance <= 0.0) {
                withdrawn += (monthlyWithdrawal + balance).coerceAtLeast(0.0)
                balance = 0.0
                if (depletedMonth == null) depletedMonth = m
                break
            } else {
                withdrawn += monthlyWithdrawal
            }
            if (m % (stepYr * 12) == 0 || m == months) {
                bars.add(ChartBarPoint("Y${m / 12}", balance, withdrawn))
            }
        }
        return CalculatorResult(
            headlineLabel = "Remaining Corpus",
            headlineValue = CurrencyFormatter.format(balance, currency),
            metrics = listOf(
                "Total Withdrawn" to CurrencyFormatter.format(withdrawn, currency),
                "Monthly Payout" to CurrencyFormatter.format(monthlyWithdrawal, currency),
                "Status" to if (depletedMonth != null) "Depletes in ${depletedMonth} mo" else "Lasts full $years yrs",
                "Est. Return" to "${InrFormatter.formatDecimal(annualReturnPct, 1)}% p.a."
            ),
            steps = listOf(
                "SWP (Systematic Withdrawal Plan) deducts a fixed monthly amount while the remaining balance continues to earn estimated market returns.",
                if (depletedMonth != null) "Warning: At this withdrawal rate, corpus runs out in ${depletedMonth / 12} yr ${depletedMonth % 12} mo."
                else "Corpus remains positive throughout the $years-year horizon under assumed steady return."
            ),
            bars = bars.ifEmpty { listOf(ChartBarPoint("End", balance, withdrawn)) },
            primaryLegend = "Remaining",
            secondaryLegend = "Withdrawn",
            summaryForHistory = "SWP ${CurrencyFormatter.format(monthlyWithdrawal, currency)}/mo → ${CurrencyFormatter.formatCompact(balance, currency)} left"
        )
    }

    fun calculateExpenseRatioImpact(
        monthlySip: Double,
        years: Int,
        grossReturnPct: Double,
        directFeePct: Double,
        regularFeePct: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val directNet = (grossReturnPct - directFeePct).coerceAtLeast(0.1)
        val regularNet = (grossReturnPct - regularFeePct).coerceAtLeast(0.1)
        val directResult = sipFinalValue(monthlySip, directNet, years)
        val regularResult = sipFinalValue(monthlySip, regularNet, years)
        val feeDrag = (directResult - regularResult).coerceAtLeast(0.0)
        return CalculatorResult(
            headlineLabel = "Extra Wealth in Direct Plan",
            headlineValue = CurrencyFormatter.format(feeDrag, currency),
            metrics = listOf(
                "Direct (${InrFormatter.formatDecimal(directFeePct, 2)}% fee)" to CurrencyFormatter.format(directResult, currency),
                "Regular (${InrFormatter.formatDecimal(regularFeePct, 2)}% fee)" to CurrencyFormatter.format(regularResult, currency),
                "Fee Difference" to "${InrFormatter.formatDecimal((regularFeePct - directFeePct).coerceAtLeast(0.0), 2)}%",
                "Horizon" to "$years yrs"
            ),
            steps = listOf(
                "Expense Ratio is an annual fund fee deducted silently from daily NAV.",
                "Even a small fee gap compounds over $years years into ${CurrencyFormatter.format(feeDrag, currency)}."
            ),
            bars = listOf(
                ChartBarPoint("Direct", directResult, 0.0),
                ChartBarPoint("Regular", regularResult, feeDrag)
            ),
            primaryLegend = "Ending Corpus",
            secondaryLegend = "Fee Drag",
            summaryForHistory = "Expense ratio gap saves ${CurrencyFormatter.formatCompact(feeDrag, currency)} over ${years}y"
        )
    }

    private fun sipFinalValue(monthly: Double, annualPct: Double, years: Int): Double {
        val r = annualPct / 12.0 / 100.0
        var bal = 0.0
        repeat(years * 12) { bal = (bal + monthly) * (1.0 + r) }
        return bal
    }

    /**
     * Side-by-side comparison across FD, RD, SIP, PPF, NSC, Lumpsum, and Gold.
     * Clearly labels guaranteed sovereign/bank rates vs estimated market-linked returns.
     */
    fun compareInvestments(
        totalBudget: Double,
        years: Int,
        fdRatePct: Double = 6.75,
        rdRatePct: Double = 6.5,
        ppfRatePct: Double = 7.1,
        nscRatePct: Double = 7.7,
        sipEstPct: Double = 12.0,
        lumpsumEstPct: Double = 11.5,
        goldEstPct: Double = 9.0
    ): List<InvestmentComparisonRow> {
        val inv = totalBudget.coerceAtLeast(1000.0)
        val y = years.coerceIn(1, 35)
        val monthly = inv / (y * 12.0)

        val fdMat = inv * (1.0 + (fdRatePct / 100.0) / 4.0).pow(4.0 * y)
        val rdMat = run {
            val r = rdRatePct / 100.0 / 4.0
            val mCount = y * 12
            var sum = 0.0
            for (i in 1..mCount) sum += monthly * (1.0 + r).pow((mCount - i + 1) / 3.0)
            sum
        }
        val sipMat = sipFinalValue(monthly, sipEstPct, y)
        val ppfMat = run {
            val yearly = inv / y
            var bal = 0.0
            val r = ppfRatePct / 100.0
            repeat(y) { bal = (bal + yearly) * (1.0 + r) }
            bal
        }
        val nscMat = inv * (1.0 + nscRatePct / 100.0).pow(y)
        val lumpsumMat = inv * (1.0 + lumpsumEstPct / 100.0).pow(y)
        val goldMat = inv * (1.0 + goldEstPct / 100.0).pow(y)

        return listOf(
            InvestmentComparisonRow(
                id = "fd", name = "Fixed Deposit (FD)", isGuaranteed = true,
                rateLabel = "${InrFormatter.formatDecimal(fdRatePct, 2)}% (Fixed)", annualRatePct = fdRatePct,
                totalInvested = inv, estimatedGain = fdMat - inv, maturityValue = fdMat,
                riskLevel = "Very Low", lockInPeriod = "7 days – 10 yrs (5 yrs tax-saver)",
                liquidity = "High (small premature penalty)",
                taxImplication = "Interest taxed at income slab",
                simpleExplanation = "Lumpsum deposit with a bank at a fixed interest rate. Safe and predictable."
            ),
            InvestmentComparisonRow(
                id = "rd", name = "Recurring Deposit (RD)", isGuaranteed = true,
                rateLabel = "${InrFormatter.formatDecimal(rdRatePct, 2)}% (Fixed)", annualRatePct = rdRatePct,
                totalInvested = inv, estimatedGain = rdMat - inv, maturityValue = rdMat,
                riskLevel = "Very Low", lockInPeriod = "6 months – 10 yrs",
                liquidity = "Medium-High (small penalty)",
                taxImplication = "Interest taxed at income slab",
                simpleExplanation = "Monthly fixed savings deposit at a bank with guaranteed interest."
            ),
            InvestmentComparisonRow(
                id = "ppf", name = "PPF (Govt. Scheme)", isGuaranteed = true,
                rateLabel = "${InrFormatter.formatDecimal(ppfRatePct, 2)}% (Ref. Govt.)", annualRatePct = ppfRatePct,
                totalInvested = inv, estimatedGain = ppfMat - inv, maturityValue = ppfMat,
                riskLevel = "Sovereign (Lowest)", lockInPeriod = "15 years (partial withdrawal Yr 7+)",
                liquidity = "Low (long-term lock-in)",
                taxImplication = "Tax-free interest & maturity (EEE)*",
                simpleExplanation = "Government-backed retirement-style tax-free savings account (max ₹1.5L/yr)."
            ),
            InvestmentComparisonRow(
                id = "nsc", name = "NSC (Post Office)", isGuaranteed = true,
                rateLabel = "${InrFormatter.formatDecimal(nscRatePct, 2)}% (Ref. Govt.)", annualRatePct = nscRatePct,
                totalInvested = inv, estimatedGain = nscMat - inv, maturityValue = nscMat,
                riskLevel = "Sovereign (Lowest)", lockInPeriod = "5 years",
                liquidity = "Low (fixed 5-yr maturity)",
                taxImplication = "Interest taxable; 80C eligible (Old Regime)",
                simpleExplanation = "Safe 5-year fixed certificate backed by the Government of India."
            ),
            InvestmentComparisonRow(
                id = "sip", name = "Mutual Fund SIP", isGuaranteed = false,
                rateLabel = "~${InrFormatter.formatDecimal(sipEstPct, 1)}% (Est. Market)", annualRatePct = sipEstPct,
                totalInvested = inv, estimatedGain = sipMat - inv, maturityValue = sipMat,
                riskLevel = "Moderate – High", lockInPeriod = "None (3 yrs for ELSS)",
                liquidity = "High (redeem in 1–3 days)",
                taxImplication = "Equity STCG/LTCG capital gains tax",
                simpleExplanation = "Invests monthly across stocks/funds. Higher growth potential, NOT guaranteed."
            ),
            InvestmentComparisonRow(
                id = "lumpsum", name = "Equity Lumpsum", isGuaranteed = false,
                rateLabel = "~${InrFormatter.formatDecimal(lumpsumEstPct, 1)}% (Est. Market)", annualRatePct = lumpsumEstPct,
                totalInvested = inv, estimatedGain = lumpsumMat - inv, maturityValue = lumpsumMat,
                riskLevel = "High", lockInPeriod = "None (recommend 5+ yrs)",
                liquidity = "High",
                taxImplication = "Equity STCG/LTCG capital gains tax",
                simpleExplanation = "One-time market investment. All capital faces market ups & downs immediately."
            ),
            InvestmentComparisonRow(
                id = "gold", name = "Gold (ETF / Digital)", isGuaranteed = false,
                rateLabel = "~${InrFormatter.formatDecimal(goldEstPct, 1)}% (Est. Hist.)", annualRatePct = goldEstPct,
                totalInvested = inv, estimatedGain = goldMat - inv, maturityValue = goldMat,
                riskLevel = "Moderate", lockInPeriod = "None (market traded)",
                liquidity = "High",
                taxImplication = "Capital gains tax per holding period",
                simpleExplanation = "Hedge against inflation & currency weakness; prices fluctuate globally."
            )
        )
    }
}

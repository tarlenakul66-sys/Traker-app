package com.example.domain.finance

import com.example.domain.CalculatorEngines
import com.example.domain.CalculatorResult
import com.example.domain.ChartBarPoint
import com.example.util.CurrencyFormatter
import com.example.util.InrFormatter
import kotlin.math.ceil
import kotlin.math.pow

object BankingAdvancedEngines {

    fun calculateCreditCardEmi(
        purchaseAmount: Double,
        annualRatePct: Double,
        months: Int,
        processingFeePct: Double = 1.5,
        gstOnChargesPct: Double = 18.0,
        currency: String = "INR"
    ): CalculatorResult {
        val p = purchaseAmount.coerceAtLeast(500.0)
        val n = months.coerceIn(3, 60)
        val r = annualRatePct.coerceIn(0.1, 48.0) / 12.0 / 100.0
        val factor = (1.0 + r).pow(n)
        val emi = p * r * factor / (factor - 1.0)
        val totalInterest = (emi * n) - p
        val fee = p * (processingFeePct.coerceIn(0.0, 5.0) / 100.0)
        val gst = (totalInterest + fee) * (gstOnChargesPct.coerceIn(0.0, 30.0) / 100.0)
        val totalCost = p + totalInterest + fee + gst
        return CalculatorResult(
            headlineLabel = "Effective Monthly Payment",
            headlineValue = CurrencyFormatter.format(emi + (gst + fee) / n, currency),
            metrics = listOf(
                "Base EMI" to CurrencyFormatter.format(emi, currency),
                "Interest" to CurrencyFormatter.format(totalInterest, currency),
                "Fee + GST" to CurrencyFormatter.format(fee + gst, currency),
                "True Total Cost" to CurrencyFormatter.format(totalCost, currency)
            ),
            steps = listOf(
                "Credit card EMIs carry interest PLUS processing fee (${InrFormatter.formatDecimal(processingFeePct, 1)}%) and GST (${InrFormatter.formatDecimal(gstOnChargesPct, 0)}%) on interest & fees.",
                "Extra cost above sticker price = ${CurrencyFormatter.format(totalCost - p, currency)}."
            ),
            bars = listOf(
                ChartBarPoint("Cash", p, 0.0),
                ChartBarPoint("Card EMI", p, totalInterest + fee + gst)
            ),
            primaryLegend = "Principal",
            secondaryLegend = "Interest+Fee+GST",
            summaryForHistory = "Card EMI ${CurrencyFormatter.format(totalCost, currency)} total for ${CurrencyFormatter.format(p, currency)}"
        )
    }

    fun calculateLoanEligibility(
        netMonthlyIncome: Double,
        existingMonthlyEmi: Double,
        foirPct: Double,
        annualRatePct: Double,
        tenureYears: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val maxTotalEmi = netMonthlyIncome.coerceAtLeast(0.0) * (foirPct.coerceIn(20.0, 70.0) / 100.0)
        val availableEmi = (maxTotalEmi - existingMonthlyEmi.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val r = annualRatePct.coerceIn(0.5, 36.0) / 12.0 / 100.0
        val n = (tenureYears.coerceIn(1.0, 35.0) * 12.0).toInt()
        val factor = (1.0 + r).pow(n)
        val eligibleLoan = if (availableEmi > 0) availableEmi * (factor - 1.0) / (r * factor) else 0.0
        return CalculatorResult(
            headlineLabel = "Est. Max Loan Eligibility",
            headlineValue = CurrencyFormatter.format(eligibleLoan, currency),
            metrics = listOf(
                "Max Total EMI (${InrFormatter.formatDecimal(foirPct, 0)}%)" to CurrencyFormatter.format(maxTotalEmi, currency),
                "Available EMI" to CurrencyFormatter.format(availableEmi, currency),
                "Existing EMIs" to CurrencyFormatter.format(existingMonthlyEmi, currency),
                "Tenure" to CalculatorEngines.formatTenureYearsAndMonths(n)
            ),
            steps = listOf(
                "FOIR (Fixed Obligation to Income Ratio) caps total EMIs at ${InrFormatter.formatDecimal(foirPct, 0)}% of take-home income.",
                "Banks also check credit score (750+ ideal), age, and property/collateral value."
            ),
            bars = listOf(
                ChartBarPoint("Used EMI", existingMonthlyEmi, 0.0),
                ChartBarPoint("Free EMI", availableEmi, 0.0)
            ),
            primaryLegend = "Monthly EMI Capacity",
            summaryForHistory = "Loan Eligibility ~${CurrencyFormatter.formatCompact(eligibleLoan, currency)}"
        )
    }

    fun calculateLoanPrepayment(
        balancePrincipal: Double,
        annualRatePct: Double,
        remainingYears: Double,
        extraMonthlyPayment: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val p = balancePrincipal.coerceAtLeast(1000.0)
        val r = annualRatePct.coerceIn(0.5, 36.0) / 12.0 / 100.0
        val n = (remainingYears.coerceIn(1.0, 35.0) * 12.0).toInt()
        val factor = (1.0 + r).pow(n)
        val baseEmi = p * r * factor / (factor - 1.0)
        val baseInterest = (baseEmi * n) - p

        var bal = p
        var newMonths = 0
        var newTotalPaid = 0.0
        val extra = extraMonthlyPayment.coerceAtLeast(0.0)
        while (bal > 1.0 && newMonths < 600) {
            val interest = bal * r
            val pay = minOf(bal + interest, baseEmi + extra)
            bal = (bal + interest - pay).coerceAtLeast(0.0)
            newTotalPaid += pay
            newMonths++
        }
        val newInterest = (newTotalPaid - p).coerceAtLeast(0.0)
        val interestSaved = (baseInterest - newInterest).coerceAtLeast(0.0)
        val monthsSaved = (n - newMonths).coerceAtLeast(0)
        return CalculatorResult(
            headlineLabel = "Total Interest Saved",
            headlineValue = CurrencyFormatter.format(interestSaved, currency),
            metrics = listOf(
                "Time Saved" to CalculatorEngines.formatTenureYearsAndMonths(monthsSaved.coerceAtLeast(1)).let { if (monthsSaved == 0) "0 mo" else it },
                "Original Interest" to CurrencyFormatter.format(baseInterest, currency),
                "New Interest" to CurrencyFormatter.format(newInterest, currency),
                "New Payoff" to CalculatorEngines.formatTenureYearsAndMonths(newMonths)
            ),
            steps = listOf(
                "Base EMI = ${CurrencyFormatter.format(baseEmi, currency)}/mo over $n months.",
                "Adding ${CurrencyFormatter.format(extra, currency)}/mo directly reduces principal, avoiding compounding interest.",
                "Confirm with your lender that floating-rate loans have zero prepayment penalty."
            ),
            bars = listOf(
                ChartBarPoint("Normal", p, baseInterest),
                ChartBarPoint("Prepay", p, newInterest)
            ),
            primaryLegend = "Principal",
            secondaryLegend = "Interest",
            summaryForHistory = "Prepay saves ${CurrencyFormatter.formatCompact(interestSaved, currency)} & $monthsSaved mo"
        )
    }

    fun calculateBalanceTransfer(
        outstandingLoan: Double,
        oldRatePct: Double,
        newRatePct: Double,
        remainingYears: Double,
        transferFee: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val p = outstandingLoan.coerceAtLeast(1000.0)
        val n = (remainingYears.coerceIn(1.0, 30.0) * 12.0).toInt()
        val oldEmi = emiValue(p, oldRatePct, n)
        val newEmi = emiValue(p, newRatePct, n)
        val oldTotal = oldEmi * n
        val newTotal = newEmi * n + transferFee.coerceAtLeast(0.0)
        val netSaving = oldTotal - newTotal
        return CalculatorResult(
            headlineLabel = if (netSaving >= 0) "Net Savings from Transfer" else "Net Extra Cost",
            headlineValue = CurrencyFormatter.format(netSaving, currency),
            metrics = listOf(
                "Old EMI" to CurrencyFormatter.format(oldEmi, currency),
                "New EMI" to CurrencyFormatter.format(newEmi, currency),
                "Monthly Drop" to CurrencyFormatter.format(oldEmi - newEmi, currency),
                "Processing Fee" to CurrencyFormatter.format(transferFee, currency)
            ),
            steps = listOf(
                "Old Total Payable = ${CurrencyFormatter.format(oldTotal, currency)}.",
                "New Total + Transfer Fee = ${CurrencyFormatter.format(newTotal, currency)}.",
                if (netSaving > 0) "Switching looks worthwhile if fee is recovered quickly."
                else "Transfer fee outweighs the rate reduction — stay or negotiate with current lender."
            ),
            bars = listOf(
                ChartBarPoint("Old Loan", oldTotal, 0.0),
                ChartBarPoint("New+Fee", newEmi * n, transferFee.coerceAtLeast(0.0))
            ),
            primaryLegend = "Loan Payable",
            secondaryLegend = "Transfer Fee",
            summaryForHistory = "Balance transfer net ${CurrencyFormatter.format(netSaving, currency)}"
        )
    }

    fun calculateDebtPayoff(
        debt1Balance: Double,
        debt1RatePct: Double,
        debt2Balance: Double,
        debt2RatePct: Double,
        monthlyBudget: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val totalDebt = debt1Balance.coerceAtLeast(0.0) + debt2Balance.coerceAtLeast(0.0)
        val budget = monthlyBudget.coerceAtLeast(100.0)
        val avgRate = if (totalDebt > 0) {
            (debt1Balance * debt1RatePct + debt2Balance * debt2RatePct) / totalDebt
        } else 0.0
        val avalanche = simulateTwoDebts(debt1Balance, debt1RatePct, debt2Balance, debt2RatePct, budget, prioritizeHighestRate = true)
        val snowball = simulateTwoDebts(debt1Balance, debt1RatePct, debt2Balance, debt2RatePct, budget, prioritizeHighestRate = false)
        val saved = (snowball.second - avalanche.second).coerceAtLeast(0.0)
        return CalculatorResult(
            headlineLabel = "Avalanche Payoff Time",
            headlineValue = if (avalanche.first >= 600) "50+ yrs (raise budget)" else CalculatorEngines.formatTenureYearsAndMonths(avalanche.first.coerceAtLeast(1)),
            metrics = listOf(
                "Avalanche Interest" to CurrencyFormatter.format(avalanche.second, currency),
                "Snowball Interest" to CurrencyFormatter.format(snowball.second, currency),
                "Interest Saved" to CurrencyFormatter.format(saved, currency),
                "Weighted Rate" to "${InrFormatter.formatDecimal(avgRate, 1)}% p.a."
            ),
            steps = listOf(
                "Avalanche clears the highest-interest debt first — mathematically saves the most money.",
                "Snowball clears the smallest balance first — gives faster psychological wins."
            ),
            bars = listOf(
                ChartBarPoint("Avalanche", totalDebt, avalanche.second),
                ChartBarPoint("Snowball", totalDebt, snowball.second)
            ),
            primaryLegend = "Principal",
            secondaryLegend = "Interest",
            summaryForHistory = "Debt payoff ${avalanche.first} mo (saves ${CurrencyFormatter.format(saved, currency)} w/ Avalanche)"
        )
    }

    private fun simulateTwoDebts(
        b1: Double, r1: Double, b2: Double, r2: Double, monthlyBudget: Double, prioritizeHighestRate: Boolean
    ): Pair<Int, Double> {
        var bal1 = b1.coerceAtLeast(0.0)
        var bal2 = b2.coerceAtLeast(0.0)
        val mr1 = r1.coerceIn(0.0, 60.0) / 12.0 / 100.0
        val mr2 = r2.coerceIn(0.0, 60.0) / 12.0 / 100.0
        var totalInt = 0.0
        var m = 0
        while ((bal1 > 1.0 || bal2 > 1.0) && m < 600) {
            val i1 = bal1 * mr1
            val i2 = bal2 * mr2
            totalInt += i1 + i2
            bal1 += i1; bal2 += i2
            var cash = monthlyBudget
            val firstIsOne = if (prioritizeHighestRate) r1 >= r2 else bal1 <= bal2
            if (firstIsOne) {
                if (bal1 > 0) { val pay = minOf(bal1, cash); bal1 -= pay; cash -= pay }
                if (bal2 > 0 && cash > 0) { val pay = minOf(bal2, cash); bal2 -= pay }
            } else {
                if (bal2 > 0) { val pay = minOf(bal2, cash); bal2 -= pay; cash -= pay }
                if (bal1 > 0 && cash > 0) { val pay = minOf(bal1, cash); bal1 -= pay }
            }
            m++
        }
        return m to totalInt
    }

    fun calculateOverdraftInterest(
        amountUsed: Double,
        annualRatePct: Double,
        daysUsed: Int,
        currency: String = "INR"
    ): CalculatorResult {
        val amt = amountUsed.coerceAtLeast(0.0)
        val days = daysUsed.coerceIn(1, 365)
        val dailyCost = amt * (annualRatePct.coerceIn(0.1, 48.0) / 100.0) / 365.0
        val totalInt = dailyCost * days
        return CalculatorResult(
            headlineLabel = "Overdraft Interest Cost",
            headlineValue = CurrencyFormatter.format(totalInt, currency, 2),
            metrics = listOf(
                "Daily Interest" to CurrencyFormatter.format(dailyCost, currency, 2),
                "Amount Used" to CurrencyFormatter.format(amt, currency),
                "Days Used" to "$days days",
                "Total Payable" to CurrencyFormatter.format(amt + totalInt, currency, 2)
            ),
            steps = listOf(
                "Overdraft charges interest ONLY on the exact amount utilized and exact number of days (daily reducing balance).",
                "Formula: Amount × Annual Rate ÷ 365 × Days."
            ),
            bars = listOf(ChartBarPoint("OD Cost", amt, totalInt)),
            primaryLegend = "Principal",
            secondaryLegend = "OD Interest",
            summaryForHistory = "OD Interest ${CurrencyFormatter.format(totalInt, currency, 2)} for $days days"
        )
    }

    fun calculateEmergencyFund(
        monthlyEssentials: Double,
        monthsCover: Int,
        existingSavings: Double,
        monthlySavingCapacity: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val target = monthlyEssentials.coerceAtLeast(0.0) * monthsCover.coerceIn(1, 24)
        val gap = (target - existingSavings.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val monthsToBuild = if (gap <= 0) 0 else if (monthlySavingCapacity > 0) ceil(gap / monthlySavingCapacity).toInt() else -1
        return CalculatorResult(
            headlineLabel = "Emergency Fund Target",
            headlineValue = CurrencyFormatter.format(target, currency),
            metrics = listOf(
                "Existing Buffer" to CurrencyFormatter.format(existingSavings, currency),
                "Shortfall / Gap" to CurrencyFormatter.format(gap, currency),
                "Coverage" to "$monthsCover months",
                "Time to Complete" to when {
                    monthsToBuild == 0 -> "Fully funded!"
                    monthsToBuild < 0 -> "Set monthly saving"
                    else -> CalculatorEngines.formatTenureYearsAndMonths(monthsToBuild)
                }
            ),
            steps = listOf(
                "Keep emergency funds in high-liquidity accounts (savings, sweep-in FD, or liquid fund) — avoid stocks or crypto.",
                "Recommended: 3–6 months for salaried; 6–12 months for freelancers or business owners."
            ),
            bars = listOf(
                ChartBarPoint("Saved", existingSavings, 0.0),
                ChartBarPoint("Target", target, gap)
            ),
            primaryLegend = "Buffer",
            secondaryLegend = "Gap",
            summaryForHistory = "Emergency fund target ${CurrencyFormatter.formatCompact(target, currency)} ($monthsCover mo)"
        )
    }

    fun calculateCompoundComparison(
        principal: Double,
        rateAPct: Double,
        rateBPct: Double,
        years: Int,
        currency: String = "INR"
    ): CalculatorResult {
        val p = principal.coerceAtLeast(100.0)
        val y = years.coerceIn(1, 45)
        val valA = p * (1.0 + rateAPct.coerceIn(0.1, 40.0) / 100.0).pow(y)
        val valB = p * (1.0 + rateBPct.coerceIn(0.1, 40.0) / 100.0).pow(y)
        val diff = kotlin.math.abs(valB - valA)
        return CalculatorResult(
            headlineLabel = "Compounding Difference",
            headlineValue = CurrencyFormatter.format(diff, currency),
            metrics = listOf(
                "Option A (${InrFormatter.formatDecimal(rateAPct, 1)}%)" to CurrencyFormatter.format(valA, currency),
                "Option B (${InrFormatter.formatDecimal(rateBPct, 1)}%)" to CurrencyFormatter.format(valB, currency),
                "Higher Option" to if (valB >= valA) "Option B" else "Option A",
                "Horizon" to "$y yrs"
            ),
            steps = listOf(
                "Compares A = P × (1 + r)^t across two return rates over $y years.",
                "Even a 2–3% annual rate difference creates massive long-term divergence."
            ),
            bars = listOf(
                ChartBarPoint("Opt A", p, valA - p),
                ChartBarPoint("Opt B", p, valB - p)
            ),
            primaryLegend = "Principal",
            secondaryLegend = "Interest",
            summaryForHistory = "CI Compare diff ${CurrencyFormatter.formatCompact(diff, currency)} over ${y}y"
        )
    }

    fun calculatePurchasingPower(
        todayAmount: Double,
        annualInflationPct: Double,
        years: Int,
        currency: String = "INR"
    ): CalculatorResult {
        val amt = todayAmount.coerceAtLeast(100.0)
        val inf = annualInflationPct.coerceIn(0.1, 30.0) / 100.0
        val y = years.coerceIn(1, 50)
        val futureCost = amt * (1.0 + inf).pow(y)
        val realWorth = amt / (1.0 + inf).pow(y)
        val erosionPct = (1.0 - realWorth / amt) * 100.0
        return CalculatorResult(
            headlineLabel = "Future Value of Today's Money",
            headlineValue = CurrencyFormatter.format(realWorth, currency),
            metrics = listOf(
                "Today's Amount" to CurrencyFormatter.format(amt, currency),
                "Cost Equivalent in ${y}y" to CurrencyFormatter.format(futureCost, currency),
                "Purchasing Loss" to "${InrFormatter.formatDecimal(erosionPct, 1)}%",
                "Inflation Assumed" to "${InrFormatter.formatDecimal(annualInflationPct, 1)}% p.a."
            ),
            steps = listOf(
                "Real purchasing power = Amount ÷ (1 + inflation)^years.",
                "To buy what ${CurrencyFormatter.format(amt, currency)} buys today, you'll need ${CurrencyFormatter.format(futureCost, currency)} in $y years."
            ),
            bars = listOf(
                ChartBarPoint("Today", amt, 0.0),
                ChartBarPoint("In ${y}y", realWorth, amt - realWorth)
            ),
            primaryLegend = "Real Power",
            secondaryLegend = "Eroded by Inflation",
            summaryForHistory = "${CurrencyFormatter.formatCompact(amt, currency)} feels like ${CurrencyFormatter.formatCompact(realWorth, currency)} in ${y}y"
        )
    }

    fun calculateRealReturn(
        nominalReturnPct: Double,
        inflationPct: Double
    ): CalculatorResult {
        val n = nominalReturnPct / 100.0
        val inf = inflationPct / 100.0
        val realPct = (((1.0 + n) / (1.0 + inf)) - 1.0) * 100.0
        return CalculatorResult(
            headlineLabel = "Real (Inflation-Adjusted) Return",
            headlineValue = "${InrFormatter.formatDecimal(realPct, 2)}% p.a.",
            metrics = listOf(
                "Nominal Return" to "${InrFormatter.formatDecimal(nominalReturnPct, 2)}%",
                "Inflation Rate" to "${InrFormatter.formatDecimal(inflationPct, 2)}%",
                "Wealth Status" to if (realPct > 0) "Growing real wealth" else "Losing real value",
                "Approx. Gap" to "${InrFormatter.formatDecimal(nominalReturnPct - inflationPct, 2)}%"
            ),
            steps = listOf(
                "Exact Fisher Formula: Real Return = ((1 + Nominal) ÷ (1 + Inflation)) − 1.",
                "Note: Taxes also reduce your true after-tax real return."
            ),
            bars = listOf(
                ChartBarPoint("Nominal", nominalReturnPct.coerceAtLeast(0.0), 0.0),
                ChartBarPoint("Inflation", inflationPct.coerceAtLeast(0.0), 0.0),
                ChartBarPoint("Real", realPct.coerceAtLeast(0.0), 0.0)
            ),
            primaryLegend = "Annual Rate (%)",
            summaryForHistory = "Real return ${InrFormatter.formatDecimal(realPct, 2)}% (${InrFormatter.formatDecimal(nominalReturnPct, 1)}% − ${InrFormatter.formatDecimal(inflationPct, 1)}%)"
        )
    }

    fun calculateTaxSavingRef(
        annualIncome: Double,
        deduction80c: Double,
        deduction80d: Double,
        nps80ccd: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val totalDeductions = deduction80c.coerceIn(0.0, 150_000.0) +
            deduction80d.coerceIn(0.0, 100_000.0) +
            nps80ccd.coerceIn(0.0, 50_000.0)
        val estMarginalRate = when {
            annualIncome <= 500_000 -> 0.0
            annualIncome <= 1_000_000 -> 0.20
            else -> 0.30
        }
        val estTaxSavedOld = totalDeductions * estMarginalRate * 1.04
        val taxableAfter = (annualIncome - totalDeductions - 50_000.0).coerceAtLeast(0.0)
        return CalculatorResult(
            headlineLabel = "Est. Old-Regime Deduction Saving",
            headlineValue = CurrencyFormatter.format(estTaxSavedOld, currency),
            metrics = listOf(
                "80C (cap ₹1.5L)" to CurrencyFormatter.format(deduction80c.coerceIn(0.0, 150_000.0), currency),
                "80D + NPS" to CurrencyFormatter.format(deduction80d.coerceIn(0.0, 100_000.0) + nps80ccd.coerceIn(0.0, 50_000.0), currency),
                "Total Deductions" to CurrencyFormatter.format(totalDeductions, currency),
                "Ref. Taxable Income" to CurrencyFormatter.format(taxableAfter, currency)
            ),
            steps = listOf(
                "Illustrative reference for Indian Old Tax Regime deductions (80C max ₹1.5L, 80D health insurance, 80CCD(1B) NPS max ₹50k).",
                "New Tax Regime offers lower slab rates with fewer deductions — verify exact calculation on incometax.gov.in before filing."
            ),
            bars = listOf(
                ChartBarPoint("Income", annualIncome, 0.0),
                ChartBarPoint("Deductions", totalDeductions, estTaxSavedOld)
            ),
            primaryLegend = "Amount",
            secondaryLegend = "Est. Tax Saved",
            summaryForHistory = "Tax deduction ref saves ~${CurrencyFormatter.format(estTaxSavedOld, currency)}"
        )
    }

    fun calculatePassiveIncome(
        targetMonthlyIncome: Double,
        annualWithdrawalYieldPct: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val annualIncome = targetMonthlyIncome.coerceAtLeast(0.0) * 12.0
        val y = annualWithdrawalYieldPct.coerceIn(1.0, 15.0) / 100.0
        val requiredCorpus = annualIncome / y
        return CalculatorResult(
            headlineLabel = "Required Corpus",
            headlineValue = CurrencyFormatter.format(requiredCorpus, currency),
            metrics = listOf(
                "Monthly Goal" to CurrencyFormatter.format(targetMonthlyIncome, currency),
                "Annual Income" to CurrencyFormatter.format(annualIncome, currency),
                "Yield / SWR" to "${InrFormatter.formatDecimal(annualWithdrawalYieldPct, 1)}% p.a.",
                "Multiple" to "${InrFormatter.formatDecimal(1.0 / y, 1)}× annual"
            ),
            steps = listOf(
                "Formula: Required Corpus = Annual Income ÷ Withdrawal/Yield Rate.",
                "A common safe withdrawal rule (SWR) for long retirements is 3.5%–4% per year; higher yields carry greater risk."
            ),
            bars = listOf(
                ChartBarPoint("Annual", annualIncome, 0.0),
                ChartBarPoint("Corpus", requiredCorpus, 0.0)
            ),
            primaryLegend = "Amount",
            summaryForHistory = "Passive income ${CurrencyFormatter.format(targetMonthlyIncome, currency)}/mo needs ${CurrencyFormatter.formatCompact(requiredCorpus, currency)}"
        )
    }

    fun calculateWealthSimulator(
        currentSavings: Double,
        monthlyContribution: Double,
        years: Int,
        expectedPct: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val y = years.coerceIn(1, 45)
        val cons = simulateWealth(currentSavings, monthlyContribution, (expectedPct - 3.0).coerceAtLeast(2.0), y)
        val base = simulateWealth(currentSavings, monthlyContribution, expectedPct, y)
        val opt = simulateWealth(currentSavings, monthlyContribution, expectedPct + 3.0, y)
        return CalculatorResult(
            headlineLabel = "Base Scenario (${InrFormatter.formatDecimal(expectedPct, 1)}%)",
            headlineValue = CurrencyFormatter.format(base, currency),
            metrics = listOf(
                "Conservative (${InrFormatter.formatDecimal((expectedPct - 3.0).coerceAtLeast(2.0), 1)}%)" to CurrencyFormatter.format(cons, currency),
                "Optimistic (${InrFormatter.formatDecimal(expectedPct + 3.0, 1)}%)" to CurrencyFormatter.format(opt, currency),
                "Total Contributed" to CurrencyFormatter.format(currentSavings + monthlyContribution * y * 12, currency),
                "Horizon" to "$y yrs"
            ),
            steps = listOf(
                "Stress-tests your plan ±3% around your expected annual return.",
                "Market returns fluctuate every year — never assume the optimistic curve is guaranteed."
            ),
            bars = listOf(
                ChartBarPoint("Cons.", cons, 0.0),
                ChartBarPoint("Base", base, 0.0),
                ChartBarPoint("Opt.", opt, 0.0)
            ),
            primaryLegend = "Projected Wealth",
            summaryForHistory = "Wealth sim ${CurrencyFormatter.formatCompact(cons, currency)} – ${CurrencyFormatter.formatCompact(opt, currency)}"
        )
    }

    fun calculateRetirementFire(
        currentAge: Int,
        retireAge: Int,
        currentMonthlyExpense: Double,
        inflationPct: Double,
        postRetireReturnPct: Double,
        currency: String = "INR"
    ): CalculatorResult {
        val yrsLeft = (retireAge - currentAge).coerceIn(1, 50)
        val futureMonthly = currentMonthlyExpense.coerceAtLeast(1000.0) * (1.0 + inflationPct / 100.0).pow(yrsLeft)
        val annualAtRetire = futureMonthly * 12.0
        val fireCorpus = annualAtRetire * 25.0 // 4% rule baseline
        val r = postRetireReturnPct.coerceIn(4.0, 20.0) / 12.0 / 100.0
        val n = yrsLeft * 12
        val monthlySip = fireCorpus * r / ((1.0 + r).pow(n) - 1.0)
        return CalculatorResult(
            headlineLabel = "Est. Retirement Corpus (25×)",
            headlineValue = CurrencyFormatter.format(fireCorpus, currency),
            metrics = listOf(
                "Years to Retire" to "$yrsLeft yrs",
                "Future Monthly Need" to CurrencyFormatter.format(futureMonthly, currency),
                "Est. Monthly SIP Needed" to CurrencyFormatter.format(monthlySip, currency),
                "Rule Used" to "4% SWR (25× expense)"
            ),
            steps = listOf(
                "Inflates today's monthly expense (${CurrencyFormatter.format(currentMonthlyExpense, currency)}) at ${InrFormatter.formatDecimal(inflationPct, 1)}% for $yrsLeft years.",
                "Multiplies annual retirement expense by 25× (4% safe withdrawal guideline)."
            ),
            bars = listOf(
                ChartBarPoint("Today/yr", currentMonthlyExpense * 12, 0.0),
                ChartBarPoint("Retire/yr", annualAtRetire, 0.0)
            ),
            primaryLegend = "Annual Expense",
            summaryForHistory = "FIRE corpus ${CurrencyFormatter.formatCompact(fireCorpus, currency)}, SIP ${CurrencyFormatter.format(monthlySip, currency)}/mo"
        )
    }

    private fun simulateWealth(start: Double, monthly: Double, ratePct: Double, years: Int): Double {
        val r = ratePct / 12.0 / 100.0
        var bal = start.coerceAtLeast(0.0)
        repeat(years * 12) { bal = (bal + monthly) * (1.0 + r) }
        return bal
    }

    private fun emiValue(principal: Double, annualRatePct: Double, months: Int): Double {
        val r = annualRatePct.coerceIn(0.1, 40.0) / 12.0 / 100.0
        val f = (1.0 + r).pow(months.coerceAtLeast(1))
        return principal * r * f / (f - 1.0)
    }
}

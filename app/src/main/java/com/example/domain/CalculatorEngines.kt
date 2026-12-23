package com.example.domain

import com.example.util.InrFormatter
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow

data class ChartBarPoint(val label: String, val primary: Double, val secondary: Double = 0.0)

data class CalculatorResult(
    val headlineLabel: String,
    val headlineValue: String,
    val metrics: List<Pair<String, String>>,
    val steps: List<String>,
    val bars: List<ChartBarPoint>,
    val primaryLegend: String,
    val secondaryLegend: String = "",
    val summaryForHistory: String
)

data class CalculatorDefinition(
    val id: String,
    val categoryId: String,
    val shortCode: String
)

object CalculatorCatalog {
    val all: List<CalculatorDefinition> = listOf(
        CalculatorDefinition("emi", "money", "EMI"),
        CalculatorDefinition("compound", "money", "CI"),
        CalculatorDefinition("simple", "money", "SI"),
        CalculatorDefinition("savings", "money", "GOAL"),
        CalculatorDefinition("fuel", "vehicles", "FUEL"),
        CalculatorDefinition("ev", "vehicles", "EV"),
        CalculatorDefinition("solar", "solar", "kW"),
        CalculatorDefinition("electricity", "solar", "BILL"),
        CalculatorDefinition("tco", "products", "TCO"),
        CalculatorDefinition("budget", "money", "50/30"),
        CalculatorDefinition("inflation", "money", "INF"),
        CalculatorDefinition("rent_vs_buy", "home", "R/B"),
        CalculatorDefinition("cash_vs_emi", "money", "C/E"),
        CalculatorDefinition("construction", "home", "BLD"),
        CalculatorDefinition("trip", "lifestyle", "TRIP"),
        CalculatorDefinition("margin", "business", "P&L"),
        CalculatorDefinition("down_payment", "vehicles", "DP"),
        CalculatorDefinition("solar_payback", "solar", "ROI"),
        CalculatorDefinition("running_cost", "products", "WATT")
    )
}

object CalculatorEngines {

    fun calculateEmi(principal: Double, annualRatePct: Double, tenureYears: Double): CalculatorResult {
        val p = principal.coerceAtLeast(1000.0)
        val r = (annualRatePct.coerceIn(0.1, 40.0)) / 12.0 / 100.0
        val n = (tenureYears.coerceIn(0.5, 40.0) * 12.0).toInt().coerceAtLeast(1)
        val factor = (1 + r).pow(n)
        val emi = p * r * factor / (factor - 1)
        val totalPayment = emi * n
        val totalInterest = totalPayment - p
        val interestPct = if (totalPayment > 0) (totalInterest / totalPayment) * 100 else 0.0

        val bars = mutableListOf<ChartBarPoint>()
        var balance = p
        val sampleYears = max(1, (n / 12))
        val step = max(1, ceil(sampleYears / 6.0).toInt())
        for (yr in 1..sampleYears) {
            var yrPrincipal = 0.0
            var yrInterest = 0.0
            repeat(12) {
                if (balance > 0) {
                    val interest = balance * r
                    val prin = (emi - interest).coerceAtLeast(0.0)
                    yrInterest += interest
                    yrPrincipal += prin
                    balance = (balance - prin).coerceAtLeast(0.0)
                }
            }
            if (yr % step == 0 || yr == sampleYears) {
                bars.add(ChartBarPoint("Y$yr", yrPrincipal, yrInterest))
            }
        }

        return CalculatorResult(
            headlineLabel = "Monthly EMI",
            headlineValue = InrFormatter.format(emi),
            metrics = listOf(
                "Principal" to InrFormatter.format(p),
                "Total Interest" to InrFormatter.format(totalInterest),
                "Total Payable" to InrFormatter.format(totalPayment),
                "Interest Share" to "${InrFormatter.formatDecimal(interestPct)}%"
            ),
            steps = listOf(
                "Monthly rate r = ${InrFormatter.formatDecimal(annualRatePct)}% ÷ 12 ÷ 100 = ${"%.5f".format(r)}",
                "Total months n = ${InrFormatter.formatDecimal(tenureYears)} × 12 = $n months",
                "EMI = P × r × (1+r)^n ÷ ((1+r)^n − 1) = ${InrFormatter.format(emi)}",
                "Total Interest = (EMI × n) − P = ${InrFormatter.format(totalInterest)}"
            ),
            bars = bars,
            primaryLegend = "Principal",
            secondaryLegend = "Interest",
            summaryForHistory = "EMI ${InrFormatter.format(emi)}/mo on ${InrFormatter.formatCompact(p)} @ ${InrFormatter.formatDecimal(annualRatePct)}% for ${InrFormatter.formatDecimal(tenureYears)} yrs"
        )
    }

    fun calculateCompoundInterest(principal: Double, annualRatePct: Double, years: Double): CalculatorResult {
        val p = principal.coerceAtLeast(1000.0)
        val r = annualRatePct.coerceIn(0.1, 40.0) / 100.0
        val t = years.coerceIn(1.0, 40.0).toInt()
        val amount = p * (1 + r).pow(t)
        val interest = amount - p

        val step = max(1, ceil(t / 6.0).toInt())
        val bars = (1..t).filter { it % step == 0 || it == t }.map { yr ->
            val v = p * (1 + r).pow(yr)
            ChartBarPoint("Y$yr", p, v - p)
        }

        return CalculatorResult(
            headlineLabel = "Maturity Value",
            headlineValue = InrFormatter.format(amount),
            metrics = listOf(
                "Invested" to InrFormatter.format(p),
                "Compound Gain" to InrFormatter.format(interest),
                "Growth Multiple" to "${InrFormatter.formatDecimal(amount / p, 2)}×"
            ),
            steps = listOf(
                "Formula: A = P × (1 + r/100)^t",
                "A = ${InrFormatter.format(p)} × (1 + ${InrFormatter.formatDecimal(annualRatePct)}/100)^$t",
                "Maturity Value = ${InrFormatter.format(amount)}",
                "Total Gain = A − P = ${InrFormatter.format(interest)}"
            ),
            bars = bars,
            primaryLegend = "Principal",
            secondaryLegend = "Compounded Gain",
            summaryForHistory = "${InrFormatter.formatCompact(p)} grows to ${InrFormatter.formatCompact(amount)} in $t yrs @ ${InrFormatter.formatDecimal(annualRatePct)}%"
        )
    }

    fun calculateSimpleInterest(principal: Double, annualRatePct: Double, years: Double): CalculatorResult {
        val p = principal.coerceAtLeast(1000.0)
        val r = annualRatePct.coerceIn(0.1, 40.0)
        val t = years.coerceIn(1.0, 40.0).toInt()
        val si = p * r * t / 100.0
        val total = p + si

        val step = max(1, ceil(t / 6.0).toInt())
        val bars = (1..t).filter { it % step == 0 || it == t }.map { yr ->
            ChartBarPoint("Y$yr", p, p * r * yr / 100.0)
        }

        return CalculatorResult(
            headlineLabel = "Total Value",
            headlineValue = InrFormatter.format(total),
            metrics = listOf(
                "Principal" to InrFormatter.format(p),
                "Simple Interest" to InrFormatter.format(si),
                "Yearly Interest" to InrFormatter.format(p * r / 100.0)
            ),
            steps = listOf(
                "Formula: SI = (P × R × T) ÷ 100",
                "SI = (${InrFormatter.format(p)} × ${InrFormatter.formatDecimal(r)} × $t) ÷ 100 = ${InrFormatter.format(si)}",
                "Total = P + SI = ${InrFormatter.format(total)}"
            ),
            bars = bars,
            primaryLegend = "Principal",
            secondaryLegend = "Simple Interest",
            summaryForHistory = "SI ${InrFormatter.formatCompact(si)} on ${InrFormatter.formatCompact(p)} in $t yrs"
        )
    }

    fun calculateMonthlySavingsGoal(goalAmount: Double, years: Double, expectedReturnPct: Double): CalculatorResult {
        val target = goalAmount.coerceAtLeast(1000.0)
        val t = years.coerceIn(1.0, 40.0).toInt()
        val n = t * 12
        val r = expectedReturnPct.coerceIn(0.0, 25.0) / 12.0 / 100.0
        val monthly = if (r == 0.0) {
            target / n
        } else {
            target * r / ((1 + r).pow(n) - 1)
        }
        val totalDeposited = monthly * n
        val totalGain = (target - totalDeposited).coerceAtLeast(0.0)

        val step = max(1, ceil(t / 6.0).toInt())
        val bars = (1..t).filter { it % step == 0 || it == t }.map { yr ->
            val m = yr * 12
            val dep = monthly * m
            val fv = if (r == 0.0) dep else monthly * (((1 + r).pow(m) - 1) / r)
            ChartBarPoint("Y$yr", dep, (fv - dep).coerceAtLeast(0.0))
        }

        return CalculatorResult(
            headlineLabel = "Save Every Month",
            headlineValue = InrFormatter.format(monthly),
            metrics = listOf(
                "Goal Target" to InrFormatter.format(target),
                "Your Deposits" to InrFormatter.format(totalDeposited),
                "Est. Returns" to InrFormatter.format(totalGain)
            ),
            steps = listOf(
                "Duration: $t years = $n monthly deposits",
                "Monthly rate r = ${InrFormatter.formatDecimal(expectedReturnPct)}% ÷ 12 = ${"%.4f".format(r * 100)}%",
                "Required SIP = Goal × r ÷ ((1+r)^n − 1) = ${InrFormatter.format(monthly)}"
            ),
            bars = bars,
            primaryLegend = "Deposited",
            secondaryLegend = "Est. Gain",
            summaryForHistory = "Save ${InrFormatter.format(monthly)}/mo for $t yrs to reach ${InrFormatter.formatCompact(target)}"
        )
    }

    fun calculateFuelCost(dailyKm: Double, mileageKmPerL: Double, fuelPricePerL: Double): CalculatorResult {
        val km = dailyKm.coerceIn(1.0, 500.0)
        val mileage = mileageKmPerL.coerceIn(3.0, 120.0)
        val price = fuelPricePerL.coerceIn(20.0, 200.0)
        val dailyLitres = km / mileage
        val dailyCost = dailyLitres * price
        val monthlyCost = dailyCost * 30
        val annualCost = dailyCost * 365

        return CalculatorResult(
            headlineLabel = "Annual Fuel Cost",
            headlineValue = InrFormatter.format(annualCost),
            metrics = listOf(
                "Daily Cost" to InrFormatter.format(dailyCost),
                "Monthly Cost" to InrFormatter.format(monthlyCost),
                "Cost per km" to "₹${InrFormatter.formatDecimal(price / mileage, 2)}",
                "5-Year Spend" to InrFormatter.format(annualCost * 5)
            ),
            steps = listOf(
                "Daily fuel = ${InrFormatter.formatDecimal(km)} km ÷ ${InrFormatter.formatDecimal(mileage)} km/L = ${InrFormatter.formatDecimal(dailyLitres, 2)} L",
                "Daily cost = ${InrFormatter.formatDecimal(dailyLitres, 2)} L × ₹${InrFormatter.formatDecimal(price)} = ${InrFormatter.format(dailyCost)}",
                "Annual cost (365 days) = ${InrFormatter.format(annualCost)}"
            ),
            bars = (1..5).map { yr -> ChartBarPoint("Y$yr", annualCost * yr) },
            primaryLegend = "Cumulative Fuel Cost",
            summaryForHistory = "${InrFormatter.format(monthlyCost)}/mo fuel (${InrFormatter.format(annualCost)}/yr)"
        )
    }

    fun calculateEvCharging(dailyKm: Double, rangePerChargeKm: Double, batteryKwh: Double, electricityRate: Double): CalculatorResult {
        val km = dailyKm.coerceIn(1.0, 500.0)
        val range = rangePerChargeKm.coerceIn(20.0, 700.0)
        val kwh = batteryKwh.coerceIn(1.0, 120.0)
        val rate = electricityRate.coerceIn(1.0, 30.0)
        val efficiencyKmPerKwh = range / kwh
        val dailyKwh = km / efficiencyKmPerKwh
        val dailyCost = dailyKwh * rate
        val annualEv = dailyCost * 365
        // Comparable petrol scooter/car assumption clearly disclosed in steps
        val petrolRefMileage = if (kwh > 10) 15.0 else 45.0
        val annualPetrolRef = (km / petrolRefMileage) * 105.0 * 365
        val annualSavings = (annualPetrolRef - annualEv).coerceAtLeast(0.0)

        return CalculatorResult(
            headlineLabel = "Annual EV Charging",
            headlineValue = InrFormatter.format(annualEv),
            metrics = listOf(
                "Monthly Charging" to InrFormatter.format(dailyCost * 30),
                "Cost per km" to "₹${InrFormatter.formatDecimal(rate / efficiencyKmPerKwh, 2)}",
                "Full Charge Cost" to InrFormatter.format(kwh * rate),
                "Est. Annual Savings" to InrFormatter.format(annualSavings)
            ),
            steps = listOf(
                "Efficiency = ${InrFormatter.formatDecimal(range)} km ÷ ${InrFormatter.formatDecimal(kwh)} kWh = ${InrFormatter.formatDecimal(efficiencyKmPerKwh, 1)} km/kWh",
                "Daily energy = ${InrFormatter.formatDecimal(km)} km ÷ ${InrFormatter.formatDecimal(efficiencyKmPerKwh, 1)} = ${InrFormatter.formatDecimal(dailyKwh, 2)} kWh",
                "Annual EV cost = ${InrFormatter.format(annualEv)} vs ~${InrFormatter.format(annualPetrolRef)} petrol benchmark (₹105/L, ${petrolRefMileage.toInt()} km/L)"
            ),
            bars = (1..5).map { yr -> ChartBarPoint("Y$yr", annualEv * yr, annualPetrolRef * yr) },
            primaryLegend = "EV Charging",
            secondaryLegend = "Petrol Ref.",
            summaryForHistory = "EV ${InrFormatter.format(annualEv)}/yr vs Petrol ${InrFormatter.format(annualPetrolRef)}/yr"
        )
    }

    fun calculateSolarKw(monthlyBillInr: Double, tariffPerUnit: Double, sunlightHours: Double): CalculatorResult {
        val bill = monthlyBillInr.coerceIn(500.0, 200000.0)
        val tariff = tariffPerUnit.coerceIn(3.0, 20.0)
        val sun = sunlightHours.coerceIn(3.0, 7.0)
        val monthlyUnits = bill / tariff
        // 1 kW generates ~ sun * 0.78 * 30 units/month accounting for derating
        val unitsPerKwPerMonth = sun * 0.78 * 30.0
        val rawKw = monthlyUnits / unitsPerKwPerMonth
        val recommendedKw = ceil(rawKw * 2.0) / 2.0
        val roofAreaSqFt = recommendedKw * 95.0
        val estSystemCost = recommendedKw * 55000.0 // illustrative Indian market benchmark before subsidy
        val annualGeneration = recommendedKw * unitsPerKwPerMonth * 12
        val annualSavings = annualGeneration * tariff
        val paybackYears = if (annualSavings > 0) estSystemCost / annualSavings else 0.0

        return CalculatorResult(
            headlineLabel = "Recommended Size",
            headlineValue = "${InrFormatter.formatDecimal(recommendedKw, 1)} kW",
            metrics = listOf(
                "Est. Monthly Units" to "${monthlyUnits.toInt()} kWh",
                "Roof Area Needed" to "${roofAreaSqFt.toInt()} sq ft",
                "Est. Cost (Pre-subsidy)" to InrFormatter.format(estSystemCost),
                "Est. Payback" to "${InrFormatter.formatDecimal(paybackYears, 1)} yrs"
            ),
            steps = listOf(
                "Monthly usage ≈ ${InrFormatter.format(bill)} ÷ ₹${InrFormatter.formatDecimal(tariff)} = ${monthlyUnits.toInt()} units",
                "1 kW generates ≈ ${sun}h × 0.78 efficiency × 30d = ${unitsPerKwPerMonth.toInt()} units/mo",
                "System size = ${monthlyUnits.toInt()} ÷ ${unitsPerKwPerMonth.toInt()} ≈ ${InrFormatter.formatDecimal(recommendedKw, 1)} kW (rounded to 0.5 kW)",
                "Illustrative cost @ ₹55,000/kW before any applicable subsidy"
            ),
            bars = (1..6).map { yr ->
                ChartBarPoint("Y$yr", annualSavings * yr, estSystemCost)
            },
            primaryLegend = "Cumul. Savings",
            secondaryLegend = "System Cost",
            summaryForHistory = "${InrFormatter.formatDecimal(recommendedKw, 1)} kW solar • payback ${InrFormatter.formatDecimal(paybackYears, 1)} yrs"
        )
    }

    fun calculateElectricityBill(monthlyUnits: Double, fixedChargeInr: Double): CalculatorResult {
        val units = monthlyUnits.coerceIn(0.0, 5000.0)
        // Illustrative Indian progressive domestic slab tariff
        val slab1 = units.coerceAtMost(100.0)
        val slab2 = (units - 100.0).coerceIn(0.0, 200.0)
        val slab3 = (units - 300.0).coerceIn(0.0, 200.0)
        val slab4 = (units - 500.0).coerceAtLeast(0.0)

        val c1 = slab1 * 4.5
        val c2 = slab2 * 7.2
        val c3 = slab3 * 9.8
        val c4 = slab4 * 11.5
        val energyCharge = c1 + c2 + c3 + c4
        val duty = energyCharge * 0.08
        val total = energyCharge + fixedChargeInr + duty
        val avgRate = if (units > 0) total / units else 0.0

        return CalculatorResult(
            headlineLabel = "Est. Monthly Bill",
            headlineValue = InrFormatter.format(total),
            metrics = listOf(
                "Energy Charges" to InrFormatter.format(energyCharge),
                "Fixed Charge" to InrFormatter.format(fixedChargeInr),
                "Duty (8% est.)" to InrFormatter.format(duty),
                "Effective Rate" to "₹${InrFormatter.formatDecimal(avgRate, 2)}/u"
            ),
            steps = listOf(
                "0–100 u: ${slab1.toInt()} × ₹4.50 = ${InrFormatter.format(c1)}",
                "101–300 u: ${slab2.toInt()} × ₹7.20 = ${InrFormatter.format(c2)}",
                "301–500 u: ${slab3.toInt()} × ₹9.80 = ${InrFormatter.format(c3)}",
                "500+ u: ${slab4.toInt()} × ₹11.50 = ${InrFormatter.format(c4)} (demo slab; verify DISCOM)"
            ),
            bars = listOf(
                ChartBarPoint("0-100", c1),
                ChartBarPoint("101-300", c2),
                ChartBarPoint("301-500", c3),
                ChartBarPoint("500+", c4),
                ChartBarPoint("Fixed", fixedChargeInr + duty)
            ),
            primaryLegend = "Slab Cost (₹)",
            summaryForHistory = "${units.toInt()} units → ${InrFormatter.format(total)}/mo (demo tariff)"
        )
    }

    fun calculateTco(
        purchasePrice: Double,
        annualRunning: Double,
        annualMaintenance: Double,
        resaleValue: Double,
        years: Double
    ): CalculatorResult {
        val yrs = years.coerceIn(1.0, 15.0).toInt()
        val runningTotal = annualRunning * yrs
        val maintTotal = annualMaintenance * yrs
        val netTco = (purchasePrice + runningTotal + maintTotal - resaleValue).coerceAtLeast(0.0)
        val perMonth = netTco / (yrs * 12.0)

        val bars = (1..yrs).map { y ->
            ChartBarPoint("Y$y", purchasePrice, (annualRunning + annualMaintenance) * y)
        }

        return CalculatorResult(
            headlineLabel = "$yrs-Year Net Cost",
            headlineValue = InrFormatter.format(netTco),
            metrics = listOf(
                "Monthly Equiv." to InrFormatter.format(perMonth),
                "Running Total" to InrFormatter.format(runningTotal),
                "Maintenance" to InrFormatter.format(maintTotal),
                "Resale Deducted" to InrFormatter.format(resaleValue)
            ),
            steps = listOf(
                "Formula: TCO = Purchase + (Running + Maintenance) × Years − Resale",
                "Gross = ${InrFormatter.format(purchasePrice)} + ${InrFormatter.format(runningTotal + maintTotal)}",
                "Net TCO after ${InrFormatter.format(resaleValue)} resale = ${InrFormatter.format(netTco)}"
            ),
            bars = bars,
            primaryLegend = "Upfront Price",
            secondaryLegend = "Running + Maint.",
            summaryForHistory = "$yrs-yr TCO ${InrFormatter.format(netTco)} (${InrFormatter.format(perMonth)}/mo)"
        )
    }

    fun calculateBudgetSplit(
        monthlyIncome: Double,
        needsPct: Double,
        wantsPct: Double
    ): CalculatorResult {
        val income = monthlyIncome.coerceAtLeast(1000.0)
        val nPct = needsPct.coerceIn(10.0, 80.0)
        val wPct = wantsPct.coerceIn(5.0, (95.0 - nPct).coerceAtLeast(5.0))
        val sPct = (100.0 - nPct - wPct).coerceAtLeast(0.0)

        val needsAmt = income * nPct / 100.0
        val wantsAmt = income * wPct / 100.0
        val savingsAmt = income * sPct / 100.0

        return CalculatorResult(
            headlineLabel = "Monthly Savings",
            headlineValue = InrFormatter.format(savingsAmt),
            metrics = listOf(
                "Needs (${nPct.toInt()}%)" to InrFormatter.format(needsAmt),
                "Wants (${wPct.toInt()}%)" to InrFormatter.format(wantsAmt),
                "Savings (${sPct.toInt()}%)" to InrFormatter.format(savingsAmt),
                "Annual Savings" to InrFormatter.format(savingsAmt * 12)
            ),
            steps = listOf(
                "Needs = ${nPct.toInt()}% × ${InrFormatter.format(income)} = ${InrFormatter.format(needsAmt)}",
                "Wants = ${wPct.toInt()}% × ${InrFormatter.format(income)} = ${InrFormatter.format(wantsAmt)}",
                "Savings = ${sPct.toInt()}% × ${InrFormatter.format(income)} = ${InrFormatter.format(savingsAmt)}"
            ),
            bars = listOf(
                ChartBarPoint("Needs", needsAmt),
                ChartBarPoint("Wants", wantsAmt),
                ChartBarPoint("Savings", savingsAmt)
            ),
            primaryLegend = "Monthly Allocation (₹)",
            summaryForHistory = "Budget ${InrFormatter.format(income)}: Save ${InrFormatter.format(savingsAmt)}/mo (${sPct.toInt()}%)"
        )
    }

    fun calculateInflation(currentCost: Double, annualInflationPct: Double, years: Double): CalculatorResult {
        val cost = currentCost.coerceAtLeast(100.0)
        val rate = annualInflationPct.coerceIn(0.5, 20.0) / 100.0
        val t = years.coerceIn(1.0, 40.0).toInt()
        val futureCost = cost * (1 + rate).pow(t)
        val purchasingPower = cost / (1 + rate).pow(t)
        val lossPct = ((cost - purchasingPower) / cost) * 100.0

        val step = max(1, ceil(t / 6.0).toInt())
        val bars = (1..t).filter { it % step == 0 || it == t }.map { yr ->
            val fc = cost * (1 + rate).pow(yr)
            ChartBarPoint("Y$yr", cost, (fc - cost).coerceAtLeast(0.0))
        }

        return CalculatorResult(
            headlineLabel = "Future Cost ($t Yrs)",
            headlineValue = InrFormatter.format(futureCost),
            metrics = listOf(
                "Today's Cost" to InrFormatter.format(cost),
                "Extra Needed" to InrFormatter.format(futureCost - cost),
                "Value of ₹${cost.toLong()}" to InrFormatter.format(purchasingPower),
                "Buying Power Drop" to "${InrFormatter.formatDecimal(lossPct)}%"
            ),
            steps = listOf(
                "Future Cost = Present Cost × (1 + inflation)^years",
                "= ${InrFormatter.format(cost)} × (1 + ${InrFormatter.formatDecimal(annualInflationPct)}/100)^$t = ${InrFormatter.format(futureCost)}",
                "Today's ${InrFormatter.format(cost)} will buy only ${InrFormatter.format(purchasingPower)} worth of goods in $t yrs"
            ),
            bars = bars,
            primaryLegend = "Today's Cost",
            secondaryLegend = "Inflation Impact",
            summaryForHistory = "${InrFormatter.formatCompact(cost)} today becomes ${InrFormatter.formatCompact(futureCost)} in $t yrs @ ${InrFormatter.formatDecimal(annualInflationPct)}%"
        )
    }

    fun calculateRentVsBuy(
        propertyPrice: Double,
        downPaymentPct: Double,
        loanRatePct: Double,
        monthlyRent: Double,
        rentEscalationPct: Double,
        years: Double
    ): CalculatorResult {
        val price = propertyPrice.coerceAtLeast(500000.0)
        val dp = price * (downPaymentPct.coerceIn(10.0, 60.0) / 100.0)
        val loan = (price - dp).coerceAtLeast(0.0)
        val r = (loanRatePct.coerceIn(4.0, 18.0)) / 12.0 / 100.0
        val yrs = years.coerceIn(3.0, 30.0).toInt()
        val loanMonths = 20 * 12
        val factor = (1 + r).pow(loanMonths)
        val emi = if (loan > 0) loan * r * factor / (factor - 1) else 0.0
        val maintPerMonth = price * 0.008 / 12.0 // illustrative ~0.8%/yr maintenance & society dues

        var cumulRent = 0.0
        var cumulBuyCashOut = dp + (price * 0.06) // illustrative 6% stamp duty & registration benchmark
        var currentRent = monthlyRent
        val esc = rentEscalationPct.coerceIn(0.0, 15.0) / 100.0
        val bars = mutableListOf<ChartBarPoint>()
        val step = max(1, ceil(yrs / 6.0).toInt())

        for (yr in 1..yrs) {
            cumulRent += currentRent * 12.0
            cumulBuyCashOut += (emi + maintPerMonth) * 12.0
            currentRent *= (1 + esc)
            if (yr % step == 0 || yr == yrs) {
                bars.add(ChartBarPoint("Y$yr", cumulRent, cumulBuyCashOut))
            }
        }

        // Opportunity cost estimate: down payment + stamp duty invested @ 9% p.a.
        val oppPortfolio = (dp + price * 0.06) * (1.09).pow(yrs)
        val netDiff = cumulBuyCashOut - cumulRent
        val verdict = if (cumulRent < cumulBuyCashOut * 0.6) "Renting preserves cash" else "Compare equity growth"

        return CalculatorResult(
            headlineLabel = "Est. Monthly EMI",
            headlineValue = InrFormatter.format(emi),
            metrics = listOf(
                "$yrs-Yr Total Rent" to InrFormatter.format(cumulRent),
                "$yrs-Yr Buy Outflow" to InrFormatter.format(cumulBuyCashOut),
                "Cash Outflow Gap" to InrFormatter.format(kotlin.math.abs(netDiff)),
                "Down Payment @ 9%" to InrFormatter.format(oppPortfolio)
            ),
            steps = listOf(
                "Down payment = ${InrFormatter.format(dp)} + ~6% registration (${InrFormatter.format(price * 0.06)}) benchmark",
                "20-yr home loan EMI on ${InrFormatter.format(loan)} @ ${InrFormatter.formatDecimal(loanRatePct)}% = ${InrFormatter.format(emi)}/mo",
                "Rent starts at ${InrFormatter.format(monthlyRent)}/mo with ${InrFormatter.formatDecimal(rentEscalationPct)}%/yr hike → ${InrFormatter.format(cumulRent)} over $yrs yrs",
                "Note: Does not assume property appreciation—verify local circle rate & rental yield ($verdict)."
            ),
            bars = bars,
            primaryLegend = "Cumul. Rent",
            secondaryLegend = "Cumul. Buy Outflow",
            summaryForHistory = "Rent ${InrFormatter.formatCompact(cumulRent)} vs Buy ${InrFormatter.formatCompact(cumulBuyCashOut)} over $yrs yrs"
        )
    }

    fun calculateCashVsEmi(
        itemPrice: Double,
        emiRatePct: Double,
        tenureMonths: Double,
        processingFeeInr: Double,
        savingsReturnPct: Double
    ): CalculatorResult {
        val price = itemPrice.coerceAtLeast(1000.0)
        val n = tenureMonths.coerceIn(3.0, 60.0).toInt()
        val r = emiRatePct.coerceIn(0.0, 36.0) / 12.0 / 100.0
        val emi = if (r == 0.0) price / n else {
            val f = (1 + r).pow(n)
            price * r * f / (f - 1)
        }
        val totalInterest = (emi * n) - price
        val gstOnInterest = totalInterest * 0.18 // GST applies on interest portion of credit card EMIs in India
        val emiTotalCost = price + totalInterest + processingFeeInr + gstOnInterest
        // If buying on EMI, cash kept in bank/liquid fund earns approximate return over average balance
        val avgReturn = savingsReturnPct.coerceIn(0.0, 15.0) / 100.0
        val interestEarnedOnCash = price * avgReturn * (n / 12.0) * 0.54
        val effectiveCashAdvantage = emiTotalCost - (price + interestEarnedOnCash)
        val verdict = if (effectiveCashAdvantage > 0) "Pay Cash Saves ${InrFormatter.format(effectiveCashAdvantage)}"
        else "EMI Saves ${InrFormatter.format(-effectiveCashAdvantage)}"

        return CalculatorResult(
            headlineLabel = "True EMI Total Cost",
            headlineValue = InrFormatter.format(emiTotalCost),
            metrics = listOf(
                "Monthly EMI" to InrFormatter.format(emi),
                "Interest + 18% GST" to InrFormatter.format(totalInterest + gstOnInterest),
                "Processing Fee" to InrFormatter.format(processingFeeInr),
                "Net Verdict" to verdict
            ),
            steps = listOf(
                "EMI = ${InrFormatter.format(emi)}/mo for $n months @ ${InrFormatter.formatDecimal(emiRatePct)}% p.a.",
                "Interest = ${InrFormatter.format(totalInterest)} + 18% GST on card EMI interest (${InrFormatter.format(gstOnInterest)}) + fee (${InrFormatter.format(processingFeeInr)})",
                "Est. earnings if cash stayed invested @ ${InrFormatter.formatDecimal(savingsReturnPct)}% ≈ ${InrFormatter.format(interestEarnedOnCash)}",
                "Verify if 'No-Cost EMI' hides an upfront discount loss or processing fee + GST."
            ),
            bars = listOf(
                ChartBarPoint("Cash", price),
                ChartBarPoint("EMI+Fee", price, totalInterest + gstOnInterest + processingFeeInr),
                ChartBarPoint("Cash+Earn", price, interestEarnedOnCash)
            ),
            primaryLegend = "Item Price",
            secondaryLegend = "Extra Cost / Return",
            summaryForHistory = "Cash ${InrFormatter.formatCompact(price)} vs EMI ${InrFormatter.formatCompact(emiTotalCost)} ($n mo)"
        )
    }

    fun calculateConstructionCost(
        builtUpAreaSqFt: Double,
        ratePerSqFt: Double,
        contingencyPct: Double
    ): CalculatorResult {
        val area = builtUpAreaSqFt.coerceIn(200.0, 20000.0)
        val rate = ratePerSqFt.coerceIn(1000.0, 6000.0)
        val baseCost = area * rate
        val contingency = baseCost * (contingencyPct.coerceIn(0.0, 25.0) / 100.0)
        val total = baseCost + contingency

        // Illustrative Indian residential cost breakdown ratios
        val structure = baseCost * 0.42
        val finishing = baseCost * 0.28
        val electricalPlumbing = baseCost * 0.16
        val designMisc = baseCost * 0.14

        return CalculatorResult(
            headlineLabel = "Est. Total Build Cost",
            headlineValue = InrFormatter.format(total),
            metrics = listOf(
                "Base Cost" to InrFormatter.format(baseCost),
                "Contingency (${contingencyPct.toInt()}%)" to InrFormatter.format(contingency),
                "Structure (42%)" to InrFormatter.format(structure),
                "Finishing (28%)" to InrFormatter.format(finishing)
            ),
            steps = listOf(
                "Base = ${area.toInt()} sq ft × ₹${rate.toInt()}/sq ft = ${InrFormatter.format(baseCost)}",
                "MEP (Electrical & Plumbing ~16%) = ${InrFormatter.format(electricalPlumbing)}; Design/Approvals (~14%) = ${InrFormatter.format(designMisc)}",
                "Contingency buffer (${contingencyPct.toInt()}%) = ${InrFormatter.format(contingency)}",
                "Indicative rate guide: Basic ₹1,500–1,800 | Standard ₹1,900–2,400 | Premium ₹2,500+/sq ft (city varies)."
            ),
            bars = listOf(
                ChartBarPoint("Struct", structure),
                ChartBarPoint("Finish", finishing),
                ChartBarPoint("MEP", electricalPlumbing),
                ChartBarPoint("Design", designMisc),
                ChartBarPoint("Buffer", contingency)
            ),
            primaryLegend = "Cost Breakdown (₹)",
            summaryForHistory = "${area.toInt()} sq ft build ≈ ${InrFormatter.formatCompact(total)}"
        )
    }

    fun calculateTripBudget(
        travelers: Double,
        nights: Double,
        transportPerPerson: Double,
        hotelPerNightPerRoom: Double,
        foodPerPersonPerDay: Double
    ): CalculatorResult {
        val people = travelers.coerceIn(1.0, 20.0).toInt()
        val n = nights.coerceIn(1.0, 30.0).toInt()
        val days = n + 1
        val rooms = max(1, ceil(people / 2.0).toInt())
        val transportTotal = transportPerPerson * people
        val stayTotal = hotelPerNightPerRoom * rooms * n
        val foodTotal = foodPerPersonPerDay * people * days
        val buffer = (transportTotal + stayTotal + foodTotal) * 0.12
        val grandTotal = transportTotal + stayTotal + foodTotal + buffer

        return CalculatorResult(
            headlineLabel = "Total Trip Budget",
            headlineValue = InrFormatter.format(grandTotal),
            metrics = listOf(
                "Per Person" to InrFormatter.format(grandTotal / people),
                "Transport" to InrFormatter.format(transportTotal),
                "Stay ($rooms room×$n N)" to InrFormatter.format(stayTotal),
                "Food + 12% Buffer" to InrFormatter.format(foodTotal + buffer)
            ),
            steps = listOf(
                "Transport = $people × ${InrFormatter.format(transportPerPerson)} = ${InrFormatter.format(transportTotal)}",
                "Rooms needed (2/room) = $rooms × $n nights × ${InrFormatter.format(hotelPerNightPerRoom)} = ${InrFormatter.format(stayTotal)}",
                "Food = $people × $days days × ${InrFormatter.format(foodPerPersonPerDay)} = ${InrFormatter.format(foodTotal)}",
                "12% buffer for local cabs, entry tickets & emergencies = ${InrFormatter.format(buffer)}"
            ),
            bars = listOf(
                ChartBarPoint("Travel", transportTotal),
                ChartBarPoint("Stay", stayTotal),
                ChartBarPoint("Food", foodTotal),
                ChartBarPoint("Buffer", buffer)
            ),
            primaryLegend = "Trip Expense (₹)",
            summaryForHistory = "$people travelers, $n nights ≈ ${InrFormatter.formatCompact(grandTotal)}"
        )
    }

    fun calculateStartupMargin(
        setupCost: Double,
        monthlyFixedCost: Double,
        monthlyRevenue: Double,
        variableCostPct: Double
    ): CalculatorResult {
        val setup = setupCost.coerceAtLeast(0.0)
        val fixed = monthlyFixedCost.coerceAtLeast(0.0)
        val rev = monthlyRevenue.coerceAtLeast(1000.0)
        val varPct = variableCostPct.coerceIn(0.0, 95.0)
        val variableCost = rev * (varPct / 100.0)
        val grossProfit = rev - variableCost
        val netProfit = grossProfit - fixed
        val marginPct = (netProfit / rev) * 100.0
        val breakEvenRevenue = if (varPct < 100.0) fixed / (1.0 - varPct / 100.0) else 0.0
        val paybackMonths = if (netProfit > 0) setup / netProfit else -1.0

        val bars = (1..6).map { mo ->
            val cumulNet = (netProfit * mo) - setup
            ChartBarPoint("M$mo", (rev * mo), ((variableCost + fixed) * mo) + if (mo == 1) setup else 0.0)
        }

        return CalculatorResult(
            headlineLabel = "Monthly Net Profit",
            headlineValue = InrFormatter.format(netProfit),
            metrics = listOf(
                "Net Margin" to "${InrFormatter.formatDecimal(marginPct, 1)}%",
                "Break-even Rev/mo" to InrFormatter.format(breakEvenRevenue),
                "Setup Payback" to if (paybackMonths > 0) "${InrFormatter.formatDecimal(paybackMonths, 1)} mo" else "Loss-making",
                "Variable Cost" to InrFormatter.format(variableCost)
            ),
            steps = listOf(
                "Gross profit = Revenue (${InrFormatter.format(rev)}) − Variable ${varPct.toInt()}% (${InrFormatter.format(variableCost)}) = ${InrFormatter.format(grossProfit)}",
                "Net profit = Gross − Fixed (${InrFormatter.format(fixed)}) = ${InrFormatter.format(netProfit)}",
                "Break-even monthly revenue = Fixed ÷ (1 − Variable%) = ${InrFormatter.format(breakEvenRevenue)}",
                "Note: Add GST compliance, working capital & owner salary to stress-test runway."
            ),
            bars = bars,
            primaryLegend = "Cumul. Revenue",
            secondaryLegend = "Cumul. Cost",
            summaryForHistory = "Margin ${InrFormatter.formatDecimal(marginPct, 1)}% • Profit ${InrFormatter.format(netProfit)}/mo"
        )
    }

    fun calculateDownPayment(
        vehiclePrice: Double,
        downPaymentPct: Double,
        interestRatePct: Double,
        tenureYears: Double
    ): CalculatorResult {
        val price = vehiclePrice.coerceAtLeast(50000.0)
        val dpPct = downPaymentPct.coerceIn(5.0, 80.0)
        val downPayment = price * (dpPct / 100.0)
        val loanAmount = (price - downPayment).coerceAtLeast(0.0)
        val r = interestRatePct.coerceIn(1.0, 24.0) / 12.0 / 100.0
        val months = (tenureYears.coerceIn(1.0, 10.0) * 12.0).toInt()
        val emi = if (loanAmount == 0.0) 0.0 else {
            val f = (1 + r).pow(months)
            loanAmount * r * f / (f - 1)
        }
        val totalInterest = (emi * months) - loanAmount
        val totalCost = downPayment + loanAmount + totalInterest

        return CalculatorResult(
            headlineLabel = "Down Payment Needed",
            headlineValue = InrFormatter.format(downPayment),
            metrics = listOf(
                "Loan Amount" to InrFormatter.format(loanAmount),
                "Monthly EMI" to InrFormatter.format(emi),
                "Total Interest" to InrFormatter.format(totalInterest),
                "Total Paid" to InrFormatter.format(totalCost)
            ),
            steps = listOf(
                "Down payment = ${dpPct.toInt()}% × ${InrFormatter.format(price)} = ${InrFormatter.format(downPayment)}",
                "Loan financed = ${InrFormatter.format(price)} − ${InrFormatter.format(downPayment)} = ${InrFormatter.format(loanAmount)}",
                "EMI for $months months @ ${InrFormatter.formatDecimal(interestRatePct)}% = ${InrFormatter.format(emi)}/mo",
                "Higher down payment lowers both EMI and lifetime interest burden."
            ),
            bars = listOf(
                ChartBarPoint("Down", downPayment),
                ChartBarPoint("Loan", loanAmount),
                ChartBarPoint("Interest", totalInterest)
            ),
            primaryLegend = "Amount (₹)",
            summaryForHistory = "Down ${InrFormatter.formatCompact(downPayment)} on ${InrFormatter.formatCompact(price)} • EMI ${InrFormatter.format(emi)}"
        )
    }

    fun calculateSolarPayback(
        systemKw: Double,
        costPerKwInr: Double,
        monthlyBillInr: Double,
        tariffPerUnit: Double
    ): CalculatorResult {
        val kw = systemKw.coerceIn(1.0, 10.0)
        val grossCost = kw * costPerKwInr.coerceIn(35000.0, 90000.0)
        // Verified PM Surya Ghar residential subsidy: ₹30k (1 kW), ₹60k (2 kW), capped at ₹78k (3 kW+)
        val subsidy = when {
            kw < 1.5 -> 30000.0
            kw < 2.5 -> 60000.0
            else -> 78000.0
        }
        val netCost = (grossCost - subsidy).coerceAtLeast(10000.0)
        val annualGenUnits = kw * 120.0 * 12.0 // ~120 units/kW/month conservative average
        val annualBillCap = monthlyBillInr * 12.0
        val annualSavings = (annualGenUnits * tariffPerUnit).coerceAtMost(annualBillCap * 1.05)
        val paybackYears = if (annualSavings > 0) netCost / annualSavings else 0.0
        val tenYearNetGain = (annualSavings * 10.0) - netCost

        val bars = (1..8).map { yr ->
            ChartBarPoint("Y$yr", annualSavings * yr, netCost)
        }

        return CalculatorResult(
            headlineLabel = "Est. Payback Period",
            headlineValue = "${InrFormatter.formatDecimal(paybackYears, 1)} yrs",
            metrics = listOf(
                "Gross System Cost" to InrFormatter.format(grossCost),
                "PM Surya Ghar Subsidy" to InrFormatter.format(subsidy),
                "Net Out-of-Pocket" to InrFormatter.format(netCost),
                "10-Yr Net Savings" to InrFormatter.format(tenYearNetGain)
            ),
            steps = listOf(
                "Gross cost = ${InrFormatter.formatDecimal(kw, 1)} kW × ${InrFormatter.format(costPerKwInr)} = ${InrFormatter.format(grossCost)}",
                "Residential PM Surya Ghar DBT subsidy cap applied: ${InrFormatter.format(subsidy)} (verify eligibility at pmsuryaghar.gov.in)",
                "Est. annual generation ≈ ${annualGenUnits.toInt()} units → ~${InrFormatter.format(annualSavings)}/yr saved",
                "Payback = Net Cost ÷ Annual Savings = ${InrFormatter.formatDecimal(paybackYears, 1)} years (25-yr typical panel warranty)."
            ),
            bars = bars,
            primaryLegend = "Cumul. Savings",
            secondaryLegend = "Net Cost",
            summaryForHistory = "${InrFormatter.formatDecimal(kw, 1)} kW solar payback ${InrFormatter.formatDecimal(paybackYears, 1)} yrs (after ₹${(subsidy / 1000).toInt()}k subsidy)"
        )
    }

    fun calculateApplianceRunningCost(
        wattageWatts: Double,
        hoursPerDay: Double,
        daysPerYear: Double,
        tariffPerUnit: Double
    ): CalculatorResult {
        val watts = wattageWatts.coerceIn(10.0, 5000.0)
        val hours = hoursPerDay.coerceIn(0.5, 24.0)
        val days = daysPerYear.coerceIn(1.0, 365.0)
        val rate = tariffPerUnit.coerceIn(2.0, 20.0)
        val dailyUnits = (watts / 1000.0) * hours
        val yearlyUnits = dailyUnits * days
        val monthlyUnits = yearlyUnits / 12.0
        val yearlyCost = yearlyUnits * rate
        val fiveYearCost = yearlyCost * 5.0

        return CalculatorResult(
            headlineLabel = "Yearly Power Cost",
            headlineValue = InrFormatter.format(yearlyCost),
            metrics = listOf(
                "Daily Consumption" to "${InrFormatter.formatDecimal(dailyUnits, 2)} kWh",
                "Monthly Avg." to "${InrFormatter.formatDecimal(monthlyUnits, 1)} kWh",
                "Annual Units" to "${yearlyUnits.toInt()} units",
                "5-Year Power Cost" to InrFormatter.format(fiveYearCost)
            ),
            steps = listOf(
                "Daily kWh = (${watts.toInt()} W ÷ 1000) × ${InrFormatter.formatDecimal(hours, 1)} hrs = ${InrFormatter.formatDecimal(dailyUnits, 2)} units/day",
                "Annual kWh = ${InrFormatter.formatDecimal(dailyUnits, 2)} × ${days.toInt()} days = ${yearlyUnits.toInt()} units/yr",
                "Annual cost = ${yearlyUnits.toInt()} × ₹${InrFormatter.formatDecimal(rate, 2)}/unit = ${InrFormatter.format(yearlyCost)}",
                "Multiply by 5 yrs (${InrFormatter.format(fiveYearCost)}) to compare against a higher BEE star-rated model."
            ),
            bars = (1..5).map { yr -> ChartBarPoint("Y$yr", yearlyCost * yr) },
            primaryLegend = "Cumulative Power Cost (₹)",
            summaryForHistory = "${watts.toInt()}W × ${InrFormatter.formatDecimal(hours, 1)}h/d → ${InrFormatter.format(yearlyCost)}/yr"
        )
    }
}

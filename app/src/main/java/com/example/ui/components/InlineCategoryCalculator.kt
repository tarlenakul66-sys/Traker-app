package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.CalculatorEngines
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.util.InrFormatter
import kotlin.math.roundToInt

@Composable
fun InlineCategoryCalculators(
    calculatorIds: List<String>,
    onOpenFullTool: (String) -> Unit
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current
    if (calculatorIds.isEmpty()) return

    var activeId by remember(calculatorIds) { mutableStateOf(calculatorIds.first()) }
    var showSteps by remember { mutableStateOf(false) }
    var showDealsSheet by remember { mutableStateOf(false) }

    // Editable interactive values shared cleanly across tools
    var amount by remember(activeId) {
        mutableDoubleStateOf(
            when (activeId) {
                "emi", "down_payment" -> 1000000.0
                "rent_vs_buy" -> 6500000.0
                "savings" -> 500000.0
                "margin" -> 400000.0
                "tco" -> 45000.0
                "cash_vs_emi" -> 60000.0
                "inflation", "budget" -> 50000.0
                "study_budget" -> 120000.0
                "course_fee_compare" -> 250000.0
                "scholarship_calc" -> 300000.0
                else -> 100000.0
            }
        )
    }
    var secondary by remember(activeId) {
        mutableDoubleStateOf(
            when (activeId) {
                "emi", "down_payment" -> 8.8
                "compound" -> 12.0
                "simple" -> 7.5
                "savings" -> 10.0
                "fuel" -> 40.0
                "ev" -> 40.0
                "solar" -> 4200.0
                "solar_payback" -> 3.0
                "electricity" -> 350.0
                "running_cost" -> 1500.0
                "inflation" -> 6.0
                "rent_vs_buy" -> 22000.0
                "cash_vs_emi" -> 14.0
                "construction" -> 1200.0
                "trip" -> 4.0
                "margin" -> 65000.0
                "budget" -> 50.0
                "study_budget" -> 8000.0
                "course_fee_compare" -> 450000.0
                "scholarship_calc" -> 25.0
                else -> 5.0
            }
        )
    }
    var tertiary by remember(activeId) {
        mutableDoubleStateOf(
            when (activeId) {
                "emi", "down_payment" -> 5.0
                "compound", "inflation", "rent_vs_buy" -> 10.0
                "simple", "savings" -> 5.0
                "fuel" -> 45.0
                "ev" -> 100.0
                "solar", "solar_payback", "running_cost" -> 8.0
                "electricity" -> 180.0
                "cash_vs_emi" -> 12.0
                "construction" -> 2000.0
                "trip" -> 3.0
                "margin" -> 180000.0
                "budget" -> 30.0
                "tco" -> 5.0
                "study_budget" -> 3.0
                "course_fee_compare" -> 2.0
                "scholarship_calc" -> 3.0
                else -> 5.0
            }
        )
    }
    var extra by remember(activeId) {
        mutableDoubleStateOf(
            when (activeId) {
                "down_payment" -> 20.0
                "solar_payback" -> 55000.0
                "running_cost" -> 6.0
                "fuel" -> 105.0
                "ev" -> 3.0
                "trip" -> 3500.0
                "margin" -> 45.0
                "study_budget" -> 20000.0
                "course_fee_compare" -> 15000.0
                "scholarship_calc" -> 25000.0
                else -> 20.0
            }
        )
    }

    val result = remember(activeId, amount, secondary, tertiary, extra) {
        when (activeId) {
            "emi" -> CalculatorEngines.calculateEmi(amount, secondary, tertiary)
            "down_payment" -> CalculatorEngines.calculateDownPayment(amount, extra, secondary, tertiary)
            "compound" -> CalculatorEngines.calculateCompoundInterest(amount, secondary, tertiary)
            "simple" -> CalculatorEngines.calculateSimpleInterest(amount, secondary, tertiary)
            "savings" -> CalculatorEngines.calculateMonthlySavingsGoal(amount, tertiary, secondary)
            "fuel" -> CalculatorEngines.calculateFuelCost(secondary, tertiary, extra)
            "ev" -> CalculatorEngines.calculateEvCharging(secondary, tertiary, extra, 8.0)
            "solar" -> CalculatorEngines.calculateSolarKw(secondary, tertiary, 5.2)
            "solar_payback" -> CalculatorEngines.calculateSolarPayback(secondary, extra, 4200.0, tertiary)
            "electricity" -> CalculatorEngines.calculateElectricityBill(secondary, tertiary)
            "running_cost" -> CalculatorEngines.calculateApplianceRunningCost(secondary, extra, 240.0, tertiary)
            "tco" -> CalculatorEngines.calculateTco(amount, 6000.0, 2000.0, amount * 0.25, tertiary)
            "inflation" -> CalculatorEngines.calculateInflation(amount, secondary, tertiary)
            "rent_vs_buy" -> CalculatorEngines.calculateRentVsBuy(amount, 20.0, 8.7, secondary, 6.0, tertiary)
            "cash_vs_emi" -> CalculatorEngines.calculateCashVsEmi(amount, secondary, tertiary, 499.0, 7.0)
            "construction" -> CalculatorEngines.calculateConstructionCost(secondary, tertiary, 10.0)
            "trip" -> CalculatorEngines.calculateTripBudget(secondary, tertiary, 4500.0, extra, 900.0)
            "margin" -> CalculatorEngines.calculateStartupMargin(amount, secondary, tertiary, extra)
            "study_budget" -> CalculatorEngines.calculateStudyBudget(amount, secondary, extra, tertiary)
            "course_fee_compare" -> CalculatorEngines.calculateCourseFeeComparison(amount, secondary, extra, tertiary)
            "scholarship_calc" -> CalculatorEngines.calculateScholarship(amount, secondary, extra, tertiary)
            else -> CalculatorEngines.calculateBudgetSplit(amount, secondary, tertiary)
        }
    }

    val dealContextSummary = remember(activeId, amount, secondary, tertiary, extra) {
        when (activeId) {
            "trip" -> "${secondary.toInt()} travelers • ${tertiary.toInt()} nights • Est. ${InrFormatter.format(extra)}/night stay"
            "solar" -> "Monthly bill ${InrFormatter.format(secondary)} • Tariff ₹${InrFormatter.formatDecimal(tertiary)}/unit"
            "solar_payback" -> "${InrFormatter.formatDecimal(secondary, 1)} kW system • ${InrFormatter.format(extra)}/kW • ₹${InrFormatter.formatDecimal(tertiary)}/unit"
            "emi" -> "Loan ${InrFormatter.format(amount)} • ${InrFormatter.formatDecimal(secondary)}% • ${tertiary.toInt()} yrs"
            "down_payment" -> "Vehicle ${InrFormatter.format(amount)} • ${extra.toInt()}% down • ${tertiary.toInt()} yrs"
            "cash_vs_emi" -> "Item ${InrFormatter.format(amount)} • ${InrFormatter.formatDecimal(secondary)}% • ${tertiary.toInt()} mo"
            "rent_vs_buy" -> "Home ${InrFormatter.format(amount)} • Rent ${InrFormatter.format(secondary)}/mo • ${tertiary.toInt()} yrs"
            "construction" -> "${secondary.toInt()} sq ft • ${InrFormatter.format(tertiary)}/sq ft"
            "fuel" -> "${secondary.toInt()} km/day • ${InrFormatter.formatDecimal(tertiary)} km/L • ₹${InrFormatter.formatDecimal(extra)}/L"
            "ev" -> "${secondary.toInt()} km/day • ${tertiary.toInt()} km range • ${InrFormatter.formatDecimal(extra)} kWh"
            "running_cost" -> "${secondary.toInt()}W • ${InrFormatter.formatDecimal(extra, 1)} hrs/day • ₹${InrFormatter.formatDecimal(tertiary)}/unit"
            "electricity" -> "${secondary.toInt()} units/mo • Fixed ${InrFormatter.format(tertiary)}"
            "tco" -> "Purchase ${InrFormatter.format(amount)} • ${tertiary.toInt()} years ownership"
            "margin" -> "Setup ${InrFormatter.format(amount)} • Revenue ${InrFormatter.format(tertiary)}/mo"
            "study_budget" -> "Tuition ${InrFormatter.format(amount)}/yr • Hostel ${InrFormatter.format(secondary)}/mo • ${tertiary.toInt()} yrs"
            "course_fee_compare" -> "Option A ${InrFormatter.format(amount)} vs Option B ${InrFormatter.format(secondary)} • ${tertiary.toInt()} yrs"
            "scholarship_calc" -> "Course fee ${InrFormatter.format(amount)} • ${InrFormatter.formatDecimal(secondary)}% aid + ${InrFormatter.format(extra)} grant"
            else -> "Target ${InrFormatter.format(amount)} • ${InrFormatter.formatDecimal(secondary)}% • ${tertiary.toInt()} yrs"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Calculator selector chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(calculatorIds, key = { it }) { id ->
                FilterChip(
                    selected = activeId == id,
                    onClick = { activeId = id },
                    label = { Text(strings.calculatorTitles[id] ?: id, maxLines = 1) },
                    modifier = Modifier.testTag("inline_calc_chip_$id")
                )
            }
        }

        // Result Hero
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            result.headlineLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            result.headlineValue,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenFullTool(activeId) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Full Tool", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
                result.metrics.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (k, v) ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(k, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(v, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Button(
                    onClick = { showDealsSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("inline_calc_deals_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(calculatorDealsCtaLabel(activeId, language), fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        // Editable Sliders
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            when (activeId) {
                "emi" -> {
                    InlineSlider("Loan Principal", InrFormatter.format(amount), amount, 50000.0..10000000.0) { amount = it }
                    InlineSlider("Interest Rate %", "${InrFormatter.formatDecimal(secondary)}%", secondary, 4.0..22.0) { secondary = it }
                    InlineSlider("Tenure (Years)", CalculatorEngines.formatTenureYearsAndMonths((tertiary * 12).roundToInt()), tertiary, 1.0..30.0) { tertiary = it }
                }
                "down_payment" -> {
                    InlineSlider("Vehicle Price", InrFormatter.format(amount), amount, 60000.0..5000000.0) { amount = it }
                    InlineSlider("Down Payment %", "${InrFormatter.formatDecimal(extra, 1)}%", extra, 10.0..60.0) { extra = it }
                    InlineSlider("Interest Rate %", "${InrFormatter.formatDecimal(secondary)}%", secondary, 5.0..18.0) { secondary = it }
                    InlineSlider("Tenure (Years)", CalculatorEngines.formatTenureYearsAndMonths((tertiary * 12).roundToInt()), tertiary, 1.0..7.0) { tertiary = it }
                }
                "fuel" -> {
                    InlineSlider("Daily km", "${secondary.toInt()} km", secondary, 5.0..150.0) { secondary = it }
                    InlineSlider("Mileage (km/L)", "${InrFormatter.formatDecimal(tertiary)} km/L", tertiary, 8.0..85.0) { tertiary = it }
                    InlineSlider("Fuel Price / L", "₹${InrFormatter.formatDecimal(extra)}", extra, 70.0..135.0) { extra = it }
                }
                "ev" -> {
                    InlineSlider("Daily km", "${secondary.toInt()} km", secondary, 5.0..150.0) { secondary = it }
                    InlineSlider("Real Range / Charge", "${tertiary.toInt()} km", tertiary, 50.0..450.0) { tertiary = it }
                    InlineSlider("Battery (kWh)", "${InrFormatter.formatDecimal(extra)} kWh", extra, 1.5..70.0) { extra = it }
                }
                "solar" -> {
                    InlineSlider("Monthly Bill", InrFormatter.format(secondary), secondary, 1000.0..20000.0) { secondary = it }
                    InlineSlider("Tariff (₹/unit)", "₹${InrFormatter.formatDecimal(tertiary)}", tertiary, 4.0..14.0) { tertiary = it }
                }
                "solar_payback" -> {
                    InlineSlider("System Size (kW)", "${InrFormatter.formatDecimal(secondary, 1)} kW", secondary, 1.0..10.0) { secondary = it }
                    InlineSlider("Cost per kW", InrFormatter.format(extra), extra, 40000.0..80000.0) { extra = it }
                    InlineSlider("Tariff (₹/unit)", "₹${InrFormatter.formatDecimal(tertiary)}", tertiary, 4.0..14.0) { tertiary = it }
                }
                "electricity" -> {
                    InlineSlider("Monthly Units (kWh)", "${secondary.toInt()} u", secondary, 50.0..1200.0) { secondary = it }
                    InlineSlider("Fixed Charge", InrFormatter.format(tertiary), tertiary, 0.0..600.0) { tertiary = it }
                }
                "running_cost" -> {
                    InlineSlider("Power Rating (Watts)", "${secondary.toInt()} W", secondary, 30.0..3000.0) { secondary = it }
                    InlineSlider("Hours Used / Day", "${InrFormatter.formatDecimal(extra, 1)} hrs", extra, 0.5..24.0) { extra = it }
                    InlineSlider("Tariff (₹/unit)", "₹${InrFormatter.formatDecimal(tertiary)}", tertiary, 4.0..14.0) { tertiary = it }
                }
                "compound", "simple" -> {
                    InlineSlider("Principal", InrFormatter.format(amount), amount, 10000.0..2000000.0) { amount = it }
                    InlineSlider("Rate % p.a.", "${InrFormatter.formatDecimal(secondary)}%", secondary, 3.0..20.0) { secondary = it }
                    InlineSlider("Years", "${tertiary.toInt()} yrs", tertiary, 1.0..30.0) { tertiary = it }
                }
                "savings" -> {
                    InlineSlider("Target Goal", InrFormatter.format(amount), amount, 50000.0..10000000.0) { amount = it }
                    InlineSlider("Est. Return %", "${InrFormatter.formatDecimal(secondary)}%", secondary, 1.0..16.0) { secondary = it }
                    InlineSlider("Years", "${tertiary.toInt()} yrs", tertiary, 1.0..25.0) { tertiary = it }
                }
                "inflation" -> {
                    InlineSlider("Today's Expense", InrFormatter.format(amount), amount, 5000.0..500000.0) { amount = it }
                    InlineSlider("Inflation % / yr", "${InrFormatter.formatDecimal(secondary)}%", secondary, 2.0..14.0) { secondary = it }
                    InlineSlider("Years Ahead", "${tertiary.toInt()} yrs", tertiary, 1.0..30.0) { tertiary = it }
                }
                "rent_vs_buy" -> {
                    InlineSlider("Property Price", InrFormatter.format(amount), amount, 1500000.0..20000000.0) { amount = it }
                    InlineSlider("Monthly Rent", InrFormatter.format(secondary), secondary, 5000.0..100000.0) { secondary = it }
                    InlineSlider("Years", "${tertiary.toInt()} yrs", tertiary, 5.0..25.0) { tertiary = it }
                }
                "cash_vs_emi" -> {
                    InlineSlider("Item Price", InrFormatter.format(amount), amount, 10000.0..300000.0) { amount = it }
                    InlineSlider("EMI Rate %", "${InrFormatter.formatDecimal(secondary)}%", secondary, 0.0..26.0) { secondary = it }
                    InlineSlider("Tenure (Months)", "${tertiary.toInt()} mo", tertiary, 3.0..36.0) { tertiary = it }
                }
                "construction" -> {
                    InlineSlider("Built-up Area", "${secondary.toInt()} sq ft", secondary, 400.0..4000.0) { secondary = it }
                    InlineSlider("Rate / sq ft", "₹${tertiary.toInt()}", tertiary, 1400.0..3500.0) { tertiary = it }
                }
                "trip" -> {
                    InlineSlider("Travelers", "${secondary.toInt()} people", secondary, 1.0..10.0) { secondary = it }
                    InlineSlider("Nights", "${tertiary.toInt()} nights", tertiary, 1.0..12.0) { tertiary = it }
                    InlineSlider("Stay / Room / Night", InrFormatter.format(extra), extra, 800.0..12000.0) { extra = it }
                }
                "margin" -> {
                    InlineSlider("Setup Cost", InrFormatter.format(amount), amount, 25000.0..2500000.0) { amount = it }
                    InlineSlider("Fixed Cost / mo", InrFormatter.format(secondary), secondary, 5000.0..300000.0) { secondary = it }
                    InlineSlider("Revenue / mo", InrFormatter.format(tertiary), tertiary, 10000.0..1000000.0) { tertiary = it }
                    InlineSlider("Variable Cost %", "${InrFormatter.formatDecimal(extra, 1)}%", extra, 10.0..85.0) { extra = it }
                }
                "tco" -> {
                    InlineSlider("Purchase Price", InrFormatter.format(amount), amount, 10000.0..1500000.0) { amount = it }
                    InlineSlider("Ownership Years", "${tertiary.toInt()} yrs", tertiary, 1.0..12.0) { tertiary = it }
                }
                "study_budget" -> {
                    InlineSlider("Annual Tuition Fee", InrFormatter.format(amount), amount, 0.0..1500000.0) { amount = it }
                    InlineSlider("Hostel / Living / mo", InrFormatter.format(secondary), secondary, 0.0..50000.0) { secondary = it }
                    InlineSlider("Books / Exam / yr", InrFormatter.format(extra), extra, 0.0..150000.0) { extra = it }
                    InlineSlider("Course Duration", "${tertiary.toInt()} yrs", tertiary, 1.0..6.0) { tertiary = it }
                }
                "course_fee_compare" -> {
                    InlineSlider("Option A Total Fee", InrFormatter.format(amount), amount, 5000.0..3000000.0) { amount = it }
                    InlineSlider("Option B Total Fee", InrFormatter.format(secondary), secondary, 5000.0..3000000.0) { secondary = it }
                    InlineSlider("Shared Extras / yr", InrFormatter.format(extra), extra, 0.0..200000.0) { extra = it }
                    InlineSlider("Course Duration", "${tertiary.toInt()} yrs", tertiary, 1.0..6.0) { tertiary = it }
                }
                "scholarship_calc" -> {
                    InlineSlider("Total Course Fee", InrFormatter.format(amount), amount, 5000.0..3000000.0) { amount = it }
                    InlineSlider("Scholarship %", "${InrFormatter.formatDecimal(secondary)}%", secondary, 0.0..100.0) { secondary = it }
                    InlineSlider("Fixed Grant / Stipend", InrFormatter.format(extra), extra, 0.0..500000.0) { extra = it }
                    InlineSlider("Course Duration", "${tertiary.toInt()} yrs", tertiary, 1.0..6.0) { tertiary = it }
                }
                else -> {
                    InlineSlider("Monthly Income", InrFormatter.format(amount), amount, 15000.0..400000.0) { amount = it }
                    InlineSlider("Needs %", "${InrFormatter.formatDecimal(secondary, 1)}%", secondary, 25.0..75.0) { secondary = it }
                    InlineSlider("Wants %", "${InrFormatter.formatDecimal(tertiary, 1)}%", tertiary, 5.0..(95.0 - secondary).coerceAtLeast(10.0)) { tertiary = it }
                }
            }
        }

        // Visual chart
        DualBarChart(
            bars = result.bars,
            primaryLegend = result.primaryLegend,
            secondaryLegend = result.secondaryLegend,
            stacked = activeId in listOf("emi", "compound", "simple", "savings", "tco", "inflation", "cash_vs_emi", "study_budget", "course_fee_compare", "scholarship_calc")
        )

        // Expandable Steps
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { showSteps = !showSteps }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Calculation Explanation", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Icon(
                if (showSteps) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = "Toggle explanation",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        AnimatedVisibility(visible = showSteps) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                result.steps.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
    }

    if (showDealsSheet) {
        val calcBudgetMax = when (activeId) {
            "trip" -> extra.toLong()
            "tco", "cash_vs_emi", "emi", "down_payment", "rent_vs_buy" -> amount.toLong()
            "solar_payback" -> (secondary * extra).toLong()
            "study_budget" -> ((amount + secondary * 12.0 + extra) * tertiary).toLong()
            "course_fee_compare" -> (minOf(amount, secondary) + extra * tertiary).toLong()
            "scholarship_calc" -> amount.toLong()
            else -> null
        }
        CalculatorDealsSheet(
            calculatorId = activeId,
            headlineLabel = result.headlineLabel,
            headlineValue = result.headlineValue,
            contextSummary = dealContextSummary,
            budgetMinInr = 0L,
            budgetMaxInr = calcBudgetMax,
            nights = if (activeId == "trip") tertiary.toInt() else null,
            travelers = if (activeId == "trip") secondary.toInt() else null,
            onDismiss = { showDealsSheet = false }
        )
    }
}

@Composable
private fun InlineSlider(
    label: String,
    valueText: String,
    value: Double,
    range: ClosedFloatingPointRange<Double>,
    onChange: (Double) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            EditableValueChip(
                label = label,
                valueText = valueText,
                value = value,
                range = range,
                textStyle = MaterialTheme.typography.labelLarge,
                onConfirmValue = onChange
            )
        }
        Slider(
            value = value.toFloat().coerceIn(range.start.toFloat(), range.endInclusive.toFloat()),
            onValueChange = { onChange(it.toDouble()) },
            valueRange = range.start.toFloat()..range.endInclusive.toFloat()
        )
    }
}

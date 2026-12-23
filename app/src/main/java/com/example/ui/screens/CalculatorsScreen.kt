package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.CalculatorCatalog
import com.example.domain.CalculatorEngines
import com.example.i18n.LocalDecidelyStrings
import com.example.model.BudgetExpense
import com.example.model.ExpenseBucket
import com.example.ui.components.DonutSplitChart
import com.example.ui.components.DualBarChart
import com.example.util.InrFormatter

@Composable
fun CalculatorsScreen(
    selectedCalculatorId: String,
    defaultBudgetInr: Double,
    expenses: List<BudgetExpense>,
    onSelectCalculator: (String) -> Unit,
    onSaveHistory: (title: String, summary: String, categoryId: String, calcId: String) -> Unit,
    onAddExpense: (title: String, bucket: ExpenseBucket, amountInr: Double) -> Unit,
    onDeleteExpense: (String) -> Unit
) {
    val strings = LocalDecidelyStrings.current
    var showSteps by remember { mutableStateOf(true) }

    // Interactive state for all 10 calculators
    var emiPrincipal by remember { mutableDoubleStateOf(1000000.0) }
    var emiRate by remember { mutableDoubleStateOf(8.8) }
    var emiYears by remember { mutableDoubleStateOf(5.0) }

    var ciPrincipal by remember { mutableDoubleStateOf(100000.0) }
    var ciRate by remember { mutableDoubleStateOf(12.0) }
    var ciYears by remember { mutableDoubleStateOf(10.0) }

    var siPrincipal by remember { mutableDoubleStateOf(100000.0) }
    var siRate by remember { mutableDoubleStateOf(7.5) }
    var siYears by remember { mutableDoubleStateOf(5.0) }

    var goalAmount by remember { mutableDoubleStateOf(500000.0) }
    var goalYears by remember { mutableDoubleStateOf(5.0) }
    var goalReturn by remember { mutableDoubleStateOf(10.0) }

    var fuelKm by remember { mutableDoubleStateOf(40.0) }
    var fuelMileage by remember { mutableDoubleStateOf(45.0) }
    var fuelPrice by remember { mutableDoubleStateOf(105.0) }

    var evKm by remember { mutableDoubleStateOf(40.0) }
    var evRange by remember { mutableDoubleStateOf(100.0) }
    var evBattery by remember { mutableDoubleStateOf(3.0) }
    var evRate by remember { mutableDoubleStateOf(8.0) }

    var solarBill by remember { mutableDoubleStateOf(4200.0) }
    var solarTariff by remember { mutableDoubleStateOf(8.0) }
    var solarSun by remember { mutableDoubleStateOf(5.2) }

    var elecUnits by remember { mutableDoubleStateOf(350.0) }
    var elecFixed by remember { mutableDoubleStateOf(180.0) }

    var tcoPrice by remember { mutableDoubleStateOf(120000.0) }
    var tcoRun by remember { mutableDoubleStateOf(18000.0) }
    var tcoMaint by remember { mutableDoubleStateOf(4000.0) }
    var tcoResale by remember { mutableDoubleStateOf(40000.0) }
    var tcoYears by remember { mutableDoubleStateOf(5.0) }

    var budgetIncome by remember(defaultBudgetInr) { mutableDoubleStateOf(defaultBudgetInr.coerceAtLeast(10000.0)) }
    var budgetNeeds by remember { mutableDoubleStateOf(50.0) }
    var budgetWants by remember { mutableDoubleStateOf(30.0) }

    // Daily Expense Tracker form state
    var expenseTitle by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseBucket by remember { mutableStateOf(ExpenseBucket.NEEDS) }

    // 6 additional calculator states
    var infCost by remember { mutableDoubleStateOf(50000.0) }
    var infRate by remember { mutableDoubleStateOf(6.0) }
    var infYears by remember { mutableDoubleStateOf(10.0) }

    var rvbPrice by remember { mutableDoubleStateOf(6500000.0) }
    var rvbDownPct by remember { mutableDoubleStateOf(20.0) }
    var rvbLoanRate by remember { mutableDoubleStateOf(8.7) }
    var rvbRent by remember { mutableDoubleStateOf(22000.0) }
    var rvbRentEsc by remember { mutableDoubleStateOf(6.0) }
    var rvbYears by remember { mutableDoubleStateOf(12.0) }

    var cvePrice by remember { mutableDoubleStateOf(60000.0) }
    var cveRate by remember { mutableDoubleStateOf(14.0) }
    var cveMonths by remember { mutableDoubleStateOf(12.0) }
    var cveFee by remember { mutableDoubleStateOf(499.0) }
    var cveSaveReturn by remember { mutableDoubleStateOf(7.0) }

    var conArea by remember { mutableDoubleStateOf(1200.0) }
    var conRate by remember { mutableDoubleStateOf(2000.0) }
    var conContPct by remember { mutableDoubleStateOf(10.0) }

    var tripPeople by remember { mutableDoubleStateOf(4.0) }
    var tripNights by remember { mutableDoubleStateOf(3.0) }
    var tripTransport by remember { mutableDoubleStateOf(4500.0) }
    var tripHotel by remember { mutableDoubleStateOf(3500.0) }
    var tripFood by remember { mutableDoubleStateOf(900.0) }

    var bizSetup by remember { mutableDoubleStateOf(400000.0) }
    var bizFixed by remember { mutableDoubleStateOf(65000.0) }
    var bizRevenue by remember { mutableDoubleStateOf(180000.0) }
    var bizVarPct by remember { mutableDoubleStateOf(45.0) }

    var dpPrice by remember { mutableDoubleStateOf(1000000.0) }
    var dpPct by remember { mutableDoubleStateOf(20.0) }
    var dpRate by remember { mutableDoubleStateOf(8.8) }
    var dpYears by remember { mutableDoubleStateOf(5.0) }

    var spKw by remember { mutableDoubleStateOf(3.0) }
    var spCostPerKw by remember { mutableDoubleStateOf(55000.0) }
    var spBill by remember { mutableDoubleStateOf(4200.0) }
    var spTariff by remember { mutableDoubleStateOf(8.0) }

    var rcWatts by remember { mutableDoubleStateOf(1500.0) }
    var rcHours by remember { mutableDoubleStateOf(6.0) }
    var rcDays by remember { mutableDoubleStateOf(240.0) }
    var rcTariff by remember { mutableDoubleStateOf(8.0) }
    var showDealsSheet by remember { mutableStateOf(false) }

    val activeDef = remember(selectedCalculatorId) {
        CalculatorCatalog.all.firstOrNull { it.id == selectedCalculatorId } ?: CalculatorCatalog.all.first()
    }

    val result = remember(
        activeDef.id,
        emiPrincipal, emiRate, emiYears,
        ciPrincipal, ciRate, ciYears,
        siPrincipal, siRate, siYears,
        goalAmount, goalYears, goalReturn,
        fuelKm, fuelMileage, fuelPrice,
        evKm, evRange, evBattery, evRate,
        solarBill, solarTariff, solarSun,
        elecUnits, elecFixed,
        tcoPrice, tcoRun, tcoMaint, tcoResale, tcoYears,
        budgetIncome, budgetNeeds, budgetWants,
        infCost, infRate, infYears,
        rvbPrice, rvbDownPct, rvbLoanRate, rvbRent, rvbRentEsc, rvbYears,
        cvePrice, cveRate, cveMonths, cveFee, cveSaveReturn,
        conArea, conRate, conContPct,
        tripPeople, tripNights, tripTransport, tripHotel, tripFood,
        bizSetup, bizFixed, bizRevenue, bizVarPct,
        dpPrice, dpPct, dpRate, dpYears,
        spKw, spCostPerKw, spBill, spTariff,
        rcWatts, rcHours, rcDays, rcTariff
    ) {
        when (activeDef.id) {
            "emi" -> CalculatorEngines.calculateEmi(emiPrincipal, emiRate, emiYears)
            "compound" -> CalculatorEngines.calculateCompoundInterest(ciPrincipal, ciRate, ciYears)
            "simple" -> CalculatorEngines.calculateSimpleInterest(siPrincipal, siRate, siYears)
            "savings" -> CalculatorEngines.calculateMonthlySavingsGoal(goalAmount, goalYears, goalReturn)
            "fuel" -> CalculatorEngines.calculateFuelCost(fuelKm, fuelMileage, fuelPrice)
            "ev" -> CalculatorEngines.calculateEvCharging(evKm, evRange, evBattery, evRate)
            "solar" -> CalculatorEngines.calculateSolarKw(solarBill, solarTariff, solarSun)
            "electricity" -> CalculatorEngines.calculateElectricityBill(elecUnits, elecFixed)
            "tco" -> CalculatorEngines.calculateTco(tcoPrice, tcoRun, tcoMaint, tcoResale, tcoYears)
            "inflation" -> CalculatorEngines.calculateInflation(infCost, infRate, infYears)
            "rent_vs_buy" -> CalculatorEngines.calculateRentVsBuy(rvbPrice, rvbDownPct, rvbLoanRate, rvbRent, rvbRentEsc, rvbYears)
            "cash_vs_emi" -> CalculatorEngines.calculateCashVsEmi(cvePrice, cveRate, cveMonths, cveFee, cveSaveReturn)
            "construction" -> CalculatorEngines.calculateConstructionCost(conArea, conRate, conContPct)
            "trip" -> CalculatorEngines.calculateTripBudget(tripPeople, tripNights, tripTransport, tripHotel, tripFood)
            "margin" -> CalculatorEngines.calculateStartupMargin(bizSetup, bizFixed, bizRevenue, bizVarPct)
            "down_payment" -> CalculatorEngines.calculateDownPayment(dpPrice, dpPct, dpRate, dpYears)
            "solar_payback" -> CalculatorEngines.calculateSolarPayback(spKw, spCostPerKw, spBill, spTariff)
            "running_cost" -> CalculatorEngines.calculateApplianceRunningCost(rcWatts, rcHours, rcDays, rcTariff)
            else -> CalculatorEngines.calculateBudgetSplit(budgetIncome, budgetNeeds, budgetWants)
        }
    }

    val dealContextSummary = remember(
        activeDef.id,
        emiPrincipal, emiRate, emiYears,
        ciPrincipal, ciRate, ciYears,
        siPrincipal, siRate, siYears,
        goalAmount, goalYears, goalReturn,
        fuelKm, fuelMileage, fuelPrice,
        evKm, evRange, evBattery, evRate,
        solarBill, solarTariff,
        elecUnits, elecFixed,
        tcoPrice, tcoYears,
        budgetIncome, budgetNeeds, budgetWants,
        infCost, infRate, infYears,
        rvbPrice, rvbRent, rvbYears,
        cvePrice, cveRate, cveMonths,
        conArea, conRate,
        tripPeople, tripNights, tripHotel,
        bizSetup, bizRevenue,
        dpPrice, dpPct, dpYears,
        spKw, spCostPerKw, spTariff,
        rcWatts, rcHours, rcTariff
    ) {
        when (activeDef.id) {
            "trip" -> "${tripPeople.toInt()} travelers • ${tripNights.toInt()} nights • Est. ${InrFormatter.format(tripHotel)}/night room"
            "solar" -> "Monthly bill ${InrFormatter.format(solarBill)} • Tariff ₹${InrFormatter.formatDecimal(solarTariff)}/unit"
            "solar_payback" -> "${InrFormatter.formatDecimal(spKw, 1)} kW • ${InrFormatter.format(spCostPerKw)}/kW • ₹${InrFormatter.formatDecimal(spTariff)}/unit"
            "emi" -> "Loan ${InrFormatter.format(emiPrincipal)} • ${InrFormatter.formatDecimal(emiRate)}% • ${emiYears.toInt()} yrs"
            "down_payment" -> "Vehicle ${InrFormatter.format(dpPrice)} • ${dpPct.toInt()}% down • ${dpYears.toInt()} yrs"
            "cash_vs_emi" -> "Item ${InrFormatter.format(cvePrice)} • ${InrFormatter.formatDecimal(cveRate)}% • ${cveMonths.toInt()} mo"
            "rent_vs_buy" -> "Home ${InrFormatter.format(rvbPrice)} • Rent ${InrFormatter.format(rvbRent)}/mo • ${rvbYears.toInt()} yrs"
            "construction" -> "${conArea.toInt()} sq ft • ${InrFormatter.format(conRate)}/sq ft"
            "fuel" -> "${fuelKm.toInt()} km/day • ${InrFormatter.formatDecimal(fuelMileage)} km/L • ₹${InrFormatter.formatDecimal(fuelPrice)}/L"
            "ev" -> "${evKm.toInt()} km/day • ${evRange.toInt()} km range • ${InrFormatter.formatDecimal(evBattery)} kWh"
            "running_cost" -> "${rcWatts.toInt()}W • ${InrFormatter.formatDecimal(rcHours, 1)} hrs/day • ₹${InrFormatter.formatDecimal(rcTariff)}/unit"
            "electricity" -> "${elecUnits.toInt()} units/mo • Fixed ${InrFormatter.format(elecFixed)}"
            "tco" -> "Purchase ${InrFormatter.format(tcoPrice)} • ${tcoYears.toInt()} yrs ownership"
            "margin" -> "Setup ${InrFormatter.format(bizSetup)} • Revenue ${InrFormatter.format(bizRevenue)}/mo"
            "compound" -> "Principal ${InrFormatter.format(ciPrincipal)} • ${InrFormatter.formatDecimal(ciRate)}% • ${ciYears.toInt()} yrs"
            "simple" -> "Principal ${InrFormatter.format(siPrincipal)} • ${InrFormatter.formatDecimal(siRate)}% • ${siYears.toInt()} yrs"
            "savings" -> "Goal ${InrFormatter.format(goalAmount)} • ${goalYears.toInt()} yrs • ${InrFormatter.formatDecimal(goalReturn)}%"
            "inflation" -> "Today ${InrFormatter.format(infCost)} • ${InrFormatter.formatDecimal(infRate)}% • ${infYears.toInt()} yrs"
            else -> "Income ${InrFormatter.format(budgetIncome)}/mo • Needs ${budgetNeeds.toInt()}% / Wants ${budgetWants.toInt()}%"
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Calculators (${CalculatorCatalog.all.size})",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = strings.calculatorDescs[activeDef.id] ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Calculator Selector Strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CalculatorCatalog.all, key = { it.id }) { def ->
                        val selected = def.id == activeDef.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCalculator(def.id) },
                            label = { Text(strings.calculatorTitles[def.id] ?: def.id) },
                            modifier = Modifier.testTag("calc_chip_${def.id}")
                        )
                    }
                }
            }

            // Result Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = result.headlineLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = result.headlineValue,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.testTag("calc_headline_value")
                                )
                            }
                            Button(
                                onClick = {
                                    onSaveHistory(
                                        strings.calculatorTitles[activeDef.id] ?: activeDef.id,
                                        result.summaryForHistory,
                                        activeDef.categoryId,
                                        activeDef.id
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("calc_save_history_button")
                            ) {
                                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save")
                            }
                        }

                        // Secondary metric grid
                        val chunked = result.metrics.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            chunked.forEach { rowPairs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPairs.forEach { (k, v) ->
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    k,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    v,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    if (rowPairs.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }

                        Button(
                            onClick = { showDealsSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("calc_show_deals_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = com.example.ui.components.calculatorDealsCtaLabel(
                                    activeDef.id,
                                    com.example.i18n.LocalAppLanguage.current
                                ),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Inputs Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Adjust Inputs", style = MaterialTheme.typography.titleMedium)
                        when (activeDef.id) {
                            "emi" -> {
                                CalcSlider("Loan Principal", InrFormatter.format(emiPrincipal), emiPrincipal, 50000.0..10000000.0) { emiPrincipal = it }
                                CalcSlider("Annual Interest Rate", "${InrFormatter.formatDecimal(emiRate)}%", emiRate, 4.0..24.0) { emiRate = it }
                                CalcSlider("Tenure (Years)", "${InrFormatter.formatDecimal(emiYears, 0)} yrs", emiYears, 1.0..30.0) { emiYears = it }
                            }
                            "compound" -> {
                                CalcSlider("Principal Investment", InrFormatter.format(ciPrincipal), ciPrincipal, 10000.0..2500000.0) { ciPrincipal = it }
                                CalcSlider("Expected Return", "${InrFormatter.formatDecimal(ciRate)}%", ciRate, 2.0..22.0) { ciRate = it }
                                CalcSlider("Duration", "${ciYears.toInt()} yrs", ciYears, 1.0..30.0) { ciYears = it }
                            }
                            "simple" -> {
                                CalcSlider("Principal", InrFormatter.format(siPrincipal), siPrincipal, 10000.0..2500000.0) { siPrincipal = it }
                                CalcSlider("Interest Rate", "${InrFormatter.formatDecimal(siRate)}%", siRate, 1.0..20.0) { siRate = it }
                                CalcSlider("Duration", "${siYears.toInt()} yrs", siYears, 1.0..25.0) { siYears = it }
                            }
                            "savings" -> {
                                CalcSlider("Target Goal", InrFormatter.format(goalAmount), goalAmount, 25000.0..10000000.0) { goalAmount = it }
                                CalcSlider("Time Horizon", "${goalYears.toInt()} yrs", goalYears, 1.0..30.0) { goalYears = it }
                                CalcSlider("Est. Annual Return", "${InrFormatter.formatDecimal(goalReturn)}%", goalReturn, 0.0..18.0) { goalReturn = it }
                            }
                            "fuel" -> {
                                CalcSlider("Daily Distance", "${fuelKm.toInt()} km", fuelKm, 5.0..200.0) { fuelKm = it }
                                CalcSlider("Mileage", "${InrFormatter.formatDecimal(fuelMileage)} km/L", fuelMileage, 8.0..85.0) { fuelMileage = it }
                                CalcSlider("Fuel Price / L", "₹${InrFormatter.formatDecimal(fuelPrice)}", fuelPrice, 65.0..140.0) { fuelPrice = it }
                            }
                            "ev" -> {
                                CalcSlider("Daily Distance", "${evKm.toInt()} km", evKm, 5.0..200.0) { evKm = it }
                                CalcSlider("Real Range / Charge", "${evRange.toInt()} km", evRange, 50.0..500.0) { evRange = it }
                                CalcSlider("Battery Capacity", "${InrFormatter.formatDecimal(evBattery)} kWh", evBattery, 1.5..80.0) { evBattery = it }
                                CalcSlider("Electricity Tariff", "₹${InrFormatter.formatDecimal(evRate)}/unit", evRate, 3.0..20.0) { evRate = it }
                            }
                            "solar" -> {
                                CalcSlider("Monthly Electricity Bill", InrFormatter.format(solarBill), solarBill, 1000.0..25000.0) { solarBill = it }
                                CalcSlider("Tariff per Unit", "₹${InrFormatter.formatDecimal(solarTariff)}/kWh", solarTariff, 4.0..15.0) { solarTariff = it }
                                CalcSlider("Peak Sun Hours / Day", "${InrFormatter.formatDecimal(solarSun)} hrs", solarSun, 3.5..6.5) { solarSun = it }
                            }
                            "electricity" -> {
                                CalcSlider("Monthly Units (kWh)", "${elecUnits.toInt()} units", elecUnits, 50.0..1500.0) { elecUnits = it }
                                CalcSlider("Fixed Meter Charge", InrFormatter.format(elecFixed), elecFixed, 0.0..800.0) { elecFixed = it }
                            }
                            "tco" -> {
                                CalcSlider("Purchase Price", InrFormatter.format(tcoPrice), tcoPrice, 10000.0..2500000.0) { tcoPrice = it }
                                CalcSlider("Annual Running Cost", InrFormatter.format(tcoRun), tcoRun, 0.0..200000.0) { tcoRun = it }
                                CalcSlider("Annual Maintenance", InrFormatter.format(tcoMaint), tcoMaint, 0.0..100000.0) { tcoMaint = it }
                                CalcSlider("Est. Resale Value", InrFormatter.format(tcoResale), tcoResale, 0.0..1200000.0) { tcoResale = it }
                                CalcSlider("Ownership Years", "${tcoYears.toInt()} yrs", tcoYears, 1.0..12.0) { tcoYears = it }
                            }
                            "inflation" -> {
                                CalcSlider("Current Monthly/Annual Cost", InrFormatter.format(infCost), infCost, 5000.0..1000000.0) { infCost = it }
                                CalcSlider("Expected Inflation / yr", "${InrFormatter.formatDecimal(infRate)}%", infRate, 2.0..15.0) { infRate = it }
                                CalcSlider("Years Ahead", "${infYears.toInt()} yrs", infYears, 1.0..35.0) { infYears = it }
                            }
                            "rent_vs_buy" -> {
                                CalcSlider("Property Price", InrFormatter.format(rvbPrice), rvbPrice, 1500000.0..25000000.0) { rvbPrice = it }
                                CalcSlider("Down Payment %", "${rvbDownPct.toInt()}%", rvbDownPct, 10.0..50.0) { rvbDownPct = it }
                                CalcSlider("Home Loan Rate", "${InrFormatter.formatDecimal(rvbLoanRate)}%", rvbLoanRate, 6.5..12.5) { rvbLoanRate = it }
                                CalcSlider("Monthly Rent", InrFormatter.format(rvbRent), rvbRent, 5000.0..150000.0) { rvbRent = it }
                                CalcSlider("Yearly Rent Hike", "${InrFormatter.formatDecimal(rvbRentEsc)}%", rvbRentEsc, 0.0..12.0) { rvbRentEsc = it }
                                CalcSlider("Comparison Horizon", "${rvbYears.toInt()} yrs", rvbYears, 5.0..25.0) { rvbYears = it }
                            }
                            "cash_vs_emi" -> {
                                CalcSlider("Item Price", InrFormatter.format(cvePrice), cvePrice, 10000.0..500000.0) { cvePrice = it }
                                CalcSlider("EMI Interest Rate (p.a.)", "${InrFormatter.formatDecimal(cveRate)}%", cveRate, 0.0..28.0) { cveRate = it }
                                CalcSlider("Tenure (Months)", "${cveMonths.toInt()} mo", cveMonths, 3.0..36.0) { cveMonths = it }
                                CalcSlider("Processing Fee", InrFormatter.format(cveFee), cveFee, 0.0..5000.0) { cveFee = it }
                                CalcSlider("Cash Savings Return", "${InrFormatter.formatDecimal(cveSaveReturn)}%", cveSaveReturn, 3.0..12.0) { cveSaveReturn = it }
                            }
                            "construction" -> {
                                CalcSlider("Built-up Area", "${conArea.toInt()} sq ft", conArea, 400.0..5000.0) { conArea = it }
                                CalcSlider("Rate per sq ft", "₹${conRate.toInt()}/sq ft", conRate, 1300.0..4000.0) { conRate = it }
                                CalcSlider("Contingency Buffer", "${conContPct.toInt()}%", conContPct, 0.0..20.0) { conContPct = it }
                            }
                            "trip" -> {
                                CalcSlider("Travelers", "${tripPeople.toInt()} people", tripPeople, 1.0..12.0) { tripPeople = it }
                                CalcSlider("Nights", "${tripNights.toInt()} nights", tripNights, 1.0..15.0) { tripNights = it }
                                CalcSlider("Transport / Person", InrFormatter.format(tripTransport), tripTransport, 500.0..35000.0) { tripTransport = it }
                                CalcSlider("Stay / Room / Night", InrFormatter.format(tripHotel), tripHotel, 800.0..15000.0) { tripHotel = it }
                                CalcSlider("Food / Person / Day", InrFormatter.format(tripFood), tripFood, 250.0..4000.0) { tripFood = it }
                            }
                            "margin" -> {
                                CalcSlider("One-time Setup Cost", InrFormatter.format(bizSetup), bizSetup, 25000.0..5000000.0) { bizSetup = it }
                                CalcSlider("Monthly Fixed Costs", InrFormatter.format(bizFixed), bizFixed, 5000.0..500000.0) { bizFixed = it }
                                CalcSlider("Monthly Revenue", InrFormatter.format(bizRevenue), bizRevenue, 10000.0..1500000.0) { bizRevenue = it }
                                CalcSlider("Variable Cost %", "${bizVarPct.toInt()}%", bizVarPct, 5.0..85.0) { bizVarPct = it }
                            }
                            "down_payment" -> {
                                CalcSlider("Vehicle / Asset Price", InrFormatter.format(dpPrice), dpPrice, 60000.0..10000000.0) { dpPrice = it }
                                CalcSlider("Down Payment %", "${dpPct.toInt()}%", dpPct, 5.0..75.0) { dpPct = it }
                                CalcSlider("Loan Rate (p.a.)", "${InrFormatter.formatDecimal(dpRate)}%", dpRate, 4.0..20.0) { dpRate = it }
                                CalcSlider("Tenure (Years)", "${dpYears.toInt()} yrs", dpYears, 1.0..10.0) { dpYears = it }
                            }
                            "solar_payback" -> {
                                CalcSlider("System Size (kW)", "${InrFormatter.formatDecimal(spKw, 1)} kW", spKw, 1.0..10.0) { spKw = it }
                                CalcSlider("Cost per kW (Gross)", InrFormatter.format(spCostPerKw), spCostPerKw, 35000.0..85000.0) { spCostPerKw = it }
                                CalcSlider("Current Monthly Bill", InrFormatter.format(spBill), spBill, 1000.0..25000.0) { spBill = it }
                                CalcSlider("Tariff per Unit", "₹${InrFormatter.formatDecimal(spTariff)}/u", spTariff, 4.0..15.0) { spTariff = it }
                            }
                            "running_cost" -> {
                                CalcSlider("Power Rating (Watts)", "${rcWatts.toInt()} W", rcWatts, 20.0..4000.0) { rcWatts = it }
                                CalcSlider("Hours Used / Day", "${InrFormatter.formatDecimal(rcHours, 1)} hrs", rcHours, 0.5..24.0) { rcHours = it }
                                CalcSlider("Active Days / Year", "${rcDays.toInt()} days", rcDays, 30.0..365.0) { rcDays = it }
                                CalcSlider("Electricity Tariff", "₹${InrFormatter.formatDecimal(rcTariff)}/u", rcTariff, 3.0..16.0) { rcTariff = it }
                            }
                            else -> {
                                CalcSlider("Monthly Income", InrFormatter.format(budgetIncome), budgetIncome, 10000.0..500000.0) { budgetIncome = it }
                                CalcSlider("Needs Allocation", "${budgetNeeds.toInt()}%", budgetNeeds, 20.0..75.0) { budgetNeeds = it }
                                CalcSlider("Wants Allocation", "${budgetWants.toInt()}%", budgetWants, 5.0..(95.0 - budgetNeeds).coerceAtLeast(10.0)) { budgetWants = it }
                            }
                        }
                    }
                }
            }

            // Visual Chart Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Visual Breakdown", style = MaterialTheme.typography.titleMedium)
                        if (activeDef.id == "budget") {
                            val savingsPct = (100.0 - budgetNeeds - budgetWants).coerceAtLeast(0.0)
                            DonutSplitChart(
                                segments = listOf(
                                    Triple("Needs (${budgetNeeds.toInt()}%)", budgetIncome * budgetNeeds / 100.0, MaterialTheme.colorScheme.primary),
                                    Triple("Wants (${budgetWants.toInt()}%)", budgetIncome * budgetWants / 100.0, MaterialTheme.colorScheme.tertiary),
                                    Triple("Savings (${savingsPct.toInt()}%)", budgetIncome * savingsPct / 100.0, MaterialTheme.colorScheme.secondary)
                                ),
                                centerLabel = "Income",
                                centerValue = InrFormatter.formatCompact(budgetIncome)
                            )
                        } else {
                            val isStacked = activeDef.id in listOf("emi", "compound", "simple", "savings", "tco", "inflation", "cash_vs_emi")
                            DualBarChart(
                                bars = result.bars,
                                primaryLegend = result.primaryLegend,
                                secondaryLegend = result.secondaryLegend,
                                stacked = isStacked
                            )
                        }
                    }
                }
            }

            // Cloud-synced Daily Expense Tracker inside Budget Planner
            if (activeDef.id == "budget") {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val spentTotal = expenses.sumOf { it.amountInr }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Daily Expense Tracker", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Total: ${InrFormatter.format(spentTotal)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = expenseTitle,
                                    onValueChange = { expenseTitle = it },
                                    label = { Text("Expense") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f).testTag("expense_title_input")
                                )
                                OutlinedTextField(
                                    value = expenseAmount,
                                    onValueChange = { expenseAmount = it },
                                    label = { Text("₹") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.8f).testTag("expense_amount_input")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ExpenseBucket.entries.forEach { b ->
                                        FilterChip(
                                            selected = expenseBucket == b,
                                            onClick = { expenseBucket = b },
                                            label = { Text(b.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val amt = expenseAmount.toDoubleOrNull() ?: 0.0
                                        if (expenseTitle.isNotBlank() && amt > 0) {
                                            onAddExpense(expenseTitle.trim(), expenseBucket, amt)
                                            expenseTitle = ""
                                            expenseAmount = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("add_expense_button")
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Log expense", modifier = Modifier.size(18.dp))
                                }
                            }
                            if (expenses.isEmpty()) {
                                Text(
                                    "Log daily expenses above to track against your monthly budget in the cloud.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                expenses.take(10).forEach { exp ->
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(exp.title, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                exp.bucket,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Text(
                                            InrFormatter.format(exp.amountInr),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { onDeleteExpense(exp.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete expense", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Expandable Calculation Steps
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showSteps = !showSteps }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.calculationSteps, style = MaterialTheme.typography.titleMedium)
                            Icon(
                                imageVector = if (showSteps) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Toggle steps"
                            )
                        }
                        AnimatedVisibility(visible = showSteps) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                result.steps.forEachIndexed { i, step ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "${i + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    if (showDealsSheet) {
        val calcBudgetMax = when (activeDef.id) {
            "trip" -> tripHotel.toLong()
            "tco" -> tcoPrice.toLong()
            "cash_vs_emi" -> cvePrice.toLong()
            "emi" -> emiPrincipal.toLong()
            "down_payment" -> dpPrice.toLong()
            "rent_vs_buy" -> rvbPrice.toLong()
            "solar_payback" -> (spKw * spCostPerKw).toLong()
            else -> null
        }
        com.example.ui.components.CalculatorDealsSheet(
            calculatorId = activeDef.id,
            headlineLabel = result.headlineLabel,
            headlineValue = result.headlineValue,
            contextSummary = dealContextSummary,
            budgetMinInr = 0L,
            budgetMaxInr = calcBudgetMax,
            nights = if (activeDef.id == "trip") tripNights.toInt() else null,
            travelers = if (activeDef.id == "trip") tripPeople.toInt() else null,
            onDismiss = { showDealsSheet = false }
        )
    }
}

@Composable
private fun CalcSlider(
    label: String,
    valueText: String,
    value: Double,
    range: ClosedFloatingPointRange<Double>,
    onValueChange: (Double) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.toFloat().coerceIn(range.start.toFloat(), range.endInclusive.toFloat()),
            onValueChange = { onValueChange(it.toDouble()) },
            valueRange = range.start.toFloat()..range.endInclusive.toFloat()
        )
    }
}

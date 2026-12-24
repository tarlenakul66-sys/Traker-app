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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CatalogCategories
import com.example.domain.CalculatorCatalog
import com.example.domain.CalculatorEngines
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.model.BudgetExpense
import com.example.model.ExpenseBucket
import com.example.ui.components.DonutSplitChart
import com.example.ui.components.DualBarChart
import com.example.ui.components.EditableValueChip
import com.example.ui.components.parseEditableNumber
import com.example.util.InrFormatter
import com.google.firebase.Timestamp
import java.util.Calendar
import kotlin.math.roundToInt

/** Returns true if [timestamp] falls in the same calendar year+month as [nowMillis] (null pending server timestamps count as current month). */
internal fun isInCurrentMonth(
    timestamp: Timestamp?,
    nowMillis: Long = System.currentTimeMillis()
): Boolean {
    if (timestamp == null) return true
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val expCal = Calendar.getInstance().apply { time = timestamp.toDate() }
    return nowCal.get(Calendar.YEAR) == expCal.get(Calendar.YEAR) &&
        nowCal.get(Calendar.MONTH) == expCal.get(Calendar.MONTH)
}

internal fun filterExpensesByPeriod(
    expenses: List<BudgetExpense>,
    thisMonthOnly: Boolean,
    nowMillis: Long = System.currentTimeMillis()
): List<BudgetExpense> =
    if (thisMonthOnly) expenses.filter { isInCurrentMonth(it.createdAt, nowMillis) } else expenses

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
    var showSteps by rememberSaveable { mutableStateOf(true) }

    // Interactive state for all 22 calculators (preserved across rotation via rememberSaveable)
    var emiPrincipal by rememberSaveable { mutableDoubleStateOf(1000000.0) }
    var emiRate by rememberSaveable { mutableDoubleStateOf(8.8) }
    var emiYears by rememberSaveable { mutableDoubleStateOf(5.0) }

    var ciPrincipal by rememberSaveable { mutableDoubleStateOf(100000.0) }
    var ciRate by rememberSaveable { mutableDoubleStateOf(12.0) }
    var ciYears by rememberSaveable { mutableDoubleStateOf(10.0) }

    var siPrincipal by rememberSaveable { mutableDoubleStateOf(100000.0) }
    var siRate by rememberSaveable { mutableDoubleStateOf(7.5) }
    var siYears by rememberSaveable { mutableDoubleStateOf(5.0) }

    var goalAmount by rememberSaveable { mutableDoubleStateOf(500000.0) }
    var goalYears by rememberSaveable { mutableDoubleStateOf(5.0) }
    var goalReturn by rememberSaveable { mutableDoubleStateOf(10.0) }

    var fuelKm by rememberSaveable { mutableDoubleStateOf(40.0) }
    var fuelMileage by rememberSaveable { mutableDoubleStateOf(45.0) }
    var fuelPrice by rememberSaveable { mutableDoubleStateOf(105.0) }

    var evKm by rememberSaveable { mutableDoubleStateOf(40.0) }
    var evRange by rememberSaveable { mutableDoubleStateOf(100.0) }
    var evBattery by rememberSaveable { mutableDoubleStateOf(3.0) }
    var evRate by rememberSaveable { mutableDoubleStateOf(8.0) }
    var evPetrolPrice by rememberSaveable { mutableDoubleStateOf(105.0) }

    var solarBill by rememberSaveable { mutableDoubleStateOf(4200.0) }
    var solarTariff by rememberSaveable { mutableDoubleStateOf(8.0) }
    var solarSun by rememberSaveable { mutableDoubleStateOf(5.2) }

    var elecUnits by rememberSaveable { mutableDoubleStateOf(350.0) }
    var elecFixed by rememberSaveable { mutableDoubleStateOf(180.0) }

    var tcoPrice by rememberSaveable { mutableDoubleStateOf(120000.0) }
    var tcoRun by rememberSaveable { mutableDoubleStateOf(18000.0) }
    var tcoMaint by rememberSaveable { mutableDoubleStateOf(4000.0) }
    var tcoResale by rememberSaveable { mutableDoubleStateOf(40000.0) }
    var tcoYears by rememberSaveable { mutableDoubleStateOf(5.0) }

    var budgetIncome by rememberSaveable(defaultBudgetInr) { mutableDoubleStateOf(defaultBudgetInr.coerceAtLeast(10000.0)) }
    var budgetNeeds by rememberSaveable { mutableDoubleStateOf(50.0) }
    var budgetWants by rememberSaveable { mutableDoubleStateOf(30.0) }

    // Daily Expense Tracker form state
    var expenseTitle by rememberSaveable { mutableStateOf("") }
    var expenseAmount by rememberSaveable { mutableStateOf("") }
    var expenseBucket by rememberSaveable { mutableStateOf(ExpenseBucket.NEEDS) }
    var expenseThisMonthOnly by rememberSaveable { mutableStateOf(true) }
    var expenseAttempted by rememberSaveable { mutableStateOf(false) }

    // Additional calculator states
    var infCost by rememberSaveable { mutableDoubleStateOf(50000.0) }
    var infRate by rememberSaveable { mutableDoubleStateOf(6.0) }
    var infYears by rememberSaveable { mutableDoubleStateOf(10.0) }

    var rvbPrice by rememberSaveable { mutableDoubleStateOf(6500000.0) }
    var rvbDownPct by rememberSaveable { mutableDoubleStateOf(20.0) }
    var rvbLoanRate by rememberSaveable { mutableDoubleStateOf(8.7) }
    var rvbLoanTenure by rememberSaveable { mutableDoubleStateOf(20.0) }
    var rvbRent by rememberSaveable { mutableDoubleStateOf(22000.0) }
    var rvbRentEsc by rememberSaveable { mutableDoubleStateOf(6.0) }
    var rvbYears by rememberSaveable { mutableDoubleStateOf(12.0) }

    var cvePrice by rememberSaveable { mutableDoubleStateOf(60000.0) }
    var cveRate by rememberSaveable { mutableDoubleStateOf(14.0) }
    var cveMonths by rememberSaveable { mutableDoubleStateOf(12.0) }
    var cveFee by rememberSaveable { mutableDoubleStateOf(499.0) }
    var cveSaveReturn by rememberSaveable { mutableDoubleStateOf(7.0) }

    var conArea by rememberSaveable { mutableDoubleStateOf(1200.0) }
    var conRate by rememberSaveable { mutableDoubleStateOf(2000.0) }
    var conContPct by rememberSaveable { mutableDoubleStateOf(10.0) }

    var tripPeople by rememberSaveable { mutableDoubleStateOf(4.0) }
    var tripNights by rememberSaveable { mutableDoubleStateOf(3.0) }
    var tripTransport by rememberSaveable { mutableDoubleStateOf(4500.0) }
    var tripHotel by rememberSaveable { mutableDoubleStateOf(3500.0) }
    var tripFood by rememberSaveable { mutableDoubleStateOf(900.0) }

    var bizSetup by rememberSaveable { mutableDoubleStateOf(400000.0) }
    var bizFixed by rememberSaveable { mutableDoubleStateOf(65000.0) }
    var bizRevenue by rememberSaveable { mutableDoubleStateOf(180000.0) }
    var bizVarPct by rememberSaveable { mutableDoubleStateOf(45.0) }

    var dpPrice by rememberSaveable { mutableDoubleStateOf(1000000.0) }
    var dpPct by rememberSaveable { mutableDoubleStateOf(20.0) }
    var dpRate by rememberSaveable { mutableDoubleStateOf(8.8) }
    var dpYears by rememberSaveable { mutableDoubleStateOf(5.0) }

    var spKw by rememberSaveable { mutableDoubleStateOf(3.0) }
    var spCostPerKw by rememberSaveable { mutableDoubleStateOf(55000.0) }
    var spBill by rememberSaveable { mutableDoubleStateOf(4200.0) }
    var spTariff by rememberSaveable { mutableDoubleStateOf(8.0) }

    var rcWatts by rememberSaveable { mutableDoubleStateOf(1500.0) }
    var rcHours by rememberSaveable { mutableDoubleStateOf(6.0) }
    var rcDays by rememberSaveable { mutableDoubleStateOf(240.0) }
    val language = LocalAppLanguage.current
    var rcTariff by rememberSaveable { mutableDoubleStateOf(8.0) }
    var eduTuition by rememberSaveable { mutableDoubleStateOf(120000.0) }
    var eduLiving by rememberSaveable { mutableDoubleStateOf(8000.0) }
    var eduSupplies by rememberSaveable { mutableDoubleStateOf(20000.0) }
    var eduYears by rememberSaveable { mutableDoubleStateOf(3.0) }

    var feeOptA by rememberSaveable { mutableDoubleStateOf(250000.0) }
    var feeOptB by rememberSaveable { mutableDoubleStateOf(450000.0) }
    var feeExtras by rememberSaveable { mutableDoubleStateOf(15000.0) }
    var feeYears by rememberSaveable { mutableDoubleStateOf(2.0) }

    var scholFee by rememberSaveable { mutableDoubleStateOf(300000.0) }
    var scholPct by rememberSaveable { mutableDoubleStateOf(25.0) }
    var scholGrant by rememberSaveable { mutableDoubleStateOf(25000.0) }
    var scholYears by rememberSaveable { mutableDoubleStateOf(3.0) }
    var showDealsSheet by rememberSaveable { mutableStateOf(false) }

    val activeDef = remember(selectedCalculatorId) {
        CalculatorCatalog.all.firstOrNull { it.id == selectedCalculatorId } ?: CalculatorCatalog.all.first()
    }
    var categoryFilter by rememberSaveable(activeDef.id) { mutableStateOf(activeDef.categoryId) }
    val visibleCalculators = remember(categoryFilter) {
        if (categoryFilter == "all") {
            CalculatorCatalog.all
        } else {
            val ids = com.example.data.category.CategoryPagesCatalog.byId(categoryFilter).calculatorIds
            ids.mapNotNull { id -> CalculatorCatalog.all.firstOrNull { it.id == id } }
                .ifEmpty { CalculatorCatalog.all.filter { it.categoryId == categoryFilter } }
        }
    }

    val result = remember(
        activeDef.id,
        emiPrincipal, emiRate, emiYears,
        ciPrincipal, ciRate, ciYears,
        siPrincipal, siRate, siYears,
        goalAmount, goalYears, goalReturn,
        fuelKm, fuelMileage, fuelPrice,
        evKm, evRange, evBattery, evRate, evPetrolPrice,
        solarBill, solarTariff, solarSun,
        elecUnits, elecFixed,
        tcoPrice, tcoRun, tcoMaint, tcoResale, tcoYears,
        budgetIncome, budgetNeeds, budgetWants,
        infCost, infRate, infYears,
        rvbPrice, rvbDownPct, rvbLoanRate, rvbLoanTenure, rvbRent, rvbRentEsc, rvbYears,
        cvePrice, cveRate, cveMonths, cveFee, cveSaveReturn,
        conArea, conRate, conContPct,
        tripPeople, tripNights, tripTransport, tripHotel, tripFood,
        bizSetup, bizFixed, bizRevenue, bizVarPct,
        dpPrice, dpPct, dpRate, dpYears,
        spKw, spCostPerKw, spBill, spTariff,
        rcWatts, rcHours, rcDays, rcTariff,
        eduTuition, eduLiving, eduSupplies, eduYears,
        feeOptA, feeOptB, feeExtras, feeYears,
        scholFee, scholPct, scholGrant, scholYears
    ) {
        when (activeDef.id) {
            "emi" -> CalculatorEngines.calculateEmi(emiPrincipal, emiRate, emiYears)
            "compound" -> CalculatorEngines.calculateCompoundInterest(ciPrincipal, ciRate, ciYears)
            "simple" -> CalculatorEngines.calculateSimpleInterest(siPrincipal, siRate, siYears)
            "savings" -> CalculatorEngines.calculateMonthlySavingsGoal(goalAmount, goalYears, goalReturn)
            "fuel" -> CalculatorEngines.calculateFuelCost(fuelKm, fuelMileage, fuelPrice)
            "ev" -> CalculatorEngines.calculateEvCharging(evKm, evRange, evBattery, evRate, evPetrolPrice)
            "solar" -> CalculatorEngines.calculateSolarKw(solarBill, solarTariff, solarSun)
            "electricity" -> CalculatorEngines.calculateElectricityBill(elecUnits, elecFixed)
            "tco" -> CalculatorEngines.calculateTco(tcoPrice, tcoRun, tcoMaint, tcoResale, tcoYears)
            "inflation" -> CalculatorEngines.calculateInflation(infCost, infRate, infYears)
            "rent_vs_buy" -> CalculatorEngines.calculateRentVsBuy(rvbPrice, rvbDownPct, rvbLoanRate, rvbRent, rvbRentEsc, rvbYears, rvbLoanTenure)
            "cash_vs_emi" -> CalculatorEngines.calculateCashVsEmi(cvePrice, cveRate, cveMonths, cveFee, cveSaveReturn)
            "construction" -> CalculatorEngines.calculateConstructionCost(conArea, conRate, conContPct)
            "trip" -> CalculatorEngines.calculateTripBudget(tripPeople, tripNights, tripTransport, tripHotel, tripFood)
            "margin" -> CalculatorEngines.calculateStartupMargin(bizSetup, bizFixed, bizRevenue, bizVarPct)
            "down_payment" -> CalculatorEngines.calculateDownPayment(dpPrice, dpPct, dpRate, dpYears)
            "solar_payback" -> CalculatorEngines.calculateSolarPayback(spKw, spCostPerKw, spBill, spTariff)
            "running_cost" -> CalculatorEngines.calculateApplianceRunningCost(rcWatts, rcHours, rcDays, rcTariff)
            "study_budget" -> CalculatorEngines.calculateStudyBudget(eduTuition, eduLiving, eduSupplies, eduYears)
            "course_fee_compare" -> CalculatorEngines.calculateCourseFeeComparison(feeOptA, feeOptB, feeExtras, feeYears)
            "scholarship_calc" -> CalculatorEngines.calculateScholarship(scholFee, scholPct, scholGrant, scholYears)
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
        rcWatts, rcHours, rcTariff,
        eduTuition, eduLiving, eduYears,
        feeOptA, feeOptB, feeYears,
        scholFee, scholPct, scholGrant
    ) {
        when (activeDef.id) {
            "trip" -> "${tripPeople.toInt()} travelers • ${tripNights.toInt()} nights • Est. ${InrFormatter.format(tripHotel)}/night room"
            "solar" -> "Monthly bill ${InrFormatter.format(solarBill)} • Tariff ₹${InrFormatter.formatDecimal(solarTariff)}/unit"
            "solar_payback" -> "${InrFormatter.formatDecimal(spKw, 1)} kW • ${InrFormatter.format(spCostPerKw)}/kW • ₹${InrFormatter.formatDecimal(spTariff)}/unit"
            "emi" -> "Loan ${InrFormatter.format(emiPrincipal)} • ${InrFormatter.formatDecimal(emiRate)}% • ${CalculatorEngines.formatTenureYearsAndMonths((emiYears * 12).roundToInt())}"
            "down_payment" -> "Vehicle ${InrFormatter.format(dpPrice)} • ${InrFormatter.formatDecimal(dpPct, 1)}% down • ${CalculatorEngines.formatTenureYearsAndMonths((dpYears * 12).roundToInt())}"
            "cash_vs_emi" -> "Item ${InrFormatter.format(cvePrice)} • ${InrFormatter.formatDecimal(cveRate)}% • ${cveMonths.roundToInt()} mo"
            "rent_vs_buy" -> "Home ${InrFormatter.format(rvbPrice)} • Rent ${InrFormatter.format(rvbRent)}/mo • Loan ${rvbLoanTenure.roundToInt()}y • Horizon ${rvbYears.roundToInt()}y"
            "construction" -> "${conArea.roundToInt()} sq ft • ${InrFormatter.format(conRate)}/sq ft"
            "fuel" -> "${fuelKm.roundToInt()} km/day • ${InrFormatter.formatDecimal(fuelMileage)} km/L • ₹${InrFormatter.formatDecimal(fuelPrice)}/L"
            "ev" -> "${evKm.roundToInt()} km/day • ${evRange.roundToInt()} km range • Petrol ₹${InrFormatter.formatDecimal(evPetrolPrice)}/L"
            "running_cost" -> "${rcWatts.roundToInt()}W • ${InrFormatter.formatDecimal(rcHours, 1)} hrs/day • ₹${InrFormatter.formatDecimal(rcTariff)}/unit"
            "electricity" -> "${elecUnits.roundToInt()} units/mo • Fixed ${InrFormatter.format(elecFixed)}"
            "tco" -> "Purchase ${InrFormatter.format(tcoPrice)} • ${tcoYears.roundToInt()} yrs ownership"
            "margin" -> "Setup ${InrFormatter.format(bizSetup)} • Revenue ${InrFormatter.format(bizRevenue)}/mo"
            "compound" -> "Principal ${InrFormatter.format(ciPrincipal)} • ${InrFormatter.formatDecimal(ciRate)}% • ${ciYears.roundToInt()} yrs"
            "simple" -> "Principal ${InrFormatter.format(siPrincipal)} • ${InrFormatter.formatDecimal(siRate)}% • ${siYears.roundToInt()} yrs"
            "savings" -> "Goal ${InrFormatter.format(goalAmount)} • ${goalYears.roundToInt()} yrs • ${InrFormatter.formatDecimal(goalReturn)}%"
            "inflation" -> "Today ${InrFormatter.format(infCost)} • ${InrFormatter.formatDecimal(infRate)}% • ${infYears.roundToInt()} yrs"
            "study_budget" -> "Tuition ${InrFormatter.format(eduTuition)}/yr • Hostel ${InrFormatter.format(eduLiving)}/mo • ${eduYears.roundToInt()} yrs"
            "course_fee_compare" -> "Option A ${InrFormatter.format(feeOptA)} vs Option B ${InrFormatter.format(feeOptB)} • ${feeYears.roundToInt()} yrs"
            "scholarship_calc" -> "Course fee ${InrFormatter.format(scholFee)} • ${InrFormatter.formatDecimal(scholPct)}% aid + ${InrFormatter.format(scholGrant)} grant"
            else -> "Income ${InrFormatter.format(budgetIncome)}/mo • Needs ${InrFormatter.formatDecimal(budgetNeeds, 1)}% / Wants ${InrFormatter.formatDecimal(budgetWants, 1)}%"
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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (categoryFilter == "all") "Calculators (${CalculatorCatalog.all.size})"
                        else "${CatalogCategories.byId(categoryFilter).titleFor(language)} Tools (${visibleCalculators.size})",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = strings.calculatorDescs[activeDef.id] ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Category Filter Chips (shows only tools relevant to the selected category)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CatalogCategories.all, key = { it.id }) { cat ->
                        val selected = categoryFilter == cat.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                categoryFilter = cat.id
                                val firstId = com.example.data.category.CategoryPagesCatalog.byId(cat.id).calculatorIds.firstOrNull()
                                if (firstId != null) onSelectCalculator(firstId)
                            },
                            label = { Text(cat.titleFor(language)) },
                            modifier = Modifier.testTag("calc_cat_${cat.id}")
                        )
                    }
                    item {
                        FilterChip(
                            selected = categoryFilter == "all",
                            onClick = { categoryFilter = "all" },
                            label = { Text("All (${CalculatorCatalog.all.size})") },
                            modifier = Modifier.testTag("calc_cat_all")
                        )
                    }
                }
            }

            // Calculator Selector Strip (filtered to the active category!)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleCalculators, key = { it.id }) { def ->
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
                                Text(strings.saveLabel)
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
                                CalcSlider("Tenure (Years)", CalculatorEngines.formatTenureYearsAndMonths((emiYears * 12).roundToInt()), emiYears, 1.0..30.0) { emiYears = it }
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
                                CalcSlider("Comparison Petrol Price / L", "₹${InrFormatter.formatDecimal(evPetrolPrice)}", evPetrolPrice, 65.0..140.0) { evPetrolPrice = it }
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
                                CalcSlider("Down Payment %", "${InrFormatter.formatDecimal(rvbDownPct, 1)}%", rvbDownPct, 10.0..50.0) { rvbDownPct = it }
                                CalcSlider("Home Loan Rate", "${InrFormatter.formatDecimal(rvbLoanRate)}%", rvbLoanRate, 6.5..12.5) { rvbLoanRate = it }
                                CalcSlider("Loan Tenure", "${rvbLoanTenure.roundToInt()} yrs", rvbLoanTenure, 5.0..30.0) { rvbLoanTenure = it }
                                CalcSlider("Monthly Rent", InrFormatter.format(rvbRent), rvbRent, 5000.0..150000.0) { rvbRent = it }
                                CalcSlider("Yearly Rent Hike", "${InrFormatter.formatDecimal(rvbRentEsc)}%", rvbRentEsc, 0.0..12.0) { rvbRentEsc = it }
                                CalcSlider("Comparison Horizon", "${rvbYears.roundToInt()} yrs", rvbYears, 5.0..30.0) { rvbYears = it }
                            }
                            "cash_vs_emi" -> {
                                CalcSlider("Item Price", InrFormatter.format(cvePrice), cvePrice, 10000.0..500000.0) { cvePrice = it }
                                CalcSlider("EMI Interest Rate (p.a.)", "${InrFormatter.formatDecimal(cveRate)}%", cveRate, 0.0..28.0) { cveRate = it }
                                CalcSlider("Tenure (Months)", "${cveMonths.roundToInt()} mo", cveMonths, 3.0..36.0) { cveMonths = it }
                                CalcSlider("Processing Fee", InrFormatter.format(cveFee), cveFee, 0.0..5000.0) { cveFee = it }
                                CalcSlider("Cash Savings Return", "${InrFormatter.formatDecimal(cveSaveReturn)}%", cveSaveReturn, 3.0..12.0) { cveSaveReturn = it }
                            }
                            "construction" -> {
                                CalcSlider("Built-up Area", "${conArea.roundToInt()} sq ft", conArea, 400.0..5000.0) { conArea = it }
                                CalcSlider("Rate per sq ft", "₹${conRate.roundToInt()}/sq ft", conRate, 1300.0..4000.0) { conRate = it }
                                CalcSlider("Contingency Buffer", "${InrFormatter.formatDecimal(conContPct, 1)}%", conContPct, 0.0..20.0) { conContPct = it }
                            }
                            "trip" -> {
                                CalcSlider("Travelers", "${tripPeople.roundToInt()} people", tripPeople, 1.0..12.0) { tripPeople = it }
                                CalcSlider("Nights", "${tripNights.roundToInt()} nights", tripNights, 1.0..15.0) { tripNights = it }
                                CalcSlider("Transport / Person", InrFormatter.format(tripTransport), tripTransport, 500.0..35000.0) { tripTransport = it }
                                CalcSlider("Stay / Room / Night", InrFormatter.format(tripHotel), tripHotel, 800.0..15000.0) { tripHotel = it }
                                CalcSlider("Food / Person / Day", InrFormatter.format(tripFood), tripFood, 250.0..4000.0) { tripFood = it }
                            }
                            "margin" -> {
                                CalcSlider("One-time Setup Cost", InrFormatter.format(bizSetup), bizSetup, 25000.0..5000000.0) { bizSetup = it }
                                CalcSlider("Monthly Fixed Costs", InrFormatter.format(bizFixed), bizFixed, 5000.0..500000.0) { bizFixed = it }
                                CalcSlider("Monthly Revenue", InrFormatter.format(bizRevenue), bizRevenue, 10000.0..1500000.0) { bizRevenue = it }
                                CalcSlider("Variable Cost %", "${InrFormatter.formatDecimal(bizVarPct, 1)}%", bizVarPct, 5.0..85.0) { bizVarPct = it }
                            }
                            "down_payment" -> {
                                CalcSlider("Vehicle / Asset Price", InrFormatter.format(dpPrice), dpPrice, 60000.0..10000000.0) { dpPrice = it }
                                CalcSlider("Down Payment %", "${InrFormatter.formatDecimal(dpPct, 1)}%", dpPct, 5.0..75.0) { dpPct = it }
                                CalcSlider("Loan Rate (p.a.)", "${InrFormatter.formatDecimal(dpRate)}%", dpRate, 4.0..20.0) { dpRate = it }
                                CalcSlider("Tenure (Years)", CalculatorEngines.formatTenureYearsAndMonths((dpYears * 12).roundToInt()), dpYears, 1.0..10.0) { dpYears = it }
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
                            "study_budget" -> {
                                CalcSlider("Annual Tuition Fee", InrFormatter.format(eduTuition), eduTuition, 0.0..1500000.0) { eduTuition = it }
                                CalcSlider("Hostel / Living / Month", InrFormatter.format(eduLiving), eduLiving, 0.0..50000.0) { eduLiving = it }
                                CalcSlider("Books, Laptop & Exams / Year", InrFormatter.format(eduSupplies), eduSupplies, 0.0..150000.0) { eduSupplies = it }
                                CalcSlider("Course Duration", "${eduYears.toInt()} yrs", eduYears, 1.0..6.0) { eduYears = it }
                            }
                            "course_fee_compare" -> {
                                CalcSlider("Option A Total Fee", InrFormatter.format(feeOptA), feeOptA, 5000.0..3000000.0) { feeOptA = it }
                                CalcSlider("Option B Total Fee", InrFormatter.format(feeOptB), feeOptB, 5000.0..3000000.0) { feeOptB = it }
                                CalcSlider("Shared Extras / Year", InrFormatter.format(feeExtras), feeExtras, 0.0..200000.0) { feeExtras = it }
                                CalcSlider("Course Duration", "${feeYears.toInt()} yrs", feeYears, 1.0..6.0) { feeYears = it }
                            }
                            "scholarship_calc" -> {
                                CalcSlider("Total Course Fee", InrFormatter.format(scholFee), scholFee, 5000.0..3000000.0) { scholFee = it }
                                CalcSlider("Scholarship Coverage %", "${InrFormatter.formatDecimal(scholPct)}%", scholPct, 0.0..100.0) { scholPct = it }
                                CalcSlider("Fixed Grant / Stipend", InrFormatter.format(scholGrant), scholGrant, 0.0..500000.0) { scholGrant = it }
                                CalcSlider("Course Duration", "${scholYears.toInt()} yrs", scholYears, 1.0..6.0) { scholYears = it }
                            }
                            else -> {
                                CalcSlider("Monthly Income", InrFormatter.format(budgetIncome), budgetIncome, 10000.0..500000.0) { budgetIncome = it }
                                CalcSlider("Needs Allocation", "${InrFormatter.formatDecimal(budgetNeeds, 1)}%", budgetNeeds, 20.0..75.0) { budgetNeeds = it }
                                CalcSlider("Wants Allocation", "${InrFormatter.formatDecimal(budgetWants, 1)}%", budgetWants, 5.0..(95.0 - budgetNeeds).coerceAtLeast(10.0)) { budgetWants = it }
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
                                    Triple("Needs (${InrFormatter.formatDecimal(budgetNeeds, 1)}%)", budgetIncome * budgetNeeds / 100.0, MaterialTheme.colorScheme.primary),
                                    Triple("Wants (${InrFormatter.formatDecimal(budgetWants, 1)}%)", budgetIncome * budgetWants / 100.0, MaterialTheme.colorScheme.tertiary),
                                    Triple("Savings (${InrFormatter.formatDecimal(savingsPct, 1)}%)", budgetIncome * savingsPct / 100.0, MaterialTheme.colorScheme.secondary)
                                ),
                                centerLabel = "Income",
                                centerValue = InrFormatter.formatCompact(budgetIncome)
                            )
                        } else {
                            val isStacked = activeDef.id in listOf("emi", "compound", "simple", "savings", "tco", "inflation", "cash_vs_emi", "study_budget", "course_fee_compare", "scholarship_calc")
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
                            val filteredExpenses = remember(expenses, expenseThisMonthOnly) {
                                filterExpensesByPeriod(expenses, expenseThisMonthOnly)
                            }
                            val spentTotal = remember(filteredExpenses) {
                                filteredExpenses.sumOf { it.amountInr }
                            }
                            val parsedExpenseAmt = parseEditableNumber(expenseAmount)
                            val titleInvalid = expenseAttempted && expenseTitle.trim().isEmpty()
                            val amountInvalid = expenseAttempted && (parsedExpenseAmt == null || parsedExpenseAmt <= 0.0)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.expenseTrackerTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${strings.expenseTotalPrefix}: ${InrFormatter.format(spentTotal)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = expenseThisMonthOnly,
                                    onClick = { expenseThisMonthOnly = true },
                                    label = { Text(strings.expenseThisMonth) },
                                    modifier = Modifier.testTag("expense_filter_month")
                                )
                                FilterChip(
                                    selected = !expenseThisMonthOnly,
                                    onClick = { expenseThisMonthOnly = false },
                                    label = { Text("${strings.expenseAllHistory} (${expenses.size})") },
                                    modifier = Modifier.testTag("expense_filter_all")
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = expenseTitle,
                                    onValueChange = {
                                        expenseTitle = it
                                        expenseAttempted = false
                                    },
                                    label = { Text(strings.expenseTitleLabel) },
                                    isError = titleInvalid,
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f).testTag("expense_title_input")
                                )
                                OutlinedTextField(
                                    value = expenseAmount,
                                    onValueChange = {
                                        expenseAmount = it
                                        expenseAttempted = false
                                    },
                                    label = { Text(strings.expenseAmountLabel) },
                                    isError = amountInvalid,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.9f).testTag("expense_amount_input")
                                )
                            }
                            if (titleInvalid) {
                                Text(
                                    text = strings.expenseTitleError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            if (amountInvalid) {
                                Text(
                                    text = strings.expenseAmountError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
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
                                        expenseAttempted = true
                                        val amt = parseEditableNumber(expenseAmount) ?: 0.0
                                        if (expenseTitle.isNotBlank() && amt > 0.0) {
                                            onAddExpense(expenseTitle.trim(), expenseBucket, amt)
                                            expenseTitle = ""
                                            expenseAmount = ""
                                            expenseAttempted = false
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("add_expense_button")
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = strings.addLabel, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (filteredExpenses.isEmpty()) {
                                Text(
                                    strings.expenseEmptyHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                filteredExpenses.forEach { exp ->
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
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteLabel, modifier = Modifier.size(18.dp))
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
            "study_budget" -> ((eduTuition + eduLiving * 12.0 + eduSupplies) * eduYears).toLong()
            "course_fee_compare" -> (minOf(feeOptA, feeOptB) + feeExtras * feeYears).toLong()
            "scholarship_calc" -> scholFee.toLong()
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            EditableValueChip(
                label = label,
                valueText = valueText,
                value = value,
                range = range,
                textStyle = MaterialTheme.typography.titleSmall,
                onConfirmValue = onValueChange
            )
        }
        Slider(
            value = value.toFloat().coerceIn(range.start.toFloat(), range.endInclusive.toFloat()),
            onValueChange = { onValueChange(it.toDouble()) },
            valueRange = range.start.toFloat()..range.endInclusive.toFloat()
        )
    }
}

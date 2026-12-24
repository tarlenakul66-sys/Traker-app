package com.example.ui.screens.finance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.finance.FxRatesSnapshot
import com.example.domain.CalculatorEngines
import com.example.domain.CalculatorResult
import com.example.domain.finance.BankingAdvancedEngines
import com.example.domain.finance.InvestmentEngines
import com.example.domain.finance.MarketRetailConverterEngines
import com.example.i18n.LocalFinanceStrings
import com.example.ui.components.parseEditableNumber
import com.example.ui.theme.Finance3DCard
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceCardBorder
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinanceNegativeText
import com.example.ui.theme.FinancePillBadge
import com.example.ui.theme.FinancePositiveText
import com.example.util.CurrencyFormatter
import com.example.util.InrFormatter
import com.example.util.LocalActiveCurrency
import com.example.viewmodel.FinanceSectionState

private data class ToolFieldSpec(val key: String, val label: String, val defaultVal: String)

private fun toolFieldsFor(toolId: String): List<ToolFieldSpec> = when (toolId) {
    "dividend_calc" -> listOf(ToolFieldSpec("a", "Shares Owned", "100"), ToolFieldSpec("b", "Price per Share", "1200"), ToolFieldSpec("c", "Annual Dividend / Share", "28"))
    "xirr_calc" -> listOf(ToolFieldSpec("a", "Monthly SIP Amount", "10000"), ToolFieldSpec("b", "Months Invested", "36"), ToolFieldSpec("c", "Current Portfolio Value", "460000"))
    "capital_gains_calc" -> listOf(ToolFieldSpec("a", "Buy Value", "200000"), ToolFieldSpec("b", "Sell Value", "380000"), ToolFieldSpec("c", "Holding Months", "18"), ToolFieldSpec("d", "Tax Rate %", "12.5"))
    "credit_card_emi" -> listOf(ToolFieldSpec("a", "Purchase Amount", "60000"), ToolFieldSpec("b", "Annual Interest %", "15"), ToolFieldSpec("c", "Tenure Months", "12"), ToolFieldSpec("d", "Processing Fee %", "1.5"))
    "loan_eligibility" -> listOf(ToolFieldSpec("a", "Net Monthly Income", "80000"), ToolFieldSpec("b", "Existing EMIs", "10000"), ToolFieldSpec("c", "FOIR % (40–50 typical)", "45"), ToolFieldSpec("d", "Loan Rate %", "8.75"))
    "loan_prepayment" -> listOf(ToolFieldSpec("a", "Balance Principal", "2500000"), ToolFieldSpec("b", "Interest Rate %", "8.75"), ToolFieldSpec("c", "Remaining Years", "15"), ToolFieldSpec("d", "Extra Monthly Payment", "5000"))
    "balance_transfer" -> listOf(ToolFieldSpec("a", "Outstanding Loan", "2000000"), ToolFieldSpec("b", "Old Rate %", "9.6"), ToolFieldSpec("c", "New Rate %", "8.5"), ToolFieldSpec("d", "Transfer Fee", "15000"))
    "debt_payoff" -> listOf(ToolFieldSpec("a", "Debt 1 Balance", "80000"), ToolFieldSpec("b", "Debt 1 Rate %", "36"), ToolFieldSpec("c", "Debt 2 Balance", "200000"), ToolFieldSpec("d", "Monthly Payoff Budget", "18000"))
    "overdraft_interest" -> listOf(ToolFieldSpec("a", "Amount Used", "50000"), ToolFieldSpec("b", "Annual OD Rate %", "13.5"), ToolFieldSpec("c", "Days Used", "22"))
    "emergency_fund" -> listOf(ToolFieldSpec("a", "Monthly Essentials", "35000"), ToolFieldSpec("b", "Months Cover", "6"), ToolFieldSpec("c", "Current Buffer", "80000"), ToolFieldSpec("d", "Monthly Saving", "10000"))
    "compound_compare" -> listOf(ToolFieldSpec("a", "Principal", "100000"), ToolFieldSpec("b", "Rate A (%)", "7"), ToolFieldSpec("c", "Rate B (%)", "12"), ToolFieldSpec("d", "Years", "15"))
    "purchasing_power" -> listOf(ToolFieldSpec("a", "Today's Amount", "100000"), ToolFieldSpec("b", "Inflation % p.a.", "6"), ToolFieldSpec("c", "Years", "15"))
    "real_return" -> listOf(ToolFieldSpec("a", "Nominal Return %", "7.5"), ToolFieldSpec("b", "Inflation %", "5.2"))
    "tax_saving" -> listOf(ToolFieldSpec("a", "Annual Income", "1200000"), ToolFieldSpec("b", "80C Deduction", "150000"), ToolFieldSpec("c", "80D Health Ins.", "25000"), ToolFieldSpec("d", "NPS 80CCD(1B)", "50000"))
    "passive_income" -> listOf(ToolFieldSpec("a", "Target Monthly Income", "50000"), ToolFieldSpec("b", "Withdrawal / Yield %", "4.0"))
    "wealth_simulator" -> listOf(ToolFieldSpec("a", "Starting Savings", "200000"), ToolFieldSpec("b", "Monthly Contribution", "15000"), ToolFieldSpec("c", "Years", "15"), ToolFieldSpec("d", "Expected Return %", "11"))
    "stock_cagr" -> listOf(ToolFieldSpec("a", "Initial Value", "100000"), ToolFieldSpec("b", "Final Value", "210000"), ToolFieldSpec("c", "Years", "5"))
    "stock_avg" -> listOf(ToolFieldSpec("a", "1st Buy Qty", "10"), ToolFieldSpec("b", "1st Buy Price", "500"), ToolFieldSpec("c", "2nd Buy Qty", "15"), ToolFieldSpec("d", "2nd Buy Price", "400"))
    "stock_pe" -> listOf(ToolFieldSpec("a", "Share Price", "1500"), ToolFieldSpec("b", "EPS (Annual)", "65"))
    "stock_breakeven" -> listOf(ToolFieldSpec("a", "Buy Price", "500"), ToolFieldSpec("b", "Quantity", "50"), ToolFieldSpec("c", "Total Fee % / side", "0.15"))
    "mf_sip" -> listOf(ToolFieldSpec("a", "Monthly SIP", "10000"), ToolFieldSpec("b", "Est. Return % p.a.", "12"), ToolFieldSpec("c", "Years", "15"))
    "mf_stepup_sip" -> listOf(ToolFieldSpec("a", "Starting Monthly SIP", "10000"), ToolFieldSpec("b", "Est. Return % p.a.", "12"), ToolFieldSpec("c", "Years", "15"), ToolFieldSpec("d", "Annual Step-Up %", "10"))
    "mf_lumpsum" -> listOf(ToolFieldSpec("a", "Lumpsum Amount", "250000"), ToolFieldSpec("b", "Est. Return % p.a.", "12"), ToolFieldSpec("c", "Years", "10"))
    "mf_swp" -> listOf(ToolFieldSpec("a", "Initial Corpus", "5000000"), ToolFieldSpec("b", "Monthly Withdrawal", "35000"), ToolFieldSpec("c", "Est. Return % p.a.", "8"), ToolFieldSpec("d", "Years", "20"))
    "mf_expense_ratio" -> listOf(ToolFieldSpec("a", "Monthly SIP", "10000"), ToolFieldSpec("b", "Years", "20"), ToolFieldSpec("c", "Gross Return %", "12"), ToolFieldSpec("d", "Regular Plan Fee %", "1.6"))
    "bank_emi" -> listOf(ToolFieldSpec("a", "Loan Principal", "1000000"), ToolFieldSpec("b", "Interest Rate %", "9.0"), ToolFieldSpec("c", "Tenure Years", "10"))
    "bank_fd" -> listOf(ToolFieldSpec("a", "Deposit Amount", "100000"), ToolFieldSpec("b", "FD Rate % p.a.", "6.75"), ToolFieldSpec("c", "Years", "5"))
    "bank_rd" -> listOf(ToolFieldSpec("a", "Monthly Deposit", "5000"), ToolFieldSpec("b", "RD Rate % p.a.", "6.5"), ToolFieldSpec("c", "Years", "5"))
    "bank_ppf" -> listOf(ToolFieldSpec("a", "Yearly Deposit", "100000"), ToolFieldSpec("b", "Rate % (Ref. 7.1)", "7.1"), ToolFieldSpec("c", "Years (min 15)", "15"))
    "bank_simple" -> listOf(ToolFieldSpec("a", "Principal", "100000"), ToolFieldSpec("b", "Rate % p.a.", "8"), ToolFieldSpec("c", "Years", "5"))
    "bank_compound" -> listOf(ToolFieldSpec("a", "Principal", "100000"), ToolFieldSpec("b", "Rate % p.a.", "10"), ToolFieldSpec("c", "Years", "10"))
    "gen_percent" -> listOf(ToolFieldSpec("a", "Base Value", "2500"), ToolFieldSpec("b", "Percentage %", "18"))
    "gen_ratio" -> listOf(ToolFieldSpec("a", "Total Amount", "10000"), ToolFieldSpec("b", "Share A Part", "3"), ToolFieldSpec("c", "Share B Part", "2"))
    "pers_budget" -> listOf(ToolFieldSpec("a", "Monthly Take-Home Income", "60000"))
    "pers_savings" -> listOf(ToolFieldSpec("a", "Target Goal Amount", "500000"), ToolFieldSpec("b", "Years", "5"), ToolFieldSpec("c", "Expected Return %", "8"))
    "pers_inflation" -> listOf(ToolFieldSpec("a", "Current Cost", "50000"), ToolFieldSpec("b", "Inflation % p.a.", "6"), ToolFieldSpec("c", "Years", "10"))
    "ret_corpus" -> listOf(ToolFieldSpec("a", "Current Age", "30"), ToolFieldSpec("b", "Retire Age", "60"), ToolFieldSpec("c", "Monthly Expense Today", "40000"), ToolFieldSpec("d", "Inflation % p.a.", "6"))
    "retail_gst" -> listOf(ToolFieldSpec("a", "Amount", "10000"), ToolFieldSpec("b", "GST Rate %", "18"))
    "retail_discount" -> listOf(ToolFieldSpec("a", "Original Price", "5000"), ToolFieldSpec("b", "Discount %", "25"))
    "retail_margin" -> listOf(ToolFieldSpec("a", "Cost Price", "800"), ToolFieldSpec("b", "Selling Price", "1200"))
    "unit_currency" -> listOf(ToolFieldSpec("a", "Amount", "1000"))
    "unit_gold" -> listOf(ToolFieldSpec("a", "Weight in Grams", "10"))
    "unit_area" -> listOf(ToolFieldSpec("a", "Area in Sq Ft", "1000"))
    "unit_length" -> listOf(ToolFieldSpec("a", "Distance in Km", "10"))
    else -> listOf(ToolFieldSpec("a", "Principal", "100000"), ToolFieldSpec("b", "Rate %", "9"), ToolFieldSpec("c", "Years", "5"))
}

private fun evaluateTool(
    toolId: String,
    v: Map<String, Double>,
    curCode: String,
    flag: Boolean,
    fxFrom: String,
    fxTo: String,
    fxSnap: FxRatesSnapshot?
): CalculatorResult {
    val a = v["a"] ?: 0.0
    val b = v["b"] ?: 0.0
    val c = v["c"] ?: 0.0
    val d = v["d"] ?: 0.0
    return when (toolId) {
        "dividend_calc" -> InvestmentEngines.calculateDividend(a, b, c, curCode)
        "xirr_calc" -> InvestmentEngines.calculateSipXirrEstimate(a, b.toInt(), c, curCode)
        "capital_gains_calc" -> InvestmentEngines.calculateCapitalGains(a, b, c.toInt(), d, 0.0, curCode)
        "credit_card_emi" -> BankingAdvancedEngines.calculateCreditCardEmi(a, b, c.toInt(), d, 18.0, curCode)
        "loan_eligibility" -> BankingAdvancedEngines.calculateLoanEligibility(a, b, c, d, 20.0, curCode)
        "loan_prepayment" -> BankingAdvancedEngines.calculateLoanPrepayment(a, b, c, d, curCode)
        "balance_transfer" -> BankingAdvancedEngines.calculateBalanceTransfer(a, b, c, 15.0, d, curCode)
        "debt_payoff" -> BankingAdvancedEngines.calculateDebtPayoff(a, b, c, 12.0, d, curCode)
        "overdraft_interest" -> BankingAdvancedEngines.calculateOverdraftInterest(a, b, c.toInt(), curCode)
        "emergency_fund" -> BankingAdvancedEngines.calculateEmergencyFund(a, b.toInt(), c, d, curCode)
        "compound_compare" -> BankingAdvancedEngines.calculateCompoundComparison(a, b, c, d.toInt(), curCode)
        "purchasing_power" -> BankingAdvancedEngines.calculatePurchasingPower(a, b, c.toInt(), curCode)
        "real_return" -> BankingAdvancedEngines.calculateRealReturn(a, b)
        "tax_saving" -> BankingAdvancedEngines.calculateTaxSavingRef(a, b, c, d, curCode)
        "passive_income" -> BankingAdvancedEngines.calculatePassiveIncome(a, b, curCode)
        "wealth_simulator" -> BankingAdvancedEngines.calculateWealthSimulator(a, b, c.toInt(), d, curCode)
        "stock_cagr" -> MarketRetailConverterEngines.calculateCagr(a, b, c)
        "stock_avg" -> MarketRetailConverterEngines.calculateStockAverage(a, b, c, d, curCode)
        "stock_pe" -> MarketRetailConverterEngines.calculatePeRatio(a, b)
        "stock_breakeven" -> MarketRetailConverterEngines.calculateBrokerageBreakeven(a, b, c, curCode)
        "mf_sip" -> InvestmentEngines.calculateSip(a, b, c, 0.0, curCode)
        "mf_stepup_sip" -> InvestmentEngines.calculateSip(a, b, c, d, curCode)
        "mf_lumpsum" -> InvestmentEngines.calculateLumpsum(a, b, c, curCode)
        "mf_swp" -> InvestmentEngines.calculateSwp(a, b, c, d.toInt(), curCode)
        "mf_expense_ratio" -> InvestmentEngines.calculateExpenseRatioImpact(a, b.toInt(), c, 0.4, d, curCode)
        "bank_emi" -> CalculatorEngines.calculateEmi(a, b, c)
        "bank_fd" -> InvestmentEngines.calculateFd(a, b, c, 4, curCode)
        "bank_rd" -> InvestmentEngines.calculateRd(a, b, c, curCode)
        "bank_ppf" -> InvestmentEngines.calculatePpf(a, b, c.toInt(), curCode)
        "bank_simple" -> CalculatorEngines.calculateSimpleInterest(a, b, c)
        "bank_compound" -> CalculatorEngines.calculateCompoundInterest(a, b, c)
        "gen_percent" -> MarketRetailConverterEngines.calculatePercentage(a, b)
        "gen_ratio" -> MarketRetailConverterEngines.calculateRatioSplit(a, b, c, curCode)
        "pers_budget" -> CalculatorEngines.calculateBudgetSplit(a, 50.0, 30.0)
        "pers_savings" -> CalculatorEngines.calculateMonthlySavingsGoal(a, c, b)
        "pers_inflation" -> CalculatorEngines.calculateInflation(a, b, c)
        "ret_corpus" -> BankingAdvancedEngines.calculateRetirementFire(a.toInt(), b.toInt(), c, d, 10.0, curCode)
        "retail_gst" -> MarketRetailConverterEngines.calculateGst(a, b, removeGst = flag, currency = curCode)
        "retail_discount" -> MarketRetailConverterEngines.calculateDiscount(a, b, curCode)
        "retail_margin" -> MarketRetailConverterEngines.calculateMarkupVsMargin(a, b, curCode)
        "unit_currency" -> {
            val converted = fxSnap?.let { CurrencyFormatter.convert(a, fxFrom, fxTo, it.baseCurrency, it.rates) }
            CalculatorResult(
                headlineLabel = "$fxFrom → $fxTo",
                headlineValue = converted?.let { CurrencyFormatter.format(it, fxTo, 2) } ?: "Live FX unavailable",
                metrics = listOf(
                    "From" to CurrencyFormatter.format(a, fxFrom, 2),
                    "Source" to (fxSnap?.source ?: "Offline"),
                    "Date" to (fxSnap?.sourceDate ?: "—")
                ),
                steps = listOf("Uses live/cached FX rates from ExchangeRate-API. Never uses hardcoded exchange rates."),
                bars = emptyList(),
                primaryLegend = "",
                summaryForHistory = "$fxFrom to $fxTo conversion"
            )
        }
        "unit_gold" -> MarketRetailConverterEngines.convertGoldWeight(a)
        "unit_area" -> MarketRetailConverterEngines.convertAreaSqFt(a)
        "unit_length" -> MarketRetailConverterEngines.convertLengthKm(a)
        else -> CalculatorEngines.calculateEmi(a, b, c)
    }
}

@Composable
fun FinanceToolRunnerScreen(
    toolId: String,
    title: String,
    subtitle: String,
    fxState: FinanceSectionState<FxRatesSnapshot>,
    onBack: () -> Unit
) {
    val cur = LocalActiveCurrency.current
    val ft = LocalFinanceStrings.current
    val fields = remember(toolId) { toolFieldsFor(toolId) }

    var texts by rememberSaveable(toolId) { mutableStateOf(fields.associate { it.key to it.defaultVal }) }
    var numericValues by remember(toolId) {
        mutableStateOf(fields.associate { it.key to (it.defaultVal.toDoubleOrNull() ?: 0.0) })
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var gstRemoveMode by rememberSaveable(toolId) { mutableStateOf(false) }
    var fxFrom by rememberSaveable(toolId) { mutableStateOf("USD") }
    var fxTo by rememberSaveable(toolId) { mutableStateOf(cur.code) }

    val fxSnap = (fxState as? FinanceSectionState.Data)?.value
    val result = remember(toolId, numericValues, cur.code, gstRemoveMode, fxFrom, fxTo, fxSnap) {
        evaluateTool(toolId, numericValues, cur.code, gstRemoveMode, fxFrom, fxTo, fxSnap)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { FinanceSubHeader(title, subtitle, onBack) }

            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (toolId == "retail_gst") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = !gstRemoveMode, onClick = { gstRemoveMode = false }, label = { Text("Add GST") })
                                FilterChip(selected = gstRemoveMode, onClick = { gstRemoveMode = true }, label = { Text("Remove GST") })
                            }
                        }
                        if (toolId == "unit_currency") {
                            val opts = listOf("INR", "USD", "EUR", "GBP", "AED", "JPY", "SGD", "AUD", "CAD")
                            Text("From Currency", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                opts.take(5).forEach { c -> FilterChip(selected = fxFrom == c, onClick = { fxFrom = c }, label = { Text(c) }) }
                            }
                            Text("To Currency", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                opts.take(5).forEach { c -> FilterChip(selected = fxTo == c, onClick = { fxTo = c }, label = { Text(c) }) }
                            }
                        }
                        fields.forEach { spec ->
                            OutlinedTextField(
                                value = texts[spec.key].orEmpty(),
                                onValueChange = { raw ->
                                    texts = texts + (spec.key to raw)
                                    parseEditableNumber(raw)?.let { num ->
                                        numericValues = numericValues + (spec.key to num)
                                        validationError = null
                                    }
                                },
                                label = { Text(spec.label) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("fin_input_${spec.key}")
                            )
                        }
                        if (validationError != null) {
                            Text(validationError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val parsedMap = mutableMapOf<String, Double>()
                                    var bad = false
                                    for (f in fields) {
                                        val v = parseEditableNumber(texts[f.key].orEmpty())
                                        if (v == null || !v.isFinite()) { bad = true; break }
                                        parsedMap[f.key] = v
                                    }
                                    if (bad) {
                                        validationError = "Please enter valid numbers in all fields."
                                    } else {
                                        numericValues = parsedMap
                                        validationError = null
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("fin_calc_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary)
                            ) { Text(ft.calculateBtn) }
                            OutlinedButton(
                                onClick = {
                                    texts = fields.associate { it.key to it.defaultVal }
                                    numericValues = fields.associate { it.key to (it.defaultVal.toDoubleOrNull() ?: 0.0) }
                                    validationError = null
                                },
                                modifier = Modifier.weight(1f).testTag("fin_reset_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(ft.resetBtn) }
                        }
                    }
                }
            }

            // Result Card
            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(result.headlineLabel, style = MaterialTheme.typography.labelLarge, color = FinanceInkMuted)
                        Text(result.headlineValue, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = FinanceLavenderPrimary)
                        HorizontalDivider(color = FinanceCardBorder)
                        result.metrics.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                pair.forEach { (k, v) ->
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(k, style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                        Text(v, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Chart Card
            if (result.bars.isNotEmpty()) {
                val maxBar = result.bars.maxOf { it.primary + it.secondary }.coerceAtLeast(1.0)
                item {
                    Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Visual Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                            result.bars.forEach { pt ->
                                val pFrac = (pt.primary / maxBar).toFloat().coerceIn(0f, 1f)
                                val sFrac = (pt.secondary / maxBar).toFloat().coerceIn(0f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(pt.label, style = MaterialTheme.typography.labelSmall, color = FinanceInkPrimary)
                                        Text(InrFormatter.formatDecimal(pt.primary + pt.secondary, 0), style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                    }
                                    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                        drawRoundRect(FinanceAccentSoft, size = size, cornerRadius = CornerRadius(10f, 10f))
                                        drawRoundRect(FinanceLavenderPrimary, size = Size(size.width * pFrac, size.height), cornerRadius = CornerRadius(10f, 10f))
                                        if (sFrac > 0f) {
                                            drawRoundRect(FinancePositiveText, topLeft = Offset(size.width * pFrac, 0f), size = Size((size.width * sFrac).coerceAtMost(size.width * (1f - pFrac)), size.height), cornerRadius = CornerRadius(10f, 10f))
                                        }
                                    }
                                }
                            }
                            if (result.primaryLegend.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FinancePillBadge("■ ${result.primaryLegend}")
                                    if (result.secondaryLegend.isNotBlank()) {
                                        FinancePillBadge("■ ${result.secondaryLegend}", Color(0xFFE9F8F1), FinancePositiveText)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Simple Explanations
            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("How This Works (Simple Explanation)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                        result.steps.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens.finance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.domain.finance.InvestmentEngines
import com.example.i18n.LocalFinanceStrings
import com.example.ui.components.parseEditableNumber
import com.example.ui.theme.Finance3DCard
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceCardBorder
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinancePillBadge
import com.example.ui.theme.FinancePositiveBg
import com.example.ui.theme.FinancePositiveText
import com.example.ui.theme.FinanceWarmWarnBg
import com.example.ui.theme.FinanceWarmWarnText
import com.example.util.CurrencyFormatter
import com.example.util.LocalActiveCurrency

@Composable
fun InvestmentComparisonScreen(onBack: () -> Unit) {
    val ft = LocalFinanceStrings.current
    val cur = LocalActiveCurrency.current

    var budgetText by rememberSaveable { mutableStateOf("100000") }
    var years by rememberSaveable { mutableIntStateOf(10) }
    var activeBudget by rememberSaveable { mutableDoubleStateOf(100_000.0) }
    var inputError by remember { mutableStateOf<String?>(null) }

    val rows = remember(activeBudget, years) {
        InvestmentEngines.compareInvestments(totalBudget = activeBudget, years = years)
    }
    val maxMaturity = remember(rows) { rows.maxOfOrNull { it.maturityValue } ?: 1.0 }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("invest_compare_back")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = FinanceInkPrimary)
                    }
                    Column {
                        Text(ft.compareInvestmentsTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                        Text("FD • RD • SIP • PPF • NSC • Lumpsum • Gold", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                    }
                }
            }

            // Inputs Card
            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = budgetText,
                            onValueChange = {
                                budgetText = it
                                parseEditableNumber(it)?.takeIf { v -> v >= 1000 }?.let { valid ->
                                    activeBudget = valid
                                    inputError = null
                                }
                            },
                            label = { Text("Total Investment Amount (${cur.code})") },
                            singleLine = true,
                            isError = inputError != null,
                            supportingText = inputError?.let { msg -> { Text(msg) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("invest_compare_amount")
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Duration", style = MaterialTheme.typography.titleSmall, color = FinanceInkPrimary)
                            Text("$years years", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceLavenderPrimary)
                        }
                        Slider(
                            value = years.toFloat(),
                            onValueChange = { years = it.toInt().coerceIn(1, 30) },
                            valueRange = 1f..30f,
                            colors = SliderDefaults.colors(
                                thumbColor = FinanceLavenderPrimary,
                                activeTrackColor = FinanceLavenderPrimary
                            )
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val parsed = parseEditableNumber(budgetText)
                                    if (parsed == null || parsed < 1000) {
                                        inputError = "Enter an amount of at least ${cur.symbol}1,000."
                                    } else {
                                        activeBudget = parsed
                                        inputError = null
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary)
                            ) { Text(ft.calculateBtn) }
                            OutlinedButton(
                                onClick = {
                                    budgetText = "100000"
                                    activeBudget = 100_000.0
                                    years = 10
                                    inputError = null
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(ft.resetBtn) }
                        }
                    }
                }
            }

            // Honest Disclaimer Banner
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = FinanceWarmWarnBg
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = FinanceWarmWarnText)
                        Text(ft.disclaimerShort, style = MaterialTheme.typography.bodySmall, color = FinanceWarmWarnText)
                    }
                }
            }

            // Visual Maturity Bar Chart
            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Estimated Maturity Comparison ($years yrs)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                        rows.forEach { row ->
                            val frac = (row.maturityValue / maxMaturity).toFloat().coerceIn(0.05f, 1f)
                            val barColor = if (row.isGuaranteed) Color(0xFF28966D) else FinanceLavenderPrimary
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(row.name, style = MaterialTheme.typography.labelMedium, color = FinanceInkPrimary)
                                    Text(CurrencyFormatter.formatCompact(row.maturityValue, cur.code), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = barColor)
                                }
                                Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                    drawRoundRect(
                                        color = FinanceAccentSoft,
                                        size = size,
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                    drawRoundRect(
                                        color = barColor,
                                        topLeft = Offset.Zero,
                                        size = Size(size.width * frac, size.height),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FinancePillBadge("■ Guaranteed (Govt/Bank)", bgColor = FinancePositiveBg, textColor = FinancePositiveText)
                            FinancePillBadge("■ Est. Market-Linked", bgColor = FinanceAccentSoft, textColor = FinanceLavenderPrimary)
                        }
                    }
                }
            }

            // Quick Comparison Table Header
            item {
                Text("Side-by-Side Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
            }

            items(rows, key = { it.id }) { row ->
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text(row.simpleExplanation, style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            }
                            FinancePillBadge(
                                text = if (row.isGuaranteed) "Guaranteed" else "Est. Market",
                                bgColor = if (row.isGuaranteed) FinancePositiveBg else FinanceAccentSoft,
                                textColor = if (row.isGuaranteed) FinancePositiveText else FinanceLavenderPrimary
                            )
                        }
                        HorizontalDivider(color = FinanceCardBorder)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricMini("Invested", CurrencyFormatter.formatCompact(row.totalInvested, cur.code))
                            MetricMini("Rate", row.rateLabel)
                            MetricMini("Est. Maturity", CurrencyFormatter.formatCompact(row.maturityValue, cur.code), highlight = true)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricMini("Risk", row.riskLevel)
                            MetricMini("Lock-in", row.lockInPeriod)
                        }
                        Text("Liquidity: ${row.liquidity}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                        Text("Tax: ${row.taxImplication}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                    }
                }
            }

            item {
                Text(
                    "*Note: Tax rules and sovereign small savings rates change quarterly. Verify current official rates on NSI, RBI, and Income Tax portals.",
                    style = MaterialTheme.typography.labelSmall,
                    color = FinanceInkMuted,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String, highlight: Boolean = false) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (highlight) FinanceLavenderPrimary else FinanceInkPrimary
        )
    }
}

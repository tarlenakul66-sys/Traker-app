package com.example.ui.screens.finance

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.finance.CryptoQuote
import com.example.data.finance.FinanceApiService
import com.example.data.finance.FinanceReferenceCatalog
import com.example.data.finance.FxRatesSnapshot
import com.example.data.finance.MutualFundNavSnapshot
import com.example.data.finance.MutualFundSearchResult
import com.example.data.finance.NetWorthEntry
import com.example.data.finance.PortfolioHolding
import com.example.data.finance.PriceAlertItem
import com.example.i18n.LocalFinanceStrings
import com.example.ui.components.parseEditableNumber
import com.example.ui.theme.Finance3DCard
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceCardBorder
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinanceNegativeBg
import com.example.ui.theme.FinanceNegativeText
import com.example.ui.theme.FinancePillBadge
import com.example.ui.theme.FinancePositiveBg
import com.example.ui.theme.FinancePositiveText
import com.example.ui.theme.FinanceWarmWarnBg
import com.example.ui.theme.FinanceWarmWarnText
import com.example.util.CurrencyFormatter
import com.example.util.InrFormatter
import com.example.util.LocalActiveCurrency
import com.example.viewmodel.FinanceSectionState
import com.example.viewmodel.FinanceSymbols

@Composable
internal fun FinanceSubHeader(title: String, subtitle: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("finance_sub_back")) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = FinanceInkPrimary)
            }
            Column {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
            }
        }
        trailing?.invoke()
    }
}

private fun openHttpsSafely(context: android.content.Context, url: String) {
    if (!FinanceApiService.isSafeHttpsUrl(url)) return
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {}
}

// ---- 1. Portfolio Tracker ----
@Composable
fun PortfolioTrackerScreen(
    holdings: List<PortfolioHolding>,
    isGuest: Boolean,
    onAdd: (PortfolioHolding) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val cur = LocalActiveCurrency.current
    val ft = LocalFinanceStrings.current
    var symbol by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var qtyText by rememberSaveable { mutableStateOf("") }
    var buyText by rememberSaveable { mutableStateOf("") }
    var currentText by rememberSaveable { mutableStateOf("") }
    var assetType by rememberSaveable { mutableStateOf("STOCK") }
    var err by remember { mutableStateOf<String?>(null) }

    val totalInvested = holdings.sumOf { it.quantity * it.avgBuyPrice }
    val totalCurrent = holdings.sumOf { it.quantity * (if (it.currentPrice > 0) it.currentPrice else it.avgBuyPrice) }
    val pnl = totalCurrent - totalInvested
    val pnlPct = if (totalInvested > 0) (pnl / totalInvested) * 100.0 else 0.0

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { FinanceSubHeader("Portfolio Tracker", "Track stocks, MFs, ETFs, gold & P/L", onBack) }
            if (isGuest) item { FinancePillBadge(ft.guestLocalBanner, FinanceWarmWarnBg, FinanceWarmWarnText) }

            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Portfolio Value", style = MaterialTheme.typography.labelMedium, color = FinanceInkMuted)
                        Text(CurrencyFormatter.format(totalCurrent, cur.code), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Invested: ${CurrencyFormatter.format(totalInvested, cur.code)}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            val pos = pnl >= 0
                            FinancePillBadge(
                                text = "${if (pos) "+" else ""}${CurrencyFormatter.format(pnl, cur.code)} (${InrFormatter.formatDecimal(pnlPct, 1)}%)",
                                bgColor = if (pos) FinancePositiveBg else FinanceNegativeBg,
                                textColor = if (pos) FinancePositiveText else FinanceNegativeText
                            )
                        }
                    }
                }
            }

            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Add Holding", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("STOCK", "MUTUAL_FUND", "ETF", "GOLD")) { type ->
                                FilterChip(selected = assetType == type, onClick = { assetType = type }, label = { Text(type.replace("_", " "), maxLines = 1) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(symbol, { symbol = it }, label = { Text("Symbol") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                            OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.weight(1.3f), shape = RoundedCornerShape(12.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(qtyText, { qtyText = it }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                            OutlinedTextField(buyText, { buyText = it }, label = { Text("Avg Buy") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                            OutlinedTextField(currentText, { currentText = it }, label = { Text("Current") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                        }
                        if (err != null) Text(err.orEmpty(), style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                        Button(
                            onClick = {
                                val q = parseEditableNumber(qtyText)
                                val b = parseEditableNumber(buyText)
                                val c = parseEditableNumber(currentText) ?: b
                                if (symbol.isBlank() || q == null || q <= 0 || b == null || b < 0 || c == null) {
                                    err = "Enter valid symbol, positive quantity, and buy price."
                                } else {
                                    onAdd(PortfolioHolding(symbol = symbol.trim().uppercase(), name = name.trim().ifBlank { symbol.trim().uppercase() }, assetType = assetType, quantity = q, avgBuyPrice = b, currentPrice = c, currency = cur.code))
                                    symbol = ""; name = ""; qtyText = ""; buyText = ""; currentText = ""; err = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(ft.addBtn)
                        }
                    }
                }
            }

            if (holdings.isEmpty()) {
                item { Text(ft.emptyPortfolio, style = MaterialTheme.typography.bodyMedium, color = FinanceInkMuted) }
            } else {
                items(holdings, key = { it.id }) { h ->
                    val inv = h.quantity * h.avgBuyPrice
                    val valNow = h.quantity * (if (h.currentPrice > 0) h.currentPrice else h.avgBuyPrice)
                    val gain = valNow - inv
                    Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${h.symbol} • ${h.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text("${h.assetType} • ${InrFormatter.formatDecimal(h.quantity, 2)} units @ ${CurrencyFormatter.format(h.avgBuyPrice, h.currency, 2)}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(CurrencyFormatter.format(valNow, h.currency), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text("${if (gain >= 0) "+" else ""}${CurrencyFormatter.format(gain, h.currency)}", style = MaterialTheme.typography.labelSmall, color = if (gain >= 0) FinancePositiveText else FinanceNegativeText)
                            }
                            IconButton(onClick = { onDelete(h.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete holding", tint = FinanceInkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---- 2. Price Alerts Screen ----
@Composable
fun PriceAlertsScreen(
    alerts: List<PriceAlertItem>,
    isGuest: Boolean,
    onAdd: (PriceAlertItem) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val cur = LocalActiveCurrency.current
    val ft = LocalFinanceStrings.current
    var selectedSymbol by rememberSaveable { mutableStateOf(FinanceSymbols.NIFTY_50.symbol) }
    var selectedLabel by rememberSaveable { mutableStateOf(FinanceSymbols.NIFTY_50.displayName) }
    var condition by rememberSaveable { mutableStateOf("ABOVE") }
    var targetText by rememberSaveable { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { FinanceSubHeader("Price Alerts", "Stocks, indices, gold, silver & currency", onBack) }
            if (isGuest) item { FinancePillBadge(ft.guestLocalBanner, FinanceWarmWarnBg, FinanceWarmWarnText) }

            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Create Price Alert", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FinanceSymbols.featured.take(4)) { sym ->
                                FilterChip(
                                    selected = selectedSymbol == sym.symbol,
                                    onClick = { selectedSymbol = sym.symbol; selectedLabel = sym.displayName },
                                    label = { Text(sym.displayName, maxLines = 1) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = condition == "ABOVE", onClick = { condition = "ABOVE" }, label = { Text("Rises Above") })
                            FilterChip(selected = condition == "BELOW", onClick = { condition = "BELOW" }, label = { Text("Drops Below") })
                        }
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it; err = null },
                            label = { Text("Target Price") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            isError = err != null,
                            supportingText = err?.let { m -> { Text(m) } },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val target = parseEditableNumber(targetText)
                                if (target == null || target <= 0) {
                                    err = "Enter a valid positive target price."
                                } else {
                                    onAdd(PriceAlertItem(symbol = selectedSymbol, label = selectedLabel, assetType = "INDEX", condition = condition, targetPrice = target, currency = cur.code))
                                    targetText = ""; err = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary)
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Save Alert")
                        }
                    }
                }
            }

            if (alerts.isEmpty()) {
                item { Text(ft.emptyAlerts, style = MaterialTheme.typography.bodyMedium, color = FinanceInkMuted) }
            } else {
                items(alerts, key = { it.id }) { a ->
                    Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${a.label} (${a.symbol})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text("Alert when ${a.condition.lowercase()} ${CurrencyFormatter.format(a.targetPrice, a.currency, 2)}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                if (a.lastTriggeredAtMs > 0L) {
                                    FinancePillBadge("Triggered", FinancePositiveBg, FinancePositiveText)
                                }
                            }
                            IconButton(onClick = { onDelete(a.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete alert", tint = FinanceInkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---- 3. Net Worth Tracker ----
@Composable
fun NetWorthTrackerScreen(
    entries: List<NetWorthEntry>,
    isGuest: Boolean,
    onAdd: (NetWorthEntry) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val cur = LocalActiveCurrency.current
    val ft = LocalFinanceStrings.current
    var title by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf("ASSET") }
    var category by rememberSaveable { mutableStateOf("Cash & Bank") }
    var err by remember { mutableStateOf<String?>(null) }

    val totalAssets = entries.filter { it.kind == "ASSET" }.sumOf { it.amount }
    val totalLiab = entries.filter { it.kind == "LIABILITY" }.sumOf { it.amount }
    val netWorth = totalAssets - totalLiab
    val maxVal = maxOf(totalAssets, totalLiab, 1.0)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { FinanceSubHeader("Net Worth Tracker", "Assets minus liabilities", onBack) }
            if (isGuest) item { FinancePillBadge(ft.guestLocalBanner, FinanceWarmWarnBg, FinanceWarmWarnText) }

            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Total Net Worth", style = MaterialTheme.typography.labelMedium, color = FinanceInkMuted)
                        Text(CurrencyFormatter.format(netWorth, cur.code), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = if (netWorth >= 0) FinancePositiveText else FinanceNegativeText)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Assets: ${CurrencyFormatter.formatCompact(totalAssets, cur.code)}", style = MaterialTheme.typography.bodySmall, color = FinancePositiveText)
                            Text("Liabilities: ${CurrencyFormatter.formatCompact(totalLiab, cur.code)}", style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                        }
                        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                            drawRoundRect(FinanceAccentSoft, size = size, cornerRadius = CornerRadius(12f, 12f))
                            drawRoundRect(FinancePositiveText, size = Size(size.width * (totalAssets / maxVal).toFloat(), size.height), cornerRadius = CornerRadius(12f, 12f))
                        }
                        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                            drawRoundRect(FinanceAccentSoft, size = size, cornerRadius = CornerRadius(12f, 12f))
                            drawRoundRect(FinanceNegativeText, size = Size(size.width * (totalLiab / maxVal).toFloat(), size.height), cornerRadius = CornerRadius(12f, 12f))
                        }
                    }
                }
            }

            item {
                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = kind == "ASSET", onClick = { kind = "ASSET"; category = "Cash & Bank" }, label = { Text("Asset (+)") })
                            FilterChip(selected = kind == "LIABILITY", onClick = { kind = "LIABILITY"; category = "Home Loan" }, label = { Text("Liability (−)") })
                        }
                        OutlinedTextField(title, { title = it; err = null }, label = { Text("Description (e.g. Savings FD, Car Loan)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(amountText, { amountText = it; err = null }, label = { Text("Amount (${cur.code})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        if (err != null) Text(err.orEmpty(), style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                        Button(
                            onClick = {
                                val amt = parseEditableNumber(amountText)
                                if (title.isBlank() || amt == null || amt < 0) {
                                    err = "Enter a valid description and non-negative amount."
                                } else {
                                    onAdd(NetWorthEntry(title = title.trim(), kind = kind, category = category, amount = amt, currency = cur.code))
                                    title = ""; amountText = ""; err = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary)
                        ) { Text(ft.addBtn) }
                    }
                }
            }

            if (entries.isEmpty()) {
                item { Text(ft.emptyNetWorth, style = MaterialTheme.typography.bodyMedium, color = FinanceInkMuted) }
            } else {
                items(entries, key = { it.id }) { e ->
                    Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(e.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text("${e.kind} • ${e.category}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            }
                            Text(
                                "${if (e.kind == "LIABILITY") "−" else "+"}${CurrencyFormatter.format(e.amount, e.currency)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (e.kind == "LIABILITY") FinanceNegativeText else FinancePositiveText
                            )
                            IconButton(onClick = { onDelete(e.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete entry", tint = FinanceInkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---- 4. Finance Calendar, Daily Learning, Credit Score & Official Reference Rates ----
@Composable
fun FinanceInfoBoardScreen(
    mode: String, // "calendar", "learning", "credit_score", "official_rates", "fx", "crypto", "mf_nav"
    fxState: FinanceSectionState<FxRatesSnapshot>,
    cryptoState: FinanceSectionState<List<CryptoQuote>>,
    mfSearchResults: List<MutualFundSearchResult>,
    mfSearching: Boolean,
    mfNavState: FinanceSectionState<MutualFundNavSnapshot>?,
    onRefresh: () -> Unit,
    onSearchMf: (String) -> Unit,
    onSelectMf: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val cur = LocalActiveCurrency.current
    var mfQuery by rememberSaveable { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (mode) {
                "calendar" -> {
                    item { FinanceSubHeader("Finance Calendar", "RBI policy & tax deadlines", onBack) }
                    items(FinanceReferenceCatalog.calendarEvents, key = { it.id }) { ev ->
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    FinancePillBadge(ev.category)
                                    Text(ev.dateLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = FinanceLavenderPrimary)
                                }
                                Text(ev.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text(ev.description, style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                TextButton(onClick = { openHttpsSafely(context, ev.sourceUrl) }) {
                                    Text("Official Portal")
                                    Spacer(Modifier.size(4.dp))
                                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
                "learning" -> {
                    val today = FinanceReferenceCatalog.todaysConcept()
                    item { FinanceSubHeader("Daily Finance Learning", "Simple money concepts, 1 per day", onBack) }
                    item {
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FinancePillBadge("TODAY'S CONCEPT • ${today.category}")
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = FinanceLavenderPrimary)
                                    Text(today.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                }
                                Text(today.shortSummary, style = MaterialTheme.typography.bodyMedium, color = FinanceInkPrimary)
                                HorizontalDivider(color = FinanceCardBorder)
                                Text("Example: ${today.simpleExample}", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                Text("Key Takeaway: ${today.keyTakeaway}", style = MaterialTheme.typography.labelLarge, color = FinanceLavenderPrimary)
                            }
                        }
                    }
                    item { Text("All Concepts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary) }
                    items(FinanceReferenceCatalog.learningConcepts, key = { it.id }) { c ->
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${c.title} (${c.category})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text(c.shortSummary, style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                Text(c.simpleExample, style = MaterialTheme.typography.labelSmall, color = FinanceLavenderPrimary)
                            }
                        }
                    }
                }
                "credit_score" -> {
                    item { FinanceSubHeader("Credit Score Information", "How lenders evaluate your credit health", onBack) }
                    items(FinanceReferenceCatalog.creditScoreBands) { (range, label, desc) ->
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                    FinancePillBadge(range)
                                }
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            }
                        }
                    }
                    item {
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("5 Key Score Tips", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text("1. Pay 100% of EMIs and card bills on time (35% weight).", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                Text("2. Keep credit card utilization under 30% of limit.", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                Text("3. Avoid applying for multiple loans/cards in a short window.", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                Text("4. Maintain older clean accounts for longer credit history.", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                Text("5. Check official bureau report (CIBIL / Experian / Equifax / CRIF) for errors.", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            }
                        }
                    }
                }
                "live_mf_nav" -> {
                    item { FinanceSubHeader("Mutual Fund NAV (AMFI)", "Search any Indian mutual fund scheme", onBack) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = mfQuery,
                                onValueChange = { mfQuery = it },
                                placeholder = { Text("e.g. Parag Parikh, Nifty 50 Index, HDFC...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            Button(
                                onClick = { onSearchMf(mfQuery) },
                                colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) { Icon(Icons.Outlined.Search, contentDescription = "Search") }
                        }
                    }
                    if (mfSearching) {
                        item { CircularProgressIndicator(color = FinanceLavenderPrimary) }
                    }
                    when (mfNavState) {
                        is FinanceSectionState.Loading -> item { CircularProgressIndicator(color = FinanceLavenderPrimary) }
                        is FinanceSectionState.Error -> item { Text(mfNavState.message, color = FinanceNegativeText) }
                        is FinanceSectionState.Data -> {
                            val nav = mfNavState.value
                            item {
                                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FinancePillBadge("AMFI • ${nav.latestDate}")
                                        Text(nav.schemeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                        Text("Latest NAV: ₹${InrFormatter.formatDecimal(nav.latestNav, 4)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = FinanceLavenderPrimary)
                                        if (nav.history.size >= 2) {
                                            InteractiveMarketLineChart(nav.history, "INR", isPositive = nav.history.last().value >= nav.history.first().value, heightDp = 150)
                                        }
                                        Text("Source: ${nav.source}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                    }
                                }
                            }
                        }
                        null -> {}
                    }
                    items(mfSearchResults, key = { it.schemeCode }) { item ->
                        Finance3DCard(modifier = Modifier.fillMaxWidth(), onClick = { onSelectMf(item.schemeCode) }) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(item.schemeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = FinanceInkPrimary)
                                Text("Scheme Code: ${item.schemeCode}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                            }
                        }
                    }
                }
                "live_crypto" -> {
                    item {
                        FinanceSubHeader("Cryptocurrency Prices", "Live CoinGecko feed (high volatility)", onBack) {
                            IconButton(onClick = onRefresh) { Icon(Icons.Outlined.Refresh, contentDescription = "Refresh") }
                        }
                    }
                    when (cryptoState) {
                        is FinanceSectionState.Loading -> item { CircularProgressIndicator(color = FinanceLavenderPrimary) }
                        is FinanceSectionState.Error -> item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(cryptoState.message, color = FinanceNegativeText)
                                OutlinedButton(onClick = onRefresh) { Text("Retry") }
                            }
                        }
                        is FinanceSectionState.Data -> {
                            items(cryptoState.value, key = { it.id }) { q ->
                                val pos = q.change24hPct >= 0
                                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text("${q.name} (${q.symbol})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                            Text("Source: ${q.source}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(CurrencyFormatter.format(q.price, q.currency, 2), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                            FinancePillBadge("${if (pos) "+" else ""}${InrFormatter.formatDecimal(q.change24hPct, 2)}% (24h)", if (pos) FinancePositiveBg else FinanceNegativeBg, if (pos) FinancePositiveText else FinanceNegativeText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "live_fx" -> {
                    item {
                        FinanceSubHeader("Currency Exchange Rates", "Base: INR • Tap Refresh for latest", onBack) {
                            IconButton(onClick = onRefresh) { Icon(Icons.Outlined.Refresh, contentDescription = "Refresh") }
                        }
                    }
                    when (fxState) {
                        is FinanceSectionState.Loading -> item { CircularProgressIndicator(color = FinanceLavenderPrimary) }
                        is FinanceSectionState.Error -> item { Text(fxState.message, color = FinanceNegativeText) }
                        is FinanceSectionState.Data -> {
                            val snap = fxState.value
                            val popular = listOf("USD", "EUR", "GBP", "AED", "SAR", "SGD", "AUD", "CAD", "JPY", "CHF", "CNY", "KRW")
                            item {
                                Text("Source: ${snap.source} • ${snap.sourceDate}${if (fxState.isCached) " (Cached)" else ""}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                            }
                            items(popular.filter { snap.rates.containsKey(it) }) { code ->
                                val rate = snap.rates[code] ?: 0.0
                                val inverse = if (rate > 0) 1.0 / rate else 0.0
                                Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("1 $code → ₹${InrFormatter.formatDecimal(inverse, 2)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                        Text("1 INR = ${InrFormatter.formatDecimal(rate, 4)} $code", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                    }
                                }
                            }
                            item {
                                Text("Your active currency: ${cur.code}", style = MaterialTheme.typography.labelSmall, color = FinanceLavenderPrimary)
                            }
                        }
                    }
                }
                else -> {
                    item { FinanceSubHeader("Official Reference Rates", "Always verify latest rates on official portals", onBack) }
                    items(FinanceReferenceCatalog.officialRates, key = { it.id }) { item ->
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    FinancePillBadge(item.category)
                                    FinancePillBadge(item.freshness.label, FinanceWarmWarnBg, FinanceWarmWarnText)
                                }
                                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                Text(item.rateLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceLavenderPrimary)
                                Text(item.note, style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                                TextButton(onClick = { openHttpsSafely(context, item.sourceUrl) }) {
                                    Text("Verify on ${item.sourceName}")
                                    Spacer(Modifier.size(4.dp))
                                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

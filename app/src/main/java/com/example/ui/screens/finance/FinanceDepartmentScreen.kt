package com.example.ui.screens.finance

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GuestLocalStore
import com.example.data.finance.ChartRange
import com.example.data.finance.FinanceApiService
import com.example.data.finance.FinanceNewsItem
import com.example.data.finance.FinanceReferenceCatalog
import com.example.data.finance.FinanceToolCategory
import com.example.data.finance.FinanceToolItem
import com.example.data.finance.FxRatesSnapshot
import com.example.data.finance.MarketQuote
import com.example.i18n.LocalFinanceStrings
import com.example.ui.theme.Finance3DCard
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceBgBottom
import com.example.ui.theme.FinanceBgTop
import com.example.ui.theme.FinanceCardBorder
import com.example.ui.theme.FinanceDepartmentTheme
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinanceNegativeBg
import com.example.ui.theme.FinanceNegativeText
import com.example.ui.theme.FinancePillBadge
import com.example.ui.theme.FinancePositiveBg
import com.example.ui.theme.FinancePositiveText
import com.example.ui.theme.FinanceSurfaceSoft
import com.example.ui.theme.FinanceWarmWarnBg
import com.example.ui.theme.FinanceWarmWarnText
import com.example.util.CurrencyFormatter
import com.example.util.InrFormatter
import com.example.util.LocalActiveCurrency
import com.example.viewmodel.FinanceSectionState
import com.example.viewmodel.FinanceSymbols
import com.example.viewmodel.FinanceViewModel
import com.example.viewmodel.MarketSymbolDef
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class FinanceSectionTab(val id: String, val emoji: String, val label: String) {
    ALL("all", "✨", "All"),
    OVERVIEW("overview", "📍", "Overview"),
    MARKET("market", "📈", "Market"),
    NEWS("news", "📰", "News"),
    QUICK("quick", "⚡", "Quick"),
    WEALTH("wealth", "💼", "Wealth"),
    BANKING("banking", "🏦", "Banking"),
    ADVANCED("advanced", "🧠", "Advanced"),
    LIVE_INFO("live_info", "🌐", "Live Info"),
    AI_TOOLS("ai", "🤖", "AI Tools"),
    CALCULATORS("calcs", "🧮", "Calcs")
}

@Composable
fun FinanceDepartmentScreen(
    financeVm: FinanceViewModel,
    guestStore: GuestLocalStore?,
    isSignedIn: Boolean,
    onOpenCurrencyPicker: () -> Unit
) {
    val activeSymbol by financeVm.activeSymbol.collectAsStateWithLifecycle()
    val activeRange by financeVm.activeRange.collectAsStateWithLifecycle()
    val activeChartState by financeVm.activeChartState.collectAsStateWithLifecycle()
    val overviewQuotes by financeVm.overviewQuotes.collectAsStateWithLifecycle()
    val fxState by financeVm.fxState.collectAsStateWithLifecycle()
    val cryptoState by financeVm.cryptoState.collectAsStateWithLifecycle()
    val newsState by financeVm.newsState.collectAsStateWithLifecycle()
    val mfSearchResults by financeVm.mfSearchResults.collectAsStateWithLifecycle()
    val mfSearching by financeVm.mfSearching.collectAsStateWithLifecycle()
    val mfNavState by financeVm.mfNavState.collectAsStateWithLifecycle()
    val isRefreshing by financeVm.isRefreshing.collectAsStateWithLifecycle()
    val lastRefreshMs by financeVm.lastRefreshMs.collectAsStateWithLifecycle()
    val portfolio by financeVm.portfolio.collectAsStateWithLifecycle()
    val priceAlerts by financeVm.priceAlerts.collectAsStateWithLifecycle()
    val netWorth by financeVm.netWorth.collectAsStateWithLifecycle()

    val cur = LocalActiveCurrency.current
    var subRoute by rememberSaveable { mutableStateOf("dashboard") }
    var selectedSection by rememberSaveable { mutableStateOf(FinanceSectionTab.ALL.id) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    if (subRoute != "dashboard") {
        BackHandler { subRoute = "dashboard" }
    } else if (selectedSection != FinanceSectionTab.ALL.id) {
        BackHandler { selectedSection = FinanceSectionTab.ALL.id }
    }

    val openTool: (FinanceToolItem) -> Unit = { tool ->
        when (tool.id) {
            "investment_compare" -> subRoute = "compare"
            "portfolio_tracker" -> subRoute = "portfolio"
            "net_worth_tracker" -> subRoute = "net_worth"
            "credit_score_info" -> subRoute = "credit_score"
            "live_indices" -> {
                financeVm.selectMarketChart(FinanceSymbols.NIFTY_50, activeRange)
                subRoute = "dashboard"
                selectedSection = FinanceSectionTab.MARKET.id
                scope.launch { listState.animateScrollToItem(0) }
            }
            "live_metals" -> {
                financeVm.selectMarketChart(FinanceSymbols.GOLD, activeRange)
                subRoute = "dashboard"
                selectedSection = FinanceSectionTab.MARKET.id
                scope.launch { listState.animateScrollToItem(0) }
            }
            "live_fx" -> subRoute = "live_fx"
            "live_crypto" -> subRoute = "live_crypto"
            "live_mf_nav" -> subRoute = "live_mf_nav"
            "live_fd_rd", "live_rbi_repo", "live_inflation", "live_small_savings" -> subRoute = "official_rates"
            else -> {
                subRoute = if (tool.category == FinanceToolCategory.AI_TOOLS) {
                    "ai:${tool.id}"
                } else {
                    "tool:${tool.id}"
                }
            }
        }
    }

    FinanceDepartmentTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(FinanceBgTop, FinanceBgBottom)))
        ) {
            when {
                subRoute == "compare" -> InvestmentComparisonScreen(onBack = { subRoute = "dashboard" })
                subRoute == "portfolio" -> PortfolioTrackerScreen(
                    holdings = portfolio,
                    isGuest = financeVm.isGuestMode,
                    onAdd = financeVm::addPortfolioHolding,
                    onDelete = financeVm::deletePortfolioHolding,
                    onBack = { subRoute = "dashboard" }
                )
                subRoute == "alerts" -> PriceAlertsScreen(
                    alerts = priceAlerts,
                    isGuest = financeVm.isGuestMode,
                    onAdd = financeVm::addPriceAlert,
                    onDelete = financeVm::deletePriceAlert,
                    onBack = { subRoute = "dashboard" }
                )
                subRoute == "net_worth" -> NetWorthTrackerScreen(
                    entries = netWorth,
                    isGuest = financeVm.isGuestMode,
                    onAdd = financeVm::addNetWorthEntry,
                    onDelete = financeVm::deleteNetWorthEntry,
                    onBack = { subRoute = "dashboard" }
                )
                subRoute in setOf("calendar", "learning", "credit_score", "official_rates", "live_fx", "live_crypto", "live_mf_nav") -> {
                    FinanceInfoBoardScreen(
                        mode = subRoute,
                        fxState = fxState,
                        cryptoState = cryptoState,
                        mfSearchResults = mfSearchResults,
                        mfSearching = mfSearching,
                        mfNavState = mfNavState,
                        onRefresh = { financeVm.refreshAll(cryptoCurrency = cur.code) },
                        onSearchMf = financeVm::searchMutualFunds,
                        onSelectMf = financeVm::loadMutualFundNav,
                        onBack = { subRoute = "dashboard" }
                    )
                }
                subRoute.startsWith("ai:") -> {
                    FinanceAiToolsScreen(
                        initialMode = subRoute.removePrefix("ai:"),
                        guestStore = guestStore,
                        isSignedIn = isSignedIn,
                        onBack = { subRoute = "dashboard" }
                    )
                }
                subRoute.startsWith("tool:") -> {
                    val toolId = subRoute.removePrefix("tool:")
                    val tool = FinanceReferenceCatalog.allTools.firstOrNull { it.id == toolId }
                    FinanceToolRunnerScreen(
                        toolId = toolId,
                        title = tool?.title ?: "Finance Tool",
                        subtitle = tool?.subtitle.orEmpty(),
                        fxState = fxState,
                        onBack = { subRoute = "dashboard" }
                    )
                }
                else -> FinanceDashboardContent(
                    listState = listState,
                    selectedSection = FinanceSectionTab.entries.firstOrNull { it.id == selectedSection } ?: FinanceSectionTab.ALL,
                    onSelectSection = { tab ->
                        selectedSection = tab.id
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    activeSymbol = activeSymbol,
                    activeRange = activeRange,
                    activeChartState = activeChartState,
                    overviewQuotes = overviewQuotes,
                    fxState = fxState,
                    newsState = newsState,
                    isRefreshing = isRefreshing,
                    lastRefreshMs = lastRefreshMs,
                    isGuest = financeVm.isGuestMode,
                    onRefresh = { financeVm.refreshAll(cryptoCurrency = cur.code) },
                    onSelectSymbol = { def -> financeVm.selectMarketChart(def, activeRange) },
                    onSelectRange = financeVm::selectChartRange,
                    onOpenCurrencyPicker = onOpenCurrencyPicker,
                    onQuickRoute = { route -> subRoute = route },
                    onOpenTool = openTool
                )
            }
        }
    }
}

@Composable
private fun FinanceDashboardContent(
    listState: androidx.compose.foundation.lazy.LazyListState,
    selectedSection: FinanceSectionTab,
    onSelectSection: (FinanceSectionTab) -> Unit,
    activeSymbol: MarketSymbolDef,
    activeRange: ChartRange,
    activeChartState: FinanceSectionState<MarketQuote>,
    overviewQuotes: Map<String, FinanceSectionState<MarketQuote>>,
    fxState: FinanceSectionState<FxRatesSnapshot>,
    newsState: FinanceSectionState<List<FinanceNewsItem>>,
    isRefreshing: Boolean,
    lastRefreshMs: Long,
    isGuest: Boolean,
    onRefresh: () -> Unit,
    onSelectSymbol: (MarketSymbolDef) -> Unit,
    onSelectRange: (ChartRange) -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onQuickRoute: (String) -> Unit,
    onOpenTool: (FinanceToolItem) -> Unit
) {
    val ft = LocalFinanceStrings.current
    val cur = LocalActiveCurrency.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var expandNews by rememberSaveable { mutableStateOf(false) }

    val filteredTools = remember(searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        if (q.isEmpty()) emptyList()
        else FinanceReferenceCatalog.allTools.filter {
            it.title.lowercase(Locale.US).contains(q) ||
                it.subtitle.lowercase(Locale.US).contains(q) ||
                it.badge.lowercase(Locale.US).contains(q)
        }
    }

    val showSection: (FinanceSectionTab) -> Boolean = { tab ->
        selectedSection == FinanceSectionTab.ALL || selectedSection == tab
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .testTag("finance_dashboard_list"),
            contentPadding = PaddingValues(
                horizontal = if (isWide) 24.dp else 16.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Card — Calm pastel lavender hero with quick bullet highlights
            item(key = "header") {
                Finance3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    containerColor = FinanceSurfaceSoft,
                    elevation = 5.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "💜 ${ft.deptTitle}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = FinanceInkPrimary
                                )
                                Text(
                                    text = ft.deptSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FinanceInkMuted
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = onOpenCurrencyPicker,
                                    shape = RoundedCornerShape(50),
                                    color = FinanceAccentSoft,
                                    modifier = Modifier.testTag("finance_currency_chip")
                                ) {
                                    Text(
                                        text = "💱 ${cur.symbol} ${cur.code}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = FinanceLavenderPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onRefresh,
                                    enabled = !isRefreshing,
                                    modifier = Modifier.testTag("finance_refresh_button")
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = FinanceLavenderPrimary
                                        )
                                    } else {
                                        Icon(
                                            Icons.Outlined.Refresh,
                                            contentDescription = ft.refreshLabel,
                                            tint = FinanceLavenderPrimary
                                        )
                                    }
                                }
                            }
                        }

                        // Neat point-by-point highlight badges
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item { FinancePillBadge("📡 Live Market Feeds") }
                            item { FinancePillBadge("🧮 ${FinanceReferenceCatalog.allTools.size}+ Tools") }
                            item {
                                val updatedText = if (lastRefreshMs > 0L) {
                                    "🕒 ${formatShortTime(lastRefreshMs)}"
                                } else {
                                    "⏳ Syncing..."
                                }
                                FinancePillBadge(updatedText, Color.White, FinanceInkMuted)
                            }
                            if (isGuest) {
                                item {
                                    FinancePillBadge("📱 Device-only Guest", FinanceWarmWarnBg, FinanceWarmWarnText)
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar across all 60+ tools
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "🔎 ${ft.searchToolsHint}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = FinanceLavenderPrimary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = FinanceLavenderPrimary,
                            unfocusedBorderColor = FinanceCardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("finance_search_input")
                    )

                    if (searchQuery.isNotBlank()) {
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (filteredTools.isEmpty()) {
                                    Text(
                                        "ℹ️ No matching finance tools found.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FinanceInkMuted,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                } else {
                                    filteredTools.take(8).forEach { tool ->
                                        FinanceToolRow(
                                            tool = tool,
                                            accentColor = FinanceLavenderPrimary,
                                            onClick = {
                                                searchQuery = ""
                                                onOpenTool(tool)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section Selector Strip — lets every section open fresh on its own OR browse all cleanly separated
            item(key = "section_tabs") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "📌 Pick a section to start fresh",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = FinanceInkMuted,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FinanceSectionTab.entries, key = { it.id }) { tab ->
                            val isSelected = selectedSection == tab
                            Surface(
                                onClick = { onSelectSection(tab) },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) FinanceLavenderPrimary else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) FinanceLavenderPrimary else FinanceCardBorder
                                ),
                                modifier = Modifier.testTag("finance_section_tab_${tab.id}")
                            ) {
                                Text(
                                    text = "${tab.emoji} ${tab.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else FinanceInkPrimary,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 1: 📍 TODAY'S FINANCIAL OVERVIEW
            // =========================================================================
            if (showSection(FinanceSectionTab.OVERVIEW)) {
                item(key = "sec_overview") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionStartBanner(
                            emoji = "📍",
                            title = ft.overviewTitle,
                            subtitle = "• Indices  • Gold & Silver  • Currency rates",
                            badge = "LIVE",
                            tintBg = Color(0xFFF3EEFD),
                            borderTint = Color(0xFFDCD0F8),
                            showTopDivider = false
                        )

                        val tiles = FinanceSymbols.featured.take(4)
                        val cols = if (isWide) 4 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tiles.chunked(cols).forEach { rowDefs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowDefs.forEach { def ->
                                        OverviewQuoteCard(
                                            symbolDef = def,
                                            state = overviewQuotes[def.symbol] ?: FinanceSectionState.Loading,
                                            isSelected = activeSymbol.symbol == def.symbol,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                onSelectSymbol(def)
                                                onSelectSection(FinanceSectionTab.MARKET)
                                            }
                                        )
                                    }
                                    repeat(cols - rowDefs.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }

                        // Compact FX rate strip with crisp flag points
                        when (fxState) {
                            is FinanceSectionState.Data -> {
                                val snap = fxState.value
                                val fxMeta = listOf(
                                    "USD" to "🇺🇸", "EUR" to "🇪🇺", "GBP" to "🇬🇧", "AED" to "🇦🇪"
                                ).filter { snap.rates.containsKey(it.first) }
                                if (fxMeta.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(fxMeta) { (code, flag) ->
                                            val rate = snap.rates[code] ?: 0.0
                                            val inv = if (rate > 0.0) 1.0 / rate else 0.0
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, FinanceCardBorder),
                                                onClick = { onQuickRoute("live_fx") }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("$flag 1 $code", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                                    Text("₹${InrFormatter.formatDecimal(inv, 2)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                                }
                                            }
                                        }
                                        item {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = FinanceAccentSoft,
                                                onClick = { onQuickRoute("live_fx") }
                                            ) {
                                                Text(
                                                    "🌐 All FX →",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = FinanceLavenderPrimary,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            is FinanceSectionState.Error -> {
                                Text("• ${fxState.message}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                            }
                            is FinanceSectionState.Loading -> {}
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 2: 📈 LIVE STOCK MARKET GRAPH
            // =========================================================================
            if (showSection(FinanceSectionTab.MARKET)) {
                item(key = "sec_market") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionStartBanner(
                            emoji = "📈",
                            title = ft.liveMarketTitle,
                            subtitle = "• Tap chart to inspect  • 1D to MAX ranges",
                            badge = when (activeChartState) {
                                is FinanceSectionState.Data -> if (activeChartState.isCached) "CACHED" else activeChartState.value.freshness.label
                                else -> "FEED"
                            },
                            tintBg = Color(0xFFEEF5FD),
                            borderTint = Color(0xFFD2E4F8),
                            showTopDivider = selectedSection == FinanceSectionTab.ALL
                        )

                        Finance3DCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("finance_market_chart_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(FinanceSymbols.featured) { def ->
                                        FilterChip(
                                            selected = def.symbol == activeSymbol.symbol,
                                            onClick = { onSelectSymbol(def) },
                                            label = { Text("${symbolEmoji(def.symbol)} ${def.displayName}", maxLines = 1) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = FinanceAccentSoft,
                                                selectedLabelColor = FinanceLavenderPrimary
                                            )
                                        )
                                    }
                                }

                                when (activeChartState) {
                                    is FinanceSectionState.Loading -> {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().height(180.dp),
                                            contentAlignment = Alignment.Center
                                        ) { CircularProgressIndicator(color = FinanceLavenderPrimary) }
                                    }
                                    is FinanceSectionState.Error -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("⚠️ ${activeChartState.message}", style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                                            OutlinedButton(onClick = onRefresh) { Text(ft.retryBtn) }
                                        }
                                    }
                                    is FinanceSectionState.Data -> {
                                        val q = activeChartState.value
                                        val pos = q.changePercent >= 0.0
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Column {
                                                Text(
                                                    text = CurrencyFormatter.format(q.price, q.currency, 2),
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = FinanceInkPrimary
                                                )
                                                if (q.unitLabel.isNotBlank()) {
                                                    Text("• ${q.unitLabel}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                                }
                                            }
                                            FinancePillBadge(
                                                text = "${if (pos) "▲ +" else "▼ "}${InrFormatter.formatDecimal(q.change, 2)} (${if (pos) "+" else ""}${InrFormatter.formatDecimal(q.changePercent, 2)}%)",
                                                bgColor = if (pos) FinancePositiveBg else FinanceNegativeBg,
                                                textColor = if (pos) FinancePositiveText else FinanceNegativeText
                                            )
                                        }

                                        InteractiveMarketLineChart(
                                            points = q.series,
                                            currency = q.currency,
                                            isPositive = pos,
                                            heightDp = 180
                                        )

                                        // Bullet metadata points
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("• Prev Close: ${CurrencyFormatter.format(q.previousClose, q.currency, 2)}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                            Text("• ${ft.sourcePrefix}: ${q.source}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                            Text("• ${ft.updatedPrefix}: ${formatShortTime(q.updatedAtMs)}${if (activeChartState.isCached) " (Cached)" else ""}", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                                        }
                                    }
                                }

                                ChartRangePills(selected = activeRange, onSelect = onSelectRange)

                                Text(
                                    text = "ℹ️ ${ft.delayedNotice}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FinanceInkMuted.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 3: 📰 FINANCE NEWS
            // =========================================================================
            if (showSection(FinanceSectionTab.NEWS)) {
                item(key = "sec_news") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionStartBanner(
                            emoji = "📰",
                            title = ft.financeNewsTitle,
                            subtitle = "• Finance only  • Latest first  • Original article links",
                            badge = if (newsState is FinanceSectionState.Data) "${newsState.value.size} stories" else "RSS",
                            tintBg = Color(0xFFFFF4EE),
                            borderTint = Color(0xFFF6DECF),
                            showTopDivider = selectedSection == FinanceSectionTab.ALL
                        )

                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                when (newsState) {
                                    is FinanceSectionState.Loading -> {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(24.dp),
                                                strokeWidth = 2.dp,
                                                color = FinanceLavenderPrimary
                                            )
                                        }
                                    }
                                    is FinanceSectionState.Error -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("⚠️ ${newsState.message}", style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                                            OutlinedButton(onClick = onRefresh) { Text(ft.retryBtn) }
                                        }
                                    }
                                    is FinanceSectionState.Data -> {
                                        val allItems = newsState.value
                                        val visible = if (expandNews || selectedSection == FinanceSectionTab.NEWS) allItems else allItems.take(5)
                                        if (newsState.isCached) {
                                            FinancePillBadge("🕒 Showing cached news", FinanceWarmWarnBg, FinanceWarmWarnText)
                                        }
                                        visible.forEachIndexed { idx, item ->
                                            if (idx > 0) HorizontalDivider(color = FinanceCardBorder)
                                            NewsItemRow(
                                                item = item,
                                                openLabel = ft.openArticleBtn,
                                                onOpen = { url ->
                                                    if (FinanceApiService.isSafeHttpsUrl(url)) {
                                                        try {
                                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                        } catch (_: Exception) {}
                                                    }
                                                }
                                            )
                                        }
                                        if (selectedSection != FinanceSectionTab.NEWS && allItems.size > 5) {
                                            TextButton(
                                                onClick = { expandNews = !expandNews },
                                                modifier = Modifier.align(Alignment.CenterHorizontally)
                                            ) {
                                                Text(if (expandNews) "▲ Show less" else "▼ Show more (${allItems.size - 5})")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 4: ⚡ QUICK TOOLS (4 COMPACT CARDS)
            // =========================================================================
            if (showSection(FinanceSectionTab.QUICK)) {
                item(key = "sec_quick") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionStartBanner(
                            emoji = "⚡",
                            title = ft.quickToolsTitle,
                            subtitle = "• Calendar  • Price alerts  • Daily learning  • Compare",
                            badge = "4 tools",
                            tintBg = Color(0xFFFFF9E8),
                            borderTint = Color(0xFFF3E4B8),
                            showTopDivider = selectedSection == FinanceSectionTab.ALL
                        )

                        val quickItems = listOf(
                            QuickToolCardData("calendar", "📅", ft.quickCalendar, ft.quickCalendarSub, Color(0xFFF3EEFD)),
                            QuickToolCardData("alerts", "🔔", ft.quickAlerts, ft.quickAlertsSub, Color(0xFFFFF2EB)),
                            QuickToolCardData("learning", "💡", ft.quickLearning, ft.quickLearningSub, Color(0xFFEDF8F2)),
                            QuickToolCardData("compare", "⚖️", ft.quickCompare, ft.quickCompareSub, Color(0xFFEEF5FD))
                        )
                        val cols = if (isWide) 4 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            quickItems.chunked(cols).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { q ->
                                        Finance3DCard(
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("finance_quick_${q.route}"),
                                            onClick = { onQuickRoute(q.route) }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(q.tintBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(q.emoji, fontSize = 20.sp)
                                                }
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        q.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = FinanceInkPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        "• ${q.subtitle}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = FinanceInkMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 5..9: DISTINCT CATEGORY SECTIONS (Each starts fresh!)
            // =========================================================================
            val distinctCategories = listOf(
                CategorySectionMeta(FinanceSectionTab.WEALTH, "💼", ft.catInvestmentWealth, "• Portfolio  • Dividend  • XIRR  • Compare", FinanceToolCategory.INVESTMENT_WEALTH, Color(0xFFEDF8F2), Color(0xFFCAE9D7), Color(0xFF0F7652)),
                CategorySectionMeta(FinanceSectionTab.BANKING, "🏦", ft.catBankingCredit, "• Credit score  • Eligibility  • Prepayment  • Debt", FinanceToolCategory.BANKING_CREDIT, Color(0xFFEEF5FD), Color(0xFFCDE0F7), Color(0xFF285F9C)),
                CategorySectionMeta(FinanceSectionTab.ADVANCED, "🧠", ft.catAdvancedFinance, "• Net worth  • Real return  • Tax  • Wealth sim", FinanceToolCategory.ADVANCED_FINANCE, Color(0xFFF3EEFD), Color(0xFFDCD0F8), FinanceLavenderPrimary),
                CategorySectionMeta(FinanceSectionTab.LIVE_INFO, "🌐", ft.catLiveInfo, "• Nifty/Sensex  • Metals  • FX  • Crypto  • AMFI NAV", FinanceToolCategory.LIVE_INFO, Color(0xFFEAF7FA), Color(0xFFC2E7EE), Color(0xFF1F6E82)),
                CategorySectionMeta(FinanceSectionTab.AI_TOOLS, "🤖", ft.catAiTools, "• AI guidance  • Comparisons  • What-if simulations", FinanceToolCategory.AI_TOOLS, Color(0xFFFDF0F6), Color(0xFFF3CFE0), Color(0xFF9A3E68))
            )

            distinctCategories.forEach { meta ->
                if (showSection(meta.tab)) {
                    val tools = FinanceReferenceCatalog.allTools.filter { it.category == meta.category }
                    item(key = "cat_${meta.category.id}") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionStartBanner(
                                emoji = meta.emoji,
                                title = meta.title,
                                subtitle = meta.subtitle,
                                badge = "${tools.size} items",
                                tintBg = meta.tintBg,
                                borderTint = meta.borderTint,
                                showTopDivider = selectedSection == FinanceSectionTab.ALL
                            )
                            FinanceCategorySectionCard(
                                title = meta.title,
                                emoji = meta.emoji,
                                tools = tools,
                                accentBg = meta.tintBg,
                                accentBorder = meta.borderTint,
                                accentText = meta.accentText,
                                onOpenTool = onOpenTool
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 10: 🧮 FINANCE CALCULATORS (All sub-groups cleanly separated!)
            // =========================================================================
            if (showSection(FinanceSectionTab.CALCULATORS)) {
                item(key = "sec_calcs_header") {
                    SectionStartBanner(
                        emoji = "🧮",
                        title = ft.catCalculators,
                        subtitle = "• Stock  • Mutual Fund  • Banking  • Retail  • Converters",
                        badge = "8 groups",
                        tintBg = Color(0xFFFFF5EA),
                        borderTint = Color(0xFFF4DEC0),
                        showTopDivider = selectedSection == FinanceSectionTab.ALL
                    )
                }

                val calcGroups = listOf(
                    Triple("Stock Market Calculators", "📊", FinanceToolCategory.STOCK_CALC),
                    Triple("Mutual Fund Calculators", "📈", FinanceToolCategory.MUTUAL_FUND_CALC),
                    Triple("Banking Calculators", "🏛️", FinanceToolCategory.BANKING_CALC),
                    Triple("General Calculators", "🔢", FinanceToolCategory.GENERAL_CALC),
                    Triple("Personal Finance Calculators", "💰", FinanceToolCategory.PERSONAL_CALC),
                    Triple("Retirement Calculators", "🏖️", FinanceToolCategory.RETIREMENT_CALC),
                    Triple("Sales & Retail Calculators", "🏷️", FinanceToolCategory.SALES_RETAIL_CALC),
                    Triple("Unit & Currency Converters", "🔄", FinanceToolCategory.UNIT_CONVERTER)
                )
                calcGroups.forEachIndexed { idx, (title, emoji, category) ->
                    val tools = FinanceReferenceCatalog.allTools.filter { it.category == category }
                    val pastelBg = calcPastelBg(idx)
                    val pastelBorder = calcPastelBorder(idx)
                    val pastelText = calcPastelText(idx)
                    item(key = "calc_${category.id}") {
                        FinanceCategorySectionCard(
                            title = title,
                            emoji = emoji,
                            tools = tools,
                            accentBg = pastelBg,
                            accentBorder = pastelBorder,
                            accentText = pastelText,
                            onOpenTool = onOpenTool
                        )
                    }
                }
            }

            // Footer Disclaimer + Return to All button when inside a single section
            if (selectedSection != FinanceSectionTab.ALL) {
                item(key = "show_all_btn") {
                    OutlinedButton(
                        onClick = { onSelectSection(FinanceSectionTab.ALL) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("✨ View All Finance Sections")
                    }
                }
            }

            item(key = "footer") {
                Finance3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = FinanceSurfaceSoft,
                    elevation = 2.dp
                ) {
                    Text(
                        text = "⚠️ ${ft.disclaimerShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = FinanceInkMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

private data class QuickToolCardData(
    val route: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val tintBg: Color
)

private data class CategorySectionMeta(
    val tab: FinanceSectionTab,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val category: FinanceToolCategory,
    val tintBg: Color,
    val borderTint: Color,
    val accentText: Color
)

@Composable
private fun SectionStartBanner(
    emoji: String,
    title: String,
    subtitle: String,
    badge: String,
    tintBg: Color,
    borderTint: Color,
    showTopDivider: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showTopDivider) {
            HorizontalDivider(
                thickness = 1.5.dp,
                color = FinanceCardBorder.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = tintBg,
            border = BorderStroke(1.dp, borderTint)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 20.sp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FinanceInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = FinanceInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FinancePillBadge(
                    text = badge,
                    bgColor = Color.White,
                    textColor = FinanceLavenderPrimary
                )
            }
        }
    }
}

@Composable
private fun OverviewQuoteCard(
    symbolDef: MarketSymbolDef,
    state: FinanceSectionState<MarketQuote>,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Finance3DCard(
        modifier = modifier.testTag("overview_${symbolDef.symbol}"),
        borderColor = if (isSelected) FinanceLavenderPrimary else FinanceCardBorder,
        elevation = if (isSelected) 8.dp else 4.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "${symbolEmoji(symbolDef.symbol)} ${symbolDef.displayName}",
                style = MaterialTheme.typography.labelMedium,
                color = FinanceInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            when (state) {
                is FinanceSectionState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = FinanceLavenderPrimary
                    )
                    Text("Loading...", style = MaterialTheme.typography.labelSmall, color = FinanceInkMuted)
                }
                is FinanceSectionState.Error -> {
                    Text("Unavailable", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkMuted)
                    Text("• Tap Refresh", style = MaterialTheme.typography.labelSmall, color = FinanceLavenderPrimary)
                }
                is FinanceSectionState.Data -> {
                    val q = state.value
                    val pos = q.changePercent >= 0.0
                    Text(
                        text = CurrencyFormatter.format(q.price, q.currency, if (q.price < 1000) 2 else 0),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FinanceInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (pos) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
                            contentDescription = null,
                            tint = if (pos) FinancePositiveText else FinanceNegativeText,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${if (pos) "+" else ""}${InrFormatter.formatDecimal(q.changePercent, 2)}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (pos) FinancePositiveText else FinanceNegativeText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsItemRow(
    item: FinanceNewsItem,
    openLabel: String,
    onOpen: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FinancePillBadge("🏷️ ${item.categoryTag}")
            Text(
                text = "🕒 ${item.publishedLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = FinanceInkMuted
            )
        }
        Text(
            text = "▸ ${item.title}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = FinanceInkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (item.summary.isNotBlank()) {
            Text(
                text = "• ${item.summary}",
                style = MaterialTheme.typography.bodySmall,
                color = FinanceInkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🏢 ${item.source}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = FinanceLavenderPrimary
            )
            if (FinanceApiService.isSafeHttpsUrl(item.articleUrl)) {
                TextButton(
                    onClick = { onOpen(item.articleUrl) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(openLabel, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.size(3.dp))
                    Icon(
                        Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = openLabel,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceCategorySectionCard(
    title: String,
    emoji: String,
    tools: List<FinanceToolItem>,
    accentBg: Color,
    accentBorder: Color,
    accentText: Color,
    onOpenTool: (FinanceToolItem) -> Unit
) {
    Finance3DCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accentBorder
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 18.sp)
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = FinanceInkPrimary,
                    modifier = Modifier.weight(1f)
                )
                FinancePillBadge("${tools.size}", bgColor = accentBg, textColor = accentText)
            }
            HorizontalDivider(color = accentBorder.copy(alpha = 0.7f))
            tools.forEachIndexed { idx, tool ->
                if (idx > 0) {
                    HorizontalDivider(color = FinanceCardBorder.copy(alpha = 0.45f))
                }
                FinanceToolRow(
                    tool = tool,
                    accentColor = accentText,
                    onClick = { onOpenTool(tool) }
                )
            }
        }
    }
}

@Composable
private fun FinanceToolRow(
    tool: FinanceToolItem,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 11.dp)
            .testTag("finance_tool_${tool.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = toolEmoji(tool.id),
            fontSize = 16.sp
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = FinanceInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tool.badge.isNotBlank()) {
                    FinancePillBadge(text = tool.badge)
                }
            }
            Text(
                text = "• ${tool.subtitle}",
                style = MaterialTheme.typography.labelSmall,
                color = FinanceInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = "Open ${tool.title}",
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun symbolEmoji(symbol: String): String = when (symbol) {
    "^NSEI" -> "🇮🇳"
    "^BSESN" -> "🏛️"
    "GC=F" -> "🥇"
    "SI=F" -> "🥈"
    "^GSPC" -> "🇺🇸"
    "^IXIC" -> "💻"
    else -> "📈"
}

private fun toolEmoji(toolId: String): String = when {
    toolId.startsWith("portfolio") -> "💼"
    toolId.startsWith("dividend") -> "💸"
    toolId.startsWith("xirr") -> "📐"
    toolId.startsWith("capital_gains") -> "🧾"
    toolId.startsWith("investment_compare") -> "⚖️"
    toolId.startsWith("credit_score") -> "🏅"
    toolId.startsWith("credit_card") -> "💳"
    toolId.startsWith("loan_") -> "🏠"
    toolId.startsWith("balance_transfer") -> "🔁"
    toolId.startsWith("debt_") -> "📉"
    toolId.startsWith("overdraft") -> "⏱️"
    toolId.startsWith("net_worth") -> "🏦"
    toolId.startsWith("emergency") -> "🛟"
    toolId.startsWith("compound") -> "✨"
    toolId.startsWith("purchasing") -> "🛒"
    toolId.startsWith("real_return") -> "🎯"
    toolId.startsWith("tax_") -> "📋"
    toolId.startsWith("passive") -> "🌊"
    toolId.startsWith("wealth_") -> "🚀"
    toolId == "live_indices" -> "🇮🇳"
    toolId == "live_metals" -> "🥇"
    toolId == "live_fx" -> "💱"
    toolId == "live_crypto" -> "₿"
    toolId == "live_mf_nav" -> "📊"
    toolId.startsWith("live_") -> "🏛️"
    toolId.startsWith("ai_") -> "🤖"
    toolId.startsWith("stock_") -> "📈"
    toolId.startsWith("mf_") -> "🌱"
    toolId.startsWith("bank_") -> "🏦"
    toolId.startsWith("gen_") -> "🔢"
    toolId.startsWith("pers_") -> "💰"
    toolId.startsWith("ret_") -> "🏖️"
    toolId.startsWith("retail_") -> "🏷️"
    toolId == "unit_currency" -> "💱"
    toolId == "unit_gold" -> "🥇"
    toolId == "unit_area" -> "📐"
    toolId == "unit_length" -> "📏"
    else -> "📍"
}

private fun calcPastelBg(index: Int): Color = when (index % 4) {
    0 -> Color(0xFFF3EEFD)
    1 -> Color(0xFFEDF8F2)
    2 -> Color(0xFFEEF5FD)
    else -> Color(0xFFFFF5EA)
}

private fun calcPastelBorder(index: Int): Color = when (index % 4) {
    0 -> Color(0xFFDCD0F8)
    1 -> Color(0xFFCAE9D7)
    2 -> Color(0xFFCDE0F7)
    else -> Color(0xFFF4DEC0)
}

private fun calcPastelText(index: Int): Color = when (index % 4) {
    0 -> FinanceLavenderPrimary
    1 -> Color(0xFF0F7652)
    2 -> Color(0xFF285F9C)
    else -> Color(0xFF9C6018)
}

private fun formatShortTime(epochMs: Long): String {
    if (epochMs <= 0L) return "—"
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(epochMs))
}

package com.example.data.finance

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DataFreshness(val label: String) {
    LIVE("LIVE"),
    DELAYED("DELAYED"),
    HISTORICAL("HISTORICAL"),
    REFERENCE("REFERENCE")
}

enum class ChartRange(val label: String, val yahooRange: String, val yahooInterval: String, val coinGeckoDays: String) {
    ONE_DAY("1D", "1d", "5m", "1"),
    ONE_WEEK("1W", "5d", "30m", "7"),
    ONE_MONTH("1M", "1mo", "1d", "30"),
    SIX_MONTHS("6M", "6mo", "1d", "180"),
    ONE_YEAR("1Y", "1y", "1wk", "365"),
    MAX("MAX", "max", "1mo", "max")
}

sealed interface FinanceFetchState<out T> {
    data object Idle : FinanceFetchState<Nothing>
    data object Loading : FinanceFetchState<Nothing>
    data class Success<T>(val data: T, val isFromCache: Boolean = false) : FinanceFetchState<T>
    data class Error(val message: String, val cached: Nothing? = null) : FinanceFetchState<Nothing>
}

data class MarketSeriesPoint(
    val timestampMs: Long,
    val value: Double,
    val label: String = ""
)

data class MarketQuote(
    val symbol: String,
    val displayName: String,
    val currency: String,
    val price: Double,
    val previousClose: Double,
    val change: Double,
    val changePercent: Double,
    val source: String,
    val freshness: DataFreshness,
    val updatedAtMs: Long,
    val unitLabel: String = "",
    val series: List<MarketSeriesPoint> = emptyList(),
    val range: ChartRange = ChartRange.ONE_MONTH
)

data class FxRatesSnapshot(
    val baseCurrency: String,
    val rates: Map<String, Double>,
    val source: String,
    val freshness: DataFreshness,
    val updatedAtMs: Long,
    val sourceDate: String
)

data class CryptoQuote(
    val id: String,
    val symbol: String,
    val name: String,
    val currency: String,
    val price: Double,
    val change24hPct: Double,
    val source: String,
    val updatedAtMs: Long
)

data class MutualFundSearchResult(
    val schemeCode: String,
    val schemeName: String
)

data class MutualFundNavSnapshot(
    val schemeCode: String,
    val schemeName: String,
    val fundHouse: String,
    val schemeCategory: String,
    val latestNav: Double,
    val latestDate: String,
    val history: List<MarketSeriesPoint>,
    val source: String = "AMFI India (via mfapi.in)",
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class FinanceNewsItem(
    val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val categoryTag: String,
    val publishedLabel: String,
    val publishedAtMs: Long,
    val articleUrl: String
)

data class OfficialRateItem(
    val id: String,
    val category: String,
    val name: String,
    val rateLabel: String,
    val effectiveDate: String,
    val note: String,
    val sourceName: String,
    val sourceUrl: String,
    val freshness: DataFreshness = DataFreshness.REFERENCE
)

data class FinanceCalendarEvent(
    val id: String,
    val title: String,
    val dateLabel: String,
    val category: String,
    val description: String,
    val sourceUrl: String
)

data class DailyLearningConcept(
    val id: Int,
    val title: String,
    val category: String,
    val shortSummary: String,
    val simpleExample: String,
    val keyTakeaway: String
)

// Persistent Finance User Records (Firestore when signed in, GuestLocalStore when guest)

@Keep
@IgnoreExtraProperties
data class PortfolioHolding(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val name: String = "",
    val assetType: String = "STOCK", // STOCK, MUTUAL_FUND, ETF, GOLD, FD, CRYPTO
    val quantity: Double = 0.0,
    val avgBuyPrice: Double = 0.0,
    val currency: String = "INR",
    val currentPrice: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PriceAlertItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val label: String = "",
    val assetType: String = "INDEX", // INDEX, STOCK, GOLD, SILVER, FX, CRYPTO
    val condition: String = "ABOVE", // ABOVE, BELOW
    val targetPrice: Double = 0.0,
    val currency: String = "INR",
    val isActive: Boolean = true,
    val lastTriggeredAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NetWorthEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val kind: String = "ASSET", // ASSET or LIABILITY
    val category: String = "Cash & Bank",
    val amount: Double = 0.0,
    val currency: String = "INR",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class FinanceToolCategory(val id: String) {
    INVESTMENT_WEALTH("investment_wealth"),
    BANKING_CREDIT("banking_credit"),
    ADVANCED_FINANCE("advanced_finance"),
    LIVE_INFO("live_info"),
    AI_TOOLS("ai_tools"),
    STOCK_CALC("stock_calc"),
    MUTUAL_FUND_CALC("mutual_fund_calc"),
    BANKING_CALC("banking_calc"),
    GENERAL_CALC("general_calc"),
    PERSONAL_CALC("personal_calc"),
    RETIREMENT_CALC("retirement_calc"),
    SALES_RETAIL_CALC("sales_retail_calc"),
    UNIT_CONVERTER("unit_converter")
}

data class FinanceToolItem(
    val id: String,
    val category: FinanceToolCategory,
    val title: String,
    val subtitle: String,
    val badge: String = ""
)

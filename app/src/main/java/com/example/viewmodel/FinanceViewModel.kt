package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DecidelyRepository
import com.example.data.GuestLocalStore
import com.example.data.finance.ChartRange
import com.example.data.finance.CryptoQuote
import com.example.data.finance.FinanceApiService
import com.example.data.finance.FinanceCacheStore
import com.example.data.finance.FinanceNewsItem
import com.example.data.finance.FxRatesSnapshot
import com.example.data.finance.MarketQuote
import com.example.data.finance.MutualFundNavSnapshot
import com.example.data.finance.MutualFundSearchResult
import com.example.data.finance.NetWorthEntry
import com.example.data.finance.PortfolioHolding
import com.example.data.finance.PriceAlertItem
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface FinanceSectionState<out T> {
    data object Loading : FinanceSectionState<Nothing>
    data class Data<T>(val value: T, val isCached: Boolean = false, val note: String? = null) : FinanceSectionState<T>
    data class Error(val message: String) : FinanceSectionState<Nothing>
}

data class MarketSymbolDef(
    val symbol: String,
    val displayName: String,
    val unitLabel: String = ""
)

object FinanceSymbols {
    val NIFTY_50 = MarketSymbolDef("^NSEI", "Nifty 50")
    val SENSEX = MarketSymbolDef("^BSESN", "Sensex")
    val GOLD = MarketSymbolDef("GC=F", "Gold Futures", "USD / oz")
    val SILVER = MarketSymbolDef("SI=F", "Silver Futures", "USD / oz")
    val SP500 = MarketSymbolDef("^GSPC", "S&P 500")
    val NASDAQ = MarketSymbolDef("^IXIC", "NASDAQ")

    val featured = listOf(NIFTY_50, SENSEX, GOLD, SILVER, SP500, NASDAQ)
}

class FinanceViewModel(
    private val repository: DecidelyRepository?,
    private val guestStore: GuestLocalStore?,
    private val cacheStore: FinanceCacheStore?
) : ViewModel() {

    val isGuestMode: Boolean = repository == null

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    // Active market chart symbol + range
    private val _activeSymbol = MutableStateFlow(FinanceSymbols.NIFTY_50)
    val activeSymbol: StateFlow<MarketSymbolDef> = _activeSymbol.asStateFlow()

    private val _activeRange = MutableStateFlow(ChartRange.ONE_MONTH)
    val activeRange: StateFlow<ChartRange> = _activeRange.asStateFlow()

    private val _activeChartState = MutableStateFlow<FinanceSectionState<MarketQuote>>(FinanceSectionState.Loading)
    val activeChartState: StateFlow<FinanceSectionState<MarketQuote>> = _activeChartState.asStateFlow()

    private val _overviewQuotes = MutableStateFlow<Map<String, FinanceSectionState<MarketQuote>>>(emptyMap())
    val overviewQuotes: StateFlow<Map<String, FinanceSectionState<MarketQuote>>> = _overviewQuotes.asStateFlow()

    private val _fxState = MutableStateFlow<FinanceSectionState<FxRatesSnapshot>>(FinanceSectionState.Loading)
    val fxState: StateFlow<FinanceSectionState<FxRatesSnapshot>> = _fxState.asStateFlow()

    private val _cryptoState = MutableStateFlow<FinanceSectionState<List<CryptoQuote>>>(FinanceSectionState.Loading)
    val cryptoState: StateFlow<FinanceSectionState<List<CryptoQuote>>> = _cryptoState.asStateFlow()

    private val _newsState = MutableStateFlow<FinanceSectionState<List<FinanceNewsItem>>>(FinanceSectionState.Loading)
    val newsState: StateFlow<FinanceSectionState<List<FinanceNewsItem>>> = _newsState.asStateFlow()

    private val _mfSearchResults = MutableStateFlow<List<MutualFundSearchResult>>(emptyList())
    val mfSearchResults: StateFlow<List<MutualFundSearchResult>> = _mfSearchResults.asStateFlow()

    private val _mfSearching = MutableStateFlow(false)
    val mfSearching: StateFlow<Boolean> = _mfSearching.asStateFlow()

    private val _mfNavState = MutableStateFlow<FinanceSectionState<MutualFundNavSnapshot>?>(null)
    val mfNavState: StateFlow<FinanceSectionState<MutualFundNavSnapshot>?> = _mfNavState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _lastRefreshMs = MutableStateFlow(0L)
    val lastRefreshMs: StateFlow<Long> = _lastRefreshMs.asStateFlow()

    // Trackers (GuestLocalStore when guest, Firestore when signed in)
    private val _guestPortfolio = MutableStateFlow(
        if (repository == null) guestStore?.loadSnapshot()?.portfolio.orEmpty() else emptyList()
    )
    private val _guestAlerts = MutableStateFlow(
        if (repository == null) guestStore?.loadSnapshot()?.priceAlerts.orEmpty() else emptyList()
    )
    private val _guestNetWorth = MutableStateFlow(
        if (repository == null) guestStore?.loadSnapshot()?.netWorth.orEmpty() else emptyList()
    )

    val portfolio: StateFlow<List<PortfolioHolding>> = if (repository == null) {
        _guestPortfolio.asStateFlow()
    } else {
        repository.observePortfolio()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    }

    val priceAlerts: StateFlow<List<PriceAlertItem>> = if (repository == null) {
        _guestAlerts.asStateFlow()
    } else {
        repository.observePriceAlerts()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    }

    val netWorth: StateFlow<List<NetWorthEntry>> = if (repository == null) {
        _guestNetWorth.asStateFlow()
    } else {
        repository.observeNetWorth()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    }

    init {
        seedFromCache()
        refreshAll(silent = false)
        // Auto-refresh overview every 3 minutes while ViewModel is alive
        viewModelScope.launch {
            while (true) {
                delay(180_000L)
                refreshAll(silent = true)
            }
        }
    }

    private fun seedFromCache() {
        val store = cacheStore ?: return
        val cachedQuotes = mutableMapOf<String, FinanceSectionState<MarketQuote>>()
        FinanceSymbols.featured.take(4).forEach { def ->
            store.loadQuote(def.symbol, ChartRange.ONE_DAY)?.let {
                cachedQuotes[def.symbol] = FinanceSectionState.Data(it, isCached = true)
            }
        }
        if (cachedQuotes.isNotEmpty()) _overviewQuotes.value = cachedQuotes

        store.loadQuote(_activeSymbol.value.symbol, _activeRange.value)?.let {
            _activeChartState.value = FinanceSectionState.Data(it, isCached = true)
        }
        store.loadFx("INR")?.let {
            _fxState.value = FinanceSectionState.Data(it, isCached = true)
        }
        val cachedNews = store.loadNews()
        if (cachedNews.isNotEmpty()) {
            _newsState.value = FinanceSectionState.Data(cachedNews, isCached = true)
        }
    }

    fun selectMarketChart(symbolDef: MarketSymbolDef, range: ChartRange = _activeRange.value) {
        _activeSymbol.value = symbolDef
        _activeRange.value = range
        val cached = cacheStore?.loadQuote(symbolDef.symbol, range)
        _activeChartState.value = if (cached != null) {
            FinanceSectionState.Data(cached, isCached = true)
        } else {
            FinanceSectionState.Loading
        }
        viewModelScope.launch {
            FinanceApiService.fetchMarketQuote(symbolDef.symbol, symbolDef.displayName, range, symbolDef.unitLabel)
                .onSuccess { quote ->
                    cacheStore?.saveQuote(quote)
                    _activeChartState.value = FinanceSectionState.Data(quote, isCached = false)
                    checkPriceAlerts(quote.symbol, quote.price)
                }
                .onFailure {
                    if (cached == null) {
                        _activeChartState.value = FinanceSectionState.Error(
                            "Unable to load live chart for ${symbolDef.displayName}. Check internet and tap Refresh."
                        )
                    }
                }
        }
    }

    fun selectChartRange(range: ChartRange) {
        selectMarketChart(_activeSymbol.value, range)
    }

    fun refreshAll(silent: Boolean = false, cryptoCurrency: String = "INR") {
        if (!silent) _isRefreshing.value = true
        viewModelScope.launch {
            val overviewTargets = FinanceSymbols.featured.take(4)
            val job1 = launch {
                overviewTargets.forEach { def ->
                    FinanceApiService.fetchMarketQuote(def.symbol, def.displayName, ChartRange.ONE_DAY, def.unitLabel)
                        .onSuccess { q ->
                            cacheStore?.saveQuote(q)
                            _overviewQuotes.value = _overviewQuotes.value + (def.symbol to FinanceSectionState.Data(q, isCached = false))
                            checkPriceAlerts(q.symbol, q.price)
                        }
                        .onFailure {
                            if (_overviewQuotes.value[def.symbol] == null) {
                                _overviewQuotes.value = _overviewQuotes.value + (
                                    def.symbol to FinanceSectionState.Error("Unavailable")
                                )
                            }
                        }
                }
            }
            val job2 = launch {
                val curSym = _activeSymbol.value
                val curRange = _activeRange.value
                FinanceApiService.fetchMarketQuote(curSym.symbol, curSym.displayName, curRange, curSym.unitLabel)
                    .onSuccess { q ->
                        cacheStore?.saveQuote(q)
                        _activeChartState.value = FinanceSectionState.Data(q, isCached = false)
                    }
                    .onFailure {
                        if (_activeChartState.value is FinanceSectionState.Loading) {
                            _activeChartState.value = FinanceSectionState.Error("Live market feed unavailable right now.")
                        }
                    }
            }
            val job3 = launch {
                FinanceApiService.fetchFxRates("INR")
                    .onSuccess { fx ->
                        cacheStore?.saveFx(fx)
                        _fxState.value = FinanceSectionState.Data(fx, isCached = false)
                    }
                    .onFailure {
                        if (_fxState.value is FinanceSectionState.Loading) {
                            _fxState.value = FinanceSectionState.Error("Currency rates unavailable right now.")
                        }
                    }
            }
            val job4 = launch {
                FinanceApiService.fetchCryptoQuotes(cryptoCurrency)
                    .onSuccess { list ->
                        _cryptoState.value = FinanceSectionState.Data(list, isCached = false)
                    }
                    .onFailure {
                        if (_cryptoState.value is FinanceSectionState.Loading) {
                            _cryptoState.value = FinanceSectionState.Error("Crypto feed rate-limited or offline. Tap Refresh.")
                        }
                    }
            }
            val job5 = launch {
                FinanceApiService.fetchFinanceNews()
                    .onSuccess { items ->
                        cacheStore?.saveNews(items)
                        _newsState.value = FinanceSectionState.Data(items, isCached = false)
                    }
                    .onFailure {
                        if (_newsState.value is FinanceSectionState.Loading) {
                            _newsState.value = FinanceSectionState.Error("Finance news feeds unavailable. Tap Refresh.")
                        }
                    }
            }
            job1.join(); job2.join(); job3.join(); job4.join(); job5.join()
            _lastRefreshMs.value = System.currentTimeMillis()
            _isRefreshing.value = false
        }
    }

    fun searchMutualFunds(query: String) {
        if (query.trim().length < 2) {
            _mfSearchResults.value = emptyList()
            return
        }
        _mfSearching.value = true
        viewModelScope.launch {
            FinanceApiService.searchMutualFunds(query)
                .onSuccess { _mfSearchResults.value = it }
                .onFailure { _toast.tryEmit("Unable to search AMFI mutual funds right now.") }
            _mfSearching.value = false
        }
    }

    fun loadMutualFundNav(schemeCode: String) {
        _mfNavState.value = FinanceSectionState.Loading
        viewModelScope.launch {
            FinanceApiService.fetchMutualFundNav(schemeCode)
                .onSuccess { _mfNavState.value = FinanceSectionState.Data(it) }
                .onFailure { _mfNavState.value = FinanceSectionState.Error("Could not fetch AMFI NAV for scheme $schemeCode.") }
        }
    }

    // ---- Portfolio CRUD ----
    fun addPortfolioHolding(holding: PortfolioHolding) {
        if (repository == null) {
            val saved = holding.copy(id = holding.id.ifBlank { UUID.randomUUID().toString() }, updatedAt = Timestamp.now())
            _guestPortfolio.value = listOf(saved) + _guestPortfolio.value.filterNot { it.id == saved.id }
            persistGuestFinance()
            _toast.tryEmit("Holding saved locally")
            return
        }
        viewModelScope.launch {
            repository.upsertPortfolioHolding(holding)
                .onSuccess { _toast.tryEmit("Holding saved") }
                .onFailure { _toast.tryEmit("Failed to save holding") }
        }
    }

    fun deletePortfolioHolding(id: String) {
        if (repository == null) {
            _guestPortfolio.value = _guestPortfolio.value.filterNot { it.id == id }
            persistGuestFinance()
            return
        }
        viewModelScope.launch {
            repository.deletePortfolioHolding(id)
                .onFailure { _toast.tryEmit("Failed to delete holding") }
        }
    }

    // ---- Price Alerts CRUD ----
    fun addPriceAlert(alert: PriceAlertItem) {
        if (repository == null) {
            val saved = alert.copy(id = alert.id.ifBlank { UUID.randomUUID().toString() }, createdAt = Timestamp.now())
            _guestAlerts.value = listOf(saved) + _guestAlerts.value.filterNot { it.id == saved.id }
            persistGuestFinance()
            _toast.tryEmit("Price alert saved locally")
            return
        }
        viewModelScope.launch {
            repository.upsertPriceAlert(alert)
                .onSuccess { _toast.tryEmit("Price alert saved") }
                .onFailure { _toast.tryEmit("Failed to save price alert") }
        }
    }

    fun deletePriceAlert(id: String) {
        if (repository == null) {
            _guestAlerts.value = _guestAlerts.value.filterNot { it.id == id }
            persistGuestFinance()
            return
        }
        viewModelScope.launch {
            repository.deletePriceAlert(id)
                .onFailure { _toast.tryEmit("Failed to delete alert") }
        }
    }

    private fun checkPriceAlerts(symbol: String, livePrice: Double) {
        val list = if (repository == null) _guestAlerts.value else priceAlerts.value
        val matched = list.filter { alert ->
            alert.isActive && alert.symbol.equals(symbol, ignoreCase = true) && (
                (alert.condition == "ABOVE" && livePrice >= alert.targetPrice) ||
                    (alert.condition == "BELOW" && livePrice <= alert.targetPrice)
                )
        }
        if (matched.isNotEmpty()) {
            matched.forEach { a ->
                Log.i("FinanceAlerts", "Price alert triggered for ${a.symbol}")
                val updated = a.copy(lastTriggeredAtMs = System.currentTimeMillis())
                if (repository == null) {
                    _guestAlerts.value = _guestAlerts.value.map { if (it.id == a.id) updated else it }
                    persistGuestFinance()
                } else {
                    viewModelScope.launch { repository.upsertPriceAlert(updated) }
                }
                _toast.tryEmit("Alert hit: ${a.label} (${a.condition} ${a.targetPrice})")
            }
        }
    }

    // ---- Net Worth CRUD ----
    fun addNetWorthEntry(entry: NetWorthEntry) {
        if (repository == null) {
            val saved = entry.copy(id = entry.id.ifBlank { UUID.randomUUID().toString() }, updatedAt = Timestamp.now())
            _guestNetWorth.value = listOf(saved) + _guestNetWorth.value.filterNot { it.id == saved.id }
            persistGuestFinance()
            _toast.tryEmit("Entry saved locally")
            return
        }
        viewModelScope.launch {
            repository.upsertNetWorthEntry(entry)
                .onSuccess { _toast.tryEmit("Net worth entry saved") }
                .onFailure { _toast.tryEmit("Failed to save entry") }
        }
    }

    fun deleteNetWorthEntry(id: String) {
        if (repository == null) {
            _guestNetWorth.value = _guestNetWorth.value.filterNot { it.id == id }
            persistGuestFinance()
            return
        }
        viewModelScope.launch {
            repository.deleteNetWorthEntry(id)
                .onFailure { _toast.tryEmit("Failed to delete entry") }
        }
    }

    private fun persistGuestFinance() {
        val store = guestStore ?: return
        val current = store.loadSnapshot()
        store.saveSnapshot(
            current.copy(
                portfolio = _guestPortfolio.value,
                priceAlerts = _guestAlerts.value,
                netWorth = _guestNetWorth.value
            )
        )
    }
}

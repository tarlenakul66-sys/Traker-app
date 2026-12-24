package com.example.data.finance

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.StringReader
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

/**
 * Pure HTTPS finance data client using official / public reliable feeds with ZERO API keys
 * and ZERO new Gradle dependencies. Never invents fake live prices on failure.
 */
object FinanceApiService {

    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 10_000
    private const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024 // 2 MB cap
    private const val USER_AGENT = "DECIDELY-Android/1.0"

    fun isSafeHttpsUrl(raw: String?): Boolean {
        if (raw.isNullOrBlank()) return false
        return try {
            val u = URL(raw.trim())
            u.protocol.equals("https", ignoreCase = true) && !u.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun httpGet(urlString: String): Result<String> = withContext(Dispatchers.IO) {
        if (!isSafeHttpsUrl(urlString)) {
            return@withContext Result.failure(IllegalArgumentException("Only HTTPS URLs are allowed."))
        }
        var conn: HttpsURLConnection? = null
        try {
            val url = URL(urlString)
            conn = (url.openConnection() as? HttpsURLConnection)
                ?: return@withContext Result.failure(IllegalStateException("HTTPS connection unavailable."))
            conn.requestMethod = "GET"
            conn.connectTimeout = CONNECT_TIMEOUT_MS
            conn.readTimeout = READ_TIMEOUT_MS
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", USER_AGENT)
            conn.setRequestProperty("Accept", "application/json, application/xml, text/xml, */*")

            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP $code from ${url.host}"))
            }
            val body = BufferedInputStream(conn.inputStream).use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val n = input.read(buf)
                    if (n == -1) break
                    total += n
                    if (total > MAX_RESPONSE_BYTES) {
                        return@withContext Result.failure(IllegalStateException("Response too large"))
                    }
                    out.write(buf, 0, n)
                }
                out.toString(Charsets.UTF_8.name())
            }
            Result.success(body)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    // ---- 1. Foreign Exchange Rates (open.er-api.com — broad global coverage) ----
    suspend fun fetchFxRates(baseCurrency: String = "INR"): Result<FxRatesSnapshot> {
        val base = baseCurrency.trim().uppercase(Locale.US).ifBlank { "INR" }
        val url = "https://open.er-api.com/v6/latest/${URLEncoder.encode(base, "UTF-8")}"
        return httpGet(url).mapCatching { parseFxRatesJson(it, base) }
    }

    internal fun parseFxRatesJson(json: String, fallbackBase: String = "INR"): FxRatesSnapshot {
        val root = JSONObject(json)
        val result = root.optString("result", "")
        require(result.equals("success", ignoreCase = true) || root.has("rates")) {
            "Invalid FX response"
        }
        val base = root.optString("base_code", fallbackBase).uppercase(Locale.US)
        val ratesObj = root.getJSONObject("rates")
        val map = mutableMapOf<String, Double>()
        val keys = ratesObj.keys()
        while (keys.hasNext()) {
            val k = keys.next().uppercase(Locale.US)
            val v = ratesObj.optDouble(k, Double.NaN)
            if (v.isFinite() && v > 0.0) {
                map[k] = v
            }
        }
        require(map.isNotEmpty()) { "Empty FX rates" }
        val sourceDate = root.optString("time_last_update_utc", "").take(25)
            .ifBlank { SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()) }
        return FxRatesSnapshot(
            baseCurrency = base,
            rates = map,
            source = "ExchangeRate-API (Open Access)",
            freshness = DataFreshness.DELAYED,
            updatedAtMs = System.currentTimeMillis(),
            sourceDate = sourceDate
        )
    }

    // ---- 2. Market Quote & Chart (Indices, Stocks, Gold, Silver via Yahoo chart JSON) ----
    suspend fun fetchMarketQuote(
        symbol: String,
        displayName: String,
        range: ChartRange = ChartRange.ONE_MONTH,
        unitLabel: String = ""
    ): Result<MarketQuote> {
        val encoded = URLEncoder.encode(symbol.trim(), "UTF-8")
        val url = "https://query1.finance.yahoo.com/v8/finance/chart/$encoded?range=${range.yahooRange}&interval=${range.yahooInterval}"
        return httpGet(url).mapCatching {
            parseYahooChartJson(it, symbol, displayName, range, unitLabel)
        }
    }

    internal fun parseYahooChartJson(
        json: String,
        fallbackSymbol: String,
        displayName: String,
        range: ChartRange,
        unitLabel: String = ""
    ): MarketQuote {
        val root = JSONObject(json)
        val chart = root.getJSONObject("chart")
        val results = chart.optJSONArray("result")
            ?: throw IllegalStateException("No market data found for $fallbackSymbol")
        if (results.length() == 0) throw IllegalStateException("Empty market result for $fallbackSymbol")

        val first = results.getJSONObject(0)
        val meta = first.getJSONObject("meta")
        val currency = meta.optString("currency", "INR").uppercase(Locale.US)
        val price = meta.optDouble("regularMarketPrice", Double.NaN)
        val prevClose = meta.optDouble("chartPreviousClose", meta.optDouble("previousClose", price))
        require(price.isFinite() && price > 0.0) { "Invalid market price for $fallbackSymbol" }

        val timestamps = first.optJSONArray("timestamp")
        val quoteObj = first.optJSONObject("indicators")
            ?.optJSONArray("quote")
            ?.optJSONObject(0)
        val closes = quoteObj?.optJSONArray("close")

        val points = mutableListOf<MarketSeriesPoint>()
        if (timestamps != null && closes != null) {
            val len = minOf(timestamps.length(), closes.length())
            val dateFmt = if (range == ChartRange.ONE_DAY) {
                SimpleDateFormat("HH:mm", Locale.US)
            } else {
                SimpleDateFormat("dd MMM", Locale.US)
            }
            for (i in 0 until len) {
                val closeVal = closes.optDouble(i, Double.NaN)
                val tsSec = timestamps.optLong(i, 0L)
                if (closeVal.isFinite() && closeVal > 0.0 && tsSec > 0L) {
                    val ms = tsSec * 1000L
                    points.add(MarketSeriesPoint(ms, closeVal, dateFmt.format(Date(ms))))
                }
            }
        }
        val safePrev = if (prevClose.isFinite() && prevClose > 0.0) prevClose else price
        val change = price - safePrev
        val changePct = if (safePrev > 0.0) (change / safePrev) * 100.0 else 0.0
        val exchangeName = meta.optString("exchangeName", "Market Feed")

        return MarketQuote(
            symbol = meta.optString("symbol", fallbackSymbol),
            displayName = displayName,
            currency = currency,
            price = price,
            previousClose = safePrev,
            change = change,
            changePercent = changePct,
            source = "Yahoo Finance ($exchangeName — indicative)",
            freshness = if (range == ChartRange.ONE_DAY) DataFreshness.DELAYED else DataFreshness.HISTORICAL,
            updatedAtMs = System.currentTimeMillis(),
            unitLabel = unitLabel,
            series = points,
            range = range
        )
    }

    // ---- 3. Cryptocurrency Prices (CoinGecko public API) ----
    suspend fun fetchCryptoQuotes(vsCurrency: String = "INR"): Result<List<CryptoQuote>> {
        val vs = vsCurrency.trim().lowercase(Locale.US).ifBlank { "inr" }
        val url = "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,solana,binancecoin&vs_currencies=${URLEncoder.encode(vs, "UTF-8")}&include_24hr_change=true"
        return httpGet(url).mapCatching { parseCoinGeckoJson(it, vs) }
    }

    internal fun parseCoinGeckoJson(json: String, vsCurrency: String): List<CryptoQuote> {
        val root = JSONObject(json)
        val vs = vsCurrency.lowercase(Locale.US)
        val upper = vsCurrency.uppercase(Locale.US)
        val catalog = listOf(
            Triple("bitcoin", "BTC", "Bitcoin"),
            Triple("ethereum", "ETH", "Ethereum"),
            Triple("solana", "SOL", "Solana"),
            Triple("binancecoin", "BNB", "BNB")
        )
        val now = System.currentTimeMillis()
        val list = mutableListOf<CryptoQuote>()
        for ((id, sym, name) in catalog) {
            val obj = root.optJSONObject(id) ?: continue
            val price = obj.optDouble(vs, Double.NaN)
            if (!price.isFinite() || price <= 0.0) continue
            val change = obj.optDouble("${vs}_24h_change", 0.0).takeIf { it.isFinite() } ?: 0.0
            list.add(
                CryptoQuote(
                    id = id,
                    symbol = sym,
                    name = name,
                    currency = upper,
                    price = price,
                    change24hPct = change,
                    source = "CoinGecko",
                    updatedAtMs = now
                )
            )
        }
        require(list.isNotEmpty()) { "No crypto quotes returned" }
        return list
    }

    // ---- 4. AMFI Mutual Fund NAV (api.mfapi.in) ----
    suspend fun searchMutualFunds(query: String): Result<List<MutualFundSearchResult>> {
        val clean = query.trim()
        if (clean.length < 2) return Result.success(emptyList())
        val url = "https://api.mfapi.in/mf/search?q=${URLEncoder.encode(clean, "UTF-8")}"
        return httpGet(url).mapCatching { parseMfSearchJson(it) }
    }

    internal fun parseMfSearchJson(json: String): List<MutualFundSearchResult> {
        val arr = JSONArray(json)
        val list = mutableListOf<MutualFundSearchResult>()
        for (i in 0 until minOf(arr.length(), 25)) {
            val obj = arr.optJSONObject(i) ?: continue
            val code = obj.optString("schemeCode", "").trim()
            val name = obj.optString("schemeName", "").trim()
            if (code.isNotEmpty() && name.isNotEmpty()) {
                list.add(MutualFundSearchResult(code, name))
            }
        }
        return list
    }

    suspend fun fetchMutualFundNav(schemeCode: String): Result<MutualFundNavSnapshot> {
        val safeCode = schemeCode.trim().filter { it.isDigit() }
        if (safeCode.isEmpty()) return Result.failure(IllegalArgumentException("Invalid scheme code"))
        val url = "https://api.mfapi.in/mf/$safeCode"
        return httpGet(url).mapCatching { parseMfNavJson(it, safeCode) }
    }

    internal fun parseMfNavJson(json: String, fallbackCode: String): MutualFundNavSnapshot {
        val root = JSONObject(json)
        val meta = root.optJSONObject("meta")
        val data = root.optJSONArray("data") ?: throw IllegalStateException("No NAV data")
        require(data.length() > 0) { "Empty NAV history" }

        val first = data.getJSONObject(0)
        val latestNav = first.optString("nav", "0").toDoubleOrNull()
            ?: throw IllegalStateException("Invalid NAV value")
        val latestDate = first.optString("date", "")
        val dateParser = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        val labelFmt = SimpleDateFormat("dd MMM", Locale.US)

        val history = mutableListOf<MarketSeriesPoint>()
        val limit = minOf(data.length(), 90)
        for (i in (limit - 1) downTo 0) {
            val row = data.optJSONObject(i) ?: continue
            val v = row.optString("nav", "").toDoubleOrNull() ?: continue
            val dStr = row.optString("date", "")
            val ms = try { dateParser.parse(dStr)?.time ?: 0L } catch (_: Exception) { 0L }
            val lbl = if (ms > 0L) labelFmt.format(Date(ms)) else dStr
            history.add(MarketSeriesPoint(ms, v, lbl))
        }

        return MutualFundNavSnapshot(
            schemeCode = meta?.optString("scheme_code", fallbackCode) ?: fallbackCode,
            schemeName = meta?.optString("scheme_name", "Mutual Fund $fallbackCode") ?: "Mutual Fund $fallbackCode",
            fundHouse = meta?.optString("fund_house", "").orEmpty(),
            schemeCategory = meta?.optString("scheme_category", "").orEmpty(),
            latestNav = latestNav,
            latestDate = latestDate,
            history = history
        )
    }

    // ---- 5. Finance News RSS (Strictly verified finance feeds, HTTPS links only) ----
    suspend fun fetchFinanceNews(): Result<List<FinanceNewsItem>> = withContext(Dispatchers.IO) {
        val feeds = listOf(
            Triple("https://www.rbi.org.in/pressreleases_rss.xml", "RBI India", "RBI / Policy"),
            Triple("https://economictimes.indiatimes.com/markets/rssfeeds/1977021501.cms", "Economic Times Markets", "Markets"),
            Triple("https://economictimes.indiatimes.com/wealth/rssfeeds/837555174.cms", "ET Wealth", "Personal Finance")
        )
        val collected = mutableListOf<FinanceNewsItem>()
        var lastError: Throwable? = null
        for ((url, sourceName, tag) in feeds) {
            httpGet(url).onSuccess { xml ->
                collected.addAll(parseRssXml(xml, sourceName, tag))
            }.onFailure { lastError = it }
        }
        val distinct = collected
            .filter { isSafeHttpsUrl(it.articleUrl) && it.title.isNotBlank() }
            .distinctBy { it.title.lowercase(Locale.US) }
            .sortedByDescending { it.publishedAtMs }
            .take(25)
        if (distinct.isNotEmpty()) Result.success(distinct)
        else Result.failure(lastError ?: IllegalStateException("Finance news feeds unavailable"))
    }

    internal fun parseRssXml(xml: String, sourceName: String, categoryTag: String): List<FinanceNewsItem> {
        val items = mutableListOf<FinanceNewsItem>()
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xml))
            var insideItem = false
            var tagName = ""
            var title = ""
            var link = ""
            var desc = ""
            var pubDate = ""

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        tagName = parser.name.orEmpty().lowercase(Locale.US)
                        if (tagName == "item" || tagName == "entry") {
                            insideItem = true
                            title = ""; link = ""; desc = ""; pubDate = ""
                        } else if (insideItem && tagName == "link") {
                            val href = parser.getAttributeValue(null, "href")
                            if (!href.isNullOrBlank()) link = href.trim()
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            val text = parser.text.orEmpty()
                            when (tagName) {
                                "title" -> title += text
                                "link" -> if (link.isBlank()) link += text
                                "description", "summary" -> desc += text
                                "pubdate", "updated", "published" -> pubDate += text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val endTag = parser.name.orEmpty().lowercase(Locale.US)
                        if (insideItem && (endTag == "item" || endTag == "entry")) {
                            val cleanTitle = stripHtml(title).trim()
                            val cleanLink = link.trim()
                            val cleanDesc = stripHtml(desc).trim().take(180)
                            val ms = parseRssDateMs(pubDate.trim())
                            val pubLabel = if (ms > 0L) {
                                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(ms))
                            } else pubDate.trim().take(24)
                            if (cleanTitle.isNotEmpty() && isSafeHttpsUrl(cleanLink)) {
                                items.add(
                                    FinanceNewsItem(
                                        id = "${sourceName}_${cleanTitle.hashCode()}",
                                        title = cleanTitle,
                                        summary = cleanDesc,
                                        source = sourceName,
                                        categoryTag = categoryTag,
                                        publishedLabel = pubLabel.ifBlank { "Recent" },
                                        publishedAtMs = ms,
                                        articleUrl = cleanLink
                                    )
                                )
                            }
                            insideItem = false
                        }
                        tagName = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
            // Return whatever valid items were parsed before error
        }
        return items
    }

    private fun stripHtml(raw: String): String =
        raw.replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")

    private fun parseRssDateMs(raw: String): Long {
        if (raw.isBlank()) return 0L
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "dd MMM yyyy"
        )
        for (p in patterns) {
            try {
                val d = SimpleDateFormat(p, Locale.US).parse(raw)
                if (d != null) return d.time
            } catch (_: Exception) {}
        }
        return 0L
    }
}

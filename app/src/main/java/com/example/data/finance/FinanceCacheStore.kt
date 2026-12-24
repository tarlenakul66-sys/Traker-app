package com.example.data.finance

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local cache storing ONLY real previously fetched API responses with timestamps and source names.
 * Never seeds fake market prices.
 */
class FinanceCacheStore(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun saveFx(snapshot: FxRatesSnapshot) {
        val obj = JSONObject().apply {
            put("base", snapshot.baseCurrency)
            put("source", snapshot.source)
            put("sourceDate", snapshot.sourceDate)
            put("updatedAtMs", snapshot.updatedAtMs)
            put("rates", JSONObject(snapshot.rates))
        }
        prefs.edit().putString("fx_${snapshot.baseCurrency}", obj.toString()).apply()
    }

    fun loadFx(baseCurrency: String): FxRatesSnapshot? {
        val raw = prefs.getString("fx_$baseCurrency", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val ratesObj = obj.getJSONObject("rates")
            val rates = mutableMapOf<String, Double>()
            ratesObj.keys().forEach { k -> rates[k] = ratesObj.optDouble(k, 0.0) }
            FxRatesSnapshot(
                baseCurrency = obj.optString("base", baseCurrency),
                rates = rates.filterValues { it > 0.0 },
                source = obj.optString("source", "Cached FX"),
                freshness = DataFreshness.HISTORICAL,
                updatedAtMs = obj.optLong("updatedAtMs", 0L),
                sourceDate = obj.optString("sourceDate", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveQuote(quote: MarketQuote) {
        val arr = JSONArray()
        quote.series.takeLast(120).forEach { pt ->
            arr.put(JSONObject().apply {
                put("t", pt.timestampMs)
                put("v", pt.value)
                put("l", pt.label)
            })
        }
        val obj = JSONObject().apply {
            put("symbol", quote.symbol)
            put("displayName", quote.displayName)
            put("currency", quote.currency)
            put("price", quote.price)
            put("previousClose", quote.previousClose)
            put("change", quote.change)
            put("changePercent", quote.changePercent)
            put("source", quote.source)
            put("updatedAtMs", quote.updatedAtMs)
            put("unitLabel", quote.unitLabel)
            put("range", quote.range.name)
            put("series", arr)
        }
        prefs.edit().putString("quote_${quote.symbol}_${quote.range.name}", obj.toString()).apply()
    }

    fun loadQuote(symbol: String, range: ChartRange): MarketQuote? {
        val raw = prefs.getString("quote_${symbol}_${range.name}", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val pts = mutableListOf<MarketSeriesPoint>()
            val arr = obj.optJSONArray("series")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    pts.add(MarketSeriesPoint(o.optLong("t"), o.optDouble("v"), o.optString("l")))
                }
            }
            MarketQuote(
                symbol = obj.optString("symbol", symbol),
                displayName = obj.optString("displayName", symbol),
                currency = obj.optString("currency", "INR"),
                price = obj.optDouble("price", 0.0),
                previousClose = obj.optDouble("previousClose", 0.0),
                change = obj.optDouble("change", 0.0),
                changePercent = obj.optDouble("changePercent", 0.0),
                source = obj.optString("source", "Cached Quote"),
                freshness = DataFreshness.HISTORICAL,
                updatedAtMs = obj.optLong("updatedAtMs", 0L),
                unitLabel = obj.optString("unitLabel", ""),
                series = pts,
                range = range
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveNews(items: List<FinanceNewsItem>) {
        val arr = JSONArray()
        items.take(25).forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("summary", n.summary)
                put("source", n.source)
                put("categoryTag", n.categoryTag)
                put("publishedLabel", n.publishedLabel)
                put("publishedAtMs", n.publishedAtMs)
                put("articleUrl", n.articleUrl)
            })
        }
        prefs.edit().putString("finance_news", arr.toString()).apply()
    }

    fun loadNews(): List<FinanceNewsItem> {
        val raw = prefs.getString("finance_news", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<FinanceNewsItem>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                list.add(
                    FinanceNewsItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        summary = o.optString("summary"),
                        source = o.optString("source"),
                        categoryTag = o.optString("categoryTag"),
                        publishedLabel = o.optString("publishedLabel"),
                        publishedAtMs = o.optLong("publishedAtMs"),
                        articleUrl = o.optString("articleUrl")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        const val PREFS_NAME = "decidely_finance_cache"
    }
}

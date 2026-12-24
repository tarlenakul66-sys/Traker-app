package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.data.finance.NetWorthEntry
import com.example.data.finance.PortfolioHolding
import com.example.data.finance.PriceAlertItem
import com.example.model.AppLanguage
import com.example.model.BudgetExpense
import com.example.model.DecisionHistoryEntry
import com.example.model.ExpenseBucket
import com.example.model.FavoriteOption
import com.example.model.HistoryEntryType
import com.example.model.PriorityFocus
import com.example.model.SavedComparison
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GuestSnapshot(
    val profile: UserProfile = UserProfile(
        displayName = "Guest",
        email = "",
        language = AppLanguage.EN.code,
        themeMode = ThemeMode.SYSTEM.code,
        monthlyBudgetInr = 50000.0,
        defaultPriority = PriorityFocus.BALANCED.code,
        countryCode = "IN",
        currencyCode = "INR",
        onboardingCompleted = false
    ),
    val savedComparisons: List<SavedComparison> = emptyList(),
    val history: List<DecisionHistoryEntry> = emptyList(),
    val favorites: List<FavoriteOption> = emptyList(),
    val expenses: List<BudgetExpense> = emptyList(),
    val portfolio: List<PortfolioHolding> = emptyList(),
    val priceAlerts: List<PriceAlertItem> = emptyList(),
    val netWorth: List<NetWorthEntry> = emptyList()
) {
    val itemCount: Int
        get() = savedComparisons.size + history.size + favorites.size + expenses.size +
            portfolio.size + priceAlerts.size + netWorth.size

    val hasMigratableData: Boolean
        get() = itemCount > 0
}

/**
 * Persistent device-local storage for Guest Mode data, onboarding preferences, and daily AI quotas.
 * Backed by app-private SharedPreferences so data survives app close and restart.
 * Strictly separate from signed-in cloud accounts.
 */
class GuestLocalStore(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean(KEY_ONBOARDING_DONE, false) || loadSnapshot().profile.onboardingCompleted

    fun setOnboardingCompleted(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun getSelectedLanguageCode(): String =
        prefs.getString(KEY_GLOBAL_LANG, null)?.takeIf { it.isNotBlank() }
            ?: loadSnapshot().profile.language.ifBlank { "EN" }

    fun setSelectedLanguageCode(code: String) {
        val clean = code.trim().uppercase(Locale.US).ifBlank { "EN" }
        prefs.edit().putString(KEY_GLOBAL_LANG, clean).apply()
    }

    fun getSelectedCurrencyCode(): String =
        prefs.getString(KEY_GLOBAL_CURRENCY, null)?.takeIf { it.isNotBlank() }
            ?: loadSnapshot().profile.currencyCode.ifBlank { "INR" }

    fun setSelectedCurrencyCode(code: String) {
        val clean = code.trim().uppercase(Locale.US).ifBlank { "INR" }
        prefs.edit().putString(KEY_GLOBAL_CURRENCY, clean).apply()
    }

    fun getSelectedCountryCode(): String =
        prefs.getString(KEY_GLOBAL_COUNTRY, null)?.takeIf { it.isNotBlank() }
            ?: loadSnapshot().profile.countryCode.ifBlank { "IN" }

    fun setSelectedCountryCode(code: String) {
        val clean = code.trim().uppercase(Locale.US).ifBlank { "IN" }
        prefs.edit().putString(KEY_GLOBAL_COUNTRY, clean).apply()
    }

    fun loadSnapshot(): GuestSnapshot {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return GuestSnapshot()
        return try {
            val root = JSONObject(raw)
            val profileObj = root.optJSONObject("profile")
            val profile = if (profileObj != null) {
                UserProfile(
                    displayName = profileObj.optString("displayName", "Guest"),
                    email = "",
                    language = profileObj.optString("language", AppLanguage.EN.code),
                    themeMode = profileObj.optString("themeMode", ThemeMode.SYSTEM.code),
                    monthlyBudgetInr = profileObj.optDouble("monthlyBudgetInr", 50000.0),
                    defaultPriority = profileObj.optString("defaultPriority", PriorityFocus.BALANCED.code),
                    countryCode = profileObj.optString("countryCode", "IN"),
                    currencyCode = profileObj.optString("currencyCode", "INR"),
                    onboardingCompleted = profileObj.optBoolean("onboardingCompleted", false)
                )
            } else {
                GuestSnapshot().profile
            }

            val saved = parseArray(root.optJSONArray("saved")) { o ->
                val opts = mutableListOf<String>()
                val optsArr = o.optJSONArray("optionNames")
                if (optsArr != null) {
                    for (i in 0 until optsArr.length()) {
                        optsArr.optString(i).takeIf { it.isNotBlank() }?.let(opts::add)
                    }
                }
                SavedComparison(
                    id = o.optString("id"),
                    templateId = o.optString("templateId"),
                    title = o.optString("title"),
                    categoryId = o.optString("categoryId"),
                    winnerName = o.optString("winnerName"),
                    winnerScore = o.optDouble("winnerScore", 0.0),
                    optionNames = opts,
                    weightsSummary = o.optString("weightsSummary"),
                    notes = o.optString("notes").takeIf { it.isNotBlank() },
                    createdAt = millisToTimestamp(o.optLong("createdAtMs", 0L)),
                    updatedAt = millisToTimestamp(o.optLong("updatedAtMs", 0L))
                )
            }

            val history = parseArray(root.optJSONArray("history")) { o ->
                DecisionHistoryEntry(
                    id = o.optString("id"),
                    entryType = o.optString("entryType", HistoryEntryType.COMPARISON.code),
                    title = o.optString("title"),
                    summary = o.optString("summary"),
                    categoryId = o.optString("categoryId"),
                    detailKey = o.optString("detailKey").takeIf { it.isNotBlank() },
                    createdAt = millisToTimestamp(o.optLong("createdAtMs", 0L))
                )
            }

            val favorites = parseArray(root.optJSONArray("favorites")) { o ->
                FavoriteOption(
                    id = o.optString("id"),
                    optionKey = o.optString("optionKey"),
                    name = o.optString("name"),
                    categoryId = o.optString("categoryId"),
                    priceInr = o.optDouble("priceInr", 0.0),
                    sourceLabel = o.optString("sourceLabel"),
                    createdAt = millisToTimestamp(o.optLong("createdAtMs", 0L))
                )
            }

            val expenses = parseArray(root.optJSONArray("expenses")) { o ->
                BudgetExpense(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    bucket = o.optString("bucket", ExpenseBucket.NEEDS.code),
                    amountInr = o.optDouble("amountInr", 0.0),
                    note = o.optString("note").takeIf { it.isNotBlank() },
                    createdAt = millisToTimestamp(o.optLong("createdAtMs", 0L)),
                    updatedAt = millisToTimestamp(o.optLong("updatedAtMs", 0L))
                )
            }

            val portfolio = parseArray(root.optJSONArray("portfolio")) { o ->
                PortfolioHolding(
                    id = o.optString("id"),
                    symbol = o.optString("symbol"),
                    name = o.optString("name"),
                    assetType = o.optString("assetType", "STOCK"),
                    quantity = o.optDouble("quantity", 0.0),
                    avgBuyPrice = o.optDouble("avgBuyPrice", 0.0),
                    currency = o.optString("currency", "INR"),
                    currentPrice = o.optDouble("currentPrice", 0.0),
                    updatedAt = millisToTimestamp(o.optLong("updatedAtMs", 0L))
                )
            }

            val priceAlerts = parseArray(root.optJSONArray("priceAlerts")) { o ->
                PriceAlertItem(
                    id = o.optString("id"),
                    symbol = o.optString("symbol"),
                    label = o.optString("label"),
                    assetType = o.optString("assetType", "INDEX"),
                    condition = o.optString("condition", "ABOVE"),
                    targetPrice = o.optDouble("targetPrice", 0.0),
                    currency = o.optString("currency", "INR"),
                    isActive = o.optBoolean("isActive", true),
                    lastTriggeredAtMs = o.optLong("lastTriggeredAtMs", 0L),
                    createdAt = millisToTimestamp(o.optLong("createdAtMs", 0L))
                )
            }

            val netWorth = parseArray(root.optJSONArray("netWorth")) { o ->
                NetWorthEntry(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    kind = o.optString("kind", "ASSET"),
                    category = o.optString("category", "Cash & Bank"),
                    amount = o.optDouble("amount", 0.0),
                    currency = o.optString("currency", "INR"),
                    updatedAt = millisToTimestamp(o.optLong("updatedAtMs", 0L))
                )
            }

            GuestSnapshot(
                profile = profile,
                savedComparisons = saved,
                history = history,
                favorites = favorites,
                expenses = expenses,
                portfolio = portfolio,
                priceAlerts = priceAlerts,
                netWorth = netWorth
            )
        } catch (_: Exception) {
            GuestSnapshot()
        }
    }

    fun saveSnapshot(snapshot: GuestSnapshot) {
        val root = JSONObject().apply {
            put(
                "profile",
                JSONObject().apply {
                    put("displayName", snapshot.profile.displayName)
                    put("language", snapshot.profile.language)
                    put("themeMode", snapshot.profile.themeMode)
                    put("monthlyBudgetInr", snapshot.profile.monthlyBudgetInr)
                    put("defaultPriority", snapshot.profile.defaultPriority)
                    put("countryCode", snapshot.profile.countryCode)
                    put("currencyCode", snapshot.profile.currencyCode)
                    put("onboardingCompleted", snapshot.profile.onboardingCompleted)
                }
            )
            put("saved", JSONArray().apply {
                snapshot.savedComparisons.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("templateId", s.templateId)
                        put("title", s.title)
                        put("categoryId", s.categoryId)
                        put("winnerName", s.winnerName)
                        put("winnerScore", s.winnerScore)
                        put("optionNames", JSONArray(s.optionNames))
                        put("weightsSummary", s.weightsSummary)
                        put("notes", s.notes.orEmpty())
                        put("createdAtMs", timestampToMillis(s.createdAt))
                        put("updatedAtMs", timestampToMillis(s.updatedAt))
                    })
                }
            })
            put("history", JSONArray().apply {
                snapshot.history.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("entryType", h.entryType)
                        put("title", h.title)
                        put("summary", h.summary)
                        put("categoryId", h.categoryId)
                        put("detailKey", h.detailKey.orEmpty())
                        put("createdAtMs", timestampToMillis(h.createdAt))
                    })
                }
            })
            put("favorites", JSONArray().apply {
                snapshot.favorites.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("optionKey", f.optionKey)
                        put("name", f.name)
                        put("categoryId", f.categoryId)
                        put("priceInr", f.priceInr)
                        put("sourceLabel", f.sourceLabel)
                        put("createdAtMs", timestampToMillis(f.createdAt))
                    })
                }
            })
            put("expenses", JSONArray().apply {
                snapshot.expenses.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("title", e.title)
                        put("bucket", e.bucket)
                        put("amountInr", e.amountInr)
                        put("note", e.note.orEmpty())
                        put("createdAtMs", timestampToMillis(e.createdAt))
                        put("updatedAtMs", timestampToMillis(e.updatedAt))
                    })
                }
            })
            put("portfolio", JSONArray().apply {
                snapshot.portfolio.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("symbol", p.symbol)
                        put("name", p.name)
                        put("assetType", p.assetType)
                        put("quantity", p.quantity)
                        put("avgBuyPrice", p.avgBuyPrice)
                        put("currency", p.currency)
                        put("currentPrice", p.currentPrice)
                        put("updatedAtMs", timestampToMillis(p.updatedAt))
                    })
                }
            })
            put("priceAlerts", JSONArray().apply {
                snapshot.priceAlerts.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("symbol", a.symbol)
                        put("label", a.label)
                        put("assetType", a.assetType)
                        put("condition", a.condition)
                        put("targetPrice", a.targetPrice)
                        put("currency", a.currency)
                        put("isActive", a.isActive)
                        put("lastTriggeredAtMs", a.lastTriggeredAtMs)
                        put("createdAtMs", timestampToMillis(a.createdAt))
                    })
                }
            })
            put("netWorth", JSONArray().apply {
                snapshot.netWorth.forEach { n ->
                    put(JSONObject().apply {
                        put("id", n.id)
                        put("title", n.title)
                        put("kind", n.kind)
                        put("category", n.category)
                        put("amount", n.amount)
                        put("currency", n.currency)
                        put("updatedAtMs", timestampToMillis(n.updatedAt))
                    })
                }
            })
        }
        prefs.edit()
            .putString(KEY_SNAPSHOT, root.toString())
            .putString(KEY_GLOBAL_LANG, snapshot.profile.language)
            .putString(KEY_GLOBAL_CURRENCY, snapshot.profile.currencyCode)
            .putString(KEY_GLOBAL_COUNTRY, snapshot.profile.countryCode)
            .apply()
    }

    fun clearGuestCollections() {
        val current = loadSnapshot()
        saveSnapshot(GuestSnapshot(profile = current.profile))
    }

    fun hasPendingGuestData(): Boolean = loadSnapshot().hasMigratableData

    fun loadPreferencesOnly(): UserProfile = loadSnapshot().profile

    // Daily AI usage quota tracking (privacy-safe: date string + integer counter only)
    fun getRemainingAiQuota(isSignedIn: Boolean, dateKey: String = todayKey()): Int {
        val limit = if (isSignedIn) SIGNED_IN_DAILY_AI_LIMIT else GUEST_DAILY_AI_LIMIT
        val used = getUsedAiQuota(isSignedIn, dateKey)
        return (limit - used).coerceAtLeast(0)
    }

    fun getUsedAiQuota(isSignedIn: Boolean, dateKey: String = todayKey()): Int {
        val prefix = if (isSignedIn) "ai_user" else "ai_guest"
        val savedDate = prefs.getString("${prefix}_date", "")
        if (savedDate != dateKey) return 0
        return prefs.getInt("${prefix}_count", 0).coerceAtLeast(0)
    }

    fun consumeAiQuota(isSignedIn: Boolean, dateKey: String = todayKey()): Boolean {
        val limit = if (isSignedIn) SIGNED_IN_DAILY_AI_LIMIT else GUEST_DAILY_AI_LIMIT
        val prefix = if (isSignedIn) "ai_user" else "ai_guest"
        val current = getUsedAiQuota(isSignedIn, dateKey)
        if (current >= limit) return false
        prefs.edit()
            .putString("${prefix}_date", dateKey)
            .putInt("${prefix}_count", current + 1)
            .apply()
        return true
    }

    private fun <T> parseArray(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (arr == null) return emptyList()
        val list = mutableListOf<T>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(mapper(obj))
        }
        return list
    }

    private fun millisToTimestamp(ms: Long): Timestamp? =
        if (ms > 0L) Timestamp(Date(ms)) else null

    private fun timestampToMillis(ts: Timestamp?): Long =
        ts?.toDate()?.time ?: System.currentTimeMillis()

    companion object {
        const val PREFS_NAME = "decidely_guest_local_store"
        private const val KEY_SNAPSHOT = "guest_snapshot_v1"
        private const val KEY_ONBOARDING_DONE = "onboarding_completed_v1"
        private const val KEY_GLOBAL_LANG = "global_language_code_v1"
        private const val KEY_GLOBAL_CURRENCY = "global_currency_code_v1"
        private const val KEY_GLOBAL_COUNTRY = "global_country_code_v1"
        const val GUEST_DAILY_AI_LIMIT = 15
        const val SIGNED_IN_DAILY_AI_LIMIT = 60

        fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}

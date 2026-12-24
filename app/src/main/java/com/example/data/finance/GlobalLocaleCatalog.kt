package com.example.data.finance

import java.util.Currency
import java.util.Locale

data class CountryInfo(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val defaultCurrencyCode: String,
    val suggestedLanguageCode: String
)

data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val name: String
)

data class LanguageInfo(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val shortBadge: String,
    val isRtl: Boolean = false
)

/**
 * Comprehensive global registry of countries, currencies, and languages.
 * Combines curated defaults (accurate local currency & language mappings)
 * with JVM Locale/Currency enumeration so users worldwide can search any entry.
 */
object GlobalLocaleCatalog {

    val languages: List<LanguageInfo> = listOf(
        LanguageInfo("EN", "English", "English", "EN"),
        LanguageInfo("HI", "हिन्दी", "Hindi", "हि"),
        LanguageInfo("MR", "मराठी", "Marathi", "म"),
        LanguageInfo("ES", "Español", "Spanish", "ES"),
        LanguageInfo("FR", "Français", "French", "FR"),
        LanguageInfo("DE", "Deutsch", "German", "DE"),
        LanguageInfo("PT", "Português", "Portuguese", "PT"),
        LanguageInfo("AR", "العربية", "Arabic", "AR", isRtl = true),
        LanguageInfo("JA", "日本語", "Japanese", "JA"),
        LanguageInfo("ZH", "中文", "Chinese (Simplified)", "ZH"),
        LanguageInfo("KO", "한국어", "Korean", "KO"),
        LanguageInfo("RU", "Русский", "Russian", "RU"),
        LanguageInfo("IT", "Italiano", "Italian", "IT"),
        LanguageInfo("NL", "Nederlands", "Dutch", "NL"),
        LanguageInfo("TR", "Türkçe", "Turkish", "TR"),
        LanguageInfo("ID", "Bahasa Indonesia", "Indonesian", "ID"),
        LanguageInfo("MS", "Bahasa Melayu", "Malay", "MS"),
        LanguageInfo("TH", "ไทย", "Thai", "TH"),
        LanguageInfo("VI", "Tiếng Việt", "Vietnamese", "VI"),
        LanguageInfo("BN", "বাংলা", "Bengali", "বা"),
        LanguageInfo("TA", "தமிழ்", "Tamil", "த"),
        LanguageInfo("TE", "తెలుగు", "Telugu", "తె"),
        LanguageInfo("GU", "ગુજરાતી", "Gujarati", "ગુ"),
        LanguageInfo("KN", "ಕನ್ನಡ", "Kannada", "ಕ"),
        LanguageInfo("ML", "മലയാളം", "Malayalam", "മ"),
        LanguageInfo("PA", "ਪੰਜਾਬੀ", "Punjabi", "ਪੰ"),
        LanguageInfo("UR", "اردو", "Urdu", "UR", isRtl = true),
        LanguageInfo("PL", "Polski", "Polish", "PL"),
        LanguageInfo("SV", "Svenska", "Swedish", "SV"),
        LanguageInfo("UK", "Українська", "Ukrainian", "UK"),
        LanguageInfo("FA", "فارسی", "Persian", "FA", isRtl = true),
        LanguageInfo("HE", "עברית", "Hebrew", "HE", isRtl = true),
        LanguageInfo("SW", "Kiswahili", "Swahili", "SW"),
        LanguageInfo("TL", "Tagalog / Filipino", "Filipino", "TL")
    )

    private val curatedCurrencySymbols = mapOf(
        "INR" to "₹", "USD" to "$", "EUR" to "€", "GBP" to "£", "JPY" to "¥",
        "CNY" to "¥", "AED" to "د.إ", "SAR" to "﷼", "SGD" to "S$", "AUD" to "A$",
        "CAD" to "C$", "CHF" to "CHF", "KRW" to "₩", "BRL" to "R$", "MXN" to "MX$",
        "ZAR" to "R", "RUB" to "₽", "TRY" to "₺", "IDR" to "Rp", "MYR" to "RM",
        "THB" to "฿", "VND" to "₫", "PHP" to "₱", "BDT" to "৳", "PKR" to "₨",
        "LKR" to "Rs", "NPR" to "Rs", "HKD" to "HK$", "NZD" to "NZ$", "SEK" to "kr",
        "NOK" to "kr", "DKK" to "kr", "PLN" to "zł", "ILS" to "₪", "EGP" to "E£",
        "NGN" to "₦", "KES" to "KSh", "QAR" to "QR", "KWD" to "KD", "OMR" to "OMR",
        "BHD" to "BD", "CLP" to "CL$", "COP" to "CO$", "ARS" to "AR$", "UAH" to "₴",
        "TWD" to "NT$", "CZK" to "Kč", "HUF" to "Ft", "RON" to "lei", "BGN" to "лв"
    )

    private val priorityCurrencyOrder = listOf(
        "INR", "USD", "EUR", "GBP", "AED", "SAR", "SGD", "AUD", "CAD", "JPY",
        "CNY", "CHF", "KRW", "HKD", "NZD", "BRL", "ZAR", "MXN", "TRY", "IDR",
        "MYR", "THB", "PHP", "VND", "BDT", "PKR", "LKR", "NPR", "QAR", "KWD"
    )

    val currencies: List<CurrencyInfo> by lazy {
        val all = try {
            Currency.getAvailableCurrencies()
                .filter { it.currencyCode.length == 3 && !it.currencyCode.startsWith("X") }
                .map { cur ->
                    val code = cur.currencyCode
                    val symbol = curatedCurrencySymbols[code] ?: cur.getSymbol(Locale.US).ifBlank { code }
                    val displayName = try {
                        cur.getDisplayName(Locale.ENGLISH).ifBlank { code }
                    } catch (_: Exception) {
                        code
                    }
                    CurrencyInfo(code = code, symbol = symbol, name = displayName)
                }
        } catch (_: Exception) {
            curatedCurrencySymbols.map { (code, sym) -> CurrencyInfo(code, sym, code) }
        }
        val byCode = all.associateBy { it.code }.toMutableMap()
        curatedCurrencySymbols.forEach { (code, sym) ->
            if (code !in byCode) {
                byCode[code] = CurrencyInfo(code, sym, code)
            }
        }
        val priority = priorityCurrencyOrder.mapNotNull { byCode.remove(it) }
        val rest = byCode.values.sortedBy { it.code }
        priority + rest
    }

    private val countryLanguageHints = mapOf(
        "IN" to "EN", "US" to "EN", "GB" to "EN", "AU" to "EN", "CA" to "EN",
        "SG" to "EN", "NZ" to "EN", "IE" to "EN", "ZA" to "EN", "NG" to "EN",
        "KE" to "SW", "PH" to "TL", "ES" to "ES", "MX" to "ES", "AR" to "ES",
        "CO" to "ES", "CL" to "ES", "PE" to "ES", "FR" to "FR", "BE" to "FR",
        "CH" to "DE", "DE" to "DE", "AT" to "DE", "IT" to "IT", "PT" to "PT",
        "BR" to "PT", "NL" to "NL", "PL" to "PL", "SE" to "SV", "UA" to "UK",
        "RU" to "RU", "TR" to "TR", "AE" to "AR", "SA" to "AR", "QA" to "AR",
        "KW" to "AR", "OM" to "AR", "BH" to "AR", "EG" to "AR", "IL" to "HE",
        "IR" to "FA", "PK" to "UR", "BD" to "BN", "LK" to "EN", "NP" to "HI",
        "JP" to "JA", "CN" to "ZH", "TW" to "ZH", "HK" to "ZH", "KR" to "KO",
        "ID" to "ID", "MY" to "MS", "TH" to "TH", "VN" to "VI"
    )

    private val countryCurrencyOverrides = mapOf(
        "IN" to "INR", "US" to "USD", "GB" to "GBP", "AU" to "AUD", "CA" to "CAD",
        "SG" to "SGD", "NZ" to "NZD", "JP" to "JPY", "CN" to "CNY", "KR" to "KRW",
        "AE" to "AED", "SA" to "SAR", "QA" to "QAR", "KW" to "KWD", "OM" to "OMR",
        "BH" to "BHD", "DE" to "EUR", "FR" to "EUR", "ES" to "EUR", "IT" to "EUR",
        "NL" to "EUR", "PT" to "EUR", "IE" to "EUR", "BE" to "EUR", "AT" to "EUR",
        "FI" to "EUR", "GR" to "EUR", "CH" to "CHF", "SE" to "SEK", "NO" to "NOK",
        "DK" to "DKK", "PL" to "PLN", "BR" to "BRL", "MX" to "MXN", "AR" to "ARS",
        "CL" to "CLP", "CO" to "COP", "ZA" to "ZAR", "NG" to "NGN", "KE" to "KES",
        "EG" to "EGP", "TR" to "TRY", "RU" to "RUB", "UA" to "UAH", "ID" to "IDR",
        "MY" to "MYR", "TH" to "THB", "VN" to "VND", "PH" to "PHP", "BD" to "BDT",
        "PK" to "PKR", "LK" to "LKR", "NP" to "NPR", "HK" to "HKD", "TW" to "TWD",
        "IL" to "ILS"
    )

    private val priorityCountryCodes = listOf(
        "IN", "US", "GB", "AE", "SA", "SG", "AU", "CA", "DE", "FR",
        "JP", "CN", "KR", "ES", "IT", "PT", "BR", "MX", "NL", "CH",
        "ZA", "ID", "MY", "TH", "PH", "VN", "BD", "PK", "LK", "NP",
        "QA", "KW", "OM", "BH", "TR", "RU", "EG", "NG", "KE", "NZ"
    )

    val countries: List<CountryInfo> by lazy {
        val codes = Locale.getISOCountries().toList()
        val mapped = codes.mapNotNull { iso ->
            if (iso.length != 2) return@mapNotNull null
            val locale = Locale.Builder().setRegion(iso).build()
            val name = locale.getDisplayCountry(Locale.ENGLISH)
            if (name.isBlank() || name == iso) return@mapNotNull null
            val currencyCode = countryCurrencyOverrides[iso] ?: try {
                Currency.getInstance(locale)?.currencyCode
            } catch (_: Exception) {
                null
            } ?: "USD"
            val langHint = countryLanguageHints[iso] ?: "EN"
            CountryInfo(
                code = iso,
                name = name,
                flagEmoji = countryCodeToFlag(iso),
                defaultCurrencyCode = currencyCode,
                suggestedLanguageCode = langHint
            )
        }
        val byCode = mapped.associateBy { it.code }.toMutableMap()
        val top = priorityCountryCodes.mapNotNull { byCode.remove(it) }
        val rest = byCode.values.sortedBy { it.name }
        top + rest
    }

    fun countryByCode(code: String?): CountryInfo =
        countries.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: countries.firstOrNull { it.code == "IN" }
            ?: CountryInfo("IN", "India", "🇮🇳", "INR", "EN")

    fun currencyByCode(code: String?): CurrencyInfo =
        currencies.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: CurrencyInfo("INR", "₹", "Indian Rupee")

    fun languageByCode(code: String?): LanguageInfo =
        languages.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: languages.first()

    fun searchCountries(query: String): List<CountryInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return countries
        return countries.filter {
            it.name.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.defaultCurrencyCode.lowercase().contains(q)
        }
    }

    fun searchCurrencies(query: String): List<CurrencyInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return currencies
        return currencies.filter {
            it.code.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.symbol.lowercase().contains(q)
        }
    }

    fun searchLanguages(query: String): List<LanguageInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return languages
        return languages.filter {
            it.englishName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    private fun countryCodeToFlag(iso: String): String {
        val upper = iso.uppercase(Locale.US)
        if (upper.length != 2) return "🌐"
        val first = Character.codePointAt(upper, 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(upper, 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}

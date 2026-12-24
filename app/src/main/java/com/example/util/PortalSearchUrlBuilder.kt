package com.example.util

import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Builds direct, native on-platform search and filtered-listing URLs for every
 * supported Indian portal—never redirecting through Google.
 */
object PortalSearchUrlBuilder {

    // Verified MakeMyTrip internal city codes for live /hotels/hotel-listing/ queries
    private val mmtCityCodes = mapOf(
        "goa" to "CTGOA",
        "mumbai" to "CTBOM",
        "pune" to "CTPNQ",
        "delhi" to "CTDEL",
        "new delhi" to "CTDEL",
        "bangalore" to "CTBLR",
        "bengaluru" to "CTBLR",
        "hyderabad" to "CTHYD",
        "chennai" to "CTMAA",
        "kolkata" to "CTCCU",
        "jaipur" to "CTJAI",
        "udaipur" to "CTUDR",
        "kochi" to "CTCOK",
        "ahmedabad" to "CTAMD",
        "agra" to "CTAGR",
        "amritsar" to "CTATQ",
        "chandigarh" to "CTIXC",
        "lucknow" to "CTLKO",
        "nagpur" to "CTNAG",
        "indore" to "CTIDR"
    )

    private val knownIndianCities = listOf(
        "new delhi", "goa", "mumbai", "pune", "delhi", "bangalore", "bengaluru",
        "hyderabad", "chennai", "kolkata", "jaipur", "udaipur", "manali", "shimla",
        "ooty", "lonavala", "mahabaleshwar", "rishikesh", "varanasi", "agra",
        "amritsar", "darjeeling", "munnar", "alibaug", "shirdi", "nashik",
        "aurangabad", "mysore", "mysuru", "coorg", "pondicherry", "puducherry",
        "ahmedabad", "surat", "indore", "nagpur", "lucknow", "chandigarh", "kochi",
        "jodhpur", "pushkar", "mount abu", "nainital", "mussoorie", "gangtok",
        "srinagar", "leh", "kasol", "kodaikanal", "varkala", "alleppey", "madurai"
    )

    val quickTravelCities = listOf(
        "Goa", "Mumbai", "Pune", "Manali", "Jaipur", "Delhi", "Bangalore", "Udaipur"
    )

    fun defaultQueryForCategory(
        categoryId: String,
        budgetMinInr: Long? = null,
        budgetMaxInr: Long? = null,
        userSearchQuery: String = ""
    ): String {
        val cleanUser = userSearchQuery.trim()
        if (cleanUser.isNotEmpty()) return cleanUser

        return when (categoryId) {
            "products" -> "inverter AC refrigerator"
            "money" -> "personal loan savings"
            "vehicles" -> if (budgetMaxInr != null && budgetMaxInr <= 180000L) "electric scooter" else "cars"
            "solar" -> "rooftop solar panel"
            "home" -> "2 BHK flat"
            "technology" -> "smartphone laptop"
            "lifestyle" -> "Goa"
            "education" -> "online courses"
            "business" -> "MSME startup"
            else -> "India"
        }
    }

    fun quickTopicsForCategory(categoryId: String): List<String> = when (categoryId) {
        "education" -> listOf("CLAT Online Coaching", "B.Tech CS", "MBA", "UPSC", "Data Science", "NEET", "Scholarships")
        "vehicles" -> listOf("Electric SUV", "Tata Nexon EV", "Maruti Swift", "Electric Scooter", "Mileage Cars")
        "money" -> listOf("Home Loan", "Education Loan", "Car Loan", "Mutual Fund SIP", "FD Rates")
        "products" -> listOf("1.5 Ton Inverter AC", "5 Star Fridge", "Washing Machine", "Water Purifier")
        "technology" -> listOf("5G Smartphone", "Student Laptop", "iPad Tablet", "Gaming Laptop")
        "solar" -> listOf("3kW Rooftop Solar", "PM Surya Ghar Subsidy", "Solar Inverter")
        "home" -> listOf("2 BHK Pune", "3 BHK Mumbai", "Rent Bangalore", "PMAY Subsidy")
        "lifestyle" -> quickTravelCities
        "business" -> listOf("MSME Registration", "Startup India", "GST Registration", "Business Loan")
        else -> emptyList()
    }

    fun defaultQueryForCalculator(calculatorId: String, rawSummary: String): String = when (calculatorId) {
        "trip" -> "Goa"
        "solar" -> "rooftop solar system"
        "solar_payback" -> "rooftop solar subsidy"
        "emi" -> "home loan"
        "down_payment" -> "car loan"
        "cash_vs_emi" -> "no cost EMI electronics"
        "rent_vs_buy" -> "Pune"
        "construction" -> "house construction cost"
        "fuel" -> "best mileage cars"
        "ev" -> "electric scooter EV"
        "running_cost" -> "5 star inverter AC"
        "electricity" -> "5 star inverter AC"
        "tco" -> "inverter AC washing machine"
        "margin" -> "MSME startup scheme"
        "compound", "savings", "simple" -> "mutual fund SIP"
        "inflation" -> "inflation"
        "study_budget" -> "college courses fees"
        "course_fee_compare" -> "CLAT Online Coaching"
        "scholarship_calc" -> "India scholarships"
        else -> rawSummary.take(40).ifBlank { "India" }
    }

    fun buildAutoSearchUrl(
        baseUrl: String,
        query: String,
        budgetMinInr: Long? = null,
        budgetMaxInr: Long? = null,
        nights: Int? = null,
        travelers: Int? = null
    ): String {
        val cleanQuery = query.trim()
            .replace(Regex("""\s+under\s+₹?[0-9.,]+\s*[KkLlCr]*\b""", RegexOption.IGNORE_CASE), "")
            .trim()
            .ifEmpty { "India" }
        val lower = cleanQuery.lowercase(Locale.ROOT)
        val enc = URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.name())
        val host = extractHost(baseUrl).lowercase(Locale.ROOT)
        val hasBudget = budgetMinInr != null && budgetMaxInr != null && budgetMaxInr > 0 && budgetMaxInr >= budgetMinInr
        val minSafe = budgetMinInr?.coerceAtLeast(0L) ?: 0L
        val maxSafe = budgetMaxInr?.coerceAtLeast(minSafe) ?: 0L

        val detectedCity = detectCity(cleanQuery)
        val citySlug = detectedCity?.replace(" ", "-")
        val isGenericCity = detectedCity == null && lower in setOf("hotels rooms booking india", "india", "deals", "hotels", "rooms", "travel")

        val safeNights = (nights ?: 2).coerceIn(1, 14)
        val safeGuests = (travelers ?: 2).coerceIn(1, 4)

        val calIn = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }
        val calOut = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7 + safeNights) }
        val mmtFmt = SimpleDateFormat("MMddyyyy", Locale.US)
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val mmIn = mmtFmt.format(calIn.time)
        val mmOut = mmtFmt.format(calOut.time)
        val isoIn = isoFmt.format(calIn.time)
        val isoOut = isoFmt.format(calOut.time)

        return when {
            // ── Travel & Booking (DIRECT on-platform search with city, dates & guests) ──
            "makemytrip.com" in host -> {
                val mmtCode = detectedCity?.let { mmtCityCodes[it] }
                val effectiveCity = detectedCity ?: if (!isGenericCity && !cleanQuery.contains(" ")) lower else null
                when {
                    mmtCode != null ->
                        "https://www.makemytrip.com/hotels/hotel-listing/?checkin=$mmIn&checkout=$mmOut&city=$mmtCode&roomStayQualifier=${safeGuests}e0e"
                    effectiveCity != null ->
                        "https://www.makemytrip.com/hotels/${effectiveCity.replace(" ", "-")}-hotels.html"
                    else ->
                        "https://www.makemytrip.com/hotels/"
                }
            }
            "goibibo.com" in host -> {
                val slug = citySlug ?: if (!isGenericCity && !cleanQuery.contains(" ")) lower.replace(" ", "-") else null
                if (slug != null) {
                    "https://www.goibibo.com/hotels/hotels-in-$slug/"
                } else {
                    "https://www.goibibo.com/hotels/"
                }
            }
            "cleartrip.com" in host -> {
                val cityName = detectedCity?.replaceFirstChar { it.titlecase(Locale.ROOT) }
                    ?: if (!isGenericCity && !cleanQuery.contains(" ")) cleanQuery else null
                if (cityName != null) {
                    val encCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8.name())
                    "https://www.cleartrip.com/hotels/results?city=$encCity&checkin=$isoIn&checkout=$isoOut&adults=$safeGuests&rooms=1"
                } else {
                    "https://www.cleartrip.com/hotels/"
                }
            }
            "irctc.co.in" in host -> "https://www.irctc.co.in/nget/train-search"
            "airsewa.gov.in" in host -> "https://airsewa.gov.in/"
            "incredibleindia.gov.in" in host -> "https://www.incredibleindia.gov.in/"

            // ── E-commerce & Tech Comparison (DIRECT native search + real price filters) ──
            "amazon.in" in host -> {
                if (hasBudget) {
                    val minPaise = minSafe * 100L
                    val maxPaise = maxSafe * 100L
                    "https://www.amazon.in/s?k=$enc&rh=p_36%3A$minPaise-$maxPaise"
                } else {
                    "https://www.amazon.in/s?k=$enc"
                }
            }
            "flipkart.com" in host -> {
                if (hasBudget) {
                    "https://www.flipkart.com/search?q=$enc&min_price=$minSafe&max_price=$maxSafe"
                } else {
                    "https://www.flipkart.com/search?q=$enc"
                }
            }
            "croma.com" in host -> "https://www.croma.com/searchB?q=$enc"
            "reliancedigital.in" in host -> "https://www.reliancedigital.in/search?q=$enc"
            "vijaysales.com" in host -> "https://www.vijaysales.com/search?q=$enc"
            "smartprix.com" in host -> "https://www.smartprix.com/ui/search?q=$enc"
            "91mobiles.com" in host -> "https://www.91mobiles.com/search_page.php?q=$enc"
            "gsmarena.com" in host -> "https://www.gsmarena.com/res.php3?sSearch=$enc"
            "digit.in" in host -> "https://www.digit.in/search/?q=$enc"
            "gadgets360.com" in host -> "https://www.gadgets360.com/search?searchtext=$enc"

            // ── Vehicles (DIRECT native search, EV, or budget-bracket listings) ──
            "cardekho.com" in host -> when {
                isSpecificTopicQuery(lower, setOf("cars", "car", "vehicles", "deals", "india", "ev", "electric", "electric car", "electric cars", "electric vehicle", "electric vehicles", "electric scooter ev")) ->
                    "https://www.cardekho.com/search?q=$enc"
                "electric" in lower || "ev" in lower -> {
                    val lakh = budgetBracketLakh(maxSafe, listOf(15, 20))
                    if (hasBudget && lakh != null) "https://www.cardekho.com/electric-cars-under-$lakh-lakh"
                    else "https://www.cardekho.com/electric-cars"
                }
                else -> "https://www.cardekho.com/filter/new-cars"
            }
            "carwale.com" in host -> when {
                isSpecificTopicQuery(lower, setOf("cars", "car", "vehicles", "deals", "india", "ev", "electric", "electric car", "electric cars", "electric vehicle", "electric vehicles", "electric scooter ev")) ->
                    "https://www.carwale.com/search/?q=$enc"
                "electric" in lower || "ev" in lower -> "https://www.carwale.com/new/electric-cars/"
                hasBudget && maxSafe in 1..1000000L -> "https://www.carwale.com/new/best-cars-under-10-lakh/"
                hasBudget && maxSafe in 1000001L..1500000L -> "https://www.carwale.com/new/best-cars-under-15-lakh/"
                hasBudget && maxSafe in 1500001L..2000000L -> "https://www.carwale.com/new/best-cars-under-20-lakh/"
                else -> "https://www.carwale.com/new/"
            }
            "zigwheels.com" in host -> when {
                isSpecificTopicQuery(lower, setOf("cars", "car", "vehicles", "deals", "india", "ev", "electric", "electric car", "electric cars", "electric vehicle", "electric vehicles", "electric scooter ev")) ->
                    "https://www.zigwheels.com/search?q=$enc"
                "electric" in lower || "ev" in lower -> "https://www.zigwheels.com/newcars/electric-cars"
                else -> "https://www.zigwheels.com/newcars"
            }
            "autocarindia.com" in host ->
                if (isSpecificTopicQuery(lower, setOf("cars", "car", "vehicles", "deals", "india"))) {
                    "https://www.autocarindia.com/search?q=$enc"
                } else {
                    "https://www.autocarindia.com/cars"
                }
            "mycarhelpline.com" in host ->
                if (isSpecificTopicQuery(lower, setOf("cars", "car", "vehicles", "deals", "india"))) {
                    "https://www.mycarhelpline.com/index.php?searchword=$enc&searchphrase=all&option=com_search"
                } else {
                    "https://www.mycarhelpline.com/"
                }

            // ── Real Estate / Home (DIRECT native city + buy/rent search) ──
            "99acres.com" in host -> {
                val intent = if ("rent" in lower) "rent" else "buy"
                val city = citySlug ?: "mumbai"
                "https://www.99acres.com/search/property/$intent/residential/$city?search_type=QS"
            }
            "magicbricks.com" in host -> {
                val cityParam = detectedCity?.let {
                    "&cityName=${URLEncoder.encode(it.replaceFirstChar { c -> c.titlecase(Locale.ROOT) }, StandardCharsets.UTF_8.name())}"
                }.orEmpty()
                "https://www.magicbricks.com/property-for-sale/residential-real-estate?keyword=$enc$cityParam"
            }
            "housing.com" in host -> {
                val intent = if ("rent" in lower) "rent" else "buy"
                if (citySlug != null) "https://housing.com/in/$intent/${citySlug.replace("-", "_")}"
                else "https://housing.com/in/$intent"
            }
            "pmay-urban.gov.in" in host -> "https://pmay-urban.gov.in/"
            "nhb.org.in" in host -> "https://www.nhb.org.in/"

            // ── Money & Loans (DIRECT native platform search / product routes) ──
            "bankbazaar.com" in host -> "https://www.bankbazaar.com/search.html?q=$enc"
            "paisabazaar.com" in host -> when {
                "education loan" in lower || "study loan" in lower -> "https://www.paisabazaar.com/education-loan/"
                "business loan" in lower || "msme" in lower -> "https://www.paisabazaar.com/business-loan/"
                "home loan" in lower -> "https://www.paisabazaar.com/home-loan/"
                "car loan" in lower -> "https://www.paisabazaar.com/car-loan/"
                "gold loan" in lower -> "https://www.paisabazaar.com/gold-loan/"
                "credit card" in lower -> "https://www.paisabazaar.com/credit-card/"
                "mutual fund" in lower || "sip" in lower -> "https://www.paisabazaar.com/mutual-fund/"
                else -> "https://www.paisabazaar.com/personal-loan/"
            }
            "rbi.org.in" in host -> "https://www.rbi.org.in/Scripts/SearchResults.aspx?search=$enc"
            "amfiindia.com" in host -> "https://www.amfiindia.com/"
            "investor.sebi.gov.in" in host -> "https://investor.sebi.gov.in/"

            // ── Solar & Energy (DIRECT native platform search / official portal) ──
            "mercomindia.com" in host -> "https://mercomindia.com/?s=$enc"
            "saurenergy.com" in host -> "https://www.saurenergy.com/?s=$enc"
            "pmsuryaghar.gov.in" in host -> "https://pmsuryaghar.gov.in/"
            "mnre.gov.in" in host -> "https://mnre.gov.in/"
            "beeindia.gov.in" in host -> "https://www.beeindia.gov.in/"

            // ── Education & Online Coaching (DIRECT native search on every platform) ──
            "swayam.gov.in" in host -> "https://swayam.gov.in/explorer?searchText=$enc"
            "nptel.ac.in" in host -> "https://nptel.ac.in/courses?search=$enc"
            "toprankers.com" in host -> when {
                "clat" in lower -> "https://www.toprankers.com/clat-online-coaching"
                "ailet" in lower -> "https://www.toprankers.com/ailet-online-coaching"
                "cuet" in lower -> "https://www.toprankers.com/cuet-online-coaching"
                "ipmat" in lower -> "https://www.toprankers.com/ipmat-online-coaching"
                else -> "https://www.toprankers.com/search?q=$enc"
            }
            "pw.live" in host -> "https://www.pw.live/study/batches?search=$enc"
            "unacademy.com" in host -> "https://unacademy.com/search?q=$enc"
            "coursera.org" in host -> "https://www.coursera.org/search?query=$enc"
            "udemy.com" in host -> "https://www.udemy.com/courses/search/?q=$enc"
            "edx.org" in host -> "https://www.edx.org/search?q=$enc"
            "shiksha.com" in host -> "https://www.shiksha.com/search?q=$enc"
            "careers360.com" in host -> "https://www.careers360.com/search/$enc"
            "collegedunia.com" in host -> "https://collegedunia.com/search?q=$enc"
            "scholarships.gov.in" in host -> "https://scholarships.gov.in/"
            "nirfindia.org" in host -> "https://www.nirfindia.org/"
            "ugc.gov.in" in host -> "https://www.ugc.gov.in/"
            "aicte.gov.in" in host -> "https://www.aicte.gov.in/"

            // ── Business & Career (DIRECT native search / official portal) ──
            "startupindia.gov.in" in host -> "https://www.startupindia.gov.in/content/sih/en/search.html?q=$enc"
            "udyamregistration.gov.in" in host -> "https://udyamregistration.gov.in/"
            "gst.gov.in" in host -> "https://www.gst.gov.in/"
            "ncs.gov.in" in host -> "https://www.ncs.gov.in/"
            "epfindia.gov.in" in host -> "https://www.epfindia.gov.in/"

            // Never redirect to Google: always open the exact official platform itself
            else -> if (baseUrl.startsWith("https://") || baseUrl.startsWith("http://")) baseUrl else "https://$baseUrl"
        }
    }

    private fun isSpecificTopicQuery(lower: String, genericTokens: Set<String>): Boolean {
        val cleaned = lower.trim()
        return cleaned.isNotEmpty() && cleaned !in genericTokens
    }

    private fun detectCity(query: String): String? {
        val lower = query.lowercase(Locale.ROOT)
        return knownIndianCities.firstOrNull { city ->
            Regex("""\b${Regex.escape(city)}\b""").containsMatchIn(lower)
        }
    }

    private fun budgetBracketLakh(maxInr: Long, brackets: List<Int>): Int? {
        val maxLakhs = maxInr / 100000.0
        return brackets.firstOrNull { maxLakhs <= it.toDouble() }
    }

    private fun extractHost(url: String): String = try {
        val safe = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        URI(safe).host.orEmpty().removePrefix("www.")
    } catch (_: Exception) {
        url.removePrefix("https://").removePrefix("http://").removePrefix("www.").substringBefore("/")
    }
}

package com.example.data

import com.example.model.ComparisonOption
import com.example.model.ComparisonTemplate
import com.example.model.DataSourceMeta
import com.example.model.DataSourceType

/**
 * Contract for pluggable price & specification providers.
 * Implementations can bind authorized brand APIs or manually verified feeds
 * without scraping websites or fabricating live prices.
 */
interface PriceDataSource {
    val providerName: String
    val sourceType: DataSourceType
    fun fetchTemplates(): List<ComparisonTemplate>
}

object DemoBenchmarkCatalog : PriceDataSource {
    override val providerName: String = "DECIDELY Demo Benchmark"
    override val sourceType: DataSourceType = DataSourceType.DEMO_BENCHMARK

    private fun demoMeta(label: String, url: String) = DataSourceMeta(
        type = DataSourceType.DEMO_BENCHMARK,
        sourceLabel = label,
        referenceUrl = url,
        lastUpdated = "Demo Benchmark • Dec 2026"
    )

    override fun fetchTemplates(): List<ComparisonTemplate> = listOf(
        ComparisonTemplate(
            id = "ac_vs_cooler",
            categoryId = "products",
            title = "Inverter AC vs Non-Inverter vs Cooler",
            subtitle = "Cooling comfort, electricity usage & 5-year cost (India)",
            popular = true,
            trending = true,
            options = listOf(
                ComparisonOption(
                    id = "inv_ac_15t",
                    name = "1.5T Inverter AC (5★)",
                    subtitle = "Illustrative benchmark",
                    priceInr = 39500.0,
                    annualRunningCostInr = 10800.0,
                    annualMaintenanceInr = 2500.0,
                    warrantyYears = 5.0,
                    qualityScore = 8.9,
                    performanceScore = 9.2,
                    keySpecs = listOf("Cooling" to "Works in high humidity", "Power Draw" to "~0.9 kWh avg", "Noise" to "Low (29–35 dB)"),
                    pros = listOf("Lower bill for 6+ hr daily use", "Consistent temperature control", "Effective in humid coastal cities"),
                    cons = listOf("Higher upfront cost", "Needs periodic gas/service checks"),
                    sourceMeta = demoMeta("BEE Star Methodology (Demo)", "https://beeindia.gov.in")
                ),
                ComparisonOption(
                    id = "non_inv_ac_15t",
                    name = "1.5T Fixed-Speed AC (3★)",
                    subtitle = "Illustrative benchmark",
                    priceInr = 31000.0,
                    annualRunningCostInr = 15200.0,
                    annualMaintenanceInr = 2800.0,
                    warrantyYears = 2.0,
                    qualityScore = 7.4,
                    performanceScore = 8.1,
                    keySpecs = listOf("Cooling" to "Works in high humidity", "Power Draw" to "~1.45 kWh avg", "Noise" to "Medium"),
                    pros = listOf("Lower upfront purchase price", "Simpler PCB repair costs"),
                    cons = listOf("Higher monthly power bills", "Frequent compressor cycling"),
                    sourceMeta = demoMeta("Illustrative Appliance Avg", "https://beeindia.gov.in")
                ),
                ComparisonOption(
                    id = "desert_cooler",
                    name = "Desert Air Cooler (70L)",
                    subtitle = "Illustrative benchmark",
                    priceInr = 10500.0,
                    annualRunningCostInr = 1900.0,
                    annualMaintenanceInr = 900.0,
                    warrantyYears = 1.0,
                    qualityScore = 6.5,
                    performanceScore = 5.8,
                    keySpecs = listOf("Cooling" to "Best in dry climates", "Power Draw" to "~0.18 kWh avg", "Noise" to "Moderate–High"),
                    pros = listOf("Very low electricity cost", "Fresh air circulation & portable"),
                    cons = listOf("Poor cooling in humid monsoons", "Needs daily water refilling"),
                    sourceMeta = demoMeta("Illustrative Cooling Avg", "https://beeindia.gov.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "ev_vs_petrol_scooter",
            categoryId = "vehicles",
            title = "EV Scooter vs Petrol Scooter",
            subtitle = "40 km daily commute • 5-year ownership benchmark",
            popular = true,
            trending = true,
            options = listOf(
                ComparisonOption(
                    id = "ev_scooter",
                    name = "Electric Scooter (3 kWh)",
                    subtitle = "Illustrative EV benchmark",
                    priceInr = 118000.0,
                    annualRunningCostInr = 3400.0,
                    annualMaintenanceInr = 2200.0,
                    warrantyYears = 3.0,
                    qualityScore = 8.2,
                    performanceScore = 8.4,
                    keySpecs = listOf("Fuel/Energy" to "₹0.23/km (est.)", "Range" to "~100 km real-world", "Maintenance" to "Minimal moving parts"),
                    pros = listOf("Lowest running cost per km", "Silent ride & instant torque", "Zero tailpipe emissions"),
                    cons = listOf("Requires home/society charging", "Battery replacement risk after 5–7 yrs"),
                    sourceMeta = demoMeta("Demo EV TCO Model", "https://e-amrit.niti.gov.in")
                ),
                ComparisonOption(
                    id = "petrol_scooter",
                    name = "125cc Petrol Scooter",
                    subtitle = "Illustrative ICE benchmark",
                    priceInr = 96000.0,
                    annualRunningCostInr = 32000.0,
                    annualMaintenanceInr = 4500.0,
                    warrantyYears = 2.0,
                    qualityScore = 8.4,
                    performanceScore = 7.6,
                    keySpecs = listOf("Fuel/Energy" to "₹2.20/km @ ₹105/L", "Range" to "~240 km per tank", "Maintenance" to "Oil, filters, CVT"),
                    pros = listOf("2-minute refueling anywhere", "Strong resale network across India"),
                    cons = listOf("High annual fuel expenditure", "Engine vibration & service frequency"),
                    sourceMeta = demoMeta("Demo ICE TCO Model", "https://ppac.gov.in")
                ),
                ComparisonOption(
                    id = "cng_commuter",
                    name = "125cc Dual-Fuel Bike",
                    subtitle = "Illustrative CNG+Petrol",
                    priceInr = 108000.0,
                    annualRunningCostInr = 16500.0,
                    annualMaintenanceInr = 4800.0,
                    warrantyYears = 2.0,
                    qualityScore = 7.9,
                    performanceScore = 7.3,
                    keySpecs = listOf("Fuel/Energy" to "₹1.15/km blended", "Range" to "~320 km combined", "Maintenance" to "Valve/tank inspection"),
                    pros = listOf("Half the fuel cost of petrol", "No charging downtime"),
                    cons = listOf("CNG station queue times", "Fewer model choices"),
                    sourceMeta = demoMeta("Demo Fuel Benchmark", "https://ppac.gov.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "ongrid_vs_offgrid",
            categoryId = "solar",
            title = "On-Grid vs Off-Grid Solar (3 kW)",
            subtitle = "Rooftop energy savings, net metering & backup",
            popular = true,
            trending = true,
            options = listOf(
                ComparisonOption(
                    id = "solar_ongrid",
                    name = "3 kW On-Grid Solar",
                    subtitle = "Net-metered rooftop (Demo)",
                    priceInr = 145000.0,
                    annualRunningCostInr = 1500.0,
                    annualMaintenanceInr = 2000.0,
                    warrantyYears = 25.0,
                    qualityScore = 8.9,
                    performanceScore = 9.0,
                    keySpecs = listOf("Battery" to "None required", "Subsidy Eligible" to "Typically yes (residential)", "Power Cut Backup" to "No"),
                    pros = listOf("Fastest payback (3.5–5 yrs est.)", "Minimal maintenance costs", "Long panel performance warranty"),
                    cons = listOf("Shuts off during grid outages", "Depends on DISCOM net-metering"),
                    sourceMeta = demoMeta("Demo Rooftop Benchmark", "https://pmsuryaghar.gov.in")
                ),
                ComparisonOption(
                    id = "solar_offgrid",
                    name = "3 kW Off-Grid + Battery",
                    subtitle = "Backup-first rooftop (Demo)",
                    priceInr = 235000.0,
                    annualRunningCostInr = 3500.0,
                    annualMaintenanceInr = 8500.0,
                    warrantyYears = 5.0,
                    qualityScore = 7.8,
                    performanceScore = 8.1,
                    keySpecs = listOf("Battery" to "Lead-acid / LFP bank", "Subsidy Eligible" to "Verify state rules", "Power Cut Backup" to "Yes"),
                    pros = listOf("Uninterrupted power in frequent outages", "Works in rural/weak-grid locations"),
                    cons = listOf("Battery replacement every 4–8 yrs", "Higher upfront capital & slower ROI"),
                    sourceMeta = demoMeta("Demo Rooftop Benchmark", "https://mnre.gov.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "android_vs_iphone",
            categoryId = "technology",
            title = "Android Flagship vs iPhone",
            subtitle = "Value, ecosystem, longevity & 5-year cost",
            popular = true,
            options = listOf(
                ComparisonOption(
                    id = "android_flag",
                    name = "Upper-Mid Android",
                    subtitle = "Demo ₹45k–₹55k tier",
                    priceInr = 49999.0,
                    annualRunningCostInr = 1200.0,
                    annualMaintenanceInr = 2200.0,
                    warrantyYears = 1.0,
                    qualityScore = 8.4,
                    performanceScore = 8.8,
                    keySpecs = listOf("OS Flexibility" to "High customization", "Charging" to "Fast 65–100W", "Accessories" to "Broad price range"),
                    pros = listOf("Strong hardware per rupee", "Fast charging & universal cables"),
                    cons = listOf("Faster resale depreciation", "More variable update windows"),
                    sourceMeta = demoMeta("Demo Tech Tier Avg", "https://www.android.com")
                ),
                ComparisonOption(
                    id = "iphone_base",
                    name = "Base iPhone Series",
                    subtitle = "Demo ₹70k–₹80k tier",
                    priceInr = 74900.0,
                    annualRunningCostInr = 2400.0,
                    annualMaintenanceInr = 3500.0,
                    warrantyYears = 1.0,
                    qualityScore = 9.2,
                    performanceScore = 9.1,
                    keySpecs = listOf("OS Support" to "5–6 yrs updates typical", "Video Camera" to "Class-leading", "Ecosystem" to "Tight Apple sync"),
                    pros = listOf("Higher resale value after 3–4 yrs", "Consistent long-term smoothness"),
                    cons = listOf("Higher upfront cost & repair fees", "Slower wired charging"),
                    sourceMeta = demoMeta("Demo Tech Tier Avg", "https://www.apple.com/in")
                )
            )
        ),
        ComparisonTemplate(
            id = "cash_vs_emi",
            categoryId = "money",
            title = "Pay Cash vs 12-Month EMI",
            subtitle = "₹60,000 purchase • Opportunity cost vs interest",
            trending = true,
            options = listOf(
                ComparisonOption(
                    id = "pay_cash",
                    name = "Pay Full Cash",
                    subtitle = "Zero interest outflow",
                    priceInr = 60000.0,
                    annualRunningCostInr = 0.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 1.0,
                    qualityScore = 9.0,
                    performanceScore = 8.8,
                    keySpecs = listOf("Interest Paid" to "₹0", "Cash Flow Impact" to "Immediate ₹60k outflow", "Debt Load" to "None"),
                    pros = listOf("Guaranteed savings on loan interest", "Zero missed-EMI penalty risk"),
                    cons = listOf("Reduces emergency fund liquidity"),
                    sourceMeta = demoMeta("Illustrative Financial Math", "https://rbi.org.in")
                ),
                ComparisonOption(
                    id = "pay_emi",
                    name = "12-Month EMI @ 14%",
                    subtitle = "Plus processing fee est.",
                    priceInr = 65600.0,
                    annualRunningCostInr = 0.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 1.0,
                    qualityScore = 7.4,
                    performanceScore = 8.0,
                    keySpecs = listOf("Interest + GST" to "~₹5,600 est.", "Cash Flow Impact" to "₹5,387/month", "Debt Load" to "12 months"),
                    pros = listOf("Preserves emergency cash buffer", "Manageable monthly budgeting"),
                    cons = listOf("Costs ~9% more than cash", "Not ideal unless zero-cost verified"),
                    sourceMeta = demoMeta("Illustrative Financial Math", "https://rbi.org.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "rent_vs_buy_home",
            categoryId = "home",
            title = "Rent 2BHK vs Buy Flat",
            subtitle = "Metro city ₹22k rent vs ₹65L flat benchmark",
            horizonYears = 5,
            options = listOf(
                ComparisonOption(
                    id = "rent_2bhk",
                    name = "Rent 2BHK + Invest Diff",
                    subtitle = "Flexibility-first (Demo)",
                    priceInr = 66000.0, // security deposit opportunity / shifting
                    annualRunningCostInr = 285000.0,
                    annualMaintenanceInr = 12000.0,
                    warrantyYears = 0.0,
                    qualityScore = 8.1,
                    performanceScore = 8.2,
                    keySpecs = listOf("Flexibility" to "Easy relocation", "Upfront Cash" to "Low (deposit only)", "Asset Equity" to "Built via SIP"),
                    pros = listOf("No heavy loan commitment", "Low maintenance burden"),
                    cons = listOf("Annual rent escalation ~6–8%", "No permanent home ownership"),
                    sourceMeta = demoMeta("Demo Housing Math", "https://www.nhb.org.in")
                ),
                ComparisonOption(
                    id = "buy_flat",
                    name = "Buy ₹65L Flat (Loan)",
                    subtitle = "20% down + stamp duty",
                    priceInr = 1690000.0,
                    annualRunningCostInr = 560000.0,
                    annualMaintenanceInr = 48000.0,
                    warrantyYears = 10.0,
                    qualityScore = 8.7,
                    performanceScore = 8.5,
                    keySpecs = listOf("Stability" to "Permanent home", "Upfront Cash" to "High (~26% w/ duties)", "Asset Equity" to "Builds over 20 yrs"),
                    pros = listOf("Protection from rising rent", "Long-term emotional & asset security"),
                    cons = listOf("Illiquid asset & high interest outflow", "Society & repair expenses"),
                    sourceMeta = demoMeta("Demo Housing Math", "https://www.nhb.org.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "train_vs_flight",
            categoryId = "lifestyle",
            title = "Train (2AC) vs Economy Flight",
            subtitle = "Intercity 1,400 km trip • Total cost & time",
            options = listOf(
                ComparisonOption(
                    id = "train_2ac",
                    name = "2AC Express Train",
                    subtitle = "Demo fare benchmark",
                    priceInr = 2450.0,
                    annualRunningCostInr = 400.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 0.0,
                    qualityScore = 7.9,
                    performanceScore = 6.8,
                    keySpecs = listOf("Travel Time" to "~16 hours", "Baggage" to "Generous allowance", "Carbon Impact" to "Lower per km"),
                    pros = listOf("Significantly cheaper fare", "City-center stations & overnight sleep"),
                    cons = listOf("Much longer transit time", "Peak-season booking waitlists"),
                    sourceMeta = demoMeta("Demo Travel Avg", "https://www.irctc.co.in")
                ),
                ComparisonOption(
                    id = "economy_flight",
                    name = "Economy Flight",
                    subtitle = "Demo advance fare",
                    priceInr = 5800.0,
                    annualRunningCostInr = 1200.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 0.0,
                    qualityScore = 8.5,
                    performanceScore = 9.4,
                    keySpecs = listOf("Travel Time" to "~4.5 hrs door-to-door", "Baggage" to "15 kg check-in", "Carbon Impact" to "Higher per km"),
                    pros = listOf("Saves 11+ hours each way", "Best for urgent or short business trips"),
                    cons = listOf("Airport transfer & meal add-ons", "Dynamic surge pricing"),
                    sourceMeta = demoMeta("Demo Travel Avg", "https://www.civilaviation.gov.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "online_vs_offline_edu",
            categoryId = "education",
            title = "Online vs Offline Bootcamp",
            subtitle = "Career upskilling • Fees, flexibility & ROI",
            options = listOf(
                ComparisonOption(
                    id = "online_course",
                    name = "Online Guided Program",
                    subtitle = "Demo fee tier",
                    priceInr = 45000.0,
                    annualRunningCostInr = 3600.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 1.0,
                    qualityScore = 8.0,
                    performanceScore = 7.8,
                    keySpecs = listOf("Schedule" to "Flexible / self-paced", "Commute" to "Zero", "Networking" to "Virtual cohorts"),
                    pros = listOf("Lower fee & study alongside job", "Replayable recordings anytime"),
                    cons = listOf("Needs strong self-discipline", "Less in-person peer accountability"),
                    sourceMeta = demoMeta("Demo EdTech Avg", "https://www.ugc.gov.in")
                ),
                ComparisonOption(
                    id = "offline_bootcamp",
                    name = "Offline Weekend Cohort",
                    subtitle = "Demo fee tier",
                    priceInr = 120000.0,
                    annualRunningCostInr = 18000.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 1.0,
                    qualityScore = 8.6,
                    performanceScore = 8.4,
                    keySpecs = listOf("Schedule" to "Fixed weekends", "Commute" to "City travel needed", "Networking" to "In-person mentors"),
                    pros = listOf("Direct instructor feedback & peers", "Structured learning discipline"),
                    cons = listOf("2.6x higher tuition cost", "Commute fatigue & rigid timings"),
                    sourceMeta = demoMeta("Demo EdTech Avg", "https://www.ugc.gov.in")
                )
            )
        ),
        ComparisonTemplate(
            id = "job_vs_startup",
            categoryId = "business",
            title = "Salaried Job vs Small Business",
            subtitle = "Income stability, upside & risk balance",
            options = listOf(
                ComparisonOption(
                    id = "salaried_job",
                    name = "Full-Time Salaried Job",
                    subtitle = "Demo ₹9 LPA profile",
                    priceInr = 0.0,
                    annualRunningCostInr = 24000.0,
                    annualMaintenanceInr = 0.0,
                    warrantyYears = 5.0,
                    qualityScore = 8.6,
                    performanceScore = 7.7,
                    keySpecs = listOf("Income Risk" to "Low–Moderate", "Capital Required" to "₹0", "Work Hours" to "Predictable"),
                    pros = listOf("Steady monthly salary & benefits", "Lower personal financial stress"),
                    cons = listOf("Capped upside per year", "Less strategic autonomy"),
                    sourceMeta = demoMeta("Illustrative Career Framework", "https://www.ncs.gov.in")
                ),
                ComparisonOption(
                    id = "small_business",
                    name = "Bootstrapped Small Business",
                    subtitle = "Demo ₹4L seed capital",
                    priceInr = 400000.0,
                    annualRunningCostInr = 90000.0,
                    annualMaintenanceInr = 25000.0,
                    warrantyYears = 0.0,
                    qualityScore = 7.2,
                    performanceScore = 9.0,
                    keySpecs = listOf("Income Risk" to "High (yr 1–2)", "Capital Required" to "₹3L–₹6L runway", "Work Hours" to "Intense"),
                    pros = listOf("Uncapped long-term wealth upside", "Builds equity & full autonomy"),
                    cons = listOf("Uncertain early cash flow", "Capital loss risk without validation"),
                    sourceMeta = demoMeta("Illustrative Career Framework", "https://www.udyamregistration.gov.in")
                )
            )
        )
    )
}

object CatalogRepository {
    private val dataSource: PriceDataSource = DemoBenchmarkCatalog
    val categories = CatalogCategories.all
    val templates: List<ComparisonTemplate> = dataSource.fetchTemplates()

    fun byId(id: String): ComparisonTemplate =
        templates.firstOrNull { it.id == id } ?: templates.first()

    fun byCategory(categoryId: String): List<ComparisonTemplate> =
        templates.filter { it.categoryId == categoryId }

    fun popular(): List<ComparisonTemplate> =
        templates.filter { it.popular }

    fun trending(): List<ComparisonTemplate> =
        templates.filter { it.trending }

    fun search(query: String): List<ComparisonTemplate> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return templates
        return templates.filter { t ->
            t.title.lowercase().contains(q) ||
                t.subtitle.lowercase().contains(q) ||
                t.categoryId.lowercase().contains(q) ||
                t.options.any { it.name.lowercase().contains(q) }
        }
    }
}

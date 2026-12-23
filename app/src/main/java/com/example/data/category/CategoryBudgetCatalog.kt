package com.example.data.category

import kotlin.math.abs

data class CategoryBudgetConfig(
    val categoryId: String,
    val minBoundInr: Long,
    val maxBoundInr: Long,
    val stepInr: Long,
    val defaultMinInr: Long,
    val defaultMaxInr: Long,
    val popularPresets: List<Long>
)

data class BudgetOptionItem(
    val id: String,
    val categoryId: String,
    val name: String,
    val minPriceInr: Long,
    val maxPriceInr: Long,
    val bestFor: String,
    val keyHighlight: String,
    val runningOrOngoing: String,
    val watchOut: String
)

data class BudgetMatchResult(
    val options: List<BudgetOptionItem>,
    val isExactMatch: Boolean
)

object CategoryBudgetCatalog {

    val configs: Map<String, CategoryBudgetConfig> = mapOf(
        "products" to CategoryBudgetConfig(
            categoryId = "products",
            minBoundInr = 0L,
            maxBoundInr = 150_000L,
            stepInr = 2_500L,
            defaultMinInr = 5_000L,
            defaultMaxInr = 45_000L,
            popularPresets = listOf(10_000L, 25_000L, 50_000L, 100_000L)
        ),
        "money" to CategoryBudgetConfig(
            categoryId = "money",
            minBoundInr = 0L,
            maxBoundInr = 500_000L,
            stepInr = 5_000L,
            defaultMinInr = 5_000L,
            defaultMaxInr = 50_000L,
            popularPresets = listOf(10_000L, 25_000L, 100_000L, 250_000L)
        ),
        "vehicles" to CategoryBudgetConfig(
            categoryId = "vehicles",
            minBoundInr = 0L,
            maxBoundInr = 3_000_000L,
            stepInr = 25_000L,
            defaultMinInr = 75_000L,
            defaultMaxInr = 800_000L,
            popularPresets = listOf(100_000L, 200_000L, 800_000L, 1_500_000L)
        ),
        "solar" to CategoryBudgetConfig(
            categoryId = "solar",
            minBoundInr = 0L,
            maxBoundInr = 600_000L,
            stepInr = 10_000L,
            defaultMinInr = 60_000L,
            defaultMaxInr = 220_000L,
            popularPresets = listOf(80_000L, 150_000L, 250_000L, 450_000L)
        ),
        "home" to CategoryBudgetConfig(
            categoryId = "home",
            minBoundInr = 0L,
            maxBoundInr = 20_000_000L,
            stepInr = 250_000L,
            defaultMinInr = 1_500_000L,
            defaultMaxInr = 6_000_000L,
            popularPresets = listOf(1_500_000L, 3_500_000L, 7_500_000L, 15_000_000L)
        ),
        "technology" to CategoryBudgetConfig(
            categoryId = "technology",
            minBoundInr = 0L,
            maxBoundInr = 250_000L,
            stepInr = 5_000L,
            defaultMinInr = 15_000L,
            defaultMaxInr = 75_000L,
            popularPresets = listOf(20_000L, 45_000L, 80_000L, 150_000L)
        ),
        "lifestyle" to CategoryBudgetConfig(
            categoryId = "lifestyle",
            minBoundInr = 0L,
            maxBoundInr = 300_000L,
            stepInr = 2_500L,
            defaultMinInr = 5_000L,
            defaultMaxInr = 40_000L,
            popularPresets = listOf(10_000L, 25_000L, 75_000L, 150_000L)
        ),
        "education" to CategoryBudgetConfig(
            categoryId = "education",
            minBoundInr = 0L,
            maxBoundInr = 2_500_000L,
            stepInr = 25_000L,
            defaultMinInr = 0L,
            defaultMaxInr = 250_000L,
            popularPresets = listOf(25_000L, 100_000L, 500_000L, 1_500_000L)
        ),
        "business" to CategoryBudgetConfig(
            categoryId = "business",
            minBoundInr = 0L,
            maxBoundInr = 2_500_000L,
            stepInr = 25_000L,
            defaultMinInr = 25_000L,
            defaultMaxInr = 300_000L,
            popularPresets = listOf(50_000L, 200_000L, 500_000L, 1_500_000L)
        )
    )

    fun configFor(categoryId: String): CategoryBudgetConfig =
        configs[categoryId] ?: configs.getValue("products")

    private val allOptions: List<BudgetOptionItem> = listOf(
        // PRODUCTS (appliances)
        BudgetOptionItem(
            "p_cooler", "products", "Desert Air Cooler (50–75L)", 6_000, 14_000,
            "Dry-heat cities, rented rooms & low upfront budgets",
            "150–220W low power draw, zero installation cost",
            "~₹250–₹450/mo electricity in summer",
            "Ineffective in coastal/monsoon humidity; needs open window"
        ),
        BudgetOptionItem(
            "p_semi_wm", "products", "Semi-Automatic Washing Machine (7 kg)", 9_500, 16_000,
            "Small families, irregular water pressure areas",
            "Uses less water, rugged mechanical buttons",
            "~₹120–₹200/mo electricity",
            "Manual transfer to spin tub; 2-year basic warranty"
        ),
        BudgetOptionItem(
            "p_single_fridge", "products", "Single-Door Direct Cool Fridge (185–215L)", 12_500, 20_000,
            "Couples, bachelors & small kitchens",
            "Compact footprint, 4/5-star models very frugal",
            "~₹100–₹160/mo electricity",
            "Manual freezer defrosting needed periodically"
        ),
        BudgetOptionItem(
            "p_top_load", "products", "Fully Automatic Top-Load Washer (7–8 kg)", 16_000, 28_000,
            "Busy families wanting one-touch washing",
            "Easy standing loading, decent rinse cycles",
            "~₹200–₹320/mo electricity + detergent",
            "Higher water use than front-load models"
        ),
        BudgetOptionItem(
            "p_non_inv_ac", "products", "1.5 Ton 3-Star Non-Inverter Split AC", 26_000, 34_000,
            "Light usage (< 3 hrs/day) or guest bedrooms",
            "Lower upfront price, simpler PCB repairs",
            "~₹1,200–₹1,900/mo in peak summer",
            "Add ₹1,500–₹3,500 installation + stabilizer cost"
        ),
        BudgetOptionItem(
            "p_inv_ac", "products", "1.5 Ton 5-Star Inverter Split AC (Copper)", 36_000, 52_000,
            "Daily 6–10 hr usage in hot Indian summers",
            "Variable-speed compressor saves 25–35% power",
            "~₹800–₹1,300/mo in peak summer",
            "Inverter PCB replacement costs ₹6k–₹12k post-warranty"
        ),
        BudgetOptionItem(
            "p_combo_home", "products", "Front-Load Washer + Double-Door Fridge Combo", 55_000, 95_000,
            "Full 3–4 member home appliance upgrade",
            "Best fabric care, frost-free cooling, lower water use",
            "~₹400–₹650/mo combined electricity",
            "Front-load needs hard-water filter & steady voltage"
        ),
        BudgetOptionItem(
            "p_premium_suite", "products", "Side-by-Side Fridge + Dual Inverter AC Suite", 100_000, 150_000,
            "Large homes & heavy daily cooling needs",
            "10-year compressor warranties & smart diagnostics",
            "~₹1,800–₹2,800/mo combined power",
            "Check kitchen doorway width & dedicated 16A wiring"
        ),

        // MONEY & SAVING (monthly allocation or lump-sum investment)
        BudgetOptionItem(
            "m_starter_sip", "money", "Starter Emergency Fund + Index SIP", 2_000, 10_000,
            "Beginners building discipline & first safety net",
            "Liquid FD/RD + Nifty 50 direct index SIP",
            "Automated monthly saving; 0% lock-in in liquid fund",
            "Keep 3–6 months expenses safe before equity risk"
        ),
        BudgetOptionItem(
            "m_balanced", "money", "PPF + Flexi-Cap SIP + Term Cover", 10_000, 30_000,
            "Salaried earners saving tax & growing wealth",
            "EEE PPF safety + long-term equity compounding",
            "Flexible annual PPF top-up; pure term protection",
            "Avoid mixing insurance with investment (ULIP/endowment)"
        ),
        BudgetOptionItem(
            "m_goal_corpus", "money", "Short-Term FD / Debt Fund Goal Bucket", 30_000, 100_000,
            "Planned expenses 1–3 years away (wedding, laptop, trip)",
            "Capital protection with predictable returns",
            "Zero equity crash risk near goal date",
            "Returns taxed at income slab rate"
        ),
        BudgetOptionItem(
            "m_emergency_shield", "money", "Full 6-Month Family Emergency Reserve", 100_000, 250_000,
            "Households seeking job-loss & medical buffer",
            "Split across sweep-in FD & overnight/liquid funds",
            "Instant redemption within 24 hrs",
            "Never chase high returns with emergency cash"
        ),
        BudgetOptionItem(
            "m_wealth_mix", "money", "Diversified Equity + Debt + Sovereign Gold", 250_000, 500_000,
            "5–10+ year wealth compounding goals",
            "Staggered STP entry reduces timing risk",
            "Annual rebalancing keeps risk controlled",
            "Check expense ratios & avoid high-commission regular plans"
        ),

        // VEHICLES
        BudgetOptionItem(
            "v_commuter_bike", "vehicles", "100–125cc Commuter Petrol Bike / Scooter", 75_000, 125_000,
            "Daily 20–45 km city/rural rides",
            "55–68 km/L mileage, cheap spares anywhere in India",
            "~₹1.5–₹1.9/km fuel + ₹2,000–₹3,500/yr service",
            "Basic braking/features on entry trims; check ABS"
        ),
        BudgetOptionItem(
            "v_ev_scooter", "vehicles", "Electric Scooter (2.5–3.5 kWh Battery)", 100_000, 175_000,
            "Home-charging city commuters (25–70 km/day)",
            "~₹0.25–₹0.40/km home charging cost, silent ride",
            "~₹400–₹700/mo electricity vs ₹2,000+ petrol",
            "Battery pack replacement expensive after 5–8 yrs; check warranty"
        ),
        BudgetOptionItem(
            "v_used_hatch", "vehicles", "Verified Used Hatchback (4–6 Yrs Old)", 220_000, 480_000,
            "First-time car buyers keeping EMIs low",
            "First owner already absorbed 35–45% depreciation",
            "~₹5–₹6.5/km fuel + ₹8,000–₹15,000/yr upkeep",
            "Inspect service history, flood damage & RC hypothecation"
        ),
        BudgetOptionItem(
            "v_new_hatch", "vehicles", "New Entry Hatchback / CNG Car (On-Road)", 550_000, 900_000,
            "Small families doing city commutes",
            "Factory warranty, CNG lowers running cost ~40%",
            "~₹4.5–₹6/km petrol or ~₹2.8–₹3.5/km CNG",
            "Add road tax, insurance & accessories (10–15% above ex-showroom)"
        ),
        BudgetOptionItem(
            "v_compact_suv", "vehicles", "Compact SUV / Automatic Sedan (Petrol/Hybrid)", 950_000, 1_650_000,
            "Highway + city families needing safety & space",
            "Strong 4–5 star NCAP options, smooth automatics",
            "~₹6–₹8/km fuel + ₹12,000–₹20,000/yr service",
            "High insurance renewals & 5–8 yr loan interest"
        ),
        BudgetOptionItem(
            "v_ev_car", "vehicles", "Long-Range Electric SUV (40–60 kWh)", 1_400_000, 2_800_000,
            "High-mileage drivers (1,500+ km/mo) with home parking",
            "Lowest per-km fuel bill, zero tailpipe emissions",
            "~₹1.0–₹1.5/km home charge vs ₹7+/km petrol",
            "Plan highway fast-charging stops; check 8-yr battery terms"
        ),

        // SOLAR & ENERGY
        BudgetOptionItem(
            "s_backup_inv", "solar", "Home Sine-Wave Inverter + 150Ah Battery", 18_000, 35_000,
            "Short 2–4 hr power cuts without solar panels",
            "Runs fans, lights & Wi-Fi seamlessly",
            "Battery replacement every 3.5–5 yrs",
            "Does not reduce monthly electricity bill"
        ),
        BudgetOptionItem(
            "s_1kw", "solar", "1 kW On-Grid Solar (PM Surya Ghar Eligible)", 55_000, 80_000,
            "Small homes (~120–150 units/mo bill)",
            "Indicative central subsidy: ₹30,000 on eligible setup",
            "Generates ~120 units/mo; ~3–4 yr net payback",
            "Needs shadow-free ~80–100 sq ft roof & net meter"
        ),
        BudgetOptionItem(
            "s_2kw", "solar", "2 kW On-Grid Rooftop Solar System", 110_000, 155_000,
            "Medium homes (₹1,500–₹2,800/mo bill)",
            "Indicative central subsidy: ₹60,000 on eligible setup",
            "Generates ~240 units/mo; ~3–4 yr net payback",
            "On-grid turns off during grid outage (safety feature)"
        ),
        BudgetOptionItem(
            "s_3kw", "solar", "3 kW On-Grid Rooftop Solar (Popular Sweet Spot)", 160_000, 225_000,
            "3–4 member AC homes (₹2,800–₹4,500/mo bill)",
            "Indicative central subsidy: ₹78,000 max cap",
            "Generates ~360 units/mo; ~3.5–4.5 yr payback",
            "Clean panels monthly; confirm DISCOM net-meter timeline"
        ),
        BudgetOptionItem(
            "s_5kw_hybrid", "solar", "5 kW Hybrid Solar + Lithium Backup", 320_000, 560_000,
            "Large homes with ACs + frequent power cuts",
            "Saves grid bill AND powers home during outages",
            "High upfront cost; ~5–6.5 yr payback",
            "Check inverter warranty & lithium BMS service network"
        ),

        // HOME & PROPERTY
        BudgetOptionItem(
            "h_deposit_rent", "home", "Rental Setup + Security Deposit + Moving", 60_000, 350_000,
            "Job movers & flexible households avoiding long loans",
            "Zero EMI lock-in; invest surplus in SIP",
            "Monthly rent + 5–10% annual escalation",
            "Check lock-in period & written deposit refund clause"
        ),
        BudgetOptionItem(
            "h_tier3_plot", "home", "Tier-2 / Tier-3 Residential Plot", 800_000, 2_500_000,
            "Long-term buyers planning phased self-construction",
            "Land ownership with lower entry cost",
            "Low property tax; no rental yield until built",
            "Verify clear title, 7/12 / EC, NA order & boundary"
        ),
        BudgetOptionItem(
            "h_1bhk", "home", "1 BHK Resale / PMAY-Eligible Flat", 1_500_000, 3_500_000,
            "First-time buyers & young couples",
            "RERA protections on new launches, lower EMI",
            "Maintenance ₹1,500–₹3,500/mo + property tax",
            "Add 8–12% extra for stamp duty, registration & GST"
        ),
        BudgetOptionItem(
            "h_2bhk", "home", "2 BHK Apartment (Suburban / Tier-2 City)", 3_600_000, 7_500_000,
            "Nuclear families planning 7–15+ years stay",
            "Balanced resale demand & society amenities",
            "EMI ~₹28k–₹60k/mo + society maintenance",
            "Check carpet area (not super built-up) & OC certificate"
        ),
        BudgetOptionItem(
            "h_3bhk_house", "home", "3 BHK Flat / Independent Duplex House", 7_600_000, 18_500_000,
            "Joint families & long-term upgraders",
            "Full space, privacy & expansion flexibility (house)",
            "Higher upkeep, security & municipal tax",
            "Budget ₹1.5k–₹2.5k/sq ft separately for interior work"
        ),

        // TECHNOLOGY
        BudgetOptionItem(
            "t_budget_phone", "technology", "5G Budget Smartphone (128GB, 6–8GB RAM)", 11_000, 22_000,
            "Students, parents & everyday calls/UPI/YouTube",
            "5000mAh battery, clean AMOLED options",
            "~₹200–₹350/mo mobile recharge plan",
            "Avoid 4GB RAM & bloatware-heavy skins for 3-yr life"
        ),
        BudgetOptionItem(
            "t_tablet_study", "technology", "Study Tablet + Keyboard / Stylus", 18_000, 38_000,
            "Notes, PDFs, lectures & media travel",
            "Lightweight, all-day battery life",
            "Low upkeep; tempered glass + cover essential",
            "Cannot fully replace Windows/Mac for heavy coding/Excel"
        ),
        BudgetOptionItem(
            "t_student_laptop", "technology", "Core i5 / Ryzen 5 Laptop (16GB / 512GB SSD)", 38_000, 62_000,
            "College, office work, coding & multitasking",
            "Sweet spot for 4–5 years smooth productivity",
            "Minimal cost; add ₹2–₹4k extended warranty",
            "Never buy 8GB soldered RAM for long-term use"
        ),
        BudgetOptionItem(
            "t_mid_flagship", "technology", "Upper Mid-Range Phone or Gaming Laptop (RTX)", 62_000, 105_000,
            "Gamers, creators & strong camera seekers",
            "Dedicated GPU / telephoto camera & crisp 120Hz",
            "Gaming laptops need cooling pad & plugged-in play",
            "Shorter battery life on gaming laptops (3–5 hrs)"
        ),
        BudgetOptionItem(
            "t_pro_creator", "technology", "MacBook Air / Pro Creator Laptop or Flagship Phone", 105_000, 220_000,
            "Video editors, pros & 5–6 year ecosystem users",
            "High resale value, silent thermals & long OS updates",
            "Accessories/dongles & repair costs are steeper",
            "Buy AppleCare+/extended warranty if travelling daily"
        ),

        // LIFESTYLE & TRAVEL
        BudgetOptionItem(
            "l_weekend_rail", "lifestyle", "Weekend Train + Homestay / Budget Hotel", 3_500, 12_000,
            "Solo or couple 2–3 day regional getaways",
            "IRCTC 3A/SL fares bookable up to 60 days ahead",
            "Local street food & metro/bus keeps cost low",
            "Verify homestay reviews & refund cancellation window"
        ),
        BudgetOptionItem(
            "l_family_dom", "lifestyle", "Domestic Family Holiday (4–5 Days, Train/Flight)", 15_000, 45_000,
            "Hill stations, beaches or temple circuits in India",
            "Mid-tier verified hotel + advance fares save 25%+",
            "Set aside 15% buffer for local cabs & entry tickets",
            "Peak holiday/Diwali fares double; book early"
        ),
        BudgetOptionItem(
            "l_flight_luxury", "lifestyle", "Return Flight + Resort Stay (Domestic)", 45_000, 110_000,
            "Goa, Kerala, Kashmir or Andaman comfort trips",
            "Saves 2–3 travel days vs train",
            "Check baggage allowance & hotel breakfast inclusion",
            "Watch convenience fees & dynamic meal/seat add-ons"
        ),
        BudgetOptionItem(
            "l_intl_budget", "lifestyle", "Short International Trip (SE Asia / Dubai)", 110_000, 250_000,
            "First international trip (5–7 days)",
            "Affordable direct flights & visa-on-arrival hubs",
            "Budget travel insurance, forex card & SIM/eSIM",
            "Zero-forex card saves 3.5%+ bank markup fees"
        ),

        // EDUCATION
        BudgetOptionItem(
            "e_free_swayam", "education", "SWAYAM / NPTEL / Free Certification Track", 0, 5_000,
            "Skill building & credit-transfer exam certificates",
            "Official IIT/UGC courses free to learn (~₹1,000 exam fee)",
            "Zero loan burden; self-paced schedule",
            "Requires self-discipline & portfolio projects"
        ),
        BudgetOptionItem(
            "e_bootcamps", "education", "Targeted Online Certification / Diploma", 10_000, 80_000,
            "Working professionals switching roles or upskilling",
            "Faster ROI than 2-year degree if skill-focused",
            "Verify mentor access & real capstone projects",
            "Never trust '100% placement guarantee' marketing claims"
        ),
        BudgetOptionItem(
            "e_govt_college", "education", "Government University / Aided Degree (Total)", 50_000, 350_000,
            "High ROI engineering, commerce, arts & science",
            "Check UGC recognition, AICTE approval & NIRF rank",
            "Add hostel, mess, books & exam fees separately",
            "Very competitive entrance cutoffs (JEE/CUET/MHT-CET)"
        ),
        BudgetOptionItem(
            "e_private_ug", "education", "Private College / University UG Degree", 400_000, 1_200_000,
            "Modern labs, flexible electives & campus exposure",
            "Inspect median (not highest) placement package",
            "Education loan interest applies after moratorium",
            "Verify AICTE/UGC status before paying seat deposit"
        ),
        BudgetOptionItem(
            "e_mba_postgrad", "education", "Top MBA / Specialized PG / Study-Abroad Start", 1_200_000, 2_500_000,
            "Mid-career leadership or specialized global tracks",
            "Strong alumni network accelerates pay jump",
            "Keep EMI under 15–20% of expected starting salary",
            "Compare total living + tuition cost vs 3-year payback"
        ),

        // BUSINESS & CAREERS
        BudgetOptionItem(
            "b_home_micro", "business", "Home Service / Freelance / Digital Agency", 5_000, 50_000,
            "Zero-rent skill businesses (design, tutoring, repair)",
            "Free official Udyam registration unlocks MSME benefits",
            "Low fixed overhead; fast break-even",
            "Keep separate bank account & track invoices properly"
        ),
        BudgetOptionItem(
            "b_resell_cloud", "business", "Online Reselling / Cloud Kitchen / Kiosk", 50_000, 250_000,
            "Food, D2C starter stock or neighborhood service kiosk",
            "Lean pilot tests demand before big shop lease",
            "Factor 20–30% platform commissions & packaging",
            "Verify FSSAI (food) & GST threshold applicability"
        ),
        BudgetOptionItem(
            "b_retail_shop", "business", "Small Retail / Franchise / Repair Workshop", 250_000, 800_000,
            "Walk-in high-street customer businesses",
            "Check footfall at 3 different times before signing",
            "Keep 6 months rent + salaries as working capital",
            "Read franchise royalty & locked-supply clauses carefully"
        ),
        BudgetOptionItem(
            "b_scale_unit", "business", "Small Manufacturing / Distribution / Multi-Staff Unit", 800_000, 2_500_000,
            "Experienced founders scaling proven local demand",
            "Check MSME Mudra / PMEGP official scheme eligibility",
            "Track receivable days so cash doesn't get stuck",
            "Never put 100% personal savings or home collateral at risk"
        )
    )

    fun matchingOptions(categoryId: String, minInr: Long, maxInr: Long): BudgetMatchResult {
        val catList = allOptions.filter { it.categoryId == categoryId }
        val lo = minOf(minInr, maxInr)
        val hi = maxOf(minInr, maxInr)
        val exact = catList.filter { opt -> opt.maxPriceInr >= lo && opt.minPriceInr <= hi }
        if (exact.isNotEmpty()) {
            return BudgetMatchResult(exact.sortedBy { it.minPriceInr }, isExactMatch = true)
        }
        // Fallback: show 2 closest options sorted by midpoint distance
        val mid = (lo + hi) / 2.0
        val closest = catList.sortedBy { abs((it.minPriceInr + it.maxPriceInr) / 2.0 - mid) }.take(2)
        return BudgetMatchResult(closest, isExactMatch = false)
    }
}

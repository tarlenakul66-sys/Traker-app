package com.example.data

internal object DecisionGuidesPart1 {
    val items: List<GuideTopic> = listOf(
        // ==================== 1. PRODUCT COMPARISON ====================
        GuideTopic(
            id = "prod_brand_vs_brand",
            categoryId = "products",
            title = "Brand vs Brand Buying Guide",
            summary = "How to compare top Indian appliance & electronics brands beyond marketing claims.",
            badge = "Checklist",
            keyFacts = listOf(
                "Cooling Leaders" to "Daikin, Blue Star, Voltas, LG, Carrier, Hitachi",
                "Wash & Fridge" to "LG, Samsung, Whirlpool, Bosch, IFB, Godrej",
                "Key Hidden Metric" to "Local service center distance & spare cost"
            ),
            highlights = listOf(
                "Service network matters more than a ₹2,000 upfront discount—check pin-code coverage before buying.",
                "Japanese brands (Daikin/Hitachi) often prioritize coil durability; Korean/Indian brands (LG/Voltas/Blue Star) excel in parts availability.",
                "Compare exact coil material (100% copper vs alloy), PCB coating, and AMC cost after Year 1."
            ),
            checklist = listOf(
                "Search '[Brand] service center near [Your City]' and check recent reviews.",
                "Verify exact model number on the manufacturer's official website—not just seller titles.",
                "Ask total installation cost (stand, stabilizer, drain pipe, extra copper wire per ft).",
                "Check warranty exclusions for plastic parts, gas refilling, and PCB surges."
            ),
            officialLinks = listOf(
                OfficialLink("BEE Star Label Lookup", "Verify official appliance star ratings & ISEER", "https://www.beeindia.gov.in"),
                OfficialLink("National Consumer Helpline", "Official India grievance & brand dispute portal", "https://consumerhelpline.gov.in")
            ),
            linkedComparisonId = "ac_vs_cooler"
        ),
        GuideTopic(
            id = "prod_inverter_ac",
            categoryId = "products",
            title = "Inverter AC vs Non-Inverter AC",
            summary = "Electricity savings, cooling comfort, stabilizer needs & PCB repair trade-offs.",
            badge = "BEE Verified Rules",
            keyFacts = listOf(
                "Energy Efficiency" to "BEE regulates ISEER rating, not warranties",
                "Compressor Warranty" to "Inverter: 5–10 yrs | Fixed-speed: 1–5 yrs",
                "PCB Warranty" to "Typically 1–5 yrs (verify brand terms)"
            ),
            highlights = listOf(
                "Inverter ACs vary compressor speed to match room heat—saving ~20–35% power if run 6+ hrs/day.",
                "Non-inverter (fixed-speed) ACs turn on/off at full power; cheaper upfront & simpler repairs for <3 hrs/day use.",
                "Always check stabilizer-free operating voltage range (e.g., 130V–290V) vs buying an external stabilizer."
            ),
            checklist = listOf(
                "Match tonnage to room size: 1T (≤110 sq ft), 1.5T (110–180 sq ft), 2T (180–260 sq ft).",
                "Compare ISEER value on the BEE sticker—higher ISEER means lower electricity bill.",
                "Register the AC on the brand website/app within 30 days to unlock extended compressor warranty.",
                "Check standard 1-yr comprehensive warranty vs paid extended AMC."
            ),
            officialLinks = listOf(
                OfficialLink("Bureau of Energy Efficiency", "Official star label & AC ISEER guidance", "https://www.beeindia.gov.in"),
                OfficialLink("BIS Care App / Portal", "Verify ISI mark & product authenticity", "https://www.bis.gov.in")
            ),
            linkedCalculatorId = "tco",
            linkedComparisonId = "ac_vs_cooler"
        ),
        GuideTopic(
            id = "prod_warranty_comparison",
            categoryId = "products",
            title = "Warranty Comparison Guide",
            summary = "How to read fine print on comprehensive, compressor, motor & extended warranties.",
            badge = "Must Read",
            keyFacts = listOf(
                "Comprehensive Yr 1" to "Covers parts + labor (check gas/visit fee)",
                "Extended Motor/Comp" to "Part free, gas/labor/PCB often extra",
                "Registration Rule" to "Many brands require online registration ≤30 days"
            ),
            highlights = listOf(
                "Comprehensive Warranty ≠ Component Warranty: a '10-year compressor warranty' usually does NOT cover PCB, coils, or technician visit charges.",
                "Check authorized installation requirement: third-party AC/RO installs can void the brand warranty.",
                "Compare credit-card or retail extended warranties against official brand AMC plans."
            ),
            checklist = listOf(
                "Save GST invoice PDF and serial number photo in DigiLocker or cloud drive.",
                "Read whether gas charging & cooling coil leakage are excluded after 12 months.",
                "Confirm preventive maintenance visits required per year to keep extended warranty valid.",
                "Compare response SLA (24h/48h) in tier-2/tier-3 towns."
            ),
            officialLinks = listOf(
                OfficialLink("National Consumer Helpline", "File warranty/service complaints (1915)", "https://consumerhelpline.gov.in"),
                OfficialLink("e-Daakhil", "Official consumer commission filing portal", "https://edaakhil.nic.in")
            ),
            linkedComparisonId = "fridge_compare"
        ),
        GuideTopic(
            id = "prod_tco_budget",
            categoryId = "products",
            title = "Total Ownership Cost & Best Under Budget",
            summary = "Stop looking only at sticker price—measure 5-year running, maintenance & resale.",
            badge = "Formula",
            keyFacts = listOf(
                "TCO Formula" to "Price + (Run + Maint) × Years − Resale",
                "3-Star vs 5-Star AC" to "5-star pays back faster if run ≥6 hrs/day",
                "Best-in-Budget Rule" to "Pick 80% core specs + top service score"
            ),
            highlights = listOf(
                "A ₹32,000 3-star AC running 8 hrs/day can cost ₹12,000–₹18,000 more in electricity over 5 years than a ₹38,000 5-star inverter model.",
                "For refrigerators, annual kWh label directly predicts running cost—multiply kWh × your ₹/unit slab.",
                "For washing machines, front-load uses less water & detergent but costs more to buy & repair bearings than top-load."
            ),
            checklist = listOf(
                "Set hard budget ceiling including delivery, install, stand & stabilizer.",
                "Estimate annual electricity: Watts ÷ 1000 × hrs/day × days/yr × ₹/unit.",
                "Subtract realistic 5-year resale value (typically 20–35% for appliances).",
                "Run numbers in DECIDELY's TCO Calculator before finalizing."
            ),
            officialLinks = listOf(
                OfficialLink("BEE Standards & Labeling", "Compare annual kWh consumption labels", "https://www.beeindia.gov.in")
            ),
            linkedCalculatorId = "tco",
            linkedComparisonId = "washing_machine",
            isDemoBenchmark = true
        ),

        // ==================== 2. MONEY & SAVING ====================
        GuideTopic(
            id = "money_budget_tracker",
            categoryId = "money",
            title = "Monthly Budget Planner & Daily Expense Tracker",
            summary = "Practical 50/30/20 framework adapted for Indian household incomes & SIPs.",
            badge = "Core Tool",
            keyFacts = listOf(
                "Needs (50%)" to "Rent, groceries, bills, school fees, core EMIs",
                "Wants (30%)" to "Dining, travel, OTT, shopping, upgrades",
                "Savings (20%+)" to "Emergency fund, PPF/EPF, index SIP, goals"
            ),
            highlights = listOf(
                "Build a 6-month essential-expense emergency fund first (savings/liquid fund/FD sweep).",
                "Track daily UPI/cash spends weekly—small ₹150–₹300 leaks compound into ₹5,000–₹9,000/month.",
                "Automate savings on salary day before discretionary spending."
            ),
            checklist = listOf(
                "List fixed monthly bills (rent, utilities, insurance, EMIs).",
                "Cap total EMIs below 30–35% of monthly take-home pay.",
                "Log every daily expense inside DECIDELY's Budget Planner tracker.",
                "Review wants vs needs at month-end and sweep surplus into goals."
            ),
            officialLinks = listOf(
                OfficialLink("RBI Financial Education", "Official RBI money literacy resources", "https://www.rbi.org.in/financialeducation/"),
                OfficialLink("SEBI Investor Portal", "Verified mutual fund & investing basics", "https://investor.sebi.gov.in")
            ),
            linkedCalculatorId = "budget"
        ),
        GuideTopic(
            id = "money_interest_goals",
            categoryId = "money",
            title = "Simple & Compound Interest + Saving Goals",
            summary = "How compounding multiplies long-term wealth & how to reverse-calculate goal SIPs.",
            badge = "Wealth Math",
            keyFacts = listOf(
                "Simple Interest" to "SI = (P × R × T) ÷ 100",
                "Compound Interest" to "A = P × (1 + r)^t",
                "Rule of 72" to "Years to double ≈ 72 ÷ Annual Rate %"
            ),
            highlights = listOf(
                "At 12% compounded, money doubles roughly every 6 years; under simple interest it takes 8.3 years.",
                "Starting a ₹5,000/mo goal 5 years earlier beats doubling the monthly amount late.",
                "Match goal horizon to instrument safety: <3 yrs (FD/RD/liquid), 3–5 yrs (hybrid/debt), 7+ yrs (diversified equity)."
            ),
            checklist = listOf(
                "Define exact target amount adjusted for inflation (not today's price).",
                "Test conservative return assumptions (6–7% FD, 10–12% long-term equity).",
                "Use tax-advantaged official schemes (PPF, Sukanya Samriddhi, NPS) where eligible."
            ),
            officialLinks = listOf(
                OfficialLink("India Post Schemes", "Official PPF, RD, FD & SSY interest rates", "https://www.indiapost.gov.in"),
                OfficialLink("Income Tax India", "Official tax regime & deduction calculator", "https://www.incometaxindia.gov.in")
            ),
            linkedCalculatorId = "compound"
        ),
        GuideTopic(
            id = "money_inflation",
            categoryId = "money",
            title = "Inflation Impact Guide",
            summary = "Why ₹1 Lakh today loses purchasing power every year & how to plan real returns.",
            badge = "Calculator Ready",
            keyFacts = listOf(
                "Real Return Formula" to "((1 + Nominal) ÷ (1 + Inflation)) − 1",
                "General Ref. Range" to "~5%–6% retail inflation (demo planning)",
                "Education / Health" to "Often inflates faster (~8%–12%/yr est.)"
            ),
            highlights = listOf(
                "At 6% annual inflation, an expense of ₹50,000/month becomes ~₹89,500/month in just 10 years.",
                "If your savings account pays 3% and inflation is 6%, your real purchasing power drops ~2.8%/yr.",
                "Always inflate college fees, retirement living costs, and medical buffers separately."
            ),
            checklist = listOf(
                "Check latest official CPI inflation releases on RBI/MoSPI before long-term goals.",
                "Target post-tax returns that beat your personal inflation basket.",
                "Increase your annual SIP amount by 8–10% (step-up SIP) as income grows."
            ),
            officialLinks = listOf(
                OfficialLink("RBI Monetary Data", "Official CPI & policy repo rate updates", "https://www.rbi.org.in"),
                OfficialLink("MoSPI", "Official India CPI inflation statistics", "https://www.mospi.gov.in")
            ),
            linkedCalculatorId = "inflation",
            isDemoBenchmark = true
        ),
        GuideTopic(
            id = "money_cash_vs_emi",
            categoryId = "money",
            title = "Cash vs EMI & No-Cost EMI Check",
            summary = "Spot hidden processing fees, 18% GST on interest & lost instant discounts.",
            badge = "Hidden Cost Alert",
            keyFacts = listOf(
                "GST on Card EMI" to "18% GST applies on the interest component",
                "Processing Fee" to "Commonly ₹199–₹999+ or 1–2% + GST",
                "No-Cost Check" to "Compare EMI price vs upfront cash/bank discount"
            ),
            highlights = listOf(
                "On 'No-Cost EMI', the interest is discounted upfront—meaning you still pay 18% GST on monthly interest plus any processing fee.",
                "If paying cash drains your emergency fund completely, low-cost EMI may protect liquidity—otherwise cash beats 14–18% EMIs.",
                "Always compute total out-of-pocket cash outflow vs investing the same cash in a safe fund."
            ),
            checklist = listOf(
                "Ask seller: 'What is the lowest net price if I pay full cash/UPI today?'",
                "Add processing fee + GST on monthly interest to verify true APR.",
                "Check foreclosure/pre-closure penalty before signing any loan.",
                "Verify total monthly EMIs stay comfortably within budget."
            ),
            officialLinks = listOf(
                OfficialLink("RBI Key Facts Statement", "Verify mandatory loan APR & fee disclosures", "https://www.rbi.org.in")
            ),
            linkedCalculatorId = "cash_vs_emi",
            linkedComparisonId = "cash_vs_emi"
        ),

        // ==================== 3. VEHICLE COMPARISON ====================
        GuideTopic(
            id = "veh_ev_vs_petrol",
            categoryId = "vehicles",
            title = "EV vs Petrol vs Diesel (5-Year Ownership)",
            summary = "Compare running cost per km, home charging, battery warranty & resale value.",
            badge = "Break-Even Math",
            keyFacts = listOf(
                "EV Running Cost" to "~₹0.25–₹0.40/km (2W) | ~₹1.1–₹1.6/km (4W)",
                "Petrol Ref. Cost" to "~₹2.2–₹2.5/km (2W) | ~₹6.5–₹8/km (4W)",
                "Battery Warranty" to "Check yrs/km & State-of-Health (SoH) % clause"
            ),
            highlights = listOf(
                "EVs save dramatically only if you drive enough km daily (typically 30+ km/day for scooters, 45+ km/day for cars).",
                "Diesel makes sense mainly for high-mileage highway drivers (>18,000–20,000 km/yr) considering DPF & stricter urban norms.",
                "Include insurance (often slightly higher for EVs), home charger install, and uncertain 5-yr battery resale."
            ),
            checklist = listOf(
                "Confirm dedicated parking + 15A socket/home charger permission from society.",
                "Test ride on real inclines & check IDC vs realistic city range (~70–80% of claimed).",
                "Check fast-charging availability along your regular intercity routes.",
                "Verify latest state EV road-tax exemption on Parivahan / e-AMRIT."
            ),
            officialLinks = listOf(
                OfficialLink("e-AMRIT (NITI Aayog)", "Official India EV portal, calculators & policies", "https://e-amrit.niti.gov.in"),
                OfficialLink("Parivahan Sewa", "Official RC, road tax, DL & vehicle services", "https://parivahan.gov.in"),
                OfficialLink("mParivahan App", "Official digital RC & DL wallet", "https://parivahan.gov.in/parivahan/")
            ),
            linkedCalculatorId = "ev",
            linkedComparisonId = "ev_vs_petrol_scooter",
            isDemoBenchmark = true
        ),
        GuideTopic(
            id = "veh_fuel_mileage",
            categoryId = "vehicles",
            title = "Car vs Bike & Real Mileage Check",
            summary = "Annual fuel, servicing, insurance, parking & depreciation benchmarks.",
            badge = "Cost Guide",
            keyFacts = listOf(
                "2W Annual Maint." to "~₹2,500–₹6,000/yr (demo estimate)",
                "Car Annual Maint." to "~₹8,000–₹18,000/yr (demo estimate)",
                "City Real Mileage" to "Expect ~70–80% of ARAI lab figure"
            ),
            highlights = listOf(
                "A ₹10 lakh car often costs ₹1.8–₹2.5 lakh/yr total including EMI/depreciation, fuel, insurance & parking.",
                "For solo city commuting under 15 km each way, a reliable 2-wheeler + occasional cab/train is far cheaper.",
                "Compare service interval cost (6 mo vs 12 mo) and spare parts pricing before buying."
            ),
            checklist = listOf(
                "Check exact on-road price breakdown (Ex-showroom + RTO + Insurance + Accessories).",
                "Compare zero-dep insurance renewal quotes outside dealership too.",
                "Check safety rating (Bharat NCAP / Global NCAP) for family cars."
            ),
            officialLinks = listOf(
                OfficialLink("Bharat NCAP", "Official Indian car crash safety ratings", "https://www.bncap.in"),
                OfficialLink("PPAC Fuel Data", "Official petroleum price & data portal", "https://ppac.gov.in")
            ),
            linkedCalculatorId = "fuel",
            linkedComparisonId = "ev_vs_petrol_car",
            isDemoBenchmark = true
        ),

        // ==================== 4. SOLAR & ENERGY ====================
        GuideTopic(
            id = "solar_pm_surya_ghar",
            categoryId = "solar",
            title = "PM Surya Ghar Subsidy & Rooftop Sizing",
            summary = "Verified residential subsidy slabs, on-grid vs off-grid & realistic payback period.",
            badge = "Official Subsidy",
            keyFacts = listOf(
                "1 kW Subsidy" to "₹30,000 (residential DBT)",
                "2 kW Subsidy" to "₹60,000 (residential DBT)",
                "3 kW & Above" to "₹78,000 capped maximum (residential)",
                "GHS / RWA" to "₹18,000/kW up to 500 kW (common facilities)"
            ),
            highlights = listOf(
                "1 kW rooftop solar needs ~90–100 sq ft shadow-free area and generates ~110–130 units/month in typical Indian sunlight.",
                "On-Grid (Net Metering) is cheapest and qualifies for PM Surya Ghar subsidy; best where grid power is mostly reliable.",
                "Off-Grid / Hybrid adds battery cost (₹40k–₹1L+) for areas with frequent outages—payback takes longer."
            ),
            checklist = listOf(
                "Apply ONLY through the official PM Surya Ghar national portal to claim subsidy.",
                "Check last 12 months' electricity bills to size kW around average monthly units.",
                "Inspect roof for shadow-free area (parapet wall, tanks, neighboring buildings).",
                "Choose ALMM-approved DCR solar panels required for subsidy eligibility.",
                "Confirm inverter warranty (5–10 yrs) and linear panel warranty (25 yrs)."
            ),
            officialLinks = listOf(
                OfficialLink("PM Surya Ghar Portal", "Official rooftop solar subsidy & vendor list", "https://pmsuryaghar.gov.in"),
                OfficialLink("MNRE India", "Ministry of New & Renewable Energy guidelines", "https://mnre.gov.in"),
                OfficialLink("BEE India", "Energy saving & appliance star labeling", "https://www.beeindia.gov.in")
            ),
            linkedCalculatorId = "solar",
            linkedComparisonId = "solar_on_vs_off"
        ),
        GuideTopic(
            id = "solar_bill_analysis",
            categoryId = "solar",
            title = "Electricity Bill Slab & Unit Analysis",
            summary = "Spot high-wattage appliances driving your slab rate up each summer.",
            badge = "Savings Tips",
            keyFacts = listOf(
                "1.5T AC (8 hrs/day)" to "~240–320 units/month est.",
                "BLDC vs Normal Fan" to "28–35W vs 70–75W (~55% saving)",
                "Geyser (2 kW, 1 hr/d)" to "~60 units/month"
            ),
            highlights = listOf(
                "Progressive slabs charge much higher rates after 300–500 units—cutting just 100 peak units saves disproportionate cash.",
                "Switching AC setpoint from 18°C to 24°C reduces compressor load significantly.",
                "Check fixed load charge (kW sanctioned load) on your DISCOM bill against actual peak usage."
            ),
            checklist = listOf(
                "Audit your DISCOM bill for unit slab jump, FAC/fuel surcharge & electricity duty.",
                "Use a smart plug watt-meter on fridge/AC/desktop if usage looks abnormally high.",
                "Run monthly unit totals in DECIDELY's Electricity Bill calculator."
            ),
            officialLinks = listOf(
                OfficialLink("Urja Mitra", "National power outage & DISCOM info portal", "https://www.urjamitra.com"),
                OfficialLink("PM Surya Ghar", "Estimate net-metering offset potential", "https://pmsuryaghar.gov.in")
            ),
            linkedCalculatorId = "electricity",
            isDemoBenchmark = true
        )
    )
}

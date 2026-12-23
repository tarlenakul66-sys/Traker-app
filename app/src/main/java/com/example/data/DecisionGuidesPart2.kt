package com.example.data

internal object DecisionGuidesPart2 {
    val items: List<GuideTopic> = listOf(
        // ==================== 5. HOME & PROPERTY ====================
        GuideTopic(
            id = "home_rent_vs_buy",
            categoryId = "home",
            title = "Rent vs Buy & Flat vs Independent House",
            summary = "Rental yield math, registration costs, RERA checks & hidden ownership charges.",
            badge = "Decision Matrix",
            keyFacts = listOf(
                "Upfront Extra Cost" to "~5–8% Stamp Duty + Registration (varies by state)",
                "Typical Rent Yield" to "~2.5%–3.5% residential in Indian metros",
                "Home Loan Tenure" to "15–20 yrs typical; prepay early to cut interest"
            ),
            highlights = listOf(
                "If annual rent is under 3% of flat price and you may move within 5–7 years, renting + disciplined SIP often leaves higher liquidity.",
                "Independent house offers land ownership & customization but requires self-managed security, water & maintenance.",
                "Flats provide shared amenities, gated security & easier loans—but verify monthly society maintenance & corpus fund rules."
            ),
            checklist = listOf(
                "Verify project & agent registration on your State RERA website before booking.",
                "Check OC (Occupancy Certificate), CC (Commencement Certificate) & Encumbrance Certificate.",
                "Compare total carpet area (not super built-up area) for price/sq ft.",
                "Factor stamp duty, registration, interior fit-out & GST (under-construction)."
            ),
            officialLinks = listOf(
                OfficialLink("National Housing Bank", "Official housing finance & RESIDEX index", "https://www.nhb.org.in"),
                OfficialLink("PMAY Urban 2.0", "Official housing scheme eligibility info", "https://pmay-urban.gov.in"),
                OfficialLink("MoHUA RERA Directory", "Find your official State RERA portal", "https://mohua.gov.in")
            ),
            linkedCalculatorId = "rent_vs_buy",
            linkedComparisonId = "rent_vs_buy_home",
            isDemoBenchmark = true
        ),
        GuideTopic(
            id = "home_construction",
            categoryId = "home",
            title = "Home Loan & Construction Cost Checklist",
            summary = "Stage-wise cost planning, Basic vs Standard vs Premium build rates & loan tips.",
            badge = "Estimator Ready",
            keyFacts = listOf(
                "Basic Finish" to "₹1,500–₹1,800/sq ft (demo indicative)",
                "Standard Finish" to "₹1,900–₹2,400/sq ft (demo indicative)",
                "Premium Finish" to "₹2,500–₹3,500+/sq ft (city varies)"
            ),
            highlights = listOf(
                "Always hold a 10–15% contingency buffer—steel, cement, tiles, and labor escalations routinely happen mid-build.",
                "Prepaying just 1 extra EMI per year on a 20-year home loan can shave off ~3–4 years of tenure.",
                "Floating-rate home loans for individuals have zero prepayment penalty per RBI rules."
            ),
            checklist = listOf(
                "Sign a milestone-linked contractor agreement specifying exact material brands.",
                "Get soil testing, structural drawing & municipal building plan approval first.",
                "Compare repo-linked floating rate spreads & processing fees across 3+ banks."
            ),
            officialLinks = listOf(
                OfficialLink("RBI Home Loan Info", "Floating rate & prepayment borrower guidelines", "https://www.rbi.org.in")
            ),
            linkedCalculatorId = "construction",
            isDemoBenchmark = true
        ),

        // ==================== 6. TECHNOLOGY ====================
        GuideTopic(
            id = "tech_android_vs_iphone",
            categoryId = "technology",
            title = "Android vs iPhone & Ecosystem Check",
            summary = "Compare longevity, repair costs, trade-in resale, accessories & storage tiers.",
            badge = "Tech Guide",
            keyFacts = listOf(
                "Update Lifespan" to "5–7 yrs on flagship iOS & Pixel/Samsung",
                "Storage Upgrade" to "Base 128 GB fills fast—check 256 GB price gap",
                "Repair Cost Factor" to "Screen/back glass repair can vary 2×–4×"
            ),
            highlights = listOf(
                "Choose iPhone if you prioritize video quality, long resale value, and already use Mac/iPad/AirPods.",
                "Choose Android for broader price choices (₹12k–₹1.2L), faster charging, split-screen productivity, and repair flexibility.",
                "Mid-range phones (₹20k–₹35k) deliver ~85% of flagship daily speed for most users."
            ),
            checklist = listOf(
                "Check official screen/battery replacement price before buying any phone.",
                "Verify 5G bands supported (n77/n78/n28) for Indian carriers.",
                "Prefer chargers included or factor ₹1,500–₹2,500 adapter cost."
            ),
            officialLinks = listOf(
                OfficialLink("BIS Care Portal", "Verify phone CRS safety registration", "https://www.bis.gov.in"),
                OfficialLink("Sanchar Saathi (CEIR)", "Official DoT portal to block/verify IMEI", "https://sancharsaathi.gov.in")
            ),
            linkedComparisonId = "android_vs_iphone"
        ),
        GuideTopic(
            id = "tech_laptop_desktop_tablet",
            categoryId = "technology",
            title = "Laptop vs Desktop vs Tablet + Specs Guide",
            summary = "Processor tiers, RAM/SSD minimums, gaming GPU basics & price-vs-performance tips.",
            badge = "Buyer Matrix",
            keyFacts = listOf(
                "Study / Office Min." to "16 GB RAM, 512 GB NVMe SSD recommended",
                "Gaming Priority" to "Dedicated GPU (wattage TGP) > CPU sticker",
                "Upgrade Advantage" to "Desktop offers best ₹/performance & repairability"
            ),
            highlights = listOf(
                "For coding, college & daily work, prioritize keyboard comfort, 16 GB RAM & battery life over raw benchmark hype.",
                "A gaming laptop at ₹55k–₹70k gives portability but has heavier chargers & shorter battery (~3–5 hrs unplugged).",
                "Tablets excel for notes, reading & streaming—but still need a laptop/desktop for heavy spreadsheets, coding & exams."
            ),
            checklist = listOf(
                "Check whether RAM & SSD are soldered or upgradeable before purchasing.",
                "Verify display brightness (≥300 nits) and sRGB coverage if doing design/photo work.",
                "Look up actual CPU generation & wattage—newer mid-tier chips often beat older flagship stickers."
            ),
            officialLinks = listOf(
                OfficialLink("CPU Benchmark Reference", "Compare mobile/desktop processors neutrally", "https://www.cpubenchmark.net")
            ),
            linkedCalculatorId = "tco",
            linkedComparisonId = "laptop_under_45k"
        ),

        // ==================== 7. LIFESTYLE & TRAVEL ====================
        GuideTopic(
            id = "life_train_vs_flight",
            categoryId = "lifestyle",
            title = "Train vs Flight & Official Travel Apps",
            summary = "Door-to-door time math, IRCTC 60-day booking rule, DigiYatra & baggage checks.",
            badge = "Verified India Rules",
            keyFacts = listOf(
                "IRCTC Booking Window" to "60 days in advance (opens 8:00 AM IST)",
                "FTQ Quota" to "365 days advance (Foreign Tourist Quota)",
                "Air Cabin + Check-in" to "Typically 7 kg cabin + 15 kg domestic check-in"
            ),
            highlights = listOf(
                "Compare door-to-door time: a 2-hr flight really takes ~4.5–5.5 hrs with airport check-in, security & city transfers.",
                "Under 500–600 km, Vande Bharat / Shatabdi / overnight 2AC often beats flights on both comfort & total cost.",
                "Over 1,000 km, early-booked economy flights frequently save 12–24 hours for only ₹1,000–₹2,500 more than 2AC."
            ),
            checklist = listOf(
                "Book directly on IRCTC Rail Connect or official airline apps to avoid extra OTA convenience fees.",
                "Register Aadhaar-linked profile on IRCTC for smoother opening-day bookings.",
                "Set up DigiYatra for faster domestic terminal entry at supported Indian airports.",
                "Always check baggage allowance & cancellation slab before buying Saver fares."
            ),
            officialLinks = listOf(
                OfficialLink("IRCTC Official Portal", "Train tickets, ARP & Tatkal rules", "https://www.irctc.co.in", isApp = true),
                OfficialLink("NTES Live Train Status", "Official Indian Railways running status", "https://enquiry.indianrail.gov.in", isApp = true),
                OfficialLink("UTS Mobile Ticketing", "Official unreserved & local train tickets", "https://www.utsonmobile.indianrail.gov.in", isApp = true),
                OfficialLink("DigiYatra Portal", "Biometric seamless domestic airport entry", "https://www.digiyatrafoundation.com", isApp = true),
                OfficialLink("DGCA / AirSewa", "Passenger rights, refunds & flight grievance", "https://airsewa.gov.in"),
                OfficialLink("Incredible India", "Official tourism guides & destinations", "https://www.incredibleindia.gov.in")
            ),
            linkedCalculatorId = "trip"
        ),
        GuideTopic(
            id = "life_shopping_stay",
            categoryId = "lifestyle",
            title = "Online vs Offline Shopping & Hotel vs Homestay",
            summary = "Smart rules for big purchases, return policies & total trip stay budgeting.",
            badge = "Smart Spend",
            keyFacts = listOf(
                "Online Advantage" to "Card discounts, open-box delivery & wide choice",
                "Offline Advantage" to "Hands-on demo, instant pickup & local negotiation",
                "Trip Buffer Rule" to "Add 10–15% buffer for local cabs & tickets"
            ),
            highlights = listOf(
                "Always compare offline dealer net price (after GST & bank cashback) against online cart total—local stores often match.",
                "Use Open-Box Delivery for phones/laptops/appliances; record an unboxing video for high-value items.",
                "Choose homestays for longer group stays & kitchens; choose hotels for late-night check-in, work desk & predictable service."
            ),
            checklist = listOf(
                "Check seller rating, warranty authorization & 7-day replacement vs service-center policy.",
                "Confirm hotel/homestay total price WITH GST, breakfast, parking & cancellation cutoff.",
                "Calculate full group stay cost inside DECIDELY's Trip Budget Calculator."
            ),
            officialLinks = listOf(
                OfficialLink("National Consumer Helpline", "Report fake listings or refund delays", "https://consumerhelpline.gov.in"),
                OfficialLink("DigiLocker", "Store ID proofs & invoices securely for travel", "https://www.digilocker.gov.in", isApp = true)
            ),
            linkedCalculatorId = "trip"
        ),

        // ==================== 8. EDUCATION ====================
        GuideTopic(
            id = "edu_college_verify",
            categoryId = "education",
            title = "College & Course Comparison + Official Portals",
            summary = "Verify UGC/AICTE recognition, NIRF rankings, real placement ROI & fee totals.",
            badge = "Official Portals",
            keyFacts = listOf(
                "Degree Validity" to "UGC (general) & AICTE (tech/mgmt) approval",
                "Online/ODL Degrees" to "Must be listed under UGC-DEB approved list",
                "National Rankings" to "Check NIRF India rankings annually"
            ),
            highlights = listOf(
                "Never rely only on ads—check median placement package (not just 'highest package' outlier) and fee-to-salary ROI.",
                "Free government platforms (SWAYAM & NPTEL) offer IIT/IIM/central university courses—ideal for testing interest before paying ₹50k–₹2L.",
                "For degrees taken online/distance, confirm Academic Bank of Credits (ABC) ID integration and UGC-DEB status."
            ),
            checklist = listOf(
                "Verify university/college on UGC & AICTE official directories before paying any admission fee.",
                "Compare total 3–4 yr cost: tuition + hostel + mess + exam fees + laptop + education loan interest.",
                "Check NAAC grade & NIRF rank trend over the last 3 years.",
                "Message alumni on LinkedIn about real internship & placement support."
            ),
            officialLinks = listOf(
                OfficialLink("UGC Official Portal", "University recognition & UGC-DEB online list", "https://www.ugc.gov.in"),
                OfficialLink("AICTE India", "Technical, engineering & MBA institute approvals", "https://www.aicte-india.org"),
                OfficialLink("NIRF Rankings", "Official Ministry of Education college rankings", "https://www.nirfindia.org"),
                OfficialLink("SWAYAM Platform", "Free MOOC courses + university credit transfer", "https://swayam.gov.in", isApp = true),
                OfficialLink("NPTEL (IIT/IISc)", "Top engineering, CS & science certifications", "https://nptel.ac.in", isApp = true),
                OfficialLink("Academic Bank of Credits", "Official ABC credit wallet via DigiLocker", "https://www.abc.gov.in")
            ),
            linkedCalculatorId = "savings"
        ),
        GuideTopic(
            id = "edu_online_vs_offline",
            categoryId = "education",
            title = "Online vs Offline Education & Fees ROI",
            summary = "When self-paced certifications beat expensive bootcamps & how to fund fees smartly.",
            badge = "ROI Check",
            keyFacts = listOf(
                "Payback Rule" to "Aim to recover course fee within 12–18 mo",
                "Scholarships" to "Check NSP (National Scholarship Portal)",
                "Low-Cost Start" to "Try free SWAYAM/NPTEL track for 4 weeks first"
            ),
            highlights = listOf(
                "Offline campuses excel in peer network, lab access, hands-on trades, and structured accountability.",
                "Online programs save hostel/commute costs (~₹1L–₹2L/yr) and work best for working professionals & self-learners.",
                "Watch out for '100% placement guarantee' fine print—read ISA/refund clauses carefully."
            ),
            checklist = listOf(
                "Build 2–3 portfolio projects during the course instead of collecting certificates alone.",
                "Check National Scholarship Portal (NSP) for central/state scholarship eligibility.",
                "Save monthly in advance using the Savings Goal calculator to avoid high-rate personal loans."
            ),
            officialLinks = listOf(
                OfficialLink("National Scholarship Portal", "Official central & state scholarship portal", "https://scholarships.gov.in"),
                OfficialLink("Skill India Digital Hub", "Official skilling courses & job pathways", "https://www.skillindiadigital.gov.in", isApp = true),
                OfficialLink("DIKSHA App", "Free NCERT / school learning platform", "https://diksha.gov.in", isApp = true)
            ),
            linkedCalculatorId = "savings"
        ),

        // ==================== 9. BUSINESS & CAREER ====================
        GuideTopic(
            id = "biz_job_vs_business",
            categoryId = "business",
            title = "Job vs Business & Career Comparison",
            summary = "Runway buffer, opportunity cost, social security & real risk comparison.",
            badge = "Career Framework",
            keyFacts = listOf(
                "Personal Runway" to "Keep 9–12 mo living expenses before quitting",
                "Retirement Pillars" to "Check EPFO (salaried) & NPS / PPF (both)",
                "Skill Market" to "National Career Service (NCS) govt portal"
            ),
            highlights = listOf(
                "Salaried jobs offer predictable cashflow, employer EPF match, group health insurance & paid leave—factor those perks before comparing gross business revenue.",
                "Start small on weekends (MVP / pilot) to validate real paying customers before leasing offices or hiring staff.",
                "Compare career switches using 3-year skill growth, industry stability, location cost & work-life sustainability."
            ),
            checklist = listOf(
                "Separate personal health insurance from employer coverage before resigning.",
                "Calculate your bare-minimum monthly survival budget + loan EMIs.",
                "Stress-test 6 months of zero/low revenue using DECIDELY's Startup Profit calculator."
            ),
            officialLinks = listOf(
                OfficialLink("National Career Service", "Official jobs, skill guidance & career portal", "https://www.ncs.gov.in", isApp = true),
                OfficialLink("EPFO Member Portal", "Provident fund passbook, UAN & pension info", "https://www.epfindia.gov.in"),
                OfficialLink("eNPS (PFRDA)", "Official National Pension System portal", "https://www.npscra.nsdl.co.in")
            ),
            linkedCalculatorId = "margin"
        ),
        GuideTopic(
            id = "biz_msme_gst_startup",
            categoryId = "business",
            title = "Startup Costs, Profit Margin, Udyam & GST Guide",
            summary = "Official MSME thresholds, GST registration limits & DPIIT Startup India portals.",
            badge = "Official Thresholds",
            keyFacts = listOf(
                "Udyam Micro" to "Inv. ≤₹1 Cr & Turnover ≤₹5 Cr",
                "Udyam Small" to "Inv. ≤₹10 Cr & Turnover ≤₹50 Cr",
                "Udyam Medium" to "Inv. ≤₹50 Cr & Turnover ≤₹250 Cr",
                "GST Goods Limit" to "₹40L (normal states) | ₹20L (special states)",
                "GST Services Limit" to "₹20L (normal states) | ₹10L (special states)"
            ),
            highlights = listOf(
                "Udyam MSME registration is completely free on the official government portal—avoid paid lookalike agent sites.",
                "GST registration becomes mandatory regardless of turnover for inter-state taxable supplies & most e-commerce sellers.",
                "DPIIT Startup India recognition unlocks eligible tax/tender benefits & curated startup learning resources."
            ),
            checklist = listOf(
                "Separate business current account from personal UPI/savings from Day 1.",
                "Calculate break-even monthly revenue = Fixed Costs ÷ (1 − Variable Cost %).",
                "Keep a 20% working-capital buffer for delayed client payments & GST cycles.",
                "Confirm exact GST HSN/SAC rate & compliance rules with a qualified CA."
            ),
            officialLinks = listOf(
                OfficialLink("Udyam Registration (MSME)", "Free official government MSME registration", "https://udyamregistration.gov.in"),
                OfficialLink("GST Official Portal", "Registration, returns & taxpayer search", "https://www.gst.gov.in"),
                OfficialLink("Startup India (DPIIT)", "Recognition, schemes & incubator network", "https://www.startupindia.gov.in"),
                OfficialLink("GeM Portal", "Government e-Marketplace for B2G sales", "https://gem.gov.in"),
                OfficialLink("Mudra / JanSamarth", "Official credit-linked government schemes", "https://www.jansamarth.in")
            ),
            linkedCalculatorId = "margin"
        )
    )
}

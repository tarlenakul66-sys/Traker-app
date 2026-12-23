package com.example.data.category

internal object CategoryPagesB {
    val solar = CategoryPageContent(
        categoryId = "solar",
        heroSubtitle = "Rooftop solar sizing, PM Surya Ghar subsidy, net metering, electricity slabs & payback",
        dataLabel = "Educational Guide + Verified PM Surya Ghar Subsidies",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("PM Surya Ghar (pmsuryaghar.gov.in)", "MNRE India (mnre.gov.in)", "BEE India (beeindia.gov.in)"),
        education = TopicEducationSection(
            introduction = "Rooftop solar lets Indian households generate their own clean electricity from sunlight, dramatically reducing progressive monthly DISCOM bills for 20–25 years.",
            whatItMeansAndHowItWorks = "Photovoltaic (PV) solar panels convert sunlight into Direct Current (DC). An inverter converts DC into household Alternating Current (AC) powering fans, lights, ACs & appliances. Under Net Metering (On-Grid), excess daytime power exports to your utility grid and earns unit credits.",
            whyItMatters = "Electricity tariffs typically rise over time, and progressive slabs penalize usage above 300–500 units/month. Solar locks in a large share of your power cost for decades.",
            keyTerms = listOf(
                "kW (Kilowatt)" to "System capacity; 1 kW needs ~90–100 sq ft shadow-free roof & makes ~110–130 units/mo.",
                "Net Metering" to "Bi-directional meter tracks power imported from grid vs exported by your solar panels.",
                "ALMM / DCR Panels" to "Domestic-content panels listed under MNRE's approved list, required for central subsidy.",
                "On-Grid vs Off-Grid" to "On-Grid syncs with DISCOM (no battery); Off-Grid uses batteries for outage backup.",
                "Payback Period" to "Years until cumulative electricity bill savings recover your net out-of-pocket investment."
            ),
            classifications = listOf(
                "On-Grid (Grid-Tied) Solar: Lowest cost, net-metering, eligible for PM Surya Ghar subsidy",
                "Off-Grid Solar: Battery bank required, works during blackouts, no grid export",
                "Hybrid Solar: Grid connection + battery backup for both net-metering & outages",
                "Solar Panels: Mono-PERC, Bifacial, TOPCon (higher efficiency on tighter roofs)"
            ),
            howToChoose = "Check your average monthly electricity units across 12 months, inspect roof shading from 9 AM to 4 PM, evaluate outage frequency, and choose On-Grid (if grid is steady) or Hybrid (if frequent outages occur).",
            decisionFactors = listOf(
                "Average monthly consumption (kWh/units) & peak summer AC load",
                "Shadow-free south-facing roof space available (~95 sq ft per kW)",
                "Power outage frequency (determines On-Grid vs Hybrid)",
                "Eligibility for PM Surya Ghar residential DBT subsidy",
                "Installer track record, ALMM/DCR documentation & inverter warranty"
            ),
            costConsiderations = "Under verified PM Surya Ghar: Muft Bijli Yojana residential slabs, central subsidy is ₹30,000 for 1 kW, ₹60,000 for 2 kW, and capped at ₹78,000 for 3 kW and above (GHS/RWA common facilities: ₹18,000/kW up to 500 kW). Remember gross market cost varies by city, structure height & panel tech.",
            shortVsLongTerm = "Upfront investment feels significant, but typical On-Grid systems recover net cost in roughly 3–5 years (post-subsidy) and continue generating for 20–25 years with minimal upkeep.",
            realLifeExamples = listOf(
                "Monthly bill ~₹3,500–₹4,500 (~400–500 units): A 3 kW On-Grid system produces ~330–390 units/mo and unlocks the maximum ₹78,000 central residential subsidy.",
                "Rural home with 4-hour daily power cuts: A 2–3 kW Hybrid/Off-Grid system with lithium or tubular battery keeps fans, fridge & lights alive when the grid drops.",
                "Housing society lift & corridor load: GHS/RWA qualifies under ₹18,000/kW subsidy (up to 500 kW)."
            ),
            commonMistakes = listOf(
                "Applying via unofficial middlemen instead of the official pmsuryaghar.gov.in national portal.",
                "Installing panels under water-tank or parapet wall shadows—dropping output 20–50%.",
                "Buying On-Grid assuming it runs during power cuts (standard On-Grid shuts off for lineman safety!).",
                "Skipping DCR/ALMM certificate check, disqualifying the subsidy claim."
            ),
            faqs = listOf(
                TopicFaq("What is the PM Surya Ghar subsidy amount?", "Residential DBT subsidy is ₹30,000 for 1 kW, ₹60,000 for 2 kW, and capped at ₹78,000 for 3 kW and above. Group Housing Societies/RWAs receive ₹18,000/kW up to 500 kW."),
                TopicFaq("Does an On-Grid solar system work during a power cut?", "No. On-Grid inverters automatically shut down during grid outages (anti-islanding safety) to protect utility workers repairing lines. You need a Hybrid/Off-Grid system with batteries for backup."),
                TopicFaq("How often do solar panels need cleaning?", "In dusty Indian cities, rinsing/wiping panels gently with water every 2–4 weeks (early morning or evening) helps preserve peak output.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("On-Grid (Net Metered)", "Solar panels + grid-tied inverter connected to utility meter.", "Powers home first; exports surplus units to grid for bill credits.", listOf("Lowest installation cost", "Eligible for PM Surya Ghar subsidy", "Fastest payback (~3–5 yrs est.)"), listOf("No backup during power cuts", "Requires DISCOM net-meter approval"), "Urban/semi-urban homes with steady grid power"),
            OptionTypeCard("Off-Grid Solar", "Standalone panels + charge controller + battery bank.", "Stores daytime solar energy in batteries for night/outage use.", listOf("Independent of grid outages", "Ideal for remote areas"), listOf("Higher battery cost & replacement every 4–8 yrs", "Wastes excess power once full"), "Areas with frequent/long daily blackouts"),
            OptionTypeCard("Hybrid Solar", "Grid-tied inverter + battery storage combined.", "Uses battery during outages AND exports extra power when grid is live.", listOf("Best of both worlds: backup + net billing"), listOf("Highest upfront investment", "Longer payback period"), "Homes needing both outage backup and bill savings")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "On-Grid vs Off-Grid vs Hybrid Solar",
                headers = listOf("Feature", "On-Grid", "Off-Grid", "Hybrid"),
                rows = listOf(
                    listOf("Battery Needed", "No", "Yes", "Yes"),
                    listOf("Works in Power Cut", "No (safety shutoff)", "Yes", "Yes"),
                    listOf("PM Surya Ghar Subsidy", "Yes (eligible)", "Generally No*", "Check portal rules"),
                    listOf("Upfront Cost", "Lowest", "Moderate–High", "Highest"),
                    listOf("Payback Period*", "3–5 yrs", "6–9 yrs", "5–8 yrs")
                ),
                simpleExplanation = "*Verify exact state DISCOM & subsidy eligibility on pmsuryaghar.gov.in before signing.",
                isEstimatedDemo = true
            ),
            ComparisonTableBlock(
                title = "PM Surya Ghar Official Residential Subsidy Slabs",
                headers = listOf("System Size", "Subsidy Amount (DBT)", "Category"),
                rows = listOf(
                    listOf("1 kW", "₹30,000", "Residential Household"),
                    listOf("2 kW", "₹60,000", "Residential Household"),
                    listOf("3 kW & above", "₹78,000 (Maximum Cap)", "Residential Household"),
                    listOf("Up to 500 kW", "₹18,000 / kW", "GHS / RWA Common Facilities")
                ),
                simpleExplanation = "Verified government DBT subsidy slabs published under PM Surya Ghar: Muft Bijli Yojana."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("On-Grid Solar", listOf("Lowest capital cost", "No battery replacement headache", "Fastest ROI & subsidy eligible"), listOf("Turns off during power cuts", "DISCOM meter approvals take time"), "Reliable-grid homeowners with ₹2,500+ monthly bills", "Frequent-blackout locations needing backup without separate inverter"),
            ProsConsEntry("Off-Grid / Hybrid", listOf("Power backup during outages", "Less reliance on rising grid tariffs"), listOf("Heavy battery cost & space needed", "Batteries wear out faster than panels"), "Semi-urban/rural areas with frequent grid cuts", "Low-bill urban flats where a simple On-Grid or BLDC upgrade wins")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("Elevated high-rise GI structure fabrication", "DISCOM application, net-meter testing & load-enhancement fees", "AC/DC lightning arrestors, earthing pits & long cable runs"),
            maintenanceCosts = listOf("Routine panel water cleaning (dust/bird droppings)", "Battery water topping (if lead-acid) & replacement after 4–8 yrs"),
            warrantyInfo = listOf("Solar panels: ~25-year linear performance warranty typical", "Inverters: 5–10 years typical (check brand service speed)"),
            safetyConsiderations = listOf("Dedicated chemical earthing + lightning arrestor + DC/AC SPD surge protectors", "Never walk on panels or clean hot panels with cold water midday"),
            purchasingMistakes = listOf("Picking installer purely on lowest ₹/W quote with weak mounting/cables", "Not confirming sanctioned load matches requested solar kW"),
            importantDocuments = listOf("Recent DISCOM electricity bill, property ownership proof, bank passbook for DBT", "ALMM/DCR panel serial list, inverter warranty & net-metering agreement"),
            financialRisks = listOf("Delayed subsidy credit if portal steps or DCR proofs are incomplete", "Shading from newly constructed neighboring floors"),
            longTermExpenses = listOf("Inverter repair/replacement around Year 8–12", "Annual roof waterproofing checks around anchor bolts"),
            preDecisionChecks = listOf("Apply only via pmsuryaghar.gov.in", "Measure shadow-free area between 9 AM–4 PM", "Get itemized quotes from 3 empanelled vendors", "Verify warranty & net-metering timeline in writing")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Audit 12-Month Units", "Average your monthly kWh (units) across summer, monsoon & winter bills."),
            DecisionStep(2, "Check Roof & Shadow", "Ensure ~90–100 sq ft shadow-free area per kW with sturdy RCC/sheet strength."),
            DecisionStep(3, "Pick System Type", "Select On-Grid for steady grid savings, or Hybrid/Off-Grid if outages are frequent."),
            DecisionStep(4, "Size kW & Subsidy", "Use the Solar kW & Solar Payback calculators below to check net cost & ROI."),
            DecisionStep(5, "Compare 3 Empanelled Vendors", "Compare panel tech (ALMM/DCR), GI structure thickness, inverter brand & earthing."),
            DecisionStep(6, "Register via Official Portal", "Submit on pmsuryaghar.gov.in, track net-meter commissioning & DBT subsidy credit.")
        ),
        calculatorIds = listOf("solar", "solar_payback", "electricity"),
        linkedComparisonIds = listOf("solar_on_vs_off"),
        topWebsites = listOf(
            RecommendedWebsite("PM Surya Ghar Portal", "SG", "pmsuryaghar.gov.in", WebsiteType.OFFICIAL, "Official national portal for residential rooftop solar subsidy & empanelled vendors.", "Apply for ₹30k–₹78k subsidy, select registered vendors & track net-meter status.", "The ONLY authorized government portal for central residential solar DBT.", "https://pmsuryaghar.gov.in"),
            RecommendedWebsite("MNRE India", "MN", "mnre.gov.in", WebsiteType.OFFICIAL, "Ministry of New & Renewable Energy policy, ALMM lists & official notifications.", "Verify approved solar module lists, technical standards & scheme updates.", "Primary government policy source for India's renewable sector.", "https://mnre.gov.in"),
            RecommendedWebsite("BEE India", "BE", "beeindia.gov.in", WebsiteType.OFFICIAL, "Bureau of Energy Efficiency star labels & energy conservation guidelines.", "Check appliance efficiency ratings to cut electricity demand before sizing solar.", "Cutting wasted units first makes your solar system smaller & cheaper.", "https://www.beeindia.gov.in"),
            RecommendedWebsite("Mercom India", "MI", "mercomindia.com", WebsiteType.INDEPENDENT_GUIDE, "Solar & clean-energy market research, policy news & tariff tracker for India.", "Read neutral updates on panel pricing trends, net metering policies & grid news.", "Credible industry analysis free from single-vendor sales bias.", "https://mercomindia.com"),
            RecommendedWebsite("Saur Energy", "SE", "saurenergy.com", WebsiteType.INDEPENDENT_GUIDE, "Independent Indian renewable energy publication covering residential & utility solar.", "Explore policy explainers, inverter/panel technology comparisons & solar news.", "Helpful educational resource for staying current on Indian solar updates.", "https://www.saurenergy.com")
        ),
        websiteDisclaimer = "PM Surya Ghar, MNRE, and BEE are official Government of India bodies. Mercom India and Saur Energy are independent clean-energy news & research publications.",
        aiTitle = "Solar & Energy AI",
        aiScopeSummary = "Solar kW sizing, PM Surya Ghar subsidy, On-Grid vs Off-Grid, bills & payback.",
        aiGroundFacts = "Verified PM Surya Ghar residential DBT subsidy: 1 kW = ₹30,000; 2 kW = ₹60,000; 3 kW+ = ₹78,000 cap; GHS/RWA = ₹18,000/kW up to 500 kW. 1 kW needs ~90-100 sq ft shadow-free area & generates ~110-130 units/mo avg. On-Grid does NOT work in power cuts (anti-islanding safety). Official portal: pmsuryaghar.gov.in, mnre.gov.in, beeindia.gov.in.",
        aiStarterPrompts = listOf("How much subsidy for 3 kW solar?", "On-Grid vs Hybrid for power cuts?", "My bill is ₹4,200—what kW do I need?", "सोलर पॅनलसाठी सबसिडी किती मिळते?")
    )

    val home = CategoryPageContent(
        categoryId = "home",
        heroSubtitle = "Rent vs Buy, Flat vs Independent House, home loans, RERA & construction budgeting",
        dataLabel = "Educational Guide + NHB/PMAY/MoHUA Official Sources",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("NHB (nhb.org.in)", "PMAY Urban 2.0 (pmay-urban.gov.in)", "MoHUA (mohua.gov.in)", "RBI (rbi.org.in)"),
        education = TopicEducationSection(
            introduction = "Property is usually the largest financial commitment a household makes. Deciding between renting vs buying, or building an independent house vs buying a flat, affects both monthly cashflow and career mobility for decades.",
            whatItMeansAndHowItWorks = "Real estate combines shelter utility with long-term illiquid capital. Ownership adds upfront taxes (stamp duty, registration, GST on under-construction), loan interest, and upkeep—offset over time by rent saved and potential appreciation.",
            whyItMatters = "Rushing into an oversized home loan (>40% of income) or skipping RERA/legal verification can trap families in cashflow stress or delayed construction.",
            keyTerms = listOf(
                "Carpet Area" to "Actual usable floor area inside walls—always compare price on carpet area, not super built-up.",
                "RERA" to "Real Estate Regulatory Authority protecting buyers with mandatory project disclosures.",
                "OC / CC" to "Occupancy Certificate (safe/legal to live in) & Commencement Certificate.",
                "Rental Yield" to "(Annual Rent ÷ Property Value) × 100 — often ~2.5%–3.5% in Indian metros.",
                "Stamp Duty & Reg." to "Mandatory state taxes (~5–8% typical) paid in addition to agreement value."
            ),
            classifications = listOf(
                "Housing: Renting vs Buying (Ready-to-Move vs Under-Construction)",
                "Property Type: Apartment/Flat, Row House, Independent Villa/Plot + Build",
                "Financing: Repo-Linked Floating Home Loan vs Fixed Rate vs Self-Funded"
            ),
            howToChoose = "Evaluate how long you expect to stay in the city (≥7–10 yrs favors buying), compare monthly rent vs EMI + maintenance, verify clear land title & RERA ID, and leave a healthy safety buffer after down payment + registration.",
            decisionFactors = listOf(
                "Career/city stability (frequent moves strongly favor renting)",
                "All-in cash required (20% down payment + ~6–8% taxes + interiors)",
                "Rental yield vs home loan interest rate",
                "Legal safety: RERA, title deed, OC, encumbrance certificate",
                "Water supply, commute time, drainage & future neighborhood infra"
            ),
            costConsiderations = "Beyond flat price, budget ~6–8% for stamp duty/registration, 1–5% GST (under-construction), ₹2L–₹8L+ for interiors/modular kitchen, and annual property tax + society maintenance.",
            shortVsLongTerm = "Over 3–5 years, buying rarely beats renting due to upfront transaction taxes and heavy early-year loan interest. Over 10–20 years in a steady city, ownership builds permanent security and debt-free shelter.",
            realLifeExamples = listOf(
                "₹65L flat vs ₹22,000/mo rent: 20-yr loan EMI (~₹44k–₹46k) + maintenance is roughly double the rent—buying makes sense if staying long-term & income absorbs EMI comfortably.",
                "Building 1,200 sq ft house: At indicative ₹2,000/sq ft standard finish (~₹24L) + 10% buffer (~₹2.4L), keep ₹26.4L ready plus land & municipal approval fees."
            ),
            commonMistakes = listOf(
                "Comparing price per 'super built-up sq ft' instead of actual RERA carpet area.",
                "Spending 100% of savings on down payment with zero money for registration or emergencies.",
                "Skipping independent property lawyer title verification before paying booking token.",
                "Underestimating construction cost escalation without a 10–15% contingency buffer."
            ),
            faqs = listOf(
                TopicFaq("Are floating-rate home loan prepayments penalized?", "Per RBI guidelines, banks/HFCs cannot charge prepayment/foreclosure penalties on floating-rate home loans sanctioned to individual borrowers for non-business purposes."),
                TopicFaq("Ready-to-move vs under-construction?", "Ready-to-move carries zero construction delay risk and no GST on completed OC properties. Under-construction can cost less upfront but carries completion delay risk."),
                TopicFaq("What should be the minimum buffer when constructing a house?", "Set aside 10–15% above contractor estimates for soil surprises, material price spikes, approvals, and finishing upgrades.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Renting + Investing Difference", "Pay monthly rent and invest saved down payment/EMI gap.", "Preserves career flexibility and liquid portfolio.", listOf("No heavy stamp duty or EMI lock-in", "Easy to relocate for career/school"), listOf("Annual rent hikes (~5–8%)", "No permanent ownership"), "Mobile professionals & stays <7 years"),
            OptionTypeCard("Apartment / Flat", "Owned unit inside a managed residential society.", "Shared land, lifts, security & amenities maintained via monthly dues.", listOf("Turnkey security & community", "Easier home loans & resale"), listOf("Ongoing society maintenance", "No independent plot expansion"), "Urban families wanting gated convenience"),
            OptionTypeCard("Independent House / Self-Build", "Full ownership of both plot/land and structure.", "Custom layout, privacy & expansion freedom.", listOf("Land typically appreciates better", "Zero society restrictions"), listOf("Self-managed security, water & repairs", "Construction monitoring effort"), "Tier-2/3 homeowners & multi-generational families")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Rent vs Buy vs Independent Build",
                headers = listOf("Factor", "Renting", "Ready Flat", "Self-Build House"),
                rows = listOf(
                    listOf("Upfront Cash", "Deposit (2–6 mo)", "20% + ~6–8% tax", "Plot + staged build"),
                    listOf("Flexibility", "Very High", "Low", "Very Low"),
                    listOf("Maintenance", "Landlord (major)", "Society dues", "100% owner"),
                    listOf("Legal Check", "Rental agreement", "RERA + OC + Title", "Land Title + Plan")
                ),
                simpleExplanation = "Choose renting for mobility, flats for convenience, and self-build for long-term land ownership."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Buying a Home", listOf("Permanent housing security", "Fixed asset & eventual rent-free retirement", "Eligible tax benefits depending on regime"), listOf("High upfront taxes & illiquidity", "Long-term debt & maintenance burden"), "Long-term city residents with stable income & 20%+ down payment", "Uncertain job location or EMI pushing above 40% take-home"),
            ProsConsEntry("Renting", listOf("High liquidity & relocation freedom", "Zero major repair surprises"), listOf("Landlord controls lease renewal", "No equity from rent payments"), "Early career, metro high-price areas & short horizons", "Retirees seeking permanent stability without annual moves")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("Stamp duty, registration, lawyer fee, society share transfer & GST (under-construction)", "Modular kitchen, wardrobes, electrical fittings & AC piping", "Home loan processing, valuation & legal fees"),
            maintenanceCosts = listOf("Monthly society maintenance & sinking/corpus fund", "Exterior painting, plumbing & waterproofing every 5–7 years"),
            warrantyInfo = listOf("RERA includes structural defect liability rules (typically 5 yrs from possession—check State RERA)"),
            safetyConsiderations = listOf("Verify fire NOC, earthquake-zone structural design & flood-zone history", "Check neighborhood lighting, drainage & water table"),
            purchasingMistakes = listOf("Relying only on builder brochures without visiting the site in monsoon/rush hour", "Signing one-sided allotment letters without legal review"),
            importantDocuments = listOf("Sale Deed, Title Search Report, Encumbrance Certificate (EC)", "RERA Registration, Approved Plan, CC & OC", "Property Tax receipts & Society NOC"),
            financialRisks = listOf("Interest-rate spikes stretching floating loan tenure", "Builder insolvency delaying under-construction flats"),
            longTermExpenses = listOf("Municipal property tax, major society repairs & home insurance"),
            preDecisionChecks = listOf("Verify project on official State RERA portal", "Test commute at peak morning/evening hours", "Keep 10–15% buffer above construction/interior quotes", "Run Rent vs Buy, EMI & Construction calculators below")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Confirm Stay Horizon", "Staying <7 yrs usually favors renting; 10+ yrs strengthens the case to buy."),
            DecisionStep(2, "Check Down Payment + Extras", "Ensure savings cover 20% down + ~7% taxes + interiors + 6-mo emergency fund."),
            DecisionStep(3, "Compare Flat vs Build", "Weigh society convenience against land value and construction management."),
            DecisionStep(4, "Run Rent vs Buy Math", "Use the Rent vs Buy, EMI & Construction Cost calculators below."),
            DecisionStep(5, "Audit Legal & RERA", "Hire an independent lawyer to verify Title, EC, RERA, OC & CC."),
            DecisionStep(6, "Compare 3+ Lenders", "Check repo-linked floating spreads, processing fees & prepayment rules.")
        ),
        calculatorIds = listOf("rent_vs_buy", "emi", "construction", "inflation"),
        linkedComparisonIds = listOf("rent_vs_buy_home"),
        topWebsites = listOf(
            RecommendedWebsite("National Housing Bank", "NH", "nhb.org.in", WebsiteType.OFFICIAL, "India's apex housing finance regulator publishing RESIDEX price trends.", "Track housing price index trends, HFC directory & homebuyer awareness info.", "Trusted official benchmark for housing finance & city price trends.", "https://www.nhb.org.in"),
            RecommendedWebsite("PMAY Urban 2.0", "PM", "pmay-urban.gov.in", WebsiteType.OFFICIAL, "Official Ministry housing scheme portal for eligible urban families.", "Verify eligibility rules, interest subsidy details & application steps.", "Authoritative government site to avoid fraudulent middlemen.", "https://pmay-urban.gov.in"),
            RecommendedWebsite("99acres", "99", "99acres.com", WebsiteType.MARKETPLACE, "Major Indian property listing & rental marketplace.", "Explore resale/new projects, local price-per-sq-ft trends & rent ranges.", "Large listing volume useful for benchmarking local market prices.", "https://www.99acres.com"),
            RecommendedWebsite("Magicbricks", "MB", "magicbricks.com", WebsiteType.MARKETPLACE, "Popular real-estate portal for buying, renting & locality reviews.", "Compare flat rents, society amenities & locality trend charts.", "Strong secondary reference for rental yield & asking-price checks.", "https://www.magicbricks.com"),
            RecommendedWebsite("Housing.com", "HS", "housing.com", WebsiteType.MARKETPLACE, "Digital real-estate marketplace with map search & project details.", "Browse verified listings, RERA IDs & neighborhood insights.", "Clean map-first experience to compare commute radius & pricing.", "https://housing.com")
        ),
        websiteDisclaimer = "NHB and PMAY Urban 2.0 are official Government portals. 99acres, Magicbricks & Housing.com are commercial listing marketplaces—always verify legal title & project status on your official State RERA website.",
        aiTitle = "Home & Property AI",
        aiScopeSummary = "Rent vs Buy, Flat vs House, Home Loans, RERA checks & Construction Cost.",
        aiGroundFacts = "Official sources: nhb.org.in, pmay-urban.gov.in, mohua.gov.in (State RERA directory). RBI bars prepayment penalty on individual floating-rate home loans. Typical stamp duty + registration is ~5-8% depending on state. Indicative construction rates: Basic ₹1,500-1,800, Standard ₹1,900-2,400, Premium ₹2,500+/sq ft.",
        aiStarterPrompts = listOf("Rent ₹22k vs Buy ₹65L flat?", "Flat vs Independent house pros & cons?", "Checklist before paying flat booking token?", "बांधकाम खर्चाचा अंदाज कसा काढायचा?")
    )

    val technology = CategoryPageContent(
        categoryId = "technology",
        heroSubtitle = "Smartphones, laptops, desktops, tablets, processors & real price-vs-performance",
        dataLabel = "Educational Guide + BIS/Sanchar Saathi Official Checks",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("BIS Care (bis.gov.in)", "Sanchar Saathi (sancharsaathi.gov.in)", "Gadgets 360 / GSMArena / Digit"),
        education = TopicEducationSection(
            introduction = "Tech specs are flooded with big marketing numbers—megapixels, peak clock speeds, and benchmark scores. Smart buying translates specs into real daily longevity: smooth multitasking, battery health, display comfort, software updates & repair cost.",
            whatItMeansAndHowItWorks = "Every phone or computer balances 4 pillars: Compute (CPU/GPU/RAM), Storage speed (NVMe/UFS), Display/Thermals (brightness, cooling), and Longevity (OS security updates, build quality, upgradeability).",
            whyItMatters = "Picking an older processor or soldered 8 GB RAM today can force a frustrating replacement 2–3 years early—costing far more than buying balanced specs upfront.",
            keyTerms = listOf(
                "RAM & Upgradeability" to "Memory for multitasking; check if RAM is soldered or upgradeable on laptops.",
                "GPU TGP (Wattage)" to "Higher GPU power limits often boost gaming FPS more than sticker model names.",
                "NVMe SSD / UFS Storage" to "Faster read/write storage drastically improves boot & app loading speed.",
                "OS Update Window" to "Years of Android/iOS security & feature updates keeping the device safe.",
                "5G Bands (India)" to "Support for n78/n77/n28 ensures smooth nationwide carrier compatibility."
            ),
            classifications = listOf(
                "Smartphones: Budget (<₹15k), Value Mid-Range (₹15k–₹35k), Flagship Killer & Flagship",
                "Computers: Thin-and-Light Laptop, Gaming Laptop, Desktop PC, All-in-One",
                "Tablets: Reading/Media Tablet vs Stylus Note-Taking / Productivity Tablet"
            ),
            howToChoose = "Start with your actual workload (calls/study/coding/gaming/video editing), pick the minimum RAM & storage for 4 years of comfort, compare official repair costs & update policy, and avoid paying flagship prices for features you rarely use.",
            decisionFactors = listOf(
                "Primary use case (battery portability vs raw sustained gaming/rendering)",
                "RAM (16 GB ideal for laptops; 8 GB+ for phones) & storage headroom",
                "Thermals & display brightness (≥300 nits laptop, ≥1000 nits outdoor phone)",
                "Software update years & brand service center reach",
                "Total accessories cost (charger, case, monitor/UPS for desktop)"
            ),
            costConsiderations = "Include missing chargers (₹1,500–₹2,500), protective cases/bags, external SSD/backup drives, and extended warranty for expensive OLED/laptop displays.",
            shortVsLongTerm = "Cheap laptops with 8 GB soldered RAM or slow HDDs feel sluggish fast. Spending slightly more on 16 GB RAM + 512 GB NVMe SSD + good keyboard easily adds 2–3 extra productive years.",
            realLifeExamples = listOf(
                "Student coding & light gaming under ₹45k–₹55k: Modern efficient CPU + 16 GB RAM + upgradeable SSD slot beats a heavier older GPU laptop with dim display.",
                "Heavy home gamer & video editor: A Desktop PC delivers stronger cooling, upgradeable GPU & better ₹/performance—add a UPS for power cuts.",
                "Long-term smartphone user: A ₹25k–₹32k phone with 4–5 yrs updates & good service covers ~85% of flagship needs at 40% of the price."
            ),
            commonMistakes = listOf(
                "Judging smartphone cameras purely by megapixel count (108 MP / 200 MP) instead of sensor size & processing.",
                "Ignoring charger wattage, RAM solder status, or laptop display color accuracy (45% NTSC vs 100% sRGB).",
                "Buying a tablet expecting it to fully replace Excel, coding IDEs & desktop software.",
                "Forgetting to verify IMEI authenticity on Sanchar Saathi for used phones."
            ),
            faqs = listOf(
                TopicFaq("Android vs iPhone—which lasts longer?", "Both flagship iPhones and leading Android brands (Pixel/Samsung) now offer 5–7 years of OS/security updates. iPhone typically retains higher resale value; Android offers broader budget choices and cheaper repairs."),
                TopicFaq("Laptop vs Desktop for ₹50,000?", "Desktops give much better cooling, larger screen, and easy part upgrades—best if you work from one desk. Laptops win whenever you commute to college, office, or travel."),
                TopicFaq("Is 8 GB RAM enough for a new laptop?", "For basic browsing yes, but for Chrome + coding/Office/study lasting 4–5 years, 16 GB RAM is strongly recommended.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Android Smartphone", "Wide ecosystem across ₹8k to ₹1.5L+ from multiple brands.", "Runs Android with high charging speeds & customization.", listOf("Huge choice at every budget", "Fast charging & expandable options", "Generally cheaper third-party/brand repairs"), listOf("Resale drops faster on mid-range models", "Update duration varies by brand"), "Value seekers, customizers & broad budget tiers"),
            OptionTypeCard("iPhone (iOS)", "Apple smartphones built tightly with iOS & Apple silicon.", "Optimized hardware-software stack with strong video & ecosystem sync.", listOf("Top video stabilization & app polish", "Strong long-term resale value", "Seamless Mac/iPad sync"), listOf("High purchase & repair cost", "Base storage upgrades are pricey"), "Video creators, Mac users & long-term flagship buyers"),
            OptionTypeCard("Laptop", "Portable all-in-one computer with battery & display.", "Balances compact cooling, battery life & travel mobility.", listOf("Works anywhere + survives power cuts", "Single neat footprint"), listOf("Limited upgrades & thermal throttling", "Expensive motherboard repairs"), "Students, commuters & remote professionals"),
            OptionTypeCard("Desktop PC", "Modular tower + separate monitor, keyboard & UPS.", "Full-size cooling unlocks sustained CPU/GPU performance.", listOf("Best ₹/performance & cooling", "Upgrade GPU/RAM/SSD one part at a time"), listOf("Zero portability", "Needs dedicated desk & UPS"), "Gamers, editors & heavy home workstation users"),
            OptionTypeCard("Tablet", "Touch-first slate for reading, media & stylus notes.", "Mobile-class chip with large portable display & long battery.", listOf("Instant-on, light & great for PDFs/notes", "Long battery life"), listOf("Limited desktop-grade software & multitasking"), "Students annotating notes, readers & media travel")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Android vs iPhone (General Ecosystem)",
                headers = listOf("Factor", "Android", "iPhone (iOS)"),
                rows = listOf(
                    listOf("Price Range", "₹8k to ₹1.5L+*", "₹45k to ₹1.5L+*"),
                    listOf("Repair Costs", "Lower–Moderate", "Higher (esp. glass/board)"),
                    listOf("Resale Value", "Moderate", "High"),
                    listOf("Customization", "High", "Streamlined / Controlled")
                ),
                simpleExplanation = "*Indicative market tiers. Check current official MRP & trade-in quotes before buying.",
                isEstimatedDemo = true
            ),
            ComparisonTableBlock(
                title = "Laptop vs Desktop vs Tablet",
                headers = listOf("Factor", "Laptop", "Desktop PC", "Tablet"),
                rows = listOf(
                    listOf("Portability", "High", "None", "Highest"),
                    listOf("Upgradeability", "Limited", "Full modular", "None"),
                    listOf("Price / Perf.", "Good", "Best", "Task-limited"),
                    listOf("Heavy Coding/CAD", "Yes", "Best", "Limited")
                ),
                simpleExplanation = "Choose desktop for power per rupee, laptop for all-round work, tablet as a companion."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Mid-Range Phone (₹20k–₹35k)", listOf("Best performance-per-rupee sweet spot", "Lower financial worry if lost/damaged"), listOf("Not as strong in low-light/zoom video vs flagships"), "Most everyday Indian users", "Pro mobile filmmakers or heavy prestige buyers"),
            ProsConsEntry("Gaming Laptop", listOf("Portable high performance for CAD/editing/games"), listOf("Heavy charger, loud fans & short unplugged battery (3–5 hrs)"), "Hostel students & travelers needing GPU power", "All-day café/lecture note-takers wanting light weight")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("Separate fast charger adapter, laptop sleeve/cooling pad, UPS for desktop", "Out-of-warranty OLED screen or motherboard replacements"),
            maintenanceCosts = listOf("Laptop thermal paste & fan dust cleaning every 18–24 months", "Phone battery replacement every 3–4 yrs to restore runtime"),
            warrantyInfo = listOf("Standard 1-yr brand warranty; check ADP (Accidental Damage Protection) for laptops"),
            safetyConsiderations = listOf("Verify CRS/BIS registration via BIS Care & IMEI via Sanchar Saathi for used phones", "Use genuine BIS-certified chargers to avoid overheating"),
            purchasingMistakes = listOf("Buying last-gen display stock purely for big % discount sticker", "Skipping keyboard/screen brightness check before online purchase"),
            importantDocuments = listOf("GST invoice with serial/IMEI number", "Box barcode photo & ADP/extended warranty email"),
            financialRisks = listOf("Overpaying via high-APR EMIs on fast-depreciating gadgets"),
            longTermExpenses = listOf("Cloud storage subscriptions (Google One / iCloud) & paid software"),
            preDecisionChecks = listOf("Confirm 5G bands, RAM upgradeability & GPU wattage", "Check official spare-part screen replacement price", "Verify seller & open-box delivery policy")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "List Core Workloads", "Be honest: heavy games/4K editing or everyday docs, browser, calls & study?"),
            DecisionStep(2, "Set Hard Budget", "Include accessories, charger, case & optional ADP protection."),
            DecisionStep(3, "Filter Non-Negotiables", "RAM/storage minimums, battery runtime, 5G bands & display brightness."),
            DecisionStep(4, "Compare 3 Devices", "Use Smartprix, 91mobiles & GSMArena to inspect independent real-world specs."),
            DecisionStep(5, "Check TCO & Repair Price", "Run TCO calculator below over 3–5 years of expected ownership."),
            DecisionStep(6, "Verify Authentic Unit", "Record unboxing / open-box delivery & check serial/IMEI on official brand site.")
        ),
        calculatorIds = listOf("tco", "cash_vs_emi", "running_cost"),
        linkedComparisonIds = listOf("android_vs_iphone", "laptop_under_45k"),
        topWebsites = listOf(
            RecommendedWebsite("Smartprix", "SP", "smartprix.com", WebsiteType.COMPARISON, "Indian gadget price & specification comparison portal.", "Compare phones, laptops & tablets side-by-side and track store prices.", "Clean spec-sheet diffing across major Indian retailers.", "https://www.smartprix.com"),
            RecommendedWebsite("91mobiles", "91", "91mobiles.com", WebsiteType.COMPARISON, "Major Indian smartphone & gadget comparison site with spec scores.", "Filter devices by budget, processor, 5G bands & camera features.", "Popular Indian market coverage for budget & mid-range releases.", "https://www.91mobiles.com"),
            RecommendedWebsite("GSMArena", "GM", "gsmarena.com", WebsiteType.INDEPENDENT_GUIDE, "Global mobile database known for lab battery, screen & camera tests.", "Check detailed hardware specs, brightness nits & endurance tests.", "Neutral technical depth—useful for verifying exact sensors & charging curves.", "https://www.gsmarena.com"),
            RecommendedWebsite("Digit", "DG", "digit.in", WebsiteType.INDEPENDENT_GUIDE, "Long-running Indian tech magazine covering laptops, PCs & phones.", "Read benchmark reviews, buyer guides & PC component explainers.", "Strong focus on Indian pricing tiers and practical performance tests.", "https://www.digit.in"),
            RecommendedWebsite("Gadgets 360", "G3", "gadgets360.com", WebsiteType.INDEPENDENT_GUIDE, "Indian tech news, launch tracker & review publication.", "Read daily India launch specs, prices & long-term review verdicts.", "Good coverage of India-specific SKUs, carrier updates & software rollouts.", "https://www.gadgets360.com")
        ),
        websiteDisclaimer = "Above portals are comparison & independent tech review websites (affiliate links may exist on store buttons). Always verify IMEI/CRS compliance via Sanchar Saathi (sancharsaathi.gov.in) & BIS Care (bis.gov.in).",
        aiTitle = "Technology AI",
        aiScopeSummary = "Android vs iPhone, laptops, desktops, tablets, processors, gaming & value specs.",
        aiGroundFacts = "Official verification portals: sancharsaathi.gov.in (IMEI/CEIR), bis.gov.in (CRS safety). General tips: 16 GB RAM + 512 GB NVMe SSD ideal for laptops lasting 4-5 yrs; GPU TGP wattage matters in gaming laptops; check n78/n77/n28 5G bands. Never invent exact live store prices—give ranges clearly as estimates.",
        aiStarterPrompts = listOf("Laptop vs Desktop for ₹50,000?", "Android vs iPhone for 5-year use?", "What specs matter in a study laptop?", "₹40,000 मध्ये गेमिंग आणि अभ्यासासाठी लॅपटॉप?")
    )
}

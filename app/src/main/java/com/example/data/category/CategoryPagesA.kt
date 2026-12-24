package com.example.data.category

internal object CategoryPagesA {
    val products = CategoryPageContent(
        categoryId = "products",
        heroSubtitle = "Appliances, ACs, refrigerators, washing machines & buying durability in India",
        dataLabel = "Educational Guide + Verified BEE Rules + Demo Benchmarks",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("BEE India (beeindia.gov.in)", "BIS Care (bis.gov.in)", "National Consumer Helpline (consumerhelpline.gov.in)"),
        education = TopicEducationSection(
            introduction = "Smart product buying means evaluating how an appliance performs over 5 to 10 years—not just comparing today's sticker price or discount banner. In Indian homes, electricity tariffs, voltage fluctuations, water hardness, climate humidity, and local service availability decide true satisfaction.",
            whatItMeansAndHowItWorks = "Home appliances convert electricity (and sometimes water or gas) into daily comfort—cooling rooms, preserving food, or cleaning laundry. Efficiency ratings like BEE Stars and ISEER measure how much output you get per unit (kWh) of electricity consumed, directly impacting your monthly DISCOM bill.",
            whyItMatters = "A slightly cheaper low-efficiency AC or washing machine often consumes more power, requires frequent repairs, or lacks spare parts after 3 years—costing ₹10,000–₹25,000 extra over its lifetime.",
            keyTerms = listOf(
                "BEE Star Rating" to "Official 1–5 star label showing energy efficiency; higher stars mean lower annual kWh usage.",
                "ISEER" to "Indian Seasonal Energy Efficiency Ratio for ACs—higher ISEER means cheaper cooling per rupee.",
                "Inverter Compressor/Motor" to "Adjusts speed smoothly based on load instead of switching ON/OFF at full power.",
                "Comprehensive Warranty" to "Covers parts + labor (typically Year 1); different from 5–10 yr compressor-only warranty.",
                "TCO (Total Ownership Cost)" to "Purchase price + installation + electricity + maintenance − realistic resale value."
            ),
            classifications = listOf(
                "Cooling: Split Inverter AC, Non-Inverter AC, Window AC, Desert & Personal Air Coolers",
                "Refrigerators: Direct Cool (Single Door), Frost-Free (Double Door), Side-by-Side, Convertible",
                "Washing Machines: Semi-Automatic, Fully-Auto Top Load, Fully-Auto Front Load, Washer-Dryer",
                "Small Appliances: BLDC Ceiling Fans, RO/UV Purifiers, Induction Cooktops, Mixer-Grinders"
            ),
            howToChoose = "Measure your room size/family size first, check your city's climate and water quality, calculate daily hours of use, compare 5-year running costs (not just MRP), and verify nearest authorized service center reviews before ordering.",
            decisionFactors = listOf(
                "Daily usage hours (high usage rewards higher BEE star rating)",
                "Local climate (humid coastal cities need ACs; dry heat suits air coolers)",
                "Service network density & spare part cost in your pin code",
                "Coil/drum material (100% copper coils, stainless steel drum) & surge protection",
                "Total upfront cost including stand, copper piping, stabilizer & installation"
            ),
            costConsiderations = "Sticker price is only 50–70% of lifetime spend for heavy appliances like ACs and refrigerators. Always add ₹1,500–₹5,500 for AC installation/accessories, annual servicing (₹600–₹1,500/yr), and electricity consumption calculated at your marginal slab rate (₹7–₹11/unit).",
            shortVsLongTerm = "Short-term buyers (rented flat, <2 yrs use, <3 hrs/day) save more with lower upfront options like coolers, semi-automatic washers, or 3-star fixed-speed ACs. Long-term homeowners (5–10 yrs, daily heavy use) usually break even quickly on 5-star inverter models.",
            realLifeExamples = listOf(
                "Pune 150 sq ft bedroom (dry heat until May, humid monsoon): A desert cooler struggles in July humidity; a 1.5T Inverter AC run 6–8 hrs/night stays consistent year-round.",
                "Family of 4 doing daily laundry with hard borewell water: Top-load offers easy maintenance & mid-cycle loading; front-load gives gentler wash & lower water bill if inlet pressure is good.",
                "Bachelor renting for 18 months: ₹7,500 desert cooler or rented fridge avoids heavy relocation & copper-pipe re-installation fees."
            ),
            commonMistakes = listOf(
                "Assuming '10-year compressor warranty' covers PCB boards, gas refilling, or technician visit charges.",
                "Buying an oversized/undersized AC (1T for 180 sq ft runs nonstop and spikes bills).",
                "Ignoring copper pipe, wall bracket, and stabilizer costs during checkout.",
                "Skipping brand website registration within 30 days of installation."
            ),
            faqs = listOf(
                TopicFaq("Does BEE regulate appliance warranties?", "No. The Bureau of Energy Efficiency (BEE) regulates energy-efficiency standards and star ratings (like ISEER), not manufacturer warranty durations or terms."),
                TopicFaq("Is a 5-star AC always worth the extra price?", "If you run the AC 6+ hours daily during long summers (5–8 months/year), a 5-star inverter usually recovers the extra ₹5,000–₹8,000 in 2–4 years. For occasional guest-room use (<2 hrs/day), 3-star makes better financial sense."),
                TopicFaq("Front load vs top load—which cleans better?", "Front load uses tumbling action with less water and detergent, typically delivering gentler and deeper cleaning, though top load is faster, cheaper to buy, and easier to load mid-cycle.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Inverter Split AC", "Variable-speed compressor AC with separate indoor/outdoor units.", "Smoothly lowers compressor speed once room cools, avoiding power surges.", listOf("20–35% lower power use on long runs", "Quieter operation", "Better temperature stability"), listOf("Higher upfront cost", "PCB repair is costlier if unprotected"), "Daily 6+ hr use, bedrooms, long-term homes"),
            OptionTypeCard("Non-Inverter / Fixed-Speed AC", "Traditional AC running compressor at 100% or OFF.", "Thermostat switches compressor completely on/off as room warms.", listOf("Lower purchase price", "Simpler, cheaper spare parts"), listOf("Higher bills on long runs", "Noisier start-stop cycles"), "Guest rooms, shops, <3 hrs/day usage"),
            OptionTypeCard("Desert / Personal Air Cooler", "Evaporative fan cooling using water pads.", "Draws warm dry air through wet honeycomb/wood-wool pads.", listOf("Very low electricity (~120–200W)", "₹6k–₹15k upfront", "Works on basic inverter"), listOf("Ineffective in humid monsoon/coast", "Needs window ventilation & water refill"), "Dry summer regions, budget/rented spaces"),
            OptionTypeCard("Front Load Washing Machine", "Horizontal drum rotating clothes through minimal water.", "Gravity tumble wash with optional built-in water heater.", listOf("Best wash care & lower water use", "High spin dries clothes faster"), listOf("Higher price & bearing repair cost", "Needs steady water pressure"), "Families with heavy daily loads & delicate wear"),
            OptionTypeCard("Top Load Washing Machine", "Vertical drum with agitator or pulsator.", "Submerges clothes and swirls water vertically.", listOf("Cheaper purchase & maintenance", "Easy to add clothes mid-cycle"), listOf("Uses more water per cycle", "Slightly harsher on delicate fabrics"), "Budget families, older users avoiding bending, low pressure")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Inverter AC vs Non-Inverter AC vs Air Cooler",
                headers = listOf("Factor", "Inverter AC (1.5T)", "Fixed-Speed AC (1.5T)", "Desert Cooler"),
                rows = listOf(
                    listOf("Typical Upfront", "₹34k–₹48k*", "₹28k–₹36k*", "₹7k–₹15k*"),
                    listOf("Power Draw", "Variable (lower avg)", "Constant high", "120W–220W"),
                    listOf("Humid Weather", "Excellent", "Excellent", "Poor"),
                    listOf("Compressor Warranty", "5–10 yrs typical", "1–5 yrs typical", "1 yr motor typical"),
                    listOf("Best Usage", "6+ hrs/day", "2–3 hrs/day", "Dry heat / budget")
                ),
                simpleExplanation = "*Indicative demo ranges. Verify exact BEE ISEER label & current brand warranty PDF before purchasing.",
                isEstimatedDemo = true
            ),
            ComparisonTableBlock(
                title = "Front Load vs Top Load vs Semi-Automatic",
                headers = listOf("Factor", "Front Load", "Auto Top Load", "Semi-Automatic"),
                rows = listOf(
                    listOf("Typical Price", "₹24k–₹42k*", "₹14k–₹24k*", "₹7k–₹13k*"),
                    listOf("Water Needed", "Low", "Medium–High", "Manual control"),
                    listOf("Manual Effort", "None", "None", "Shift wet clothes"),
                    listOf("Repair Cost", "Higher", "Moderate", "Low")
                ),
                simpleExplanation = "Front load shines on fabric care and water efficiency; top load balances price and convenience.",
                isEstimatedDemo = true
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Inverter AC (5-Star)", listOf("Lower monthly bills for long runs", "Steady cooling & quieter sleep", "Longer compressor warranty (5–10 yrs typical)"), listOf("Higher upfront cost", "Costly PCB replacement out of warranty"), "Homeowners running AC 6+ hrs/day across warm months", "Rarely used guest rooms or unstable voltage without stabilizer"),
            ProsConsEntry("Desert Air Cooler", listOf("Minimal electricity bill", "No costly wall drilling or gas refill", "Fresh air circulation"), listOf("Fails in high humidity (>65%)", "Regular pad cleaning & water refills needed"), "Dry-climate cities, renters & inverter-backup homes", "Coastal cities (Mumbai, Chennai, Kochi) or asthma-sensitive closed rooms"),
            ProsConsEntry("Front Load Washer", listOf("Superior stain removal & fabric life", "Low water & detergent usage", "Built-in hot wash for hygiene"), listOf("Longer wash cycles", "Expensive drum/bearing repairs if overloaded"), "Families of 3–6 washing delicate/work clothes daily", "Homes with very low overhead tank water pressure")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("AC installation kit, extra copper piping (₹800–₹1,200/ft), wall stand & core cutting", "Voltage stabilizer (₹2,000–₹4,500) if power fluctuates widely", "RO filter membrane & pre-filter replacements every 6–12 months"),
            maintenanceCosts = listOf("AC wet servicing & filter cleaning: ~₹500–₹1,200 per service (twice a year ideal)", "Gas refill if coil leaks occur: ~₹2,000–₹4,500", "Washing machine descaling powder & inlet filter cleaning"),
            warrantyInfo = listOf("Year 1 comprehensive covers parts + labor (check gas/visit exclusions)", "Extended compressor/motor warranty (5–10 yrs) usually excludes PCB & technician fees", "Complete brand registration online within 30 days using GST invoice"),
            safetyConsiderations = listOf("Use proper 16A MCB/earthing sockets for ACs, geysers & microwaves", "Verify BIS/ISI mark using the official BIS Care app", "Keep air cooler pads dry off-season to prevent mold & mosquito breeding"),
            purchasingMistakes = listOf("Buying from unauthorized sellers risking voided warranty", "Comparing tonnage or kg capacity blindly across different family sizes", "Paying for overlapping retail extended warranties without reading brand AMC"),
            importantDocuments = listOf("GST tax invoice with exact model & serial number", "Authorized installation job sheet", "Warranty card / digital registration email saved in DigiLocker"),
            financialRisks = listOf("High-APR store financing/EMI erasing festive discounts", "Buying discontinued models with scarce spare parts"),
            longTermExpenses = listOf("Annual electricity bill over 5–10 years", "Post-warranty PCB, coil, or drum bearing repairs", "AMC renewal plans after Year 1"),
            preDecisionChecks = listOf("Verify BEE star label & annual kWh on sticker", "Search local city service center ratings", "Measure door/balcony/window clearance before delivery", "Confirm authorized installation SLA (24–48 hrs)")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Define Exact Usage", "List room size (sq ft), family members, daily hours run, water hardness & local humidity."),
            DecisionStep(2, "Set All-In Budget", "Include purchase + installation + stabilizer/stand + shipping—not just headline MRP."),
            DecisionStep(3, "Prioritize Top 3 Factors", "Decide what matters most: electricity bill, fast local service, fabric/cooling quality, or low repair cost."),
            DecisionStep(4, "Shortlist 2–3 Models", "Compare exact model numbers on BEE star ratings, copper coil/drum build & warranty exclusions."),
            DecisionStep(5, "Calculate 5-Year TCO", "Use the Running Cost & TCO calculators below to see if paying extra upfront saves money over 5 years."),
            DecisionStep(6, "Verify Seller & Register", "Buy from authorized dealers with GST invoice, schedule brand installation, and register warranty immediately.")
        ),
        calculatorIds = listOf("running_cost", "tco", "electricity", "cash_vs_emi"),
        linkedComparisonIds = listOf("ac_vs_cooler", "fridge_compare", "washing_machine"),
        topWebsites = listOf(
            RecommendedWebsite("Croma", "CR", "croma.com", WebsiteType.MARKETPLACE, "Major Tata-owned omnichannel electronics & appliance retailer in India.", "Compare appliance models, check store demo availability, delivery & installation slots.", "Helpful for side-by-side in-store inspection and clear warranty add-on comparison.", "https://www.croma.com"),
            RecommendedWebsite("Reliance Digital", "RD", "reliancedigital.in", WebsiteType.MARKETPLACE, "Nationwide electronics & home appliance retail chain with online catalog.", "Browse specs, bank offers, pin-code delivery & resQ service options.", "Strong store footprint across tier-1/2/3 cities for local pricing reference.", "https://www.reliancedigital.in"),
            RecommendedWebsite("Vijay Sales", "VS", "vijaysales.com", WebsiteType.MARKETPLACE, "Established Indian electronics retailer for ACs, TVs, fridges & washers.", "Check festive prices, model availability & showroom locations.", "Good regional benchmark to compare offline vs online final checkout prices.", "https://www.vijaysales.com"),
            RecommendedWebsite("Amazon India", "AZ", "amazon.in", WebsiteType.MARKETPLACE, "Large e-commerce marketplace featuring verified buyer reviews & Q&A.", "Read long-term ownership feedback, compare sellers & open-box options.", "Useful for price range discovery and checking real user service experiences.", "https://www.amazon.in"),
            RecommendedWebsite("Flipkart", "FK", "flipkart.com", WebsiteType.MARKETPLACE, "Major Indian online marketplace for home appliances & electronics.", "Check exchange offers, Open Box Delivery & SuperCoin/bank promos.", "Provides competitive sale benchmarks—always confirm authorized seller status.", "https://www.flipkart.com")
        ),
        websiteDisclaimer = "All 5 platforms above are commercial marketplaces—NOT neutral independent experts. Use BEE (beeindia.gov.in) for official efficiency specs and always verify seller warranty authorization.",
        aiTitle = "Product & Appliance AI",
        aiScopeSummary = "ACs, coolers, refrigerators, washing machines, BEE ratings, warranties & TCO.",
        aiGroundFacts = "BEE regulates energy efficiency (ISEER/stars), not warranties. Typical inverter AC compressor warranty is 5-10 yrs; PCB 1-5 yrs; non-inverter compressor 1-5 yrs; comprehensive 1 yr. Always note brand registration within 30 days. Marketplaces (Croma, Reliance Digital, Vijay Sales, Amazon India, Flipkart) are commercial retailers.",
        aiStarterPrompts = listOf("1.5T Inverter vs Non-Inverter AC?", "Front load vs Top load for 4 people?", "Check AC warranty fine print", "माझ्या 150 sq ft खोलीसाठी कोणता AC घ्यावा?")
    )

    val money = CategoryPageContent(
        categoryId = "money",
        heroSubtitle = "Budgeting, interest, EMIs, inflation, saving goals & wealth decisions in India",
        dataLabel = "Educational Guide + RBI/SEBI Official References",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("RBI (rbi.org.in)", "SEBI Investor (investor.sebi.gov.in)", "AMFI India (amfiindia.com)", "MoSPI CPI (mospi.gov.in)"),
        education = TopicEducationSection(
            introduction = "Sound money decisions are built on clarity, compounding, and risk control—not guesswork or hype. Understanding how interest, inflation, taxes, and debt interact protects your family's goals and prevents avoidable EMI stress.",
            whatItMeansAndHowItWorks = "Personal finance balances cash coming in (income) against cash going out (needs, wants, EMIs) while putting surplus money to work so its return beats inflation after tax.",
            whyItMatters = "A single high-interest loan (18–36% credit card/personal debt) or delaying investments by 5 years can silently cost lakhs of rupees in lost wealth over a working lifetime.",
            keyTerms = listOf(
                "Compound Interest" to "Interest earned on both your original principal and previously accumulated interest.",
                "Real Return" to "Return remaining after subtracting inflation and taxes.",
                "EMI (Equated Monthly Installment)" to "Fixed monthly payment covering loan interest + principal repayment.",
                "APR / Key Facts Statement" to "True annualized borrowing cost including processing fees & mandatory charges.",
                "Emergency Fund" to "6 months of essential living expenses kept in safe, liquid accounts."
            ),
            classifications = listOf(
                "Cashflow: 50/30/20 Monthly Budgeting & Daily Expense Tracking",
                "Savings (Low Risk): Savings A/C, Bank FD/RD, PPF, Sukanya Samriddhi, Liquid Funds",
                "Investing (Growth): Diversified Index/Mutual Funds, Equity, NPS, Gold",
                "Borrowing: Home Loan, Auto Loan, Education Loan, Personal Loan, Credit Card EMI"
            ),
            howToChoose = "Follow the financial order of operations: (1) track expenses & stop high-interest debt, (2) build a 6-month emergency fund + health/term insurance, (3) match goal timeline to product safety, (4) minimize fees and tax drag.",
            decisionFactors = listOf(
                "Time horizon (<3 yrs safe debt/FD; 7+ yrs diversified growth)",
                "Liquidity need (avoid lock-ins for emergency money)",
                "Post-tax return vs personal inflation rate",
                "Total EMI-to-income ratio (aim under 30–35%)",
                "Disclosed fees, exit loads & prepayment penalties"
            ),
            costConsiderations = "Hidden charges erode wealth: mutual fund expense ratios, loan processing fees (1–2% + GST), 18% GST on credit card EMI interest, and lost compounding when keeping surplus cash idle in low-interest accounts.",
            shortVsLongTerm = "Short-term money prioritizes capital protection over high returns—never put money needed within 1–2 years into volatile equities. Long-term goals (10+ years) require beating inflation through compounding.",
            realLifeExamples = listOf(
                "₹1,00,000 invested at 12% compounded for 10 years grows to ~₹3,10,585; under simple interest it reaches only ₹2,20,000.",
                "Buying a ₹60,000 appliance on 12-mo card EMI at 14% adds ~₹4,600+ interest plus 18% GST on interest plus processing fee.",
                "Monthly expense of ₹50,000 today at 6% inflation requires ~₹89,542/month in 10 years to buy the same lifestyle."
            ),
            commonMistakes = listOf(
                "Treating 'No-Cost EMI' as completely free without checking lost cash discounts, fee & GST.",
                "Investing without first having an emergency fund or health insurance.",
                "Comparing nominal FD rates (e.g., 7%) without subtracting tax & inflation.",
                "Mixing insurance and investment blindly without reading surrender charges."
            ),
            faqs = listOf(
                TopicFaq("Should I pay cash or take an EMI?", "If paying cash preserves your emergency fund, paying cash generally beats 12–18% consumer EMIs. Only consider low-cost EMI if cash stays invested at a higher post-tax return or preserves vital liquidity."),
                TopicFaq("How much emergency fund is ideal in India?", "Salaried individuals with stable jobs should target 6 months of essential expenses (rent, groceries, bills, EMIs); freelancers/business owners should keep 9–12 months."),
                TopicFaq("What is the difference between saving and investing?", "Saving preserves cash for near-term safety and emergencies (lower return, minimal risk). Investing accepts controlled volatility to grow wealth faster than inflation over longer horizons.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Fixed Deposit (FD) / RD", "Fixed-rate bank or post-office deposit for chosen tenure.", "Bank pays assured interest (simple or quarterly compounded).", listOf("Predictable capital safety", "Easy liquidity with penalty"), listOf("Interest taxed at slab rate", "Barely beats inflation post-tax"), "Emergency buffer & <3-year goals"),
            OptionTypeCard("Public Provident Fund (PPF)", "Government-backed long-term savings scheme.", "Annual contribution earns sovereign-backed compounded interest.", listOf("High safety & tax-exempt maturity", "Disciplined long-term wealth"), listOf("15-year lock-in period", "Annual contribution cap"), "Conservative long-term retirement base"),
            OptionTypeCard("Mutual Funds / Index SIP", "Pooled investments managed by SEBI-regulated AMCs.", "Monthly SIP buys units across market cycles (rupee-cost averaging).", listOf("Potential to beat inflation over 7+ yrs", "Transparent NAV & AMFI disclosures"), listOf("Short-term market volatility", "No guaranteed returns"), "Long-term wealth, education & retirement goals"),
            OptionTypeCard("Loan / EMI Financing", "Borrowing upfront and repaying monthly with interest.", "Early EMIs go mostly toward interest; principal share grows later.", listOf("Preserves immediate cash", "Useful for appreciating/essential assets"), listOf("Lifetime interest + fees + GST", "Reduces monthly cashflow flexibility"), "Home/education loans or planned low-APR purchases")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Simple Interest vs Compound Interest (₹1 Lakh @ 10% Demo)",
                headers = listOf("Tenure", "Simple Interest Total", "Compound Interest Total", "Extra Compound Gain"),
                rows = listOf(
                    listOf("1 Year", "₹1,10,000", "₹1,10,000", "₹0"),
                    listOf("5 Years", "₹1,50,000", "₹1,61,051", "+₹11,051"),
                    listOf("10 Years", "₹2,00,000", "₹2,59,374", "+₹59,374"),
                    listOf("20 Years", "₹3,00,000", "₹6,72,750", "+₹3,72,750")
                ),
                simpleExplanation = "Compound interest grows exponentially because each year's gain earns its own interest.",
                isEstimatedDemo = true
            ),
            ComparisonTableBlock(
                title = "Saving vs Investing vs High-Cost EMI",
                headers = listOf("Dimension", "Saving (FD/Liquid)", "Investing (Equity/MF)", "Consumer EMI"),
                rows = listOf(
                    listOf("Goal", "Safety & Liquidity", "Wealth Growth", "Split large spend"),
                    listOf("Risk Level", "Very Low", "Moderate–High", "Cashflow & Debt Risk"),
                    listOf("Best Horizon", "0–3 years", "7+ years", "Short tenure only"),
                    listOf("Key Watchout", "Inflation/Tax drag", "Short-term dips", "Hidden fees + 18% GST")
                ),
                simpleExplanation = "Keep near-term safety in savings, long-term goals in investments, and minimize high-APR debt."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Full Cash Payment", listOf("Zero interest, processing fee or GST", "No monthly obligation hanging over future income", "Stronger negotiation leverage"), listOf("Large immediate cash outflow", "Can drain emergency buffer if unplanned"), "Purchases comfortably covered after keeping emergency fund intact", "Situations where paying cash leaves <3 months emergency funds"),
            ProsConsEntry("Mutual Fund SIP", listOf("Automates disciplined investing", "Low starting amounts", "Compounding potential above inflation"), listOf("Values fluctuate short-term", "Requires patience during market corrections"), "Long-term goals (7+ yrs) with steady income", "Money needed for wedding, house deposit or fees within 1–2 yrs"),
            ProsConsEntry("EMI / Loan", listOf("Spreads big purchase across months", "Builds credit history when paid on time"), listOf("Higher total purchase cost", "Missed payments hurt CIBIL & incur steep penalties"), "Essential assets (home, education) with affordable EMI <30% income", "Lifestyle gadgets or discretionary shopping at >12% APR")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("18% GST on credit card EMI interest component", "Loan processing fees, franking/stamp charges & bounce penalties", "Regular-plan vs Direct-plan mutual fund expense ratio difference"),
            maintenanceCosts = listOf("Annual credit card renewal fee & locker charges", "Account minimum balance penalties & SMS charges"),
            warrantyInfo = listOf("Bank deposits insured up to ₹5 Lakh per depositor per bank (DICGC)", "Market-linked investments carry NO principal guarantee"),
            safetyConsiderations = listOf("Never share OTP, UPI PIN, CVV or screen-sharing apps", "Check SEBI registration before acting on investment advice", "Beware guaranteed-return Telegram/WhatsApp schemes"),
            purchasingMistakes = listOf("Ignoring RBI Key Facts Statement (KFS) before accepting loans", "Only checking EMI amount instead of total interest over tenure", "Stopping SIPs in panic during market dips"),
            importantDocuments = listOf("PAN, Aadhaar, Form 16 / ITR, 6-mo bank statement", "Loan sanction letter & Key Facts Statement (KFS)", "Nominee updates on every bank, PF & mutual fund folio"),
            financialRisks = listOf("Inflation eroding idle cash purchasing power", "Floating interest rate hikes increasing EMI or tenure", "Concentration risk from putting all savings in one asset"),
            longTermExpenses = listOf("Health & term insurance premiums rising with age", "Education inflation (often higher than headline CPI)", "Retirement living costs spanning 25–30 years"),
            preDecisionChecks = listOf("Confirm EMI + essentials leave ≥20% savings", "Read total interest payable, not just monthly payment", "Verify nominee & emergency liquidity before locking funds")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Clarify the Goal", "Is it safety (emergency), planned purchase, debt repayment, or long-term wealth?"),
            DecisionStep(2, "Check Cashflow Health", "Map take-home income against 50/30/20 Needs, Wants & Savings."),
            DecisionStep(3, "Check Time Horizon", "Short (<3 yrs) favors safety; long (7+ yrs) favors inflation-beating compounding."),
            DecisionStep(4, "Compare True Costs", "Always compare APR, fees, GST, taxes & expense ratios side-by-side."),
            DecisionStep(5, "Run the Math", "Use the EMI, Compound Interest, Inflation, Savings Goal & Cash vs EMI tools below."),
            DecisionStep(6, "Automate & Review Yearly", "Set salary-day transfers, keep nominees updated & rebalance annually.")
        ),
        calculatorIds = listOf("savings", "emi", "compound", "simple", "budget", "inflation", "cash_vs_emi"),
        linkedComparisonIds = listOf("cash_vs_emi"),
        topWebsites = listOf(
            RecommendedWebsite("RBI (Reserve Bank of India)", "RB", "rbi.org.in", WebsiteType.OFFICIAL, "India's central bank publishing repo rates, KFS rules & financial literacy guides.", "Check official monetary rates, borrower rights, consumer alerts & DICGC safety info.", "Authoritative primary source for banking, loans & inflation updates in India.", "https://www.rbi.org.in"),
            RecommendedWebsite("SEBI Investor Portal", "SB", "investor.sebi.gov.in", WebsiteType.OFFICIAL, "Securities & Exchange Board of India investor education & grievance hub.", "Verify registered intermediaries, learn market basics & SCORES complaint steps.", "Essential neutral regulator to protect yourself from scams & mis-selling.", "https://investor.sebi.gov.in"),
            RecommendedWebsite("AMFI India", "AM", "amfiindia.com", WebsiteType.OFFICIAL, "Association of Mutual Funds in India publishing NAVs & fund literacy.", "Track official mutual fund NAVs, learn SIP/compounding concepts & check distributor info.", "Reliable official industry body for transparent mutual fund facts.", "https://www.amfiindia.com"),
            RecommendedWebsite("BankBazaar", "BB", "bankbazaar.com", WebsiteType.COMPARISON, "Commercial loan, credit card & financial product comparison marketplace.", "Compare indicative loan interest rates, EMI offers & eligibility criteria.", "Convenient rate discovery—always verify final APR directly with the bank.", "https://www.bankbazaar.com"),
            RecommendedWebsite("Paisabazaar", "PB", "paisabazaar.com", WebsiteType.COMPARISON, "Commercial credit score & loan comparison aggregator in India.", "Check credit reports and compare lender loan/card quotes.", "Useful for comparing offers; note it is a commercial marketplace (partnerships apply).", "https://www.paisabazaar.com")
        ),
        websiteDisclaimer = "RBI, SEBI, and AMFI are official regulatory/industry sources. BankBazaar and Paisabazaar are commercial marketplaces—always verify final terms directly on the lender's Key Facts Statement.",
        aiTitle = "Money & Saving AI",
        aiScopeSummary = "Budgeting, EMI, compound/simple interest, inflation, saving goals & Cash vs EMI.",
        aiGroundFacts = "Bank deposits insured up to ₹5 lakh/depositor/bank (DICGC). 18% GST applies on interest part of credit card EMIs in India. RBI mandates Key Facts Statement (KFS) showing APR & fees. Official portals: rbi.org.in, investor.sebi.gov.in, amfiindia.com. BankBazaar & Paisabazaar are commercial comparison marketplaces. Give general educational clarity, not personalized regulated investment advice.",
        aiStarterPrompts = listOf("Cash vs 12m EMI for ₹60,000?", "Explain Simple vs Compound Interest", "How to build a 50/30/20 budget?", "₹50,000 महिन्याचा खर्च 10 वर्षांत किती होईल?")
    )

    val vehicles = CategoryPageContent(
        categoryId = "vehicles",
        heroSubtitle = "Cars, bikes, EV vs Petrol vs Diesel, mileage, EMI & 5-year ownership costs in India",
        dataLabel = "Educational Guide + Parivahan/e-AMRIT Official Portals",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("e-AMRIT NITI Aayog (e-amrit.niti.gov.in)", "Parivahan Sewa (parivahan.gov.in)", "Bharat NCAP (bncap.in)", "PPAC (ppac.gov.in)"),
        education = TopicEducationSection(
            introduction = "Buying a car or two-wheeler is often the second-largest household purchase after a home. Looking purely at ex-showroom price hides on-road taxes, insurance, fuel/charging, servicing, depreciation, and loan interest.",
            whatItMeansAndHowItWorks = "A vehicle's true annual cost splits into Fixed Costs (EMI interest, depreciation, insurance, parking) and Running Costs (petrol/diesel/CNG/electricity, routine service, tyres, tolls).",
            whyItMatters = "Choosing the right powertrain (EV, Petrol, CNG, Hybrid, or Diesel) based on actual daily kilometres can easily save ₹1,00,000–₹4,00,000 over 5 years.",
            keyTerms = listOf(
                "Ex-Showroom vs On-Road" to "On-road adds RTO road tax, TCS (where applicable), insurance, FASTag & accessories.",
                "ARAI / IDC Range & Mileage" to "Lab test figures—expect ~70–80% in real city stop-and-go traffic.",
                "Zero-Depreciation Insurance" to "Pays full part replacement cost without deducting plastic/rubber/metal depreciation.",
                "Battery Warranty (SoH)" to "Covers battery years/km AND minimum State-of-Health % threshold.",
                "Bharat NCAP" to "India's official crash-test safety star rating for passenger cars."
            ),
            classifications = listOf(
                "Powertrain: Electric (EV), Petrol, Diesel, CNG, Strong Hybrid",
                "Transmission: Manual (MT), AMT, CVT, Torque Converter AT, DCT/DCA",
                "Body Style: Hatchback, Compact SUV, Sedan, MPV, Scooter, Commuter/Cruiser Bike",
                "Ownership: Brand-New Vehicle vs Certified Used Vehicle"
            ),
            howToChoose = "Measure your real monthly km, confirm home charging access (if considering EV), decide passenger count & safety needs, calculate 5-year TCO across powertrains, and always test-drive your top 2 options on bumpy roads & slopes.",
            decisionFactors = listOf(
                "Daily km driven (high km favors EV/CNG/Diesel; low km favors Petrol)",
                "Home/office 15A charging permission (critical for EV practicality)",
                "Safety rating (Bharat NCAP / Global NCAP, 6 airbags, ESC)",
                "City traffic density (Automatic cuts fatigue; Manual cuts cost)",
                "Local service quality, waiting periods & 5-yr resale value"
            ),
            costConsiderations = "Budget carefully: Ex-showroom price + 10–18% on-road extras + insurance renewals + routine servicing + tyres/battery (yr 3–5). If taking a loan, aim for ≥20% down payment and keep tenure ≤5 years so the loan never outlasts the car's peak warranty.",
            shortVsLongTerm = "EVs cost more upfront (especially 4W) and cheaper per km—so they pay back mainly over 4–7 years of steady driving. Low-km drivers (<25 km/day car) rarely recover the EV/Diesel premium quickly.",
            realLifeExamples = listOf(
                "40 km/day city scooter commute: Electric scooter (~₹0.30/km) vs 125cc petrol (~₹2.30/km) saves ~₹29,000/yr in running cost (demo fuel ₹105/L, electricity ₹8/unit).",
                "Occasional weekend highway family car (~600 km/month): Reliable petrol hatchback/SUV beats diesel or EV on upfront savings and zero range anxiety.",
                "First-time learner driver with ₹4.5L budget: Certified used compact car with inspection report lowers depreciation hit dramatically."
            ),
            commonMistakes = listOf(
                "Taking 7-year car loans with minimum down payment—drastically inflating total interest.",
                "Skipping outside insurance quotes when dealers bundle expensive add-ons.",
                "Trusting claimed IDC EV range instead of testing real city + AC range.",
                "Buying a vehicle without checking Bharat NCAP safety rating & spare parts wait time."
            ),
            faqs = listOf(
                TopicFaq("How many daily km make an EV worthwhile?", "As a general rule of thumb, EV scooters pay back fast at 25–35+ km/day; EV cars typically need 40–50+ km/day with home charging to offset the higher purchase price within 4–5 years."),
                TopicFaq("Automatic vs Manual in Indian cities?", "Manual is ₹50k–₹1.5L cheaper and slightly simpler to repair, while Torque Converter/CVT Automatic eliminates clutch fatigue in heavy metro traffic."),
                TopicFaq("New car vs Used car?", "New cars bring full warranty, latest safety & zero hidden history. Used cars avoid the steep first-3-year depreciation drop—just inspect service records, flood damage & RC hypothecation.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Electric Vehicle (EV)", "Battery-powered motor charged via AC home or DC fast chargers.", "Regenerative braking + direct motor torque with minimal moving parts.", listOf("Lowest cost per km", "Smooth silent drive", "Low routine service cost"), listOf("Higher upfront cost", "Range/charger planning on long highways"), "City commuters with home parking & ≥30 km/day"),
            OptionTypeCard("Petrol Vehicle", "Internal combustion engine running on petrol.", "Widely supported refueling and refined city performance.", listOf("Lowest upfront price", "Fast 3-min refueling anywhere", "Wide model & resale market"), listOf("Highest cost per km", "Sensitive to fuel price swings"), "Low-to-medium mileage & occasional highway users"),
            OptionTypeCard("Diesel Vehicle", "Compression-ignition engine with higher thermal efficiency.", "High low-end torque suited to heavy SUVs and highway cruising.", listOf("Strong highway mileage & torque", "Better for long-distance loads"), listOf("Costlier upfront + DPF regen issues in city", "Shorter regulatory life in NCR"), "Heavy highway drivers (>18,000–20,000 km/yr)"),
            OptionTypeCard("CNG / Strong Hybrid", "Dual-fuel CNG or self-charging petrol-electric hybrid.", "Hybrid harvests braking energy into a small battery; CNG burns lower-cost gas.", listOf("Strong city efficiency", "Zero plug-in range anxiety"), listOf("CNG reduces boot space & has queues", "Strong hybrid costs more upfront"), "High-km city drivers without home EV charger")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "EV vs Petrol vs Diesel (Illustrative 4W Benchmarks)",
                headers = listOf("Factor", "Electric (EV)", "Petrol", "Diesel"),
                rows = listOf(
                    listOf("Running / km*", "~₹1.2–₹1.6", "~₹6.5–₹8.0", "~₹5.0–₹6.2"),
                    listOf("Upfront Cost", "Higher", "Lowest", "Moderate–High"),
                    listOf("Routine Service", "Low", "Moderate", "Moderate–High"),
                    listOf("Best For", "Home charging + city", "All-round / low km", "Heavy highways")
                ),
                simpleExplanation = "*Demo estimates assuming home electricity ~₹8/u & typical fuel rates. Use the EV/Fuel calculators below for your exact km.",
                isEstimatedDemo = true
            ),
            ComparisonTableBlock(
                title = "Automatic vs Manual & New vs Used",
                headers = listOf("Choice", "Option A", "Option B", "Key Takeaway"),
                rows = listOf(
                    listOf("Gearbox", "Manual: cheaper, full control", "Auto: stress-free traffic", "Test AMT jerk vs CVT smoothness"),
                    listOf("Age", "New: warranty + latest safety", "Used: lower depreciation", "Check RC, service log & flood signs")
                ),
                simpleExplanation = "Match gearbox to traffic congestion and age to how long you plan to keep the car."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("EV (2W / 4W)", listOf("Very low per-km fuel bill", "Instant torque & quiet ride", "Fewer wear items (no oil/spark plug)"), listOf("Needs reliable charging access", "Fast charging costs more than home charging", "Battery resale uncertainty after 6–8 yrs"), "Daily commuters with dedicated parking & high km", "Renters without charging access or frequent remote highway trips"),
            ProsConsEntry("Petrol", listOf("Lowest entry cost", "Unmatched convenience & resale", "Refined low-km reliability"), listOf("Expensive running cost over high km"), "Drivers under 10,000–12,000 km/yr", "High-mileage daily commuters (1,500+ km/mo)"),
            ProsConsEntry("Certified Used Car", listOf("25–45% cheaper than new", "Lower insurance & depreciation hit"), listOf("No or limited factory warranty", "Hidden repair risk if uninspected"), "Budget/first-time buyers paying cash", "Buyers wanting zero repair surprises & newest ADAS/safety")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("Dealer handling/logistics & optional accessory packs", "RTO road tax differences across states", "Home EV charger installation & wiring upgrade costs", "Paid fast-charging network rates (~₹16–₹24/kWh)"),
            maintenanceCosts = listOf("Periodic service every 6–12 months (oil/filters/brake fluid)", "Tyre replacement (~35k–50k km) & wiper/brake pads", "EV 12V auxiliary battery & suspension checks"),
            warrantyInfo = listOf("Check vehicle standard warranty vs extended warranty (5–7 yrs)", "EV battery pack warranty: verify km cap + SoH % degradation clause"),
            safetyConsiderations = listOf("Prioritize Bharat NCAP / Global NCAP ratings, 6 airbags, ABS, ESC & ISOFIX", "Verify helmet ISI mark (2W) and never ignore tyre tread/pressure"),
            purchasingMistakes = listOf("Skipping PDI (Pre-Delivery Inspection) before full payment/registration", "Signing dealer insurance blindly without comparing zero-dep quotes", "Buying high-km used car with tampered odometer"),
            importantDocuments = listOf("Tax Invoice, RC / mParivahan digital RC, Valid Insurance, PUC", "Form 28/29/30 & Hypothecation NOC (for used vehicles)", "Service booklet & spare key"),
            financialRisks = listOf("Loan tenure exceeding warranty period", "Rapid depreciation in first 3 years", "NCR/city age restrictions affecting older diesel/petrol resale"),
            longTermExpenses = listOf("Annual comprehensive + zero-dep insurance", "Fuel/electricity inflation & highway FASTag tolls", "Major timing belt/clutch/suspension/battery work after yr 5"),
            preDecisionChecks = listOf("Verify on-road breakdown line by line", "Test ride/drive both options in traffic + incline", "Check Parivahan RC status & challans for used cars", "Run Down Payment, EMI & EV/Fuel calculators below")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Measure Daily Km & Routes", "Track real monthly km, city vs highway split, and passenger/cargo needs."),
            DecisionStep(2, "Check Charging & Parking", "Confirm safe covered parking and 15A charging socket availability if considering EV."),
            DecisionStep(3, "Fix Budget with 20/4/10 Rule", "Target ≥20% down payment, ≤4–5 yr loan, and total vehicle cost well within monthly budget."),
            DecisionStep(4, "Shortlist & Safety Check", "Compare Bharat NCAP ratings, warranties & local service reviews across 2–3 models."),
            DecisionStep(5, "Calculate 5-Year TCO", "Use the EV, Fuel, EMI & Down Payment calculators below to compare true 5-yr spend."),
            DecisionStep(6, "Do Thorough PDI & Buy", "Inspect VIN/manufacturing month, paint & electronics before registration completes.")
        ),
        calculatorIds = listOf("emi", "fuel", "ev", "down_payment", "tco"),
        linkedComparisonIds = listOf("ev_vs_petrol_scooter", "ev_vs_petrol_car"),
        topWebsites = listOf(
            RecommendedWebsite("CarDekho", "CD", "cardekho.com", WebsiteType.COMPARISON, "Large Indian automotive portal for car prices, specs & side-by-side comparisons.", "Check indicative on-road prices, variant features, images & user reviews.", "Strong variant-by-variant comparison matrix across Indian cars.", "https://www.cardekho.com"),
            RecommendedWebsite("CarWale", "CW", "carwale.com", WebsiteType.COMPARISON, "Major Indian car research, pricing & EMI estimation platform.", "Compare specs, read owner feedback & browse city-wise dealer pricing.", "Clean UI for filtering cars by budget, body type, fuel & safety.", "https://www.carwale.com"),
            RecommendedWebsite("ZigWheels", "ZW", "zigwheels.com", WebsiteType.INDEPENDENT_GUIDE, "Auto news, road tests & specs portal covering both cars and two-wheelers.", "Compare bikes, scooters, EVs & cars with expert review notes.", "Especially handy for 2-wheeler & EV range test comparisons.", "https://www.zigwheels.com"),
            RecommendedWebsite("Autocar India", "AI", "autocarindia.com", WebsiteType.INDEPENDENT_GUIDE, "Established automotive journalism portal for road tests & deep technical reviews.", "Read real-world fuel efficiency tests, track impressions & safety news.", "In-depth engineering evaluations beyond brochure marketing claims.", "https://www.autocarindia.com"),
            RecommendedWebsite("MyCarHelpline", "MC", "mycarhelpline.com", WebsiteType.INDEPENDENT_GUIDE, "Consumer-focused car buying & maintenance cost guide for India.", "Check maintenance schedules, ownership cost comparisons & buying checklists.", "Practical ownership-oriented advice focused on service costs and discounts.", "https://www.mycarhelpline.com")
        ),
        websiteDisclaimer = "Above portals are comparison platforms and independent automotive publications. For official RC, road tax & safety ratings always cross-check Parivahan (parivahan.gov.in), e-AMRIT (e-amrit.niti.gov.in) & Bharat NCAP (bncap.in).",
        aiTitle = "Vehicle & EV AI",
        aiScopeSummary = "Cars, bikes, EV vs Petrol vs Diesel, EMI, fuel/charging costs & safety.",
        aiGroundFacts = "Official India portals: parivahan.gov.in (RC/tax), e-amrit.niti.gov.in (EV), bncap.in (safety), ppac.gov.in (fuel). Real city mileage/EV range is typically 70-80% of ARAI/IDC lab figures. Demo comparisons use illustrative ₹105/L petrol and ₹8/unit electricity—always label estimates clearly and advise PDI + zero-dep comparison.",
        aiStarterPrompts = listOf("EV vs Petrol scooter for 40 km/day?", "How much down payment for a ₹10L car?", "Manual vs Automatic in city traffic?", "नवीन कार की जुनी कार—काय चांगले?")
    )
}

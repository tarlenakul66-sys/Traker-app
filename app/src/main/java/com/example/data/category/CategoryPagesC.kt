package com.example.data.category

internal object CategoryPagesC {
    val lifestyle = CategoryPageContent(
        categoryId = "lifestyle",
        heroSubtitle = "Train vs Flight, Hotel vs Homestay, Online vs Offline shopping & smart trip budgets",
        dataLabel = "Educational Guide + Verified IRCTC/DGCA Rules",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("IRCTC (irctc.co.in)", "AirSewa / DGCA (airsewa.gov.in)", "DigiYatra (digiyatrafoundation.com)", "Incredible India (incredibleindia.gov.in)"),
        education = TopicEducationSection(
            introduction = "Smart lifestyle and travel decisions balance money, door-to-door time, comfort, and flexibility. Often the cheapest ticket or flash sale ends up costing more once hidden taxes, luggage fees, transfers, or strict cancellation penalties kick in.",
            whatItMeansAndHowItWorks = "Evaluating travel compares total door-to-door time + all-in cost (main ticket + local cabs + meals + baggage). Smart shopping weighs convenience and bank offers against warranty authenticity, demo value & easy local returns.",
            whyItMatters = "A poorly planned trip or impulse sale overspend silently eats 10–25% more budget without improving actual experience.",
            keyTerms = listOf(
                "ARP (Advance Reservation Period)" to "IRCTC general train booking opens 60 days ahead (excluding journey date) at 8:00 AM IST.",
                "FTQ (Foreign Tourist Quota)" to "Retains 365-day advance rail booking window.",
                "Door-to-Door Time" to "Includes home→airport/station, check-in/security buffer, ride duration & exit→hotel.",
                "Open-Box Delivery" to "Courier opens sealed parcel in front of you so damage/wrong items can be rejected immediately.",
                "Refundable vs Saver Fare" to "Lowest promo fares often charge steep cancellation fees or allow zero refunds."
            ),
            classifications = listOf(
                "Transport: Sleeper/3AC/2AC/Vande Bharat Trains, Economy Flights, Intercity Buses, Self-Drive",
                "Accommodation: Hotels, Homestays/Villas, Hostels, Government Tourism Lodges",
                "Shopping: Online Marketplaces, Brand Direct Stores, Authorized Local Retail"
            ),
            howToChoose = "Always compute total all-in cost WITH GST, transfers, luggage & meal charges. Compare real door-to-door hours, verify cancellation flexibility, and add a 10–15% emergency buffer for trips.",
            decisionFactors = listOf(
                "Route distance (<500 km often favors train; >1,000 km often favors early flight)",
                "Total travelers & luggage weight (extra flight baggage fees add up fast)",
                "Check-in flexibility, hygiene, safety & proximity to transit",
                "Cancellation/reschedule penalties for uncertain schedules",
                "Warranty & return friction on online vs local purchases"
            ),
            costConsiderations = "Hidden travel expenses commonly add 20–35% above ticket/room base price: GST on hotels (slab-based), OTA convenience fees, airport cabs (₹500–₹1,200 each way), seat selection, and peak-season food.",
            shortVsLongTerm = "Booking early (60 days on IRCTC, 4–8 weeks ahead for flights) locks lower fares. For shopping, paying slightly more locally for instant service sometimes beats risky online third-party sellers.",
            realLifeExamples = listOf(
                "Mumbai–Pune (~150 km): Train/Expressway cab takes ~3–3.5 hrs door-to-door—flying rarely saves time once airport security & transfers count.",
                "Mumbai–Delhi (~1,400 km): Early-booked flight takes ~5 hrs door-to-door vs ~16–18 hrs on Rajdhani/2AC—big time value gain for only modest fare gap.",
                "Group of 6 friends in Goa/Coorg: A verified 3BHK homestay with kitchen often costs 30–40% less than 3 separate hotel rooms."
            ),
            commonMistakes = listOf(
                "Booking via unofficial train/flight sites paying inflated convenience fees.",
                "Ignoring airport distance & cab fare when comparing ₹2,800 train vs ₹4,200 flight.",
                "Skipping unboxing video / Open-Box check on high-value electronics deliveries.",
                "Traveling without adding a 12% buffer for local transit, entry tickets & emergencies."
            ),
            faqs = listOf(
                TopicFaq("When does IRCTC general train booking open?", "60 days in advance (excluding the date of journey), opening sharply at 8:00 AM IST on irctc.co.in and the IRCTC Rail Connect app."),
                TopicFaq("Hotel vs Homestay—which is better?", "Hotels suit solo/business travelers wanting 24x7 front desk, daily housekeeping & predictable standards. Homestays excel for families/groups wanting spacious common areas, local warmth & kitchens."),
                TopicFaq("Is DigiYatra required for trains?", "No. DigiYatra is exclusively for biometric paperless entry at supported Indian airports (civil aviation), not Indian Railways.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Indian Railways (2AC / 3AC / Vande Bharat)", "Extensive rail network with generous luggage & central stations.", "Fixed-tier fares with 60-day advance reservation window.", listOf("City-center stations", "No strict 15 kg bag fee", "Budget-friendly for families"), listOf("Longer journey >900 km", "Waitlist risk in peak seasons"), "Distances under 600–800 km & heavy luggage"),
            OptionTypeCard("Domestic Economy Flight", "Fast air travel connecting major metros & tier-2 airports.", "Dynamic pricing rewarding early bookings.", listOf("Saves 10–24 hrs on long routes", "Frequent daily schedules"), listOf("Extra fees for seat/meal/baggage", "Airport transfer cost & time"), "Routes >1,000 km & time-critical trips"),
            OptionTypeCard("Hotel", "Commercial hospitality with standardized rooms & front desk.", "Checked-in staff support, housekeeping & predictable safety.", listOf("Late-night check-in", "Work desk & reliable power backup"), listOf("Smaller room footprint for groups", "Higher food/laundry markups"), "Short stays, solo & work trips"),
            OptionTypeCard("Homestay / Villa", "Private home or cottage hosted by local owners.", "Offers living space, kitchen & flexible group stays.", listOf("Lower cost per person for groups", "Local food & spacious vibe"), listOf("Check-in cutoffs & variable service standards"), "3–7 day family vacations & friend groups")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Train vs Flight (Door-to-Door Comparison)",
                headers = listOf("Factor", "Train (2AC/3AC/VB)", "Domestic Flight"),
                rows = listOf(
                    listOf("Booking Window", "60 days (8 AM IST)", "Dynamic (book 4–8 wks early)"),
                    listOf("Check-in Buffer", "20–30 min", "90–120 min"),
                    listOf("Luggage", "Generous standard", "~7 kg cabin + 15 kg check-in"),
                    listOf("Best Distance", "<700 km / overnight", ">900 km")
                ),
                simpleExplanation = "Always add local cab time & cost to the flight ticket before declaring a winner."
            ),
            ComparisonTableBlock(
                title = "Online vs Offline Shopping",
                headers = listOf("Factor", "Online Shopping", "Offline Local Store"),
                rows = listOf(
                    listOf("Price Discovery", "Fast & bank offers", "Negotiable matching"),
                    listOf("Inspection", "Photos/reviews only", "Hands-on live demo"),
                    listOf("Immediate Pickup", "1–5 days delivery", "Same day"),
                    listOf("Returns/Support", "App return window", "Direct counter talk")
                ),
                simpleExplanation = "Check online price first, then ask your authorized local shop to match the final net price."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Train Travel", listOf("Lower cost & generous bags", "City-center drop-off", "Overnight sleeper saves 1 hotel night"), listOf("Slow on cross-country trips", "Peak waitlist uncertainty"), "Families, budget travelers & scenic/medium routes", "Tight multi-city business schedules"),
            ProsConsEntry("Domestic Flight", listOf("Fastest long-distance transit", "DigiYatra speeds airport entry"), listOf("Dynamic surge pricing & strict baggage rules", "Distant airports"), "Long routes (>1,000 km) & short leave windows", "Short intercity hops (<300 km)")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("OTA convenience fees, seat/meal charges, excess baggage & GST on stays", "Airport surge cabs, parking & local tourist entry fees"),
            maintenanceCosts = listOf("Luggage wear, travel SIM/roaming packs & weather-specific gear"),
            warrantyInfo = listOf("Check airline cancellation/delay compensation rights on AirSewa (DGCA)"),
            safetyConsiderations = listOf("Keep digital IDs in DigiLocker/mParivahan", "Verify homestay reviews, lock safety & exact address before late arrivals"),
            purchasingMistakes = listOf("Booking non-refundable Saver fares on tentative plans", "Ignoring total checkout GST before confirming room rates"),
            importantDocuments = listOf("Government photo ID, tickets, hotel voucher, travel insurance (international)"),
            financialRisks = listOf("Peak-festival surge pricing & hidden OTA cancellation deductions"),
            longTermExpenses = listOf("Annual credit card travel perks/lounge fees vs actual usage"),
            preDecisionChecks = listOf("Compare IRCTC/official airline direct price vs OTA", "Check cancellation cutoff date", "Run Trip Budget calculator below with 12% buffer")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Define Trip Purpose & Group", "Solo work sprint, relaxing family break, or budget adventure?"),
            DecisionStep(2, "Compute All-In Budget", "Include transport, stay, food, local cabs & a 12% buffer."),
            DecisionStep(3, "Compare Door-to-Door Time", "Factor check-in buffers & station/airport cab times honestly."),
            DecisionStep(4, "Verify Cancellation Rules", "Match fare flexibility to how certain your leave dates are."),
            DecisionStep(5, "Book on Official Platforms", "Use IRCTC Rail Connect / official airline sites to minimize extra fees."),
            DecisionStep(6, "Pack Docs & Safety Buffer", "Save IDs in DigiLocker & keep emergency cash/UPI backup ready.")
        ),
        calculatorIds = listOf("trip", "budget"),
        linkedComparisonIds = listOf("cash_vs_emi"),
        topWebsites = listOf(
            RecommendedWebsite("IRCTC Official Portal", "IR", "irctc.co.in", WebsiteType.OFFICIAL, "Official Indian Railways ticket booking platform & Rail Connect app.", "Book general/Tatkal train tickets, check ARP (60-day) & PNR rules.", "Only official zero-markup rail ticketing gateway in India.", "https://www.irctc.co.in"),
            RecommendedWebsite("AirSewa (DGCA)", "AS", "airsewa.gov.in", WebsiteType.OFFICIAL, "Official Ministry of Civil Aviation passenger rights & grievance portal.", "Check flight status, baggage/refund rules & file airline complaints.", "Neutral official authority for Indian air-travel consumer protection.", "https://airsewa.gov.in"),
            RecommendedWebsite("Incredible India", "IN", "incredibleindia.gov.in", WebsiteType.OFFICIAL, "Official Ministry of Tourism destination & heritage discovery portal.", "Explore verified attractions, travel circuits & seasonal planning tips.", "Curated official guide across Indian states without commercial bias.", "https://www.incredibleindia.gov.in"),
            RecommendedWebsite("MakeMyTrip", "MM", "makemytrip.com", WebsiteType.MARKETPLACE, "Major Indian online travel agency for flights, hotels & holiday packages.", "Compare airlines, filter stays, read guest reviews & bank promo deals.", "Broad inventory for price discovery—verify final checkout fees & direct airline rates.", "https://www.makemytrip.com"),
            RecommendedWebsite("Cleartrip", "CT", "cleartrip.com", WebsiteType.MARKETPLACE, "Clean Indian travel booking marketplace for flights & hotels.", "Compare flight schedules, fare calendars & refundable hotel policies.", "Streamlined fare comparison interface for planning multi-date budgets.", "https://www.cleartrip.com")
        ),
        websiteDisclaimer = "IRCTC, AirSewa & Incredible India are official Government portals. MakeMyTrip & Cleartrip are commercial OTAs (convenience fees apply)—compare direct airline/hotel quotes too.",
        aiTitle = "Lifestyle & Travel AI",
        aiScopeSummary = "Train vs Flight, IRCTC rules, Hotel vs Homestay, online/offline shopping & trip budgets.",
        aiGroundFacts = "Verified IRCTC general booking ARP = 60 days (excluding journey date), opens 8:00 AM IST; Foreign Tourist Quota = 365 days. DigiYatra is ONLY for Indian airports (civil aviation), NOT trains. Official portals: irctc.co.in, airsewa.gov.in, digiyatrafoundation.com, incredibleindia.gov.in.",
        aiStarterPrompts = listOf("Train vs Flight Mumbai to Delhi?", "Explain IRCTC 60-day booking rule", "Hotel vs Homestay for 6 people?", "4 लोकांसाठी 3 रात्रींचे गोवा बजेट कसे काढावे?")
    )

    val education = CategoryPageContent(
        categoryId = "education",
        heroSubtitle = "College selection, course ROI, Online vs Offline education, UGC/AICTE & scholarships",
        dataLabel = "Educational Guide + Verified UGC/AICTE/NIRF Portals",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("UGC (ugc.gov.in)", "AICTE (aicte.gov.in)", "NIRF (nirfindia.org)", "SWAYAM (swayam.gov.in)", "NPTEL (nptel.ac.in)"),
        education = TopicEducationSection(
            introduction = "Choosing the right college, degree, or upskilling course shapes both your career trajectory and family finances for years. Smart education decisions check official recognition FIRST, then measure real skill outcomes and fee-to-salary ROI.",
            whatItMeansAndHowItWorks = "Formal Indian degrees require statutory recognition (UGC for general universities/online ODL under UGC-DEB; AICTE for technical/management institutes). Short skill courses should be judged by portfolio outcomes, projects & verified employer relevance.",
            whyItMatters = "Enrolling in an unapproved online degree or taking a high-interest loan for a hype bootcamp with weak placement support can cost lakhs and waste critical career years.",
            keyTerms = listOf(
                "UGC / UGC-DEB" to "University Grants Commission; DEB lists legally valid Online & Distance degrees.",
                "AICTE" to "All India Council for Technical Education approving engineering, pharmacy & MBA institutes.",
                "NIRF" to "Official annual Ministry of Education ranking framework across Indian colleges.",
                "ABC ID" to "Academic Bank of Credits stored via DigiLocker for credit transfer under NEP.",
                "Median Package vs Highest" to "Median shows what a typical student actually earns—far more honest than one outlier."
            ),
            classifications = listOf(
                "Formal Education: Full-Time Offline Degree, UGC-DEB Online/ODL Degree, Diploma/ITI",
                "Upskilling: Free Govt MOOCs (SWAYAM/NPTEL), Paid Cohorts/Bootcamps, Certifications"
            ),
            howToChoose = "Verify official recognition on UGC/AICTE first, compute total multi-year cost (tuition + hostel + mess + loan interest), talk directly to recent alumni on LinkedIn, and try free SWAYAM/NPTEL intro courses before paying heavy fees.",
            decisionFactors = listOf(
                "Legal accreditation (UGC, AICTE, NAAC grade, NIRF trend)",
                "Total all-in cost vs realistic median starting salary (ROI)",
                "Hands-on labs, projects & genuine internship ecosystem",
                "Location living costs vs online flexibility",
                "Scholarship availability via National Scholarship Portal (NSP)"
            ),
            costConsiderations = "Never look at tuition alone! Add hostel/PG, mess food, exam fees, laptop, commute & education loan interest (moratorium interest accrues during study!). Aim to recover short upskilling fees within 12–18 months.",
            shortVsLongTerm = "Offline campuses excel at peer network, campus placements & hands-on lab trades. Online programs excel at low cost & studying while working.",
            realLifeExamples = listOf(
                "Exploring data science/Python: Start with a free 8-week NPTEL/SWAYAM course before paying ₹50k–₹1.5L for a commercial bootcamp.",
                "Comparing two engineering colleges: College A (₹6L total, ₹6.5L median) often delivers cleaner ROI than College B (₹18L total, ₹7L median) funded via heavy debt."
            ),
            commonMistakes = listOf(
                "Trusting '100% Placement Guarantee' ads without reading fine-print refund/ISA terms.",
                "Judging a college solely by 'Highest Package' (often one off-campus offer).",
                "Paying full online degree fees without checking the UGC-DEB approved university list.",
                "Ignoring scholarships on scholarships.gov.in (NSP)."
            ),
            faqs = listOf(
                TopicFaq("Are online degrees valid for jobs & govt exams in India?", "Yes—provided the university AND exact program appear on the official UGC-DEB approved list for that academic session."),
                TopicFaq("What is the difference between SWAYAM and NPTEL?", "SWAYAM is India's national MOOC platform across disciplines (schools to PG) with university credit transfer. NPTEL focuses specifically on engineering, CS & science led by IITs/IISc."),
                TopicFaq("How should I compare education loans?", "Compare effective interest rate, moratorium simple-interest accrual, collateral threshold, and repayment tenure—use the EMI and Savings Goal calculators.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Full-Time Offline College", "Campus-based degree with labs, peers & placement cells.", "Structured classes, exams, clubs & direct recruiter visits.", listOf("Strong peer network & campus life", "Best for lab-heavy trades & freshers"), listOf("High hostel/city living expenses", "Fixed schedule"), "School graduates & technical/lab disciplines"),
            OptionTypeCard("UGC-DEB Online / ODL Degree", "Flexible university degree studied remotely.", "Video lectures, digital assignments & proctored/center exams.", listOf("Saves ₹1L–₹2L/yr hostel costs", "Work while studying"), listOf("Self-discipline required", "Less peer networking"), "Working professionals & budget learners"),
            OptionTypeCard("SWAYAM / NPTEL Free MOOC", "Government-backed courses by IITs, IISc & central universities.", "Free learning; optional low-fee proctored exam for certificate.", listOf("Zero-risk trial before paying fees", "Respected faculty & credit transfer"), listOf("Limited 1-on-1 career coaching"), "Students testing career fit & core concept mastery"),
            OptionTypeCard("Paid Bootcamp / Cohort", "Short intensive commercial skill program.", "Mentor-led projects targeting specific job tools.", listOf("Structured deadlines & peer pressure"), listOf("Expensive; quality varies wildly", "Watch ISA/guarantee fine print"), "Motivated switchers after validating free basics first")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Online vs Offline Education vs Free MOOCs",
                headers = listOf("Factor", "Offline Campus", "UGC Online Degree", "SWAYAM / NPTEL"),
                rows = listOf(
                    listOf("Total Cost", "High (+Hostel)", "Low–Moderate", "Free (exam fee optional)"),
                    listOf("Validity", "UGC / AICTE", "Verify UGC-DEB", "Credit transfer eligible"),
                    listOf("Peer Network", "Strongest", "Limited", "Self-driven"),
                    listOf("Flexibility", "Low", "High", "Highest")
                ),
                simpleExplanation = "Validate interest free on SWAYAM/NPTEL before committing lakhs to paid courses."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Offline College", listOf("Hands-on labs, friendships & campus placements", "Structured daily routine"), listOf("Costly relocation & hostel fees"), "Freshers needing mentorship & strong campus ecosystem", "Working adults needing schedule flexibility"),
            ProsConsEntry("Online Degree / Course", listOf("Huge savings on commute & hostel", "Study from anywhere alongside a job"), listOf("Requires strong self-discipline", "Lower peer immersion"), "Working learners & self-starters", "Students struggling without classroom accountability")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("Hostel deposits, mess hikes, exam/back-paper fees, books & laptop", "Moratorium interest accruing during education loan study years"),
            maintenanceCosts = listOf("Annual software subscriptions, certification renewals & commute"),
            warrantyInfo = listOf("NO institution can legally guarantee a job; focus on verifiable median placement data"),
            safetyConsiderations = listOf("Verify institute approvals only on official .gov.in / .org portals, not lookalike sites"),
            purchasingMistakes = listOf("Signing Income Share Agreements (ISAs) without calculating total repayment cap"),
            importantDocuments = listOf("10th/12th marksheets, ABC ID (DigiLocker), scholarship income/caste certs, fee receipts"),
            financialRisks = listOf("Large education loan EMI if starting salary is lower than projected"),
            longTermExpenses = listOf("Loan interest across 5–10 yr post-study repayment"),
            preDecisionChecks = listOf("Verify on ugc.gov.in / aicte.gov.in", "Check 3-year NIRF trend", "Message 3 real alumni on LinkedIn", "Estimate total cost in Savings Goal/EMI calculator")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Define Career Outcome", "Clarify the exact role, skill, or exam qualification you need."),
            DecisionStep(2, "Check Official Recognition", "Confirm UGC/UGC-DEB or AICTE approval FIRST—never skip this step."),
            DecisionStep(3, "Test Free Basics", "Try 3–4 weeks of SWAYAM/NPTEL before paying big tuition."),
            DecisionStep(4, "Calculate Full Cost & ROI", "Sum tuition + hostel + living + loan interest vs realistic median salary."),
            DecisionStep(5, "Talk to Recent Alumni", "Ask honest questions about lab quality, faculty & real placements."),
            DecisionStep(6, "Plan Funding & Scholarships", "Check NSP scholarships & estimate net fee with the Scholarship Calculator.")
        ),
        calculatorIds = listOf("study_budget", "course_fee_compare", "scholarship_calc"),
        linkedComparisonIds = listOf("laptop_under_45k"),
        topWebsites = listOf(
            RecommendedWebsite("UGC Official Portal", "UG", "ugc.gov.in", WebsiteType.OFFICIAL, "University Grants Commission regulating university recognition & online degrees.", "Verify university recognition, fake-university alerts & UGC-DEB online list.", "Mandatory check before enrolling in any Indian degree program.", "https://www.ugc.gov.in"),
            RecommendedWebsite("AICTE India", "AC", "aicte.gov.in", WebsiteType.OFFICIAL, "National statutory body approving engineering, technical & management institutes.", "Check approved colleges, scholarship info & curriculum updates.", "Essential check for B.Tech, diploma, MCA & MBA aspirants.", "https://www.aicte.gov.in"),
            RecommendedWebsite("NIRF Rankings", "NR", "nirfindia.org", WebsiteType.OFFICIAL, "Official Ministry of Education National Institutional Ranking Framework.", "Compare annual rankings across Overall, Engineering, Management & Colleges.", "Transparent metric-based government rankings (check multi-year trends).", "https://www.nirfindia.org"),
            RecommendedWebsite("SWAYAM Platform", "SW", "swayam.gov.in", WebsiteType.OFFICIAL, "Government of India free MOOC platform offering credit-transfer courses.", "Enroll free across school, UG, PG & skill subjects by top faculty.", "Best zero-cost way to explore fields & earn recognized credits.", "https://swayam.gov.in"),
            RecommendedWebsite("NPTEL (IIT/IISc)", "NP", "nptel.ac.in", WebsiteType.OFFICIAL, "Joint IIT & IISc online technical education & certification portal.", "Study engineering, AI, programming & science directly from IIT professors.", "Widely respected technical depth at minimal optional exam fee.", "https://nptel.ac.in"),
            RecommendedWebsite("LegalEdge (TopRankers)", "LE", "toprankers.com", WebsiteType.MARKETPLACE, "Dedicated CLAT, AILET & law entrance online/offline coaching platform.", "Search CLAT courses, mock tests, batches & preparation resources.", "Useful commercial coaching platform for law entrance aspirants.", "https://www.toprankers.com"),
            RecommendedWebsite("Coursera", "CS", "coursera.org", WebsiteType.MARKETPLACE, "Global online courses & certifications from universities and tech leaders.", "Search degree pathways, specializations & skill certificates.", "Strong option for flexible upskilling—verify Indian recognition if seeking a degree.", "https://www.coursera.org")
        ),
        websiteDisclaimer = "UGC, AICTE, NIRF, SWAYAM, and NPTEL are official Indian portals. LegalEdge (TopRankers) and Coursera are commercial learning platforms—verify accreditation & refund policies before enrolling.",
        aiTitle = "Education & Career Learning AI",
        aiScopeSummary = "College checks, UGC/AICTE/NIRF, SWAYAM/NPTEL, CLAT/exam coaching, scholarships & course fees.",
        aiGroundFacts = "Official portals: ugc.gov.in (incl. UGC-DEB for valid online/ODL degrees), aicte.gov.in (technical/management approval), nirfindia.org (rankings), swayam.gov.in (free MOOCs/credit transfer), nptel.ac.in (IIT/IISc tech), scholarships.gov.in (NSP), abc.gov.in (Academic Bank of Credits).",
        aiStarterPrompts = listOf("How to check if an online degree is valid?", "SWAYAM vs NPTEL explained", "CLAT online coaching vs self-study?", "इंजिनिअरिंग कॉलेज निवडताना काय तपासावे?")
    )

    val business = CategoryPageContent(
        categoryId = "business",
        heroSubtitle = "Job vs Business, startup costs, profit margins, Udyam MSME, GST limits & career growth",
        dataLabel = "Educational Guide + Verified MSME/GST/Startup India Thresholds",
        lastUpdated = "Dec 2026",
        sourceReferences = listOf("Udyam (udyamregistration.gov.in)", "GST Portal (gst.gov.in)", "Startup India (startupindia.gov.in)", "EPFO (epfindia.gov.in)"),
        education = TopicEducationSection(
            introduction = "Transitioning from a salaried job to a business—or comparing two career paths—requires cold cashflow math, not motivational slogans. Smart founders protect personal survival runway, validate real paying customers early, and register cleanly on official government portals.",
            whatItMeansAndHowItWorks = "A business earns Net Profit = Revenue − Variable Costs (materials, packaging, commissions) − Fixed Costs (rent, salaries, utilities, software) − Taxes. Break-even tells you the exact monthly sales required just to stop losing money.",
            whyItMatters = "Mixing personal savings with unvalidated startup expenses or ignoring GST/MSME compliance rules causes avoidable cash crunches and penalties.",
            keyTerms = listOf(
                "Gross vs Net Margin" to "Gross subtracts direct product costs; Net subtracts rent, staff, marketing & overhead too.",
                "Break-Even Revenue" to "Fixed Costs ÷ (1 − Variable Cost %): sales needed to hit ₹0 profit/loss.",
                "Personal Runway" to "Months your savings cover family bills if business revenue drops to zero.",
                "Udyam (MSME)" to "Free official government business classification unlocking credit/tender support.",
                "GST Threshold" to "Annual aggregate turnover limit above which GST registration becomes mandatory."
            ),
            classifications = listOf(
                "Career Path: Salaried Employment, Freelancing/Consulting, Side Business, Full-Time Startup",
                "Udyam MSME Scale: Micro, Small, Medium (based on investment & turnover)",
                "Entity Type: Sole Proprietorship, Partnership/LLP, Private Limited Company"
            ),
            howToChoose = "Validate demand with paying pilot customers FIRST (ideally while employed), keep 9–12 months personal living expenses separate, stress-test margins assuming slower sales, and consult a qualified CA before choosing entity type or GST registration.",
            decisionFactors = listOf(
                "Personal runway (9–12 mo family bills + EMIs saved separately)",
                "Gross & Net margin realism after discounts, returns & marketing",
                "Time to break-even & working capital tied up in customer credit",
                "Salaried perks forfeited (EPF match, group health cover, paid leave)",
                "Regulatory load (GST, FSSAI, Shop Act, local licenses)"
            ),
            costConsiderations = "Include hidden setup costs: refundable shop/office deposits, licensing, initial inventory, packaging, payment-gateway fees (2%), returns, marketing test budget & CA compliance fees.",
            shortVsLongTerm = "Businesses typically earn LESS than a stable job in Years 1–2 while building customers, trust & systems. Upside compounds later ONLY if unit economics are genuinely profitable.",
            realLifeExamples = listOf(
                "Cloud kitchen example: ₹4L setup, ₹65k/mo fixed cost, 45% variable food/aggregator cost → needs ~₹1.18L/month revenue just to break even BEFORE paying owner salary!",
                "Micro service freelancer earning ₹22L/yr in a normal state crosses the ₹20L GST services threshold and must verify GST registration."
            ),
            commonMistakes = listOf(
                "Quitting a stable job with only 2–3 months of personal savings.",
                "Forgetting to include owner's own salary when calculating 'profit'.",
                "Paying middlemen fees for Udyam MSME registration (it is FREE at udyamregistration.gov.in!).",
                "Failing to separate business current bank account from personal UPI."
            ),
            faqs = listOf(
                TopicFaq("What are the official Udyam MSME thresholds?", "Micro: Inv. ≤₹1 Cr & Turnover ≤₹5 Cr. Small: Inv. ≤₹10 Cr & Turnover ≤₹50 Cr. Medium: Inv. ≤₹50 Cr & Turnover ≤₹250 Cr."),
                TopicFaq("When is GST registration mandatory in India?", "Standard thresholds: Goods ₹40L (normal states) / ₹20L (special category states); Services/mixed ₹20L (normal) / ₹10L (special). Mandatory regardless of turnover for inter-state taxable supplies & most e-commerce sellers."),
                TopicFaq("Does Udyam registration cost money?", "No. Official Udyam registration at udyamregistration.gov.in is completely free—avoid third-party sites charging fees.")
            )
        ),
        optionTypes = listOf(
            OptionTypeCard("Salaried Employment", "Predictable monthly pay with statutory benefits.", "Company carries customer acquisition & revenue risk.", listOf("Steady cashflow, EPF match & group health cover", "Easier loan approvals"), listOf("Income ceiling tied to role", "Less schedule autonomy"), "Low-risk builders & folks supporting active EMIs"),
            OptionTypeCard("Side Business / Freelancing", "Service or micro-product run outside office hours.", "Tests real market demand before quitting main income.", listOf("Lowest financial risk", "Validates pricing & clients early"), listOf("Tight personal time & energy", "Check employer moonlighting policy"), "Aspiring founders validating ideas safely"),
            OptionTypeCard("Full-Time Business / Startup", "Dedicated venture owning product, ops, sales & risk.", "Profit scales with repeat customer value & unit margins.", listOf("Uncapped upside & ownership equity", "Creative & strategic freedom"), listOf("Irregular early income & stress", "Compliance & hiring responsibility"), "Founders with 9–12 mo runway & validated paying demand")
        ),
        comparisons = listOf(
            ComparisonTableBlock(
                title = "Official Udyam MSME Classification Thresholds",
                headers = listOf("Category", "Investment Limit", "Annual Turnover Limit"),
                rows = listOf(
                    listOf("Micro", "Up to ₹1 Crore", "Up to ₹5 Crore"),
                    listOf("Small", "Up to ₹10 Crore", "Up to ₹50 Crore"),
                    listOf("Medium", "Up to ₹50 Crore", "Up to ₹250 Crore")
                ),
                simpleExplanation = "Free registration on udyamregistration.gov.in—verify latest notifications with your CA."
            ),
            ComparisonTableBlock(
                title = "Official GST Registration Turnover Thresholds",
                headers = listOf("Supply Type", "Normal States", "Special Category States"),
                rows = listOf(
                    listOf("Goods (only)", "₹40 Lakh", "₹20 Lakh"),
                    listOf("Services / Mixed", "₹20 Lakh", "₹10 Lakh"),
                    listOf("Inter-state / E-comm*", "Mandatory", "Mandatory")
                ),
                simpleExplanation = "*Certain exemptions exist for specific notified services—confirm exact HSN/SAC rules with a CA."
            )
        ),
        prosCons = listOf(
            ProsConsEntry("Salaried Job", listOf("Predictable income, EPF & health cover", "Low personal capital loss risk"), listOf("Limited equity upside", "Dependent on employer decisions"), "Households with tight EMIs or building initial capital", "Founders craving full ownership with strong validated traction"),
            ProsConsEntry("Starting a Business", listOf("Long-term wealth & autonomy potential", "Direct reward for execution"), listOf("No guaranteed paycheck early on", "Taxes, GST & vendor payment delays"), "Risk-tolerant builders with savings runway & paying pilot clients", "Anyone borrowing high-APR loans to chase an untested idea")
        ),
        importantToKnow = ImportantThingsToKnow(
            hiddenCosts = listOf("Security deposits, statutory licenses, accounting/CA fees, payment gateway & return costs", "Working capital trapped in 30–60 day client invoices"),
            maintenanceCosts = listOf("Monthly rent, software SaaS, hosting, staff payroll & electricity"),
            warrantyInfo = listOf("Use written client contracts, clear scopes, GST invoices & payment milestones"),
            safetyConsiderations = listOf("Buy personal health insurance independent of employer BEFORE resigning", "Avoid pledging family home as collateral for an unvalidated idea"),
            purchasingMistakes = listOf("Skipping written partnership agreements on equity/exit clauses", "Scaling ads before fixing conversion or unit margin"),
            importantDocuments = listOf("PAN, separate Current A/C, Udyam certificate, GSTIN (if applicable), Shop Act/FSSAI"),
            financialRisks = listOf("Bad debts from delayed B2B payments", "Tax/GST late-filing penalties"),
            longTermExpenses = listOf("Self-funded retirement (NPS/PPF), insurance & team retention"),
            preDecisionChecks = listOf("Keep 9–12 mo family runway untouched", "Calculate break-even sales in Startup Margin calculator", "Verify free Udyam & GST rules directly on .gov.in portals")
        ),
        decisionSteps = listOf(
            DecisionStep(1, "Audit Personal Runway", "Separate 9–12 months of family expenses + personal health cover FIRST."),
            DecisionStep(2, "Validate With Real Sales", "Get 5–10 paying pilot customers before signing long leases."),
            DecisionStep(3, "Check Unit Economics", "Run the Startup Profit Margin calculator below with realistic variable costs."),
            DecisionStep(4, "Compare Job Total Comp", "Include EPF, bonus, insurance & leave value—not just base pay."),
            DecisionStep(5, "Register Cleanly", "Use official free Udyam & GST portals; consult a CA for structure & HSN/SAC."),
            DecisionStep(6, "Review Monthly Cashflow", "Track revenue, receivables & burn every month without fail.")
        ),
        calculatorIds = listOf("margin", "budget", "compound", "inflation"),
        linkedComparisonIds = listOf("cash_vs_emi"),
        topWebsites = listOf(
            RecommendedWebsite("Udyam Registration (MSME)", "UM", "udyamregistration.gov.in", WebsiteType.OFFICIAL, "Free official Ministry of MSME business registration portal.", "Register Micro/Small/Medium businesses and download official Udyam certificate.", "Official FREE gateway—never pay third-party lookalike agent fees.", "https://udyamregistration.gov.in"),
            RecommendedWebsite("GST Official Portal", "GS", "gst.gov.in", WebsiteType.OFFICIAL, "Government of India Goods & Services Tax compliance portal.", "Register GSTIN, verify suppliers, file returns & check rules.", "Authoritative primary source for Indian indirect tax compliance.", "https://www.gst.gov.in"),
            RecommendedWebsite("Startup India (DPIIT)", "SI", "startupindia.gov.in", WebsiteType.OFFICIAL, "DPIIT initiative supporting recognized startups across India.", "Apply for DPIIT recognition, explore schemes, incubators & learning hubs.", "Official gateway for startup benefits & mentorship networks.", "https://www.startupindia.gov.in"),
            RecommendedWebsite("National Career Service", "NC", "ncs.gov.in", WebsiteType.OFFICIAL, "Official Ministry of Labour jobs, skills & career guidance portal.", "Search verified job listings, career counseling & skill programs.", "Neutral government career platform for comparing pathways.", "https://www.ncs.gov.in"),
            RecommendedWebsite("EPFO Member Portal", "EP", "epfindia.gov.in", WebsiteType.OFFICIAL, "Employees' Provident Fund Organisation portal for salaried benefits.", "Track PF passbook, UAN, pension & transfer history when switching jobs.", "Essential check when comparing total salaried compensation vs business.", "https://www.epfindia.gov.in")
        ),
        websiteDisclaimer = "All 5 portals above are official Government of India services. Always consult a qualified Chartered Accountant (CA) for entity registration, taxation & GST filing.",
        aiTitle = "Business & Career AI",
        aiScopeSummary = "Job vs Business, startup costs, profit margin, break-even, Udyam MSME & GST limits.",
        aiGroundFacts = "Official thresholds: Udyam Micro ≤₹1 Cr inv/₹5 Cr turnover, Small ≤₹10 Cr/₹50 Cr, Medium ≤₹50 Cr/₹250 Cr (FREE at udyamregistration.gov.in). GST Goods ₹40L normal / ₹20L special; Services/mixed ₹20L normal / ₹10L special (mandatory for inter-state/most e-comm). Official portals: startupindia.gov.in, gst.gov.in, ncs.gov.in, epfindia.gov.in.",
        aiStarterPrompts = listOf("Job vs Business—when is it safe to quit?", "Explain break-even & profit margin", "What are Udyam MSME & GST limits?", "छोट्या व्यवसायाचा नफा आणि खर्च कसा मोजावा?")
    )
}

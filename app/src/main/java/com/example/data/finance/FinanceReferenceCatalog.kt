package com.example.data.finance

import java.util.Calendar

/**
 * Verified reference rates, finance calendar events, credit score education,
 * daily learning concepts, and the complete directory of Finance Department tools.
 * Every statutory rate is explicitly tagged REFERENCE (never misrepresented as a live feed)
 * and links straight to the official government / regulator portal.
 */
object FinanceReferenceCatalog {

    val officialRates: List<OfficialRateItem> = listOf(
        OfficialRateItem(
            id = "rbi_repo", category = "RBI & Inflation", name = "RBI Policy Repo Rate",
            rateLabel = "Verify latest on RBI", effectiveDate = "Updated bi-monthly by MPC",
            note = "Benchmark rate affecting home, car & personal loan interest rates. Check RBI MPC release for latest decision.",
            sourceName = "Reserve Bank of India (RBI)", sourceUrl = "https://www.rbi.org.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "india_cpi", category = "RBI & Inflation", name = "India CPI Inflation Rate",
            rateLabel = "Verify latest MoSPI", effectiveDate = "Released monthly (12th)",
            note = "Consumer Price Index measures household price inflation across India (RBI target band: 4% ± 2%).",
            sourceName = "MoSPI (Govt. of India)", sourceUrl = "https://mospi.gov.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "ppf_rate", category = "Small Savings (Govt.)", name = "PPF (Public Provident Fund)",
            rateLabel = "7.1% p.a. (Ref.)", effectiveDate = "Quarterly Govt. notification",
            note = "15-year lock-in, EEE tax-exempt status under Old Regime. Interest reviewed quarterly by Ministry of Finance.",
            sourceName = "National Savings Institute", sourceUrl = "https://www.nsiindia.gov.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "nsc_rate", category = "Small Savings (Govt.)", name = "NSC (National Savings Certificate)",
            rateLabel = "7.7% p.a. (Ref.)", effectiveDate = "Quarterly Govt. notification",
            note = "5-year fixed term, compounded annually, sovereign backed.",
            sourceName = "National Savings Institute", sourceUrl = "https://www.nsiindia.gov.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "ssy_rate", category = "Small Savings (Govt.)", name = "Sukanya Samriddhi Yojana (SSY)",
            rateLabel = "8.2% p.a. (Ref.)", effectiveDate = "Quarterly Govt. notification",
            note = "For girl child under 10 years. EEE tax benefit; verify current quarter rate on NSI portal.",
            sourceName = "National Savings Institute", sourceUrl = "https://www.nsiindia.gov.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "scss_rate", category = "Small Savings (Govt.)", name = "Senior Citizen Savings Scheme (SCSS)",
            rateLabel = "8.2% p.a. (Ref.)", effectiveDate = "Quarterly Govt. notification",
            note = "For residents aged 60+ with quarterly interest payout. Verify current ceiling and rate on NSI.",
            sourceName = "National Savings Institute", sourceUrl = "https://www.nsiindia.gov.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "pomis_rate", category = "Small Savings (Govt.)", name = "Post Office Monthly Income Scheme",
            rateLabel = "7.4% p.a. (Ref.)", effectiveDate = "Quarterly Govt. notification",
            note = "5-year tenure providing predictable monthly payouts.",
            sourceName = "India Post", sourceUrl = "https://www.indiapost.gov.in/", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "sbi_fd", category = "Bank FD & RD Rates", name = "Major Bank FD / RD Rates",
            rateLabel = "Check live bank slab", effectiveDate = "Changes by tenure & bank",
            note = "Bank Fixed Deposit & Recurring Deposit interest varies by tenure (7 days–10 years) and senior citizen bonus (+0.50% typical). Check official bank portals.",
            sourceName = "SBI Official Rates", sourceUrl = "https://sbi.co.in/web/interest-rates/deposit-rates", freshness = DataFreshness.REFERENCE
        ),
        OfficialRateItem(
            id = "amfi_nav", category = "Market Portals", name = "Mutual Fund NAV (Official)",
            rateLabel = "Published daily ~9–11 PM IST", effectiveDate = "Business days",
            note = "Live NAV lookup is integrated in Finance → Mutual Fund NAV via mfapi.in (AMFI source).",
            sourceName = "AMFI India", sourceUrl = "https://www.amfiindia.com/", freshness = DataFreshness.REFERENCE
        )
    )

    val calendarEvents: List<FinanceCalendarEvent> = listOf(
        FinanceCalendarEvent("evt_adv_q4", "Advance Tax — 4th Installment (100%)", "15 March", "Tax Deadline", "Pay remaining advance income tax for the financial year to avoid Section 234B/234C interest.", "https://www.incometax.gov.in/"),
        FinanceCalendarEvent("evt_fy_end", "Financial Year End & 80C/NPS Deadline", "31 March", "Tax Deadline", "Final date for FY tax-saving investments (PPF, ELSS, NPS, 80D) under Old Regime.", "https://www.incometax.gov.in/"),
        FinanceCalendarEvent("evt_rbi_apr", "RBI MPC Bi-Monthly Policy Review", "April (check RBI calendar)", "RBI Policy", "Monetary Policy Committee decides Repo Rate and inflation outlook.", "https://www.rbi.org.in/"),
        FinanceCalendarEvent("evt_adv_q1", "Advance Tax — 1st Installment (15%)", "15 June", "Tax Deadline", "Applicable if total estimated tax liability after TDS exceeds ₹10,000.", "https://www.incometax.gov.in/"),
        FinanceCalendarEvent("evt_itr_non", "ITR Filing Deadline (Non-Audit Individuals)", "31 July", "Tax Deadline", "Standard deadline to file annual Income Tax Return without late fee.", "https://www.incometax.gov.in/"),
        FinanceCalendarEvent("evt_adv_q2", "Advance Tax — 2nd Installment (45%)", "15 September", "Tax Deadline", "Cumulative 45% advance tax due.", "https://www.incometax.gov.in/"),
        FinanceCalendarEvent("evt_adv_q3", "Advance Tax — 3rd Installment (75%)", "15 December", "Tax Deadline", "Cumulative 75% advance tax due.", "https://www.incometax.gov.in/"),
        FinanceCalendarEvent("evt_budget", "Union Budget of India", "1 February", "Govt. Policy", "Annual federal budget covering tax slabs, capital gains rules, and savings schemes.", "https://www.indiabudget.gov.in/")
    )

    val creditScoreBands: List<Triple<String, String, String>> = listOf(
        Triple("750 – 900", "Excellent", "Best approval odds and lowest interest rates on home, auto & personal loans."),
        Triple("700 – 749", "Good", "Strong eligibility; most banks approve standard credit cards and loans easily."),
        Triple("650 – 699", "Fair", "May get approved with slightly higher interest rates or stricter income checks."),
        Triple("300 – 649", "Needs Work", "Focus on on-time payments, paying down card balances below 30%, and avoiding hard inquiries.")
    )

    val learningConcepts: List<DailyLearningConcept> = listOf(
        DailyLearningConcept(1, "Rule of 72", "Investing", "Quickly estimate how many years it takes to double your money at a fixed annual return.", "At 9% p.a., money doubles in about 72 ÷ 9 = 8 years.", "Small rate differences create huge gaps over 15–20 years."),
        DailyLearningConcept(2, "Emergency Fund", "Personal Finance", "Keep 3–6 months of essential expenses in liquid cash, savings, or FD.", "If essential bills are ₹30,000/month, aim for ₹90,000–₹1,80,000.", "Prevents selling long-term investments during job loss or medical shocks."),
        DailyLearningConcept(3, "XIRR vs CAGR", "Mutual Funds", "CAGR works for one-time lumpsum. XIRR measures true return when investing monthly via SIP.", "When cash enters on multiple dates, always judge SIP performance using XIRR.", "Never compare SIP return using simple absolute profit alone."),
        DailyLearningConcept(4, "Expense Ratio", "Mutual Funds", "Annual fee deducted from a mutual fund's NAV to manage the scheme.", "Direct plans often cost ~0.1–0.8% vs Regular plans ~1.0–2.0%.", "A 1% fee gap can cost lakhs over 20 years of compounding."),
        DailyLearningConcept(5, "Real Return (Inflation-Adjusted)", "Economics", "Your true wealth gain after subtracting inflation from nominal return.", "If an FD gives 7% and inflation is 5%, real return is ≈ 1.9%.", "Positive real return is what actually grows purchasing power."),
        DailyLearningConcept(6, "FOIR (Loan Eligibility)", "Banking", "Fixed Obligation to Income Ratio — lenders prefer total EMIs ≤ 40–50% of net monthly income.", "Earning ₹80,000/mo? Keep combined EMIs around ₹32,000–₹40,000 max.", "Paying off small loans first improves home loan eligibility."),
        DailyLearningConcept(7, "Snowball vs Avalanche Debt", "Banking", "Snowball clears smallest balance first (quick wins); Avalanche clears highest interest rate first (saves most money).", "Clearing a 36% credit card before a 9% education loan saves maximum interest.", "Pick whichever keeps you consistent every month."),
        DailyLearningConcept(8, "Step-Up SIP", "Mutual Funds", "Automatically increase your monthly SIP by 5–10% every year as income rises.", "A ₹10,000 SIP stepped up 10%/yr builds far more than a flat ₹10,000 SIP.", "Beats lifestyle creep effortlessly."),
        DailyLearningConcept(9, "Diversification", "Investing", "Spread money across uncorrelated assets (equity, debt, gold, cash) so one crash doesn't sink your plan.", "Combining index funds, PPF/FD, and 5–10% gold softens market swings.", "Diversification reduces risk without killing long-term growth."),
        DailyLearningConcept(10, "Credit Utilization Ratio", "Credit", "Percentage of your total credit card limit currently used.", "Using ₹15,000 on a ₹1,00,000 limit = 15% utilization (ideal < 30%).", "High utilization temporarily lowers credit score even if paid on time."),
        DailyLearningConcept(11, "Prepayment Power", "Loans", "Paying even 1 extra EMI per year on a long home loan cuts years off your tenure.", "Early prepayments reduce principal before heavy compound interest accumulates.", "Confirm your lender imposes zero foreclosure penalty on floating-rate loans."),
        DailyLearningConcept(12, "Sovereign Safety vs Market Risk", "Investing", "PPF/NSC/G-Secs carry government guarantee; equity/crypto fluctuate daily with no guaranteed profit.", "Match goal timeline: short-term (<3 yrs) → safe debt; long-term (7+ yrs) → diversified equity.", "Higher expected return always comes with higher uncertainty.")
    )

    fun todaysConcept(): DailyLearningConcept {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return learningConcepts[day % learningConcepts.size]
    }

    val allTools: List<FinanceToolItem> = listOf(
        // Investment & Wealth
        FinanceToolItem("portfolio_tracker", FinanceToolCategory.INVESTMENT_WEALTH, "Portfolio Tracker", "Track stocks, MFs, ETFs, gold & P/L", "TRACKER"),
        FinanceToolItem("dividend_calc", FinanceToolCategory.INVESTMENT_WEALTH, "Dividend Calculator", "Annual & monthly dividend income + yield"),
        FinanceToolItem("xirr_calc", FinanceToolCategory.INVESTMENT_WEALTH, "XIRR Calculator", "True annualized return on irregular cashflows"),
        FinanceToolItem("capital_gains_calc", FinanceToolCategory.INVESTMENT_WEALTH, "Capital Gains Calculator", "Estimate STCG / LTCG profit & net post-tax"),
        FinanceToolItem("investment_compare", FinanceToolCategory.INVESTMENT_WEALTH, "Compare Investments", "FD vs RD vs SIP vs PPF vs NSC vs Lumpsum vs Gold", "POPULAR"),

        // Banking & Credit
        FinanceToolItem("credit_score_info", FinanceToolCategory.BANKING_CREDIT, "Credit Score Information", "CIBIL/score bands & improvement guide"),
        FinanceToolItem("credit_card_emi", FinanceToolCategory.BANKING_CREDIT, "Credit Card EMI Calculator", "Monthly EMI, processing fee & tax cost"),
        FinanceToolItem("loan_eligibility", FinanceToolCategory.BANKING_CREDIT, "Loan Eligibility Calculator", "Max loan amount using income & FOIR"),
        FinanceToolItem("loan_prepayment", FinanceToolCategory.BANKING_CREDIT, "Loan Prepayment Calculator", "Interest & months saved by extra payment"),
        FinanceToolItem("balance_transfer", FinanceToolCategory.BANKING_CREDIT, "Balance Transfer Calculator", "Compare old rate vs new lender + fees"),
        FinanceToolItem("debt_payoff", FinanceToolCategory.BANKING_CREDIT, "Debt Payoff Planner", "Avalanche vs Snowball repayment schedule"),
        FinanceToolItem("overdraft_interest", FinanceToolCategory.BANKING_CREDIT, "Overdraft Interest Calculator", "Daily reducing balance OD interest cost"),

        // Advanced Finance
        FinanceToolItem("net_worth_tracker", FinanceToolCategory.ADVANCED_FINANCE, "Net Worth Tracker", "Assets vs liabilities & true wealth", "TRACKER"),
        FinanceToolItem("emergency_fund", FinanceToolCategory.ADVANCED_FINANCE, "Emergency Fund Calculator", "Ideal 3–12 month liquid safety cushion"),
        FinanceToolItem("compound_compare", FinanceToolCategory.ADVANCED_FINANCE, "Compound Interest Comparison", "Compare two rates or compounding frequencies"),
        FinanceToolItem("purchasing_power", FinanceToolCategory.ADVANCED_FINANCE, "Purchasing Power Calculator", "Future value of money after inflation"),
        FinanceToolItem("real_return", FinanceToolCategory.ADVANCED_FINANCE, "Real Return Calculator", "Fisher inflation-adjusted return rate"),
        FinanceToolItem("tax_saving", FinanceToolCategory.ADVANCED_FINANCE, "Tax Saving Calculator", "Old vs New Regime reference deduction check"),
        FinanceToolItem("passive_income", FinanceToolCategory.ADVANCED_FINANCE, "Passive Income Planner", "Corpus needed for target monthly income"),
        FinanceToolItem("wealth_simulator", FinanceToolCategory.ADVANCED_FINANCE, "Wealth Growth Simulator", "Base vs conservative vs optimistic scenarios"),

        // Live Financial Information
        FinanceToolItem("live_indices", FinanceToolCategory.LIVE_INFO, "Nifty 50 & Sensex", "Live/delayed index quotes & charts", "LIVE"),
        FinanceToolItem("live_metals", FinanceToolCategory.LIVE_INFO, "Gold & Silver Rates", "Global commodity price feed & chart", "LIVE"),
        FinanceToolItem("live_fx", FinanceToolCategory.LIVE_INFO, "Currency Exchange Rates", "160+ global currencies & converter", "LIVE"),
        FinanceToolItem("live_crypto", FinanceToolCategory.LIVE_INFO, "Cryptocurrency Prices", "BTC, ETH, SOL, BNB via CoinGecko", "LIVE"),
        FinanceToolItem("live_fd_rd", FinanceToolCategory.LIVE_INFO, "FD & RD Rates", "Official bank rate reference links", "REF"),
        FinanceToolItem("live_mf_nav", FinanceToolCategory.LIVE_INFO, "Mutual Fund NAV", "Official AMFI scheme search & chart", "AMFI"),
        FinanceToolItem("live_rbi_repo", FinanceToolCategory.LIVE_INFO, "RBI Repo Rate", "Official MPC policy rate portal", "RBI"),
        FinanceToolItem("live_inflation", FinanceToolCategory.LIVE_INFO, "Indian Inflation Rate", "Latest CPI inflation reference portal", "GOVT"),
        FinanceToolItem("live_small_savings", FinanceToolCategory.LIVE_INFO, "Small Savings Schemes", "PPF, NSC, SSY, SCSS & POMIS rates", "GOVT"),

        // AI Finance Tools
        FinanceToolItem("ai_assistant", FinanceToolCategory.AI_TOOLS, "AI Financial Assistant", "Ask any money or investing question", "AI"),
        FinanceToolItem("ai_invest_compare", FinanceToolCategory.AI_TOOLS, "AI Investment Comparison", "Structured pros/cons across assets", "AI"),
        FinanceToolItem("ai_sip_lumpsum", FinanceToolCategory.AI_TOOLS, "SIP vs Lumpsum Comparison", "Math + AI guidance for your horizon", "AI"),
        FinanceToolItem("ai_loan_cash", FinanceToolCategory.AI_TOOLS, "Loan vs Cash Comparison", "Opportunity cost analysis + AI summary", "AI"),
        FinanceToolItem("ai_budget_analysis", FinanceToolCategory.AI_TOOLS, "AI Budget Analysis", "Review your spending & saving ratio", "AI"),
        FinanceToolItem("ai_goal_planning", FinanceToolCategory.AI_TOOLS, "AI Financial Goal Planning", "Step-by-step plan for your goal", "AI"),
        FinanceToolItem("ai_what_if", FinanceToolCategory.AI_TOOLS, "What-if Financial Simulator", "Test rate shocks, raises & delays", "AI"),

        // Finance Calculators — Stock Market
        FinanceToolItem("stock_cagr", FinanceToolCategory.STOCK_CALC, "CAGR Calculator", "Annualized stock/portfolio growth"),
        FinanceToolItem("stock_avg", FinanceToolCategory.STOCK_CALC, "Stock Averaging Calculator", "New average buy price after adding shares"),
        FinanceToolItem("stock_pe", FinanceToolCategory.STOCK_CALC, "P/E & Valuation Ratio", "Price-to-earnings & earnings yield"),
        FinanceToolItem("stock_breakeven", FinanceToolCategory.STOCK_CALC, "Brokerage & Breakeven", "Buy/sell fees & minimum exit price"),

        // Mutual Fund Calculators
        FinanceToolItem("mf_sip", FinanceToolCategory.MUTUAL_FUND_CALC, "SIP Calculator", "Monthly SIP wealth & gain chart"),
        FinanceToolItem("mf_stepup_sip", FinanceToolCategory.MUTUAL_FUND_CALC, "Step-Up SIP Calculator", "Annual % step-up compounding boost"),
        FinanceToolItem("mf_lumpsum", FinanceToolCategory.MUTUAL_FUND_CALC, "Lumpsum Calculator", "One-time investment future value"),
        FinanceToolItem("mf_swp", FinanceToolCategory.MUTUAL_FUND_CALC, "SWP Calculator", "Systematic monthly withdrawal & balance"),
        FinanceToolItem("mf_expense_ratio", FinanceToolCategory.MUTUAL_FUND_CALC, "Expense Ratio Impact", "Fee drag comparing Direct vs Regular"),

        // Banking Calculators
        FinanceToolItem("bank_emi", FinanceToolCategory.BANKING_CALC, "Loan EMI Calculator", "Monthly EMI, interest & schedule"),
        FinanceToolItem("bank_fd", FinanceToolCategory.BANKING_CALC, "FD Calculator", "Fixed Deposit maturity & interest"),
        FinanceToolItem("bank_rd", FinanceToolCategory.BANKING_CALC, "RD Calculator", "Recurring Deposit maturity value"),
        FinanceToolItem("bank_ppf", FinanceToolCategory.BANKING_CALC, "PPF Calculator", "15-year+ sovereign compounding estimator"),
        FinanceToolItem("bank_simple", FinanceToolCategory.BANKING_CALC, "Simple Interest", "Quick P × R × T ÷ 100"),
        FinanceToolItem("bank_compound", FinanceToolCategory.BANKING_CALC, "Compound Interest", "Yearly/quarterly/monthly compounding"),

        // General Calculators
        FinanceToolItem("gen_percent", FinanceToolCategory.GENERAL_CALC, "Percentage Calculator", "Percent of value, increase & change"),
        FinanceToolItem("gen_ratio", FinanceToolCategory.GENERAL_CALC, "Ratio & Split Calculator", "Proportional shares & expense splitting"),

        // Personal Finance Calculators
        FinanceToolItem("pers_budget", FinanceToolCategory.PERSONAL_CALC, "50/30/20 Budget Planner", "Split income into Needs, Wants & Savings"),
        FinanceToolItem("pers_savings", FinanceToolCategory.PERSONAL_CALC, "Savings Goal Calculator", "Monthly saving needed for any target"),
        FinanceToolItem("pers_inflation", FinanceToolCategory.PERSONAL_CALC, "Inflation Impact", "Future cost of today's expenses"),

        // Retirement Calculators
        FinanceToolItem("ret_corpus", FinanceToolCategory.RETIREMENT_CALC, "Retirement Corpus & FIRE", "Target nest egg & monthly SIP required"),

        // Sales & Retail Calculators
        FinanceToolItem("retail_gst", FinanceToolCategory.SALES_RETAIL_CALC, "GST Calculator", "Add or remove GST (5/12/18/28%)"),
        FinanceToolItem("retail_discount", FinanceToolCategory.SALES_RETAIL_CALC, "Discount Calculator", "Final price & total savings"),
        FinanceToolItem("retail_margin", FinanceToolCategory.SALES_RETAIL_CALC, "Markup vs Margin", "Cost, selling price, gross margin %"),

        // Unit Converters
        FinanceToolItem("unit_currency", FinanceToolCategory.UNIT_CONVERTER, "Currency Converter", "Live FX rates across 160+ currencies"),
        FinanceToolItem("unit_gold", FinanceToolCategory.UNIT_CONVERTER, "Gold Weight Converter", "Gram ↔ Tola (10g/11.66g) ↔ Troy oz"),
        FinanceToolItem("unit_area", FinanceToolCategory.UNIT_CONVERTER, "Area Converter", "Sq Ft ↔ Sq M ↔ Acre ↔ Guntha"),
        FinanceToolItem("unit_length", FinanceToolCategory.UNIT_CONVERTER, "Length & Distance", "Km ↔ Mile ↔ Meter ↔ Foot")
    )
}

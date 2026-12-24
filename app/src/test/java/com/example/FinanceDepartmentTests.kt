package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GuestLocalStore
import com.example.data.GuestSnapshot
import com.example.data.finance.ChartRange
import com.example.data.finance.DataFreshness
import com.example.data.finance.FinanceApiService
import com.example.data.finance.GlobalLocaleCatalog
import com.example.data.finance.NetWorthEntry
import com.example.data.finance.PortfolioHolding
import com.example.data.finance.PriceAlertItem
import com.example.domain.finance.BankingAdvancedEngines
import com.example.domain.finance.InvestmentEngines
import com.example.domain.finance.MarketRetailConverterEngines
import com.example.i18n.financeStringsFor
import com.example.i18n.globalDecidelyStringsFor
import com.example.i18n.onboardingStringsFor
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.util.CurrencyFormatter
import com.example.viewmodel.DecidelyViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FinanceDepartmentTests {

    @Test
    fun investmentEngines_dividendAndXirr_areAccurate() {
        val div = InvestmentEngines.calculateDividend(100.0, 1000.0, 25.0)
        assertTrue(div.headlineValue.contains("2,500"))
        assertTrue(div.metrics.any { it.second == "2.50%" })

        // Cashflow: -1000 today, +1100 after 365 days -> exact 10% XIRR
        val xirr = InvestmentEngines.solveXirrPct(listOf(0.0 to -1000.0, 365.0 to 1100.0))
        assertNotNull(xirr)
        assertEquals(10.0, xirr!!, 0.05)

        val sipXirr = InvestmentEngines.calculateSipXirrEstimate(10_000.0, 36, 460_000.0)
        assertTrue(sipXirr.headlineValue.endsWith("%"))
    }

    @Test
    fun investmentEngines_fdRdSipLumpsumPpfSwpExpense_workCorrectly() {
        val cg = InvestmentEngines.calculateCapitalGains(100_000.0, 200_000.0, 18, 12.5)
        assertTrue(cg.headlineValue.contains("87,500"))

        val fd = InvestmentEngines.calculateFd(100_000.0, 7.0, 5.0, compoundingPerYear = 4)
        assertTrue(fd.metrics.any { it.first == "Principal Deposited" })

        val rd = InvestmentEngines.calculateRd(5_000.0, 6.5, 5.0)
        assertTrue(rd.metrics.any { it.second == "60 months" })

        val sip = InvestmentEngines.calculateSip(10_000.0, 12.0, 10.0)
        val stepUp = InvestmentEngines.calculateSip(10_000.0, 12.0, 10.0, stepUpAnnualPct = 10.0)
        assertTrue(stepUp.bars.last().primary > sip.bars.last().primary)

        val ls = InvestmentEngines.calculateLumpsum(100_000.0, 10.0, 10.0)
        assertTrue(ls.headlineValue.contains("2,59,374"))

        val ppf = InvestmentEngines.calculatePpf(100_000.0, 7.1, 15)
        assertTrue(ppf.metrics.any { it.second == "15 years" })

        val swp = InvestmentEngines.calculateSwp(1_000_000.0, 50_000.0, 6.0, 5)
        assertTrue(swp.metrics.any { it.second.contains("Depletes") })

        val exp = InvestmentEngines.calculateExpenseRatioImpact(10_000.0, 20, 12.0, 0.2, 1.5)
        assertFalse(exp.headlineValue.isBlank())
    }

    @Test
    fun investmentComparison_returnsAllSevenAssetsWithHonestLabels() {
        val rows = InvestmentEngines.compareInvestments(totalBudget = 120_000.0, years = 10)
        assertEquals(7, rows.size)
        val ids = rows.map { it.id }.toSet()
        assertEquals(setOf("fd", "rd", "ppf", "nsc", "sip", "lumpsum", "gold"), ids)
        assertTrue(rows.first { it.id == "fd" }.isGuaranteed)
        assertTrue(rows.first { it.id == "ppf" }.isGuaranteed)
        assertTrue(rows.first { it.id == "nsc" }.isGuaranteed)
        assertFalse(rows.first { it.id == "sip" }.isGuaranteed)
        assertFalse(rows.first { it.id == "lumpsum" }.isGuaranteed)
        assertFalse(rows.first { it.id == "gold" }.isGuaranteed)
        rows.forEach { assertTrue(it.maturityValue > it.totalInvested) }
    }

    @Test
    fun bankingAdvancedEngines_debtAvalancheSavesAtLeastAsMuchAsSnowball() {
        val debt = BankingAdvancedEngines.calculateDebtPayoff(
            debt1Balance = 80_000.0, debt1RatePct = 36.0,
            debt2Balance = 200_000.0, debt2RatePct = 10.0,
            monthlyBudget = 18_000.0
        )
        // bars[0] = Avalanche, bars[1] = Snowball; secondaryValue = total interest
        assertTrue(debt.bars[0].secondary <= debt.bars[1].secondary + 0.01)

        val card = BankingAdvancedEngines.calculateCreditCardEmi(60_000.0, 15.0, 12)
        assertTrue(card.metrics.any { it.first == "True Total Cost" })

        val elig = BankingAdvancedEngines.calculateLoanEligibility(80_000.0, 10_000.0, 45.0, 8.75, 20.0)
        assertFalse(elig.headlineValue.isBlank())

        val prepay = BankingAdvancedEngines.calculateLoanPrepayment(2_500_000.0, 8.75, 15.0, 5_000.0)
        assertTrue(prepay.bars[1].secondary < prepay.bars[0].secondary)

        val bt = BankingAdvancedEngines.calculateBalanceTransfer(2_000_000.0, 9.6, 8.5, 15.0, 15_000.0)
        assertTrue(bt.headlineLabel.contains("Savings"))

        val od = BankingAdvancedEngines.calculateOverdraftInterest(36_500.0, 10.0, 10)
        assertTrue(od.headlineValue.contains("100.00"))

        val ef = BankingAdvancedEngines.calculateEmergencyFund(30_000.0, 6, 60_000.0, 10_000.0)
        assertTrue(ef.headlineValue.contains("1,80,000"))

        val cc = BankingAdvancedEngines.calculateCompoundComparison(100_000.0, 7.0, 12.0, 15)
        assertTrue(cc.bars[1].secondary > cc.bars[0].secondary)

        val pp = BankingAdvancedEngines.calculatePurchasingPower(100_000.0, 6.0, 10)
        assertTrue(pp.bars[1].primary < 100_000.0)

        val rr = BankingAdvancedEngines.calculateRealReturn(7.0, 5.0)
        assertTrue(rr.headlineValue.startsWith("1.90%"))

        val tax = BankingAdvancedEngines.calculateTaxSavingRef(1_200_000.0, 150_000.0, 25_000.0, 50_000.0)
        assertFalse(tax.headlineValue.isBlank())

        val passive = BankingAdvancedEngines.calculatePassiveIncome(50_000.0, 4.0)
        assertTrue(passive.headlineValue.contains("1,50,00,000"))

        val sim = BankingAdvancedEngines.calculateWealthSimulator(200_000.0, 15_000.0, 15, 11.0)
        assertTrue(sim.bars[2].primary > sim.bars[1].primary)
        assertTrue(sim.bars[1].primary > sim.bars[0].primary)

        val fire = BankingAdvancedEngines.calculateRetirementFire(30, 55, 50_000.0, 6.0, 11.0)
        assertFalse(fire.headlineValue.isBlank())
    }

    @Test
    fun marketRetailConverters_produceExpectedMath() {
        val cagr = MarketRetailConverterEngines.calculateCagr(100_000.0, 200_000.0, 10.0)
        assertTrue(cagr.headlineValue.startsWith("7.18%"))

        val avg = MarketRetailConverterEngines.calculateStockAverage(10.0, 500.0, 10.0, 400.0)
        assertTrue(avg.headlineValue.contains("450.00"))

        val pe = MarketRetailConverterEngines.calculatePeRatio(1000.0, 50.0)
        assertEquals("20.00", pe.headlineValue)

        val be = MarketRetailConverterEngines.calculateBrokerageBreakeven(100.0, 10.0, 0.5)
        assertTrue(be.headlineValue.contains("101.00"))

        val gstAdd = MarketRetailConverterEngines.calculateGst(1000.0, 18.0, removeGst = false)
        assertTrue(gstAdd.headlineValue.contains("1,180.00"))
        val gstRem = MarketRetailConverterEngines.calculateGst(1180.0, 18.0, removeGst = true)
        assertTrue(gstRem.headlineValue.contains("1,000.00"))

        val disc = MarketRetailConverterEngines.calculateDiscount(2000.0, 25.0)
        assertTrue(disc.headlineValue.contains("1,500.00"))

        val mm = MarketRetailConverterEngines.calculateMarkupVsMargin(100.0, 150.0)
        assertTrue(mm.headlineValue.startsWith("33.33%"))

        val pct = MarketRetailConverterEngines.calculatePercentage(250.0, 20.0)
        assertEquals("50.00", pct.headlineValue)

        val ratio = MarketRetailConverterEngines.calculateRatioSplit(1000.0, 1.0, 3.0)
        assertTrue(ratio.headlineValue.contains("250.00"))

        val gold = MarketRetailConverterEngines.convertGoldWeight(31.1034768)
        assertTrue(gold.headlineValue.startsWith("1.0000"))

        val area = MarketRetailConverterEngines.convertAreaSqFt(1089.0)
        assertTrue(area.metrics.any { it.first == "Guntha" && it.second.startsWith("1.000") })

        val len = MarketRetailConverterEngines.convertLengthKm(1.0)
        assertTrue(len.headlineValue.startsWith("0.621"))
    }

    @Test
    fun financeApiParsers_parseValidPayloadsAndRejectInvalidOrHttpUrls() {
        val fxJson = """{"result":"success","base_code":"INR","time_last_update_utc":"Thu, 24 Dec 2026 00:00:01","rates":{"USD":0.012,"EUR":0.011,"BAD":-1}}"""
        val fx = FinanceApiService.parseFxRatesJson(fxJson, "INR")
        assertEquals("INR", fx.baseCurrency)
        assertEquals(0.012, fx.rates["USD"]!!, 1e-6)
        assertNull(fx.rates["BAD"])

        val yahooJson = """
            {"chart":{"result":[{"meta":{"symbol":"^NSEI","currency":"INR","regularMarketPrice":24500.5,"chartPreviousClose":24300.0,"exchangeName":"NSI"},
            "timestamp":[1700000000,1700086400],"indicators":{"quote":[{"close":[24350.0,24500.5]}]}}]}}
        """.trimIndent()
        val quote = FinanceApiService.parseYahooChartJson(yahooJson, "^NSEI", "Nifty 50", ChartRange.ONE_DAY)
        assertEquals("^NSEI", quote.symbol)
        assertEquals(24500.5, quote.price, 0.01)
        assertEquals(DataFreshness.DELAYED, quote.freshness)
        assertEquals(2, quote.series.size)

        val cgJson = """{"bitcoin":{"inr":8500000.0,"inr_24h_change":2.4},"ethereum":{"inr":310000.0,"inr_24h_change":-1.1}}"""
        val crypto = FinanceApiService.parseCoinGeckoJson(cgJson, "inr")
        assertEquals(2, crypto.size)
        assertEquals("BTC", crypto.first().symbol)

        val mfSearch = """[{"schemeCode":122639,"schemeName":"Parag Parikh Flexi Cap Fund"}]"""
        assertEquals(1, FinanceApiService.parseMfSearchJson(mfSearch).size)

        val mfNav = """{"meta":{"scheme_code":"122639","scheme_name":"Parag Parikh Flexi Cap"},"data":[{"date":"23-12-2026","nav":"88.1234"},{"date":"22-12-2026","nav":"87.9000"}]}"""
        val nav = FinanceApiService.parseMfNavJson(mfNav, "122639")
        assertEquals(88.1234, nav.latestNav, 0.0001)
        assertEquals(2, nav.history.size)

        val rssXml = """
            <rss><channel>
              <item>
                <title>RBI keeps repo rate steady</title>
                <link>https://www.rbi.org.in/press/1</link>
                <description><![CDATA[<b>Policy</b> update]]></description>
                <pubDate>Thu, 24 Dec 2026 05:00:00 +0000</pubDate>
              </item>
              <item>
                <title>Insecure HTTP item</title>
                <link>http://example.com/bad</link>
              </item>
            </channel></rss>
        """.trimIndent()
        val news = FinanceApiService.parseRssXml(rssXml, "RBI India", "RBI / Policy")
        assertEquals(1, news.size)
        assertEquals("https://www.rbi.org.in/press/1", news.first().articleUrl)
        assertFalse(news.first().summary.contains("<b>"))
        assertFalse(FinanceApiService.isSafeHttpsUrl("http://example.com"))
        assertFalse(FinanceApiService.isSafeHttpsUrl("javascript:alert(1)"))
        assertTrue(FinanceApiService.isSafeHttpsUrl("https://www.rbi.org.in/"))
    }

    @Test(expected = Exception::class)
    fun financeApiParser_rejectsMalformedFxJson() {
        FinanceApiService.parseFxRatesJson("{broken", "INR")
    }

    @Test
    fun globalLocaleAndCurrencyFormatter_workWorldwide() {
        val us = GlobalLocaleCatalog.countryByCode("US")
        assertEquals("USD", us.defaultCurrencyCode)
        val india = GlobalLocaleCatalog.countryByCode("IN")
        assertEquals("INR", india.defaultCurrencyCode)
        assertTrue(GlobalLocaleCatalog.searchCountries("japan").any { it.defaultCurrencyCode == "JPY" })
        assertTrue(GlobalLocaleCatalog.searchCurrencies("euro").any { it.code == "EUR" })
        assertTrue(GlobalLocaleCatalog.searchLanguages("arabic").first().isRtl)
        assertFalse(GlobalLocaleCatalog.languageByCode("EN").isRtl)

        assertEquals("₹1,00,000", CurrencyFormatter.format(100_000.0, "INR", 0))
        assertEquals("$1,250.50", CurrencyFormatter.format(1250.5, "USD", 2))
        assertEquals("$2.5M", CurrencyFormatter.formatCompact(2_500_000.0, "USD"))

        val usd = CurrencyFormatter.convert(100.0, "INR", "USD", "INR", mapOf("USD" to 0.012))
        assertEquals(1.2, usd!!, 0.001)
        assertNull(CurrencyFormatter.convert(100.0, "INR", "XYZ", "INR", mapOf("USD" to 0.012)))

        listOf("EN", "HI", "MR", "ES", "FR", "DE", "AR", "PT").forEach { code ->
            assertTrue(onboardingStringsFor(code).welcomeHeading.isNotBlank())
            assertTrue(financeStringsFor(code).deptTitle.isNotBlank())
            assertTrue(globalDecidelyStringsFor(code).navHome.isNotBlank())
        }
    }

    @Test
    fun guestLocalStore_persistsFinanceDataAndOnboardingAcrossProfileUpdates() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_finance_guest_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = GuestLocalStore(prefs)

        assertFalse(store.isOnboardingCompleted())
        store.saveSnapshot(
            GuestSnapshot(
                profile = UserProfile(displayName = "Asha", language = "EN", countryCode = "US", currencyCode = "USD", onboardingCompleted = true),
                portfolio = listOf(PortfolioHolding(id = "h1", symbol = "AAPL", name = "Apple", quantity = 5.0, avgBuyPrice = 180.0, currentPrice = 200.0, currency = "USD")),
                priceAlerts = listOf(PriceAlertItem(id = "a1", symbol = "^NSEI", label = "Nifty 50", condition = "ABOVE", targetPrice = 25000.0)),
                netWorth = listOf(NetWorthEntry(id = "n1", title = "Cash", kind = "ASSET", amount = 5000.0, currency = "USD"))
            )
        )
        store.setOnboardingCompleted(true)
        assertTrue(store.isOnboardingCompleted())

        // Changing language via DecidelyViewModel in Guest Mode MUST NOT erase Finance collections
        val vm = DecidelyViewModel(repository = null, guestStore = store)
        vm.setLanguage(AppLanguage.HI)
        vm.setLocaleSelection("IN", "INR", "MR")

        val loaded = store.loadSnapshot()
        assertEquals("MR", loaded.profile.language)
        assertEquals("INR", loaded.profile.currencyCode)
        assertEquals(1, loaded.portfolio.size)
        assertEquals("AAPL", loaded.portfolio.first().symbol)
        assertEquals(1, loaded.priceAlerts.size)
        assertEquals(1, loaded.netWorth.size)
        assertEquals(3, loaded.itemCount)
    }
}

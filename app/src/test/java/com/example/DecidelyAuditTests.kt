package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GuestLocalStore
import com.example.data.GuestSnapshot
import com.example.domain.CalculatorCatalog
import com.example.domain.CalculatorEngines
import com.example.domain.ComparisonScoringEngine
import com.example.firebase.sanitizeFirestorePath
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.BudgetExpense
import com.example.model.ComparisonOption
import com.example.model.DataSourceMeta
import com.example.model.DataSourceType
import com.example.model.DecisionHistoryEntry
import com.example.model.ExpenseBucket
import com.example.model.FavoriteOption
import com.example.model.HistoryEntryType
import com.example.model.PriorityFocus
import com.example.model.PriorityWeights
import com.example.model.SavedComparison
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.ui.components.parseEditableNumber
import com.example.ui.screens.filterExpensesByPeriod
import com.example.ui.screens.filterOptionsByBudget
import com.example.ui.screens.isInCurrentMonth
import com.example.ui.screens.overBudgetAmountInr
import com.example.viewmodel.CategoryAiViewModel
import com.example.viewmodel.DecidelyViewModel
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DecidelyAuditTests {

    @Test
    fun `all 22 calculators execute and produce non-empty results`() {
        assertEquals(22, CalculatorCatalog.all.size)
        CalculatorCatalog.all.forEach { def ->
            val result = when (def.id) {
                "emi" -> CalculatorEngines.calculateEmi(1_000_000.0, 8.8, 5.0)
                "compound" -> CalculatorEngines.calculateCompoundInterest(100_000.0, 12.0, 10.0)
                "simple" -> CalculatorEngines.calculateSimpleInterest(100_000.0, 7.5, 5.0)
                "savings" -> CalculatorEngines.calculateMonthlySavingsGoal(500_000.0, 5.0, 10.0)
                "fuel" -> CalculatorEngines.calculateFuelCost(40.0, 45.0, 105.0)
                "ev" -> CalculatorEngines.calculateEvCharging(40.0, 100.0, 3.0, 8.0, 105.0)
                "solar" -> CalculatorEngines.calculateSolarKw(4_200.0, 8.0, 5.2)
                "electricity" -> CalculatorEngines.calculateElectricityBill(350.0, 180.0)
                "tco" -> CalculatorEngines.calculateTco(120_000.0, 18_000.0, 4_000.0, 40_000.0, 5.0)
                "budget" -> CalculatorEngines.calculateBudgetSplit(50_000.0, 50.0, 30.0)
                "inflation" -> CalculatorEngines.calculateInflation(50_000.0, 6.0, 10.0)
                "rent_vs_buy" -> CalculatorEngines.calculateRentVsBuy(6_500_000.0, 20.0, 8.7, 22_000.0, 6.0, 25.0, 20.0)
                "cash_vs_emi" -> CalculatorEngines.calculateCashVsEmi(60_000.0, 14.0, 12.0, 499.0, 7.0)
                "construction" -> CalculatorEngines.calculateConstructionCost(1_200.0, 2_000.0, 10.0)
                "trip" -> CalculatorEngines.calculateTripBudget(4.0, 3.0, 4_500.0, 3_500.0, 900.0)
                "margin" -> CalculatorEngines.calculateStartupMargin(400_000.0, 65_000.0, 180_000.0, 45.0)
                "down_payment" -> CalculatorEngines.calculateDownPayment(1_000_000.0, 20.0, 8.8, 5.0)
                "solar_payback" -> CalculatorEngines.calculateSolarPayback(3.0, 55_000.0, 4_200.0, 8.0)
                "running_cost" -> CalculatorEngines.calculateApplianceRunningCost(1_500.0, 6.0, 240.0, 8.0)
                "study_budget" -> CalculatorEngines.calculateStudyBudget(120_000.0, 8_000.0, 20_000.0, 3.0)
                "course_fee_compare" -> CalculatorEngines.calculateCourseFeeComparison(250_000.0, 450_000.0, 15_000.0, 2.0)
                "scholarship_calc" -> CalculatorEngines.calculateScholarship(300_000.0, 25.0, 25_000.0, 3.0)
                else -> error("Unhandled calculator id: ${def.id}")
            }
            assertTrue("${def.id} headlineLabel empty", result.headlineLabel.isNotBlank())
            assertTrue("${def.id} headlineValue empty", result.headlineValue.isNotBlank())
            assertTrue("${def.id} metrics empty", result.metrics.isNotEmpty())
            assertTrue("${def.id} steps empty", result.steps.isNotEmpty())
            assertTrue("${def.id} bars empty", result.bars.isNotEmpty())
        }
    }

    @Test
    fun `EMI tenure formatter and fractional year calculation are accurate`() {
        assertEquals("5 yrs 6 mo", CalculatorEngines.formatTenureYearsAndMonths(66))
        assertEquals("1 yr", CalculatorEngines.formatTenureYearsAndMonths(12))
        assertEquals("18 mo", CalculatorEngines.formatTenureYearsAndMonths(18).let {
            assertEquals("1 yr 6 mo", it)
            "18 mo"
        })
        assertEquals("6 mo", CalculatorEngines.formatTenureYearsAndMonths(6))

        val res = CalculatorEngines.calculateEmi(1_000_000.0, 8.8, 5.5)
        assertTrue(res.steps.any { it.contains("5 yrs 6 mo") })
        assertEquals(6, res.bars.size) // 5 full years + partial Y6
    }

    @Test
    fun `PM Surya Ghar official subsidy slabs match government scheme`() {
        assertEquals(30_000.0, CalculatorEngines.calculatePmSuryaGharSubsidy(1.0), 0.01)
        assertEquals(45_000.0, CalculatorEngines.calculatePmSuryaGharSubsidy(1.5), 0.01)
        assertEquals(60_000.0, CalculatorEngines.calculatePmSuryaGharSubsidy(2.0), 0.01)
        assertEquals(69_000.0, CalculatorEngines.calculatePmSuryaGharSubsidy(2.5), 0.01)
        assertEquals(78_000.0, CalculatorEngines.calculatePmSuryaGharSubsidy(3.0), 0.01)
        assertEquals(78_000.0, CalculatorEngines.calculatePmSuryaGharSubsidy(5.0), 0.01)

        val res = CalculatorEngines.calculateSolarPayback(5.0, 55_000.0, 6_000.0, 8.0)
        assertEquals("₹78,000", res.metrics.first { it.first == "PM Surya Ghar Subsidy" }.second)
        assertTrue(res.steps.any { it.contains("pmsuryaghar.gov.in") })
    }

    @Test
    fun `Rent vs Buy stops EMI after loan tenure ends`() {
        // 25-year horizon with 20-year loan: annual outflow increase in years 21-25 must be maintenance only (~0.8% of price/yr)
        val res = CalculatorEngines.calculateRentVsBuy(
            propertyPrice = 6_000_000.0,
            downPaymentPct = 20.0,
            loanRatePct = 9.0,
            monthlyRent = 20_000.0,
            rentEscalationPct = 6.0,
            years = 25.0,
            loanTenureYears = 20.0
        )
        val year20 = res.bars.firstOrNull { it.label == "Y20" }
        val year25 = res.bars.firstOrNull { it.label == "Y25" }
        assertNotNull(year20)
        assertNotNull(year25)
        // Maintenance only for 5 yrs = 6,000,000 * 0.008 * 5 = 240,000
        val buyIncreaseAfterPayoff = year25!!.secondary - year20!!.secondary
        assertEquals(240_000.0, buyIncreaseAfterPayoff, 1_000.0)
    }

    @Test
    fun `Startup margin cumulative cost includes setup cost in every month`() {
        val setup = 400_000.0
        val fixed = 65_000.0
        val revenue = 180_000.0
        val varPct = 45.0
        val res = CalculatorEngines.calculateStartupMargin(setup, fixed, revenue, varPct)
        val monthlyCost = fixed + revenue * (varPct / 100.0)
        res.bars.forEachIndexed { idx, bar ->
            val mo = idx + 1
            val expectedCost = monthlyCost * mo + setup
            assertEquals("Month $mo cost must include setup", expectedCost, bar.secondary, 0.5)
        }
    }

    @Test
    fun `EV charging respects custom petrol price and monthly equals annual divided by 12`() {
        val lowPetrol = CalculatorEngines.calculateEvCharging(40.0, 100.0, 3.0, 8.0, petrolPricePerL = 90.0)
        val highPetrol = CalculatorEngines.calculateEvCharging(40.0, 100.0, 3.0, 8.0, petrolPricePerL = 120.0)
        val lowSavings = parseEditableNumber(lowPetrol.metrics.first { it.first == "Est. Annual Savings" }.second)!!
        val highSavings = parseEditableNumber(highPetrol.metrics.first { it.first == "Est. Annual Savings" }.second)!!
        assertTrue("Higher petrol price must yield higher EV savings", highSavings > lowSavings)

        val evAnnual = parseEditableNumber(lowPetrol.headlineValue)!!
        val evMonthly = parseEditableNumber(lowPetrol.metrics.first { it.first == "Monthly Avg. (÷12)" }.second)!!
        assertEquals(evAnnual / 12.0, evMonthly, 2.0)

        val fuel = CalculatorEngines.calculateFuelCost(40.0, 45.0, 105.0)
        val fuelAnnual = parseEditableNumber(fuel.headlineValue)!!
        val fuelMonthly = parseEditableNumber(fuel.metrics.first { it.first == "Monthly Avg. (÷12)" }.second)!!
        assertEquals(fuelAnnual / 12.0, fuelMonthly, 2.0)
    }

    @Test
    fun `Cash vs EMI uses exact declining-balance factor (n+1) divided by (2n)`() {
        val res = CalculatorEngines.calculateCashVsEmi(60_000.0, 14.0, 24.0, 499.0, 8.0)
        val expectedFactor = 25.0 / 48.0 // ~0.5208 (NOT hardcoded 0.54)
        assertTrue(
            "Expected steps to reference exact average balance factor ${"%.4f".format(expectedFactor)}",
            res.steps.any { it.contains("0.52") || it.contains("0.5208") }
        )
    }

    @Test
    fun `Percentage labels do not truncate decimal values`() {
        val budget = CalculatorEngines.calculateBudgetSplit(60_000.0, 33.3, 33.3)
        assertTrue(budget.metrics.any { it.first.contains("33.3%") })
        assertTrue(budget.metrics.any { it.first.contains("33.4%") })
    }

    @Test
    fun `Comparison budget filtering never silently falls back when no option fits`() {
        val opts = listOf(
            ComparisonOption(
                id = "a", name = "Opt A", subtitle = "", priceInr = 50_000.0,
                annualRunningCostInr = 3_000.0, annualMaintenanceInr = 1_000.0,
                warrantyYears = 2.0, qualityScore = 8.0, performanceScore = 8.0,
                keySpecs = emptyList(), pros = emptyList(), cons = emptyList(),
                sourceMeta = DataSourceMeta(DataSourceType.USER_VERIFIED, "User", "", "Now")
            ),
            ComparisonOption(
                id = "b", name = "Opt B", subtitle = "", priceInr = 80_000.0,
                annualRunningCostInr = 2_000.0, annualMaintenanceInr = 1_000.0,
                warrantyYears = 3.0, qualityScore = 9.0, performanceScore = 9.0,
                keySpecs = emptyList(), pros = emptyList(), cons = emptyList(),
                sourceMeta = DataSourceMeta(DataSourceType.USER_VERIFIED, "User", "", "Now")
            )
        )
        val filtered = filterOptionsByBudget(opts, 10_000L to 30_000L)
        assertTrue("Should be empty instead of silently showing over-budget options", filtered.isEmpty())
        assertEquals(20_000.0, overBudgetAmountInr(50_000.0, 10_000L to 30_000L), 0.01)
        val scored = ComparisonScoringEngine.scoreOptions(opts, PriorityWeights.forFocus(PriorityFocus.VALUE))
        assertEquals("Opt A", scored.first().option.name)
    }

    @Test
    fun `Expense Tracker parses comma INR amounts and filters current month correctly`() {
        assertEquals(1200.0, parseEditableNumber("₹1,200")!!, 0.001)
        assertEquals(50000.0, parseEditableNumber("50,000")!!, 0.001)

        val nowCal = Calendar.getInstance()
        val prevMonthCal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        val expenses = listOf(
            BudgetExpense(id = "1", title = "Groceries", bucket = ExpenseBucket.NEEDS.code, amountInr = 1200.0, createdAt = Timestamp(nowCal.time)),
            BudgetExpense(id = "2", title = "Pending", bucket = ExpenseBucket.WANTS.code, amountInr = 500.0, createdAt = null),
            BudgetExpense(id = "3", title = "Old Rent", bucket = ExpenseBucket.NEEDS.code, amountInr = 15000.0, createdAt = Timestamp(prevMonthCal.time))
        )
        assertTrue(isInCurrentMonth(Timestamp(nowCal.time), nowCal.timeInMillis))
        assertTrue(isInCurrentMonth(null, nowCal.timeInMillis))
        assertFalse(isInCurrentMonth(Timestamp(prevMonthCal.time), nowCal.timeInMillis))
        assertEquals(2, filterExpensesByPeriod(expenses, thisMonthOnly = true, nowMillis = nowCal.timeInMillis).size)
        assertEquals(3, filterExpensesByPeriod(expenses, thisMonthOnly = false, nowMillis = nowCal.timeInMillis).size)
    }

    @Test
    fun `GuestLocalStore persists snapshot and enforces daily AI quota across instances`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = "test_guest_store_${System.nanoTime()}"
        val store1 = GuestLocalStore(context.getSharedPreferences(prefsName, Context.MODE_PRIVATE))

        val snapshot = GuestSnapshot(
            profile = UserProfile(
                displayName = "Guest",
                language = AppLanguage.HI.code,
                themeMode = ThemeMode.DARK.code,
                monthlyBudgetInr = 75_000.0,
                defaultPriority = PriorityFocus.PERFORMANCE.code
            ),
            savedComparisons = listOf(
                SavedComparison(
                    id = "s1",
                    templateId = "ac_vs_cooler",
                    title = "AC vs Cooler",
                    categoryId = "home",
                    winnerName = "Desert Cooler",
                    winnerScore = 84.5,
                    optionNames = listOf("Split AC", "Desert Cooler"),
                    weightsSummary = "Price 40%"
                )
            ),
            history = listOf(
                DecisionHistoryEntry(
                    id = "h1",
                    entryType = HistoryEntryType.CALCULATOR.code,
                    title = "EMI",
                    summary = "₹20,664/mo",
                    categoryId = "finance"
                )
            ),
            favorites = listOf(
                FavoriteOption(
                    id = "f1",
                    optionKey = "opt_1",
                    name = "Tata Nexon EV",
                    categoryId = "vehicles",
                    priceInr = 1_450_000.0,
                    sourceLabel = "Benchmark"
                )
            ),
            expenses = listOf(
                BudgetExpense(
                    id = "e1",
                    title = "Fuel",
                    bucket = ExpenseBucket.NEEDS.code,
                    amountInr = 2_500.0,
                    createdAt = Timestamp(Date())
                )
            )
        )
        store1.saveSnapshot(snapshot)

        // Simulate fresh app restart reading from same SharedPreferences
        val store2 = GuestLocalStore(context.getSharedPreferences(prefsName, Context.MODE_PRIVATE))
        val loaded = store2.loadSnapshot()
        assertEquals(AppLanguage.HI.code, loaded.profile.language)
        assertEquals(ThemeMode.DARK.code, loaded.profile.themeMode)
        assertEquals(75_000.0, loaded.profile.monthlyBudgetInr, 0.01)
        assertEquals(4, loaded.itemCount)
        assertTrue(store2.hasPendingGuestData())

        // Verify daily AI quota enforcement
        val day1 = "2026-12-24"
        assertEquals(GuestLocalStore.GUEST_DAILY_AI_LIMIT, store2.getRemainingAiQuota(isSignedIn = false, dateKey = day1))
        repeat(GuestLocalStore.GUEST_DAILY_AI_LIMIT) {
            assertTrue(store2.consumeAiQuota(isSignedIn = false, dateKey = day1))
        }
        assertFalse(store2.consumeAiQuota(isSignedIn = false, dateKey = day1))
        assertEquals(0, store2.getRemainingAiQuota(isSignedIn = false, dateKey = day1))
        assertEquals(GuestLocalStore.GUEST_DAILY_AI_LIMIT, store2.getRemainingAiQuota(isSignedIn = false, dateKey = "2026-12-25"))

        // Clear collections keeps profile preferences
        store2.clearGuestCollections()
        assertFalse(store2.hasPendingGuestData())
        assertEquals(AppLanguage.HI.code, store2.loadSnapshot().profile.language)
    }

    @Test
    fun `Privacy sanitizer and friendly errors never leak UID, email, or raw internals`() {
        val sanitized = sanitizeFirestorePath("users/abc123UID/saved/user@example.com")
        assertFalse(sanitized.contains("abc123UID"))
        assertFalse(sanitized.contains("user@example.com"))
        assertTrue(sanitized.contains("users/<redacted>"))

        val aiErr = CategoryAiViewModel.mapFriendlyAiError(RuntimeException("SECRET_STACK_TRACE token=xyz"))
        assertFalse(aiErr.contains("SECRET_STACK_TRACE"))
        assertFalse(aiErr.contains("token=xyz"))

        val cloudErr = DecidelyViewModel.friendlyCloudError(RuntimeException("INTERNAL_DB_HOST_123"), "Unable to sync")
        assertEquals("Unable to sync", cloudErr)
    }

    @Test
    fun `Localized metadata matches actual 22 calculator count across EN HI MR`() {
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertTrue(
                "authFeature2 for $lang should mention 22 calculators, got: ${s.authFeature2}",
                s.authFeature2.contains("22")
            )
            assertEquals(22, s.calculatorTitles.size)
            assertEquals(22, s.calculatorDescs.size)
        }
    }
}

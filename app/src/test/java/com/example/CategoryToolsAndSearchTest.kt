package com.example

import com.example.data.category.CategoryPagesCatalog
import com.example.domain.CalculatorEngines
import com.example.util.PortalSearchUrlBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryToolsAndSearchTest {

    @Test
    fun `toprankers routes CLAT topic directly to CLAT coaching and other topics to search`() {
        val clatUrl = PortalSearchUrlBuilder.buildAutoSearchUrl(
            baseUrl = "https://www.toprankers.com",
            query = "CLAT Online Coaching"
        )
        assertEquals("https://www.toprankers.com/clat-online-coaching", clatUrl)

        val otherUrl = PortalSearchUrlBuilder.buildAutoSearchUrl(
            baseUrl = "https://www.toprankers.com",
            query = "Judiciary prep"
        )
        assertEquals("https://www.toprankers.com/search?q=Judiciary+prep", otherUrl)
    }

    @Test
    fun `education portals use native search for exact topic`() {
        assertEquals(
            "https://www.coursera.org/search?query=Data+Science",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://www.coursera.org", "Data Science")
        )
        assertEquals(
            "https://swayam.gov.in/explorer?searchText=CLAT+Online+Coaching",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://swayam.gov.in", "CLAT Online Coaching")
        )
        assertEquals(
            "https://nptel.ac.in/courses?search=Python+Programming",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://nptel.ac.in", "Python Programming")
        )
        assertEquals(
            "https://www.pw.live/study/batches?search=NEET+2026",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://www.pw.live", "NEET 2026")
        )
    }

    @Test
    fun `vehicle portals search exact model including EV models and never redirect to google`() {
        assertEquals(
            "https://www.cardekho.com/search?q=Tata+Nexon+EV",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://www.cardekho.com", "Tata Nexon EV")
        )
        assertEquals(
            "https://www.carwale.com/search/?q=Hyundai+Creta",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://www.carwale.com", "Hyundai Creta")
        )
        assertEquals(
            "https://www.zigwheels.com/search?q=Tata+Nexon+EV",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://www.zigwheels.com", "Tata Nexon EV")
        )
        assertEquals(
            "https://www.cardekho.com/electric-cars",
            PortalSearchUrlBuilder.buildAutoSearchUrl("https://www.cardekho.com", "electric cars")
        )

        val allPortals = listOf(
            "https://www.toprankers.com",
            "https://www.coursera.org",
            "https://swayam.gov.in",
            "https://nptel.ac.in",
            "https://www.cardekho.com",
            "https://www.carwale.com",
            "https://www.paisabazaar.com",
            "https://www.bankbazaar.com",
            "https://www.amazon.in",
            "https://www.flipkart.com"
        )
        allPortals.forEach { base ->
            val url = PortalSearchUrlBuilder.buildAutoSearchUrl(base, "CLAT Online Coaching")
            assertFalse("Must never redirect $base through Google: $url", url.contains("google.com/search"))
        }
    }

    @Test
    fun `education category exposes only education calculators`() {
        val eduIds = CategoryPagesCatalog.byId("education").calculatorIds
        assertEquals(
            listOf("study_budget", "course_fee_compare", "scholarship_calc"),
            eduIds
        )
        val forbidden = listOf("emi", "fuel", "ev", "compound", "savings", "solar", "rent_vs_buy")
        forbidden.forEach { id ->
            assertFalse("Education must not include $id", id in eduIds)
        }
    }

    @Test
    fun `cars and finance categories expose expected relevant calculators`() {
        val vehicleIds = CategoryPagesCatalog.byId("vehicles").calculatorIds
        assertTrue(vehicleIds.containsAll(listOf("emi", "fuel", "ev")))
        assertFalse("Vehicles must not include study_budget", "study_budget" in vehicleIds)

        val financeIds = CategoryPagesCatalog.byId("money").calculatorIds
        assertTrue(financeIds.containsAll(listOf("savings", "emi", "compound")))
        assertFalse("Finance must not include fuel", "fuel" in financeIds)
    }

    @Test
    fun `study budget calculator computes exact multi-year total`() {
        val res = CalculatorEngines.calculateStudyBudget(
            annualTuitionInr = 100000.0,
            monthlyLivingInr = 10000.0,
            annualSuppliesInr = 20000.0,
            durationYears = 3.0
        )
        // (100,000 + 120,000 + 20,000) * 3 = 720,000
        assertEquals("Total Study Budget", res.headlineLabel)
        assertEquals("₹7,20,000", res.headlineValue)
        assertEquals(3, res.bars.size)
        val monthlyMetric = res.metrics.first { it.first == "Monthly Average" }.second
        assertEquals("₹20,000", monthlyMetric)
    }

    @Test
    fun `course fee comparison identifies cheaper option and exact savings`() {
        val res = CalculatorEngines.calculateCourseFeeComparison(
            optionAFeeInr = 250000.0,
            optionBFeeInr = 450000.0,
            annualExtrasInr = 15000.0,
            durationYears = 2.0
        )
        // A total = 280,000, B total = 480,000, diff = 200,000
        assertEquals("Option A Saves", res.headlineLabel)
        assertEquals("₹2,00,000", res.headlineValue)
        assertEquals("₹2,80,000", res.metrics.first { it.first == "Option A Total" }.second)
        assertEquals("₹4,80,000", res.metrics.first { it.first == "Option B Total" }.second)
    }

    @Test
    fun `scholarship calculator applies waiver and fixed grant accurately`() {
        val res = CalculatorEngines.calculateScholarship(
            totalFeeInr = 300000.0,
            scholarshipPct = 25.0,
            fixedGrantInr = 25000.0,
            durationYears = 3.0
        )
        // waiver = 75,000 + grant = 25,000 = 100,000 saved; net = 200,000
        assertEquals("Net Fee Payable", res.headlineLabel)
        assertEquals("₹2,00,000", res.headlineValue)
        assertEquals("₹1,00,000", res.metrics.first { it.first == "Total Savings" }.second)
    }

    @Test
    fun `scholarship calculator caps total aid at gross fee`() {
        val res = CalculatorEngines.calculateScholarship(
            totalFeeInr = 100000.0,
            scholarshipPct = 90.0,
            fixedGrantInr = 50000.0,
            durationYears = 2.0
        )
        assertEquals("₹0", res.headlineValue)
        assertEquals("₹1,00,000", res.metrics.first { it.first == "Total Savings" }.second)
    }
}

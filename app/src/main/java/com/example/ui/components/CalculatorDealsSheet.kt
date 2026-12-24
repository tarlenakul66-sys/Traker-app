package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppLanguage
import com.example.model.AppLanguage
import com.example.util.PortalSearchUrlBuilder

data class CalculatorDealPortal(
    val name: String,
    val monogram: String,
    val badge: String,
    val description: String,
    val buttonLabel: String,
    val url: String
)

fun calculatorDealsCtaLabel(calculatorId: String, language: AppLanguage): String = when (calculatorId) {
    "trip" -> when (language) {
        AppLanguage.MR -> "बुकिंग आणि डील्स पहा"
        AppLanguage.HI -> "बुकिंग और डील्स देखें"
        AppLanguage.EN -> "Show Me Bookings & Deals"
    }
    "solar", "solar_payback" -> when (language) {
        AppLanguage.MR -> "सबसिडी आणि व्हेंडर पहा"
        AppLanguage.HI -> "सब्सिडी और वेंडर देखें"
        AppLanguage.EN -> "Check Subsidy & Vendors"
    }
    "emi", "down_payment", "cash_vs_emi" -> when (language) {
        AppLanguage.MR -> "लाईव्ह लोन व EMI डील्स पहा"
        AppLanguage.HI -> "लाइव लोन व EMI डील देखें"
        AppLanguage.EN -> "Compare Live Loan & EMI Deals"
    }
    "rent_vs_buy", "construction" -> when (language) {
        AppLanguage.MR -> "घरे आणि लोकल रेट पहा"
        AppLanguage.HI -> "घर और लोकल रेट देखें"
        AppLanguage.EN -> "Browse Homes & Rates"
    }
    "fuel", "ev" -> when (language) {
        AppLanguage.MR -> "कार, EV आणि डीलर डील्स पहा"
        AppLanguage.HI -> "कार, EV और डीलर डील्स देखें"
        AppLanguage.EN -> "Compare Vehicles & Deals"
    }
    "tco", "running_cost", "electricity" -> when (language) {
        AppLanguage.MR -> "बेस्ट डील्स व स्टार रेटिंग पहा"
        AppLanguage.HI -> "बेस्ट डील्स व स्टार रेटिंग देखें"
        AppLanguage.EN -> "Shop Best Deals & Ratings"
    }
    "margin" -> when (language) {
        AppLanguage.MR -> "MSME व बिझनेस पोर्टल पहा"
        AppLanguage.HI -> "MSME व बिज़नेस पोर्टल देखें"
        AppLanguage.EN -> "Explore MSME & Business Portals"
    }
    "study_budget", "course_fee_compare", "scholarship_calc" -> when (language) {
        AppLanguage.MR -> "कोर्स व शिष्यवृत्ती पोर्टल पहा"
        AppLanguage.HI -> "कोर्स व स्कॉलरशिप पोर्टल देखें"
        AppLanguage.EN -> "Explore Courses & Scholarships"
    }
    else -> when (language) {
        AppLanguage.MR -> "सरकारी योजना व रेट पहा"
        AppLanguage.HI -> "योजनाएं और लाइव रेट देखें"
        AppLanguage.EN -> "Explore Live Rates & Schemes"
    }
}

private fun portalsForCalculator(calculatorId: String, contextSummary: String): List<CalculatorDealPortal> = when (calculatorId) {
    "trip" -> listOf(
        CalculatorDealPortal(
            "MakeMyTrip", "MM", "Booking",
            "Live hotel rooms, homestays & flights matching your plan ($contextSummary).",
            "Book on MakeMyTrip", "https://www.makemytrip.com"
        ),
        CalculatorDealPortal(
            "Goibibo Hotels", "GB", "Booking",
            "Compare real room tariffs, guest ratings & free-cancellation stays.",
            "Book on Goibibo", "https://www.goibibo.com/hotels/"
        ),
        CalculatorDealPortal(
            "Cleartrip", "CT", "Booking",
            "Clean fare calendars for flights & refundable hotel bookings.",
            "Book on Cleartrip", "https://www.cleartrip.com"
        ),
        CalculatorDealPortal(
            "IRCTC Official", "IR", "Official",
            "Book zero-markup Indian Railways tickets up to 60 days ahead.",
            "Book on IRCTC", "https://www.irctc.co.in"
        ),
        CalculatorDealPortal(
            "Incredible India", "IN", "Official",
            "Verified tourist attractions, seasons & state itineraries.",
            "Explore Destinations", "https://www.incredibleindia.gov.in"
        )
    )
    "solar", "solar_payback" -> listOf(
        CalculatorDealPortal(
            "PM Surya Ghar Portal", "SG", "Official",
            "Check real subsidy eligibility (₹30k–₹78k) & empanelled vendors for your setup ($contextSummary).",
            "Apply on PM Surya Ghar", "https://pmsuryaghar.gov.in"
        ),
        CalculatorDealPortal(
            "MNRE India", "MN", "Official",
            "Verify approved ALMM solar module manufacturers & official scheme rules.",
            "Visit MNRE", "https://mnre.gov.in"
        ),
        CalculatorDealPortal(
            "BEE India", "BE", "Official",
            "Check star ratings to reduce home electricity load before sizing solar.",
            "Check BEE Ratings", "https://www.beeindia.gov.in"
        ),
        CalculatorDealPortal(
            "Mercom India", "MI", "Guide",
            "Track live India rooftop solar prices, tariffs & net-metering updates.",
            "Read Mercom India", "https://mercomindia.com"
        )
    )
    "emi", "down_payment", "cash_vs_emi" -> listOf(
        CalculatorDealPortal(
            "BankBazaar", "BB", "Comparison",
            "Compare current home, car & personal loan offers matching your estimate ($contextSummary).",
            "Compare on BankBazaar", "https://www.bankbazaar.com"
        ),
        CalculatorDealPortal(
            "Paisabazaar", "PB", "Comparison",
            "Check live lender interest rates, processing fees & foreclosure terms.",
            "Compare on Paisabazaar", "https://www.paisabazaar.com"
        ),
        CalculatorDealPortal(
            "RBI Consumer Portal", "RB", "Official",
            "Verify official repo-linked lending rules & borrower protection guidelines.",
            "Visit RBI", "https://www.rbi.org.in"
        ),
        CalculatorDealPortal(
            "CarWale", "CW", "Comparison",
            "Cross-check on-road vehicle quotes & dealer finance offers before taking loans.",
            "Check on CarWale", "https://www.carwale.com"
        )
    )
    "rent_vs_buy", "construction" -> listOf(
        CalculatorDealPortal(
            "99acres", "99", "Marketplace",
            "Browse real flats, plots & local rents fitting your estimate ($contextSummary).",
            "Explore on 99acres", "https://www.99acres.com"
        ),
        CalculatorDealPortal(
            "Magicbricks", "MB", "Marketplace",
            "Compare verified society rents, resale values & locality price trends.",
            "Explore on Magicbricks", "https://www.magicbricks.com"
        ),
        CalculatorDealPortal(
            "Housing.com", "HS", "Marketplace",
            "Map-based listings with RERA IDs & neighborhood commute insights.",
            "Explore on Housing.com", "https://housing.com"
        ),
        CalculatorDealPortal(
            "PMAY Urban 2.0", "PM", "Official",
            "Check official government housing subsidy eligibility for first-time buyers.",
            "Check PMAY 2.0", "https://pmay-urban.gov.in"
        ),
        CalculatorDealPortal(
            "NHB RESIDEX", "NH", "Official",
            "Official city-wise housing price index trends across India.",
            "Visit NHB", "https://www.nhb.org.in"
        )
    )
    "fuel", "ev" -> listOf(
        CalculatorDealPortal(
            "CarDekho", "CD", "Comparison",
            "Check live on-road prices, mileage & dealer offers matching your usage ($contextSummary).",
            "Compare on CarDekho", "https://www.cardekho.com"
        ),
        CalculatorDealPortal(
            "CarWale", "CW", "Comparison",
            "Filter cars & EVs by exact budget, NCAP safety & city dealer quotes.",
            "Compare on CarWale", "https://www.carwale.com"
        ),
        CalculatorDealPortal(
            "ZigWheels", "ZW", "Guide",
            "Compare EV scooters, commuter bikes & real-world range tests.",
            "Check on ZigWheels", "https://www.zigwheels.com"
        ),
        CalculatorDealPortal(
            "MyCarHelpline", "MC", "Guide",
            "Verify real periodic service costs, warranties & monthly dealer schemes.",
            "Check MyCarHelpline", "https://www.mycarhelpline.com"
        )
    )
    "tco", "running_cost", "electricity" -> listOf(
        CalculatorDealPortal(
            "Croma", "CR", "Retailer",
            "Check live inverter AC, fridge & appliance prices matching your estimate ($contextSummary).",
            "Shop on Croma", "https://www.croma.com"
        ),
        CalculatorDealPortal(
            "Reliance Digital", "RD", "Retailer",
            "Compare warranties, installation fees & store-pickup deals.",
            "Shop Reliance Digital", "https://www.reliancedigital.in"
        ),
        CalculatorDealPortal(
            "Amazon India", "AM", "Marketplace",
            "Compare verified buyer reviews, exchange offers & bank discounts.",
            "Check on Amazon", "https://www.amazon.in"
        ),
        CalculatorDealPortal(
            "Flipkart", "FK", "Marketplace",
            "Cross-check appliance sale prices, extended warranty & open-box delivery.",
            "Check on Flipkart", "https://www.flipkart.com"
        ),
        CalculatorDealPortal(
            "BEE Star Labels", "BE", "Official",
            "Verify official energy star ratings before buying any appliance.",
            "Verify on BEE", "https://www.beeindia.gov.in"
        )
    )
    "margin" -> listOf(
        CalculatorDealPortal(
            "Udyam MSME (Free)", "UM", "Official",
            "Register your business FREE on the official MSME portal ($contextSummary).",
            "Register on Udyam", "https://udyamregistration.gov.in"
        ),
        CalculatorDealPortal(
            "Startup India", "SI", "Official",
            "Explore DPIIT recognition, official schemes, mentors & funding hubs.",
            "Visit Startup India", "https://www.startupindia.gov.in"
        ),
        CalculatorDealPortal(
            "GST Official Portal", "GS", "Official",
            "Check official GST registration thresholds, slabs & compliance rules.",
            "Visit GST Portal", "https://www.gst.gov.in"
        ),
        CalculatorDealPortal(
            "National Career Service", "NC", "Official",
            "Compare hiring trends, salary benchmarks & skill programs.",
            "Visit NCS", "https://www.ncs.gov.in"
        )
    )
    "study_budget", "course_fee_compare", "scholarship_calc" -> listOf(
        CalculatorDealPortal(
            "LegalEdge (TopRankers)", "LE", "Coaching",
            "Search CLAT, AILET & law entrance online coaching batches & fees ($contextSummary).",
            "Search on LegalEdge", "https://www.toprankers.com"
        ),
        CalculatorDealPortal(
            "SWAYAM Platform", "SW", "Official",
            "Government of India free MOOC courses with credit-transfer options.",
            "Search on SWAYAM", "https://swayam.gov.in"
        ),
        CalculatorDealPortal(
            "NPTEL (IIT/IISc)", "NP", "Official",
            "IIT & IISc online technical courses & low-cost certification exams.",
            "Search on NPTEL", "https://nptel.ac.in"
        ),
        CalculatorDealPortal(
            "National Scholarship Portal", "NS", "Official",
            "Check Central & State Government scholarship eligibility & deadlines.",
            "Visit NSP Portal", "https://scholarships.gov.in"
        ),
        CalculatorDealPortal(
            "Coursera", "CS", "Platform",
            "Search university specializations, professional certificates & online degrees.",
            "Search on Coursera", "https://www.coursera.org"
        ),
        CalculatorDealPortal(
            "NIRF Rankings", "NR", "Official",
            "Compare official Indian university & college rankings before paying fees.",
            "Check NIRF Rankings", "https://www.nirfindia.org"
        )
    )
    else -> listOf(
        CalculatorDealPortal(
            "AMFI India", "AM", "Official",
            "Official mutual fund education & category benchmarks for your goal ($contextSummary).",
            "Visit AMFI", "https://www.amfiindia.com"
        ),
        CalculatorDealPortal(
            "SEBI Investor Portal", "SB", "Official",
            "Verify registered advisors, investor protection rules & awareness guides.",
            "Visit SEBI", "https://investor.sebi.gov.in"
        ),
        CalculatorDealPortal(
            "RBI Official", "RB", "Official",
            "Check official deposit safety, policy rates & savings scheme rules.",
            "Visit RBI", "https://www.rbi.org.in"
        ),
        CalculatorDealPortal(
            "BankBazaar", "BB", "Comparison",
            "Compare current FD, savings account & term-insurance rates in India.",
            "Compare on BankBazaar", "https://www.bankbazaar.com"
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorDealsSheet(
    calculatorId: String,
    headlineLabel: String,
    headlineValue: String,
    contextSummary: String,
    budgetMinInr: Long? = null,
    budgetMaxInr: Long? = null,
    nights: Int? = null,
    travelers: Int? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val portals = portalsForCalculator(calculatorId, contextSummary)
    var searchKeyword by remember(calculatorId) {
        mutableStateOf(PortalSearchUrlBuilder.defaultQueryForCalculator(calculatorId, contextSummary))
    }

    val title = when (calculatorId) {
        "trip" -> when (language) {
            AppLanguage.MR -> "रिअल बुकिंग आणि रूम डील्स"
            AppLanguage.HI -> "रियल बुकिंग और रूम डील्स"
            AppLanguage.EN -> "Real Bookings & Room Deals"
        }
        else -> when (language) {
            AppLanguage.MR -> "तुमच्या प्लॅननुसार रिअल डील्स"
            AppLanguage.HI -> "आपके प्लान के हिसाब से रियल डील्स"
            AppLanguage.EN -> "Real Deals for Your Plan"
        }
    }

    val honestyNote = when (language) {
        AppLanguage.MR -> "लाईव्ह रूम्स, उपलब्धता आणि ताज्या किंमती थेट संबंधित अधिकृत वेबसाईटवर दिसतील — कोणतेही खोटे किंवा जुने भाव दाखवले जात नाहीत."
        AppLanguage.HI -> "लाइव रूम्स, उपलब्धता और ताज़ा कीमतें सीधे संबंधित आधिकारिक वेबसाइट पर दिखेंगी — कोई नकली या पुराने भाव नहीं दिखाए जाते।"
        AppLanguage.EN -> "Live availability, room options & real-time prices load directly on each official website—no fake or cached quotes."
    }

    val searchFieldLabel = when (calculatorId) {
        "trip" -> when (language) {
            AppLanguage.MR -> "शहर किंवा ठिकाण (ऑटो-सर्च)"
            AppLanguage.HI -> "शहर या जगह (ऑटो-सर्च)"
            AppLanguage.EN -> "City or Destination (Auto-Search)"
        }
        else -> when (language) {
            AppLanguage.MR -> "नेमके काय शोधायचे? (ऑटो-सर्च)"
            AppLanguage.HI -> "क्या खोजना है? (ऑटो-सर्च)"
            AppLanguage.EN -> "Auto-Search Keyword"
        }
    }

    val openWebsite: (String) -> Unit = { url ->
        try {
            val autoUrl = PortalSearchUrlBuilder.buildAutoSearchUrl(
                baseUrl = url,
                query = searchKeyword,
                budgetMinInr = budgetMinInr,
                budgetMaxInr = budgetMaxInr,
                nights = nights,
                travelers = travelers
            )
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(autoUrl)))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open website on this device", Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Live Calculator Setup Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$headlineLabel: $headlineValue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = contextSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            // Editable Auto-Search Keyword / Destination Field
            OutlinedTextField(
                value = searchKeyword,
                onValueChange = { searchKeyword = it },
                label = { Text(searchFieldLabel) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deal_sheet_search_input")
            )

            if (calculatorId == "trip" || calculatorId == "rent_vs_buy") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(PortalSearchUrlBuilder.quickTravelCities) { city ->
                        FilterChip(
                            selected = searchKeyword.equals(city, ignoreCase = true),
                            onClick = { searchKeyword = city },
                            label = { Text(city, maxLines = 1) },
                            modifier = Modifier.testTag("deal_city_${city.lowercase()}")
                        )
                    }
                }
            }

            // Honest Live-Data Notice
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                )
                Text(
                    text = honestyNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Famous Verified Booking / Comparison / Official Portal Cards
            portals.forEach { portal ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = portal.monogram,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = portal.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = portal.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = portal.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = { openWebsite(portal.url) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("deal_open_${portal.monogram.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(portal.buttonLabel, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

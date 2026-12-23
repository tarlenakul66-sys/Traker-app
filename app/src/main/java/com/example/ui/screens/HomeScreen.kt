package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogCategories
import com.example.data.CatalogRepository
import com.example.data.DecisionGuidesCatalog
import com.example.domain.CalculatorCatalog
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.model.AppLanguage
import com.example.model.ComparisonTemplate
import com.example.model.DataSourceType
import com.example.model.DecisionCategory
import com.example.model.DecisionHistoryEntry
import com.example.model.ThemeMode
import com.example.ui.components.DataTrustBadge
import com.example.ui.components.DecidelyBrandMark
import com.example.ui.components.LanguageSwitcherPill
import com.example.ui.components.categoryIcon
import com.example.util.InrFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    historyEntries: List<DecisionHistoryEntry>,
    themeMode: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenComparison: (String) -> Unit,
    onOpenCalculator: (String) -> Unit,
    onOpenGuides: (categoryId: String, searchQuery: String) -> Unit,
    onExploreAllCompare: () -> Unit,
    onExploreAllCalculators: () -> Unit
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategorySheet by remember { mutableStateOf<DecisionCategory?>(null) }

    val matchingTemplates = remember(searchQuery) {
        CatalogRepository.search(searchQuery)
    }
    val matchingCategories = remember(searchQuery, language) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) CatalogCategories.all
        else CatalogCategories.all.filter { cat ->
            cat.titleEn.lowercase().contains(q) ||
                cat.titleHi.contains(q) ||
                cat.titleMr.contains(q) ||
                cat.subtopics.any { it.lowercase().contains(q) }
        }
    }
    val matchingCalcs = remember(searchQuery, language) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) CalculatorCatalog.all
        else CalculatorCatalog.all.filter { c ->
            (strings.calculatorTitles[c.id] ?: c.id).lowercase().contains(q) ||
                (strings.calculatorDescs[c.id] ?: "").lowercase().contains(q)
        }
    }
    val matchingGuides = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else DecisionGuidesCatalog.search(searchQuery)
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Compact brand subtitle (logo, language & theme toggle sit in the global top bar)
            item {
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    placeholder = {
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Inline search results when user types
            if (searchQuery.isNotBlank()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                    .clickable { onOpenGuides("all", searchQuery) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Search guides & portals: \"$searchQuery\"",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            matchingGuides.take(3).forEach { guide ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenGuides(guide.categoryId, guide.title) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(guide.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            guide.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            matchingTemplates.take(3).forEach { tmpl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenComparison(tmpl.id) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.CompareArrows,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tmpl.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            tmpl.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    DataTrustBadge(DataSourceType.DEMO_BENCHMARK)
                                }
                            }
                            matchingCalcs.take(3).forEach { calc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenCalculator(calc.id) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Calculate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        strings.calculatorTitles[calc.id] ?: calc.id,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (matchingGuides.isEmpty() && matchingTemplates.isEmpty() && matchingCalcs.isEmpty() && matchingCategories.isEmpty()) {
                                Text(
                                    text = "No preset matched—tap above to browse all manual guides & portals.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Decision Guides & Official Portals Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenGuides("all", "") }
                        .testTag("home_guides_hero_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_assistant_bg),
                        contentDescription = "Decision Guides & Official Portals banner",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(206.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(206.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF07132D).copy(alpha = 0.92f),
                                        Color(0xFF0B2559).copy(alpha = 0.72f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = Color(0xFF2DD4BF),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ALL 9 CATEGORIES • VERIFIED PORTALS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF2DD4BF)
                            )
                        }
                        Text(
                            text = strings.guidesHeroTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = strings.guidesHeroSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(0.78f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = { onOpenGuides("all", "") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2DD4BF),
                                contentColor = Color(0xFF042F2E)
                            ),
                            modifier = Modifier.testTag("home_open_guides_button")
                        ) {
                            Text(strings.guidesHeroButton, style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Quick Guide & Calculator shortcut chips
            item {
                val quickLinks = remember {
                    listOf(
                        Triple("Inverter AC Guide", "products", "Inverter"),
                        Triple("PM Surya Ghar", "solar", "Surya Ghar"),
                        Triple("Inflation Calc", "calc", "inflation"),
                        Triple("Cash vs EMI", "calc", "cash_vs_emi"),
                        Triple("UGC / NIRF / SWAYAM", "education", "UGC"),
                        Triple("Udyam & GST", "business", "GST")
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickLinks) { (label, kind, target) ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    if (kind == "calc") onOpenCalculator(target)
                                    else onOpenGuides(kind, target)
                                },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Popular Comparisons
            item {
                SectionHeader(
                    title = strings.popularComparisons,
                    actionLabel = strings.seeAll,
                    onAction = onExploreAllCompare
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(CatalogRepository.popular(), key = { it.id }) { tmpl ->
                        ComparisonPreviewCard(
                            template = tmpl,
                            badge = "",
                            onClick = { onOpenComparison(tmpl.id) }
                        )
                    }
                }
            }

            // Explore All 9 Categories
            item {
                SectionHeader(title = "${strings.exploreCategories} (9)")
                Spacer(Modifier.height(10.dp))
                val chunked = remember { CatalogCategories.all.chunked(3) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    chunked.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowCats.forEach { cat ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedCategorySheet = cat }
                                        .testTag("category_card_${cat.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIcon(cat.id),
                                                contentDescription = cat.titleFor(language),
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = cat.titleFor(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${cat.subtopics.size} tools",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Personal Savings Tools (Calculators)
            item {
                SectionHeader(
                    title = strings.personalSavingsTools,
                    actionLabel = strings.seeAll,
                    onAction = onExploreAllCalculators
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CalculatorCatalog.all.take(6), key = { it.id }) { calc ->
                        Surface(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenCalculator(calc.id) }
                                .testTag("quick_calc_${calc.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = calc.shortCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = strings.calculatorTitles[calc.id] ?: calc.id,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.calculatorDescs[calc.id] ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Trending Comparisons
            item {
                SectionHeader(title = strings.trendingComparisons)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CatalogRepository.trending().forEach { tmpl ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenComparison(tmpl.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.TrendingUp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tmpl.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        tmpl.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "Open comparison",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Recently Viewed from Cloud History
            item {
                SectionHeader(title = strings.recentlyViewed)
                Spacer(Modifier.height(10.dp))
                if (historyEntries.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Decisions you save will appear here synced across devices.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        historyEntries.take(3).forEach { entry ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        when (entry.entryType) {
                                            "COMPARISON" -> onOpenComparison(entry.detailKey ?: "ac_vs_cooler")
                                            "CALCULATOR" -> onOpenCalculator(entry.detailKey ?: "emi")
                                            else -> onOpenGuides(entry.categoryId.ifBlank { "all" }, "")
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = when (entry.entryType) {
                                            "CALCULATOR" -> Icons.Outlined.Calculate
                                            "AI_DECISION" -> Icons.Outlined.MenuBook
                                            else -> Icons.Outlined.CompareArrows
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            entry.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recommended Decisions
            item {
                SectionHeader(title = strings.recommendedDecisions)
                Spacer(Modifier.height(10.dp))
                val recs = remember {
                    listOf(
                        Triple("Solar 3 kW Payback", "Calculate roof size, subsidy & payback years", "solar"),
                        Triple("Rent vs Buy Flat", "Weigh flexibility & SIP equity vs EMI", "rent_vs_buy_home"),
                        Triple("Cash vs 12-Month EMI", "Check true interest cost before financing", "cash_vs_emi")
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recs.forEach { (title, desc, key) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (key == "solar") onOpenCalculator("solar")
                                    else onOpenComparison(key)
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "Open recommendation",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    // Category subtopics bottom sheet
    selectedCategorySheet?.let { cat ->
        ModalBottomSheet(
            onDismissRequest = { selectedCategorySheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            categoryIcon(cat.id),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column {
                        Text(cat.titleFor(language), style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${cat.subtopics.size} decision areas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Subtopics list (routes directly to manual Guide / Calculator / Comparison—never AI)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    cat.subtopics.forEach { topic ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedCategorySheet = null
                                    val t = topic.lowercase()
                                    when {
                                        t.contains("inflation") -> onOpenCalculator("inflation")
                                        t.contains("cash vs emi") -> onOpenCalculator("cash_vs_emi")
                                        t.contains("rent vs buy") -> onOpenCalculator("rent_vs_buy")
                                        t.contains("construction cost") -> onOpenCalculator("construction")
                                        t.contains("trip budget") -> onOpenCalculator("trip")
                                        t.contains("profit margin") || t.contains("startup cost") -> onOpenCalculator("margin")
                                        t.contains("monthly budget") || t.contains("daily expense") -> onOpenCalculator("budget")
                                        t.contains("simple & compound") -> onOpenCalculator("compound")
                                        t.contains("emi calculator") || t.contains("home loan calculator") -> onOpenCalculator("emi")
                                        t.contains("saving goal") -> onOpenCalculator("savings")
                                        t.contains("fuel cost") -> onOpenCalculator("fuel")
                                        t.contains("charging cost") -> onOpenCalculator("ev")
                                        t.contains("solar kw") -> onOpenCalculator("solar")
                                        t.contains("electricity bill") -> onOpenCalculator("electricity")
                                        t.contains("total ownership cost") -> onOpenCalculator("tco")
                                        else -> onOpenGuides(cat.id, "")
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(topic, style = MaterialTheme.typography.bodyMedium)
                                Icon(
                                    Icons.Outlined.MenuBook,
                                    contentDescription = "Open guide",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                val catTemplates = CatalogRepository.byCategory(cat.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            selectedCategorySheet = null
                            onOpenGuides(cat.id, "")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.openGuide, maxLines = 1)
                    }
                    if (catTemplates.isNotEmpty()) {
                        Button(
                            onClick = {
                                selectedCategorySheet = null
                                onOpenComparison(catTemplates.first().id)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Text(strings.compareNow, maxLines = 1)
                        }
                    } else {
                        Button(
                            onClick = {
                                selectedCategorySheet = null
                                onOpenCalculator(cat.defaultCalculatorId)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Text("Calculator", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ComparisonPreviewCard(
    template: ComparisonTemplate,
    badge: String,
    onClick: () -> Unit
) {
    val priceRange = remember(template) {
        val min = template.options.minOf { it.priceInr }
        val max = template.options.maxOf { it.priceInr }
        "${InrFormatter.formatCompact(min)} – ${InrFormatter.formatCompact(max)}"
    }
    Surface(
        modifier = Modifier
            .width(248.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("popular_cmp_${template.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = categoryIcon(template.categoryId),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                if (badge.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = template.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${template.options.size} options • $priceRange",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = template.options.joinToString(" vs ") { it.name.substringBefore(" (") },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

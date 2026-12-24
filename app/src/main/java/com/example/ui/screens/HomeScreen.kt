package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WbSunny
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogCategories
import com.example.data.CatalogRepository
import com.example.data.DecisionGuidesCatalog
import com.example.domain.CalculatorCatalog
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.model.AppLanguage
import com.example.model.DecisionCategory
import com.example.model.DecisionHistoryEntry
import com.example.model.ThemeMode
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DecidelyDarkNavy
import com.example.ui.theme.DecidelyLightPurple
import com.example.ui.theme.DecidelyMutedNavy
import com.example.ui.theme.DecidelyRoyalBlue
import com.example.ui.theme.DecidelySoftGreen
import com.example.ui.theme.DecidelySoftSky
import com.example.ui.theme.DecidelySoftSlate

private data class HomeCategoryTile(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val lightBg: Color,
    val iconTint: Color,
    val actionType: String, // "category", "compare", "more"
    val categoryId: String = ""
)

private data class PopularToolTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val lightBg: Color,
    val iconTint: Color
)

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
    onAskAi: (question: String) -> Unit = { q -> onOpenGuides("all", q) },
    onOpenHistory: () -> Unit = {},
    onOpenFinance: () -> Unit = {},
    onExploreAllCompare: () -> Unit,
    onExploreAllCalculators: () -> Unit
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    var searchQuery by remember { mutableStateOf("") }
    var aiPromptText by remember { mutableStateOf("") }
    var selectedCategorySheet by remember { mutableStateOf<DecisionCategory?>(null) }
    var showMoreCategoriesSheet by remember { mutableStateOf(false) }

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

    val categoryTiles = remember(language, strings, useDark) {
        val sky = if (useDark) Color(0xFF15243A) else DecidelySoftSky
        val purple = if (useDark) Color(0xFF1F1B38) else DecidelyLightPurple
        val green = if (useDark) Color(0xFF122820) else DecidelySoftGreen
        val slate = if (useDark) Color(0xFF192233) else DecidelySoftSlate

        val blueTint = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue
        val purpleTint = if (useDark) Color(0xFFB5A8FF) else Color(0xFF5B4BDB)
        val greenTint = if (useDark) Color(0xFF6EE7B7) else Color(0xFF1D7A4C)

        listOf(
            HomeCategoryTile(
                id = "vehicles",
                title = when (language) {
                    AppLanguage.HI -> "कार और वाहन"
                    AppLanguage.MR -> "कार आणि वाहने"
                    AppLanguage.EN -> "Cars & Vehicles"
                },
                description = when (language) {
                    AppLanguage.HI -> "EV, पेट्रोल व ईंधन तुलना"
                    AppLanguage.MR -> "EV, पेट्रोल व इंधन तुलना"
                    AppLanguage.EN -> "Compare cars, EVs & fuel"
                },
                icon = Icons.Outlined.DirectionsCar,
                lightBg = sky,
                iconTint = blueTint,
                actionType = "category",
                categoryId = "vehicles"
            ),
            HomeCategoryTile(
                id = "technology",
                title = when (language) {
                    AppLanguage.HI -> "मोबाइल और टेक"
                    AppLanguage.MR -> "मोबाईल आणि टेक"
                    AppLanguage.EN -> "Mobiles & Technology"
                },
                description = when (language) {
                    AppLanguage.HI -> "फ़ोन, लैपटॉप व स्पेक्स"
                    AppLanguage.MR -> "फोन, लॅपटॉप व स्पेक्स"
                    AppLanguage.EN -> "Phones, laptops & specs"
                },
                icon = Icons.Outlined.Smartphone,
                lightBg = purple,
                iconTint = purpleTint,
                actionType = "category",
                categoryId = "technology"
            ),
            HomeCategoryTile(
                id = "money",
                title = when (language) {
                    AppLanguage.HI -> "पैसा और वित्त"
                    AppLanguage.MR -> "पैसा आणि वित्त"
                    AppLanguage.EN -> "Money & Finance"
                },
                description = when (language) {
                    AppLanguage.HI -> "लोन, EMI और स्मार्ट बचत"
                    AppLanguage.MR -> "कर्ज, EMI आणि स्मार्ट बचत"
                    AppLanguage.EN -> "Loans, EMI & smart savings"
                },
                icon = Icons.Outlined.AccountBalanceWallet,
                lightBg = green,
                iconTint = greenTint,
                actionType = "category",
                categoryId = "money"
            ),
            HomeCategoryTile(
                id = "shopping",
                title = when (language) {
                    AppLanguage.HI -> "शॉपिंग"
                    AppLanguage.MR -> "शॉपिंग"
                    AppLanguage.EN -> "Shopping"
                },
                description = when (language) {
                    AppLanguage.HI -> "उत्पाद, ब्रांड और डील्स"
                    AppLanguage.MR -> "उत्पादने, ब्रँड व डील्स"
                    AppLanguage.EN -> "Appliances, brands & deals"
                },
                icon = Icons.Outlined.ShoppingBag,
                lightBg = slate,
                iconTint = blueTint,
                actionType = "category",
                categoryId = "products"
            ),
            HomeCategoryTile(
                id = "business",
                title = when (language) {
                    AppLanguage.HI -> "बिज़नेस"
                    AppLanguage.MR -> "व्यवसाय"
                    AppLanguage.EN -> "Business"
                },
                description = when (language) {
                    AppLanguage.HI -> "मार्जिन, लागत और स्टार्टअप"
                    AppLanguage.MR -> "मार्जिन, खर्च आणि स्टार्टअप"
                    AppLanguage.EN -> "Margins, costs & startups"
                },
                icon = Icons.Outlined.BusinessCenter,
                lightBg = green,
                iconTint = greenTint,
                actionType = "category",
                categoryId = "business"
            ),
            HomeCategoryTile(
                id = "education",
                title = when (language) {
                    AppLanguage.HI -> "शिक्षा"
                    AppLanguage.MR -> "शिक्षण"
                    AppLanguage.EN -> "Education"
                },
                description = when (language) {
                    AppLanguage.HI -> "कॉलेज, कोर्स और फ़ीस"
                    AppLanguage.MR -> "कॉलेज, कोर्स आणि फी"
                    AppLanguage.EN -> "Colleges, courses & fees"
                },
                icon = Icons.Outlined.School,
                lightBg = purple,
                iconTint = purpleTint,
                actionType = "category",
                categoryId = "education"
            ),
            HomeCategoryTile(
                id = "daily_decisions",
                title = when (language) {
                    AppLanguage.HI -> "दैनिक निर्णय"
                    AppLanguage.MR -> "दैनंदिन निर्णय"
                    AppLanguage.EN -> "Daily Decisions"
                },
                description = when (language) {
                    AppLanguage.HI -> "तेज़ तुलना और स्मार्ट पसंद"
                    AppLanguage.MR -> "झटपट तुलना आणि निवड"
                    AppLanguage.EN -> "Compare options side by side"
                },
                icon = Icons.Outlined.Lightbulb,
                lightBg = sky,
                iconTint = blueTint,
                actionType = "compare"
            ),
            HomeCategoryTile(
                id = "more",
                title = strings.moreCategoriesTitle,
                description = when (language) {
                    AppLanguage.HI -> "सोलर, घर और यात्रा"
                    AppLanguage.MR -> "सोलर, घर आणि प्रवास"
                    AppLanguage.EN -> "Solar, home & travel"
                },
                icon = Icons.Outlined.GridView,
                lightBg = slate,
                iconTint = purpleTint,
                actionType = "more"
            )
        )
    }

    val popularTools = remember(strings, useDark) {
        val sky = if (useDark) Color(0xFF15243A) else DecidelySoftSky
        val purple = if (useDark) Color(0xFF1F1B38) else DecidelyLightPurple
        val green = if (useDark) Color(0xFF122820) else DecidelySoftGreen
        val blueTint = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue
        val purpleTint = if (useDark) Color(0xFFB5A8FF) else Color(0xFF5B4BDB)
        val greenTint = if (useDark) Color(0xFF6EE7B7) else Color(0xFF1D7A4C)

        listOf(
            PopularToolTile("simple", strings.calculatorTitles["simple"] ?: "Simple Interest", "Quick interest", Icons.Outlined.Percent, green, greenTint),
            PopularToolTile("emi", strings.calculatorTitles["emi"] ?: "Loan EMI", "Monthly payment", Icons.Outlined.AccountBalance, sky, blueTint),
            PopularToolTile("budget", strings.calculatorTitles["budget"] ?: "Budget Calculator", "50/30/20 planner", Icons.Outlined.AccountBalanceWallet, purple, purpleTint),
            PopularToolTile("compound", strings.calculatorTitles["compound"] ?: "Compound Interest", "Growth projection", Icons.Outlined.TrendingUp, sky, blueTint),
            PopularToolTile("savings", strings.calculatorTitles["savings"] ?: "Savings Goal", "Monthly target", Icons.Outlined.Savings, green, greenTint),
            PopularToolTile("solar_payback", strings.calculatorTitles["solar_payback"] ?: "Solar Payback", "ROI & subsidy", Icons.Outlined.WbSunny, purple, purpleTint),
            PopularToolTile("fuel", strings.calculatorTitles["fuel"] ?: "Fuel Cost", "Daily petrol cost", Icons.Outlined.LocalGasStation, sky, blueTint),
            PopularToolTile("trip", strings.calculatorTitles["trip"] ?: "Trip Budget", "Travel planner", Icons.Outlined.Flight, green, greenTint)
        )
    }

    val headingColor = if (useDark) MaterialTheme.colorScheme.onBackground else DecidelyDarkNavy
    val subtitleColor = if (useDark) MaterialTheme.colorScheme.onSurfaceVariant else DecidelyMutedNavy
    val cardSurface = MaterialTheme.colorScheme.surface
    val cardBorder = if (useDark) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE7EEF7)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTablet = maxWidth >= 680.dp
        val categoryColumns = if (isTablet) 4 else 2

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(
                horizontal = if (isTablet) 24.dp else 16.dp,
                vertical = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. Welcome Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 2.dp, end = 2.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.welcomeTitle,
                        style = if (isTablet) {
                            MaterialTheme.typography.displayMedium
                        } else {
                            MaterialTheme.typography.headlineLarge
                        },
                        fontWeight = FontWeight.Bold,
                        color = headingColor,
                        lineHeight = if (isTablet) 36.sp else 31.sp
                    )
                    Text(
                        text = strings.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = subtitleColor
                    )
                }
            }

            // 2. Large Clean Search Bar
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (useDark) 0.dp else 10.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = DecidelyRoyalBlue.copy(alpha = 0.08f),
                            spotColor = DecidelyRoyalBlue.copy(alpha = 0.10f)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    color = cardSurface,
                    border = BorderStroke(1.dp, cardBorder)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input"),
                        placeholder = {
                            Text(
                                text = strings.homeSearchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = subtitleColor.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = subtitleColor
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                keyboardController?.hide()
                                if (searchQuery.isNotBlank()) {
                                    onOpenGuides("all", searchQuery.trim())
                                }
                            }
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Inline Search Results (smooth reveal when typing)
            item {
                AnimatedVisibility(
                    visible = searchQuery.isNotBlank(),
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (useDark) 0.dp else 8.dp,
                                shape = RoundedCornerShape(20.dp),
                                ambientColor = DecidelyRoyalBlue.copy(alpha = 0.06f),
                                spotColor = DecidelyRoyalBlue.copy(alpha = 0.08f)
                            ),
                        shape = RoundedCornerShape(20.dp),
                        color = cardSurface,
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Direct Ask AI shortcut
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (useDark) {
                                                listOf(Color(0xFF15243A), Color(0xFF211C3D))
                                            } else {
                                                listOf(DecidelySoftSky, DecidelyLightPurple)
                                            }
                                        )
                                    )
                                    .clickable {
                                        val q = searchQuery.trim()
                                        if (q.isNotEmpty()) {
                                            keyboardController?.hide()
                                            onAskAi(q)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Ask AI: \"$searchQuery\"",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = headingColor,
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

                            matchingCategories.take(3).forEach { cat ->
                                SearchResultRow(
                                    icon = categoryIcon(cat.id),
                                    title = cat.titleFor(language),
                                    subtitle = cat.subtopics.take(2).joinToString(" • "),
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = { selectedCategorySheet = cat }
                                )
                            }
                            matchingCalcs.take(3).forEach { calc ->
                                SearchResultRow(
                                    icon = Icons.Outlined.Calculate,
                                    title = strings.calculatorTitles[calc.id] ?: calc.id,
                                    subtitle = strings.calculatorDescs[calc.id].orEmpty(),
                                    tint = if (useDark) Color(0xFF6EE7B7) else Color(0xFF1D7A4C),
                                    onClick = { onOpenCalculator(calc.id) }
                                )
                            }
                            matchingTemplates.take(3).forEach { tmpl ->
                                SearchResultRow(
                                    icon = Icons.Outlined.CompareArrows,
                                    title = tmpl.title,
                                    subtitle = tmpl.subtitle,
                                    tint = if (useDark) Color(0xFFB5A8FF) else Color(0xFF5B4BDB),
                                    onClick = { onOpenComparison(tmpl.id) }
                                )
                            }
                            matchingGuides.take(2).forEach { guide ->
                                SearchResultRow(
                                    icon = Icons.Outlined.MenuBook,
                                    title = guide.title,
                                    subtitle = guide.summary,
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = { onOpenGuides(guide.categoryId, guide.title) }
                                )
                            }
                            if (matchingCategories.isEmpty() && matchingCalcs.isEmpty() &&
                                matchingTemplates.isEmpty() && matchingGuides.isEmpty()
                            ) {
                                Text(
                                    text = "No exact match — tap Ask AI above or browse all guides.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = subtitleColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2b. Finance Department Quick Entry Card (isolated pastel lavender accent)
            item {
                val finBg = if (useDark) Color(0xFF1F1B38) else Color(0xFFF3EEFD)
                val finBorder = if (useDark) Color(0xFF393066) else Color(0xFFE0D6F7)
                val finAccent = if (useDark) Color(0xFFC4B5FD) else Color(0xFF6B53BF)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (useDark) 0.dp else 6.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = finAccent.copy(alpha = 0.12f),
                            spotColor = finAccent.copy(alpha = 0.14f)
                        )
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenFinance)
                        .testTag("home_open_finance_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = finBg,
                    border = BorderStroke(1.dp, finBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (useDark) Color(0xFF2D2552) else Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalance,
                                contentDescription = "Finance Department",
                                tint = finAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = when (language) {
                                    AppLanguage.HI -> "वित्त विभाग (Finance)"
                                    AppLanguage.MR -> "वित्त विभाग (Finance)"
                                    AppLanguage.EN -> "Finance Department"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.HI -> "लाइव मार्केट, समाचार, निवेश तुलना और 60+ टूल"
                                    AppLanguage.MR -> "लाइव्ह मार्केट, बातम्या, गुंतवणूक तुलना व 60+ टूल्स"
                                    AppLanguage.EN -> "Live markets, news, compare FD/SIP/PPF & 60+ tools"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = subtitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Open Finance Department",
                            tint = finAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 3. Explore Categories (2-column grid on phones, 4-column on tablets)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeSectionHeader(
                        title = strings.exploreCategories,
                        headingColor = headingColor,
                        actionLabel = strings.seeAll,
                        onAction = { showMoreCategoriesSheet = true }
                    )

                    val rows = remember(categoryTiles, categoryColumns) {
                        categoryTiles.chunked(categoryColumns)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { tile ->
                                    CategoryGridCard(
                                        tile = tile,
                                        useDark = useDark,
                                        headingColor = headingColor,
                                        subtitleColor = subtitleColor,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            when (tile.actionType) {
                                                "category" -> {
                                                    selectedCategorySheet = CatalogCategories.byId(tile.categoryId)
                                                }
                                                "compare" -> onExploreAllCompare()
                                                "more" -> showMoreCategoriesSheet = true
                                            }
                                        }
                                    )
                                }
                                // Fill trailing slots evenly on tablet widths
                                repeat(categoryColumns - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 4. Popular Tools
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeSectionHeader(
                        title = strings.popularTools,
                        headingColor = headingColor,
                        actionLabel = strings.seeAll,
                        onAction = onExploreAllCalculators
                    )
                    if (isTablet) {
                        val toolRows = remember(popularTools) { popularTools.chunked(4) }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            toolRows.forEach { rowTools ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowTools.forEach { tool ->
                                        PopularToolCard(
                                            tool = tool,
                                            useDark = useDark,
                                            headingColor = headingColor,
                                            subtitleColor = subtitleColor,
                                            cardSurface = cardSurface,
                                            cardBorder = cardBorder,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onOpenCalculator(tool.id) }
                                        )
                                    }
                                    repeat(4 - rowTools.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(popularTools, key = { it.id }) { tool ->
                                PopularToolCard(
                                    tool = tool,
                                    useDark = useDark,
                                    headingColor = headingColor,
                                    subtitleColor = subtitleColor,
                                    cardSurface = cardSurface,
                                    cardBorder = cardBorder,
                                    modifier = Modifier.width(154.dp),
                                    onClick = { onOpenCalculator(tool.id) }
                                )
                            }
                        }
                    }
                }
            }

            // 5. AI Assistant Card (Very light blue & purple gradient)
            item {
                val aiGradient = if (useDark) {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF132238), Color(0xFF1E1A3A))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(DecidelySoftSky, DecidelyLightPurple)
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (useDark) 0.dp else 10.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = DecidelyRoyalBlue.copy(alpha = 0.08f),
                            spotColor = Color(0xFF5B4BDB).copy(alpha = 0.08f)
                        )
                        .testTag("home_ask_ai_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        if (useDark) Color(0xFF283A5C) else Color(0xFFDCE7F9)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(aiGradient)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (useDark) Color(0xFF1D3557) else Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = strings.askAiHeading,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.askAiHeading,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                                Text(
                                    text = strings.askAiDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = subtitleColor
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = aiPromptText,
                                onValueChange = { aiPromptText = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_ask_ai_input"),
                                placeholder = {
                                    Text(
                                        text = strings.askAiPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = subtitleColor.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        val q = aiPromptText.trim()
                                        if (q.isNotEmpty()) {
                                            keyboardController?.hide()
                                            aiPromptText = ""
                                            onAskAi(q)
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (useDark) Color(0xFF0E1726) else Color.White,
                                    unfocusedContainerColor = if (useDark) Color(0xFF0E1726) else Color.White,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = if (useDark) Color(0xFF283A5C) else Color(0xFFDDE6F5)
                                )
                            )
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val q = aiPromptText.trim()
                                        keyboardController?.hide()
                                        if (q.isNotEmpty()) {
                                            aiPromptText = ""
                                            onAskAi(q)
                                        } else {
                                            onAskAi("")
                                        }
                                    }
                                    .testTag("home_ask_ai_send"),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Ask AI",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Minimal Recent Activity strip (only shown when user has real history)
            if (historyEntries.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = strings.recentlyViewed,
                            headingColor = headingColor,
                            actionLabel = strings.seeAll,
                            onAction = onOpenHistory
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            historyEntries.take(2).forEach { entry ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            when (entry.entryType) {
                                                "COMPARISON" -> onOpenComparison(entry.detailKey ?: "ac_vs_cooler")
                                                "CALCULATOR" -> onOpenCalculator(entry.detailKey ?: "emi")
                                                else -> onOpenGuides(entry.categoryId.ifBlank { "all" }, "")
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = cardSurface,
                                    border = BorderStroke(1.dp, cardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(if (useDark) Color(0xFF15243A) else DecidelySoftSky),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (entry.entryType) {
                                                    "CALCULATOR" -> Icons.Outlined.Calculate
                                                    "AI_DECISION" -> Icons.Outlined.AutoAwesome
                                                    else -> Icons.Outlined.History
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = headingColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = entry.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = subtitleColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            Icons.AutoMirrored.Outlined.ArrowForward,
                                            contentDescription = "Open item",
                                            tint = subtitleColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }

    // All 9 Categories Sheet ("More Categories")
    if (showMoreCategoriesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreCategoriesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = cardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${strings.exploreCategories} (${CatalogCategories.all.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = headingColor
                )
                CatalogCategories.all.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { cat ->
                            val bg = when (cat.id) {
                                "money", "business" -> if (useDark) Color(0xFF122820) else DecidelySoftGreen
                                "technology", "education" -> if (useDark) Color(0xFF1F1B38) else DecidelyLightPurple
                                else -> if (useDark) Color(0xFF15243A) else DecidelySoftSky
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        showMoreCategoriesSheet = false
                                        selectedCategorySheet = cat
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = bg
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (useDark) Color(0xFF0E1726) else Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            categoryIcon(cat.id),
                                            contentDescription = cat.titleFor(language),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.titleFor(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = headingColor,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${cat.subtopics.size} topics",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = subtitleColor
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            showMoreCategoriesSheet = false
                            onExploreAllCompare()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(strings.compareNow, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            showMoreCategoriesSheet = false
                            onExploreAllCalculators()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (useDark) Color(0xFF15243A) else DecidelySoftSky,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(strings.popularTools, maxLines = 1)
                    }
                }
            }
        }
    }

    // Category subtopics bottom sheet (preserves all existing direct calculator & guide routing)
    selectedCategorySheet?.let { cat ->
        ModalBottomSheet(
            onDismissRequest = { selectedCategorySheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = cardSurface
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (useDark) Color(0xFF15243A) else DecidelySoftSky),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            categoryIcon(cat.id),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            cat.titleFor(language),
                            style = MaterialTheme.typography.headlineSmall,
                            color = headingColor
                        )
                        Text(
                            "${cat.subtopics.size} decision areas",
                            style = MaterialTheme.typography.bodySmall,
                            color = subtitleColor
                        )
                    }
                }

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
                            color = if (useDark) Color(0xFF152033) else DecidelySoftSlate
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(topic, style = MaterialTheme.typography.bodyMedium, color = headingColor)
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
                        .padding(top = 4.dp, bottom = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            selectedCategorySheet = null
                            onOpenGuides(cat.id, "")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (useDark) Color(0xFF15243A) else DecidelySoftSky,
                                contentColor = MaterialTheme.colorScheme.primary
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (useDark) Color(0xFF15243A) else DecidelySoftSky,
                                contentColor = MaterialTheme.colorScheme.primary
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
private fun HomeSectionHeader(
    title: String,
    headingColor: Color,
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
            fontWeight = FontWeight.Bold,
            color = headingColor
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    tile: HomeCategoryTile,
    useDark: Boolean,
    headingColor: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 128.dp)
            .shadow(
                elevation = if (useDark) 0.dp else 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = tile.iconTint.copy(alpha = 0.08f),
                spotColor = tile.iconTint.copy(alpha = 0.09f)
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${tile.id}"),
        shape = RoundedCornerShape(20.dp),
        color = tile.lightBg,
        border = BorderStroke(
            1.dp,
            if (useDark) Color(0xFF23324A) else Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (useDark) Color(0xFF0E1726) else Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.title,
                    tint = tile.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = headingColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PopularToolCard(
    tool: PopularToolTile,
    useDark: Boolean,
    headingColor: Color,
    subtitleColor: Color,
    cardSurface: Color,
    cardBorder: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = if (useDark) 0.dp else 5.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = DecidelyRoyalBlue.copy(alpha = 0.06f),
                spotColor = DecidelyRoyalBlue.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("quick_calc_${tool.id}"),
        shape = RoundedCornerShape(18.dp),
        color = cardSurface,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tool.lightBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = tool.title,
                    tint = tool.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = headingColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tool.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

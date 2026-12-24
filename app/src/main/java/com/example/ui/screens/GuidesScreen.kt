package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogCategories
import com.example.data.CatalogRepository
import com.example.data.category.BudgetOptionItem
import com.example.data.category.CategoryBudgetCatalog
import com.example.data.category.CategoryPagesCatalog
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.ui.components.AiExpertHookBanner
import com.example.ui.components.BudgetFilterResultsSection
import com.example.ui.components.BudgetOptionDetailSheet
import com.example.ui.components.CategoryAiChatCard
import com.example.ui.components.CollapsibleSectionCard
import com.example.ui.components.ComparisonTableView
import com.example.ui.components.EducationSectionBody
import com.example.ui.components.ImportantToKnowBody
import com.example.ui.components.InlineCategoryCalculators
import com.example.ui.components.OptionTypeCardView
import com.example.ui.components.PriceRangePickerDialog
import com.example.ui.components.ProsConsCardView
import com.example.ui.components.RecommendedWebsiteCard
import com.example.ui.components.categoryIcon
import com.example.util.InrFormatter
import com.example.util.PortalSearchUrlBuilder
import com.example.viewmodel.CategoryChatState
import com.example.viewmodel.ChatLanguageMode
import kotlinx.coroutines.launch

@Composable
fun GuidesScreen(
    selectedCategoryId: String,
    initialSearchQuery: String,
    aiStates: Map<String, CategoryChatState>,
    onSelectCategory: (String) -> Unit,
    onSearchQueryConsumed: () -> Unit,
    onOpenCalculator: (String) -> Unit,
    onOpenComparison: (String) -> Unit,
    onAiLanguageModeChange: (categoryId: String, mode: ChatLanguageMode) -> Unit,
    onAiSendMessage: (categoryId: String, message: String, budgetMinInr: Long?, budgetMaxInr: Long?) -> Unit,
    onAiClearChat: (categoryId: String) -> Unit,
    pendingAiPrompt: String = "",
    onAiPromptConsumed: () -> Unit = {}
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var websiteTopicQuery by remember(selectedCategoryId) { mutableStateOf("") }
    // Ensure a concrete category is always active so the user sees the full 9-section order
    val activeCategoryId = remember(selectedCategoryId) {
        if (selectedCategoryId == "all" || CatalogCategories.all.none { it.id == selectedCategoryId }) "products"
        else selectedCategoryId
    }
    val page = remember(activeCategoryId) { CategoryPagesCatalog.byId(activeCategoryId) }
    val activeCategory = remember(activeCategoryId) { CatalogCategories.byId(activeCategoryId) }
    val chatState = aiStates[activeCategoryId] ?: CategoryChatState()

    val budgetConfig = remember(activeCategoryId) { CategoryBudgetCatalog.configFor(activeCategoryId) }
    val selectedBudgets = remember { mutableStateMapOf<String, Pair<Long, Long>>() }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var selectedOptionForDetail by remember { mutableStateOf<BudgetOptionItem?>(null) }

    // Prompt user for INR price range FIRST whenever they enter a category without a set budget yet
    // (Skip when arriving straight from Home "Ask AI" so the user gets their answer immediately)
    LaunchedEffect(activeCategoryId, pendingAiPrompt) {
        if (pendingAiPrompt.isNotBlank()) {
            showBudgetDialog = false
        } else if (!selectedBudgets.containsKey(activeCategoryId)) {
            showBudgetDialog = true
        }
    }
    val activeBudget = selectedBudgets[activeCategoryId]
        ?: (budgetConfig.defaultMinInr to budgetConfig.defaultMaxInr)
    val budgetMatch = remember(activeCategoryId, activeBudget) {
        CategoryBudgetCatalog.matchingOptions(activeCategoryId, activeBudget.first, activeBudget.second)
    }

    // Collapsible states: Pros/Cons (2) and Important Things to Know (3) start CLOSED until tapped
    val expanded = remember(activeCategoryId) {
        mutableStateMapOf(
            1 to true,
            2 to false,
            3 to false,
            4 to true
        )
    }

    val isAiVisibleOnScreen by remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.any { it.index >= 11 }
        }
    }

    LaunchedEffect(initialSearchQuery) {
        if (initialSearchQuery.isNotBlank()) {
            searchQuery = initialSearchQuery
            websiteTopicQuery = initialSearchQuery
            // Auto-switch to the matching category if user searched a specific term from Home
            val match = CategoryPagesCatalog.searchMatchingCategoryIds(initialSearchQuery).firstOrNull()
            if (match != null && selectedCategoryId == "all") {
                onSelectCategory(match.categoryId)
            }
            onSearchQueryConsumed()
        }
    }

    LaunchedEffect(pendingAiPrompt, activeCategoryId) {
        if (pendingAiPrompt.isNotBlank()) {
            showBudgetDialog = false
            val promptToSend = pendingAiPrompt
            val targetCat = if (promptToSend == "__OPEN_AI__") activeCategoryId else {
                CategoryPagesCatalog.searchMatchingCategoryIds(promptToSend).firstOrNull()?.categoryId
                    ?: activeCategoryId
            }
            if (targetCat != activeCategoryId) {
                onSelectCategory(targetCat)
            } else {
                onAiPromptConsumed()
                if (promptToSend != "__OPEN_AI__") {
                    val chosen = selectedBudgets[targetCat] ?: activeBudget
                    onAiSendMessage(targetCat, promptToSend, chosen.first, chosen.second)
                }
                listState.animateScrollToItem(11)
            }
        }
    }

    val matchingCategories = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else CategoryPagesCatalog.searchMatchingCategoryIds(searchQuery)
    }

    val openOfficialUrl: (String) -> Unit = { url ->
        try {
            val safe = if (url.startsWith("https://") || url.startsWith("http://")) url else "https://$url"
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open website on this device", Toast.LENGTH_SHORT).show()
        }
    }

    val jumpToAi: (String?) -> Unit = { prefillQuestion ->
        if (!prefillQuestion.isNullOrBlank()) {
            val chosen = selectedBudgets[activeCategoryId] ?: activeBudget
            onAiSendMessage(activeCategoryId, prefillQuestion, chosen.first, chosen.second)
        }
        scope.launch {
            listState.animateScrollToItem(11)
        }
    }

    val scrollToSection: (Int) -> Unit = { sectionNum ->
        if (sectionNum in 1..4) expanded[sectionNum] = true
        val targetIndex = when (sectionNum) {
            6 -> 11 // AI Chat card sits after AiExpertHookBanner (10)
            else -> 5 + (sectionNum - 1) // header(0), search(1), cats(2), banner+jump(3), budgetResults(4) -> S1=5..S5=9
        }
        scope.launch {
            listState.animateScrollToItem(targetIndex.coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Item 0: Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = activeCategory.titleFor(language),
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = page.heroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Item 1: Search bar across all 9 categories
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guides_search_input"),
                        placeholder = {
                            Text(
                                text = "Search AC, EV, solar, EMI, UGC, GST, portals...",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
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
                    if (matchingCategories.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(matchingCategories, key = { it.categoryId }) { m ->
                                val title = CatalogCategories.byId(m.categoryId).titleFor(language)
                                SuggestionChip(
                                    onClick = {
                                        onSelectCategory(m.categoryId)
                                        searchQuery = ""
                                    },
                                    label = { Text("Jump to $title") }
                                )
                            }
                        }
                    }
                }
            }

            // Item 2: Category Selector Strip (All 9 Categories)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CatalogCategories.all, key = { it.id }) { cat ->
                        FilterChip(
                            selected = activeCategoryId == cat.id,
                            onClick = { onSelectCategory(cat.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = categoryIcon(cat.id),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(cat.titleFor(language), maxLines = 1) },
                            modifier = Modifier.testTag("guide_cat_${cat.id}")
                        )
                    }
                }
            }

            // Item 3: Trust Banner + Quick Jump Section Bar (1 -> 9)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${page.dataLabel} • Updated ${page.lastUpdated}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = "Sources: ${page.sourceReferences.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val jumpLabels = listOf(
                        1 to "1. Compare",
                        2 to "2. Pros/Cons",
                        3 to "3. Know",
                        4 to "4. Tools",
                        5 to "5. Websites",
                        6 to "6. AI Chat"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(jumpLabels) { (num, label) ->
                            SuggestionChip(
                                onClick = { scrollToSection(num) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            // Item 4: Budget-Filtered Matching Options (shown first based on user's INR Price Range!)
            item(key = "budget_results_$activeCategoryId") {
                BudgetFilterResultsSection(
                    budgetMinInr = activeBudget.first,
                    budgetMaxInr = activeBudget.second,
                    matchResult = budgetMatch,
                    onChangeBudget = { showBudgetDialog = true },
                    onOptionClick = { opt ->
                        selectedOptionForDetail = opt
                        websiteTopicQuery = opt.name
                    },
                    onJumpToCalculators = { scrollToSection(4) },
                    onJumpToWebsites = { scrollToSection(5) },
                    onJumpToAiWithQuestion = jumpToAi
                )
            }

            // ================= SECTION 1: DIFFERENCE AND COMPARISON =================
            item(key = "s1_cmp_$activeCategoryId") {
                CollapsibleSectionCard(
                    number = 1,
                    title = "Differences & Comparisons",
                    subtitle = "Side-by-side comparison tables explained in plain language",
                    icon = Icons.Outlined.CompareArrows,
                    expanded = expanded[1] == true,
                    onToggle = { expanded[1] = !(expanded[1] == true) },
                    accentHighlight = true
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        page.comparisons.forEach { ComparisonTableView(it) }
                        if (page.linkedComparisonIds.isNotEmpty()) {
                            Button(
                                onClick = { onOpenComparison(page.linkedComparisonIds.first()) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open Weighted Comparison Engine", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // ================= SECTION 2: ADVANTAGES AND DISADVANTAGES =================
            item(key = "s2_pros_$activeCategoryId") {
                CollapsibleSectionCard(
                    number = 2,
                    title = "Advantages & Disadvantages",
                    subtitle = "Balanced pros, cons, who benefits & who should avoid each option",
                    icon = Icons.Outlined.Balance,
                    expanded = expanded[2] == true,
                    onToggle = { expanded[2] = !(expanded[2] == true) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        page.prosCons.forEach { ProsConsCardView(it) }
                    }
                }
            }

            // ================= SECTION 3: IMPORTANT THINGS TO KNOW =================
            item(key = "s3_know_$activeCategoryId") {
                CollapsibleSectionCard(
                    number = 3,
                    title = "Important Things to Know",
                    subtitle = "Hidden costs, maintenance, warranty, safety, docs & pre-decision checks",
                    icon = Icons.Outlined.Info,
                    expanded = expanded[3] == true,
                    onToggle = { expanded[3] = !(expanded[3] == true) }
                ) {
                    ImportantToKnowBody(page.importantToKnow)
                }
            }

            // ================= SECTION 4: CALCULATORS AND INTERACTIVE TOOLS =================
            item(key = "s4_calc_$activeCategoryId") {
                CollapsibleSectionCard(
                    number = 4,
                    title = "Calculators & Interactive Tools",
                    subtitle = "${page.calculatorIds.size} real-formula tools with instant results & explanations",
                    icon = Icons.Outlined.Calculate,
                    expanded = expanded[4] == true,
                    onToggle = { expanded[4] = !(expanded[4] == true) }
                ) {
                    InlineCategoryCalculators(
                        calculatorIds = page.calculatorIds,
                        onOpenFullTool = onOpenCalculator
                    )
                }
            }

            // ================= SECTION 5: RECOMMENDED WEBSITES (LINK-ONLY, RIGHT BELOW CALCULATORS) =================
            item(key = "s5_sites_$activeCategoryId") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val effectiveUserTopic = websiteTopicQuery.ifBlank { searchQuery }
                        val autoQuery = PortalSearchUrlBuilder.defaultQueryForCategory(
                            categoryId = activeCategoryId,
                            budgetMinInr = activeBudget.first,
                            budgetMaxInr = activeBudget.second,
                            userSearchQuery = effectiveUserTopic
                        )
                        val quickTopics = remember(activeCategoryId) {
                            PortalSearchUrlBuilder.quickTopicsForCategory(activeCategoryId)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "5",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Recommended Websites",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Auto-searches \"$autoQuery\" directly on each site",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        OutlinedTextField(
                            value = websiteTopicQuery,
                            onValueChange = { websiteTopicQuery = it },
                            placeholder = {
                                Text(
                                    text = "Exact topic to search (e.g. $autoQuery)",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search topic",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = if (websiteTopicQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { websiteTopicQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Clear topic",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("websites_topic_search_input")
                        )
                        if (quickTopics.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(quickTopics) { topic ->
                                    FilterChip(
                                        selected = effectiveUserTopic.equals(topic, ignoreCase = true),
                                        onClick = { websiteTopicQuery = topic },
                                        label = { Text(topic, maxLines = 1) },
                                        modifier = Modifier.testTag("website_topic_chip_${topic.lowercase().replace(' ', '_')}")
                                    )
                                }
                            }
                        }
                        page.topWebsites.forEachIndexed { idx, site ->
                            RecommendedWebsiteCard(
                                rank = idx + 1,
                                site = site,
                                onVisit = {
                                    val target = PortalSearchUrlBuilder.buildAutoSearchUrl(
                                        baseUrl = site.url,
                                        query = autoQuery,
                                        budgetMinInr = activeBudget.first,
                                        budgetMaxInr = activeBudget.second
                                    )
                                    openOfficialUrl(target)
                                }
                            )
                        }
                        Text(
                            text = page.websiteDisclaimer,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Item 10: High-Converting AI Expert Hook Banner (pushes users straight to AI chat below!)
            item(key = "ai_hook_$activeCategoryId") {
                AiExpertHookBanner(
                    categoryTitle = activeCategory.titleFor(language),
                    budgetMinInr = activeBudget.first,
                    budgetMaxInr = activeBudget.second,
                    onJumpToAi = jumpToAi
                )
            }

            // ================= SECTION 6: CATEGORY-SPECIFIC AI CHAT ASSISTANT (ABSOLUTE BOTTOM) =================
            item(key = "s6_ai_$activeCategoryId") {
                CategoryAiChatCard(
                    page = page,
                    chatState = chatState,
                    onSelectLanguageMode = { mode -> onAiLanguageModeChange(activeCategoryId, mode) },
                    onSendMessage = { msg ->
                        val chosen = selectedBudgets[activeCategoryId] ?: activeBudget
                        onAiSendMessage(activeCategoryId, msg, chosen.first, chosen.second)
                    },
                    onClearChat = { onAiClearChat(activeCategoryId) }
                )
            }

            item {
                Spacer(Modifier.height(76.dp))
            }
        }

        // Balanced floating 3-pill quick bar (Calculators | Websites | Ask AI) until bottom AI chat is visible
        if (!isAiVisibleOnScreen) {
            val toolsLabel = when (language) {
                com.example.model.AppLanguage.MR -> "कॅल्क्युलेटर"
                com.example.model.AppLanguage.HI -> "कैलकुलेटर"
                com.example.model.AppLanguage.EN -> "Tools"
            }
            val sitesLabel = when (language) {
                com.example.model.AppLanguage.MR -> "वेबसाईट्स"
                com.example.model.AppLanguage.HI -> "वेबसाइट्स"
                com.example.model.AppLanguage.EN -> "Links"
            }
            val fabLabel = when (language) {
                com.example.model.AppLanguage.MR -> "AI चॅट"
                com.example.model.AppLanguage.HI -> "AI चैट"
                com.example.model.AppLanguage.EN -> "Ask AI"
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("floating_quick_bar"),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { scrollToSection(4) },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.testTag("floating_jump_calculators")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(toolsLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = { scrollToSection(5) },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.testTag("floating_jump_websites")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Text(sitesLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = { jumpToAi(null) },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("floating_ask_ai_fab")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onPrimary)
                            Text(fabLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    selectedOptionForDetail?.let { opt ->
        BudgetOptionDetailSheet(
            option = opt,
            onDismiss = { selectedOptionForDetail = null },
            onJumpToCalculators = { scrollToSection(4) },
            onJumpToWebsites = { scrollToSection(5) },
            onAskAi = { question -> jumpToAi(question) }
        )
    }

    if (showBudgetDialog) {
        PriceRangePickerDialog(
            categoryTitle = activeCategory.titleFor(language),
            config = budgetConfig,
            initialMinInr = activeBudget.first,
            initialMaxInr = activeBudget.second,
            onDismiss = {
                // Save default so dismissing doesn't trap the user in a loop when switching tabs
                if (!selectedBudgets.containsKey(activeCategoryId)) {
                    selectedBudgets[activeCategoryId] = budgetConfig.defaultMinInr to budgetConfig.defaultMaxInr
                }
                showBudgetDialog = false
            },
            onApply = { minInr, maxInr ->
                selectedBudgets[activeCategoryId] = minInr to maxInr
                showBudgetDialog = false
            }
        )
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogCategories
import com.example.data.CatalogRepository
import com.example.domain.ChartBarPoint
import com.example.domain.ComparisonScoringEngine
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.model.ComparisonOption
import com.example.model.DataSourceMeta
import com.example.model.DataSourceType
import com.example.model.FavoriteOption
import com.example.model.PriorityFocus
import com.example.data.category.CategoryBudgetCatalog
import com.example.model.PriorityWeights
import com.example.ui.components.DataTrustBadge
import com.example.ui.components.DualBarChart
import com.example.ui.components.PriceRangePickerDialog
import com.example.ui.components.ScoreProgressBar
import com.example.util.InrFormatter
import java.util.UUID

@Composable
fun CompareScreen(
    selectedTemplateId: String,
    defaultPriority: PriorityFocus,
    favorites: List<FavoriteOption>,
    onSelectTemplate: (String) -> Unit,
    onSaveComparison: (templateId: String, title: String, categoryId: String, winnerName: String, winnerScore: Double, optionNames: List<String>, weightsSummary: String) -> Unit,
    onToggleFavorite: (option: ComparisonOption, categoryId: String, existingFavId: String?) -> Unit,
    onOpenGuide: (categoryId: String) -> Unit
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current

    var activeCategoryFilter by remember { mutableStateOf("all") }
    val template = remember(selectedTemplateId) { CatalogRepository.byId(selectedTemplateId) }
    var options by remember(selectedTemplateId) { mutableStateOf(template.options) }
    var weights by remember(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority)) }
    var showWeightsPanel by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var activeBudgetRange by remember(selectedTemplateId) { mutableStateOf<Pair<Long, Long>?>(null) }

    LaunchedEffect(selectedTemplateId) {
        options = CatalogRepository.byId(selectedTemplateId).options
    }

    val filteredTemplates = remember(activeCategoryFilter) {
        if (activeCategoryFilter == "all") CatalogRepository.templates
        else CatalogRepository.byCategory(activeCategoryFilter)
    }

    val displayedOptions = remember(options, activeBudgetRange) {
        val range = activeBudgetRange ?: return@remember options
        val inRange = options.filter { it.priceInr in range.first.toDouble()..range.second.toDouble() }
        inRange.ifEmpty { options }
    }
    val scoredOptions = remember(displayedOptions, weights, template.horizonYears) {
        ComparisonScoringEngine.scoreOptions(displayedOptions, weights, template.horizonYears)
    }
    val winner = scoredOptions.firstOrNull()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.navCompare,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Weighted scoring & 5-year ownership cost",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("compare_add_option_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addCustomOption, maxLines = 1)
                    }
                }
            }

            // Category filter chips + INR Budget Range chip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = activeBudgetRange != null,
                            onClick = { showBudgetDialog = true },
                            label = {
                                Text(
                                    activeBudgetRange?.let { (lo, hi) ->
                                        "₹${InrFormatter.formatCompact(lo.toDouble()).removePrefix("₹")}–${InrFormatter.formatCompact(hi.toDouble())}"
                                    } ?: "Budget (₹)"
                                )
                            },
                            modifier = Modifier.testTag("compare_budget_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeCategoryFilter == "all",
                            onClick = { activeCategoryFilter = "all" },
                            label = { Text("All (9)") }
                        )
                    }
                    items(CatalogCategories.all, key = { it.id }) { cat ->
                        FilterChip(
                            selected = activeCategoryFilter == cat.id,
                            onClick = {
                                activeCategoryFilter = cat.id
                                CatalogRepository.byCategory(cat.id).firstOrNull()?.let {
                                    onSelectTemplate(it.id)
                                }
                            },
                            label = { Text(cat.titleFor(language)) }
                        )
                    }
                }
            }

            // Template selector pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredTemplates, key = { it.id }) { tmpl ->
                        val isSelected = tmpl.id == template.id
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTemplate(tmpl.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = tmpl.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Winner Summary Banner
            if (winner != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BEST MATCH FOR YOUR WEIGHTS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = winner.option.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Upfront ${InrFormatter.format(winner.option.priceInr)} • 5-yr TCO ${InrFormatter.format(winner.fiveYearTcoInr)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${winner.totalScore.toInt()}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = "/100",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Scores normalize lower price, lower running cost, and lower maintenance higher so expensive options never win automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val dealsLabel = when (language) {
                                com.example.model.AppLanguage.MR -> "सर्वोत्तम डील्स शोधा"
                                com.example.model.AppLanguage.HI -> "सबसे अच्छी डील खोजें"
                                com.example.model.AppLanguage.EN -> "Find the Best Deals"
                            }
                            Button(
                                onClick = { onOpenGuide(template.categoryId) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("compare_open_guide_button")
                            ) {
                                Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(dealsLabel, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        val cfg = remember(template.categoryId) { CategoryBudgetCatalog.configFor(template.categoryId) }
        val init = activeBudgetRange ?: (cfg.defaultMinInr to cfg.defaultMaxInr)
        PriceRangePickerDialog(
            categoryTitle = template.title,
            config = cfg,
            initialMinInr = init.first,
            initialMaxInr = init.second,
            onDismiss = { showBudgetDialog = false },
            onApply = { minInr, maxInr ->
                activeBudgetRange = minInr to maxInr
                showBudgetDialog = false
            }
        )
    }

    if (showAddDialog) {
        AddCustomOptionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { newOpt ->
                options = options + newOpt
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddCustomOptionDialog(
    onDismiss: () -> Unit,
    onAdd: (ComparisonOption) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("35000") }
    var runCost by remember { mutableStateOf("4000") }
    var maint by remember { mutableStateOf("1500") }
    var warranty by remember { mutableStateOf("2") }
    var quality by remember { mutableStateOf("8") }
    var perf by remember { mutableStateOf("8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Verified / Custom Option") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Option / Product Name") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = warranty,
                        onValueChange = { warranty = it },
                        label = { Text("Warranty (yr)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = runCost,
                        onValueChange = { runCost = it },
                        label = { Text("Run / yr (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = maint,
                        onValueChange = { maint = it },
                        label = { Text("Maint / yr (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quality,
                        onValueChange = { quality = it },
                        label = { Text("Quality (0-10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = perf,
                        onValueChange = { perf = it },
                        label = { Text("Perf. (0-10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim().ifEmpty { "Custom Option" }
                    onAdd(
                        ComparisonOption(
                            id = "custom_${UUID.randomUUID().toString().take(8)}",
                            name = cleanName,
                            subtitle = "User-entered quote",
                            priceInr = price.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            annualRunningCostInr = runCost.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            annualMaintenanceInr = maint.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            warrantyYears = warranty.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.0,
                            qualityScore = quality.toDoubleOrNull()?.coerceIn(0.0, 10.0) ?: 7.5,
                            performanceScore = perf.toDoubleOrNull()?.coerceIn(0.0, 10.0) ?: 7.5,
                            keySpecs = listOf("Source" to "Manually verified by user"),
                            pros = listOf("Based on your real local quote"),
                            cons = listOf("Verify warranty terms with seller"),
                            sourceMeta = DataSourceMeta(
                                type = DataSourceType.USER_VERIFIED,
                                sourceLabel = "User Verified Quote",
                                referenceUrl = "",
                                lastUpdated = "Added just now"
                            )
                        )
                    )
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.category.CategoryBudgetCatalog
import com.example.domain.ChartBarPoint
import com.example.domain.ComparisonScoringEngine
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.model.ComparisonOption
import com.example.model.DataSourceMeta
import com.example.model.DataSourceType
import com.example.model.FavoriteOption
import com.example.model.PriorityFocus
import com.example.model.PriorityWeights
import com.example.ui.components.DataTrustBadge
import com.example.ui.components.DualBarChart
import com.example.ui.components.PriceRangePickerDialog
import com.example.ui.components.ScoreProgressBar
import com.example.ui.components.parseEditableNumber
import com.example.util.InrFormatter
import java.util.UUID

/** Pure helper returning options strictly inside [budgetRange] without silent fallback. */
internal fun filterOptionsByBudget(
    options: List<ComparisonOption>,
    budgetRange: Pair<Long, Long>?
): List<ComparisonOption> {
    val range = budgetRange ?: return options
    return options.filter { it.priceInr in range.first.toDouble()..range.second.toDouble() }
}

/** Calculates how much an option exceeds the active budget max (0 if within budget). */
internal fun overBudgetAmountInr(priceInr: Double, budgetRange: Pair<Long, Long>?): Double {
    val maxBudget = budgetRange?.second?.toDouble() ?: return 0.0
    return (priceInr - maxBudget).coerceAtLeast(0.0)
}

@Composable
fun CompareScreen(
    selectedTemplateId: String,
    defaultPriority: PriorityFocus,
    favorites: List<FavoriteOption>,
    onSelectTemplate: (String) -> Unit,
    onSaveComparison: (templateId: String, title: String, categoryId: String, winnerName: String, winnerScore: Double, optionNames: List<String>, weightsSummary: String) -> Unit,
    onToggleFavorite: (option: ComparisonOption, categoryId: String, existingFavId: String?) -> Unit,
    onOpenGuide: (categoryId: String) -> Unit,
    customOptionsByTemplate: Map<String, List<ComparisonOption>> = emptyMap(),
    onAddCustomOption: ((templateId: String, option: ComparisonOption) -> Unit)? = null,
    onRemoveCustomOption: ((templateId: String, optionId: String) -> Unit)? = null
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current

    var activeCategoryFilter by rememberSaveable { mutableStateOf("all") }
    var showWeightsPanel by rememberSaveable { mutableStateOf(false) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showBudgetDialog by rememberSaveable { mutableStateOf(false) }
    var previewOverBudget by rememberSaveable(selectedTemplateId) { mutableStateOf(false) }
    var budgetMinSaved by rememberSaveable(selectedTemplateId) { mutableStateOf(-1L) }
    var budgetMaxSaved by rememberSaveable(selectedTemplateId) { mutableStateOf(-1L) }
    val activeBudgetRange: Pair<Long, Long>? = if (budgetMinSaved >= 0L && budgetMaxSaved >= budgetMinSaved) {
        budgetMinSaved to budgetMaxSaved
    } else null

    val template = remember(selectedTemplateId) { CatalogRepository.byId(selectedTemplateId) }
    // Local fallback map only if caller does not hoist custom options
    var localCustomMap by remember { mutableStateOf<Map<String, List<ComparisonOption>>>(emptyMap()) }
    val customForTemplate = if (onAddCustomOption != null) {
        customOptionsByTemplate[template.id].orEmpty()
    } else {
        localCustomMap[template.id].orEmpty()
    }
    val allOptions = remember(template.id, customForTemplate) {
        template.options + customForTemplate
    }

    var wPrice by rememberSaveable(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority).price.toFloat()) }
    var wQuality by rememberSaveable(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority).quality.toFloat()) }
    var wPerf by rememberSaveable(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority).performance.toFloat()) }
    var wMaint by rememberSaveable(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority).maintenance.toFloat()) }
    var wWarranty by rememberSaveable(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority).warranty.toFloat()) }
    var wRun by rememberSaveable(defaultPriority) { mutableStateOf(PriorityWeights.forFocus(defaultPriority).runningCost.toFloat()) }

    val weights = remember(wPrice, wQuality, wPerf, wMaint, wWarranty, wRun) {
        PriorityWeights(
            price = wPrice,
            quality = wQuality,
            performance = wPerf,
            maintenance = wMaint,
            warranty = wWarranty,
            runningCost = wRun
        )
    }

    val filteredTemplates = remember(activeCategoryFilter) {
        if (activeCategoryFilter == "all") CatalogRepository.templates
        else CatalogRepository.byCategory(activeCategoryFilter)
    }

    val inBudgetOptions = remember(allOptions, activeBudgetRange) {
        filterOptionsByBudget(allOptions, activeBudgetRange)
    }
    val hasBudgetMismatch = activeBudgetRange != null && inBudgetOptions.isEmpty()
    val displayedOptions = remember(allOptions, inBudgetOptions, hasBudgetMismatch, previewOverBudget) {
        when {
            !hasBudgetMismatch -> inBudgetOptions
            previewOverBudget -> allOptions
            else -> emptyList()
        }
    }

    val scoredOptions = remember(displayedOptions, weights, template.horizonYears) {
        ComparisonScoringEngine.scoreOptions(displayedOptions, weights, template.horizonYears)
    }
    val winner = scoredOptions.firstOrNull()?.takeIf { !hasBudgetMismatch }

    val favoriteByKey = remember(favorites) {
        favorites.associateBy { it.optionKey }
    }

    val weightsSummary = remember(weights, strings) {
        val n = weights.normalized()
        listOf(
            strings.weightPrice to n.price,
            strings.weightQuality to n.quality,
            strings.weightPerformance to n.performance,
            strings.weightMaintenance to n.maintenance,
            strings.weightWarranty to n.warranty,
            strings.weightRunningCost to n.runningCost
        ).sortedByDescending { it.second }
            .take(3)
            .joinToString(" • ") { (label, v) -> "$label ${(v * 100).toInt()}%" }
    }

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
                            text = strings.compareSubtitle,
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
                                    } ?: strings.budgetRangeChip
                                )
                            },
                            modifier = Modifier.testTag("compare_budget_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeCategoryFilter == "all",
                            onClick = { activeCategoryFilter = "all" },
                            label = { Text(strings.allCategoriesChip) }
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

            // Priority Weights Panel (collapsible)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showWeightsPanel = !showWeightsPanel }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.priorityWeights,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = weightsSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                if (showWeightsPanel) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = strings.priorityWeights
                            )
                        }
                        AnimatedVisibility(visible = showWeightsPanel) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                WeightSliderRow(strings.weightPrice, wPrice) { wPrice = it }
                                WeightSliderRow(strings.weightQuality, wQuality) { wQuality = it }
                                WeightSliderRow(strings.weightPerformance, wPerf) { wPerf = it }
                                WeightSliderRow(strings.weightMaintenance, wMaint) { wMaint = it }
                                WeightSliderRow(strings.weightWarranty, wWarranty) { wWarranty = it }
                                WeightSliderRow(strings.weightRunningCost, wRun) { wRun = it }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            val reset = PriorityWeights.forFocus(PriorityFocus.BALANCED)
                                            wPrice = reset.price.toFloat()
                                            wQuality = reset.quality.toFloat()
                                            wPerf = reset.performance.toFloat()
                                            wMaint = reset.maintenance.toFloat()
                                            wWarranty = reset.warranty.toFloat()
                                            wRun = reset.runningCost.toFloat()
                                        },
                                        modifier = Modifier.testTag("compare_reset_weights_button")
                                    ) {
                                        Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.resetWeights)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Explicit Budget Mismatch Warning (NEVER silently falls back to over-budget winner)
            if (hasBudgetMismatch) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("compare_budget_mismatch_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = strings.noOptionsInBudgetTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Text(
                                text = strings.noOptionsInBudgetBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showBudgetDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(strings.adjustBudget, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        budgetMinSaved = -1L
                                        budgetMaxSaved = -1L
                                        previewOverBudget = false
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(strings.clearFilter, maxLines = 1)
                                }
                            }
                            if (!previewOverBudget) {
                                TextButton(
                                    onClick = { previewOverBudget = true },
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .testTag("compare_preview_over_budget_button")
                                ) {
                                    Text(strings.showOverBudgetOptions)
                                }
                            }
                        }
                    }
                }
            }

            // Winner Summary Banner with Save Comparison & Find Deals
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
                            Text(
                                text = strings.bestMatchBanner,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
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
                                        text = "${InrFormatter.format(winner.option.priceInr)} • ${strings.totalOwnershipCost}: ${InrFormatter.format(winner.fiveYearTcoInr)}",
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
                                            text = InrFormatter.formatDecimal(winner.totalScore, 1).removeSuffix(".0"),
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
                                text = strings.scoreExplainNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onSaveComparison(
                                            template.id,
                                            template.title,
                                            template.categoryId,
                                            winner.option.name,
                                            winner.totalScore,
                                            scoredOptions.map { it.option.name },
                                            weightsSummary
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("compare_save_button")
                                ) {
                                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.saveComparison, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { onOpenGuide(template.categoryId) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("compare_open_guide_button")
                                ) {
                                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.findBestDeals, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // Visual Cost Comparison Chart
            if (scoredOptions.size >= 2) {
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
                            Text(
                                text = strings.totalOwnershipCost,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            DualBarChart(
                                bars = scoredOptions.take(5).map { so ->
                                    ChartBarPoint(
                                        label = so.option.name.split(" ").take(2).joinToString(" "),
                                        primary = so.option.priceInr,
                                        secondary = (so.fiveYearTcoInr - so.option.priceInr).coerceAtLeast(0.0)
                                    )
                                },
                                primaryLegend = strings.weightPrice,
                                secondaryLegend = "${strings.weightRunningCost} + ${strings.weightMaintenance}",
                                stacked = true
                            )
                        }
                    }
                }
            }

            // Option Comparison Cards with Favorites, TCO, Sub-scores & Pros/Cons
            items(scoredOptions.withIndex().toList(), key = { it.value.option.id }) { (idx, scored) ->
                val opt = scored.option
                val existingFav = favoriteByKey[opt.id]
                val isFav = existingFav != null
                val isCustom = opt.id.startsWith("custom_")
                val overBy = if (hasBudgetMismatch && previewOverBudget) {
                    overBudgetAmountInr(opt.priceInr, activeBudgetRange)
                } else 0.0

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("compare_option_card_${opt.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (idx == 0 && !hasBudgetMismatch) 1.5.dp else 1.dp,
                        if (idx == 0 && !hasBudgetMismatch) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (idx == 0 && !hasBudgetMismatch) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 0 && !hasBudgetMismatch) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = opt.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onToggleFavorite(opt, template.categoryId, existingFav?.id)
                                    },
                                    modifier = Modifier.testTag("compare_fav_${opt.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isFav) strings.removeFromFavoritesLabel else strings.addedToFavoritesLabel,
                                        tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isCustom) {
                                    IconButton(
                                        onClick = {
                                            if (onRemoveCustomOption != null) {
                                                onRemoveCustomOption(template.id, opt.id)
                                            } else {
                                                val updated = localCustomMap[template.id].orEmpty().filterNot { it.id == opt.id }
                                                localCustomMap = localCustomMap + (template.id to updated)
                                            }
                                        },
                                        modifier = Modifier.testTag("compare_delete_custom_${opt.id}")
                                    ) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.deleteLabel,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (overBy > 0.0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = "${strings.overBudgetByPrefix} ${InrFormatter.format(overBy)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${InrFormatter.format(opt.priceInr)} • TCO ${InrFormatter.format(scored.fiveYearTcoInr)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                DataTrustBadge(sourceType = opt.sourceMeta.type, modifier = Modifier.padding(top = 4.dp))
                            }
                            Text(
                                text = "${InrFormatter.formatDecimal(scored.totalScore, 1).removeSuffix(".0")}/100",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ScoreProgressBar(
                                label = strings.weightPrice,
                                score = scored.subScores["Price"] ?: 0.0
                            )
                            ScoreProgressBar(
                                label = strings.weightQuality,
                                score = scored.subScores["Quality"] ?: 0.0
                            )
                            ScoreProgressBar(
                                label = strings.weightRunningCost,
                                score = scored.subScores["Running Cost"] ?: 0.0
                            )
                        }

                        if (opt.pros.isNotEmpty() || opt.cons.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            opt.pros.take(2).forEach { pro ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.CheckCircle,
                                        contentDescription = strings.pros,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Text(pro, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            opt.cons.take(2).forEach { con ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.RemoveCircleOutline,
                                        contentDescription = strings.cons,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Text(con, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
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
                budgetMinSaved = minInr
                budgetMaxSaved = maxInr
                previewOverBudget = false
                showBudgetDialog = false
            }
        )
    }

    if (showAddDialog) {
        AddCustomOptionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { newOpt ->
                if (onAddCustomOption != null) {
                    onAddCustomOption(template.id, newOpt)
                } else {
                    val existing = localCustomMap[template.id].orEmpty()
                    localCustomMap = localCustomMap + (template.id to (existing + newOpt))
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun WeightSliderRow(
    label: String,
    value: Float,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(104.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..5f,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = InrFormatter.formatDecimal(value.toDouble(), 1),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(32.dp)
        )
    }
}

@Composable
private fun AddCustomOptionDialog(
    onDismiss: () -> Unit,
    onAdd: (ComparisonOption) -> Unit
) {
    val strings = LocalDecidelyStrings.current
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var runCost by remember { mutableStateOf("4000") }
    var maint by remember { mutableStateOf("1500") }
    var warranty by remember { mutableStateOf("2") }
    var quality by remember { mutableStateOf("8") }
    var perf by remember { mutableStateOf("8") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val parsedPrice = parseEditableNumber(price)
    val isNameValid = name.trim().isNotEmpty()
    val isPriceValid = parsedPrice != null && parsedPrice > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addCustomDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.optionNameLabel) },
                    isError = attemptedSubmit && !isNameValid,
                    supportingText = if (attemptedSubmit && !isNameValid) {
                        { Text(strings.optionNameError) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.testTag("custom_option_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Price (₹)") },
                        isError = attemptedSubmit && !isPriceValid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("custom_option_price_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = warranty,
                        onValueChange = { warranty = it },
                        label = { Text("${strings.weightWarranty} (yr)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                if (attemptedSubmit && !isPriceValid) {
                    Text(
                        text = strings.optionPriceError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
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
                        label = { Text("${strings.weightQuality} (0-10)") },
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
                    attemptedSubmit = true
                    if (!isNameValid || !isPriceValid) return@Button
                    val safePrice = parsedPrice!!
                    onAdd(
                        ComparisonOption(
                            id = "custom_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            subtitle = "User-entered quote",
                            priceInr = safePrice,
                            annualRunningCostInr = parseEditableNumber(runCost)?.coerceAtLeast(0.0) ?: 0.0,
                            annualMaintenanceInr = parseEditableNumber(maint)?.coerceAtLeast(0.0) ?: 0.0,
                            warrantyYears = parseEditableNumber(warranty)?.coerceAtLeast(0.0) ?: 1.0,
                            qualityScore = parseEditableNumber(quality)?.coerceIn(0.0, 10.0) ?: 7.5,
                            performanceScore = parseEditableNumber(perf)?.coerceIn(0.0, 10.0) ?: 7.5,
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
                },
                modifier = Modifier.testTag("custom_option_confirm_button")
            ) {
                Text(strings.addLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
        }
    )
}

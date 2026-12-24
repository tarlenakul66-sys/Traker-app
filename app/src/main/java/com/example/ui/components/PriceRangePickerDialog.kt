package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.category.BudgetMatchResult
import com.example.data.category.CategoryBudgetConfig
import com.example.i18n.LocalAppLanguage
import com.example.model.AppLanguage
import com.example.util.InrFormatter
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PriceRangePickerDialog(
    categoryTitle: String,
    config: CategoryBudgetConfig,
    initialMinInr: Long,
    initialMaxInr: Long,
    onDismiss: () -> Unit,
    onApply: (minInr: Long, maxInr: Long) -> Unit
) {
    val language = LocalAppLanguage.current
    val heading = when (language) {
        AppLanguage.MR -> "बजेट रेंज निवडा"
        AppLanguage.HI -> "बजट रेंज चुनें"
        AppLanguage.EN -> "Select Price Range"
    }
    val popularLabel = when (language) {
        AppLanguage.MR -> "लोकप्रिय बजेट रेंज"
        AppLanguage.HI -> "लोकप्रिय बजट रेंज"
        AppLanguage.EN -> "Popular Price Range"
    }
    val applyLabel = when (language) {
        AppLanguage.MR -> "लागू करा"
        AppLanguage.HI -> "लागू करें"
        AppLanguage.EN -> "Apply"
    }
    val subtitleText = when (language) {
        AppLanguage.MR -> "$categoryTitle साठी तुमचे बजेट (₹ मध्ये)"
        AppLanguage.HI -> "$categoryTitle के लिए आपका बजट (₹ में)"
        AppLanguage.EN -> "Your budget for $categoryTitle (in INR)"
    }

    var range by remember(config.categoryId, initialMinInr, initialMaxInr) {
        val lo = initialMinInr.coerceIn(config.minBoundInr, config.maxBoundInr).toFloat()
        val hi = initialMaxInr.coerceIn(config.minBoundInr, config.maxBoundInr).toFloat()
        mutableStateOf(minOf(lo, hi)..maxOf(lo, hi))
    }
    var exactMinOverride by remember(config.categoryId, initialMinInr, initialMaxInr) {
        mutableStateOf<Long?>(null)
    }
    var exactMaxOverride by remember(config.categoryId, initialMinInr, initialMaxInr) {
        mutableStateOf<Long?>(null)
    }

    val snap: (Float) -> Long = { value ->
        val step = config.stepInr.coerceAtLeast(1L)
        val raw = (value / step).roundToLong() * step
        raw.coerceIn(config.minBoundInr, config.maxBoundInr)
    }
    val currentMin = exactMinOverride ?: snap(range.start)
    val currentMax = exactMaxOverride ?: snap(range.endInclusive)
    val boundRange = config.minBoundInr.toDouble()..config.maxBoundInr.toDouble()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Row: Title + Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("budget_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Big Centered INR Price Range Readout (mirrors the attached reference!)
                Text(
                    text = "${InrFormatter.format(currentMin.toDouble())} - ${InrFormatter.format(currentMax.toDouble())}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Dual-Thumb RangeSlider + Min/Max labels underneath
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    RangeSlider(
                        value = range,
                        onValueChange = {
                            exactMinOverride = null
                            exactMaxOverride = null
                            range = it
                        },
                        valueRange = config.minBoundInr.toFloat()..config.maxBoundInr.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_range_slider")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditableValueChip(
                            label = "Minimum Budget",
                            valueText = InrFormatter.format(currentMin.toDouble()),
                            value = currentMin.toDouble(),
                            range = boundRange,
                            textStyle = MaterialTheme.typography.labelLarge,
                            allowDecimal = false,
                            prefix = "₹",
                            suffix = "",
                            tagOverride = "budget_edit_min",
                            onConfirmValue = { entered ->
                                val newMin = entered.roundToLong().coerceIn(config.minBoundInr, config.maxBoundInr)
                                val newMax = maxOf(currentMax, newMin)
                                exactMinOverride = newMin
                                if (newMax != currentMax) exactMaxOverride = newMax
                                range = newMin.toFloat()..newMax.toFloat()
                            }
                        )
                        EditableValueChip(
                            label = "Maximum Budget",
                            valueText = InrFormatter.format(currentMax.toDouble()),
                            value = currentMax.toDouble(),
                            range = boundRange,
                            textStyle = MaterialTheme.typography.labelLarge,
                            allowDecimal = false,
                            prefix = "₹",
                            suffix = "",
                            tagOverride = "budget_edit_max",
                            onConfirmValue = { entered ->
                                val newMax = entered.roundToLong().coerceIn(config.minBoundInr, config.maxBoundInr)
                                val newMin = minOf(currentMin, newMax)
                                exactMaxOverride = newMax
                                if (newMin != currentMin) exactMinOverride = newMin
                                range = newMin.toFloat()..newMax.toFloat()
                            }
                        )
                    }
                }

                // Popular Price Range Quick Preset Pills
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = popularLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        config.popularPresets.forEach { preset ->
                            val isSelected = currentMin == config.minBoundInr && currentMax == preset
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        exactMinOverride = null
                                        exactMaxOverride = null
                                        range = config.minBoundInr.toFloat()..preset.toFloat()
                                    }
                                    .testTag("budget_preset_$preset"),
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Text(
                                    text = InrFormatter.formatCompact(preset.toDouble()),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Full-width Rounded Apply ✓ Button
                Button(
                    onClick = { onApply(currentMin, currentMax) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("budget_apply_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = applyLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetFilterResultsSection(
    budgetMinInr: Long,
    budgetMaxInr: Long,
    matchResult: BudgetMatchResult,
    onChangeBudget: () -> Unit,
    onOptionClick: (com.example.data.category.BudgetOptionItem) -> Unit,
    onJumpToCalculators: () -> Unit,
    onJumpToWebsites: () -> Unit,
    onJumpToAiWithQuestion: (String?) -> Unit
) {
    val language = LocalAppLanguage.current
    val budgetTitle = when (language) {
        AppLanguage.MR -> "तुमच्या बजेटमधील सर्वोत्तम पर्याय"
        AppLanguage.HI -> "आपके बजट में बेहतरीन विकल्प"
        AppLanguage.EN -> "Best Options in Your Budget"
    }
    val tapHint = when (language) {
        AppLanguage.MR -> "संपूर्ण माहितीसाठी कोणत्याही पर्यायावर टॅप करा"
        AppLanguage.HI -> "पूरी जानकारी के लिए किसी भी विकल्प पर टैप करें"
        AppLanguage.EN -> "Tap any option to view full details"
    }
    val changeText = when (language) {
        AppLanguage.MR -> "बदला"
        AppLanguage.HI -> "बदलें"
        AppLanguage.EN -> "Change"
    }
    val calcLabel = when (language) {
        AppLanguage.MR -> "कॅल्क्युलेटर"
        AppLanguage.HI -> "कैलकुलेटर"
        AppLanguage.EN -> "Calculators"
    }
    val webLabel = when (language) {
        AppLanguage.MR -> "वेबसाईट्स"
        AppLanguage.HI -> "वेबसाइट्स"
        AppLanguage.EN -> "Websites"
    }
    val askAiCta = when (language) {
        AppLanguage.MR -> "AI चॅट"
        AppLanguage.HI -> "AI चैट"
        AppLanguage.EN -> "Ask AI"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = budgetTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${InrFormatter.format(budgetMinInr.toDouble())} – ${InrFormatter.format(budgetMaxInr.toDouble())} • $tapHint",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onChangeBudget)
                        .testTag("change_budget_button"),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = changeText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (!matchResult.isExactMatch) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "No exact tier fell strictly inside this narrow range — showing closest options below.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            matchResult.options.forEach { opt ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOptionClick(opt) }
                        .testTag("budget_opt_${opt.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = opt.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "${InrFormatter.formatCompact(opt.minPriceInr.toDouble())}–${InrFormatter.formatCompact(opt.maxPriceInr.toDouble())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = "Best for: ${opt.bestFor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "✓ ${opt.keyHighlight}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Ongoing: ${opt.runningOrOngoing}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Balanced 3-pillar spotlight row right below budget cards: Calculators | Websites | Ask AI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onJumpToCalculators)
                        .testTag("budget_jump_calculators"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = calcLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onJumpToWebsites)
                        .testTag("budget_jump_websites"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = webLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val rangeLabel = "${InrFormatter.format(budgetMinInr.toDouble())}–${InrFormatter.format(budgetMaxInr.toDouble())}"
                            val q = when (language) {
                                AppLanguage.MR -> "$rangeLabel बजेटमध्ये माझ्यासाठी कोणता पर्याय सर्वोत्तम आहे आणि का?"
                                AppLanguage.HI -> "$rangeLabel बजट में मेरे लिए कौन सा विकल्प सबसे अच्छा है और क्यों?"
                                AppLanguage.EN -> "Which option is the single best choice in my $rangeLabel budget and why?"
                            }
                            onJumpToAiWithQuestion(q)
                        }
                        .testTag("budget_nudge_ai_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = askAiCta,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetOptionDetailSheet(
    option: com.example.data.category.BudgetOptionItem,
    onDismiss: () -> Unit,
    onJumpToCalculators: () -> Unit,
    onJumpToWebsites: () -> Unit,
    onAskAi: (String) -> Unit
) {
    val language = LocalAppLanguage.current
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val askBtnText = when (language) {
        AppLanguage.MR -> "${option.name} बद्दल AI ला विचारा"
        AppLanguage.HI -> "${option.name} के बारे में AI से पूछें"
        AppLanguage.EN -> "Ask AI about this option"
    }
    val smartQuestion = when (language) {
        AppLanguage.MR -> "${option.name} (${InrFormatter.format(option.minPriceInr.toDouble())}–${InrFormatter.format(option.maxPriceInr.toDouble())}) घेण्याआधी मला काय माहिती असावे? फायदे, तोटे आणि सर्वोत्तम निवड सांगा."
        AppLanguage.HI -> "${option.name} (${InrFormatter.format(option.minPriceInr.toDouble())}–${InrFormatter.format(option.maxPriceInr.toDouble())}) लेने से पहले मुझे क्या जानना चाहिए? फायदे, नुकसान और सही चुनाव बताएं।"
        AppLanguage.EN -> "Give me complete guidance before choosing ${option.name} (${InrFormatter.format(option.minPriceInr.toDouble())}–${InrFormatter.format(option.maxPriceInr.toDouble())}): key benefits, hidden costs, and who should buy it."
    }

    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = option.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${InrFormatter.format(option.minPriceInr.toDouble())} – ${InrFormatter.format(option.maxPriceInr.toDouble())} (Indicative)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            DetailInfoTile("Best Suited For", option.bestFor)
            DetailInfoTile("Key Highlights & Value", option.keyHighlight)
            DetailInfoTile("Expected Ongoing / Running Cost", option.runningOrOngoing)
            DetailInfoTile("Important Check Before Buying", option.watchOut)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onDismiss()
                            onJumpToCalculators()
                        },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.MR -> "कॅल्क्युलेटर"
                            AppLanguage.HI -> "कैलकुलेटर"
                            AppLanguage.EN -> "Calculators"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onDismiss()
                            onJumpToWebsites()
                        },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.MR -> "टॉप वेबसाईट्स"
                            AppLanguage.HI -> "टॉप वेबसाइट्स"
                            AppLanguage.EN -> "Top Websites"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onAskAi(smartQuestion)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("option_detail_ask_ai"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = askBtnText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailInfoTile(title: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiExpertHookBanner(
    categoryTitle: String,
    budgetMinInr: Long,
    budgetMaxInr: Long,
    onJumpToAi: (prefillQuestion: String?) -> Unit
) {
    val language = LocalAppLanguage.current
    val rangeText = "${InrFormatter.formatCompact(budgetMinInr.toDouble())}–${InrFormatter.formatCompact(budgetMaxInr.toDouble())}"

    val headline = when (language) {
        AppLanguage.MR -> "चुकीचा निर्णय घेऊ नका — AI तज्ज्ञाशी थेट बोला!"
        AppLanguage.HI -> "गलत फैसला न लें — अभी AI विशेषज्ञ से पूछें!"
        AppLanguage.EN -> "Don't Risk a Costly Mistake — Ask Your AI Expert!"
    }
    val sub = when (language) {
        AppLanguage.MR -> "तुमच्या $rangeText बजेटनुसार नेमके काय घ्यावे, कोणते छुपे खर्च टाळावेत आणि तुमचा प्रश्न बोलून किंवा मराठी/हिन्दी/English मध्ये टाईप करून सेकंदांत अचूक सल्ला मिळवा."
        AppLanguage.HI -> "आपके $rangeText बजट के लिए क्या सही है, कौन से छुपे खर्च बचेंगे — बोलकर या हिन्दी/मराठी/English में लिखकर तुरंत सटीक सलाह पाएं।"
        AppLanguage.EN -> "Get a personalized $categoryTitle recommendation tailored to your $rangeText budget—type or speak in English, Hindi, or Marathi for instant clarity."
    }
    val ctaText = when (language) {
        AppLanguage.MR -> "आत्ताच AI चॅट सुरू करा ↓"
        AppLanguage.HI -> "अभी AI चैट शुरू करें ↓"
        AppLanguage.EN -> "Talk to AI Expert Now ↓"
    }
    val teaserChips = when (language) {
        AppLanguage.MR -> listOf(
            "माझ्या $rangeText बजेटमध्ये सर्वोत्तम कोणता?",
            "कोणते छुपे खर्च टाळायचे?",
            "५ वर्षांत जास्त बचत कशात होईल?"
        )
        AppLanguage.HI -> listOf(
            "मेरे $rangeText बजट में सबसे अच्छा कौन?",
            "कौन से छुपे खर्च से बचें?",
            "5 साल में सबसे ज़्यादा बचत किसमें?"
        )
        AppLanguage.EN -> listOf(
            "Which is #1 in my $rangeText budget?",
            "What hidden costs should I avoid?",
            "Best 5-year value option?"
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_expert_hook_banner"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teaserChips.forEach { q ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { onJumpToAi(q) },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = q,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            Button(
                onClick = { onJumpToAi(null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("hook_jump_to_ai_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = ctaText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

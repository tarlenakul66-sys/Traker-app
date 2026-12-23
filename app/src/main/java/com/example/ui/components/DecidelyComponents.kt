package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.ChartBarPoint
import com.example.model.AppLanguage
import com.example.model.DataSourceType
import com.example.util.InrFormatter

@Composable
fun DecidelyBrandMark(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(primary),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.65f)) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(
                color = Color.White.copy(alpha = 0.72f),
                topLeft = Offset(0f, h * 0.48f),
                size = Size(w * 0.26f, h * 0.52f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.36f, h * 0.22f),
                size = Size(w * 0.26f, h * 0.78f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawCircle(
                color = accent,
                radius = w * 0.16f,
                center = Offset(w * 0.82f, h * 0.26f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.70f, h * 0.52f),
                size = Size(w * 0.26f, h * 0.48f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

@Composable
fun DataTrustBadge(
    sourceType: DataSourceType,
    modifier: Modifier = Modifier
) {
    if (sourceType == DataSourceType.DEMO_BENCHMARK) return
    val (bg, fg) = when (sourceType) {
        DataSourceType.DEMO_BENCHMARK -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        DataSourceType.USER_VERIFIED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        DataSourceType.OFFICIAL_SPEC -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        DataSourceType.API_READY -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = sourceType.badge,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun LanguageSwitcherPill(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("language_switcher_button")
                .semantics { contentDescription = "Change language, currently ${current.displayName}" }
                .clip(RoundedCornerShape(50))
                .clickable { expanded = true },
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = current.shortLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${lang.displayName} (${lang.shortLabel})",
                            fontWeight = if (lang == current) FontWeight.Bold else FontWeight.Normal,
                            color = if (lang == current) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(lang)
                    },
                    modifier = Modifier.testTag("lang_option_${lang.code.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun InlineLanguageBar(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == current
                val label = when (lang) {
                    AppLanguage.EN -> "EN"
                    AppLanguage.HI -> "हिन्दी"
                    AppLanguage.MR -> "मराठी"
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelect(lang) }
                        .testTag("top_lang_${lang.code.lowercase()}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

fun categoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "products" -> Icons.Outlined.Inventory2
    "money" -> Icons.Outlined.AccountBalanceWallet
    "vehicles" -> Icons.Outlined.DirectionsCar
    "solar" -> Icons.Outlined.WbSunny
    "home" -> Icons.Outlined.Home
    "technology" -> Icons.Outlined.Devices
    "lifestyle" -> Icons.Outlined.Flight
    "education" -> Icons.Outlined.School
    "business" -> Icons.Outlined.BusinessCenter
    else -> Icons.Outlined.Inventory2
}

@Composable
fun ScoreProgressBar(
    score: Double,
    label: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val fraction by animateFloatAsState(
        targetValue = (score / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "score_bar"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${score.toInt()}/100",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
        }
    }
}

@Composable
fun DualBarChart(
    bars: List<ChartBarPoint>,
    primaryLegend: String,
    secondaryLegend: String = "",
    stacked: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    val maxVal = remember(bars, stacked) {
        bars.maxOf {
            if (stacked) it.primary + it.secondary else maxOf(it.primary, it.secondary)
        }.coerceAtLeast(1.0)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = primaryColor, text = primaryLegend)
            if (secondaryLegend.isNotBlank()) {
                LegendDot(color = secondaryColor, text = secondaryLegend)
            }
        }
        Spacer(Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val w = size.width
            val h = size.height
            val slotW = w / bars.size.toFloat()
            val showPair = secondaryLegend.isNotBlank() && !stacked

            // Subtle baseline grid lines
            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(trackColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            bars.forEachIndexed { idx, pt ->
                val centerX = slotW * idx + slotW / 2f
                if (stacked) {
                    val barW = (slotW * 0.56f).coerceAtMost(38.dp.toPx())
                    val pH = ((pt.primary / maxVal) * h).toFloat().coerceAtLeast(0f)
                    val sH = ((pt.secondary / maxVal) * h).toFloat().coerceAtLeast(0f)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(centerX - barW / 2f, h - pH),
                        size = Size(barW, pH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    if (sH > 0f) {
                        drawRoundRect(
                            color = secondaryColor,
                            topLeft = Offset(centerX - barW / 2f, h - pH - sH),
                            size = Size(barW, sH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                } else if (showPair) {
                    val barW = (slotW * 0.28f).coerceAtMost(22.dp.toPx())
                    val gap = 3.dp.toPx()
                    val pH = ((pt.primary / maxVal) * h).toFloat().coerceAtLeast(2f)
                    val sH = ((pt.secondary / maxVal) * h).toFloat().coerceAtLeast(2f)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(centerX - barW - gap / 2f, h - pH),
                        size = Size(barW, pH),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawRoundRect(
                        color = secondaryColor,
                        topLeft = Offset(centerX + gap / 2f, h - sH),
                        size = Size(barW, sH),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                } else {
                    val barW = (slotW * 0.54f).coerceAtMost(36.dp.toPx())
                    val pH = ((pt.primary / maxVal) * h).toFloat().coerceAtLeast(2f)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(centerX - barW / 2f, h - pH),
                        size = Size(barW, pH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            bars.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = InrFormatter.formatCompact(if (stacked) pt.primary + pt.secondary else pt.primary),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

@Composable
fun DonutSplitChart(
    segments: List<Triple<String, Double, Color>>,
    centerLabel: String,
    centerValue: String,
    modifier: Modifier = Modifier
) {
    val total = segments.sumOf { it.second }.coerceAtLeast(1.0)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(modifier = Modifier.size(132.dp), contentAlignment = Alignment.Center) {
            val track = MaterialTheme.colorScheme.surfaceVariant
            Canvas(modifier = Modifier.size(132.dp)) {
                val strokeWidth = 18.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(strokeWidth)
                )
                var startAngle = -90f
                segments.forEach { (_, value, color) ->
                    val sweep = ((value / total) * 360.0).toFloat()
                    if (sweep > 0.5f) {
                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = (sweep - 2f).coerceAtLeast(0.5f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            segments.forEach { (label, value, color) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = color, text = label)
                    Text(
                        text = InrFormatter.formatCompact(value),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

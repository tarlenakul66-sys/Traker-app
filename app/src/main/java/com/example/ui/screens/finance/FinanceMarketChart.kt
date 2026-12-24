package com.example.ui.screens.finance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.finance.ChartRange
import com.example.data.finance.MarketSeriesPoint
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceCardBorder
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinanceNegativeText
import com.example.ui.theme.FinancePositiveText
import com.example.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun InteractiveMarketLineChart(
    points: List<MarketSeriesPoint>,
    currency: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier,
    heightDp: Int = 180
) {
    var selectedIdx by remember(points) { mutableStateOf<Int?>(null) }
    val lineColor = if (isPositive) FinancePositiveText else FinanceNegativeText
    val fillTop = lineColor.copy(alpha = 0.22f)
    val fillBottom = lineColor.copy(alpha = 0.01f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (points.size < 2) {
            Box(
                modifier = Modifier.fillMaxWidth().height(heightDp.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Insufficient intraday/historical points for chart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceInkMuted
                )
            }
            return
        }

        val inspected = selectedIdx?.let { points.getOrNull(it) }
        if (inspected != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyFormatter.format(inspected.value, currency, 2),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = FinanceInkPrimary
                )
                Text(
                    text = inspected.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = FinanceInkMuted
                )
            }
        }

        val minVal = remember(points) { points.minOf { it.value } }
        val maxVal = remember(points) { points.maxOf { it.value } }
        val span = (maxVal - minVal).coerceAtLeast(1e-6)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        selectedIdx = (ratio * (points.lastIndex)).roundToInt().coerceIn(0, points.lastIndex)
                    }
                }
                .pointerInput(points) {
                    detectHorizontalDragGestures(
                        onDragEnd = { selectedIdx = null },
                        onDragCancel = { selectedIdx = null }
                    ) { change, _ ->
                        val ratio = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        selectedIdx = (ratio * (points.lastIndex)).roundToInt().coerceIn(0, points.lastIndex)
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val padTop = 10f
            val padBottom = 14f
            val plotH = (h - padTop - padBottom).coerceAtLeast(10f)

            // Subtle horizontal gridlines
            listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                val y = padTop + plotH * frac
                drawLine(
                    color = FinanceCardBorder,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.2f
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) w / 2f else (idx.toFloat() / points.lastIndex) * w
                val normY = ((pt.value - minVal) / span).toFloat()
                val y = padTop + plotH * (1f - normY)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].x, coords[i].y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(fillTop, fillBottom))
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.6f, cap = StrokeCap.Round)
            )

            selectedIdx?.let { i ->
                val pt = coords.getOrNull(i) ?: return@let
                drawLine(
                    color = FinanceLavenderPrimary.copy(alpha = 0.45f),
                    start = Offset(pt.x, 0f),
                    end = Offset(pt.x, h),
                    strokeWidth = 2f
                )
                drawCircle(color = Color.White, radius = 9f, center = pt)
                drawCircle(color = lineColor, radius = 5.5f, center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Low: ${CurrencyFormatter.formatCompact(minVal, currency)}",
                style = MaterialTheme.typography.labelSmall,
                color = FinanceInkMuted
            )
            Text(
                text = "High: ${CurrencyFormatter.formatCompact(maxVal, currency)}",
                style = MaterialTheme.typography.labelSmall,
                color = FinanceInkMuted
            )
        }
    }
}

@Composable
fun ChartRangePills(
    selected: ChartRange,
    onSelect: (ChartRange) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ChartRange.entries.forEach { range ->
            val active = range == selected
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(range) }
                    .testTag("chart_range_${range.label.lowercase()}"),
                shape = RoundedCornerShape(10.dp),
                color = if (active) FinanceLavenderPrimary else FinanceAccentSoft.copy(alpha = 0.7f)
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = range.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else FinanceInkPrimary
                    )
                }
            }
        }
    }
}

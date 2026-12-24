package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Clean, mobile-friendly Material 3 Markdown renderer for DECIDELY's AI chatbot.
 * Supports headings, bold/italic/strikethrough, inline & fenced code blocks,
 * bullet & numbered lists with hanging indents, horizontally scrollable tables,
 * smart Tip/Warning blockquotes, clickable links, dividers, and Devanagari + emoji text.
 */
@Composable
fun MarkdownContent(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val uriHandler = LocalUriHandler.current
    val colorScheme = MaterialTheme.colorScheme

    val inlineStyle = remember(colorScheme) {
        InlineMarkdownStyle(
            linkColor = colorScheme.primary,
            codeBackground = colorScheme.primaryContainer.copy(alpha = 0.65f),
            codeColor = colorScheme.primary
        )
    }

    val openUrlSafely: (String) -> Unit = remember(uriHandler) {
        { url ->
            runCatching { uriHandler.openUri(url) }
        }
    }

    val blocks = remember(text) { parseMarkdownBlocks(text) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> HeadingBlock(
                    block = block,
                    inlineStyle = inlineStyle,
                    textColor = textColor,
                    onOpenUrl = openUrlSafely
                )
                is MarkdownBlock.Paragraph -> ParagraphBlock(
                    text = block.text,
                    inlineStyle = inlineStyle,
                    textColor = textColor,
                    onOpenUrl = openUrlSafely
                )
                is MarkdownBlock.BulletList -> ListBlock(
                    items = block.items,
                    isOrdered = false,
                    inlineStyle = inlineStyle,
                    textColor = textColor,
                    onOpenUrl = openUrlSafely
                )
                is MarkdownBlock.OrderedList -> ListBlock(
                    items = block.items,
                    isOrdered = true,
                    inlineStyle = inlineStyle,
                    textColor = textColor,
                    onOpenUrl = openUrlSafely
                )
                is MarkdownBlock.Table -> TableBlock(
                    table = block,
                    inlineStyle = inlineStyle,
                    textColor = textColor,
                    onOpenUrl = openUrlSafely
                )
                is MarkdownBlock.BlockQuote -> BlockQuoteCard(
                    block = block,
                    inlineStyle = inlineStyle,
                    textColor = textColor,
                    onOpenUrl = openUrlSafely
                )
                is MarkdownBlock.CodeBlock -> CodeBlockCard(block = block)
                MarkdownBlock.Divider -> HorizontalDivider(
                    modifier = Modifier.padding(vertical = 2.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun HeadingBlock(
    block: MarkdownBlock.Heading,
    inlineStyle: InlineMarkdownStyle,
    textColor: Color,
    onOpenUrl: (String) -> Unit
) {
    val annotated = remember(block.text, inlineStyle) {
        parseInlineMarkdown(block.text, inlineStyle, onOpenUrl)
    }
    val (style, color, topPad) = when (block.level) {
        1 -> Triple(
            MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Bold
            ),
            MaterialTheme.colorScheme.primary,
            6.dp
        )
        2 -> Triple(
            MaterialTheme.typography.titleSmall.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Bold
            ),
            MaterialTheme.colorScheme.primary,
            4.dp
        )
        3 -> Triple(
            MaterialTheme.typography.bodyLarge.copy(
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold
            ),
            textColor,
            2.dp
        )
        else -> Triple(
            MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold
            ),
            textColor,
            2.dp
        )
    }

    Column(modifier = Modifier.padding(top = topPad)) {
        Text(
            text = annotated,
            style = style,
            color = color
        )
        if (block.level == 1) {
            Spacer(Modifier.height(3.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                thickness = 1.dp
            )
        }
    }
}

@Composable
private fun ParagraphBlock(
    text: String,
    inlineStyle: InlineMarkdownStyle,
    textColor: Color,
    onOpenUrl: (String) -> Unit
) {
    val annotated = remember(text, inlineStyle) {
        parseInlineMarkdown(text, inlineStyle, onOpenUrl)
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.sp,
            lineHeight = 22.sp
        ),
        color = textColor
    )
}

@Composable
private fun ListBlock(
    items: List<MarkdownListItem>,
    isOrdered: Boolean,
    inlineStyle: InlineMarkdownStyle,
    textColor: Color,
    onOpenUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { item ->
            val annotated = remember(item.text, inlineStyle) {
                parseInlineMarkdown(item.text, inlineStyle, onOpenUrl)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = (item.indentLevel * 16).dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = item.marker,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        fontWeight = if (isOrdered) FontWeight.Bold else FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.widthIn(min = if (isOrdered) 24.dp else 16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    ),
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TableBlock(
    table: MarkdownBlock.Table,
    inlineStyle: InlineMarkdownStyle,
    textColor: Color,
    onOpenUrl: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val borderColor = colorScheme.outlineVariant
    val headerBg = colorScheme.primaryContainer.copy(alpha = 0.88f)
    val zebraBg = colorScheme.surfaceVariant.copy(alpha = 0.35f)
    val cellBg = colorScheme.surface
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    val headerStyle = MaterialTheme.typography.labelMedium.copy(
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Bold
    )
    val bodyStyle = MaterialTheme.typography.bodySmall.copy(
        fontSize = 12.5.sp,
        lineHeight = 18.sp
    )
    val bodyFirstColStyle = bodyStyle.copy(fontWeight = FontWeight.Medium)

    val parsedHeaders = remember(table.headers, inlineStyle) {
        table.headers.map { parseInlineMarkdown(it, inlineStyle, onOpenUrl) }
    }
    val parsedRows = remember(table.rows, inlineStyle) {
        table.rows.map { row ->
            row.map { cell -> parseInlineMarkdown(cell, inlineStyle, onOpenUrl) }
        }
    }

    val colWidths = remember(parsedHeaders, parsedRows, density) {
        val horizontalPaddingPx = with(density) { 26.dp.roundToPx() }
        val minWidthPx = with(density) { 88.dp.roundToPx() }
        val maxWidthPx = with(density) { 196.dp.roundToPx() }
        List(parsedHeaders.size) { colIdx ->
            var widest = textMeasurer.measure(
                text = parsedHeaders[colIdx],
                style = headerStyle,
                maxLines = 1
            ).size.width
            parsedRows.forEach { row ->
                val cell = row.getOrNull(colIdx) ?: return@forEach
                val cellWidth = textMeasurer.measure(
                    text = cell,
                    style = if (colIdx == 0) bodyFirstColStyle else bodyStyle,
                    maxLines = 1
                ).size.width
                if (cellWidth > widest) widest = cellWidth
            }
            val totalPx = (widest + horizontalPaddingPx).coerceIn(minWidthPx, maxWidthPx)
            with(density) { totalPx.toDp() }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        color = cellBg
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {
                Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .height(IntrinsicSize.Min)
                            .background(headerBg),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        parsedHeaders.forEachIndexed { colIdx, header ->
                            if (colIdx > 0) {
                                VerticalDivider(
                                    modifier = Modifier.fillMaxHeight(),
                                    thickness = 0.5.dp,
                                    color = borderColor.copy(alpha = 0.7f)
                                )
                            }
                            val align = table.alignments.getOrElse(colIdx) { TableColumnAlignment.START }
                            Text(
                                text = header,
                                style = headerStyle,
                                color = colorScheme.onPrimaryContainer,
                                textAlign = align.toComposeTextAlign(),
                                modifier = Modifier
                                    .width(colWidths[colIdx])
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Data rows
                    parsedRows.forEachIndexed { rowIdx, row ->
                        HorizontalDivider(thickness = 0.8.dp, color = borderColor.copy(alpha = 0.7f))
                        Row(
                            modifier = Modifier
                                .height(IntrinsicSize.Min)
                                .background(if (rowIdx % 2 == 1) zebraBg else cellBg),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEachIndexed { colIdx, cell ->
                                if (colIdx > 0) {
                                    VerticalDivider(
                                        modifier = Modifier.fillMaxHeight(),
                                        thickness = 0.5.dp,
                                        color = borderColor.copy(alpha = 0.55f)
                                    )
                                }
                                val align = table.alignments.getOrElse(colIdx) { TableColumnAlignment.START }
                                Text(
                                    text = cell,
                                    style = if (colIdx == 0) bodyFirstColStyle else bodyStyle,
                                    color = textColor,
                                    textAlign = align.toComposeTextAlign(),
                                    modifier = Modifier
                                        .width(colWidths[colIdx])
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (scrollState.maxValue > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "↔ Swipe table to view more",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun TableColumnAlignment.toComposeTextAlign(): TextAlign = when (this) {
    TableColumnAlignment.START -> TextAlign.Start
    TableColumnAlignment.CENTER -> TextAlign.Center
    TableColumnAlignment.END -> TextAlign.End
}

@Composable
private fun BlockQuoteCard(
    block: MarkdownBlock.BlockQuote,
    inlineStyle: InlineMarkdownStyle,
    textColor: Color,
    onOpenUrl: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()

    val (accentColor, bgColor, icon) = when (block.kind) {
        CalloutKind.WARNING -> Triple(
            colorScheme.error,
            if (isDark) colorScheme.errorContainer.copy(alpha = 0.55f) else colorScheme.errorContainer.copy(alpha = 0.45f),
            Icons.Outlined.WarningAmber
        )
        CalloutKind.TIP -> Triple(
            colorScheme.onSecondaryContainer,
            colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.78f),
            Icons.Outlined.Lightbulb
        )
        CalloutKind.INFO -> Triple(
            colorScheme.primary,
            colorScheme.primaryContainer.copy(alpha = if (isDark) 0.5f else 0.65f),
            Icons.Outlined.Lightbulb
        )
        CalloutKind.QUOTE -> Triple(
            colorScheme.primary.copy(alpha = 0.85f),
            colorScheme.surfaceVariant.copy(alpha = 0.55f),
            null
        )
    }

    val combinedText = remember(block.lines) { block.lines.joinToString("\n") }
    val annotated = remember(combinedText, inlineStyle) {
        parseInlineMarkdown(combinedText, inlineStyle, onOpenUrl)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accentColor)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = when (block.kind) {
                        CalloutKind.WARNING -> "Warning"
                        CalloutKind.TIP -> "Tip"
                        else -> "Note"
                    },
                    tint = accentColor,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
            }
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                    fontStyle = if (block.kind == CalloutKind.QUOTE) FontStyle.Italic else FontStyle.Normal
                ),
                color = when (block.kind) {
                    CalloutKind.WARNING -> colorScheme.onErrorContainer
                    CalloutKind.TIP -> colorScheme.onSecondaryContainer
                    else -> textColor
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun CodeBlockCard(block: MarkdownBlock.CodeBlock) {
    val colorScheme = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    var copied by remember(block.code) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surfaceVariant.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = block.language?.uppercase() ?: "CODE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(block.code))
                        copied = true
                    }
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = if (copied) "Code copied" else "Copy code",
                        tint = if (copied) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = block.code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = colorScheme.onSurface
                )
            }
        }
    }
}

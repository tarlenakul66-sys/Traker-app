package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle

sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class BulletList(val items: List<MarkdownListItem>) : MarkdownBlock
    data class OrderedList(val items: List<MarkdownListItem>) : MarkdownBlock
    data class Table(
        val headers: List<String>,
        val alignments: List<TableColumnAlignment>,
        val rows: List<List<String>>
    ) : MarkdownBlock
    data class BlockQuote(val lines: List<String>, val kind: CalloutKind) : MarkdownBlock
    data class CodeBlock(val language: String?, val code: String) : MarkdownBlock
    data object Divider : MarkdownBlock
}

data class MarkdownListItem(
    val marker: String,
    val text: String,
    val indentLevel: Int = 0
)

enum class TableColumnAlignment {
    START, CENTER, END
}

enum class CalloutKind {
    QUOTE, TIP, WARNING, INFO
}

data class InlineMarkdownStyle(
    val linkColor: Color,
    val codeBackground: Color,
    val codeColor: Color
)

private val HEADING_REGEX = Regex("^(#{1,6})\\s+(.+?)\\s*#*$")
private val DIVIDER_REGEX = Regex("^\\s*(?:[-*_]\\s*){3,}$")
private val BULLET_REGEX = Regex("^(\\s*)(?:[-*+•]|–)\\s+(.*)$")
private val ORDERED_REGEX = Regex("^(\\s*)(\\d+)[.)]\\s+(.*)$")
private val CODE_FENCE_REGEX = Regex("^\\s*```([A-Za-z0-9_+#.-]*)\\s*$")
private val BLOCKQUOTE_REGEX = Regex("^\\s*>\\s?(.*)$")
private val TABLE_SEPARATOR_CELL_REGEX = Regex("^:?-{1,}:?$")

private val TIP_KEYWORDS = listOf(
    "tip:", "pro tip:", "tips:", "💡", "quick tip", "smart tip",
    "टिप:", "टीप:", "सुझाव:", "सल्ला:"
)
private val WARNING_KEYWORDS = listOf(
    "warning:", "caution:", "important:", "alert:", "⚠", "❗", "🚨",
    "चेतावनी:", "सावधान:", "महत्त्वाचे:", "महत्वपूर्ण:", "ध्यान दें:", "लक्षात ठेवा:"
)
private val INFO_KEYWORDS = listOf(
    "note:", "remember:", "summary:", "conclusion:", "key takeaway:",
    "नोट:", "निष्कर्ष:", "सारांश:", "नोंद:"
)

private val BARE_URL_REGEX = Regex("https?://[^\\s<>()\\[\\]]+")
private val SAFE_URL_REGEX = Regex("^https?://.+", RegexOption.IGNORE_CASE)

fun parseMarkdownBlocks(raw: String): List<MarkdownBlock> {
    val normalized = raw.replace("\r\n", "\n").replace('\r', '\n')
    val lines = normalized.split('\n')
    val blocks = mutableListOf<MarkdownBlock>()
    var i = 0

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        // 1. Fenced code block (handles unclosed fence gracefully during streaming)
        val fenceMatch = CODE_FENCE_REGEX.matchEntire(line)
        if (fenceMatch != null) {
            val lang = fenceMatch.groupValues[1].takeIf { it.isNotBlank() }
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeLines.add(lines[i])
                i++
            }
            if (i < lines.size && lines[i].trim().startsWith("```")) {
                i++
            }
            blocks.add(MarkdownBlock.CodeBlock(language = lang, code = codeLines.joinToString("\n")))
            continue
        }

        // 2. Horizontal rule
        if (DIVIDER_REGEX.matches(line)) {
            blocks.add(MarkdownBlock.Divider)
            i++
            continue
        }

        // 3. Heading
        val headingMatch = HEADING_REGEX.matchEntire(trimmed)
        if (headingMatch != null) {
            val level = headingMatch.groupValues[1].length.coerceIn(1, 4)
            val headingText = headingMatch.groupValues[2].trim()
            if (headingText.isNotEmpty()) {
                blocks.add(MarkdownBlock.Heading(level = level, text = headingText))
            }
            i++
            continue
        }

        // 4. Blockquote (with smart callout detection for Tip / Warning / Note)
        if (BLOCKQUOTE_REGEX.matches(line)) {
            val quoteLines = mutableListOf<String>()
            while (i < lines.size) {
                val qMatch = BLOCKQUOTE_REGEX.matchEntire(lines[i])
                if (qMatch != null) {
                    val content = qMatch.groupValues[1].trim()
                    if (content.isNotEmpty() || quoteLines.isNotEmpty()) {
                        quoteLines.add(content)
                    }
                    i++
                } else {
                    break
                }
            }
            val cleaned = quoteLines.dropLastWhile { it.isBlank() }
            if (cleaned.isNotEmpty()) {
                blocks.add(
                    MarkdownBlock.BlockQuote(
                        lines = cleaned,
                        kind = detectCalloutKind(cleaned.firstOrNull().orEmpty())
                    )
                )
            }
            continue
        }

        // 5. Markdown Table (header row + separator row + 0+ body rows)
        if (isTableRowCandidate(line) && i + 1 < lines.size && isTableSeparatorRow(lines[i + 1])) {
            val headers = splitTableRow(line)
            val alignments = parseTableAlignments(lines[i + 1], headers.size)
            val rows = mutableListOf<List<String>>()
            i += 2
            while (i < lines.size && isTableRowCandidate(lines[i]) && lines[i].isNotBlank()) {
                val rowCells = splitTableRow(lines[i])
                val padded = List(headers.size) { idx -> rowCells.getOrElse(idx) { "" } }
                rows.add(padded)
                i++
            }
            if (headers.isNotEmpty()) {
                blocks.add(
                    MarkdownBlock.Table(
                        headers = headers,
                        alignments = alignments,
                        rows = rows
                    )
                )
            }
            continue
        }

        // 6. Bullet list
        if (BULLET_REGEX.matches(line)) {
            val items = mutableListOf<MarkdownListItem>()
            while (i < lines.size) {
                val bMatch = BULLET_REGEX.matchEntire(lines[i])
                if (bMatch != null) {
                    val indentSpaces = bMatch.groupValues[1].length
                    val indentLevel = (indentSpaces / 2).coerceIn(0, 2)
                    val content = bMatch.groupValues[2].trim()
                    if (content.isNotEmpty()) {
                        items.add(
                            MarkdownListItem(
                                marker = if (indentLevel == 0) "•" else "◦",
                                text = content,
                                indentLevel = indentLevel
                            )
                        )
                    }
                    i++
                } else {
                    break
                }
            }
            if (items.isNotEmpty()) {
                blocks.add(MarkdownBlock.BulletList(items))
            }
            continue
        }

        // 7. Numbered list
        if (ORDERED_REGEX.matches(line)) {
            val items = mutableListOf<MarkdownListItem>()
            while (i < lines.size) {
                val oMatch = ORDERED_REGEX.matchEntire(lines[i])
                if (oMatch != null) {
                    val indentSpaces = oMatch.groupValues[1].length
                    val indentLevel = (indentSpaces / 2).coerceIn(0, 2)
                    val number = oMatch.groupValues[2]
                    val content = oMatch.groupValues[3].trim()
                    if (content.isNotEmpty()) {
                        items.add(
                            MarkdownListItem(
                                marker = "$number.",
                                text = content,
                                indentLevel = indentLevel
                            )
                        )
                    }
                    i++
                } else {
                    break
                }
            }
            if (items.isNotEmpty()) {
                blocks.add(MarkdownBlock.OrderedList(items))
            }
            continue
        }

        // 8. Standard paragraph (stops cleanly at next block construct)
        val paraLines = mutableListOf<String>()
        while (i < lines.size) {
            val cur = lines[i]
            if (cur.isBlank()) break
            if (paraLines.isNotEmpty() && isStartOfSpecialBlock(lines, i)) break
            paraLines.add(cur.trim())
            i++
        }
        val paragraphText = paraLines.joinToString("\n").trim()
        if (paragraphText.isNotEmpty()) {
            blocks.add(MarkdownBlock.Paragraph(paragraphText))
        }
    }

    return blocks
}

private fun isStartOfSpecialBlock(lines: List<String>, index: Int): Boolean {
    val line = lines[index]
    val trimmed = line.trim()
    if (CODE_FENCE_REGEX.matches(line)) return true
    if (DIVIDER_REGEX.matches(line)) return true
    if (HEADING_REGEX.matches(trimmed)) return true
    if (BLOCKQUOTE_REGEX.matches(line)) return true
    if (BULLET_REGEX.matches(line)) return true
    if (ORDERED_REGEX.matches(line)) return true
    if (isTableRowCandidate(line) && index + 1 < lines.size && isTableSeparatorRow(lines[index + 1])) {
        return true
    }
    return false
}

private fun detectCalloutKind(firstLine: String): CalloutKind {
    val lower = firstLine.lowercase().replace("**", "").replace("*", "").trim()
    return when {
        WARNING_KEYWORDS.any { lower.startsWith(it) || (it.length <= 2 && lower.contains(it)) } -> CalloutKind.WARNING
        TIP_KEYWORDS.any { lower.startsWith(it) || (it.length <= 2 && lower.contains(it)) } -> CalloutKind.TIP
        INFO_KEYWORDS.any { lower.startsWith(it) } -> CalloutKind.INFO
        else -> CalloutKind.QUOTE
    }
}

private fun isTableRowCandidate(line: String): Boolean {
    val trimmed = line.trim()
    return trimmed.contains('|') && trimmed.replace("|", "").isNotBlank()
}

private fun isTableSeparatorRow(line: String): Boolean {
    val trimmed = line.trim()
    if (!trimmed.contains('|') && !trimmed.contains('-')) return false
    val cells = splitTableRow(trimmed)
    return cells.isNotEmpty() && cells.all { cell ->
        TABLE_SEPARATOR_CELL_REGEX.matches(cell.trim())
    }
}

private fun splitTableRow(line: String): List<String> {
    var trimmed = line.trim()
    if (trimmed.startsWith('|')) trimmed = trimmed.substring(1)
    if (trimmed.endsWith('|')) trimmed = trimmed.substring(0, trimmed.length - 1)
    return trimmed.split('|').map { it.trim() }
}

private fun parseTableAlignments(separatorLine: String, columnCount: Int): List<TableColumnAlignment> {
    val cells = splitTableRow(separatorLine)
    return List(columnCount) { idx ->
        val cell = cells.getOrNull(idx)?.trim().orEmpty()
        when {
            cell.startsWith(':') && cell.endsWith(':') -> TableColumnAlignment.CENTER
            cell.endsWith(':') -> TableColumnAlignment.END
            else -> TableColumnAlignment.START
        }
    }
}

/**
 * Builds an [AnnotatedString] supporting bold, italic, bold+italic, strikethrough,
 * inline code, markdown links `[label](https://...)`, and auto-linked bare URLs.
 * Unclosed markers during streaming are emitted safely as normal text.
 */
fun parseInlineMarkdown(
    text: String,
    style: InlineMarkdownStyle,
    onOpenUrl: ((String) -> Unit)? = null
): AnnotatedString = buildAnnotatedString {
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = style.linkColor,
            fontWeight = FontWeight.Medium,
            textDecoration = TextDecoration.Underline
        )
    )
    appendInlineRange(text, 0, text.length, style, linkStyles, onOpenUrl)
}

private fun AnnotatedString.Builder.appendInlineRange(
    text: String,
    start: Int,
    end: Int,
    style: InlineMarkdownStyle,
    linkStyles: TextLinkStyles,
    onOpenUrl: ((String) -> Unit)?
) {
    var i = start
    while (i < end) {
        // 1. Escaped markdown character
        if (text[i] == '\\' && i + 1 < end && text[i + 1] in "*_`~[]()\\#>|-") {
            append(text[i + 1])
            i += 2
            continue
        }

        // 2. Inline code: `code`
        if (text[i] == '`') {
            val closeIdx = text.indexOf('`', i + 1).takeIf { it in (i + 1) until end }
            if (closeIdx != null) {
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = style.codeBackground,
                        color = style.codeColor
                    )
                ) {
                    append(text.substring(i + 1, closeIdx))
                }
                i = closeIdx + 1
                continue
            }
        }

        // 3. Markdown link: [label](url)
        if (text[i] == '[') {
            val labelEnd = text.indexOf(']', i + 1).takeIf { it in (i + 1) until end }
            if (labelEnd != null && labelEnd + 1 < end && text[labelEnd + 1] == '(') {
                val urlEnd = text.indexOf(')', labelEnd + 2).takeIf { it in (labelEnd + 2) until end }
                if (urlEnd != null) {
                    val label = text.substring(i + 1, labelEnd)
                    val url = text.substring(labelEnd + 2, urlEnd).trim()
                    if (SAFE_URL_REGEX.matches(url)) {
                        val linkAnnotation = LinkAnnotation.Url(
                            url = url,
                            styles = linkStyles,
                            linkInteractionListener = if (onOpenUrl != null) {
                                { onOpenUrl(url) }
                            } else {
                                null
                            }
                        )
                        withLink(linkAnnotation) {
                            appendInlineRange(text, i + 1, labelEnd, style, linkStyles, onOpenUrl)
                        }
                        i = urlEnd + 1
                        continue
                    } else if (label.isNotEmpty()) {
                        append(label)
                        i = urlEnd + 1
                        continue
                    }
                }
            }
        }

        // 4. Bold + Italic: ***text*** or ___text___
        if (matchesTokenAt(text, i, end, "***") || matchesTokenAt(text, i, end, "___")) {
            val token = text.substring(i, i + 3)
            val closeIdx = findClosingToken(text, i + 3, end, token)
            if (closeIdx != null) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                    appendInlineRange(text, i + 3, closeIdx, style, linkStyles, onOpenUrl)
                }
                i = closeIdx + 3
                continue
            }
        }

        // 5. Bold: **text** or __text__
        if (matchesTokenAt(text, i, end, "**") || matchesTokenAt(text, i, end, "__")) {
            val token = text.substring(i, i + 2)
            val closeIdx = findClosingToken(text, i + 2, end, token)
            if (closeIdx != null) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    appendInlineRange(text, i + 2, closeIdx, style, linkStyles, onOpenUrl)
                }
                i = closeIdx + 2
                continue
            }
        }

        // 6. Strikethrough: ~~text~~
        if (matchesTokenAt(text, i, end, "~~")) {
            val closeIdx = findClosingToken(text, i + 2, end, "~~")
            if (closeIdx != null) {
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    appendInlineRange(text, i + 2, closeIdx, style, linkStyles, onOpenUrl)
                }
                i = closeIdx + 2
                continue
            }
        }

        // 7. Italic: *text* or _text_ (avoid breaking snake_case words)
        if (text[i] == '*' && i + 1 < end && !text[i + 1].isWhitespace()) {
            val closeIdx = findSingleClosingDelimiter(text, i + 1, end, '*')
            if (closeIdx != null) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendInlineRange(text, i + 1, closeIdx, style, linkStyles, onOpenUrl)
                }
                i = closeIdx + 1
                continue
            }
        }
        if (text[i] == '_' &&
            (i == start || !text[i - 1].isLetterOrDigit()) &&
            i + 1 < end && !text[i + 1].isWhitespace()
        ) {
            val closeIdx = findSingleClosingDelimiter(text, i + 1, end, '_')
            if (closeIdx != null && (closeIdx + 1 == end || !text[closeIdx + 1].isLetterOrDigit())) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendInlineRange(text, i + 1, closeIdx, style, linkStyles, onOpenUrl)
                }
                i = closeIdx + 1
                continue
            }
        }

        // 8. Auto-link bare http/https URLs
        if (text[i] == 'h' && (text.startsWith("https://", i) || text.startsWith("http://", i))) {
            val urlMatch = BARE_URL_REGEX.matchAt(text, i)
            if (urlMatch != null && urlMatch.range.last < end) {
                val rawUrl = urlMatch.value.trimEnd('.', ',', ';', ':', '!', '?')
                if (rawUrl.length > 8) {
                    val linkAnnotation = LinkAnnotation.Url(
                        url = rawUrl,
                        styles = linkStyles,
                        linkInteractionListener = if (onOpenUrl != null) {
                            { onOpenUrl(rawUrl) }
                        } else {
                            null
                        }
                    )
                    withLink(linkAnnotation) {
                        append(rawUrl)
                    }
                    i += rawUrl.length
                    continue
                }
            }
        }

        append(text[i])
        i++
    }
}

private fun matchesTokenAt(text: String, index: Int, end: Int, token: String): Boolean {
    return index + token.length <= end && text.startsWith(token, index)
}

private fun findClosingToken(text: String, searchFrom: Int, end: Int, token: String): Int? {
    val idx = text.indexOf(token, searchFrom)
    return if (idx in searchFrom until end && idx > searchFrom) idx else null
}

private fun findSingleClosingDelimiter(text: String, searchFrom: Int, end: Int, delim: Char): Int? {
    var idx = searchFrom
    while (idx < end) {
        if (text[idx] == '\\') {
            idx += 2
            continue
        }
        if (text[idx] == delim) {
            if (idx > searchFrom && !text[idx - 1].isWhitespace()) {
                return idx
            }
        }
        idx++
    }
    return null
}

/**
 * Strips Markdown syntax so Text-to-Speech reads AI responses naturally across EN/HI/MR.
 */
fun stripMarkdownForSpeech(markdown: String): String {
    return markdown
        .replace(Regex("```[A-Za-z0-9_+#.-]*\\n?([\\s\\S]*?)```"), "$1")
        .replace(Regex("\\[([^\\]]+)]\\([^)]+\\)"), "$1")
        .replace(Regex("^\\s{0,3}#{1,6}\\s+", RegexOption.MULTILINE), "")
        .replace(Regex("^\\s*>\\s?", RegexOption.MULTILINE), "")
        .replace(Regex("^\\s*(?:[-*_]\\s*){3,}$", RegexOption.MULTILINE), "")
        .replace(Regex("\\|?\\s*:?-{2,}:?\\s*(?:\\|\\s*:?-{2,}:?\\s*)+\\|?"), "")
        .replace("|", ", ")
        .replace("***", "")
        .replace("**", "")
        .replace("__", "")
        .replace("~~", "")
        .replace("`", "")
        .replace("*", "")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
}

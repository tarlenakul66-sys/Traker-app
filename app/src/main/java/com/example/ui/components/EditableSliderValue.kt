package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.util.InrFormatter
import kotlin.math.roundToLong

data class EditableNumericMeta(
    val prefix: String,
    val suffix: String,
    val allowDecimal: Boolean,
    val initialText: String,
    val minDisplay: String,
    val maxDisplay: String
)

private val SUFFIX_AFTER_DIGIT_REGEX = Regex("\\d([^\\d]*)$")

/**
 * Infers unit prefix (e.g. "₹"), suffix (e.g. "%", " yrs", " mo"), decimal mode,
 * and clean editable text from a formatted slider display string.
 */
fun inferEditableNumericMeta(
    valueText: String,
    value: Double,
    range: ClosedFloatingPointRange<Double>,
    forceAllowDecimal: Boolean? = null,
    forcePrefix: String? = null,
    forceSuffix: String? = null
): EditableNumericMeta {
    val trimmed = valueText.trim()
    val prefix = forcePrefix ?: if (trimmed.startsWith("₹")) "₹" else ""
    val suffix = forceSuffix ?: (SUFFIX_AFTER_DIGIT_REGEX.find(trimmed)?.groupValues?.getOrNull(1) ?: "")
    val allowDecimal = forceAllowDecimal ?: (
        trimmed.contains('.') ||
            suffix.trim() == "%" ||
            (range.endInclusive - range.start) <= 30.0 &&
            suffix.trim() !in setOf("yrs", "mo", "people", "nights", "days")
        )

    val safeValue = value.coerceIn(range.start, range.endInclusive)
    val initialText = if (allowDecimal) {
        val formatted = InrFormatter.formatDecimal(safeValue, 2)
        formatted.trimEnd('0').trimEnd('.')
    } else {
        safeValue.roundToLong().toString()
    }

    val minDisplay = formatBoundValue(range.start, prefix, suffix, allowDecimal)
    val maxDisplay = formatBoundValue(range.endInclusive, prefix, suffix, allowDecimal)

    return EditableNumericMeta(
        prefix = prefix,
        suffix = suffix,
        allowDecimal = allowDecimal,
        initialText = initialText,
        minDisplay = minDisplay,
        maxDisplay = maxDisplay
    )
}

private fun formatBoundValue(
    bound: Double,
    prefix: String,
    suffix: String,
    allowDecimal: Boolean
): String {
    val trimmedSuffix = suffix.trimEnd()
    return when {
        prefix == "₹" && !allowDecimal && trimmedSuffix.isEmpty() ->
            InrFormatter.format(bound)
        allowDecimal -> {
            val num = InrFormatter.formatDecimal(bound, 1).removeSuffix(".0")
            "$prefix$num$trimmedSuffix"
        }
        else -> {
            val formatted = if (prefix == "₹") InrFormatter.format(bound)
            else "${bound.roundToLong()}"
            "$formatted$trimmedSuffix"
        }
    }
}

/**
 * Parses a user-entered numeric string gracefully, allowing commas, spaces, ₹, or %.
 */
fun parseEditableNumber(raw: String): Double? {
    val cleaned = raw
        .replace(",", "")
        .replace("₹", "")
        .replace("%", "")
        .replace(" ", "")
        .trim()
    if (cleaned.isEmpty() || cleaned == "." || cleaned == "-" || cleaned == "-.") return null
    val parsed = cleaned.toDoubleOrNull() ?: return null
    return if (parsed.isFinite()) parsed else null
}

/**
 * Rounds (when integer-only) and clamps the parsed number strictly within the slider range.
 */
fun resolveEditableValue(
    parsed: Double,
    range: ClosedFloatingPointRange<Double>,
    allowDecimal: Boolean
): Double {
    val normalized = if (allowDecimal) parsed else parsed.roundToLong().toDouble()
    return normalized.coerceIn(range.start, range.endInclusive)
}

fun editableTagForLabel(label: String): String {
    val slug = label.lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifEmpty { "value" }
    return "editable_value_$slug"
}

/**
 * Displays a slider's current value cleanly in its existing typography and color.
 * Tapping the value opens a numeric input dialog to type a custom value that updates
 * both the displayed value and the slider immediately.
 */
@Composable
fun EditableValueChip(
    label: String,
    valueText: String,
    value: Double,
    range: ClosedFloatingPointRange<Double>,
    textStyle: TextStyle,
    onConfirmValue: (Double) -> Unit,
    modifier: Modifier = Modifier,
    allowDecimal: Boolean? = null,
    prefix: String? = null,
    suffix: String? = null,
    tagOverride: String? = null
) {
    var showDialog by remember { mutableStateOf(false) }
    val tag = remember(label, tagOverride) { tagOverride ?: editableTagForLabel(label) }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button) { showDialog = true }
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .semantics {
                contentDescription = "Edit $label, current value $valueText"
            }
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = valueText,
            style = textStyle,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
            modifier = Modifier.size(13.dp)
        )
    }

    if (showDialog) {
        val meta = remember(valueText, value, range, allowDecimal, prefix, suffix) {
            inferEditableNumericMeta(
                valueText = valueText,
                value = value,
                range = range,
                forceAllowDecimal = allowDecimal,
                forcePrefix = prefix,
                forceSuffix = suffix
            )
        }
        NumericValueInputDialog(
            title = label,
            meta = meta,
            range = range,
            onDismiss = { showDialog = false },
            onConfirm = { newVal ->
                onConfirmValue(newVal)
                showDialog = false
            }
        )
    }
}

@Composable
fun NumericValueInputDialog(
    title: String,
    meta: EditableNumericMeta,
    range: ClosedFloatingPointRange<Double>,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var fieldValue by remember(meta.initialText) {
        mutableStateOf(
            TextFieldValue(
                text = meta.initialText,
                selection = TextRange(0, meta.initialText.length)
            )
        )
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val parsed = parseEditableNumber(fieldValue.text)
    val isOutOfRange = parsed != null && (parsed < range.start || parsed > range.endInclusive)
    val resolvedValue = parsed?.let { resolveEditableValue(it, range, meta.allowDecimal) }

    val submit: () -> Unit = {
        if (resolvedValue != null) {
            onConfirm(resolvedValue)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fieldValue,
                    onValueChange = { fieldValue = it },
                    singleLine = true,
                    prefix = if (meta.prefix.isNotEmpty()) {
                        { Text(meta.prefix) }
                    } else null,
                    suffix = if (meta.suffix.isNotBlank()) {
                        { Text(meta.suffix.trim()) }
                    } else null,
                    isError = fieldValue.text.isNotBlank() && parsed == null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (meta.allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("editable_value_input")
                )
                val helperText = when {
                    fieldValue.text.isNotBlank() && parsed == null ->
                        "Please enter a valid number."
                    isOutOfRange && parsed < range.start ->
                        "Minimum allowed is ${meta.minDisplay}. Value will adjust to ${meta.minDisplay}."
                    isOutOfRange && parsed > range.endInclusive ->
                        "Maximum allowed is ${meta.maxDisplay}. Value will adjust to ${meta.maxDisplay}."
                    else ->
                        "Allowed range: ${meta.minDisplay} – ${meta.maxDisplay}"
                }
                Text(
                    text = helperText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (fieldValue.text.isNotBlank() && parsed == null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = submit,
                enabled = resolvedValue != null,
                modifier = Modifier.testTag("editable_value_confirm")
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("editable_value_cancel")
            ) {
                Text("Cancel")
            }
        }
    )
}

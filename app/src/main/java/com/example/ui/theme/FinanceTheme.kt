package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Very light pastel lavender/purple palette — strictly for the Finance Department
val FinanceBgTop = Color(0xFFF8F6FE)
val FinanceBgBottom = Color(0xFFF2EEFC)
val FinanceSurfaceLight = Color(0xFFFFFFFF)
val FinanceSurfaceSoft = Color(0xFFF5F1FD)
val FinanceAccentSoft = Color(0xFFECE6FB)
val FinanceCardBorder = Color(0xFFE4DCF7)
val FinanceLavenderPrimary = Color(0xFF7058C2)
val FinanceLavenderSecondary = Color(0xFF8D78D6)
val FinanceInkPrimary = Color(0xFF231C3A)
val FinanceInkMuted = Color(0xFF665E7D)
val FinancePositiveBg = Color(0xFFE9F8F1)
val FinancePositiveText = Color(0xFF0F7652)
val FinanceNegativeBg = Color(0xFFFDEEEE)
val FinanceNegativeText = Color(0xFFB43C3C)
val FinanceWarmWarnBg = Color(0xFFFFF7E8)
val FinanceWarmWarnText = Color(0xFF8A5B14)

private val FinanceColorScheme = lightColorScheme(
    primary = FinanceLavenderPrimary,
    onPrimary = Color.White,
    primaryContainer = FinanceAccentSoft,
    onPrimaryContainer = FinanceInkPrimary,
    secondary = FinanceLavenderSecondary,
    onSecondary = Color.White,
    secondaryContainer = FinanceSurfaceSoft,
    onSecondaryContainer = FinanceInkPrimary,
    tertiary = Color(0xFF4F89A8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEAF4F9),
    onTertiaryContainer = Color(0xFF1D4861),
    background = FinanceBgTop,
    onBackground = FinanceInkPrimary,
    surface = FinanceSurfaceLight,
    onSurface = FinanceInkPrimary,
    surfaceVariant = FinanceSurfaceSoft,
    onSurfaceVariant = FinanceInkMuted,
    outline = Color(0xFFD6CCEE),
    outlineVariant = FinanceCardBorder,
    error = Color(0xFFB43C3C),
    errorContainer = FinanceNegativeBg,
    onErrorContainer = Color(0xFF7A2222)
)

/**
 * Isolated pastel lavender/purple Material 3 theme applied ONLY inside the Finance Department.
 * Outside Finance, DECIDELY retains its standard theme untouched.
 */
@Composable
fun FinanceDepartmentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FinanceColorScheme,
        typography = DecidelyTypography,
        shapes = DecidelyShapes,
        content = content
    )
}

/**
 * Soft-3D rounded card with gentle lavender ambient shadow, hairline border,
 * and subtle top sheen for a tactile modern look without harsh contrast.
 */
@Composable
fun Finance3DCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = FinanceSurfaceLight,
    elevation: Dp = 6.dp,
    borderColor: Color = FinanceCardBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = FinanceLavenderPrimary.copy(alpha = 0.14f),
                spotColor = FinanceLavenderPrimary.copy(alpha = 0.16f)
            )
            .clip(shape)
            .then(clickableMod),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.85f),
                            containerColor
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color.White.copy(alpha = 0.7f),
                        start = Offset(24f, 1.5f),
                        end = Offset((size.width - 24f).coerceAtLeast(24f), 1.5f),
                        strokeWidth = 2f
                    )
                },
            content = content
        )
    }
}

@Composable
fun FinancePillBadge(
    text: String,
    bgColor: Color = FinanceAccentSoft,
    textColor: Color = FinanceLavenderPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

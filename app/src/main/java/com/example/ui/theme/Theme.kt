package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

private val DecidelyLightColorScheme = lightColorScheme(
    primary = FintechPrimaryLight,
    onPrimary = FintechOnPrimaryLight,
    primaryContainer = FintechPrimaryContainerLight,
    onPrimaryContainer = FintechOnPrimaryContainerLight,
    secondary = FintechSecondaryLight,
    onSecondary = FintechOnSecondaryLight,
    secondaryContainer = FintechSecondaryContainerLight,
    onSecondaryContainer = FintechOnSecondaryContainerLight,
    tertiary = FintechTertiaryLight,
    onTertiary = FintechOnTertiaryLight,
    tertiaryContainer = FintechTertiaryContainerLight,
    onTertiaryContainer = FintechOnTertiaryContainerLight,
    error = FintechErrorLight,
    errorContainer = FintechErrorContainerLight,
    onErrorContainer = FintechOnErrorContainerLight,
    background = FintechBackgroundLight,
    onBackground = FintechInkPrimaryLight,
    surface = FintechSurfaceLight,
    onSurface = FintechInkPrimaryLight,
    surfaceVariant = FintechSurfaceVariantLight,
    onSurfaceVariant = FintechInkSecondaryLight,
    surfaceContainerLowest = FintechSurfaceLight,
    surfaceContainerLow = FintechBackgroundLight,
    surfaceContainer = FintechSurfaceVariantLight,
    surfaceContainerHigh = FintechSurfaceContainerHighLight,
    outline = FintechOutlineLight,
    outlineVariant = FintechOutlineVariantLight
)

private val DecidelyDarkColorScheme = darkColorScheme(
    primary = ObsidianPrimaryDark,
    onPrimary = ObsidianOnPrimaryDark,
    primaryContainer = ObsidianPrimaryContainerDark,
    onPrimaryContainer = ObsidianOnPrimaryContainerDark,
    secondary = ObsidianSecondaryDark,
    onSecondary = ObsidianOnSecondaryDark,
    secondaryContainer = ObsidianSecondaryContainerDark,
    onSecondaryContainer = ObsidianOnSecondaryContainerDark,
    tertiary = ObsidianTertiaryDark,
    onTertiary = ObsidianOnTertiaryDark,
    tertiaryContainer = ObsidianTertiaryContainerDark,
    onTertiaryContainer = ObsidianOnTertiaryContainerDark,
    error = ObsidianErrorDark,
    errorContainer = ObsidianErrorContainerDark,
    onErrorContainer = ObsidianOnErrorContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = ObsidianInkPrimaryDark,
    surface = ObsidianSurfaceDark,
    onSurface = ObsidianInkPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariantDark,
    onSurfaceVariant = ObsidianInkSecondaryDark,
    surfaceContainerLowest = ObsidianBackgroundDark,
    surfaceContainerLow = ObsidianSurfaceDark,
    surfaceContainer = ObsidianSurfaceVariantDark,
    surfaceContainerHigh = ObsidianSurfaceContainerHighDark,
    outline = ObsidianOutlineDark,
    outlineVariant = ObsidianOutlineVariantDark
)

val DecidelyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DecidelyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    livePalette: LiveAccentPalette? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val base = if (useDark) DecidelyDarkColorScheme else DecidelyLightColorScheme
    val colorScheme = if (livePalette != null) {
        base.copy(
            primary = livePalette.primary,
            primaryContainer = livePalette.primaryContainer,
            onPrimaryContainer = livePalette.onPrimaryContainer,
            secondary = livePalette.secondary,
            secondaryContainer = livePalette.secondaryContainer,
            onSecondaryContainer = livePalette.onSecondaryContainer,
            background = livePalette.bgTop
        )
    } else {
        base
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DecidelyTypography,
        shapes = DecidelyShapes,
        content = content
    )
}

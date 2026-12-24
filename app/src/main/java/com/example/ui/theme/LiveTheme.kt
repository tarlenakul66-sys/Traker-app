package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin

/**
 * Colorful, breathable light & dark accent palettes that shift smoothly
 * based on the active tab or selected category.
 */
data class LiveAccentPalette(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color
)

object LiveThemes {

    private fun light(
        primary: Long,
        primaryContainer: Long,
        onPrimaryContainer: Long,
        secondary: Long,
        secondaryContainer: Long,
        onSecondaryContainer: Long,
        bgTop: Long,
        bgBottom: Long,
        orbA: Long,
        orbB: Long,
        orbC: Long
    ) = LiveAccentPalette(
        primary = Color(primary),
        primaryContainer = Color(primaryContainer),
        onPrimaryContainer = Color(onPrimaryContainer),
        secondary = Color(secondary),
        secondaryContainer = Color(secondaryContainer),
        onSecondaryContainer = Color(onSecondaryContainer),
        bgTop = Color(bgTop),
        bgBottom = Color(bgBottom),
        orbA = Color(orbA),
        orbB = Color(orbB),
        orbC = Color(orbC)
    )

    private fun dark(
        primary: Long,
        primaryContainer: Long,
        onPrimaryContainer: Long,
        secondary: Long,
        secondaryContainer: Long,
        onSecondaryContainer: Long,
        bgTop: Long,
        bgBottom: Long,
        orbA: Long,
        orbB: Long,
        orbC: Long
    ) = LiveAccentPalette(
        primary = Color(primary),
        primaryContainer = Color(primaryContainer),
        onPrimaryContainer = Color(onPrimaryContainer),
        secondary = Color(secondary),
        secondaryContainer = Color(secondaryContainer),
        onSecondaryContainer = Color(onSecondaryContainer),
        bgTop = Color(bgTop),
        bgBottom = Color(bgBottom),
        orbA = Color(orbA),
        orbB = Color(orbB),
        orbC = Color(orbC)
    )

    fun forScreen(tabRoute: String, categoryId: String, useDark: Boolean): LiveAccentPalette {
        val key = if (tabRoute == "guides") {
            val resolved = if (categoryId == "all" || categoryId.isBlank()) "products" else categoryId
            "cat_$resolved"
        } else {
            "tab_$tabRoute"
        }
        return if (useDark) darkFor(key) else lightFor(key)
    }

    private fun lightFor(key: String): LiveAccentPalette = when (key) {
        // Home: Clean White with Royal Blue, Soft Sky & ultra-subtle Light Purple accents
        "tab_home" -> light(
            primary = 0xFF1557B0, primaryContainer = 0xFFEAF3FF, onPrimaryContainer = 0xFF17243A,
            secondary = 0xFF1D7A4C, secondaryContainer = 0xFFEAF7EF, onSecondaryContainer = 0xFF14532D,
            bgTop = 0xFFFFFFFF, bgBottom = 0xFFFBFCFF,
            orbA = 0xFFEAF3FF, orbB = 0xFFF1EDFF, orbC = 0xFFEAF7EF
        )
        // Compare: Royal Blue & Light Purple
        "tab_compare" -> light(
            primary = 0xFF1557B0, primaryContainer = 0xFFEAF3FF, onPrimaryContainer = 0xFF17243A,
            secondary = 0xFF5B4BDB, secondaryContainer = 0xFFF1EDFF, onSecondaryContainer = 0xFF2E2270,
            bgTop = 0xFFFFFFFF, bgBottom = 0xFFF9FBFF,
            orbA = 0xFFEAF3FF, orbB = 0xFFF1EDFF, orbC = 0xFFEAF7EF
        )
        // Calculators: Soft Green & Royal Blue
        "tab_calculators" -> light(
            primary = 0xFF1557B0, primaryContainer = 0xFFEAF3FF, onPrimaryContainer = 0xFF17243A,
            secondary = 0xFF1D7A4C, secondaryContainer = 0xFFEAF7EF, onSecondaryContainer = 0xFF14532D,
            bgTop = 0xFFFFFFFF, bgBottom = 0xFFF8FCF9,
            orbA = 0xFFEAF7EF, orbB = 0xFFEAF3FF, orbC = 0xFFF1EDFF
        )
        // History / Settings: Clean White & Soft Sky
        "tab_history", "tab_profile" -> light(
            primary = 0xFF1557B0, primaryContainer = 0xFFEAF3FF, onPrimaryContainer = 0xFF17243A,
            secondary = 0xFF5B4BDB, secondaryContainer = 0xFFF1EDFF, onSecondaryContainer = 0xFF2E2270,
            bgTop = 0xFFFFFFFF, bgBottom = 0xFFF9FAFE,
            orbA = 0xFFEAF3FF, orbB = 0xFFF1EDFF, orbC = 0xFFEAF7EF
        )
        // Category 1: Products — Bright Ocean Blue & Cyan
        "cat_products" -> light(
            primary = 0xFF0284C7, primaryContainer = 0xFFE0F2FE, onPrimaryContainer = 0xFF0C4A6E,
            secondary = 0xFF0D9488, secondaryContainer = 0xFFCCFBF1, onSecondaryContainer = 0xFF115E59,
            bgTop = 0xFFE6F6FF, bgBottom = 0xFFEAFDF9,
            orbA = 0xFFBAE6FD, orbB = 0xFF99F6E4, orbC = 0xFFDDD6FE
        )
        // Category 2: Money — Vivid Emerald & Soft Mint
        "cat_money" -> light(
            primary = 0xFF047857, primaryContainer = 0xFFD1FAE5, onPrimaryContainer = 0xFF064E3B,
            secondary = 0xFF65A30D, secondaryContainer = 0xFFECFCCB, onSecondaryContainer = 0xFF3F6212,
            bgTop = 0xFFE6FBF0, bgBottom = 0xFFF6FDE8,
            orbA = 0xFFA7F3D0, orbB = 0xFFD9F99D, orbC = 0xFFBAE6FD
        )
        // Category 3: Vehicles — Electric Royal Blue & Cyan
        "cat_vehicles" -> light(
            primary = 0xFF1D4ED8, primaryContainer = 0xFFDBEAFE, onPrimaryContainer = 0xFF1E3A8A,
            secondary = 0xFF0891B2, secondaryContainer = 0xFFCFFAFE, onSecondaryContainer = 0xFF155E75,
            bgTop = 0xFFEAF2FF, bgBottom = 0xFFE6FAFF,
            orbA = 0xFFBFDBFE, orbB = 0xFFA5F3FC, orbC = 0xFFC7D2FE
        )
        // Category 4: Solar — Bright Sky Cyan & Fresh Emerald
        "cat_solar" -> light(
            primary = 0xFF0284C7, primaryContainer = 0xFFE0F2FE, onPrimaryContainer = 0xFF0C4A6E,
            secondary = 0xFF059669, secondaryContainer = 0xFFD1FAE5, onSecondaryContainer = 0xFF065F46,
            bgTop = 0xFFE6F6FF, bgBottom = 0xFFE8FCF3,
            orbA = 0xFFBAE6FD, orbB = 0xFFA7F3D0, orbC = 0xFF99F6E4
        )
        // Category 5: Home — Soft Berry Rose & Lavender
        "cat_home" -> light(
            primary = 0xFFBE185D, primaryContainer = 0xFFFCE7F3, onPrimaryContainer = 0xFF831843,
            secondary = 0xFF7C3AED, secondaryContainer = 0xFFEDE9FE, onSecondaryContainer = 0xFF4C1D95,
            bgTop = 0xFFFFEEF5, bgBottom = 0xFFF3EEFF,
            orbA = 0xFFFBCFE8, orbB = 0xFFDDD6FE, orbC = 0xFFBAE6FD
        )
        // Category 6: Technology — Electric Violet & Cyan
        "cat_technology" -> light(
            primary = 0xFF7C3AED, primaryContainer = 0xFFEDE9FE, onPrimaryContainer = 0xFF4C1D95,
            secondary = 0xFF0891B2, secondaryContainer = 0xFFCFFAFE, onSecondaryContainer = 0xFF155E75,
            bgTop = 0xFFF3EEFF, bgBottom = 0xFFE7FBFF,
            orbA = 0xFFDDD6FE, orbB = 0xFFA5F3FC, orbC = 0xFFFBCFE8
        )
        // Category 7: Lifestyle — Tropical Turquoise & Sky
        "cat_lifestyle" -> light(
            primary = 0xFF0D9488, primaryContainer = 0xFFCCFBF1, onPrimaryContainer = 0xFF115E59,
            secondary = 0xFF2563EB, secondaryContainer = 0xFFDBEAFE, onSecondaryContainer = 0xFF1E3A8A,
            bgTop = 0xFFE6FCF8, bgBottom = 0xFFEEF6FF,
            orbA = 0xFF99F6E4, orbB = 0xFFBFDBFE, orbC = 0xFFFECDD3
        )
        // Category 8: Education — Royal Periwinkle & Lilac
        "cat_education" -> light(
            primary = 0xFF4338CA, primaryContainer = 0xFFE0E7FF, onPrimaryContainer = 0xFF312E81,
            secondary = 0xFF0284C7, secondaryContainer = 0xFFE0F2FE, onSecondaryContainer = 0xFF0C4A6E,
            bgTop = 0xFFEEF1FF, bgBottom = 0xFFF2EEFF,
            orbA = 0xFFC7D2FE, orbB = 0xFFDDD6FE, orbC = 0xFFA7F3D0
        )
        // Category 9: Business — Crisp Teal & Cobalt Blue
        "cat_business" -> light(
            primary = 0xFF0F766E, primaryContainer = 0xFFCCFBF1, onPrimaryContainer = 0xFF134E4A,
            secondary = 0xFF2563EB, secondaryContainer = 0xFFDBEAFE, onSecondaryContainer = 0xFF1E3A8A,
            bgTop = 0xFFE8FAF7, bgBottom = 0xFFEEF4FF,
            orbA = 0xFF99F6E4, orbB = 0xFFBFDBFE, orbC = 0xFFDDD6FE
        )
        else -> light(
            primary = 0xFF1D4ED8, primaryContainer = 0xFFDBEAFE, onPrimaryContainer = 0xFF1E3A8A,
            secondary = 0xFF0D9488, secondaryContainer = 0xFFCCFBF1, onSecondaryContainer = 0xFF115E59,
            bgTop = 0xFFEAF4FF, bgBottom = 0xFFF1FDF9,
            orbA = 0xFFBFDBFE, orbB = 0xFF99F6E4, orbC = 0xFFE0E7FF
        )
    }

    private fun darkFor(key: String): LiveAccentPalette = when (key) {
        "tab_home" -> dark(
            0xFF60A5FA, 0xFF172554, 0xFFDBEAFE, 0xFF2DD4BF, 0xFF134E4A, 0xFFCCFBF1,
            0xFF091124, 0xFF081A1E, 0xFF1E3A8A, 0xFF0F766E, 0xFF312E81
        )
        "tab_compare" -> dark(
            0xFF818CF8, 0xFF1E1B4B, 0xFFE0E7FF, 0xFFC084FC, 0xFF3B0764, 0xFFF3E8FF,
            0xFF0C0E24, 0xFF170B28, 0xFF3730A3, 0xFF6B21A8, 0xFF0369A1
        )
        "tab_calculators" -> dark(
            0xFF34D399, 0xFF064E3B, 0xFFD1FAE5, 0xFF38BDF8, 0xFF0C4A6E, 0xFFE0F2FE,
            0xFF071A15, 0xFF071724, 0xFF047857, 0xFF0369A1, 0xFF365314
        )
        "tab_profile" -> dark(
            0xFFF472B6, 0xFF500724, 0xFFFCE7F3, 0xFF818CF8, 0xFF1E1B4B, 0xFFE0E7FF,
            0xFF1D0B18, 0xFF0E1026, 0xFF9D174D, 0xFF3730A3, 0xFF0369A1
        )
        "cat_home" -> dark(
            0xFFF472B6, 0xFF500724, 0xFFFCE7F3, 0xFFA78BFA, 0xFF2E1065, 0xFFEDE9FE,
            0xFF1F0B1A, 0xFF130B26, 0xFF9D174D, 0xFF6B21A8, 0xFF0369A1
        )
        "cat_vehicles" -> dark(
            0xFF60A5FA, 0xFF172554, 0xFFDBEAFE, 0xFF22D3EE, 0xFF164E63, 0xFFCFFAFE,
            0xFF081226, 0xFF071A24, 0xFF1D4ED8, 0xFF0E7490, 0xFF3730A3
        )
        "cat_solar" -> dark(
            0xFF38BDF8, 0xFF0C4A6E, 0xFFE0F2FE, 0xFF34D399, 0xFF064E3B, 0xFFD1FAE5,
            0xFF071826, 0xFF071A15, 0xFF0369A1, 0xFF047857, 0xFF0F766E
        )
        "cat_technology" -> dark(
            0xFFA78BFA, 0xFF2E1065, 0xFFEDE9FE, 0xFF22D3EE, 0xFF164E63, 0xFFCFFAFE,
            0xFF130B26, 0xFF071A22, 0xFF5B21B6, 0xFF0E7490, 0xFF9D174D
        )
        "cat_money" -> dark(
            0xFF34D399, 0xFF064E3B, 0xFFD1FAE5, 0xFFA3E635, 0xFF1A2E05, 0xFFECFCCB,
            0xFF071B14, 0xFF121C09, 0xFF047857, 0xFF4D7C0F, 0xFF0369A1
        )
        "cat_lifestyle" -> dark(
            0xFF2DD4BF, 0xFF134E4A, 0xFFCCFBF1, 0xFF60A5FA, 0xFF172554, 0xFFDBEAFE,
            0xFF061B1A, 0xFF091225, 0xFF0F766E, 0xFF1D4ED8, 0xFF9F1239
        )
        "cat_education" -> dark(
            0xFF818CF8, 0xFF1E1B4B, 0xFFE0E7FF, 0xFF38BDF8, 0xFF0C4A6E, 0xFFE0F2FE,
            0xFF0C0F26, 0xFF0E0B24, 0xFF3730A3, 0xFF0369A1, 0xFF047857
        )
        "cat_business" -> dark(
            0xFF2DD4BF, 0xFF134E4A, 0xFFCCFBF1, 0xFF60A5FA, 0xFF172554, 0xFFDBEAFE,
            0xFF071A19, 0xFF091326, 0xFF0F766E, 0xFF1D4ED8, 0xFF5B21B6
        )
        "cat_products" -> dark(
            0xFF38BDF8, 0xFF0C4A6E, 0xFFE0F2FE, 0xFF2DD4BF, 0xFF134E4A, 0xFFCCFBF1,
            0xFF071625, 0xFF071A1A, 0xFF0369A1, 0xFF0F766E, 0xFF4C1D95
        )
        else -> dark(
            0xFF60A5FA, 0xFF172554, 0xFFDBEAFE, 0xFF2DD4BF, 0xFF134E4A, 0xFFCCFBF1,
            0xFF091124, 0xFF081A1E, 0xFF1E3A8A, 0xFF0F766E, 0xFF312E81
        )
    }
}

@Composable
fun rememberAnimatedLivePalette(palette: LiveAccentPalette): LiveAccentPalette {
    val spec = tween<Color>(durationMillis = 520)
    val primary by animateColorAsState(palette.primary, spec, label = "live_primary")
    val primaryContainer by animateColorAsState(palette.primaryContainer, spec, label = "live_pc")
    val onPrimaryContainer by animateColorAsState(palette.onPrimaryContainer, spec, label = "live_opc")
    val secondary by animateColorAsState(palette.secondary, spec, label = "live_secondary")
    val secondaryContainer by animateColorAsState(palette.secondaryContainer, spec, label = "live_sc")
    val onSecondaryContainer by animateColorAsState(palette.onSecondaryContainer, spec, label = "live_osc")
    val bgTop by animateColorAsState(palette.bgTop, spec, label = "live_bgTop")
    val bgBottom by animateColorAsState(palette.bgBottom, spec, label = "live_bgBottom")
    val orbA by animateColorAsState(palette.orbA, spec, label = "live_orbA")
    val orbB by animateColorAsState(palette.orbB, spec, label = "live_orbB")
    val orbC by animateColorAsState(palette.orbC, spec, label = "live_orbC")
    return LiveAccentPalette(
        primary, primaryContainer, onPrimaryContainer,
        secondary, secondaryContainer, onSecondaryContainer,
        bgTop, bgBottom, orbA, orbB, orbC
    )
}

/**
 * Ambient animated colorful light/dark backdrop drawn with soft floating radial gradients.
 */
@Composable
fun LiveThemeBackdrop(
    palette: LiveAccentPalette,
    useDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "live_theme_motion")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "live_phase"
    )
    val orbAlpha = if (useDark) 0.22f else 0.28f

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgBottom)
                )
            )
            val w = size.width
            val h = size.height

            val centerA = Offset(
                x = w * (0.18f + 0.14f * cos(phase)),
                y = h * (0.14f + 0.08f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbA.copy(alpha = orbAlpha), Color.Transparent),
                    center = centerA,
                    radius = w * 0.72f
                ),
                center = centerA,
                radius = w * 0.72f
            )

            val centerB = Offset(
                x = w * (0.86f - 0.12f * sin(phase * 0.8f)),
                y = h * (0.42f + 0.10f * cos(phase * 0.9f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbB.copy(alpha = orbAlpha * 0.9f), Color.Transparent),
                    center = centerB,
                    radius = w * 0.68f
                ),
                center = centerB,
                radius = w * 0.68f
            )

            val centerC = Offset(
                x = w * (0.35f + 0.18f * sin(phase * 0.6f + 1.2f)),
                y = h * (0.88f - 0.08f * cos(phase * 0.7f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbC.copy(alpha = orbAlpha * 0.75f), Color.Transparent),
                    center = centerC,
                    radius = w * 0.65f
                ),
                center = centerC,
                radius = w * 0.65f
            )
        }
        content()
    }
}

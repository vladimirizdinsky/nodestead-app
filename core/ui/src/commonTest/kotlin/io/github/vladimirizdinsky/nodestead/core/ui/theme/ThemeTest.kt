package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Every Material role and every extra color comes from the palette;
 * only `onError` and `scrim` keep the neutral Material defaults.
 */
class ThemeTest {
    @Test
    fun lightSchemeUsesThePalette() {
        assertEquals(Color(0xFF4F46E5), LightColors.primary, "primary")
        assertEquals(Color(0xFFFFFFFF), LightColors.onPrimary, "onPrimary")
        assertEquals(Color(0xFFE3E1FC), LightColors.primaryContainer, "primaryContainer")
        assertEquals(Color(0xFF2B238F), LightColors.onPrimaryContainer, "onPrimaryContainer")
        assertEquals(Color(0xFF4F46E5), LightColors.secondary, "secondary")
        assertEquals(Color(0xFFFFFFFF), LightColors.onSecondary, "onSecondary")
        assertEquals(Color(0xFFE3E1FC), LightColors.secondaryContainer, "secondaryContainer")
        assertEquals(Color(0xFF2B238F), LightColors.onSecondaryContainer, "onSecondaryContainer")
        assertEquals(Color(0xFF4F46E5), LightColors.tertiary, "tertiary")
        assertEquals(Color(0xFFFFFFFF), LightColors.onTertiary, "onTertiary")
        assertEquals(Color(0xFFE3E1FC), LightColors.tertiaryContainer, "tertiaryContainer")
        assertEquals(Color(0xFF2B238F), LightColors.onTertiaryContainer, "onTertiaryContainer")
        assertEquals(Color(0xFFA9A4FA), LightColors.inversePrimary, "inversePrimary")
        assertEquals(Color(0xFF4F46E5), LightColors.surfaceTint, "surfaceTint")
        assertEquals(Color(0xFFF6F6FB), LightColors.background, "background")
        assertEquals(Color(0xFF16152B), LightColors.onBackground, "onBackground")
        assertEquals(Color(0xFFFFFFFF), LightColors.surface, "surface")
        assertEquals(Color(0xFF16152B), LightColors.onSurface, "onSurface")
        assertEquals(Color(0xFFEFEEFA), LightColors.surfaceVariant, "surfaceVariant")
        assertEquals(Color(0xFF4A4963), LightColors.onSurfaceVariant, "onSurfaceVariant")
        assertEquals(Color(0xFF16152B), LightColors.inverseSurface, "inverseSurface")
        assertEquals(Color(0xFFFFFFFF), LightColors.inverseOnSurface, "inverseOnSurface")
        assertEquals(Color(0xFFB3261E), LightColors.error, "error")
        assertEquals(Color(0xFFF9DEDC), LightColors.errorContainer, "errorContainer")
        assertEquals(Color(0xFF410E0B), LightColors.onErrorContainer, "onErrorContainer")
        assertEquals(Color(0xFFC9C8E0), LightColors.outline, "outline")
        assertEquals(Color(0xFFE4E3F2), LightColors.outlineVariant, "outlineVariant")
        assertEquals(Color(0xFFFFFFFF), LightColors.surfaceBright, "surfaceBright")
        assertEquals(Color(0xFFF6F6FB), LightColors.surfaceDim, "surfaceDim")
        assertEquals(Color(0xFFFFFFFF), LightColors.surfaceContainerLowest, "surfaceContainerLowest")
        assertEquals(Color(0xFFFFFFFF), LightColors.surfaceContainerLow, "surfaceContainerLow")
        assertEquals(Color(0xFFFFFFFF), LightColors.surfaceContainer, "surfaceContainer")
        assertEquals(Color(0xFFEFEEFA), LightColors.surfaceContainerHigh, "surfaceContainerHigh")
        assertEquals(Color(0xFFEFEEFA), LightColors.surfaceContainerHighest, "surfaceContainerHighest")
        assertEquals(Color(0xFFE3E1FC), LightColors.primaryFixed, "primaryFixed")
        assertEquals(Color(0xFFA9A4FA), LightColors.primaryFixedDim, "primaryFixedDim")
        assertEquals(Color(0xFF2B238F), LightColors.onPrimaryFixed, "onPrimaryFixed")
        assertEquals(Color(0xFF4338CA), LightColors.onPrimaryFixedVariant, "onPrimaryFixedVariant")
        assertEquals(Color(0xFFE3E1FC), LightColors.secondaryFixed, "secondaryFixed")
        assertEquals(Color(0xFFA9A4FA), LightColors.secondaryFixedDim, "secondaryFixedDim")
        assertEquals(Color(0xFF2B238F), LightColors.onSecondaryFixed, "onSecondaryFixed")
        assertEquals(Color(0xFF4338CA), LightColors.onSecondaryFixedVariant, "onSecondaryFixedVariant")
        assertEquals(Color(0xFFE3E1FC), LightColors.tertiaryFixed, "tertiaryFixed")
        assertEquals(Color(0xFFA9A4FA), LightColors.tertiaryFixedDim, "tertiaryFixedDim")
        assertEquals(Color(0xFF2B238F), LightColors.onTertiaryFixed, "onTertiaryFixed")
        assertEquals(Color(0xFF4338CA), LightColors.onTertiaryFixedVariant, "onTertiaryFixedVariant")
    }

    @Test
    fun darkSchemeUsesThePalette() {
        assertEquals(Color(0xFF5B52EB), DarkColors.primary, "primary")
        assertEquals(Color(0xFFFFFFFF), DarkColors.onPrimary, "onPrimary")
        assertEquals(Color(0xFF2E2A6B), DarkColors.primaryContainer, "primaryContainer")
        assertEquals(Color(0xFFE0DEFF), DarkColors.onPrimaryContainer, "onPrimaryContainer")
        assertEquals(Color(0xFF5B52EB), DarkColors.secondary, "secondary")
        assertEquals(Color(0xFFFFFFFF), DarkColors.onSecondary, "onSecondary")
        assertEquals(Color(0xFF2E2A6B), DarkColors.secondaryContainer, "secondaryContainer")
        assertEquals(Color(0xFFE0DEFF), DarkColors.onSecondaryContainer, "onSecondaryContainer")
        assertEquals(Color(0xFF5B52EB), DarkColors.tertiary, "tertiary")
        assertEquals(Color(0xFFFFFFFF), DarkColors.onTertiary, "onTertiary")
        assertEquals(Color(0xFF2E2A6B), DarkColors.tertiaryContainer, "tertiaryContainer")
        assertEquals(Color(0xFFE0DEFF), DarkColors.onTertiaryContainer, "onTertiaryContainer")
        assertEquals(Color(0xFF4338CA), DarkColors.inversePrimary, "inversePrimary")
        assertEquals(Color(0xFF5B52EB), DarkColors.surfaceTint, "surfaceTint")
        assertEquals(Color(0xFF15151F), DarkColors.background, "background")
        assertEquals(Color(0xFFE6E5F2), DarkColors.onBackground, "onBackground")
        assertEquals(Color(0xFF1F1F2C), DarkColors.surface, "surface")
        assertEquals(Color(0xFFE6E5F2), DarkColors.onSurface, "onSurface")
        assertEquals(Color(0xFF252436), DarkColors.surfaceVariant, "surfaceVariant")
        assertEquals(Color(0xFFB5B4CA), DarkColors.onSurfaceVariant, "onSurfaceVariant")
        assertEquals(Color(0xFFE6E5F2), DarkColors.inverseSurface, "inverseSurface")
        assertEquals(Color(0xFF1F1F2C), DarkColors.inverseOnSurface, "inverseOnSurface")
        assertEquals(Color(0xFFF2B8B5), DarkColors.error, "error")
        assertEquals(Color(0xFF8C1D18), DarkColors.errorContainer, "errorContainer")
        assertEquals(Color(0xFFF9DEDC), DarkColors.onErrorContainer, "onErrorContainer")
        assertEquals(Color(0xFF423F5C), DarkColors.outline, "outline")
        assertEquals(Color(0xFF2D2C40), DarkColors.outlineVariant, "outlineVariant")
        assertEquals(Color(0xFF252436), DarkColors.surfaceBright, "surfaceBright")
        assertEquals(Color(0xFF15151F), DarkColors.surfaceDim, "surfaceDim")
        assertEquals(Color(0xFF15151F), DarkColors.surfaceContainerLowest, "surfaceContainerLowest")
        assertEquals(Color(0xFF1B1B27), DarkColors.surfaceContainerLow, "surfaceContainerLow")
        assertEquals(Color(0xFF1B1B27), DarkColors.surfaceContainer, "surfaceContainer")
        assertEquals(Color(0xFF252436), DarkColors.surfaceContainerHigh, "surfaceContainerHigh")
        assertEquals(Color(0xFF252436), DarkColors.surfaceContainerHighest, "surfaceContainerHighest")
        assertEquals(Color(0xFFE3E1FC), DarkColors.primaryFixed, "primaryFixed")
        assertEquals(Color(0xFFA9A4FA), DarkColors.primaryFixedDim, "primaryFixedDim")
        assertEquals(Color(0xFF2B238F), DarkColors.onPrimaryFixed, "onPrimaryFixed")
        assertEquals(Color(0xFF4338CA), DarkColors.onPrimaryFixedVariant, "onPrimaryFixedVariant")
        assertEquals(Color(0xFFE3E1FC), DarkColors.secondaryFixed, "secondaryFixed")
        assertEquals(Color(0xFFA9A4FA), DarkColors.secondaryFixedDim, "secondaryFixedDim")
        assertEquals(Color(0xFF2B238F), DarkColors.onSecondaryFixed, "onSecondaryFixed")
        assertEquals(Color(0xFF4338CA), DarkColors.onSecondaryFixedVariant, "onSecondaryFixedVariant")
        assertEquals(Color(0xFFE3E1FC), DarkColors.tertiaryFixed, "tertiaryFixed")
        assertEquals(Color(0xFFA9A4FA), DarkColors.tertiaryFixedDim, "tertiaryFixedDim")
        assertEquals(Color(0xFF2B238F), DarkColors.onTertiaryFixed, "onTertiaryFixed")
        assertEquals(Color(0xFF4338CA), DarkColors.onTertiaryFixedVariant, "onTertiaryFixedVariant")
    }

    @Test
    fun lightExtraColorsUseThePalette() {
        assertEquals(
            NodesteadColors(
                topBar = Color(0xFF4F46E5),
                onTopBar = Color(0xFFFFFFFF),
                primaryText = Color(0xFF4338CA),
                avatarBackground = Color(0xFFEEEDFA),
                inputBorder = Color(0xFF7A7994),
                disabledButton = Color(0xFFECEBF5),
                onDisabledButton = Color(0xFF6F6E87),
            ),
            LightExtraColors,
        )
    }

    @Test
    fun darkExtraColorsUseThePalette() {
        assertEquals(
            NodesteadColors(
                topBar = Color(0xFF29255F),
                onTopBar = Color(0xFFFFFFFF),
                primaryText = Color(0xFFA9A4FA),
                avatarBackground = Color(0xFF242336),
                inputBorder = Color(0xFF8D8CA6),
                disabledButton = Color(0xFF262536),
                onDisabledButton = Color(0xFF77768F),
            ),
            DarkExtraColors,
        )
    }

    @Test
    fun lightAndDarkBackgroundsDiffer() {
        assertNotEquals(LightColors.background, DarkColors.background)
    }
}

package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ThemeTest {
    @Test
    fun lightSchemeUsesThePalette() {
        assertEquals(Color(0xFFF6F6FB), LightColors.background)
        assertEquals(Color(0xFFFFFFFF), LightColors.surface)
        assertEquals(Color(0xFF16152B), LightColors.onBackground)
        assertEquals(Color(0xFF16152B), LightColors.onSurface)
        assertEquals(Color(0xFF4A4963), LightColors.onSurfaceVariant)
        assertEquals(Color(0xFFC9C8E0), LightColors.outline)
        assertEquals(Color(0xFFE4E3F2), LightColors.outlineVariant)
        assertEquals(Color(0xFF4F46E5), LightColors.primary)
        assertEquals(Color(0xFFFFFFFF), LightColors.onPrimary)
        assertEquals(Color(0xFFE3E1FC), LightColors.primaryContainer)
        assertEquals(Color(0xFF2B238F), LightColors.onPrimaryContainer)
        assertEquals(Color(0xFFEFEEFA), LightColors.surfaceContainerHigh)
        assertEquals(Color(0xFFFFFFFF), LightColors.surfaceContainer)
        assertEquals(Color(0xFFB3261E), LightColors.error)
        assertEquals(Color(0xFFF9DEDC), LightColors.errorContainer)
        assertEquals(Color(0xFF410E0B), LightColors.onErrorContainer)
    }

    @Test
    fun darkSchemeUsesThePalette() {
        assertEquals(Color(0xFF15151F), DarkColors.background)
        assertEquals(Color(0xFF1F1F2C), DarkColors.surface)
        assertEquals(Color(0xFFE6E5F2), DarkColors.onBackground)
        assertEquals(Color(0xFFE6E5F2), DarkColors.onSurface)
        assertEquals(Color(0xFFB5B4CA), DarkColors.onSurfaceVariant)
        assertEquals(Color(0xFF423F5C), DarkColors.outline)
        assertEquals(Color(0xFF2D2C40), DarkColors.outlineVariant)
        assertEquals(Color(0xFF5B52EB), DarkColors.primary)
        assertEquals(Color(0xFFFFFFFF), DarkColors.onPrimary)
        assertEquals(Color(0xFF2E2A6B), DarkColors.primaryContainer)
        assertEquals(Color(0xFFE0DEFF), DarkColors.onPrimaryContainer)
        assertEquals(Color(0xFF252436), DarkColors.surfaceContainerHigh)
        assertEquals(Color(0xFF1B1B27), DarkColors.surfaceContainer)
        assertEquals(Color(0xFFF2B8B5), DarkColors.error)
        assertEquals(Color(0xFF8C1D18), DarkColors.errorContainer)
        assertEquals(Color(0xFFF9DEDC), DarkColors.onErrorContainer)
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

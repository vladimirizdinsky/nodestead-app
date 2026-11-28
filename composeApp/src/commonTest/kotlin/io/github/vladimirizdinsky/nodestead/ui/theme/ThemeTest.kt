package io.github.vladimirizdinsky.nodestead.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ThemeTest {
    @Test
    fun lightSchemeUsesColorTokens() {
        assertEquals(ColorTokens.Primary, LightColors.primary)
        assertEquals(ColorTokens.BackgroundLight, LightColors.background)
    }

    @Test
    fun darkSchemeUsesColorTokens() {
        assertEquals(ColorTokens.PrimaryDark, DarkColors.primary)
        assertEquals(ColorTokens.BackgroundDark, DarkColors.background)
    }

    @Test
    fun lightAndDarkBackgroundsDiffer() {
        assertNotEquals(LightColors.background, DarkColors.background)
    }
}

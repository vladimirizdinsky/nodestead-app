package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

/** Text on its background has a contrast of at least 4.5:1 (WCAG AA); the disabled button is excluded. */
class ContrastTest {
    @Test
    fun lightTextPairsHaveEnoughContrast() = assertContrast(textPairs(LightColors, LightExtraColors))

    @Test
    fun darkTextPairsHaveEnoughContrast() = assertContrast(textPairs(DarkColors, DarkExtraColors))

    @Test
    fun contrastRatioOfBlackOnWhiteIs21() {
        assertTrue(contrastRatio(Color.Black, Color.White) in 20.9..21.1)
    }

    private fun textPairs(scheme: ColorScheme, extra: NodesteadColors): Map<String, Pair<Color, Color>> = mapOf(
        "onBackground / background" to (scheme.onBackground to scheme.background),
        "onSurface / surface" to (scheme.onSurface to scheme.surface),
        "onSurfaceVariant / background" to (scheme.onSurfaceVariant to scheme.background),
        "onSurfaceVariant / surface" to (scheme.onSurfaceVariant to scheme.surface),
        "onPrimary / primary" to (scheme.onPrimary to scheme.primary),
        "primaryText / background" to (extra.primaryText to scheme.background),
        "primaryText / surface" to (extra.primaryText to scheme.surface),
        "onPrimaryContainer / primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
        "onSurface / avatarBackground" to (scheme.onSurface to extra.avatarBackground),
        "onSurface / dialog" to (scheme.onSurface to scheme.surfaceContainerHigh),
        "onSurfaceVariant / dialog" to (scheme.onSurfaceVariant to scheme.surfaceContainerHigh),
        "onSurface / navigationBar" to (scheme.onSurface to scheme.surfaceContainer),
        "onSurfaceVariant / navigationBar" to (scheme.onSurfaceVariant to scheme.surfaceContainer),
        "onTopBar / topBar" to (extra.onTopBar to extra.topBar),
        "error / background" to (scheme.error to scheme.background),
        "error / surface" to (scheme.error to scheme.surface),
        "onErrorContainer / errorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
    )

    private fun assertContrast(pairs: Map<String, Pair<Color, Color>>) {
        val failing = pairs.mapValues { (_, colors) -> contrastRatio(colors.first, colors.second) }
            .filterValues { it < MIN_TEXT_CONTRAST }
        assertTrue(failing.isEmpty(), "Contrast below $MIN_TEXT_CONTRAST:1: $failing")
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val lighter = maxOf(foreground.luminance(), background.luminance())
        val darker = minOf(foreground.luminance(), background.luminance())
        return (lighter + 0.05) / (darker + 0.05)
    }

    private companion object {
        const val MIN_TEXT_CONTRAST = 4.5
    }
}

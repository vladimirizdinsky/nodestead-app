package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

/**
 * Light Material scheme of the Nodestead palette. The dialog color is `surfaceContainerHigh` (used by dialogs),
 * the navigation bar color is `surfaceContainer` (used by `NavigationBar`).
 */
internal val LightColors: ColorScheme = lightColorScheme(
    primary = ColorTokens.PrimaryLight,
    onPrimary = ColorTokens.OnPrimaryLight,
    primaryContainer = ColorTokens.PrimaryContainerLight,
    onPrimaryContainer = ColorTokens.OnPrimaryContainerLight,
    background = ColorTokens.BackgroundLight,
    onBackground = ColorTokens.OnSurfaceLight,
    surface = ColorTokens.SurfaceLight,
    onSurface = ColorTokens.OnSurfaceLight,
    onSurfaceVariant = ColorTokens.OnSurfaceVariantLight,
    surfaceContainer = ColorTokens.NavigationBarLight,
    surfaceContainerHigh = ColorTokens.DialogLight,
    outline = ColorTokens.OutlineLight,
    outlineVariant = ColorTokens.OutlineVariantLight,
    error = ColorTokens.ErrorLight,
    errorContainer = ColorTokens.ErrorContainerLight,
    onErrorContainer = ColorTokens.OnErrorContainerLight,
)

/** Dark Material scheme of the Nodestead palette; same role mapping as [LightColors]. */
internal val DarkColors: ColorScheme = darkColorScheme(
    primary = ColorTokens.PrimaryDark,
    onPrimary = ColorTokens.OnPrimaryDark,
    primaryContainer = ColorTokens.PrimaryContainerDark,
    onPrimaryContainer = ColorTokens.OnPrimaryContainerDark,
    background = ColorTokens.BackgroundDark,
    onBackground = ColorTokens.OnSurfaceDark,
    surface = ColorTokens.SurfaceDark,
    onSurface = ColorTokens.OnSurfaceDark,
    onSurfaceVariant = ColorTokens.OnSurfaceVariantDark,
    surfaceContainer = ColorTokens.NavigationBarDark,
    surfaceContainerHigh = ColorTokens.DialogDark,
    outline = ColorTokens.OutlineDark,
    outlineVariant = ColorTokens.OutlineVariantDark,
    error = ColorTokens.ErrorDark,
    errorContainer = ColorTokens.ErrorContainerDark,
    onErrorContainer = ColorTokens.OnErrorContainerDark,
)

internal val NodesteadTypography: Typography = Typography()

internal val NodesteadShapes: Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

/** The Nodestead theme: Material color scheme, typography and shapes plus the [NodesteadColors]. No dynamic color. */
@Composable
fun NodesteadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNodesteadColors provides if (darkTheme) DarkExtraColors else LightExtraColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = NodesteadTypography,
            shapes = NodesteadShapes,
            content = content,
        )
    }
}

/** Access to the theme values that Material has no role for. */
object NodesteadTheme {
    /** The extra colors of the current theme. */
    val colors: NodesteadColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNodesteadColors.current
}

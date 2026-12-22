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
 * Light Material scheme of the Nodestead palette. Every role is set, so no Material default (purple) is left:
 * - `secondary*` / `tertiary*` repeat the primary colors (selected `FilterChip`, `NavigationBar` indicator);
 * - the dialog color is `surfaceContainerHigh` / `surfaceContainerHighest` / `surfaceVariant`, the navigation bar
 *   color is `surfaceContainer`;
 * - `inverse*` (snackbar, QR code on a dark theme) use the text and surface colors swapped, `inversePrimary` the
 *   primary text color of the other theme;
 * - the `*Fixed` roles are the same in both themes (light primary container, dark primary text).
 * `onError` and `scrim` keep the neutral Material defaults (white, black).
 */
internal val LightColors: ColorScheme = lightColorScheme(
    primary = ColorTokens.PrimaryLight,
    onPrimary = ColorTokens.OnPrimaryLight,
    primaryContainer = ColorTokens.PrimaryContainerLight,
    onPrimaryContainer = ColorTokens.OnPrimaryContainerLight,
    secondary = ColorTokens.PrimaryLight,
    onSecondary = ColorTokens.OnPrimaryLight,
    secondaryContainer = ColorTokens.PrimaryContainerLight,
    onSecondaryContainer = ColorTokens.OnPrimaryContainerLight,
    tertiary = ColorTokens.PrimaryLight,
    onTertiary = ColorTokens.OnPrimaryLight,
    tertiaryContainer = ColorTokens.PrimaryContainerLight,
    onTertiaryContainer = ColorTokens.OnPrimaryContainerLight,
    inversePrimary = ColorTokens.PrimaryTextDark,
    surfaceTint = ColorTokens.PrimaryLight,
    background = ColorTokens.BackgroundLight,
    onBackground = ColorTokens.OnSurfaceLight,
    surface = ColorTokens.SurfaceLight,
    onSurface = ColorTokens.OnSurfaceLight,
    surfaceVariant = ColorTokens.DialogLight,
    onSurfaceVariant = ColorTokens.OnSurfaceVariantLight,
    inverseSurface = ColorTokens.OnSurfaceLight,
    inverseOnSurface = ColorTokens.SurfaceLight,
    error = ColorTokens.ErrorLight,
    errorContainer = ColorTokens.ErrorContainerLight,
    onErrorContainer = ColorTokens.OnErrorContainerLight,
    outline = ColorTokens.OutlineLight,
    outlineVariant = ColorTokens.OutlineVariantLight,
    surfaceBright = ColorTokens.SurfaceLight,
    surfaceDim = ColorTokens.BackgroundLight,
    surfaceContainerLowest = ColorTokens.SurfaceLight,
    surfaceContainerLow = ColorTokens.SurfaceLight,
    surfaceContainer = ColorTokens.NavigationBarLight,
    surfaceContainerHigh = ColorTokens.DialogLight,
    surfaceContainerHighest = ColorTokens.DialogLight,
    primaryFixed = ColorTokens.PrimaryContainerLight,
    primaryFixedDim = ColorTokens.PrimaryTextDark,
    onPrimaryFixed = ColorTokens.OnPrimaryContainerLight,
    onPrimaryFixedVariant = ColorTokens.PrimaryTextLight,
    secondaryFixed = ColorTokens.PrimaryContainerLight,
    secondaryFixedDim = ColorTokens.PrimaryTextDark,
    onSecondaryFixed = ColorTokens.OnPrimaryContainerLight,
    onSecondaryFixedVariant = ColorTokens.PrimaryTextLight,
    tertiaryFixed = ColorTokens.PrimaryContainerLight,
    tertiaryFixedDim = ColorTokens.PrimaryTextDark,
    onTertiaryFixed = ColorTokens.OnPrimaryContainerLight,
    onTertiaryFixedVariant = ColorTokens.PrimaryTextLight,
)

/** Dark Material scheme of the Nodestead palette; same role mapping as [LightColors]. */
internal val DarkColors: ColorScheme = darkColorScheme(
    primary = ColorTokens.PrimaryDark,
    onPrimary = ColorTokens.OnPrimaryDark,
    primaryContainer = ColorTokens.PrimaryContainerDark,
    onPrimaryContainer = ColorTokens.OnPrimaryContainerDark,
    secondary = ColorTokens.PrimaryDark,
    onSecondary = ColorTokens.OnPrimaryDark,
    secondaryContainer = ColorTokens.PrimaryContainerDark,
    onSecondaryContainer = ColorTokens.OnPrimaryContainerDark,
    tertiary = ColorTokens.PrimaryDark,
    onTertiary = ColorTokens.OnPrimaryDark,
    tertiaryContainer = ColorTokens.PrimaryContainerDark,
    onTertiaryContainer = ColorTokens.OnPrimaryContainerDark,
    inversePrimary = ColorTokens.PrimaryTextLight,
    surfaceTint = ColorTokens.PrimaryDark,
    background = ColorTokens.BackgroundDark,
    onBackground = ColorTokens.OnSurfaceDark,
    surface = ColorTokens.SurfaceDark,
    onSurface = ColorTokens.OnSurfaceDark,
    surfaceVariant = ColorTokens.DialogDark,
    onSurfaceVariant = ColorTokens.OnSurfaceVariantDark,
    inverseSurface = ColorTokens.OnSurfaceDark,
    inverseOnSurface = ColorTokens.SurfaceDark,
    error = ColorTokens.ErrorDark,
    errorContainer = ColorTokens.ErrorContainerDark,
    onErrorContainer = ColorTokens.OnErrorContainerDark,
    outline = ColorTokens.OutlineDark,
    outlineVariant = ColorTokens.OutlineVariantDark,
    surfaceBright = ColorTokens.DialogDark,
    surfaceDim = ColorTokens.BackgroundDark,
    surfaceContainerLowest = ColorTokens.BackgroundDark,
    surfaceContainerLow = ColorTokens.NavigationBarDark,
    surfaceContainer = ColorTokens.NavigationBarDark,
    surfaceContainerHigh = ColorTokens.DialogDark,
    surfaceContainerHighest = ColorTokens.DialogDark,
    primaryFixed = ColorTokens.PrimaryContainerLight,
    primaryFixedDim = ColorTokens.PrimaryTextDark,
    onPrimaryFixed = ColorTokens.OnPrimaryContainerLight,
    onPrimaryFixedVariant = ColorTokens.PrimaryTextLight,
    secondaryFixed = ColorTokens.PrimaryContainerLight,
    secondaryFixedDim = ColorTokens.PrimaryTextDark,
    onSecondaryFixed = ColorTokens.OnPrimaryContainerLight,
    onSecondaryFixedVariant = ColorTokens.PrimaryTextLight,
    tertiaryFixed = ColorTokens.PrimaryContainerLight,
    tertiaryFixedDim = ColorTokens.PrimaryTextDark,
    onTertiaryFixed = ColorTokens.OnPrimaryContainerLight,
    onTertiaryFixedVariant = ColorTokens.PrimaryTextLight,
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

package io.github.vladimirizdinsky.nodestead.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

internal val LightColors: ColorScheme = lightColorScheme(
    primary = ColorTokens.Primary,
    onPrimary = ColorTokens.OnPrimary,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = ColorTokens.OnPrimaryContainer,
    secondary = ColorTokens.Secondary,
    onSecondary = ColorTokens.OnSecondary,
    background = ColorTokens.BackgroundLight,
    onBackground = ColorTokens.OnBackgroundLight,
    surface = ColorTokens.SurfaceLight,
    onSurface = ColorTokens.OnSurfaceLight,
    error = ColorTokens.Error,
    onError = ColorTokens.OnError,
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = ColorTokens.PrimaryDark,
    onPrimary = ColorTokens.OnPrimaryDark,
    primaryContainer = ColorTokens.PrimaryContainerDark,
    onPrimaryContainer = ColorTokens.OnPrimaryContainerDark,
    secondary = ColorTokens.SecondaryDark,
    onSecondary = ColorTokens.OnSecondaryDark,
    background = ColorTokens.BackgroundDark,
    onBackground = ColorTokens.OnBackgroundDark,
    surface = ColorTokens.SurfaceDark,
    onSurface = ColorTokens.OnSurfaceDark,
    error = ColorTokens.ErrorDark,
    onError = ColorTokens.OnErrorDark,
)

internal val NodesteadTypography: Typography = Typography()

internal val NodesteadShapes: Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun NodesteadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = NodesteadTypography,
        shapes = NodesteadShapes,
        content = content,
    )
}

package io.github.vladimirizdinsky.nodestead.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The single source of all colors in the app.
 * Change the palette here – no color may be hardcoded anywhere else.
 */
internal object ColorTokens {
    // Brand
    val Primary = Color(0xFF2E6B5E)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFB2EFDF)
    val OnPrimaryContainer = Color(0xFF00201A)
    val Secondary = Color(0xFFB4563A)
    val OnSecondary = Color(0xFFFFFFFF)

    // Light surfaces
    val BackgroundLight = Color(0xFFF7FAF8)
    val OnBackgroundLight = Color(0xFF191C1B)
    val SurfaceLight = Color(0xFFF7FAF8)
    val OnSurfaceLight = Color(0xFF191C1B)

    // Dark surfaces
    val PrimaryDark = Color(0xFF96D3C3)
    val OnPrimaryDark = Color(0xFF00382E)
    val PrimaryContainerDark = Color(0xFF0E5146)
    val OnPrimaryContainerDark = Color(0xFFB2EFDF)
    val SecondaryDark = Color(0xFFFFB59F)
    val OnSecondaryDark = Color(0xFF5D1702)
    val BackgroundDark = Color(0xFF111413)
    val OnBackgroundDark = Color(0xFFE0E3E1)
    val SurfaceDark = Color(0xFF111413)
    val OnSurfaceDark = Color(0xFFE0E3E1)

    // Status
    val Error = Color(0xFFBA1A1A)
    val OnError = Color(0xFFFFFFFF)
    val ErrorDark = Color(0xFFFFB4AB)
    val OnErrorDark = Color(0xFF690005)
}

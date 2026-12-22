package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The single source of all colors in the app (the Nodestead palette, light and dark).
 * Change the palette here – no color may be hardcoded anywhere else. Screens use the roles of
 * `MaterialTheme.colorScheme` and [NodesteadTheme.colors], never these tokens directly.
 */
internal object ColorTokens {
    // Light
    val BackgroundLight = Color(0xFFF6F6FB)
    val SurfaceLight = Color(0xFFFFFFFF)
    val OnSurfaceLight = Color(0xFF16152B)
    val OnSurfaceVariantLight = Color(0xFF4A4963)
    val InputBorderLight = Color(0xFF7A7994)
    val OutlineLight = Color(0xFFC9C8E0)
    val OutlineVariantLight = Color(0xFFE4E3F2)
    val PrimaryLight = Color(0xFF4F46E5)
    val OnPrimaryLight = Color(0xFFFFFFFF)
    val PrimaryTextLight = Color(0xFF4338CA)
    val PrimaryContainerLight = Color(0xFFE3E1FC)
    val OnPrimaryContainerLight = Color(0xFF2B238F)
    val AvatarBackgroundLight = Color(0xFFEEEDFA)
    val DialogLight = Color(0xFFEFEEFA)
    val DisabledButtonLight = Color(0xFFECEBF5)
    val OnDisabledButtonLight = Color(0xFF6F6E87)
    val NavigationBarLight = Color(0xFFFFFFFF)
    val TopBarLight = Color(0xFF4F46E5)
    val OnTopBarLight = Color(0xFFFFFFFF)
    val ErrorLight = Color(0xFFB3261E)
    val ErrorContainerLight = Color(0xFFF9DEDC)
    val OnErrorContainerLight = Color(0xFF410E0B)

    // Dark
    val BackgroundDark = Color(0xFF15151F)
    val SurfaceDark = Color(0xFF1F1F2C)
    val OnSurfaceDark = Color(0xFFE6E5F2)
    val OnSurfaceVariantDark = Color(0xFFB5B4CA)
    val InputBorderDark = Color(0xFF8D8CA6)
    val OutlineDark = Color(0xFF423F5C)
    val OutlineVariantDark = Color(0xFF2D2C40)
    val PrimaryDark = Color(0xFF5B52EB)
    val OnPrimaryDark = Color(0xFFFFFFFF)
    val PrimaryTextDark = Color(0xFFA9A4FA)
    val PrimaryContainerDark = Color(0xFF2E2A6B)
    val OnPrimaryContainerDark = Color(0xFFE0DEFF)
    val AvatarBackgroundDark = Color(0xFF242336)
    val DialogDark = Color(0xFF252436)
    val DisabledButtonDark = Color(0xFF262536)
    val OnDisabledButtonDark = Color(0xFF77768F)
    val NavigationBarDark = Color(0xFF1B1B27)
    val TopBarDark = Color(0xFF29255F)
    val OnTopBarDark = Color(0xFFFFFFFF)
    val ErrorDark = Color(0xFFF2B8B5)
    val ErrorContainerDark = Color(0xFF8C1D18)
    val OnErrorContainerDark = Color(0xFFF9DEDC)
}

package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colors of the Nodestead palette that have no fitting Material color role. Read them with [NodesteadTheme.colors].
 *
 * @property topBar container of the top app bar
 * @property onTopBar text and icons on [topBar]
 * @property primaryText primary-colored text (text buttons, section titles)
 * @property avatarBackground background of user avatars
 * @property inputBorder border of text inputs and inactive icons
 * @property disabledButton container of a disabled button
 * @property onDisabledButton text of a disabled button
 */
@Immutable
data class NodesteadColors(
    val topBar: Color,
    val onTopBar: Color,
    val primaryText: Color,
    val avatarBackground: Color,
    val inputBorder: Color,
    val disabledButton: Color,
    val onDisabledButton: Color,
)

internal val LightExtraColors = NodesteadColors(
    topBar = ColorTokens.TopBarLight,
    onTopBar = ColorTokens.OnTopBarLight,
    primaryText = ColorTokens.PrimaryTextLight,
    avatarBackground = ColorTokens.AvatarBackgroundLight,
    inputBorder = ColorTokens.InputBorderLight,
    disabledButton = ColorTokens.DisabledButtonLight,
    onDisabledButton = ColorTokens.OnDisabledButtonLight,
)

internal val DarkExtraColors = NodesteadColors(
    topBar = ColorTokens.TopBarDark,
    onTopBar = ColorTokens.OnTopBarDark,
    primaryText = ColorTokens.PrimaryTextDark,
    avatarBackground = ColorTokens.AvatarBackgroundDark,
    inputBorder = ColorTokens.InputBorderDark,
    disabledButton = ColorTokens.DisabledButtonDark,
    onDisabledButton = ColorTokens.OnDisabledButtonDark,
)

/** The extra colors of the current theme; provided by [NodesteadTheme]. */
val LocalNodesteadColors = staticCompositionLocalOf { LightExtraColors }

package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared sizes: the spacing scale, the side padding of a screen, corner radii and the sizes of the shared components
 * in `core.ui.components`. Screens use these and define only sizes that belong to the screen itself; font sizes come
 * from `MaterialTheme.typography`.
 */
object Dimens {
    val SpacingExtraSmall = 4.dp
    val SpacingSmall = 8.dp
    val SpacingMedium = 12.dp
    val SpacingLarge = 16.dp
    val SpacingExtraLarge = 20.dp
    val SpacingExtraExtraLarge = 24.dp

    val ScreenSidePadding = 16.dp

    val CornerRadiusMedium = 16.dp
    val CornerRadiusLarge = 24.dp

    val TopBarHeight = 64.dp
    val TopBarTitleSize = 22.sp

    val CardRadius = CornerRadiusLarge
    val BorderWidth = 1.dp
    val NoElevation = 0.dp

    val ButtonHeight = 52.dp
    val ButtonTextSize = 16.sp
    val ButtonIconSize = 22.dp
    val ButtonIconGap = 10.dp
    val ButtonSpinnerSize = 18.dp
    val ButtonSpinnerStroke = 2.dp
    val SmallButtonHeight = 48.dp
    val SmallButtonTextSize = 14.sp
    val SmallButtonSidePadding = 20.dp

    val AvatarSize = 40.dp

    val TextFieldHeight = 52.dp
    val TextFieldRadius = 8.dp
}

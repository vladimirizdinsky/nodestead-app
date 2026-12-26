package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.resources.Res
import io.github.vladimirizdinsky.nodestead.core.ui.resources.core_ui_back
import io.github.vladimirizdinsky.nodestead.core.ui.resources.ic_arrow_back
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The top app bar: [title] (22 sp, medium) and, when [onBack] is set, a back arrow. Its color also fills the area
 * behind the status bar, whose icons are light while the bar is shown.
 */
@Composable
fun NodesteadTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    LightStatusBarIcons()
    val contentColor = NodesteadTheme.colors.onTopBar
    Surface(color = NodesteadTheme.colors.topBar, contentColor = contentColor, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .heightIn(min = Dimens.TopBarHeight)
                .padding(horizontal = Dimens.SpacingExtraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor),
                ) {
                    Icon(painterResource(Res.drawable.ic_arrow_back), stringResource(Res.string.core_ui_back))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontSize = Dimens.TopBarTitleSize,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimens.SpacingMedium)
                    .semantics { heading() },
            )
            actions()
        }
    }
}

/**
 * Makes the status bar icons light while in the composition, for UI that is dark behind the status bar in both themes
 * (the top bar, a full-screen dark screen such as a camera).
 */
@Composable
expect fun LightStatusBarIcons()

@Preview
@Composable
private fun NodesteadTopBarPreview() {
    ThemePreview {
        NodesteadTopBar(title = "Living room heater", onBack = {})
        NodesteadTopBar(title = "Users")
    }
}

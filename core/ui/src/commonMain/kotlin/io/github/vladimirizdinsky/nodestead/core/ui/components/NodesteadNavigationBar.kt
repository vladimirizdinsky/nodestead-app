package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.resources.Res
import io.github.vladimirizdinsky.nodestead.core.ui.resources.ic_arrow_back
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import org.jetbrains.compose.resources.painterResource

/**
 * The bottom navigation bar: a divider on top and below it the [content] (usually [NodesteadNavigationBarItem]s) on
 * the navigation bar color, 80 dp high. It stays above the system navigation bar (and beside a display cutout): it
 * applies these insets itself, so its parent must not apply them again.
 */
@Composable
fun NodesteadNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier) {
        HorizontalDivider(thickness = Dimens.BorderWidth, color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = Dimens.NoElevation,
            windowInsets = WindowInsets.navigationBars
                .union(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)),
            content = content,
        )
    }
}

/**
 * A tab of [NodesteadNavigationBar]: [icon] and [label]; the [selected] one has a primary-container pill behind the
 * icon. The icon is decorative – the label describes the tab.
 */
@Composable
fun RowScope.NodesteadNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    modifier: Modifier = Modifier,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = NodesteadTheme.colors.primaryText,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

@Preview
@Composable
private fun NodesteadNavigationBarPreview() {
    ThemePreview {
        NodesteadNavigationBar {
            NodesteadNavigationBarItem(true, {}, painterResource(Res.drawable.ic_arrow_back), "Devices")
            NodesteadNavigationBarItem(false, {}, painterResource(Res.drawable.ic_arrow_back), "More")
        }
    }
}

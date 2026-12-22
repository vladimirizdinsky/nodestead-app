package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens

/**
 * The action area at the bottom of a screen, in the screen's background color: a divider and below it the [content]
 * (usually a [PrimaryButton]). It stays above the navigation bar and the keyboard: it applies these insets itself,
 * so its parent must not apply them again (no `navigationBarsPadding` / `imePadding` around it).
 */
@Composable
fun BottomActionArea(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))) {
            HorizontalDivider(thickness = Dimens.BorderWidth, color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier.padding(Dimens.SpacingLarge),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
                content = content,
            )
        }
    }
}

@Preview
@Composable
private fun BottomActionAreaPreview() {
    ThemePreview {
        BottomActionArea {
            PrimaryButton("Continue", {}, Modifier.fillMaxWidth())
        }
    }
}

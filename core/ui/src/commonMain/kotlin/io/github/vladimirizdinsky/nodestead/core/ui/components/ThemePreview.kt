package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/** Renders [content] once in the light and once in the dark theme, for the previews of the components. */
@Composable
internal fun ThemePreview(content: @Composable () -> Unit) {
    Column {
        listOf(false, true).forEach { darkTheme ->
            NodesteadTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.padding(Dimens.SpacingLarge)) { content() }
                }
            }
        }
    }
}

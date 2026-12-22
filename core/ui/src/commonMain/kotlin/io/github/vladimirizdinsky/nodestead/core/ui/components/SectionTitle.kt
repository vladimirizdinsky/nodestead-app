package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/** Title of a section of a screen: 14 sp, medium, primary text color. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        // titleSmall is 14 sp, medium
        style = MaterialTheme.typography.titleSmall,
        color = NodesteadTheme.colors.primaryText,
        modifier = modifier.semantics { heading() },
    )
}

@Preview
@Composable
private fun SectionTitlePreview() {
    ThemePreview {
        SectionTitle("Devices")
    }
}

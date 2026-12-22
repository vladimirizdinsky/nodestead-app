package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/**
 * A 40 dp circle with the first letter of [name] (see [avatarLetter]). Decorative: the name is expected to be shown
 * next to it, so the avatar has no semantics of its own.
 */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(Dimens.AvatarSize)
            .background(NodesteadTheme.colors.avatarBackground, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        avatarLetter(name)?.let { letter ->
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = NodesteadTheme.colors.primaryText,
                maxLines = 1,
            )
        }
    }
}

/** The first letter or digit of [name] in upper case, or `null` when [name] has none. */
internal fun avatarLetter(name: String): String? =
    name.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString()

@Preview
@Composable
private fun AvatarPreview() {
    ThemePreview {
        Row {
            Avatar("Alice")
            Avatar("bob")
            Avatar("")
        }
    }
}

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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/**
 * A circle of [size] (40 dp by default) with the first letter of [name] (see [avatarLetter]). The letter scales with
 * [size] (16 sp at 40 dp) and not with the font scale, so it always fits the circle. Decorative: the name is expected
 * to be shown next to it, so the avatar has no semantics of its own.
 */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: Dp = Dimens.AvatarSize) {
    val letterSize = with(LocalDensity.current) { (size * AVATAR_LETTER_RATIO).toSp() }
    Box(
        modifier = modifier
            .size(size)
            .background(NodesteadTheme.colors.avatarBackground, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        avatarLetter(name)?.let { letter ->
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium,
                fontSize = letterSize,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/** The letter size relative to the avatar size: 16 sp in the default 40 dp circle. */
private const val AVATAR_LETTER_RATIO = 0.4f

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
            Avatar("Carol", size = 52.dp)
        }
    }
}

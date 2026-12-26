package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import io.github.vladimirizdinsky.nodestead.core.ui.resources.Res
import io.github.vladimirizdinsky.nodestead.core.ui.resources.ic_arrow_back
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import org.jetbrains.compose.resources.painterResource

/**
 * The main action of a screen: filled with the primary color, 52 dp high, fully rounded, 16 sp medium text and an
 * optional decorative 22 dp [leadingIcon] with a 10 dp gap. While [loading] it shows a small spinner instead of the
 * icon and ignores clicks; it keeps its colors so the spinner stays visible.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: Painter? = null,
) {
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier.heightIn(min = Dimens.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
        colors = filledColors(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary),
    ) {
        ButtonContent(text, loading, leadingIcon, Dimens.ButtonTextSize)
    }
}

/** A secondary action in the primary container color; otherwise the same as [PrimaryButton]. */
@Composable
fun TonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: Painter? = null,
) {
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier.heightIn(min = Dimens.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
        colors = filledColors(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        ButtonContent(text, loading, leadingIcon, Dimens.ButtonTextSize)
    }
}

/** Size of a [NodesteadOutlinedButton]. */
enum class ButtonSize {
    /** The size of [PrimaryButton]: 52 dp high, 16 sp text. */
    Default,

    /** A smaller button inside a card or next to content: 48 dp high, 14 sp text, 20 dp side padding. */
    Small,
}

/**
 * An outlined button, by default of the same size as [PrimaryButton] ([size]). With [destructive] the text and the
 * icon use the error color (e.g. logging out); the border stays the outline color. [contentColor], when set, replaces
 * the color of the text and the icon, [borderColor] the color of the enabled border, e.g. the text color of a colored
 * card the button sits on.
 */
@Composable
fun NodesteadOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    destructive: Boolean = false,
    leadingIcon: Painter? = null,
    size: ButtonSize = ButtonSize.Default,
    contentColor: Color? = null,
    borderColor: Color? = null,
) {
    val content = contentColor
        ?: if (destructive) MaterialTheme.colorScheme.error else NodesteadTheme.colors.primaryText
    val border = when {
        !enabled -> NodesteadTheme.colors.disabledButton
        else -> borderColor ?: MaterialTheme.colorScheme.outline
    }
    val small = size == ButtonSize.Small
    OutlinedButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier.heightIn(min = if (small) Dimens.SmallButtonHeight else Dimens.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
        border = BorderStroke(Dimens.BorderWidth, border),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = content,
            disabledContentColor = NodesteadTheme.colors.onDisabledButton,
        ),
        contentPadding = if (small) {
            PaddingValues(horizontal = Dimens.SmallButtonSidePadding, vertical = Dimens.SpacingSmall)
        } else {
            ButtonDefaults.ContentPadding
        },
    ) {
        ButtonContent(text, loading, leadingIcon, if (small) Dimens.SmallButtonTextSize else Dimens.ButtonTextSize)
    }
}

@Composable
private fun filledColors(container: Color, content: Color): ButtonColors =
    ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = content,
        disabledContainerColor = NodesteadTheme.colors.disabledButton,
        disabledContentColor = NodesteadTheme.colors.onDisabledButton,
    )

@Composable
private fun ButtonContent(
    text: String,
    loading: Boolean,
    leadingIcon: Painter?,
    textSize: TextUnit,
) {
    when {
        loading -> CircularProgressIndicator(
            modifier = Modifier.size(Dimens.ButtonSpinnerSize),
            color = LocalContentColor.current,
            strokeWidth = Dimens.ButtonSpinnerStroke,
        )
        leadingIcon != null -> Icon(leadingIcon, contentDescription = null, Modifier.size(Dimens.ButtonIconSize))
    }
    if (loading || leadingIcon != null) Spacer(Modifier.width(Dimens.ButtonIconGap))
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontSize = textSize,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
    )
}

@Preview
@Composable
private fun ButtonsPreview() {
    ThemePreview {
        val modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.SpacingExtraSmall)
        PrimaryButton("Continue", {}, modifier)
        PrimaryButton("Continue", {}, modifier, loading = true)
        PrimaryButton("Continue", {}, modifier, enabled = false)
        TonalButton("Back", {}, modifier, leadingIcon = painterResource(Res.drawable.ic_arrow_back))
        NodesteadOutlinedButton("Cancel", {}, modifier)
        NodesteadOutlinedButton("Log out", {}, modifier, destructive = true)
        val onError = MaterialTheme.colorScheme.onErrorContainer
        NodesteadOutlinedButton(
            "Open settings",
            {},
            Modifier.padding(vertical = Dimens.SpacingExtraSmall),
            size = ButtonSize.Small,
            contentColor = onError,
            borderColor = onError,
        )
    }
}

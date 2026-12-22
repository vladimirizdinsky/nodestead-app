package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/**
 * A dialog that asks to confirm an action: 28 dp radius, [title] in 24 sp, [text] and two text buttons. With
 * [destructive] the confirm button uses the error color.
 *
 * Stateless: every text and callback comes from the caller.
 */
@Suppress("LongParameterList")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationDialog(
    title: String,
    text: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    BasicAlertDialog(onDismissRequest = onDismiss, modifier = modifier) {
        ConfirmationDialogContent(title, text, confirmText, dismissText, onConfirm, onDismiss, destructive)
    }
}

@Suppress("LongParameterList")
@Composable
private fun ConfirmationDialogContent(
    title: String,
    text: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(Dimens.DialogRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(Dimens.DialogPadding)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontSize = Dimens.DialogTitleSize,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = Dimens.SpacingLarge)
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = Dimens.DialogPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall, Alignment.End),
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = NodesteadTheme.colors.primaryText),
                ) { Text(dismissText) }
                TextButton(
                    onClick = onConfirm,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (destructive) {
                            MaterialTheme.colorScheme.error
                        } else {
                            NodesteadTheme.colors.primaryText
                        },
                    ),
                ) { Text(confirmText) }
            }
        }
    }
}

@Preview
@Composable
private fun ConfirmationDialogPreview() {
    ThemePreview {
        ConfirmationDialogContent(
            title = "Remove user?",
            text = "Alice will no longer be able to control the devices.",
            confirmText = "Remove",
            dismissText = "Cancel",
            onConfirm = {},
            onDismiss = {},
            destructive = true,
        )
    }
}

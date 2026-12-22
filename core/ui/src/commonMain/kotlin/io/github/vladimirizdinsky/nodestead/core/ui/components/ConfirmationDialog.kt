package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/**
 * A dialog that asks to confirm an action: Material's [AlertDialog] (28 dp radius, [title] in 24 sp) with [text] and
 * two text buttons. With [destructive] the confirm button uses the error color.
 *
 * When the buttons do not fit next to each other (long texts, large font), [AlertDialog] stacks them aligned to the
 * end, the confirming one on top.
 *
 * Stateless: every text and callback comes from the caller.
 */
@Suppress("LongParameterList")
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
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        confirmButton = {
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
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = NodesteadTheme.colors.primaryText),
            ) { Text(dismissText) }
        },
        title = { Text(title, Modifier.semantics { heading() }) },
        text = { Text(text, Modifier.verticalScroll(rememberScrollState())) },
    )
}

@Preview
@Composable
private fun ConfirmationDialogPreview() {
    NodesteadTheme(darkTheme = false) {
        ConfirmationDialog(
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

@Preview
@Composable
private fun ConfirmationDialogDarkPreview() {
    NodesteadTheme(darkTheme = true) {
        ConfirmationDialog(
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

@Preview
@Composable
private fun ConfirmationDialogLongButtonsPreview() {
    NodesteadTheme(darkTheme = false) {
        ConfirmationDialog(
            title = "Switch server?",
            text = "The link belongs to another server than the one this app is connected to.",
            confirmText = "Use the link",
            dismissText = "Keep the current server",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

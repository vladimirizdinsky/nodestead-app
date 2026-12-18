package io.github.vladimirizdinsky.nodestead

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import io.github.vladimirizdinsky.nodestead.composeapp.resources.Res
import io.github.vladimirizdinsky.nodestead.composeapp.resources.replace_session_cancel
import io.github.vladimirizdinsky.nodestead.composeapp.resources.replace_session_confirm
import io.github.vladimirizdinsky.nodestead.composeapp.resources.replace_session_text
import io.github.vladimirizdinsky.nodestead.composeapp.resources.replace_session_title
import org.jetbrains.compose.resources.stringResource

/** Asks before an opened invitation replaces the current session. */
@Composable
internal fun ReplaceSessionDialog(onIntent: (AppIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(AppIntent.ReplaceSessionDismissed) },
        title = { Text(stringResource(Res.string.replace_session_title)) },
        text = { Text(stringResource(Res.string.replace_session_text)) },
        confirmButton = {
            TextButton(onClick = { onIntent(AppIntent.ReplaceSessionConfirmed) }) {
                Text(stringResource(Res.string.replace_session_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onIntent(AppIntent.ReplaceSessionDismissed) }) {
                Text(stringResource(Res.string.replace_session_cancel))
            }
        },
    )
}

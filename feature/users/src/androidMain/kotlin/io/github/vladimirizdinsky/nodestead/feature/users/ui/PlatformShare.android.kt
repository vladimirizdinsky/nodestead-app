package io.github.vladimirizdinsky.nodestead.feature.users.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalContext

/** Label of the clip data (not shown to the user on most devices). */
private const val CLIP_LABEL = "Nodestead"

internal actual fun plainTextClipEntry(text: String): ClipEntry = ClipEntry(ClipData.newPlainText(CLIP_LABEL, text))

@Composable
internal actual fun rememberShareText(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) { { text -> context.shareText(text) } }
}

private fun Context.shareText(text: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

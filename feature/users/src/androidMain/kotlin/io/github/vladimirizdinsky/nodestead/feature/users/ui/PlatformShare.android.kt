package io.github.vladimirizdinsky.nodestead.feature.users.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalContext

/** Label of the clip data (not shown to the user on most devices). */
private const val CLIP_LABEL = "Nodestead"

/** The link contains a secret code: on Android 13+ the clip is marked sensitive, so the clipboard preview hides it. */
internal actual fun plainTextClipEntry(text: String): ClipEntry {
    val clip = ClipData.newPlainText(CLIP_LABEL, text)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    return ClipEntry(clip)
}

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

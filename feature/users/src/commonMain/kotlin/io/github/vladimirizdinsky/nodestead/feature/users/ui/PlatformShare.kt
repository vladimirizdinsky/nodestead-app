package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ClipEntry

/** Clipboard entry with plain [text]. */
internal expect fun plainTextClipEntry(text: String): ClipEntry

/** Function that opens the platform share sheet with a text. */
@Composable
internal expect fun rememberShareText(): (String) -> Unit

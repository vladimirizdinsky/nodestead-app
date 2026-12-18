package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun plainTextClipEntry(text: String): ClipEntry = ClipEntry.withPlainText(text)

@Composable
internal actual fun rememberShareText(): (String) -> Unit = remember { ::shareText }

private fun shareText(text: String) {
    val presenter = topViewController() ?: return
    val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
    // on iPad the sheet is a popover and needs an anchor
    sheet.popoverPresentationController?.sourceView = presenter.view
    presenter.presentViewController(sheet, animated = true, completion = null)
}

/** The view controller currently shown on top of the key window. */
private fun topViewController(): UIViewController? {
    @Suppress("DEPRECATION") // keyWindow is enough for this single-window app
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) controller = controller.presentedViewController
    return controller
}

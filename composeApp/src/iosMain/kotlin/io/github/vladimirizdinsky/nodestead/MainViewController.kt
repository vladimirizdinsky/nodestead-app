package io.github.vladimirizdinsky.nodestead

import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

private const val UNKNOWN_VERSION = "0.0.0"

/** URLs the app was opened with, kept until [App] takes them. */
private val deepLinks = Channel<String>(Channel.BUFFERED)

/**
 * Entry point for the future iOS app (`iosApp`). The server address comes from onboarding (invitation link).
 * The `iosApp` Info.plist must allow plain http to local addresses: `NSAppTransportSecurity` →
 * `NSAllowsLocalNetworking = YES`, and register the URL scheme `nodestead` (`CFBundleURLTypes`) for deep links,
 * which the app passes to [openDeepLink] (see README).
 */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    val appVersion = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
    initKoin(appVersion ?: UNKNOWN_VERSION)
    val opened = deepLinks.receiveAsFlow()
    return ComposeUIViewController { App(opened) }
}

/**
 * Hands a URL the app was opened with (e.g. `nodestead://invite?link=…` from SwiftUI `.onOpenURL`) to [App].
 */
@Suppress("unused") // called from Swift
fun openDeepLink(url: String) {
    deepLinks.trySend(url)
}

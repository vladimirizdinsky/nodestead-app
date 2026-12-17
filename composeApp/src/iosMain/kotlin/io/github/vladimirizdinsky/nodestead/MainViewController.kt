package io.github.vladimirizdinsky.nodestead

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

private const val UNKNOWN_VERSION = "0.0.0"

/**
 * Entry point for the future iOS app (`iosApp`). The server address comes from onboarding (invitation link).
 * The `iosApp` Info.plist must allow plain http to local addresses: `NSAppTransportSecurity` →
 * `NSAllowsLocalNetworking = YES` (see README).
 */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    val appVersion = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
    initKoin(appVersion ?: UNKNOWN_VERSION)
    return ComposeUIViewController { App() }
}

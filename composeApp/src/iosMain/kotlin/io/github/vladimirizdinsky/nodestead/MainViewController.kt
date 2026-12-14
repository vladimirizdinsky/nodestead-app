package io.github.vladimirizdinsky.nodestead

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController
import kotlin.experimental.ExperimentalNativeApi

private const val UNKNOWN_VERSION = "0.0.0"

/**
 * Entry point for the future iOS app (`iosApp`). Debug binaries talk to the development server; release binaries
 * have no server address until onboarding exists.
 */
@OptIn(ExperimentalNativeApi::class)
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    val appVersion = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
    val server = if (Platform.isDebugBinary) developmentServerConfig(appVersion ?: UNKNOWN_VERSION) else null
    initKoin(server)
    return ComposeUIViewController { App(server) }
}

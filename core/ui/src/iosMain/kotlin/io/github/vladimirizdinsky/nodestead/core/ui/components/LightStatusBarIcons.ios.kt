package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.runtime.Composable

/**
 * No-op: on iOS the status bar style belongs to the hosting `UIViewController` (`preferredStatusBarStyle`), which the
 * future `iosApp` sets to light content.
 */
@Composable
internal actual fun LightStatusBarIcons() = Unit

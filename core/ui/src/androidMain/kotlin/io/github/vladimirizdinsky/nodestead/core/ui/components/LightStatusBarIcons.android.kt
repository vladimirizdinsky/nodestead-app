package io.github.vladimirizdinsky.nodestead.core.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Clears the "light status bar" appearance (dark icons) of the window while at least one caller is in the
 * composition, and restores the original appearance when the last one leaves.
 *
 * Callers are counted per window ([LightIconRequests]): during an animated transition between two screens with a top
 * bar the new one is composed before the old one is disposed, so a plain save / restore would bring the dark icons
 * back.
 */
@Composable
internal actual fun LightStatusBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        if (window == null) {
            onDispose {}
        } else {
            val controller = WindowCompat.getInsetsController(window, view)
            lightIconRequests.acquire(window, currentLight = controller.isAppearanceLightStatusBars)
            controller.isAppearanceLightStatusBars = false
            onDispose {
                lightIconRequests.release(window)?.let { controller.isAppearanceLightStatusBars = it }
            }
        }
    }
}

/** Shared by all top bars of the process, keyed by their window. */
private val lightIconRequests = LightIconRequests<Window>()

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

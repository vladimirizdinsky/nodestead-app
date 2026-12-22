package io.github.vladimirizdinsky.nodestead.core.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView

/** Clears the "light status bar" appearance (dark icons) of the window and restores it when leaving. */
@Composable
internal actual fun LightStatusBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        val wasLight = window?.let(::isLightStatusBar) ?: false
        window?.let { setLightStatusBar(it, light = false) }
        onDispose { window?.let { setLightStatusBar(it, light = wasLight) } }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun isLightStatusBar(window: Window): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val appearance = window.insetsController?.systemBarsAppearance ?: 0
        appearance and WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS != 0
    } else {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR != 0
    }

private fun setLightStatusBar(window: Window, light: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val flag = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
        window.insetsController?.setSystemBarsAppearance(if (light) flag else 0, flag)
    } else {
        @Suppress("DEPRECATION")
        window.decorView.apply {
            systemUiVisibility = if (light) {
                systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            } else {
                systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            }
        }
    }
}

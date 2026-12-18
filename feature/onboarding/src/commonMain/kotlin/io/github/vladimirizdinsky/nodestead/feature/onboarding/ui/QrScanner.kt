package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Camera preview that reports the text of scanned QR codes to [onScanned] (possibly several times). Asks for the
 * camera permission first and calls [onPermissionDenied] when it is not granted.
 */
@Composable
internal expect fun QrScanner(
    onScanned: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier,
)

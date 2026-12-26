package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.vladimirizdinsky.nodestead.core.screenshot.SCREENSHOT_LARGE_FONT_SCALE
import io.github.vladimirizdinsky.nodestead.core.screenshot.ScreenshotTest
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import org.junit.Test

/**
 * Screenshots of the onboarding form in its main states and of the QR scanner (with a plain placeholder instead of
 * the camera). Sample data: a fictional local server and name.
 */
class OnboardingScreenshotTest : ScreenshotTest() {
    @Test
    fun empty() = captureScreenshots("onboarding_empty") { Onboarding(OnboardingUiState()) }

    @Test
    fun emptyWithLargeFont() = captureScreenshots(
        "onboarding_empty",
        heightDp = LARGE_FONT_HEIGHT_DP,
        fontScale = SCREENSHOT_LARGE_FONT_SCALE,
    ) { Onboarding(OnboardingUiState()) }

    @Test
    fun linkError() = captureScreenshots("onboarding_link_error") {
        Onboarding(filled.copy(error = JoinResult.ServerUnreachable))
    }

    @Test
    fun nameError() = captureScreenshots("onboarding_name_error") {
        Onboarding(filled.copy(name = "", error = JoinResult.InvalidName))
    }

    @Test
    fun connecting() = captureScreenshots("onboarding_connecting") {
        Onboarding(filled.copy(isJoining = true))
    }

    @Test
    fun localNetworkDenied() = captureScreenshots("onboarding_local_network_denied", heightDp = TALL_HEIGHT_DP) {
        Onboarding(filled.copy(localNetworkAccess = LocalNetworkAccessStatus.Denied))
    }

    @Test
    fun localNetworkPermanentlyDenied() = captureScreenshots(
        "onboarding_local_network_permanently_denied",
        heightDp = TALL_HEIGHT_DP,
    ) {
        Onboarding(filled.copy(localNetworkAccess = LocalNetworkAccessStatus.PermanentlyDenied))
    }

    @Test
    fun replacingSession() = captureScreenshots("onboarding_cancel") {
        Onboarding(filled.copy(canCancel = true))
    }

    @Test
    fun scanner() = captureScreenshots("onboarding_scanner") { Scanner() }

    @Test
    fun scannerWithLargeFont() = captureScreenshots(
        "onboarding_scanner",
        fontScale = SCREENSHOT_LARGE_FONT_SCALE,
    ) { Scanner() }
}

/** Taller than a phone for the local network card, so the whole form is visible. */
private const val TALL_HEIGHT_DP = 960

/** With font scale 2 the form is longer than a phone (it scrolls in the app); this shows all of it. */
private const val LARGE_FONT_HEIGHT_DP = 1100

private val filled = OnboardingUiState(link = "http://nodestead.local:8080/invite/abc", name = "Anna")

@Composable
private fun Onboarding(state: OnboardingUiState) = Themed {
    OnboardingScreen(state, onIntent = {})
}

/** The scanner with a plain placeholder in place of the camera preview. */
@Composable
private fun Scanner() = Themed {
    QrScannerLayout(onIntent = {}) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant))
    }
}

/** The theme and the background the app shell gives every screen (`Scaffold`). */
@Composable
private fun Themed(content: @Composable () -> Unit) {
    NodesteadTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}

package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.core.screenshot.SCREENSHOT_LARGE_FONT_SCALE
import io.github.vladimirizdinsky.nodestead.core.screenshot.ScreenshotTest
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import org.junit.Test

/** Screenshots of the stateless maintenance screens in their main states. */
class MaintenanceScreenshotTest : ScreenshotTest() {
    @Test
    fun maintenanceWithMessage() = captureScreenshots("maintenance_message") { MaintenanceWithMessage() }

    @Test
    fun maintenanceWithMessageAndLargeFont() =
        captureScreenshots("maintenance_message", fontScale = SCREENSHOT_LARGE_FONT_SCALE) { MaintenanceWithMessage() }

    @Test
    fun serverUnavailable() = captureScreenshots("maintenance_unavailable") {
        Themed { MaintenanceScreen(MaintenanceUiState(ServerState.Unavailable)) }
    }

    @Test
    fun localNetworkAccess() = captureScreenshots("local_network_access") { LocalNetworkAccessDenied() }

    @Test
    fun localNetworkAccessWithLargeFont() = captureScreenshots(
        "local_network_access",
        fontScale = SCREENSHOT_LARGE_FONT_SCALE,
    ) { LocalNetworkAccessDenied() }

    @Test
    fun localNetworkAccessInSettings() = captureScreenshots("local_network_access_settings") {
        Themed {
            LocalNetworkAccessScreen(
                MaintenanceUiState(localNetworkAccess = LocalNetworkAccess.PermanentlyDenied),
                onIntent = {},
            )
        }
    }
}

@Composable
private fun MaintenanceWithMessage() = Themed {
    MaintenanceScreen(
        MaintenanceUiState(
            ServerState.Maintenance(message = "Aktualizujeme server", until = "2026-01-01T12:00:00Z"),
        ),
    )
}

@Composable
private fun LocalNetworkAccessDenied() = Themed {
    LocalNetworkAccessScreen(MaintenanceUiState(localNetworkAccess = LocalNetworkAccess.Denied), onIntent = {})
}

/** The theme and the background the app shell gives every screen (`Scaffold`). */
@Composable
private fun Themed(content: @Composable () -> Unit) {
    NodesteadTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}

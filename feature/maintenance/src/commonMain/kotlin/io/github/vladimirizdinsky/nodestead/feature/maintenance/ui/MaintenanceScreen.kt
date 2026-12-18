package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.maintenance_expected_until
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.maintenance_generic_message
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.maintenance_title
import org.jetbrains.compose.resources.stringResource

/** Shown instead of the app content while [MaintenanceUiState.isDown]; renders only [state]. */
@Composable
fun MaintenanceScreen(state: MaintenanceUiState, modifier: Modifier = Modifier) {
    val maintenance = state.serverState as? ServerState.Maintenance
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.maintenance_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            // The server's own message is shown as is; only the fallback is localized
            text = maintenance?.message ?: stringResource(Res.string.maintenance_generic_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        maintenance?.until?.let { until ->
            Text(
                text = stringResource(Res.string.maintenance_expected_until, until),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Preview
@Composable
private fun MaintenanceScreenPreview() {
    MaterialTheme {
        MaintenanceScreen(
            MaintenanceUiState(
                ServerState.Maintenance(message = "Upgrading the server", until = "2026-01-01T12:00:00Z"),
            ),
        )
    }
}

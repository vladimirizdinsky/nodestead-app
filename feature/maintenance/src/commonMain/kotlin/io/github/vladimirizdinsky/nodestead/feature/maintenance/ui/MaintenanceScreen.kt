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

private const val TITLE = "Maintenance"
private const val GENERIC_MESSAGE = "Server is unavailable, retrying…"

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
            text = TITLE,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = maintenance?.message ?: GENERIC_MESSAGE,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        maintenance?.until?.let { until ->
            Text(
                text = "Expected until $until",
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

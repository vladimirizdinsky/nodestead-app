package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.local_network_allow
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.local_network_message
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.local_network_open_settings
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.local_network_settings_hint
import io.github.vladimirizdinsky.nodestead.feature.maintenance.resources.local_network_title
import org.jetbrains.compose.resources.stringResource

/**
 * Shown instead of the app content while [MaintenanceUiState.needsLocalNetworkAccess]: explains why the app needs
 * access to devices in the home network, with a button to request it or – [MaintenanceUiState.opensSettings] – to
 * open the app's system settings. Renders only [state].
 */
@Composable
fun LocalNetworkAccessScreen(
    state: MaintenanceUiState,
    onIntent: (MaintenanceIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.local_network_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.local_network_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (state.opensSettings) {
            Text(
                text = stringResource(Res.string.local_network_settings_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Button(onClick = { onIntent(MaintenanceIntent.GrantLocalNetworkAccess) }) {
            Text(
                stringResource(
                    if (state.opensSettings) Res.string.local_network_open_settings else Res.string.local_network_allow,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun LocalNetworkAccessScreenPreview() {
    MaterialTheme {
        LocalNetworkAccessScreen(MaintenanceUiState(localNetworkAccess = LocalNetworkAccess.Denied), onIntent = {})
    }
}

@Preview
@Composable
private fun LocalNetworkAccessScreenSettingsPreview() {
    MaterialTheme {
        LocalNetworkAccessScreen(
            MaintenanceUiState(localNetworkAccess = LocalNetworkAccess.PermanentlyDenied),
            onIntent = {},
        )
    }
}

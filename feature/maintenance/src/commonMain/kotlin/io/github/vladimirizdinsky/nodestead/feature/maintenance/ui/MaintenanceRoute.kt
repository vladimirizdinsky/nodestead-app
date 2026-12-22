package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vladimirizdinsky.nodestead.core.localnetwork.rememberLocalNetworkPermission
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry of `feature:maintenance`: checks the server status (and, for a local server, the local network
 * access) on start and resume and shows [LocalNetworkAccessScreen] or [MaintenanceScreen] instead of [content] while
 * the access is missing or the server is in maintenance or unavailable.
 */
@Composable
fun MaintenanceRoute(modifier: Modifier = Modifier, content: @Composable (Modifier) -> Unit) {
    val viewModel = koinViewModel<MaintenanceViewModel>()
    val permission = rememberLocalNetworkPermission { access ->
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessResult(access))
    }
    // ON_RESUME is also delivered right after start (and after returning from the settings), so this covers all three
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(MaintenanceIntent.Check) }
    LaunchedEffect(viewModel, permission) {
        viewModel.effects.collect { effect ->
            when (effect) {
                MaintenanceEffect.CheckLocalNetworkAccess ->
                    viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(permission.isGranted))
                MaintenanceEffect.RequestLocalNetworkAccess -> permission.request()
                MaintenanceEffect.OpenSettings -> permission.openSettings()
                // the state switches back to the content
                MaintenanceEffect.ServerBack -> Unit
            }
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    when {
        state.needsLocalNetworkAccess -> LocalNetworkAccessScreen(state, viewModel::onIntent, modifier)
        state.isDown -> MaintenanceScreen(state, modifier)
        else -> content(modifier)
    }
}

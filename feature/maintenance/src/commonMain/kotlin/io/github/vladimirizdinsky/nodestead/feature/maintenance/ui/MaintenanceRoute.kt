package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry of `feature:maintenance`: checks the server status on start and resume and shows
 * [MaintenanceScreen] instead of [content] while the server is in maintenance or unavailable.
 */
@Composable
fun MaintenanceRoute(modifier: Modifier = Modifier, content: @Composable (Modifier) -> Unit) {
    val viewModel = koinViewModel<MaintenanceViewModel>()
    // ON_RESUME is also delivered right after start, so this covers both app start and resume
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(MaintenanceIntent.Check) }

    val state by viewModel.state.collectAsStateWithLifecycle()
    // MaintenanceEffect.ServerBack needs no handling: the state switches back to the content
    if (state.isDown) {
        MaintenanceScreen(state, modifier)
    } else {
        content(modifier)
    }
}

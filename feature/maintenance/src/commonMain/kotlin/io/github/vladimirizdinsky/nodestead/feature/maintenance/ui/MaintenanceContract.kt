package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.isDown

/** Everything the maintenance UI renders. */
data class MaintenanceUiState(val serverState: ServerState = ServerState.Loading) {
    /** `true` while the app shows the maintenance screen instead of its content. */
    val isDown: Boolean
        get() = serverState.isDown
}

/** User intents sent to [MaintenanceViewModel.onIntent]. */
sealed interface MaintenanceIntent {
    /** Check the server status now (sent on `ON_RESUME`, which also covers app start). */
    data object Check : MaintenanceIntent

    /**
     * Another API call got `503`: switch to [serverState] ([ServerState.Maintenance] or [ServerState.Unavailable])
     * and start retrying.
     */
    data class ReportMaintenance(val serverState: ServerState) : MaintenanceIntent
}

/** One-off events of [MaintenanceViewModel]. */
sealed interface MaintenanceEffect {
    /** The server answered normally again after it was in maintenance or unavailable. */
    data object ServerBack : MaintenanceEffect
}

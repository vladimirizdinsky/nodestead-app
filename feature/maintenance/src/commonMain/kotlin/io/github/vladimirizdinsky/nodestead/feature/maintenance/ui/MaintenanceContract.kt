package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.isDown

/**
 * Everything the maintenance UI renders. [localNetworkAccess] is [LocalNetworkAccess.Granted] unless the session's
 * server is local and the app lacks the access to the home network.
 */
data class MaintenanceUiState(
    val serverState: ServerState = ServerState.Loading,
    val localNetworkAccess: LocalNetworkAccess = LocalNetworkAccess.Granted,
) {
    /** `true` while the app shows the maintenance screen instead of its content. */
    val isDown: Boolean
        get() = serverState.isDown

    /** `true` while the app shows the local network explanation instead of its content (and of the maintenance). */
    val needsLocalNetworkAccess: Boolean
        get() = localNetworkAccess != LocalNetworkAccess.Granted

    /** `true` when the system probably no longer shows its dialog, so the button opens the app's system settings. */
    val opensSettings: Boolean
        get() = localNetworkAccess == LocalNetworkAccess.PermanentlyDenied
}

/** User intents sent to [MaintenanceViewModel.onIntent]. */
sealed interface MaintenanceIntent {
    /**
     * Check the server status now (sent on `ON_RESUME`, which also covers app start). For a local server the local
     * network access is checked first ([MaintenanceEffect.CheckLocalNetworkAccess]).
     */
    data object Check : MaintenanceIntent

    /**
     * Another API call got `503`: switch to [serverState] ([ServerState.Maintenance] or [ServerState.Unavailable])
     * and start retrying.
     */
    data class ReportMaintenance(val serverState: ServerState) : MaintenanceIntent

    /** Answer to [MaintenanceEffect.CheckLocalNetworkAccess]: whether the access is granted now. */
    data class LocalNetworkAccessChecked(val isGranted: Boolean) : MaintenanceIntent

    /** The user tapped the button of the local network explanation. */
    data object GrantLocalNetworkAccess : MaintenanceIntent

    /** Outcome of [MaintenanceEffect.RequestLocalNetworkAccess]. */
    data class LocalNetworkAccessResult(val access: LocalNetworkAccess) : MaintenanceIntent
}

/** One-off events of [MaintenanceViewModel]. */
sealed interface MaintenanceEffect {
    /** The server answered normally again after it was in maintenance or unavailable. */
    data object ServerBack : MaintenanceEffect

    /** Check whether the local network access is granted; answer with [MaintenanceIntent.LocalNetworkAccessChecked]. */
    data object CheckLocalNetworkAccess : MaintenanceEffect

    /** Ask the system for the local network access; answer with [MaintenanceIntent.LocalNetworkAccessResult]. */
    data object RequestLocalNetworkAccess : MaintenanceEffect

    /** Open the app's system settings (the system no longer shows its dialog). */
    data object OpenSettings : MaintenanceEffect
}

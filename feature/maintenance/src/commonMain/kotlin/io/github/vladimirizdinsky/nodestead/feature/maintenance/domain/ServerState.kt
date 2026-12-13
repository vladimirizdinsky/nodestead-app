package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

/** Availability of the server as seen by the app. */
sealed interface ServerState {
    /** The first status check has not finished yet. */
    data object Loading : ServerState

    /** The server answers normally. */
    data object Normal : ServerState

    /** The server is in maintenance (`503` with a maintenance body). */
    data class Maintenance(val message: String?, val until: String?) : ServerState

    /** The server answered `503` without a usable maintenance body. */
    data object Unavailable : ServerState
}

/** `true` while the app shows the maintenance screen instead of its content. */
val ServerState.isDown: Boolean
    get() = this is ServerState.Maintenance || this is ServerState.Unavailable

package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

/** Source of the server availability. */
interface ServerStatusRepository {
    /**
     * Asks the server for its status: [ServerState.Normal], [ServerState.Maintenance] or [ServerState.Unavailable].
     * A failure (e.g. no connection) is returned as [Result.failure]; the state is then unknown.
     */
    suspend fun getServerState(): Result<ServerState>
}

package io.github.vladimirizdinsky.nodestead.feature.maintenance.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository

/** [ServerStatusRepository] over `GET /api/status` of [NodesteadApi]. */
class ServerStatusRepositoryImpl(private val api: NodesteadApi) : ServerStatusRepository {
    override suspend fun getServerState(): Result<ServerState> = when (val result = api.getStatus()) {
        is ApiResult.Success -> Result.success(ServerState.Normal)
        is ApiResult.Maintenance -> Result.success(result.toServerState())
        is ApiResult.Failure -> Result.failure(result.cause)
        ApiResult.Unauthorized -> Result.failure(IllegalStateException("Unexpected 401 from the public status"))
    }
}

/**
 * The server state after `503`: [ServerState.Maintenance] with the details of the maintenance
 * body, [ServerState.Unavailable] without a body.
 */
private fun ApiResult.Maintenance.toServerState(): ServerState {
    val body = maintenance ?: return ServerState.Unavailable
    return ServerState.Maintenance(body.message, body.until)
}

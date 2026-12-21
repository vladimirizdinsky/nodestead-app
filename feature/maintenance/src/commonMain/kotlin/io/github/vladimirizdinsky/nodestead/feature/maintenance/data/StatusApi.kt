package io.github.vladimirizdinsky.nodestead.feature.maintenance.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.NoServerException

/** Status endpoint of the Nodestead server API. */
internal class StatusApi(private val client: ApiClient) {
    /**
     * `GET /api/status` – server status and version compatibility (public), from the session's server. Without a
     * session it is a [ApiResult.Failure] with [NoServerException] and nothing is sent.
     */
    suspend fun getStatus(): ApiResult<Status> = client.sessionServerCall("/api/status")
}

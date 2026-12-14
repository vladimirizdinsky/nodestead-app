package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.Status

/**
 * `GET /api/status` of the server. In the app this is `NodesteadApi.getStatus()`, built with an injected base URL;
 * the controller does not know where the URL comes from.
 */
fun interface ServerStatusApi {
    suspend fun getStatus(): ApiResult<Status>
}

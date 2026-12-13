package io.github.vladimirizdinsky.nodestead.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json

/** Name of the header that carries the app version (`AppVersion` parameter in `openapi.yaml`). */
const val AppVersionHeader = "X-App-Version"

/**
 * Client of the Nodestead server API.
 *
 * @param httpClient client with the platform engine (OkHttp on Android, Darwin on iOS) or a mock engine in tests
 * @param baseUrl server address, e.g. `https://example.com`
 * @param appVersion version of this app, sent as [AppVersionHeader]
 */
class NodesteadApi(
    httpClient: HttpClient,
    baseUrl: String,
    private val appVersion: String,
) {
    private val client = httpClient.config {
        install(ContentNegotiation) { json(ApiJson) }
    }
    private val baseUrl = baseUrl.trimEnd('/')

    /** `GET /api/status` – server status and version compatibility. */
    suspend fun getStatus(): ApiResult<Status> = apiCall {
        client.get("$baseUrl/api/status") { header(AppVersionHeader, appVersion) }
    }
}

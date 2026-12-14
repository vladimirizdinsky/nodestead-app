package io.github.vladimirizdinsky.nodestead.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json

/** Name of the header that carries the app version (`AppVersion` parameter in `openapi.yaml`). */
const val APP_VERSION_HEADER = "X-App-Version"

/**
 * Client of the Nodestead server API.
 *
 * @param httpClient client with the platform engine (OkHttp on Android, Darwin on iOS) or a mock engine in tests
 * @param baseUrl server address, e.g. `https://example.com`
 * @param appVersion version of this app, sent as [APP_VERSION_HEADER]
 */
class NodesteadApi(
    httpClient: HttpClient,
    baseUrl: String,
    private val appVersion: String,
) {
    private val client = httpClient.config {
        install(ContentNegotiation) { json(apiJson) }
    }
    private val baseUrl = baseUrl.trimEnd('/')

    /** `GET /api/status` – server status and version compatibility. */
    suspend fun getStatus(): ApiResult<Status> = apiCall {
        client.get("$baseUrl/api/status") { header(APP_VERSION_HEADER, appVersion) }
    }
}

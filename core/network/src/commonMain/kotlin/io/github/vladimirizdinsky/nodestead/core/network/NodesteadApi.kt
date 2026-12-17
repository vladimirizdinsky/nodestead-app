package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.User
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.serialization.kotlinx.json.json

/** Name of the header that carries the app version (`AppVersion` parameter in `openapi.yaml`). */
const val APP_VERSION_HEADER = "X-App-Version"

/**
 * Client of the Nodestead server API.
 *
 * Public calls (e.g. [getStatus]) go to [baseUrl]. Authenticated calls go to the server of the current session of
 * [sessionStore] with `Authorization: Bearer <token>`; without a session they return [ApiResult.Unauthorized]
 * without a request, and a `401` answer clears the session (the device was revoked).
 *
 * @param httpClient client with the platform engine (OkHttp on Android, Darwin on iOS) or a mock engine in tests
 * @param baseUrl server address for public calls, e.g. `https://example.com`
 * @param appVersion version of this app, sent as [APP_VERSION_HEADER]
 * @param sessionStore source of the server address and device token of authenticated calls
 */
class NodesteadApi(
    httpClient: HttpClient,
    baseUrl: String,
    private val appVersion: String,
    private val sessionStore: SessionStore,
) {
    private val client = httpClient.config {
        install(ContentNegotiation) { json(apiJson) }
    }
    private val baseUrl = baseUrl.trimEnd('/')

    /** `GET /api/status` – server status and version compatibility (public). */
    suspend fun getStatus(): ApiResult<Status> = apiCall {
        client.get("$baseUrl/api/status") { header(APP_VERSION_HEADER, appVersion) }
    }

    /** `GET /api/me` – the user owning the device token of the session. */
    suspend fun getMe(): ApiResult<User> = authenticatedCall { serverUrl, token ->
        client.get("$serverUrl/api/me") {
            header(APP_VERSION_HEADER, appVersion)
            bearerAuth(token)
        }
    }

    /**
     * Runs an authenticated [request] with the server URL (without a trailing `/`) and token of the current session.
     * A `401` answer clears that session, unless another session was saved meanwhile.
     */
    private suspend inline fun <reified T> authenticatedCall(
        request: (serverUrl: String, token: String) -> HttpResponse,
    ): ApiResult<T> {
        val session = sessionStore.session.value ?: return ApiResult.Unauthorized
        val result = apiCall<T> { request(session.serverUrl.trimEnd('/'), session.token) }
        if (result == ApiResult.Unauthorized && sessionStore.session.value == session) sessionStore.clear()
        return result
    }
}

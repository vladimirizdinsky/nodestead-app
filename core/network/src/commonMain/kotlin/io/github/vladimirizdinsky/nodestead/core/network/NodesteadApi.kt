package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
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
 * Public calls go to the server of the current session, or to [baseUrl] when there is no session yet.
 * Authenticated calls go only to the session's server and send its token as `Authorization: Bearer <token>`;
 * a `401` answer clears the session (e.g. the device was revoked).
 *
 * @param httpClient client with the platform engine (OkHttp on Android, Darwin on iOS) or a mock engine in tests
 * @param sessionStore the current session (server address + device token)
 * @param baseUrl server address used without a session, e.g. `https://example.com`
 * @param appVersion version of this app, sent as [APP_VERSION_HEADER]
 */
class NodesteadApi(
    httpClient: HttpClient,
    private val sessionStore: SessionStore,
    baseUrl: String,
    private val appVersion: String,
) {
    private val client = httpClient.config {
        install(ContentNegotiation) { json(apiJson) }
    }
    private val defaultBaseUrl = baseUrl

    /** `GET /api/status` – server status and version compatibility (public). */
    suspend fun getStatus(): ApiResult<Status> {
        val serverUrl = sessionStore.session.value?.serverUrl ?: defaultBaseUrl
        return apiCall { client.get(url(serverUrl, "/api/status")) { header(APP_VERSION_HEADER, appVersion) } }
    }

    /** `GET /api/me` – the user of the session's device token. */
    suspend fun getMe(): ApiResult<User> = authenticatedCall { session ->
        client.get(url(session.serverUrl, "/api/me")) {
            header(APP_VERSION_HEADER, appVersion)
            bearerAuth(session.token)
        }
    }

    /**
     * Runs [request] with the current session; without a session it is [ApiResult.Unauthorized] and nothing is
     * sent. A `401` clears the session, unless it was replaced in the meantime (e.g. a new login).
     */
    private suspend inline fun <reified T> authenticatedCall(
        request: (Session) -> HttpResponse,
    ): ApiResult<T> {
        val session = sessionStore.session.value ?: return ApiResult.Unauthorized
        val result = apiCall<T> { request(session) }
        if (result == ApiResult.Unauthorized && sessionStore.session.value == session) sessionStore.clear()
        return result
    }

    private fun url(serverUrl: String, path: String) = serverUrl.trimEnd('/') + path
}

package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.serialization.kotlinx.json.json

/** Name of the header that carries the app version (`AppVersion` parameter in `openapi.yaml`). */
const val APP_VERSION_HEADER = "X-App-Version"

/**
 * Shared HTTP infrastructure for the API classes of the features; it knows no endpoint and no feature DTO.
 *
 * Every call sends [APP_VERSION_HEADER], encodes and decodes JSON and maps the response to an [ApiResult]
 * (see [apiCall]). The server address comes from the current session; there is no fixed server.
 * - [publicCall] – to an explicit server, without a token (e.g. redeeming an invitation before a session exists)
 * - [sessionServerCall] – to the session's server, without a token
 * - [authenticatedCall] – to the session's server with `Authorization: Bearer <token>`; a `401` clears the session
 *
 * The `configure` block of a call sets the method, the body and other request details; the path is relative to the
 * server address (e.g. `/api/status`), the caller encodes path parameters.
 *
 * @param httpClient client with the platform engine (OkHttp on Android, Darwin on iOS) or a mock engine in tests
 * @param sessionStore the current session (server address + device token)
 * @param appVersion version of this app, sent as [APP_VERSION_HEADER]

 *
 * The `@PublishedApi internal` members exist only for the public inline call helpers (reified result types); do not
 * make them private.
 */
class ApiClient(
    httpClient: HttpClient,
    @PublishedApi internal val sessionStore: SessionStore,
    @PublishedApi internal val appVersion: String,
) {
    @PublishedApi
    internal val client: HttpClient = httpClient.config {
        install(ContentNegotiation) { json(apiJson) }
    }

    /** Request to [path] on [serverUrl] without a token. */
    suspend inline fun <reified T> publicCall(
        serverUrl: String,
        path: String,
        crossinline configure: HttpRequestBuilder.() -> Unit = {},
    ): ApiResult<T> = apiCall { send(serverUrl, path, configure) }

    /**
     * Request to [path] on the session's server without a token. Without a session it is a [ApiResult.Failure]
     * with [NoServerException] and nothing is sent.
     */
    suspend inline fun <reified T> sessionServerCall(
        path: String,
        crossinline configure: HttpRequestBuilder.() -> Unit = {},
    ): ApiResult<T> {
        val serverUrl = sessionStore.session.value?.serverUrl ?: return ApiResult.Failure(NoServerException())
        return publicCall(serverUrl, path, configure)
    }

    /**
     * Request to [path] on the session's server with the session's token. Without a session it is
     * [ApiResult.Unauthorized] and nothing is sent. A `401` clears the session, unless it was replaced in the
     * meantime (e.g. a new login).
     */
    suspend inline fun <reified T> authenticatedCall(
        path: String,
        crossinline configure: HttpRequestBuilder.() -> Unit = {},
    ): ApiResult<T> {
        val session: Session = sessionStore.session.value ?: return ApiResult.Unauthorized
        val result = apiCall<T> {
            send(session.serverUrl, path) {
                bearerAuth(session.token)
                configure()
            }
        }
        if (result == ApiResult.Unauthorized && sessionStore.session.value == session) sessionStore.clear()
        return result
    }

    @PublishedApi
    internal suspend inline fun send(
        serverUrl: String,
        path: String,
        crossinline configure: HttpRequestBuilder.() -> Unit,
    ) = client.request(serverUrl.trimEnd('/') + path) {
        header(APP_VERSION_HEADER, appVersion)
        configure()
    }
}

/** A call to the session's server was made without a session, so the app does not know any server yet. */
class NoServerException : IllegalStateException("No server: the app is not set up")

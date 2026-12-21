package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.serialization.kotlinx.json.json

/** Name of the header that carries the app version (`AppVersion` parameter in `openapi.yaml`). */
const val APP_VERSION_HEADER = "X-App-Version"

/**
 * Client of the Nodestead server API.
 *
 * The server address comes from the current session; there is no fixed server. Before a session exists, only
 * [redeemInvitation] can be called (with the server address from the invitation link).
 * Authenticated calls send the session's token as `Authorization: Bearer <token>`; a `401` answer clears the session
 * (e.g. the device was revoked).
 *
 * @param httpClient client with the platform engine (OkHttp on Android, Darwin on iOS) or a mock engine in tests
 * @param sessionStore the current session (server address + device token)
 * @param appVersion version of this app, sent as [APP_VERSION_HEADER]
 */
class NodesteadApi(
    httpClient: HttpClient,
    private val sessionStore: SessionStore,
    private val appVersion: String,
) {
    private val client = httpClient.config {
        install(ContentNegotiation) { json(apiJson) }
    }

    /**
     * `GET /api/status` – server status and version compatibility (public), from the session's server. Without a
     * session it is a [ApiResult.Failure] with [NoServerException] and nothing is sent.
     */
    suspend fun getStatus(): ApiResult<Status> {
        val serverUrl = sessionStore.session.value?.serverUrl ?: return ApiResult.Failure(NoServerException())
        return apiCall { client.get(url(serverUrl, "/api/status")) { header(APP_VERSION_HEADER, appVersion) } }
    }

    /**
     * `POST /api/invitations/{code}/redeem` (public) on [serverUrl] – redeems the invitation [code] for [name] and
     * returns the new device token. Error answers (`400`, `404`, `410`, `429`) are [ApiResult.Failure] with an
     * [UnexpectedStatusException]. The caller saves the session.
     */
    suspend fun redeemInvitation(serverUrl: String, code: String, name: String): ApiResult<Redemption> = apiCall {
        client.post(url(serverUrl, "/api/invitations/${code.encodeURLPathPart()}/redeem")) {
            header(APP_VERSION_HEADER, appVersion)
            contentType(ContentType.Application.Json)
            setBody(RedeemRequest(name))
        }
    }

    /** `GET /api/me` – the user of the session's device token. */
    suspend fun getMe(): ApiResult<User> = authenticatedCall { session ->
        client.get(url(session.serverUrl, "/api/me")) {
            header(APP_VERSION_HEADER, appVersion)
            bearerAuth(session.token)
        }
    }

    /**
     * `POST /api/invitations` (admin only) – creates an invitation for a new user with [role], redeemable for
     * [validity]. Error answers (`400`, `403`) are [ApiResult.Failure] with an [UnexpectedStatusException].
     */
    suspend fun createInvitation(role: String, validity: String): ApiResult<Invitation> = authenticatedCall { session ->
        client.post(url(session.serverUrl, "/api/invitations")) {
            header(APP_VERSION_HEADER, appVersion)
            bearerAuth(session.token)
            contentType(ContentType.Application.Json)
            setBody(InvitationRequest(role, validity))
        }
    }

    /** `GET /api/users` (admin only) – all users incl. pending invitations. `403` is a [ApiResult.Failure]. */
    suspend fun listUsers(): ApiResult<UserList> = authenticatedCall { session ->
        client.get(url(session.serverUrl, "/api/users")) {
            header(APP_VERSION_HEADER, appVersion)
            bearerAuth(session.token)
        }
    }

    /**
     * `DELETE /api/users/{id}` (admin only) – revokes the user [id] with all its devices, or a pending invitation.
     * Error answers (`403`, `404`, `409` for the own account) are [ApiResult.Failure] with an
     * [UnexpectedStatusException].
     */
    suspend fun revokeUser(id: String): ApiResult<Unit> = authenticatedCall { session ->
        client.delete(url(session.serverUrl, "/api/users/${id.encodeURLPathPart()}")) {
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

/** A public call was made without a session, so the app does not know any server yet. */
class NoServerException : IllegalStateException("No server: the app is not set up")

package io.github.vladimirizdinsky.nodestead.feature.users.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.UnexpectedStatusException
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart

/** User management endpoints of the Nodestead server API (admin only). */
internal class UsersApi(private val client: ApiClient) {
    /**
     * `POST /api/invitations` (admin only) – creates an invitation for a new user with [role], redeemable for
     * [validity]. Error answers (`400`, `403`) are [ApiResult.Failure] with an [UnexpectedStatusException].
     */
    suspend fun createInvitation(role: String, validity: String): ApiResult<Invitation> =
        client.authenticatedCall("/api/invitations") {
            method = HttpMethod.Post
            contentType(ContentType.Application.Json)
            setBody(InvitationRequest(role, validity))
        }

    /** `GET /api/users` (admin only) – all users incl. pending invitations. `403` is a [ApiResult.Failure]. */
    suspend fun listUsers(): ApiResult<UserList> = client.authenticatedCall("/api/users")

    /**
     * `DELETE /api/users/{id}` (admin only) – revokes the user [id] with all its devices, or a pending invitation.
     * Error answers (`403`, `404`, `409` for the own account) are [ApiResult.Failure] with an
     * [UnexpectedStatusException].
     */
    suspend fun revokeUser(id: String): ApiResult<Unit> =
        client.authenticatedCall("/api/users/${id.encodeURLPathPart()}") { method = HttpMethod.Delete }
}

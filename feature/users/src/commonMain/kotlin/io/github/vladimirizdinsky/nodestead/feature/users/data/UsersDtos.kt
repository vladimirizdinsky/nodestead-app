package io.github.vladimirizdinsky.nodestead.feature.users.data

import kotlinx.serialization.Serializable

/**
 * Body of `POST /api/invitations` (`InvitationRequest` in `openapi.yaml`); [role] is `admin`, `user` or `visitor`,
 * [validity] one of `15m`, `1h`, `3h`, `6h`, `12h`.
 */
@Serializable
internal data class InvitationRequest(
    val role: String,
    val validity: String,
)

/**
 * Answer of `POST /api/invitations` (`Invitation` in `openapi.yaml`): the one-time [code], the invitation [link]
 * `<server URL>/invite/<code>` and [expiresAt] (ISO 8601 date-time). [toString] hides the code and the link.
 */
@Serializable
internal data class Invitation(
    val code: String,
    val link: String,
    val expiresAt: String,
    val userId: String,
) {
    override fun toString(): String = "Invitation(code=***, link=***, expiresAt=$expiresAt, userId=$userId)"
}

/** Body of `GET /api/users` (`UserList` in `openapi.yaml`). */
@Serializable
internal data class UserList(val users: List<UserEntry>)

/**
 * A user or a pending invitation (`UserEntry` in `openapi.yaml`): [name] is empty and [expiresAt] (ISO 8601
 * date-time) is set while the invitation is pending; [role] is `admin`, `user` or `visitor`.
 */
@Serializable
internal data class UserEntry(
    val id: String,
    val name: String,
    val role: String,
    val expiresAt: String? = null,
)

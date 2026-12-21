package io.github.vladimirizdinsky.nodestead.core.network

import kotlinx.serialization.Serializable

/** Body of `GET /api/status` (`Status` in `openapi.yaml`). */
@Serializable
data class Status(
    val apiVersion: String,
    val minAppVersion: String,
    val latestAppVersion: String,
    val maintenance: Maintenance,
)

/** Maintenance state (`Maintenance` in `openapi.yaml`). `until` is an ISO 8601 date-time. */
@Serializable
data class Maintenance(
    val active: Boolean,
    val message: String? = null,
    val until: String? = null,
)

/** Body of a `503` maintenance response (`MaintenanceStatus` in `openapi.yaml`). */
@Serializable
data class MaintenanceStatus(
    val maintenance: Maintenance,
)

/** Body of `GET /api/me` (`User` in `openapi.yaml`); [role] is `admin`, `user` or `visitor`. */
@Serializable
data class User(
    val id: String,
    val name: String,
    val role: String,
)

/** Body of `POST /api/invitations/{code}/redeem` (`RedeemRequest` in `openapi.yaml`). */
@Serializable
data class RedeemRequest(val name: String)

/** Answer of `POST /api/invitations/{code}/redeem` (`Redemption` in `openapi.yaml`); [token] is returned only once. */
@Serializable
data class Redemption(
    val token: String,
    val user: User,
) {
    override fun toString(): String = "Redemption(token=***, user=$user)"
}

/**
 * Body of `POST /api/invitations` (`InvitationRequest` in `openapi.yaml`); [role] is `admin`, `user` or `visitor`,
 * [validity] one of `15m`, `1h`, `3h`, `6h`, `12h`.
 */
@Serializable
data class InvitationRequest(
    val role: String,
    val validity: String,
)

/**
 * Answer of `POST /api/invitations` (`Invitation` in `openapi.yaml`): the one-time [code], the invitation [link]
 * `<server URL>/invite/<code>` and [expiresAt] (ISO 8601 date-time). [toString] hides the code and the link.
 */
@Serializable
data class Invitation(
    val code: String,
    val link: String,
    val expiresAt: String,
    val userId: String,
) {
    override fun toString(): String = "Invitation(code=***, link=***, expiresAt=$expiresAt, userId=$userId)"
}

/** Body of `GET /api/users` (`UserList` in `openapi.yaml`). */
@Serializable
data class UserList(val users: List<UserEntry>)

/**
 * A user or a pending invitation (`UserEntry` in `openapi.yaml`): [name] is empty and [expiresAt] (ISO 8601
 * date-time) is set while the invitation is pending; [role] is `admin`, `user` or `visitor`.
 */
@Serializable
data class UserEntry(
    val id: String,
    val name: String,
    val role: String,
    val expiresAt: String? = null,
)

package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.serialization.Serializable

/**
 * The app's login on a server: the server address, the device token sent as `Authorization: Bearer <token>`
 * and the user the token belongs to. [toString] hides the token, so a logged session never leaks it.
 */
@Serializable
data class Session(
    val serverUrl: String,
    val token: String,
    val user: SessionUser,
) {
    override fun toString(): String = "Session(serverUrl=$serverUrl, token=***, user=$user)"
}

/** The user of a [Session] (`User` in `openapi.yaml`); [role] is `admin`, `user` or `visitor`. */
@Serializable
data class SessionUser(
    val id: String,
    val name: String,
    val role: String,
)

/** [SessionUser.role] of an administrator. */
const val ADMIN_ROLE = "admin"

/** Whether the user is an administrator (may e.g. invite others). */
val SessionUser.isAdmin: Boolean
    get() = role == ADMIN_ROLE

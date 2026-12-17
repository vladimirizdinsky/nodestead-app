package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The app's login on a server: the [serverUrl] it was invited to, the device [token] sent as
 * `Authorization: Bearer <token>` and the [user] owning the token.
 */
@Serializable
data class Session(
    val serverUrl: String,
    val token: String,
    val user: User,
) {
    /** Never prints the token. */
    override fun toString(): String = "Session(serverUrl=$serverUrl, token=***, user=$user)"
}

/** A user of the server (`User` in `openapi.yaml`). */
@Serializable
data class User(
    val id: String,
    val name: String,
    val role: Role,
)

/** Role of a [User] (`Role` in `openapi.yaml`). */
@Serializable
enum class Role {
    /** Everything, incl. invitations and users. */
    @SerialName("admin")
    ADMIN,

    /** Uses devices. */
    @SerialName("user")
    USER,

    /** Read-only. */
    @SerialName("visitor")
    VISITOR,
}

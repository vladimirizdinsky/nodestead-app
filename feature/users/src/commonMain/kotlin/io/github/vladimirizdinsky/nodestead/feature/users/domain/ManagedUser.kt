package io.github.vladimirizdinsky.nodestead.feature.users.domain

import kotlin.time.Instant

/** An entry of the user list an admin manages: a [Member] or a [PendingInvitation]. Both can be revoked by [id]. */
sealed interface ManagedUser {
    val id: String
    val role: InvitationRole

    /** A user who has joined; [isSelf] is the account of this app, which cannot be revoked. */
    data class Member(
        override val id: String,
        val name: String,
        override val role: InvitationRole,
        val isSelf: Boolean = false,
    ) : ManagedUser

    /** An invitation that was not redeemed yet; it can be redeemed until [expiresAt]. */
    data class PendingInvitation(
        override val id: String,
        override val role: InvitationRole,
        val expiresAt: Instant,
    ) : ManagedUser
}

/** Why a request about users failed. */
enum class UsersError {
    /** The user is not an admin (`403`). */
    Forbidden,

    /** The server is in maintenance (`503`). */
    ServerUnavailable,

    /** The server could not be reached (network error). */
    ServerUnreachable,

    /** Any other unexpected answer. */
    Unexpected,
}

/** Outcome of loading the user list. */
sealed interface LoadUsersResult {
    data class Loaded(val users: List<ManagedUser>) : LoadUsersResult

    data class Failed(val error: UsersError) : LoadUsersResult
}

/** Outcome of revoking a user or an invitation. */
sealed interface RevokeUserResult {
    /** The user is gone (also when it was already gone, e.g. an expired invitation). */
    data object Revoked : RevokeUserResult

    data class Failed(val error: UsersError) : RevokeUserResult
}

package io.github.vladimirizdinsky.nodestead.feature.users.domain

import kotlin.time.Instant

/** Role of a user (also of an invited one). */
enum class InvitationRole { Admin, User, Visitor }

/** How long an invitation can be redeemed; [DEFAULT] is one hour. */
enum class InvitationValidity {
    FifteenMinutes,
    OneHour,
    ThreeHours,
    SixHours,
    TwelveHours,
    ;

    companion object {
        val DEFAULT = OneHour
    }
}

/**
 * A created invitation: the [link] to share (also shown as a QR code) and when it [expiresAt]. Kept only in memory –
 * the link is a one-time secret; [toString] hides it.
 */
data class CreatedInvitation(val link: String, val expiresAt: Instant) {
    override fun toString(): String = "CreatedInvitation(link=***, expiresAt=$expiresAt)"
}

/** Outcome of creating an invitation. */
sealed interface CreateInvitationResult {
    data class Created(val invitation: CreatedInvitation) : CreateInvitationResult

    /** The user is not an admin (`403`). */
    data object Forbidden : CreateInvitationResult

    /** The server is in maintenance (`503`). */
    data object ServerUnavailable : CreateInvitationResult

    /** The server could not be reached (network error). */
    data object ServerUnreachable : CreateInvitationResult

    /** Any other unexpected answer. */
    data object UnexpectedError : CreateInvitationResult
}

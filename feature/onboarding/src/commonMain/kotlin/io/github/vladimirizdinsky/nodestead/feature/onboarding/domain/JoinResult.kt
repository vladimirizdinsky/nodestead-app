package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** Outcome of joining a server with an invitation. */
sealed interface JoinResult {
    /** The invitation was redeemed and the session saved. */
    data object Joined : JoinResult

    /** The pasted text is not a usable invitation link. */
    data class InvalidLink(val error: InvitationLinkError) : JoinResult

    /** The server rejected the name (`400`). */
    data object InvalidName : JoinResult

    /** The invitation is unknown (`404`); the server may also answer this for an expired invitation. */
    data object InvitationNotFound : JoinResult

    /** The invitation expired or was already used (`410`). */
    data object InvitationExpired : JoinResult

    /** Too many attempts (`429`). */
    data object TooManyAttempts : JoinResult

    /** The server is in maintenance (`503`). */
    data object ServerUnavailable : JoinResult

    /** The server could not be reached (network error). */
    data object ServerUnreachable : JoinResult

    /** Any other unexpected answer. */
    data object UnexpectedError : JoinResult
}

package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.ManagedUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersError

/**
 * Everything the users screen renders: the loaded [users] (or [loadError]), the user waiting for the revoke
 * confirmation ([userToRevoke], with [revokeError] of the last attempt) and whether the invite screen is open.
 */
data class UsersUiState(
    val isLoading: Boolean = false,
    val users: List<ManagedUser> = emptyList(),
    val loadError: UsersError? = null,
    val userToRevoke: ManagedUser? = null,
    val isRevoking: Boolean = false,
    val revokeError: UsersError? = null,
    val isInviting: Boolean = false,
) {
    val members: List<ManagedUser.Member> get() = users.filterIsInstance<ManagedUser.Member>()
    val invitations: List<ManagedUser.PendingInvitation>
        get() = users.filterIsInstance<ManagedUser.PendingInvitation>()
}

/** User intents sent to [UsersViewModel.onIntent]. */
sealed interface UsersIntent {
    /** Load the list again (e.g. after an error). */
    data object Refresh : UsersIntent

    /** Ask for a confirmation to revoke [user]; ignored for the own account. */
    data class RevokeRequested(val user: ManagedUser) : UsersIntent

    data object RevokeConfirmed : UsersIntent

    data object RevokeDismissed : UsersIntent

    /** Open the invite screen. */
    data object AddUser : UsersIntent

    /** The invite screen was closed; the list is loaded again (it may contain a new invitation). */
    data object InviteClosed : UsersIntent

    /** Leave the users screen. */
    data object Close : UsersIntent
}

/** One-off events of [UsersViewModel]. */
sealed interface UsersEffect {
    /** The screen was closed. */
    data object Closed : UsersEffect
}

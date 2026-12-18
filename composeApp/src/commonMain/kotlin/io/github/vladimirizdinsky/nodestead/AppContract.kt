package io.github.vladimirizdinsky.nodestead

/** Top-level screens of the app, chosen by [App]. */
enum class AppScreen {
    /** No session yet (or it was cleared), or the user is joining another server: onboarding. */
    NeedsOnboarding,

    /** A session exists: the app content (behind the maintenance check). */
    Ready,

    /** An admin invites someone (`feature:users`, behind the maintenance check). */
    Invite,
}

/**
 * Everything [App] renders. [hasSession] follows the stored session; [isReplacingSession] is `true` after the user
 * agreed to join with an opened invitation while the current session stays until the join succeeds;
 * [invitationToConfirm] is the invitation the user is asked about. [canInvite] is `true` for an admin, who may open
 * the invite screen ([isInviteOpen]).
 */
data class AppUiState(
    val hasSession: Boolean = false,
    val isReplacingSession: Boolean = false,
    val invitationToConfirm: String? = null,
    val canInvite: Boolean = false,
    val isInviteOpen: Boolean = false,
) {
    /** Onboarding without a session or while joining another server, otherwise the invite screen or the content. */
    val screen: AppScreen
        get() = when {
            !hasSession || isReplacingSession -> AppScreen.NeedsOnboarding
            isInviteOpen -> AppScreen.Invite
            else -> AppScreen.Ready
        }
}

/** Actions of the app shell. */
sealed interface AppIntent {
    /** The app was opened with [uri] (e.g. `nodestead://invite?link=…` from the server's invite page). */
    data class DeepLinkOpened(val uri: String) : AppIntent

    /** The user agreed to join with [AppUiState.invitationToConfirm]; the current session stays until then. */
    data object ReplaceSessionConfirmed : AppIntent

    /** The user kept the current session. */
    data object ReplaceSessionDismissed : AppIntent

    /** Onboarding joined a server; its session replaced the previous one. */
    data object OnboardingJoined : AppIntent

    /** The user left onboarding; the app returns to the current session. */
    data object OnboardingCancelled : AppIntent

    /** Open the invite screen (admins only). */
    data object OpenInvite : AppIntent

    /** Leave the invite screen. */
    data object CloseInvite : AppIntent
}

package io.github.vladimirizdinsky.nodestead

/** Top-level screens of the app, chosen by [App]. */
enum class AppScreen {
    /** No session yet (or it was cleared), or the user is joining another server: onboarding. */
    NeedsOnboarding,

    /** A session exists: the app content (behind the maintenance check). */
    Ready,
}

/**
 * Everything [App] renders. [hasSession] follows the stored session; [isReplacingSession] is `true` after the user
 * agreed to join with an opened invitation while the current session stays until the join succeeds;
 * [invitationToConfirm] is the invitation the user is asked about.
 */
data class AppUiState(
    val hasSession: Boolean = false,
    val isReplacingSession: Boolean = false,
    val invitationToConfirm: String? = null,
) {
    /** Onboarding without a session or while joining another server, otherwise the app content. */
    val screen: AppScreen
        get() = if (hasSession && !isReplacingSession) AppScreen.Ready else AppScreen.NeedsOnboarding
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
}

package io.github.vladimirizdinsky.nodestead

/** Top-level screens of the app, chosen by [App]. */
enum class AppScreen {
    /** No session yet (or it was cleared): onboarding with an invitation link. */
    NeedsOnboarding,

    /** A session exists: the app content (behind the maintenance check). */
    Ready,
}

/**
 * Everything [App] renders: which top-level [screen] is shown and, when an invitation was opened while a session
 * exists, the [invitationToConfirm] the user is asked about before the session is replaced.
 */
data class AppUiState(
    val screen: AppScreen = AppScreen.NeedsOnboarding,
    val invitationToConfirm: String? = null,
)

/** Actions of the app shell. */
sealed interface AppIntent {
    /** The app was opened with [uri] (e.g. `nodestead://invite?link=…` from the server's invite page). */
    data class DeepLinkOpened(val uri: String) : AppIntent

    /** The user agreed to leave the current session and join with [AppUiState.invitationToConfirm]. */
    data object ReplaceSessionConfirmed : AppIntent

    /** The user kept the current session. */
    data object ReplaceSessionDismissed : AppIntent
}

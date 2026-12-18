package io.github.vladimirizdinsky.nodestead

/** Top-level screens of the app, chosen by [App]. */
enum class AppScreen {
    /** No session yet (or it was cleared): onboarding with an invitation link. */
    NeedsOnboarding,

    /** A session exists: the app content (behind the maintenance check). */
    Ready,

    /** An admin invites someone (`feature:users`, behind the maintenance check). */
    Invite,
}

/** Everything [App] renders: which top-level [screen] is shown and whether the user may [canInvite] others. */
data class AppUiState(
    val screen: AppScreen = AppScreen.NeedsOnboarding,
    val canInvite: Boolean = false,
)

/** User intents sent to [AppViewModel.onIntent]. */
sealed interface AppIntent {
    /** Open the invite screen (admins only). */
    data object OpenInvite : AppIntent

    /** Leave the invite screen. */
    data object CloseInvite : AppIntent
}

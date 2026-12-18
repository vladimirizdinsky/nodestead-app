package io.github.vladimirizdinsky.nodestead

/** Top-level screens of the app, chosen by [App]. */
enum class AppScreen {
    /** No session yet (or it was cleared): onboarding with an invitation link. */
    NeedsOnboarding,

    /** A session exists: the app content (behind the maintenance check). */
    Ready,
}

/** Everything [App] renders: which top-level [screen] is shown. */
data class AppUiState(val screen: AppScreen = AppScreen.NeedsOnboarding)

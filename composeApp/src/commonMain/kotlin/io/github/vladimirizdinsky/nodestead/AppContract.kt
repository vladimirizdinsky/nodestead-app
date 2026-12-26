package io.github.vladimirizdinsky.nodestead

/** Top-level screens of the app, chosen by [App]. */
enum class AppScreen {
    /** No session yet (or it was cleared), or the user is joining another server: onboarding. */
    NeedsOnboarding,

    /** A session exists: the tabs with the bottom bar (behind the maintenance check). */
    Ready,

    /** An admin manages users (`feature:users`, behind the maintenance check). */
    Users,
}

/** Tabs of the bottom bar on [AppScreen.Ready]. */
enum class AppTab {
    /** The devices (start tab). */
    Devices,

    /** Further options, e.g. the users screen for an admin. */
    More,
}

/**
 * Everything [App] renders. [hasSession] follows the stored session; [isReplacingSession] is `true` after the user
 * agreed to join with an opened invitation while the current session stays until the join succeeds;
 * [invitationToConfirm] is the invitation the user is asked about. [canManageUsers] is `true` for an admin, who may
 * open the users screen ([isUsersOpen]) from [AppTab.More]. [selectedTab] is the tab shown on [AppScreen.Ready].
 */
data class AppUiState(
    val hasSession: Boolean = false,
    val isReplacingSession: Boolean = false,
    val invitationToConfirm: String? = null,
    val canManageUsers: Boolean = false,
    val isUsersOpen: Boolean = false,
    val selectedTab: AppTab = AppTab.Devices,
) {
    /** Onboarding without a session or while joining another server, otherwise the users screen or the content. */
    val screen: AppScreen
        get() = when {
            !hasSession || isReplacingSession -> AppScreen.NeedsOnboarding
            isUsersOpen -> AppScreen.Users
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

    /** The user selected [tab] in the bottom bar. */
    data class TabSelected(val tab: AppTab) : AppIntent

    /** System back on the tabs: from [AppTab.More] back to [AppTab.Devices]. */
    data object BackPressed : AppIntent

    /** Open the users screen (admins only, from [AppTab.More]). */
    data object OpenUsers : AppIntent

    /** Leave the users screen. */
    data object CloseUsers : AppIntent
}

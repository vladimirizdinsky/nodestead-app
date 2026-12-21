package io.github.vladimirizdinsky.nodestead

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.isAdmin
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.OpenInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ParseInviteDeepLinkUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * App state (MVI): [AppScreen.NeedsOnboarding] without a session, [AppScreen.Ready] with one; follows the session
 * from [observeSession] (saved by onboarding, cleared on logout). The first state is taken from the current session,
 * so the app never shows onboarding for a moment when a session exists.
 *
 * An invite deep link ([AppIntent.DeepLinkOpened]) is handed to onboarding right away without a session; with a
 * session the user is asked first. [AppIntent.ReplaceSessionConfirmed] shows onboarding with the link while the
 * current session stays: a successful join ([AppIntent.OnboardingJoined]) has already saved the new session, and
 * [AppIntent.OnboardingCancelled] returns to the current one. An admin can open [AppScreen.Users]; other roles never
 * get there. The shell has no one-off events, so there is no `Effect`.
 */
class AppViewModel(
    observeSession: ObserveSessionUseCase,
    private val parseInviteDeepLink: ParseInviteDeepLinkUseCase,
    private val openInvitation: OpenInvitationUseCase,
) : ViewModel() {
    private val session = observeSession()

    private val _state = MutableStateFlow(reduce(AppUiState(), session.value))
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { session.collect { current -> _state.update { reduce(it, current) } } }
    }

    fun onIntent(intent: AppIntent) {
        when (intent) {
            is AppIntent.DeepLinkOpened -> openDeepLink(intent.uri)
            AppIntent.ReplaceSessionConfirmed -> replaceSession()
            AppIntent.ReplaceSessionDismissed,
            AppIntent.OnboardingJoined,
            AppIntent.OnboardingCancelled,
            AppIntent.OpenUsers,
            AppIntent.CloseUsers,
            -> _state.update { reduce(it, intent) }
        }
    }

    private fun openDeepLink(uri: String) {
        val link = parseInviteDeepLink(uri) ?: return
        if (session.value == null) {
            openInvitation(link)
        } else {
            _state.update { reduce(it, InvitationOpened(link)) }
        }
    }

    private fun replaceSession() {
        val link = _state.value.invitationToConfirm ?: return
        openInvitation(link)
        _state.update { reduce(it, AppIntent.ReplaceSessionConfirmed) }
    }
}

/** A valid invitation link opened while a session exists. */
internal data class InvitationOpened(val link: String)

/**
 * Reducer: the state for the current [session]; without one there is nothing to replace. The users screen stays open
 * only for an admin.
 */
internal fun reduce(state: AppUiState, session: Session?): AppUiState {
    val canManageUsers = session?.user?.isAdmin == true
    return state.copy(
        hasSession = session != null,
        isReplacingSession = state.isReplacingSession && session != null,
        canManageUsers = canManageUsers,
        isUsersOpen = state.isUsersOpen && canManageUsers,
    )
}

/** Reducer: ask about [opened] before replacing the session. */
internal fun reduce(state: AppUiState, opened: InvitationOpened): AppUiState =
    state.copy(invitationToConfirm = opened.link)

/** Reducer: answers to the question, the end of onboarding and the users screen. */
internal fun reduce(state: AppUiState, intent: AppIntent): AppUiState = when (intent) {
    AppIntent.ReplaceSessionConfirmed ->
        state.copy(invitationToConfirm = null, isReplacingSession = true, isUsersOpen = false)
    AppIntent.ReplaceSessionDismissed -> state.copy(invitationToConfirm = null)
    AppIntent.OnboardingJoined, AppIntent.OnboardingCancelled -> state.copy(isReplacingSession = false)
    AppIntent.OpenUsers ->
        if (state.canManageUsers && state.screen == AppScreen.Ready) state.copy(isUsersOpen = true) else state
    AppIntent.CloseUsers -> state.copy(isUsersOpen = false)
    is AppIntent.DeepLinkOpened -> state
}

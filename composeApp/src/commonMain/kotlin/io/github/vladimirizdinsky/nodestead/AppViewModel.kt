package io.github.vladimirizdinsky.nodestead

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.isAdmin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * App state (MVI): [AppScreen.NeedsOnboarding] without a session, [AppScreen.Ready] with one; follows the session
 * from [observeSession] (saved by onboarding, cleared on logout). The first state is taken from the current session,
 * so the app never shows onboarding for a moment when a session exists. An admin can open [AppScreen.Invite]; other
 * roles never get there. The app shell has no one-off events, so there is no `Effect`; the state changes only through
 * [reduce].
 */
class AppViewModel(observeSession: ObserveSessionUseCase) : ViewModel() {
    private val session = observeSession()

    private val _state = MutableStateFlow(reduce(AppUiState(), session.value))
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { session.collect { current -> _state.update { reduce(it, current) } } }
    }

    fun onIntent(intent: AppIntent) {
        _state.update { reduce(it, intent) }
    }
}

/** Reducer: the state for the current [session]; the invite screen stays open only for an admin. */
internal fun reduce(state: AppUiState, session: Session?): AppUiState {
    val canInvite = session?.user?.isAdmin == true
    val screen = when {
        session == null -> AppScreen.NeedsOnboarding
        state.screen == AppScreen.Invite && canInvite -> AppScreen.Invite
        else -> AppScreen.Ready
    }
    return state.copy(screen = screen, canInvite = canInvite)
}

/** Reducer: the state after [intent]. */
internal fun reduce(state: AppUiState, intent: AppIntent): AppUiState = when (intent) {
    AppIntent.OpenInvite ->
        if (state.canInvite && state.screen == AppScreen.Ready) state.copy(screen = AppScreen.Invite) else state
    AppIntent.CloseInvite ->
        if (state.screen == AppScreen.Invite) state.copy(screen = AppScreen.Ready) else state
}

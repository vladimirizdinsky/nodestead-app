package io.github.vladimirizdinsky.nodestead

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * App state (MVI): [AppScreen.NeedsOnboarding] without a session, [AppScreen.Ready] with one; follows the session
 * from [observeSession] (saved by onboarding, cleared on logout). The first state is taken from the current session,
 * so the app never shows onboarding for a moment when a session exists. The app shell has no user actions yet, so
 * there is no `Intent` / `Effect`; the state changes only through [reduce].
 */
class AppViewModel(observeSession: ObserveSessionUseCase) : ViewModel() {
    private val session = observeSession()

    private val _state = MutableStateFlow(reduce(AppUiState(), session.value))
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { session.collect { current -> _state.update { reduce(it, current) } } }
    }
}

/** Reducer: the state for the current [session]. */
internal fun reduce(state: AppUiState, session: Session?): AppUiState =
    state.copy(screen = if (session == null) AppScreen.NeedsOnboarding else AppScreen.Ready)

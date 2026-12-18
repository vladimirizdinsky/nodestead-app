package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Onboarding (MVI): the user pastes the invitation link, enters a name and joins. Editing a field clears the last
 * error; [OnboardingIntent.Join] runs [joinServer] once at a time; a successful join clears the form and, when it
 * replaced a session, emits [OnboardingEffect.Joined].
 * An invitation opened from outside (a deep link, [observeOpenedInvitations]) is filled in like a pasted link.
 * While a session exists ([observeSession]), [OnboardingIntent.Cancel] clears the form and emits
 * [OnboardingEffect.Cancelled]; the session is replaced only by a successful join.
 */
class OnboardingViewModel(
    private val joinServer: JoinServerUseCase,
    observeOpenedInvitations: ObserveOpenedInvitationsUseCase,
    observeSession: ObserveSessionUseCase,
) : ViewModel() {
    private val session = observeSession()

    private val _state = MutableStateFlow(reduce(OnboardingUiState(), SessionChanged(session.value != null)))
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    private val _effects = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<OnboardingEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            session.collect { session -> _state.update { reduce(it, SessionChanged(session != null)) } }
        }
        viewModelScope.launch {
            observeOpenedInvitations().collect { link ->
                _state.update { reduce(it, OnboardingIntent.LinkChanged(link)) }
            }
        }
    }

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.LinkChanged, is OnboardingIntent.NameChanged -> _state.update { reduce(it, intent) }
            OnboardingIntent.Join -> join()
            OnboardingIntent.Cancel -> cancel()
        }
    }

    private fun cancel() {
        val current = _state.value
        if (!current.canCancel || current.isJoining) return
        _state.update { reduce(it, OnboardingIntent.Cancel) }
        _effects.trySend(OnboardingEffect.Cancelled)
    }

    private fun join() {
        val current = _state.value
        if (!current.canJoin) return
        _state.update { reduce(it, OnboardingIntent.Join) }
        viewModelScope.launch {
            val result = joinServer(current.link, current.name)
            _state.update { reduce(it, result) }
            // only a join that replaced a session is reported: a first join switches the app by the saved session,
            // and an unread effect would stay buffered and end a later replacement right after it starts
            if (result == JoinResult.Joined && current.canCancel) _effects.send(OnboardingEffect.Joined)
        }
    }
}

/** State after [intent] (input changes, start of a join). */
internal fun reduce(state: OnboardingUiState, intent: OnboardingIntent): OnboardingUiState = when (intent) {
    is OnboardingIntent.LinkChanged -> state.copy(link = intent.link, error = null)
    is OnboardingIntent.NameChanged -> state.copy(name = intent.name, error = null)
    OnboardingIntent.Join -> state.copy(isJoining = true, error = null)
    OnboardingIntent.Cancel -> OnboardingUiState(canCancel = state.canCancel)
}

/** Whether a session exists, i.e. whether onboarding can be left. */
internal data class SessionChanged(val hasSession: Boolean)

/** State after the session appeared or disappeared. */
internal fun reduce(state: OnboardingUiState, change: SessionChanged): OnboardingUiState =
    state.copy(canCancel = change.hasSession)

/** State after a finished join; a successful one clears the form for the next onboarding. */
internal fun reduce(state: OnboardingUiState, result: JoinResult): OnboardingUiState = when (result) {
    JoinResult.Joined -> OnboardingUiState(canCancel = state.canCancel)
    else -> state.copy(isJoining = false, error = result)
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
 * error; [OnboardingIntent.Join] runs [joinServer] once at a time and emits [OnboardingEffect.Joined] on success.
 * An invitation opened from outside (a deep link, [observeOpenedInvitations]) is filled in like a pasted link.
 */
class OnboardingViewModel(
    private val joinServer: JoinServerUseCase,
    observeOpenedInvitations: ObserveOpenedInvitationsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    private val _effects = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<OnboardingEffect> = _effects.receiveAsFlow()

    init {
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
        }
    }

    private fun join() {
        val current = _state.value
        if (!current.canJoin) return
        _state.update { reduce(it, OnboardingIntent.Join) }
        viewModelScope.launch {
            val result = joinServer(current.link, current.name)
            _state.update { reduce(it, result) }
            if (result == JoinResult.Joined) _effects.send(OnboardingEffect.Joined)
        }
    }
}

/** State after [intent] (input changes, start of a join). */
internal fun reduce(state: OnboardingUiState, intent: OnboardingIntent): OnboardingUiState = when (intent) {
    is OnboardingIntent.LinkChanged -> state.copy(link = intent.link, error = null)
    is OnboardingIntent.NameChanged -> state.copy(name = intent.name, error = null)
    OnboardingIntent.Join -> state.copy(isJoining = true, error = null)
}

/** State after a finished join. */
internal fun reduce(state: OnboardingUiState, result: JoinResult): OnboardingUiState =
    state.copy(isJoining = false, error = result.takeUnless { it == JoinResult.Joined })

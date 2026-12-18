package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Invite screen (MVI): the admin picks a role and a validity (one hour by default) and creates an invitation; the
 * result (link + expiry) is kept only in [state] and dropped on [InviteIntent.NewInvitation] or [InviteIntent.Close].
 */
class InviteViewModel(private val createInvitation: CreateInvitationUseCase) : ViewModel() {
    private val _state = MutableStateFlow(InviteUiState())
    val state: StateFlow<InviteUiState> = _state.asStateFlow()

    private val _effects = Channel<InviteEffect>(Channel.BUFFERED)
    val effects: Flow<InviteEffect> = _effects.receiveAsFlow()

    private var creating: Job? = null

    fun onIntent(intent: InviteIntent) {
        when (intent) {
            is InviteIntent.RoleSelected, is InviteIntent.ValiditySelected, InviteIntent.NewInvitation ->
                _state.update { reduce(it, intent) }
            InviteIntent.Create -> create()
            InviteIntent.CopyLink -> _state.value.invitation?.let { send(InviteEffect.CopyLink(it.link)) }
            InviteIntent.ShareLink -> _state.value.invitation?.let { send(InviteEffect.ShareLink(it.link)) }
            InviteIntent.Close -> {
                // a running request must not bring the invitation back after closing
                creating?.cancel()
                _state.update { reduce(it, intent) }
                send(InviteEffect.Closed)
            }
        }
    }

    private fun create() {
        val current = _state.value
        if (current.isCreating || current.invitation != null) return
        _state.update { reduce(it, InviteIntent.Create) }
        creating = viewModelScope.launch {
            val result = createInvitation(current.role, current.validity)
            _state.update { reduce(it, result) }
        }
    }

    private fun send(effect: InviteEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}

/** State after [intent] (form changes, start of a request, leaving the result or the screen). */
internal fun reduce(state: InviteUiState, intent: InviteIntent): InviteUiState = when (intent) {
    is InviteIntent.RoleSelected -> if (state.isCreating) state else state.copy(role = intent.role, error = null)
    is InviteIntent.ValiditySelected ->
        if (state.isCreating) state else state.copy(validity = intent.validity, error = null)
    InviteIntent.Create -> state.copy(isCreating = true, error = null)
    InviteIntent.NewInvitation -> state.copy(invitation = null, error = null)
    InviteIntent.Close -> InviteUiState()
    InviteIntent.CopyLink, InviteIntent.ShareLink -> state
}

/** State after a finished request. */
internal fun reduce(state: InviteUiState, result: CreateInvitationResult): InviteUiState = when (result) {
    is CreateInvitationResult.Created -> state.copy(isCreating = false, invitation = result.invitation, error = null)
    else -> state.copy(isCreating = false, error = result)
}

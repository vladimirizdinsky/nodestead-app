package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.ManagedUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserUseCase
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
 * Users screen (MVI): loads the users and pending invitations when created and revokes one after a confirmation.
 * The own account cannot be revoked. A revoked user's app gets `401` and returns to onboarding by itself.
 */
class UsersViewModel(
    private val loadUsers: LoadUsersUseCase,
    private val revokeUser: RevokeUserUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(UsersUiState())
    val state: StateFlow<UsersUiState> = _state.asStateFlow()

    private val _effects = Channel<UsersEffect>(Channel.BUFFERED)
    val effects: Flow<UsersEffect> = _effects.receiveAsFlow()

    private var loading: Job? = null

    init {
        load()
    }

    fun onIntent(intent: UsersIntent) {
        when (intent) {
            UsersIntent.Refresh -> load()
            UsersIntent.RevokeConfirmed -> revoke()
            is UsersIntent.RevokeRequested, UsersIntent.RevokeDismissed, UsersIntent.AddUser ->
                _state.update { reduce(it, intent) }
            UsersIntent.InviteClosed -> {
                _state.update { reduce(it, intent) }
                load()
            }
            UsersIntent.Close -> viewModelScope.launch { _effects.send(UsersEffect.Closed) }
        }
    }

    private fun load() {
        loading?.cancel()
        _state.update { reduce(it, UsersIntent.Refresh) }
        loading = viewModelScope.launch {
            val result = loadUsers()
            _state.update { reduce(it, result) }
        }
    }

    private fun revoke() {
        val current = _state.value
        val user = current.userToRevoke ?: return
        if (current.isRevoking || user.isOwnAccount) return
        _state.update { reduce(it, UsersIntent.RevokeConfirmed) }
        viewModelScope.launch {
            val result = revokeUser(user.id)
            _state.update { reduce(it, result) }
            if (result == RevokeUserResult.Revoked) load()
        }
    }
}

private val ManagedUser.isOwnAccount: Boolean
    get() = this is ManagedUser.Member && isSelf

/** State after [intent] (start of a request, the confirmation dialog, the invite screen). */
internal fun reduce(state: UsersUiState, intent: UsersIntent): UsersUiState = when (intent) {
    UsersIntent.Refresh -> state.copy(isLoading = true, loadError = null)
    is UsersIntent.RevokeRequested -> if (state.isRevoking || intent.user.isOwnAccount) {
        state
    } else {
        state.copy(userToRevoke = intent.user, revokeError = null)
    }
    UsersIntent.RevokeConfirmed -> state.copy(isRevoking = true, revokeError = null)
    UsersIntent.RevokeDismissed -> if (state.isRevoking) state else state.copy(userToRevoke = null, revokeError = null)
    UsersIntent.AddUser -> state.copy(isInviting = true)
    UsersIntent.InviteClosed -> state.copy(isInviting = false)
    UsersIntent.Close -> state
}

/** State after the list was loaded. */
internal fun reduce(state: UsersUiState, result: LoadUsersResult): UsersUiState = when (result) {
    is LoadUsersResult.Loaded -> state.copy(isLoading = false, users = result.users, loadError = null)
    is LoadUsersResult.Failed -> state.copy(isLoading = false, loadError = result.error)
}

/** State after a revoke request: a revoked user leaves the list, an error stays in the dialog. */
internal fun reduce(state: UsersUiState, result: RevokeUserResult): UsersUiState = when (result) {
    RevokeUserResult.Revoked -> state.copy(
        isRevoking = false,
        userToRevoke = null,
        users = state.users.filterNot { it.id == state.userToRevoke?.id },
    )
    is RevokeUserResult.Failed -> state.copy(isRevoking = false, revokeError = result.error)
}

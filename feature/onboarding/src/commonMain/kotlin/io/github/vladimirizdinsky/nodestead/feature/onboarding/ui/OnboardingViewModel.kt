package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.IsLocalServerUseCase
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
 * Onboarding (MVI): the user pastes or scans the invitation link, enters a name and joins. Editing a field clears the
 * last error; a scanned text is checked by [checkInvitationLink] and fills in the link only when it is valid, then
 * [OnboardingEffect.FocusName] moves the focus to the name field (the join still needs "Connect").
 * [OnboardingIntent.Join] runs [joinServer] once at a time; a successful join clears the form and, when it replaced a
 * session, emits [OnboardingEffect.Joined].
 * A link to a local server ([isLocalServer]) first emits [OnboardingEffect.CheckLocalNetworkAccess]; the join
 * starts when the route reports [OnboardingIntent.LocalNetworkAccessResult] with [LocalNetworkAccess.Granted] – also
 * when the access is granted later in the system settings and the route reports it on return (no new tap needed).
 * A denial keeps the form and shows [LocalNetworkAccessStatus.Denied] or [LocalNetworkAccessStatus.PermanentlyDenied];
 * editing a field drops the waiting join.
 * An invitation opened from outside (a deep link, [observeOpenedInvitations]) is filled in like a pasted link.
 * While a session exists ([observeSession]), [OnboardingIntent.Cancel] clears the form and emits
 * [OnboardingEffect.Cancelled]; the session is replaced only by a successful join.
 */
class OnboardingViewModel(
    private val joinServer: JoinServerUseCase,
    private val checkInvitationLink: CheckInvitationLinkUseCase,
    private val isLocalServer: IsLocalServerUseCase,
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
            OnboardingIntent.Join -> join()
            OnboardingIntent.Cancel -> cancel()
            is OnboardingIntent.LocalNetworkAccessResult -> onLocalNetworkAccess(intent.access)
            OnboardingIntent.OpenLocalNetworkSettings -> openLocalNetworkSettings()
            is OnboardingIntent.QrCodeScanned -> onScanned(intent.text)
            is OnboardingIntent.LinkChanged,
            is OnboardingIntent.NameChanged,
            OnboardingIntent.ScanQrCode,
            OnboardingIntent.CancelScan,
            OnboardingIntent.CameraPermissionDenied,
            -> _state.update { reduce(it, intent) }
        }
    }

    /** A scanned invitation link only fills in the link (nothing is sent) and moves the focus to the name field. */
    private fun onScanned(text: String) {
        val wasScanning = _state.value.isScanning
        val error = checkInvitationLink(text)
        _state.update { reduceScan(it, text, error) }
        if (wasScanning && error == null) _effects.trySend(OnboardingEffect.FocusName)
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
        if (isLocalServer(current.link)) {
            _state.update { reduceLocalNetworkAccessRequested(it) }
            _effects.trySend(OnboardingEffect.CheckLocalNetworkAccess)
        } else {
            startJoin(current)
        }
    }

    /** A result without a waiting join (e.g. after the form was edited or cancelled) is ignored. */
    private fun onLocalNetworkAccess(access: LocalNetworkAccess) {
        val current = _state.value
        if (current.isJoining || current.localNetworkAccess == LocalNetworkAccessStatus.None) return
        if (access == LocalNetworkAccess.Granted) {
            startJoin(current)
        } else {
            _state.update { reduce(it, OnboardingIntent.LocalNetworkAccessResult(access)) }
        }
    }

    private fun openLocalNetworkSettings() {
        if (_state.value.localNetworkAccess != LocalNetworkAccessStatus.PermanentlyDenied) return
        _effects.trySend(OnboardingEffect.OpenLocalNetworkSettings)
    }

    private fun startJoin(current: OnboardingUiState) {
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

/** State after [intent] (input changes, scanner, start of a join, denied local network access). */
internal fun reduce(state: OnboardingUiState, intent: OnboardingIntent): OnboardingUiState = when (intent) {
    is OnboardingIntent.LinkChanged ->
        state.copy(link = intent.link, error = null, localNetworkAccess = LocalNetworkAccessStatus.None)
    is OnboardingIntent.NameChanged ->
        state.copy(name = intent.name, error = null, localNetworkAccess = LocalNetworkAccessStatus.None)
    OnboardingIntent.Join -> state.copy(
        isJoining = true,
        isScanning = false,
        error = null,
        localNetworkAccess = LocalNetworkAccessStatus.None,
    )
    OnboardingIntent.Cancel -> OnboardingUiState(canCancel = state.canCancel)
    OnboardingIntent.ScanQrCode ->
        if (state.isJoining) state else state.copy(isScanning = true, isCameraDenied = false, error = null)
    OnboardingIntent.CancelScan -> state.copy(isScanning = false)
    OnboardingIntent.CameraPermissionDenied -> state.copy(isScanning = false, isCameraDenied = true)
    is OnboardingIntent.LocalNetworkAccessResult -> state.copy(localNetworkAccess = intent.access.toStatus())
    // needs the result of the link check, see reduceScan; opening the settings changes no state
    is OnboardingIntent.QrCodeScanned, OnboardingIntent.OpenLocalNetworkSettings -> state
}

/** State after "Join" for a local server: the join waits while the route checks or requests the access. */
internal fun reduceLocalNetworkAccessRequested(state: OnboardingUiState): OnboardingUiState =
    state.copy(isScanning = false, error = null, localNetworkAccess = LocalNetworkAccessStatus.Requesting)

private fun LocalNetworkAccess.toStatus(): LocalNetworkAccessStatus = when (this) {
    LocalNetworkAccess.Granted -> LocalNetworkAccessStatus.None
    LocalNetworkAccess.Denied -> LocalNetworkAccessStatus.Denied
    LocalNetworkAccess.PermanentlyDenied -> LocalNetworkAccessStatus.PermanentlyDenied
}

/**
 * State after the scanner read [text] with the link check result [error]: an invitation link fills in the link,
 * anything else shows the parser error. Results arriving after the scanner was closed (the camera may report the same
 * code several times) are ignored. A new link drops a join waiting for the local network access, like an edit.
 */
internal fun reduceScan(state: OnboardingUiState, text: String, error: InvitationLinkError?): OnboardingUiState {
    if (!state.isScanning) return state
    return if (error == null) {
        state.copy(
            link = text.trim(),
            isScanning = false,
            error = null,
            localNetworkAccess = LocalNetworkAccessStatus.None,
        )
    } else {
        state.copy(isScanning = false, error = JoinResult.InvalidLink(error))
    }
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

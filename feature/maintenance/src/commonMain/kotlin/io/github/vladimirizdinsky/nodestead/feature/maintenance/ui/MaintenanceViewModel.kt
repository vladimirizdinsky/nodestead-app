package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.IsSessionServerLocalUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Default interval between status checks while the server is in maintenance or unavailable. */
val DEFAULT_RETRY_INTERVAL: Duration = 10.seconds

/**
 * Tracks whether the server is available (MVI).
 *
 * - [MaintenanceIntent.Check] runs [checkServerStatus] (`GET /api/status`): `200` → [ServerState.Normal], `503` with
 *   a body → [ServerState.Maintenance], `503` without a body → [ServerState.Unavailable]. Failures (e.g. no
 *   connection) keep the current state, so a failed first check stays [ServerState.Loading] (the app shows its
 *   content) until the next check. A check already running is not duplicated.
 * - When the session's server is local ([isSessionServerLocal]), [MaintenanceIntent.Check] first emits
 *   [MaintenanceEffect.CheckLocalNetworkAccess]; the route answers with [MaintenanceIntent.LocalNetworkAccessChecked].
 *   Granted → the status check runs; missing → the local network explanation is shown instead of the content and no
 *   status check runs. [MaintenanceIntent.GrantLocalNetworkAccess] then requests the access
 *   ([MaintenanceEffect.RequestLocalNetworkAccess]) or, when the system no longer shows its dialog, opens the settings
 *   ([MaintenanceEffect.OpenSettings]); once it is granted the explanation disappears and the check runs again.
 * - [MaintenanceIntent.ReportMaintenance] lets any other API call that got `503` switch to the maintenance state.
 * - While the server is down, the check is retried every [retryInterval] until it answers `200`; then
 *   [MaintenanceEffect.ServerBack] is emitted.
 *
 * All work runs in [viewModelScope] (the main thread; tests replace it with `Dispatchers.setMain`); the state
 * changes only through [reduce].
 */
class MaintenanceViewModel(
    private val checkServerStatus: CheckServerStatusUseCase,
    private val isSessionServerLocal: IsSessionServerLocalUseCase,
    private val retryInterval: Duration = DEFAULT_RETRY_INTERVAL,
) : ViewModel() {
    private val _state = MutableStateFlow(MaintenanceUiState())
    val state: StateFlow<MaintenanceUiState> = _state.asStateFlow()

    private val _effects = Channel<MaintenanceEffect>(Channel.BUFFERED)
    val effects: Flow<MaintenanceEffect> = _effects.receiveAsFlow()

    private var checkJob: Job? = null
    private var retryJob: Job? = null

    fun onIntent(intent: MaintenanceIntent) {
        when (intent) {
            MaintenanceIntent.Check -> checkAccessOrServer()
            is MaintenanceIntent.ReportMaintenance -> handle(Result.success(intent.serverState))
            is MaintenanceIntent.LocalNetworkAccessChecked -> onAccess(
                if (intent.isGranted) LocalNetworkAccess.Granted else LocalNetworkAccess.Denied,
            )
            MaintenanceIntent.GrantLocalNetworkAccess -> _effects.trySend(
                if (_state.value.opensSettings) {
                    MaintenanceEffect.OpenSettings
                } else {
                    MaintenanceEffect.RequestLocalNetworkAccess
                },
            )
            is MaintenanceIntent.LocalNetworkAccessResult -> onAccess(intent.access)
        }
    }

    private fun checkAccessOrServer() {
        if (isSessionServerLocal()) {
            _effects.trySend(MaintenanceEffect.CheckLocalNetworkAccess)
        } else {
            // a public server needs no access; hides an explanation left over from a previous local server
            _state.update { reduce(it, LocalNetworkAccess.Granted) }
            check()
        }
    }

    private fun onAccess(access: LocalNetworkAccess) {
        _state.update { reduce(it, access) }
        if (!_state.value.needsLocalNetworkAccess) check()
    }

    private fun check() {
        if (checkJob?.isActive == true) return
        checkJob = viewModelScope.launch { handle(checkServerStatus()) }
    }

    private fun handle(result: Result<ServerState>) {
        val wasDown = _state.value.isDown
        // the state changes only in the reducer; below are the side effects of the transition (retrying, effect)
        _state.update { reduce(it, result) }
        val isDown = _state.value.isDown
        when {
            isDown -> startRetrying()
            wasDown -> {
                stopRetrying()
                _effects.trySend(MaintenanceEffect.ServerBack)
            }
        }
    }

    private fun startRetrying() {
        if (retryJob?.isActive == true) return
        retryJob = viewModelScope.launch {
            while (_state.value.isDown) {
                delay(retryInterval)
                handle(checkServerStatus())
            }
        }
    }

    private fun stopRetrying() {
        retryJob?.cancel()
        retryJob = null
    }
}

/**
 * Reducer: the next state after the local network [access] became known. A plain "not granted" from a check keeps a
 * known [LocalNetworkAccess.PermanentlyDenied], so the settings variant stays after returning from the settings.
 */
internal fun reduce(state: MaintenanceUiState, access: LocalNetworkAccess): MaintenanceUiState = state.copy(
    localNetworkAccess = if (access == LocalNetworkAccess.Denied && state.opensSettings) {
        state.localNetworkAccess
    } else {
        access
    },
)

/** Reducer: the next state after a status [result]. Failures keep the current state. */
internal fun reduce(state: MaintenanceUiState, result: Result<ServerState>): MaintenanceUiState =
    result.fold(onSuccess = { state.copy(serverState = it) }, onFailure = { state })

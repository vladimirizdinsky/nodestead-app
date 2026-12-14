package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusApi
import kotlinx.coroutines.CoroutineScope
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
val DefaultRetryInterval: Duration = 10.seconds

/**
 * Tracks whether the server is available (MVI).
 *
 * - [MaintenanceIntent.Check] calls `GET /api/status`: `200` → [ServerState.Normal], `503` with a body →
 *   [ServerState.Maintenance], `503` without a body → [ServerState.Unavailable]. Other failures (e.g. no connection)
 *   keep the current state, so a failed first check stays [ServerState.Loading] (the app shows its content) until
 *   the next check. A check already running is not duplicated.
 * - [MaintenanceIntent.ReportMaintenance] lets any other API call that got [ApiResult.Maintenance] switch to the
 *   maintenance state.
 * - While the server is down, `GET /api/status` is retried every `retryInterval` until it answers `200`; then
 *   [MaintenanceEffect.ServerBack] is emitted.
 *
 * All work runs in [viewModelScope] (the main thread); the state changes only through [reduce].
 */
class MaintenanceViewModel : ViewModel {
    private val api: ServerStatusApi
    private val retryInterval: Duration

    constructor(api: ServerStatusApi) : super() {
        this.api = api
        this.retryInterval = DefaultRetryInterval
    }

    /** For tests: runs in [scope] instead of the main thread and retries every [retryInterval]. */
    internal constructor(api: ServerStatusApi, retryInterval: Duration, scope: CoroutineScope) : super(scope) {
        this.api = api
        this.retryInterval = retryInterval
    }

    private val mutableState = MutableStateFlow(MaintenanceUiState())
    val state: StateFlow<MaintenanceUiState> = mutableState.asStateFlow()

    private val effects = Channel<MaintenanceEffect>(Channel.BUFFERED)
    val effect: Flow<MaintenanceEffect> = effects.receiveAsFlow()

    private var checkJob: Job? = null
    private var retryJob: Job? = null

    fun onIntent(intent: MaintenanceIntent) {
        when (intent) {
            MaintenanceIntent.Check -> check()
            is MaintenanceIntent.ReportMaintenance -> handle(intent.result)
        }
    }

    private fun check() {
        if (checkJob?.isActive == true) return
        checkJob = viewModelScope.launch { handle(api.getStatus()) }
    }

    private fun handle(result: ApiResult<*>) {
        val wasDown = mutableState.value.isDown
        // the state changes only in the reducer; below are the side effects of the transition (retrying, effect)
        mutableState.update { reduce(it, result) }
        val isDown = mutableState.value.isDown
        when {
            isDown -> startRetrying()
            wasDown -> {
                stopRetrying()
                effects.trySend(MaintenanceEffect.ServerBack)
            }
        }
    }

    private fun startRetrying() {
        if (retryJob?.isActive == true) return
        retryJob = viewModelScope.launch {
            while (mutableState.value.isDown) {
                delay(retryInterval)
                handle(api.getStatus())
            }
        }
    }

    private fun stopRetrying() {
        retryJob?.cancel()
        retryJob = null
    }
}

/** Reducer: the next state after a status [result]. Failures keep the current state. */
internal fun reduce(state: MaintenanceUiState, result: ApiResult<*>): MaintenanceUiState = when (result) {
    is ApiResult.Success -> state.copy(serverState = ServerState.Normal)
    is ApiResult.Maintenance -> {
        val maintenance = result.maintenance
        val serverState = if (maintenance == null) {
            ServerState.Unavailable
        } else {
            ServerState.Maintenance(maintenance.message, maintenance.until)
        }
        state.copy(serverState = serverState)
    }
    is ApiResult.Failure -> state
}

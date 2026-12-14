package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Default interval between status checks while the server is in maintenance or unavailable. */
val DEFAULT_RETRY_INTERVAL: Duration = 10.seconds

/**
 * Tracks whether the server is available.
 *
 * - [check] calls `GET /api/status`: `200` → [ServerState.Normal], `503` with a body → [ServerState.Maintenance],
 *   `503` without a body → [ServerState.Unavailable]. Other failures (e.g. no connection) keep the current state,
 *   so a failed first check stays [ServerState.Loading] (the app shows its content) until the next check.
 * - [reportMaintenance] lets any other API call that got [ApiResult.Maintenance] switch to the maintenance state.
 * - While the server is down, `GET /api/status` is retried every [retryInterval] until it answers `200`.
 *
 * All work runs in [scope]; the controller is not thread-safe and expects a single-threaded scope (the UI scope).
 */
class ServerStatusController(
    private val api: ServerStatusApi,
    private val scope: CoroutineScope,
    private val retryInterval: Duration = DEFAULT_RETRY_INTERVAL,
) {
    private val mutableState = MutableStateFlow<ServerState>(ServerState.Loading)
    val state: StateFlow<ServerState> = mutableState.asStateFlow()

    private var checkJob: Job? = null
    private var retryJob: Job? = null

    /** Checks the server status now (on app start and on resume). A check already running is not duplicated. */
    fun check() {
        if (checkJob?.isActive == true) return
        checkJob = scope.launch { handle(api.getStatus()) }
    }

    /** Called by any API call that got `503`; switches to the maintenance state and starts retrying. */
    fun reportMaintenance(result: ApiResult.Maintenance) {
        handle(result)
    }

    private fun handle(result: ApiResult<*>) {
        when (result) {
            is ApiResult.Success -> {
                mutableState.value = ServerState.Normal
                retryJob?.cancel()
                retryJob = null
            }
            is ApiResult.Maintenance -> {
                val maintenance = result.maintenance
                mutableState.value = if (maintenance == null) {
                    ServerState.Unavailable
                } else {
                    ServerState.Maintenance(maintenance.message, maintenance.until)
                }
                startRetrying()
            }
            is ApiResult.Failure -> Unit
        }
    }

    private fun startRetrying() {
        if (retryJob?.isActive == true) return
        retryJob = scope.launch {
            while (mutableState.value.isDown) {
                delay(retryInterval)
                handle(api.getStatus())
            }
        }
    }
}

package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.Maintenance
import io.github.vladimirizdinsky.nodestead.core.network.Status
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class ServerStatusControllerTest {
    private val ok = ApiResult.Success(
        Status(
            apiVersion = "1.1.0",
            minAppVersion = "0.1.0",
            latestAppVersion = "0.2.0",
            maintenance = Maintenance(active = false),
        ),
    )
    private val maintenance = ApiResult.Maintenance(
        Maintenance(active = true, message = "Upgrading", until = "2026-01-01T12:00:00Z"),
    )
    private val unavailable = ApiResult.Maintenance(null)
    private val retryInterval = 5.seconds

    /** Fake `GET /api/status`: returns the queued results in order, the last one repeatedly. */
    private class FakeStatusApi(vararg results: ApiResult<Status>) : ServerStatusApi {
        private val queue = ArrayDeque(results.toList())
        var calls = 0
            private set

        override suspend fun getStatus(): ApiResult<Status> {
            calls++
            return if (queue.size > 1) queue.removeFirst() else queue.first()
        }
    }

    private fun TestScope.controller(api: ServerStatusApi) =
        ServerStatusController(api, backgroundScope, retryInterval)

    @Test
    fun stateIsLoadingBeforeTheFirstCheck() = runTest {
        assertEquals(ServerState.Loading, controller(FakeStatusApi(ok)).state.value)
    }

    @Test
    fun okResponseGivesNormal() = runTest {
        val api = FakeStatusApi(ok)
        val controller = controller(api)

        controller.check()
        runCurrent()

        assertEquals(ServerState.Normal, controller.state.value)
        assertEquals(1, api.calls)
    }

    @Test
    fun maintenanceWithBodyGivesMaintenanceWithMessageAndUntil() = runTest {
        val controller = controller(FakeStatusApi(maintenance))

        controller.check()
        runCurrent()

        assertEquals(ServerState.Maintenance("Upgrading", "2026-01-01T12:00:00Z"), controller.state.value)
    }

    @Test
    fun maintenanceWithoutBodyGivesUnavailable() = runTest {
        val controller = controller(FakeStatusApi(unavailable))

        controller.check()
        runCurrent()

        assertEquals(ServerState.Unavailable, controller.state.value)
    }

    @Test
    fun retriesWhileDownAndStopsPollingWhenStatusReturnsOk() = runTest {
        val api = FakeStatusApi(maintenance, unavailable, ok)
        val controller = controller(api)

        controller.check()
        runCurrent()
        assertEquals(1, api.calls)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(2, api.calls)
        assertEquals(ServerState.Unavailable, controller.state.value)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(3, api.calls)
        assertEquals(ServerState.Normal, controller.state.value)

        advanceTimeBy(retryInterval * 10)
        runCurrent()
        assertEquals(3, api.calls)
    }

    @Test
    fun noRetryBeforeTheInterval() = runTest {
        val api = FakeStatusApi(maintenance)
        val controller = controller(api)

        controller.check()
        runCurrent()
        advanceTimeBy(retryInterval - 1.seconds)
        runCurrent()

        assertEquals(1, api.calls)
    }

    @Test
    fun reportMaintenanceFromAnotherCallSwitchesToMaintenance() = runTest {
        val api = FakeStatusApi(ok, maintenance, ok)
        val controller = controller(api)
        controller.check()
        runCurrent()
        assertEquals(ServerState.Normal, controller.state.value)

        controller.reportMaintenance(ApiResult.Maintenance(Maintenance(active = true, message = "Backup")))

        assertEquals(ServerState.Maintenance("Backup", null), controller.state.value)
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(2, api.calls)
        assertEquals(ServerState.Maintenance("Upgrading", "2026-01-01T12:00:00Z"), controller.state.value)
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(ServerState.Normal, controller.state.value)
    }

    @Test
    fun reportMaintenanceWithoutBodySwitchesToUnavailable() = runTest {
        val controller = controller(FakeStatusApi(ok))

        controller.reportMaintenance(unavailable)

        assertEquals(ServerState.Unavailable, controller.state.value)
    }

    @Test
    fun repeatedReportsStartOnlyOnePollingLoop() = runTest {
        val api = FakeStatusApi(maintenance)
        val controller = controller(api)

        controller.reportMaintenance(maintenance)
        controller.reportMaintenance(unavailable)
        advanceTimeBy(retryInterval)
        runCurrent()

        assertEquals(1, api.calls)
    }

    @Test
    fun failureKeepsTheCurrentStateAndRetryingContinues() = runTest {
        val api = FakeStatusApi(maintenance, ApiResult.Failure(IllegalStateException("offline")), ok)
        val controller = controller(api)

        controller.check()
        runCurrent()
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(ServerState.Maintenance("Upgrading", "2026-01-01T12:00:00Z"), controller.state.value)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(ServerState.Normal, controller.state.value)
    }

    @Test
    fun checkWhileDownReturningOkStopsPolling() = runTest {
        val api = FakeStatusApi(maintenance, ok)
        val controller = controller(api)
        controller.check()
        runCurrent()

        controller.check()
        runCurrent()
        assertEquals(ServerState.Normal, controller.state.value)

        advanceTimeBy(retryInterval * 10)
        runCurrent()
        assertEquals(2, api.calls)
    }
}

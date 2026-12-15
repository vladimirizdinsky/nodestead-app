package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.Maintenance
import io.github.vladimirizdinsky.nodestead.core.network.Status
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class MaintenanceViewModelTest {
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

    private val normalState = MaintenanceUiState(ServerState.Normal)
    private val upgradingState = MaintenanceUiState(ServerState.Maintenance("Upgrading", "2026-01-01T12:00:00Z"))
    private val unavailableState = MaintenanceUiState(ServerState.Unavailable)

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

    /** Holds the ViewModel of the test, so [runViewModelTest] can clear it and cancel its `viewModelScope`. */
    private val viewModelStore = ViewModelStore()

    @BeforeTest
    fun setUp() {
        // viewModelScope runs on Dispatchers.Main; runTest shares the scheduler of this dispatcher
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * [runTest] that clears the ViewModel at the end of the test body. While the server is down, the polling loop
     * schedules a new `delay` forever; `runTest` would keep advancing virtual time to drain it and never finish, so
     * the `viewModelScope` has to be cancelled before `runTest` reaches the end of the body.
     */
    private fun runViewModelTest(body: suspend TestScope.() -> Unit): TestResult = runTest {
        try {
            body()
        } finally {
            viewModelStore.clear()
        }
    }

    private fun viewModel(api: ServerStatusApi): MaintenanceViewModel {
        val factory = viewModelFactory { initializer { MaintenanceViewModel(api, retryInterval) } }
        return ViewModelProvider.create(viewModelStore, factory)[MaintenanceViewModel::class]
    }

    /** Collects all effects of [viewModel] for the rest of the test. */
    private fun TestScope.effectsOf(viewModel: MaintenanceViewModel): List<MaintenanceEffect> {
        val effects = mutableListOf<MaintenanceEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        return effects
    }

    @Test
    fun stateIsLoadingBeforeTheFirstCheck() = runViewModelTest {
        assertEquals(MaintenanceUiState(ServerState.Loading), viewModel(FakeStatusApi(ok)).state.value)
    }

    @Test
    fun okResponseGivesNormal() = runViewModelTest {
        val api = FakeStatusApi(ok)
        val viewModel = viewModel(api)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(normalState, viewModel.state.value)
        assertEquals(1, api.calls)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun maintenanceWithBodyGivesMaintenanceWithMessageAndUntil() = runViewModelTest {
        val viewModel = viewModel(FakeStatusApi(maintenance))

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(upgradingState, viewModel.state.value)
    }

    @Test
    fun maintenanceWithoutBodyGivesUnavailable() = runViewModelTest {
        val viewModel = viewModel(FakeStatusApi(unavailable))

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(unavailableState, viewModel.state.value)
    }

    @Test
    fun retriesWhileDownAndStopsPollingWhenStatusReturnsOk() = runViewModelTest {
        val api = FakeStatusApi(maintenance, unavailable, ok)
        val viewModel = viewModel(api)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        assertEquals(1, api.calls)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(2, api.calls)
        assertEquals(unavailableState, viewModel.state.value)
        assertEquals(emptyList(), effects)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(3, api.calls)
        assertEquals(normalState, viewModel.state.value)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.ServerBack), effects)

        advanceTimeBy(retryInterval * 10)
        runCurrent()
        assertEquals(3, api.calls)
    }

    @Test
    fun noRetryBeforeTheInterval() = runViewModelTest {
        val api = FakeStatusApi(maintenance)
        val viewModel = viewModel(api)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        advanceTimeBy(retryInterval - 1.seconds)
        runCurrent()

        assertEquals(1, api.calls)
    }

    @Test
    fun repeatedCheckWhileRunningIsNotDuplicated() = runViewModelTest {
        val api = FakeStatusApi(ok)
        val viewModel = viewModel(api)

        viewModel.onIntent(MaintenanceIntent.Check)
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(1, api.calls)
    }

    @Test
    fun reportMaintenanceFromAnotherCallSwitchesToMaintenance() = runViewModelTest {
        val api = FakeStatusApi(ok, maintenance, ok)
        val viewModel = viewModel(api)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)

        viewModel.onIntent(
            MaintenanceIntent.ReportMaintenance(ApiResult.Maintenance(Maintenance(active = true, message = "Backup"))),
        )

        assertEquals(MaintenanceUiState(ServerState.Maintenance("Backup", null)), viewModel.state.value)
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(2, api.calls)
        assertEquals(upgradingState, viewModel.state.value)
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.ServerBack), effects)
    }

    @Test
    fun reportMaintenanceWithoutBodySwitchesToUnavailable() = runViewModelTest {
        val viewModel = viewModel(FakeStatusApi(ok))

        viewModel.onIntent(MaintenanceIntent.ReportMaintenance(unavailable))

        assertEquals(unavailableState, viewModel.state.value)
    }

    @Test
    fun repeatedReportsStartOnlyOnePollingLoop() = runViewModelTest {
        val api = FakeStatusApi(maintenance)
        val viewModel = viewModel(api)

        viewModel.onIntent(MaintenanceIntent.ReportMaintenance(maintenance))
        viewModel.onIntent(MaintenanceIntent.ReportMaintenance(unavailable))
        advanceTimeBy(retryInterval)
        runCurrent()

        assertEquals(1, api.calls)
    }

    @Test
    fun failureKeepsTheCurrentStateAndRetryingContinues() = runViewModelTest {
        val api = FakeStatusApi(maintenance, ApiResult.Failure(IllegalStateException("offline")), ok)
        val viewModel = viewModel(api)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(upgradingState, viewModel.state.value)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)
    }

    @Test
    fun failedFirstCheckStaysLoading() = runViewModelTest {
        val viewModel = viewModel(FakeStatusApi(ApiResult.Failure(IllegalStateException("offline"))))

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(MaintenanceUiState(ServerState.Loading), viewModel.state.value)
    }

    @Test
    fun checkWhileDownReturningOkStopsPolling() = runViewModelTest {
        val api = FakeStatusApi(maintenance, ok)
        val viewModel = viewModel(api)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.ServerBack), effects)

        advanceTimeBy(retryInterval * 10)
        runCurrent()
        assertEquals(2, api.calls)
    }
}

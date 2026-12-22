package io.github.vladimirizdinsky.nodestead.feature.maintenance.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class MaintenanceViewModelTest {
    private val upgrading = ServerState.Maintenance("Upgrading", "2026-01-01T12:00:00Z")
    private val ok = Result.success<ServerState>(ServerState.Normal)
    private val maintenance = Result.success<ServerState>(upgrading)
    private val unavailable = Result.success<ServerState>(ServerState.Unavailable)
    private val offline = Result.failure<ServerState>(IllegalStateException("offline"))
    private val retryInterval = 5.seconds

    private val normalState = MaintenanceUiState(ServerState.Normal)
    private val upgradingState = MaintenanceUiState(upgrading)
    private val unavailableState = MaintenanceUiState(ServerState.Unavailable)

    /** Fake [CheckServerStatusUseCase]: returns the queued results in order, the last one repeatedly. */
    private class FakeCheckServerStatus(results: List<Result<ServerState>>) : CheckServerStatusUseCase {
        private val queue = ArrayDeque(results)
        var calls = 0
            private set

        override suspend fun invoke(): Result<ServerState> {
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

    private fun viewModel(
        checkServerStatus: CheckServerStatusUseCase,
        isLocal: () -> Boolean = { false },
    ): MaintenanceViewModel {
        val factory = viewModelFactory {
            initializer { MaintenanceViewModel(checkServerStatus, { isLocal() }, retryInterval) }
        }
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
        val viewModel = viewModel(FakeCheckServerStatus(listOf(ok)))

        assertEquals(MaintenanceUiState(ServerState.Loading), viewModel.state.value)
    }

    @Test
    fun okResponseGivesNormal() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(ok))
        val viewModel = viewModel(check)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(normalState, viewModel.state.value)
        assertEquals(1, check.calls)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun maintenanceWithBodyGivesMaintenanceWithMessageAndUntil() = runViewModelTest {
        val viewModel = viewModel(FakeCheckServerStatus(listOf(maintenance)))

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(upgradingState, viewModel.state.value)
    }

    @Test
    fun maintenanceWithoutBodyGivesUnavailable() = runViewModelTest {
        val viewModel = viewModel(FakeCheckServerStatus(listOf(unavailable)))

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(unavailableState, viewModel.state.value)
    }

    @Test
    fun retriesWhileDownAndStopsPollingWhenStatusReturnsOk() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(maintenance, unavailable, ok))
        val viewModel = viewModel(check)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        assertEquals(1, check.calls)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(2, check.calls)
        assertEquals(unavailableState, viewModel.state.value)
        assertEquals(emptyList(), effects)

        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(3, check.calls)
        assertEquals(normalState, viewModel.state.value)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.ServerBack), effects)

        advanceTimeBy(retryInterval * 10)
        runCurrent()
        assertEquals(3, check.calls)
    }

    @Test
    fun noRetryBeforeTheInterval() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(maintenance))
        val viewModel = viewModel(check)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        advanceTimeBy(retryInterval - 1.seconds)
        runCurrent()

        assertEquals(1, check.calls)
    }

    @Test
    fun repeatedCheckWhileRunningIsNotDuplicated() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(ok))
        val viewModel = viewModel(check)

        viewModel.onIntent(MaintenanceIntent.Check)
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(1, check.calls)
    }

    @Test
    fun reportMaintenanceFromAnotherCallSwitchesToMaintenance() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(ok, maintenance, ok))
        val viewModel = viewModel(check)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)

        viewModel.onIntent(
            MaintenanceIntent.ReportMaintenance(ServerState.Maintenance("Backup", null)),
        )

        assertEquals(MaintenanceUiState(ServerState.Maintenance("Backup", null)), viewModel.state.value)
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(2, check.calls)
        assertEquals(upgradingState, viewModel.state.value)
        advanceTimeBy(retryInterval)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.ServerBack), effects)
    }

    @Test
    fun reportMaintenanceWithoutBodySwitchesToUnavailable() = runViewModelTest {
        val viewModel = viewModel(FakeCheckServerStatus(listOf(ok)))

        viewModel.onIntent(MaintenanceIntent.ReportMaintenance(ServerState.Unavailable))

        assertEquals(unavailableState, viewModel.state.value)
    }

    @Test
    fun repeatedReportsStartOnlyOnePollingLoop() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(maintenance))
        val viewModel = viewModel(check)

        viewModel.onIntent(MaintenanceIntent.ReportMaintenance(upgrading))
        viewModel.onIntent(MaintenanceIntent.ReportMaintenance(ServerState.Unavailable))
        advanceTimeBy(retryInterval)
        runCurrent()

        assertEquals(1, check.calls)
    }

    @Test
    fun failureKeepsTheCurrentStateAndRetryingContinues() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(maintenance, offline, ok))
        val viewModel = viewModel(check)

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
        val viewModel = viewModel(FakeCheckServerStatus(listOf(offline)))

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(MaintenanceUiState(ServerState.Loading), viewModel.state.value)
    }

    @Test
    fun checkWhileDownReturningOkStopsPolling() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(maintenance, ok))
        val viewModel = viewModel(check)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()
        assertEquals(normalState, viewModel.state.value)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.ServerBack), effects)

        advanceTimeBy(retryInterval * 10)
        runCurrent()
        assertEquals(2, check.calls)
    }

    @Test
    fun publicServerDoesNotCheckTheLocalNetworkAccess() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(ok))
        val viewModel = viewModel(check, isLocal = { false })
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(emptyList(), effects)
        assertEquals(1, check.calls)
        assertEquals(normalState, viewModel.state.value)
    }

    @Test
    fun localServerChecksTheLocalNetworkAccessBeforeTheServer() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(ok))
        val viewModel = viewModel(check, isLocal = { true })
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.CheckLocalNetworkAccess), effects)
        assertEquals(0, check.calls)

        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = true))
        runCurrent()

        assertEquals(1, check.calls)
        assertEquals(normalState, viewModel.state.value)
        assertFalse(viewModel.state.value.needsLocalNetworkAccess)
    }

    @Test
    fun localServerWithMissingAccessShowsTheExplanationInsteadOfTheContent() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(offline))
        val viewModel = viewModel(check, isLocal = { true })
        val effects = effectsOf(viewModel)

        viewModel.onIntent(MaintenanceIntent.Check)
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = false))
        runCurrent()

        val state = viewModel.state.value
        assertTrue(state.needsLocalNetworkAccess)
        assertFalse(state.opensSettings)
        assertEquals(MaintenanceUiState(localNetworkAccess = LocalNetworkAccess.Denied), state)
        assertEquals(0, check.calls)

        viewModel.onIntent(MaintenanceIntent.GrantLocalNetworkAccess)
        runCurrent()
        assertEquals(
            listOf(MaintenanceEffect.CheckLocalNetworkAccess, MaintenanceEffect.RequestLocalNetworkAccess),
            effects,
        )
    }

    @Test
    fun grantedAccessHidesTheExplanationAndChecksTheServerAgain() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(ok))
        val viewModel = viewModel(check, isLocal = { true })
        viewModel.onIntent(MaintenanceIntent.Check)
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = false))
        runCurrent()

        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessResult(LocalNetworkAccess.Granted))
        runCurrent()

        assertFalse(viewModel.state.value.needsLocalNetworkAccess)
        assertEquals(normalState, viewModel.state.value)
        assertEquals(1, check.calls)
    }

    @Test
    fun permanentlyDeniedAccessOpensTheSettings() = runViewModelTest {
        val viewModel = viewModel(FakeCheckServerStatus(listOf(ok)), isLocal = { true })
        val effects = effectsOf(viewModel)
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = false))

        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessResult(LocalNetworkAccess.PermanentlyDenied))
        viewModel.onIntent(MaintenanceIntent.GrantLocalNetworkAccess)
        runCurrent()

        assertTrue(viewModel.state.value.needsLocalNetworkAccess)
        assertTrue(viewModel.state.value.opensSettings)
        assertEquals(listOf<MaintenanceEffect>(MaintenanceEffect.OpenSettings), effects)
    }

    @Test
    fun returningFromTheSettingsWithoutAccessKeepsTheSettingsVariant() = runViewModelTest {
        val viewModel = viewModel(FakeCheckServerStatus(listOf(ok)), isLocal = { true })
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessResult(LocalNetworkAccess.PermanentlyDenied))

        viewModel.onIntent(MaintenanceIntent.Check)
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = false))
        runCurrent()

        assertTrue(viewModel.state.value.opensSettings)
    }

    @Test
    fun returningFromTheSettingsWithAccessHidesTheExplanationAndChecksTheServer() = runViewModelTest {
        val check = FakeCheckServerStatus(listOf(maintenance))
        val viewModel = viewModel(check, isLocal = { true })
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessResult(LocalNetworkAccess.PermanentlyDenied))

        viewModel.onIntent(MaintenanceIntent.Check)
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = true))
        runCurrent()

        assertFalse(viewModel.state.value.needsLocalNetworkAccess)
        assertEquals(upgradingState, viewModel.state.value)
        assertEquals(1, check.calls)
    }

    @Test
    fun switchingToAPublicServerHidesTheExplanation() = runViewModelTest {
        var local = true
        val check = FakeCheckServerStatus(listOf(ok))
        val viewModel = viewModel(check, isLocal = { local })
        viewModel.onIntent(MaintenanceIntent.LocalNetworkAccessChecked(isGranted = false))
        runCurrent()
        assertEquals(0, check.calls)

        local = false
        viewModel.onIntent(MaintenanceIntent.Check)
        runCurrent()

        assertEquals(normalState, viewModel.state.value)
        assertEquals(1, check.calls)
    }
}

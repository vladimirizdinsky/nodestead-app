package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    private val session = Session(
        serverUrl = "http://server.test",
        token = "secret-token",
        user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
    )

    /** The session as [ObserveSessionUseCase] would report it; tests change it like onboarding / logout would. */
    private val sessions = MutableStateFlow<Session?>(null)
    private val observeSession = ObserveSessionUseCase { sessions }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun withoutSessionNeedsOnboarding() = runTest {
        val viewModel = AppViewModel(observeSession)

        assertEquals(AppUiState(AppScreen.NeedsOnboarding), viewModel.state.value)
    }

    @Test
    fun withSessionIsReady() = runTest {
        sessions.value = session

        val viewModel = AppViewModel(observeSession)

        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }

    @Test
    fun savedSessionSwitchesToReady() = runTest {
        val viewModel = AppViewModel(observeSession)

        sessions.value = session

        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }

    @Test
    fun clearedSessionSwitchesBackToOnboarding() = runTest {
        sessions.value = session
        val viewModel = AppViewModel(observeSession)

        sessions.value = null

        assertEquals(AppUiState(AppScreen.NeedsOnboarding), viewModel.state.value)
    }
}

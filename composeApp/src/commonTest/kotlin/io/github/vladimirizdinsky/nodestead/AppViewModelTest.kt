package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.session.ClearSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.OpenInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ParseInviteDeepLinkUseCase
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    private val session = Session(
        serverUrl = "http://server.test",
        token = "secret-token",
        user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
    )
    private val deepLink = "nodestead://invite?link=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc"
    private val link = "https://home.example.org/invite/abc"

    /** The session as [ObserveSessionUseCase] would report it; tests change it like onboarding / logout would. */
    private val sessions = MutableStateFlow<Session?>(null)
    private val observeSession = ObserveSessionUseCase { sessions }

    /** Calls of the use cases in order, e.g. `open:<link>` and `clear`. */
    private val calls = mutableListOf<String>()

    private fun viewModel() = AppViewModel(
        observeSession = observeSession,
        parseInviteDeepLink = ParseInviteDeepLinkUseCase { uri -> link.takeIf { uri == deepLink } },
        openInvitation = OpenInvitationUseCase { calls += "open:$it" },
        clearSession = ClearSessionUseCase {
            calls += "clear"
            sessions.value = null
        },
    )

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
        val viewModel = viewModel()

        assertEquals(AppUiState(AppScreen.NeedsOnboarding), viewModel.state.value)
    }

    @Test
    fun withSessionIsReady() = runTest {
        sessions.value = session

        val viewModel = viewModel()

        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }

    @Test
    fun savedSessionSwitchesToReady() = runTest {
        val viewModel = viewModel()

        sessions.value = session

        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }

    @Test
    fun clearedSessionSwitchesBackToOnboarding() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        sessions.value = null

        assertEquals(AppUiState(AppScreen.NeedsOnboarding), viewModel.state.value)
    }

    @Test
    fun deepLinkWithoutSessionGoesStraightToOnboarding() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        assertEquals(listOf("open:$link"), calls)
        assertEquals(AppUiState(AppScreen.NeedsOnboarding), viewModel.state.value)
    }

    @Test
    fun unusableDeepLinkIsIgnored() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.DeepLinkOpened("nodestead://invite?link=nothing"))

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }

    @Test
    fun deepLinkWithSessionAsksFirst() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(AppScreen.Ready, invitationToConfirm = link), viewModel.state.value)
    }

    @Test
    fun confirmedReplacementClearsSessionAndOpensInvitation() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        assertEquals(listOf("open:$link", "clear"), calls)
        assertEquals(AppUiState(AppScreen.NeedsOnboarding), viewModel.state.value)
    }

    @Test
    fun dismissedReplacementKeepsSession() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        viewModel.onIntent(AppIntent.ReplaceSessionDismissed)

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }

    @Test
    fun confirmationWithoutQuestionDoesNothing() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(AppScreen.Ready), viewModel.state.value)
    }
}

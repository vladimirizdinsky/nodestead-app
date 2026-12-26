package io.github.vladimirizdinsky.nodestead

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

    private val adminSession = session.copy(user = session.user.copy(role = "admin"))

    /** The session as [ObserveSessionUseCase] would report it; tests change it like onboarding / logout would. */
    private val sessions = MutableStateFlow<Session?>(null)
    private val observeSession = ObserveSessionUseCase { sessions }

    /** Calls of the use cases in order, e.g. `open:<link>`. */
    private val calls = mutableListOf<String>()

    private fun viewModel() = AppViewModel(
        observeSession = observeSession,
        parseInviteDeepLink = ParseInviteDeepLinkUseCase { uri -> link.takeIf { uri == deepLink } },
        openInvitation = OpenInvitationUseCase { calls += "open:$it" },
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

        assertEquals(AppUiState(), viewModel.state.value)
    }

    @Test
    fun withSessionIsReady() = runTest {
        sessions.value = session

        val viewModel = viewModel()

        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun savedSessionSwitchesToReady() = runTest {
        val viewModel = viewModel()

        sessions.value = session

        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun clearedSessionSwitchesBackToOnboarding() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        sessions.value = null

        assertEquals(AppUiState(), viewModel.state.value)
    }

    @Test
    fun deepLinkWithoutSessionGoesStraightToOnboarding() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        assertEquals(listOf("open:$link"), calls)
        assertEquals(AppUiState(), viewModel.state.value)
    }

    @Test
    fun unusableDeepLinkIsIgnored() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.DeepLinkOpened("nodestead://invite?link=nothing"))

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun deepLinkWithSessionAsksFirst() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(hasSession = true, invitationToConfirm = link), viewModel.state.value)
    }

    @Test
    fun confirmedReplacementOpensInvitationAndKeepsSession() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        assertEquals(listOf("open:$link"), calls)
        assertEquals(session, sessions.value)
        assertEquals(AppUiState(hasSession = true, isReplacingSession = true), viewModel.state.value)
        assertEquals(AppScreen.NeedsOnboarding, viewModel.state.value.screen)
    }

    @Test
    fun joinAfterConfirmationShowsTheNewSession() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))
        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)
        val joined = session.copy(serverUrl = "https://home.example.org", token = "new-token")

        // onboarding saves the new session over the old one, then reports the join
        sessions.value = joined
        viewModel.onIntent(AppIntent.OnboardingJoined)

        assertEquals(joined, sessions.value)
        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
        assertEquals(AppScreen.Ready, viewModel.state.value.screen)
    }

    @Test
    fun cancelledOnboardingReturnsToTheOldSession() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))
        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        viewModel.onIntent(AppIntent.OnboardingCancelled)

        assertEquals(session, sessions.value)
        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
        assertEquals(AppScreen.Ready, viewModel.state.value.screen)
    }

    @Test
    fun sessionClearedWhileReplacingEndsTheReplacement() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))
        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        sessions.value = null

        assertEquals(AppUiState(), viewModel.state.value)
    }

    @Test
    fun dismissedReplacementKeepsSession() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        viewModel.onIntent(AppIntent.ReplaceSessionDismissed)

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun confirmationWithoutQuestionDoesNothing() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        assertTrue(calls.isEmpty())
        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun adminCanManageUsers() = runTest {
        sessions.value = adminSession

        val viewModel = viewModel()

        assertEquals(AppUiState(hasSession = true, canManageUsers = true), viewModel.state.value)
    }

    @Test
    fun adminOpensAndClosesUsers() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))

        viewModel.onIntent(AppIntent.OpenUsers)
        assertEquals(AppScreen.Users, viewModel.state.value.screen)

        viewModel.onIntent(AppIntent.CloseUsers)
        assertEquals(AppScreen.Ready, viewModel.state.value.screen)
        assertEquals(AppTab.More, viewModel.state.value.selectedTab)
    }

    @Test
    fun usersOpenOnlyFromMore() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.OpenUsers)

        assertEquals(AppUiState(hasSession = true, canManageUsers = true), viewModel.state.value)
    }

    @Test
    fun otherRolesCannotOpenUsers() = runTest {
        listOf("user", "visitor").forEach { role ->
            sessions.value = session.copy(user = session.user.copy(role = role))
            val viewModel = viewModel()
            viewModel.onIntent(AppIntent.TabSelected(AppTab.More))

            viewModel.onIntent(AppIntent.OpenUsers)

            assertEquals(AppUiState(hasSession = true, selectedTab = AppTab.More), viewModel.state.value)
        }
    }

    @Test
    fun usersCloseWhenSessionIsNoLongerAdmin() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))
        viewModel.onIntent(AppIntent.OpenUsers)

        sessions.value = session

        assertEquals(AppUiState(hasSession = true, selectedTab = AppTab.More), viewModel.state.value)
    }

    @Test
    fun clearedSessionLeavesUsers() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))
        viewModel.onIntent(AppIntent.OpenUsers)

        sessions.value = null

        assertEquals(AppUiState(), viewModel.state.value)
    }

    @Test
    fun confirmedReplacementLeavesUsers() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))
        viewModel.onIntent(AppIntent.OpenUsers)
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))

        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)
        assertEquals(AppScreen.NeedsOnboarding, viewModel.state.value.screen)

        viewModel.onIntent(AppIntent.OnboardingCancelled)
        assertEquals(
            AppUiState(hasSession = true, canManageUsers = true, selectedTab = AppTab.More),
            viewModel.state.value,
        )
    }

    @Test
    fun readyStartsOnDevices() = runTest {
        sessions.value = session

        val viewModel = viewModel()

        assertEquals(AppTab.Devices, viewModel.state.value.selectedTab)
    }

    @Test
    fun switchesTabs() = runTest {
        sessions.value = session
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))
        assertEquals(AppUiState(hasSession = true, selectedTab = AppTab.More), viewModel.state.value)

        viewModel.onIntent(AppIntent.TabSelected(AppTab.Devices))
        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun backFromMoreGoesToDevices() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))

        viewModel.onIntent(AppIntent.BackPressed)

        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun tabCannotBeSelectedWithoutSession() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))

        assertEquals(AppUiState(), viewModel.state.value)
    }

    @Test
    fun clearedSessionStartsTheNextOneOnDevices() = runTest {
        sessions.value = session
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))

        sessions.value = null
        sessions.value = session

        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun joinedServerStartsOnDevices() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))
        viewModel.onIntent(AppIntent.DeepLinkOpened(deepLink))
        viewModel.onIntent(AppIntent.ReplaceSessionConfirmed)

        sessions.value = session.copy(serverUrl = "https://home.example.org", token = "new-token")
        viewModel.onIntent(AppIntent.OnboardingJoined)

        assertEquals(AppUiState(hasSession = true), viewModel.state.value)
    }

    @Test
    fun backIsLeftToTheUsersScreen() = runTest {
        sessions.value = adminSession
        val viewModel = viewModel()
        viewModel.onIntent(AppIntent.TabSelected(AppTab.More))
        viewModel.onIntent(AppIntent.OpenUsers)

        viewModel.onIntent(AppIntent.BackPressed)

        assertEquals(AppScreen.Users, viewModel.state.value.screen)
        assertEquals(AppTab.More, viewModel.state.value.selectedTab)
    }
}

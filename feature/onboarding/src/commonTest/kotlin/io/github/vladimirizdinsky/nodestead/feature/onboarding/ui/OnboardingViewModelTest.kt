package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val link = "https://home.example.org/invite/abc"
    private val calls = mutableListOf<Pair<String, String>>()

    /** Invitations opened from outside (deep links), as [ObserveOpenedInvitationsUseCase] would deliver them. */
    private val opened = Channel<String>(Channel.UNLIMITED)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(result: suspend () -> JoinResult) = OnboardingViewModel(
        JoinServerUseCase { link, name ->
            calls += link to name
            result()
        },
        ObserveOpenedInvitationsUseCase { opened.receiveAsFlow() },
    )

    private fun OnboardingViewModel.fillIn(name: String = "Alex") {
        onIntent(OnboardingIntent.LinkChanged(link))
        onIntent(OnboardingIntent.NameChanged(name))
    }

    @Test
    fun joinNeedsLinkAndName() {
        val viewModel = viewModel { JoinResult.Joined }
        assertFalse(viewModel.state.value.canJoin)

        viewModel.onIntent(OnboardingIntent.LinkChanged(link))
        viewModel.onIntent(OnboardingIntent.NameChanged("  "))
        viewModel.onIntent(OnboardingIntent.Join)

        assertFalse(viewModel.state.value.canJoin)
        assertTrue(calls.isEmpty())
    }

    @Test
    fun successfulJoinEmitsJoined() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(listOf(link to "Alex"), calls)
        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
        assertEquals(OnboardingEffect.Joined, viewModel.effects.first())
    }

    @Test
    fun joinInProgressBlocksAnotherJoin() {
        val answer = CompletableDeferred<JoinResult>()
        val viewModel = viewModel { answer.await() }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.onIntent(OnboardingIntent.Join)

        assertTrue(viewModel.state.value.isJoining)
        assertFalse(viewModel.state.value.canJoin)
        assertEquals(1, calls.size)
        answer.complete(JoinResult.InvitationExpired)
        assertFalse(viewModel.state.value.isJoining)
    }

    @Test
    fun failedJoinShowsErrorUntilInputChanges() {
        val viewModel = viewModel { JoinResult.InvalidLink(InvitationLinkError.Malformed) }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(JoinResult.InvalidLink(InvitationLinkError.Malformed), viewModel.state.value.error)
        assertFalse(viewModel.state.value.isJoining)

        viewModel.onIntent(OnboardingIntent.LinkChanged("$link "))

        assertNull(viewModel.state.value.error)
    }

    @Test
    fun serverErrorsAreShown() {
        listOf(JoinResult.InvitationNotFound, JoinResult.InvitationExpired, JoinResult.ServerUnreachable).forEach {
            val viewModel = viewModel { it }
            viewModel.fillIn()

            viewModel.onIntent(OnboardingIntent.Join)

            assertEquals(it, viewModel.state.value.error)
        }
    }

    @Test
    fun openedInvitationFillsInTheLink() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.NameChanged("Alex"))

        opened.trySend(link)

        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
    }

    @Test
    fun invitationOpenedBeforeTheScreenIsFilledIn() {
        opened.trySend(link)

        val viewModel = viewModel { JoinResult.Joined }

        assertEquals(link, viewModel.state.value.link)
    }

    @Test
    fun openedInvitationReplacesTheLinkAndClearsTheError() {
        val viewModel = viewModel { JoinResult.InvitationExpired }
        viewModel.fillIn()
        viewModel.onIntent(OnboardingIntent.Join)

        opened.trySend("https://other.example.org/invite/xyz")

        assertEquals(
            OnboardingUiState(link = "https://other.example.org/invite/xyz", name = "Alex"),
            viewModel.state.value,
        )
    }
}

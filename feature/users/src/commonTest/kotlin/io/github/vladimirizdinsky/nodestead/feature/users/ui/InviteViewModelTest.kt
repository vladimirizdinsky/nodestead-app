package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationValidity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class InviteViewModelTest {
    private val invitation = CreatedInvitation(
        link = "http://home.test:8080/invite/abc",
        expiresAt = Instant.parse("2026-12-18T12:00:00Z"),
    )
    private val created = CreateInvitationResult.Created(invitation)
    private val calls = mutableListOf<Pair<InvitationRole, InvitationValidity>>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** View model with a fake API answering [result]. */
    private fun viewModel(result: suspend () -> CreateInvitationResult = { created }) =
        InviteViewModel { role, validity ->
            calls += role to validity
            result()
        }

    @Test
    fun defaultValidityIsOneHour() {
        val viewModel = viewModel()
        assertEquals(InvitationValidity.OneHour, viewModel.state.value.validity)

        viewModel.onIntent(InviteIntent.Create)

        assertEquals(listOf(InvitationRole.User to InvitationValidity.OneHour), calls)
    }

    @Test
    fun eachValidityOptionIsSent() {
        InvitationValidity.entries.forEach { validity ->
            val viewModel = viewModel()
            viewModel.onIntent(InviteIntent.ValiditySelected(validity))
            viewModel.onIntent(InviteIntent.Create)
        }

        assertEquals(InvitationValidity.entries.map { InvitationRole.User to it }, calls)
    }

    @Test
    fun eachRoleIsSent() {
        InvitationRole.entries.forEach { role ->
            val viewModel = viewModel()
            viewModel.onIntent(InviteIntent.RoleSelected(role))
            viewModel.onIntent(InviteIntent.Create)
        }

        assertEquals(InvitationRole.entries.map { it to InvitationValidity.OneHour }, calls)
    }

    @Test
    fun createdInvitationIsShown() {
        val viewModel = viewModel()

        viewModel.onIntent(InviteIntent.Create)

        assertEquals(invitation, viewModel.state.value.invitation)
        assertFalse(viewModel.state.value.isCreating)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun forbiddenIsShownAsError() {
        val viewModel = viewModel { CreateInvitationResult.Forbidden }

        viewModel.onIntent(InviteIntent.Create)

        assertEquals(CreateInvitationResult.Forbidden, viewModel.state.value.error)
        assertNull(viewModel.state.value.invitation)
    }

    @Test
    fun errorsAreShownAndClearedByAChange() {
        listOf(
            CreateInvitationResult.ServerUnavailable,
            CreateInvitationResult.ServerUnreachable,
            CreateInvitationResult.UnexpectedError,
        ).forEach { error ->
            val viewModel = viewModel { error }

            viewModel.onIntent(InviteIntent.Create)
            assertEquals(error, viewModel.state.value.error)
            assertFalse(viewModel.state.value.isCreating)

            viewModel.onIntent(InviteIntent.ValiditySelected(InvitationValidity.ThreeHours))
            assertNull(viewModel.state.value.error)
        }
    }

    @Test
    fun createRunsOnceAtATime() {
        val answer = CompletableDeferred<CreateInvitationResult>()
        val viewModel = viewModel { answer.await() }

        viewModel.onIntent(InviteIntent.Create)
        viewModel.onIntent(InviteIntent.Create)
        viewModel.onIntent(InviteIntent.RoleSelected(InvitationRole.Admin))

        assertTrue(viewModel.state.value.isCreating)
        assertEquals(InvitationRole.User, viewModel.state.value.role)
        answer.complete(created)
        assertEquals(1, calls.size)
        assertEquals(invitation, viewModel.state.value.invitation)
    }

    @Test
    fun copyAndShareSendTheLink() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(InviteIntent.Create)

        viewModel.onIntent(InviteIntent.CopyLink)
        assertEquals(InviteEffect.CopyLink(invitation.link), viewModel.effects.first())

        viewModel.onIntent(InviteIntent.ShareLink)
        assertEquals(InviteEffect.ShareLink(invitation.link), viewModel.effects.first())
    }

    @Test
    fun newInvitationShowsTheFormAgain() {
        val viewModel = viewModel()
        viewModel.onIntent(InviteIntent.ValiditySelected(InvitationValidity.SixHours))
        viewModel.onIntent(InviteIntent.Create)

        viewModel.onIntent(InviteIntent.NewInvitation)

        assertNull(viewModel.state.value.invitation)
        assertEquals(InvitationValidity.SixHours, viewModel.state.value.validity)
    }

    @Test
    fun closeDropsTheInvitation() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(InviteIntent.Create)

        viewModel.onIntent(InviteIntent.Close)

        assertEquals(InviteUiState(), viewModel.state.value)
        assertEquals(InviteEffect.Closed, viewModel.effects.first())
    }

    @Test
    fun closeCancelsARunningRequest() {
        val answer = CompletableDeferred<CreateInvitationResult>()
        val viewModel = viewModel { answer.await() }
        viewModel.onIntent(InviteIntent.Create)

        viewModel.onIntent(InviteIntent.Close)
        answer.complete(created)

        assertEquals(InviteUiState(), viewModel.state.value)
    }
}

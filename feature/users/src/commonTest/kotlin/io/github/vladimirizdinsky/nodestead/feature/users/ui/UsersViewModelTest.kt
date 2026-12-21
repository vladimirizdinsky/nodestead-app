package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.ManagedUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersError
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
class UsersViewModelTest {
    private val self = ManagedUser.Member("u1", "Alex", InvitationRole.Admin, isSelf = true)
    private val member = ManagedUser.Member("u2", "Sam", InvitationRole.User)
    private val invitation =
        ManagedUser.PendingInvitation("u3", InvitationRole.Visitor, Instant.parse("2026-12-18T12:00:00Z"))
    private val users = listOf(self, member, invitation)

    private val revoked = mutableListOf<String>()
    private var loads = 0
    private var loadResult: LoadUsersResult = LoadUsersResult.Loaded(users)
    private var revokeResult: RevokeUserResult = RevokeUserResult.Revoked

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** View model with fake use cases answering [loadResult] and [revokeResult]. */
    private fun viewModel() = UsersViewModel(
        loadUsers = {
            loads++
            loadResult
        },
        revokeUser = { id ->
            revoked += id
            revokeResult
        },
    )

    @Test
    fun loadsUsersAndInvitationsOnStart() {
        val state = viewModel().state.value

        assertFalse(state.isLoading)
        assertEquals(listOf(self, member), state.members)
        assertEquals(listOf(invitation), state.invitations)
    }

    @Test
    fun loadErrorCanBeRetried() {
        loadResult = LoadUsersResult.Failed(UsersError.ServerUnreachable)
        val viewModel = viewModel()
        assertEquals(UsersError.ServerUnreachable, viewModel.state.value.loadError)

        loadResult = LoadUsersResult.Loaded(users)
        viewModel.onIntent(UsersIntent.Refresh)

        assertNull(viewModel.state.value.loadError)
        assertEquals(users, viewModel.state.value.users)
    }

    @Test
    fun revokeSuccessRemovesUserAndReloads() {
        val viewModel = viewModel()
        loadResult = LoadUsersResult.Loaded(listOf(self, invitation))

        viewModel.onIntent(UsersIntent.RevokeRequested(member))
        assertEquals(member, viewModel.state.value.userToRevoke)
        assertTrue(revoked.isEmpty(), "nothing is revoked before the confirmation")
        viewModel.onIntent(UsersIntent.RevokeConfirmed)

        assertEquals(listOf("u2"), revoked)
        assertNull(viewModel.state.value.userToRevoke)
        assertEquals(listOf(self, invitation), viewModel.state.value.users)
        assertEquals(2, loads)
    }

    @Test
    fun pendingInvitationCanBeRevoked() {
        val viewModel = viewModel()

        viewModel.onIntent(UsersIntent.RevokeRequested(invitation))
        viewModel.onIntent(UsersIntent.RevokeConfirmed)

        assertEquals(listOf("u3"), revoked)
    }

    @Test
    fun revokeErrorStaysInDialog() {
        revokeResult = RevokeUserResult.Failed(UsersError.Forbidden)
        val viewModel = viewModel()

        viewModel.onIntent(UsersIntent.RevokeRequested(member))
        viewModel.onIntent(UsersIntent.RevokeConfirmed)

        val state = viewModel.state.value
        assertEquals(member, state.userToRevoke)
        assertEquals(UsersError.Forbidden, state.revokeError)
        assertFalse(state.isRevoking)
        assertEquals(users, state.users)
        assertEquals(1, loads)
    }

    @Test
    fun dismissDoesNotRevoke() {
        val viewModel = viewModel()

        viewModel.onIntent(UsersIntent.RevokeRequested(member))
        viewModel.onIntent(UsersIntent.RevokeDismissed)
        viewModel.onIntent(UsersIntent.RevokeConfirmed)

        assertNull(viewModel.state.value.userToRevoke)
        assertTrue(revoked.isEmpty())
    }

    @Test
    fun ownAccountCannotBeRevoked() {
        val viewModel = viewModel()

        viewModel.onIntent(UsersIntent.RevokeRequested(self))
        viewModel.onIntent(UsersIntent.RevokeConfirmed)

        assertNull(viewModel.state.value.userToRevoke)
        assertTrue(revoked.isEmpty())
    }

    @Test
    fun closingInviteReloadsList() {
        val viewModel = viewModel()

        viewModel.onIntent(UsersIntent.AddUser)
        assertTrue(viewModel.state.value.isInviting)
        viewModel.onIntent(UsersIntent.InviteClosed)

        assertFalse(viewModel.state.value.isInviting)
        assertEquals(2, loads)
    }

    @Test
    fun closeSendsClosed() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(UsersIntent.Close)

        assertEquals(UsersEffect.Closed, viewModel.effects.first())
    }

    @Test
    fun eachErrorHasText() {
        assertEquals(UsersError.entries.size, UsersError.entries.map(::usersErrorText).toSet().size)
    }
}

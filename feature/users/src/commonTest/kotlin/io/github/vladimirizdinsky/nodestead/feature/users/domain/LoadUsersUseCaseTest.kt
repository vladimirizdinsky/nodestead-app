package io.github.vladimirizdinsky.nodestead.feature.users.domain

import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class LoadUsersUseCaseTest {
    private val session = MutableStateFlow<Session?>(
        Session("http://home.test:8080", "admin-token", SessionUser("u1", "Alex", "admin")),
    )
    private val observeSession = ObserveSessionUseCase { session }

    private fun repository(result: LoadUsersResult) = object : UsersRepository {
        override suspend fun list(): LoadUsersResult = result

        override suspend fun revoke(id: String): RevokeUserResult = error("not used")
    }

    @Test
    fun marksOwnAccount() = runTest {
        val invitation = ManagedUser.PendingInvitation("u3", InvitationRole.User, Instant.parse("2026-12-18T12:00:00Z"))
        val loaded = LoadUsersResult.Loaded(
            listOf(
                ManagedUser.Member("u1", "Alex", InvitationRole.Admin),
                ManagedUser.Member("u2", "Sam", InvitationRole.Admin),
                invitation,
            ),
        )

        val result = LoadUsersUseCaseImpl(repository(loaded), observeSession)()

        val expected = listOf(
            ManagedUser.Member("u1", "Alex", InvitationRole.Admin, isSelf = true),
            ManagedUser.Member("u2", "Sam", InvitationRole.Admin),
            invitation,
        )
        assertEquals(LoadUsersResult.Loaded(expected), result)
    }

    @Test
    fun forwardsFailure() = runTest {
        val failed = LoadUsersResult.Failed(UsersError.Forbidden)

        assertEquals(failed, LoadUsersUseCaseImpl(repository(failed), observeSession)())
    }
}

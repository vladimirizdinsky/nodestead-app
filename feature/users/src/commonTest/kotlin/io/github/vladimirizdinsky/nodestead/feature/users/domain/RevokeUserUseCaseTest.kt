package io.github.vladimirizdinsky.nodestead.feature.users.domain

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RevokeUserUseCaseTest {
    @Test
    fun forwardsToRepository() = runTest {
        val calls = mutableListOf<String>()
        val repository = object : UsersRepository {
            override suspend fun list(): LoadUsersResult = error("not used")

            override suspend fun revoke(id: String): RevokeUserResult {
                calls += id
                return RevokeUserResult.Revoked
            }
        }

        assertEquals(RevokeUserResult.Revoked, RevokeUserUseCaseImpl(repository)("u2"))
        assertEquals(listOf("u2"), calls)
    }
}

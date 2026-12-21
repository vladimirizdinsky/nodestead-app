package io.github.vladimirizdinsky.nodestead.feature.users.domain

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CreateInvitationUseCaseTest {
    @Test
    fun forwardsToRepository() = runTest {
        val calls = mutableListOf<Pair<InvitationRole, InvitationValidity>>()
        val repository = object : InviteRepository {
            override suspend fun create(role: InvitationRole, validity: InvitationValidity): CreateInvitationResult {
                calls += role to validity
                return CreateInvitationResult.Forbidden
            }
        }

        val result = CreateInvitationUseCaseImpl(repository)(InvitationRole.Visitor, InvitationValidity.SixHours)

        assertEquals(CreateInvitationResult.Forbidden, result)
        assertEquals(listOf(InvitationRole.Visitor to InvitationValidity.SixHours), calls)
    }
}

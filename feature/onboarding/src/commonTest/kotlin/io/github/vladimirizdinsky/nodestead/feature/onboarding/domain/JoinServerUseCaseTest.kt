package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JoinServerUseCaseTest {
    private class FakeRepository(private val result: JoinResult) : InvitationRepository {
        var redeemed: Pair<InvitationLink, String>? = null

        override suspend fun redeem(link: InvitationLink, name: String): JoinResult {
            redeemed = link to name
            return result
        }
    }

    @Test
    fun validLinkIsRedeemedWithTrimmedName() = runTest {
        val repository = FakeRepository(JoinResult.Joined)

        val result = JoinServerUseCaseImpl(repository)("http://192.168.1.20:8080/invite/abc", "  Alex ")

        assertEquals(JoinResult.Joined, result)
        assertEquals(InvitationLink("http://192.168.1.20:8080", "abc") to "Alex", repository.redeemed)
    }

    @Test
    fun invalidLinkIsNotRedeemed() = runTest {
        val repository = FakeRepository(JoinResult.Joined)

        val result = JoinServerUseCaseImpl(repository)("http://home.example.org/invite/abc", "Alex")

        assertEquals(JoinResult.InvalidLink(InvitationLinkError.InsecureHttp), result)
        assertNull(repository.redeemed)
    }

    @Test
    fun invalidNameIsNotRedeemed() = runTest {
        val repository = FakeRepository(JoinResult.Joined)
        val useCase = JoinServerUseCaseImpl(repository)

        assertEquals(JoinResult.InvalidName, useCase("https://home.example.org/invite/abc", "   "))
        assertEquals(JoinResult.InvalidName, useCase("https://home.example.org/invite/abc", "x".repeat(41)))
        assertNull(repository.redeemed)
    }

    @Test
    fun repositoryErrorIsReturned() = runTest {
        val result = JoinServerUseCaseImpl(FakeRepository(JoinResult.InvitationExpired))(
            "https://home.example.org/invite/abc",
            "Alex",
        )

        assertEquals(JoinResult.InvitationExpired, result)
    }
}

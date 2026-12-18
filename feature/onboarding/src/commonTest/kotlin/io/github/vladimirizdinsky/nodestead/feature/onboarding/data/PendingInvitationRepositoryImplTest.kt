package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PendingInvitationRepositoryImplTest {
    private val link = "https://home.example.org/invite/abc"

    @Test
    fun linkOfferedBeforeCollectingIsKept() = runTest {
        val repository = PendingInvitationRepositoryImpl()

        repository.offer(link)

        assertEquals(link, repository.invitations.first())
    }

    @Test
    fun onlyTheLatestWaitingLinkIsKept() = runTest {
        val repository = PendingInvitationRepositoryImpl()

        repository.offer("https://old.example.org/invite/old")
        repository.offer(link)

        assertEquals(link, repository.invitations.first())
    }

    @Test
    fun linksOfferedOneAfterAnotherAreDelivered() = runTest {
        val repository = PendingInvitationRepositoryImpl()
        val received = mutableListOf<String>()
        val collector = launch { repository.invitations.take(2).toList(received) }

        repository.offer(link)
        testScheduler.runCurrent()
        repository.offer(link)
        collector.join()

        assertEquals(listOf(link, link), received)
    }
}

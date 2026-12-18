package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveOpenedInvitationsUseCaseTest {
    @Test
    fun openedLinksComeFromTheRepository() = runTest {
        val links = listOf("https://home.example.org/invite/abc", "https://other.example.org/invite/xyz")

        val observed = ObserveOpenedInvitationsUseCaseImpl(FakePendingInvitationRepository(links))().toList()

        assertEquals(links, observed)
    }
}

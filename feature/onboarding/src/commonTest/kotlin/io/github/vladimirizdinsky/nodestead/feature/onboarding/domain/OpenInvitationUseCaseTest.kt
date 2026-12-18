package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class OpenInvitationUseCaseTest {
    @Test
    fun linkIsOfferedToOnboarding() {
        val repository = FakePendingInvitationRepository()

        OpenInvitationUseCaseImpl(repository)("https://home.example.org/invite/abc")

        assertEquals(listOf("https://home.example.org/invite/abc"), repository.offered)
    }
}

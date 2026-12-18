package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParseInviteDeepLinkUseCaseTest {
    private val useCase = ParseInviteDeepLinkUseCaseImpl()

    @Test
    fun inviteDeepLinkReturnsTheInvitationLink() {
        assertEquals(
            "https://home.example.org/invite/abc",
            useCase("nodestead://invite?link=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc"),
        )
    }

    @Test
    fun otherUriReturnsNull() {
        assertNull(useCase("https://home.example.org/invite/abc"))
        assertNull(useCase("nodestead://invite?link=http%3A%2F%2Fhome.example.org%2Finvite%2Fabc"))
    }
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CheckInvitationLinkUseCaseTest {
    private val check = CheckInvitationLinkUseCaseImpl()

    @Test
    fun invitationLinkIsValid() {
        assertNull(check(" https://home.example.org/invite/abc\n"))
    }

    @Test
    fun otherTextsReturnTheParserError() {
        assertEquals(InvitationLinkError.Malformed, check("WIFI:S:Home;T:WPA;P:secret;;"))
        assertEquals(InvitationLinkError.Malformed, check("https://home.example.org/"))
        assertEquals(InvitationLinkError.InsecureHttp, check("http://home.example.org/invite/abc"))
    }
}

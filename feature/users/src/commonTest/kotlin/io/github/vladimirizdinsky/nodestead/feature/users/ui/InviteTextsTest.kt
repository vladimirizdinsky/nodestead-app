package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

class InviteTextsTest {
    @Test
    fun expiryTimeIsLocalHoursAndMinutes() {
        val instant = Instant.parse("2026-12-18T07:05:00Z")

        assertEquals("07:05", expiryTime(instant, TimeZone.UTC))
        assertEquals("08:05", expiryTime(instant, TimeZone.of("+01:00")))
    }

    @Test
    fun everyErrorHasText() {
        listOf(
            CreateInvitationResult.Forbidden,
            CreateInvitationResult.ServerUnavailable,
            CreateInvitationResult.ServerUnreachable,
            CreateInvitationResult.UnexpectedError,
        ).forEach { assertNotNull(inviteErrorText(it), "$it") }
    }

    @Test
    fun createdHasNoErrorText() {
        val invitation = CreatedInvitation("http://home.test/invite/a", Instant.DISTANT_FUTURE)
        val created = CreateInvitationResult.Created(invitation)

        assertNull(inviteErrorText(created))
    }
}

package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import io.github.vladimirizdinsky.nodestead.feature.users.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_expires
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_expires_tomorrow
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
        val now = Instant.parse("2026-12-18T06:05:00Z")

        assertEquals("07:05", expiryText(instant, now, TimeZone.UTC).time)
        assertEquals("08:05", expiryText(instant, now, TimeZone.of("+01:00")).time)
    }

    @Test
    fun expiryTodayHasNoDay() {
        val expiry = expiryText(
            expiresAt = Instant.parse("2026-12-18T22:30:00Z"),
            now = Instant.parse("2026-12-18T10:30:00Z"),
            timeZone = TimeZone.UTC,
        )

        assertEquals(ExpiryText(Res.string.users_invite_expires, "22:30"), expiry)
    }

    @Test
    fun expiryOnNextDayIsTomorrow() {
        val expiry = expiryText(
            expiresAt = Instant.parse("2026-12-19T08:00:00Z"),
            now = Instant.parse("2026-12-18T20:00:00Z"),
            timeZone = TimeZone.UTC,
        )

        assertEquals(ExpiryText(Res.string.users_invite_expires_tomorrow, "08:00"), expiry)
    }

    @Test
    fun expiryDayIsLocal() {
        val expiresAt = Instant.parse("2026-12-18T23:30:00Z")
        val now = Instant.parse("2026-12-18T20:00:00Z")

        assertEquals(Res.string.users_invite_expires, expiryText(expiresAt, now, TimeZone.UTC).text)
        // 00:30 on the next day one hour east of UTC
        assertEquals(
            ExpiryText(Res.string.users_invite_expires_tomorrow, "00:30"),
            expiryText(expiresAt, now, TimeZone.of("+01:00")),
        )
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

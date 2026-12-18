package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OnboardingErrorTextsTest {
    private val failures = listOf(
        JoinResult.InvalidLink(InvitationLinkError.Malformed),
        JoinResult.InvalidLink(InvitationLinkError.InsecureHttp),
        JoinResult.InvalidName,
        JoinResult.InvitationNotFound,
        JoinResult.InvitationExpired,
        JoinResult.TooManyAttempts,
        JoinResult.ServerUnavailable,
        JoinResult.ServerUnreachable,
        JoinResult.UnexpectedError,
    )

    @Test
    fun joinedHasNoErrorText() {
        assertNull(joinErrorText(JoinResult.Joined))
    }

    @Test
    fun everyFailureHasItsOwnText() {
        val keys = failures.map { checkNotNull(joinErrorText(it)) { "no text for $it" }.key }
        assertEquals(failures.size, keys.toSet().size, "texts are not distinct: $keys")
    }

    @Test
    fun invalidNameUsesItsText() {
        assertEquals("onboarding_error_invalid_name", joinErrorText(JoinResult.InvalidName)?.key)
    }
}

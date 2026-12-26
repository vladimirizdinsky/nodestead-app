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
        // an unknown and an expired or used invitation share "This link is no longer valid"
        val distinct = failures - JoinResult.InvitationNotFound
        val keys = distinct.map { checkNotNull(joinErrorText(it)) { "no text for $it" }.key }
        assertEquals(distinct.size, keys.toSet().size, "texts are not distinct: $keys")
    }

    @Test
    fun invalidOrUsedInvitationsShareOneText() {
        assertEquals("onboarding_error_link_no_longer_valid", joinErrorText(JoinResult.InvitationNotFound)?.key)
        assertEquals("onboarding_error_link_no_longer_valid", joinErrorText(JoinResult.InvitationExpired)?.key)
    }

    @Test
    fun serverUnreachableUsesItsText() {
        assertEquals("onboarding_error_server_unreachable", joinErrorText(JoinResult.ServerUnreachable)?.key)
    }

    @Test
    fun joinedHasNoErrorField() {
        assertNull(joinErrorField(JoinResult.Joined))
    }

    @Test
    fun nameProblemIsShownUnderTheNameField() {
        assertEquals(JoinErrorField.Name, joinErrorField(JoinResult.InvalidName))
    }

    @Test
    fun linkAndServerProblemsAreShownUnderTheLinkField() {
        (failures - JoinResult.InvalidName).forEach { failure ->
            assertEquals(JoinErrorField.Link, joinErrorField(failure), "field of $failure")
        }
    }

    @Test
    fun invalidNameUsesItsText() {
        assertEquals("onboarding_error_invalid_name", joinErrorText(JoinResult.InvalidName)?.key)
    }
}

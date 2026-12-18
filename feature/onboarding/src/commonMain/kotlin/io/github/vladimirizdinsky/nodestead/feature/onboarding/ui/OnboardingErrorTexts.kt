package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_invalid_name
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_invitation_expired
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_invitation_not_found
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_link_insecure_http
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_link_malformed
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_server_unavailable
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_server_unreachable
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_too_many_attempts
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_error_unexpected
import org.jetbrains.compose.resources.StringResource

/**
 * Text shown for a failed join, or `null` for [JoinResult.Joined]. [JoinResult.InvalidName] takes the maximum name
 * length as its argument.
 */
internal fun joinErrorText(result: JoinResult): StringResource? = when (result) {
    JoinResult.Joined -> null
    is JoinResult.InvalidLink -> when (result.error) {
        InvitationLinkError.Malformed -> Res.string.onboarding_error_link_malformed
        InvitationLinkError.InsecureHttp -> Res.string.onboarding_error_link_insecure_http
    }
    JoinResult.InvalidName -> Res.string.onboarding_error_invalid_name
    JoinResult.InvitationNotFound -> Res.string.onboarding_error_invitation_not_found
    JoinResult.InvitationExpired -> Res.string.onboarding_error_invitation_expired
    JoinResult.TooManyAttempts -> Res.string.onboarding_error_too_many_attempts
    JoinResult.ServerUnavailable -> Res.string.onboarding_error_server_unavailable
    JoinResult.ServerUnreachable -> Res.string.onboarding_error_server_unreachable
    JoinResult.UnexpectedError -> Res.string.onboarding_error_unexpected
}

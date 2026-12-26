package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult

/** The form field under which the error of a failed join is shown. */
internal enum class JoinErrorField { Link, Name }

/** Field of a failed join's error: a problem with the name under the name field, anything else under the link. */
internal fun joinErrorField(result: JoinResult): JoinErrorField? = when (result) {
    JoinResult.Joined -> null
    JoinResult.InvalidName -> JoinErrorField.Name
    else -> JoinErrorField.Link
}

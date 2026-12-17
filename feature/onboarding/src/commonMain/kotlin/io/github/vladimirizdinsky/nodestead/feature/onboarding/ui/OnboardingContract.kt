package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.MAX_NAME_LENGTH

/** Everything the onboarding screen renders; [error] is the result of the last failed join. */
data class OnboardingUiState(
    val link: String = "",
    val name: String = "",
    val isJoining: Boolean = false,
    val error: JoinResult? = null,
) {
    /** "Join" is enabled when both fields are filled in and no join is running. */
    val canJoin: Boolean
        get() = !isJoining && link.isNotBlank() && name.trim().length in 1..MAX_NAME_LENGTH
}

/** User intents sent to [OnboardingViewModel.onIntent]. */
sealed interface OnboardingIntent {
    data class LinkChanged(val link: String) : OnboardingIntent

    data class NameChanged(val name: String) : OnboardingIntent

    /** Redeem the invitation of the link for the name. */
    data object Join : OnboardingIntent
}

/** One-off events of [OnboardingViewModel]. */
sealed interface OnboardingEffect {
    /** The invitation was redeemed and the session saved. */
    data object Joined : OnboardingEffect
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.MAX_NAME_LENGTH

/**
 * Everything the onboarding screen renders; [error] is the result of the last failed join or scan. [isScanning] shows
 * the QR scanner; [isCameraDenied] explains that the camera is not allowed and the link has to be pasted.
 * [canCancel] is `true` while a session exists (onboarding opened to replace it), so the user can go back to the app
 * with that session.
 */
data class OnboardingUiState(
    val link: String = "",
    val name: String = "",
    val isJoining: Boolean = false,
    val error: JoinResult? = null,
    val isScanning: Boolean = false,
    val isCameraDenied: Boolean = false,
    val canCancel: Boolean = false,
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

    /** Open the QR scanner. */
    data object ScanQrCode : OnboardingIntent

    /** Close the QR scanner without a result. */
    data object CancelScan : OnboardingIntent

    /** The scanner read [text]; it fills in the link only if it is an invitation link. */
    data class QrCodeScanned(val text: String) : OnboardingIntent

    /** The user did not allow the camera. */
    data object CameraPermissionDenied : OnboardingIntent

    /** Leave onboarding and keep the current session; only possible with [OnboardingUiState.canCancel]. */
    data object Cancel : OnboardingIntent
}

/** One-off events of [OnboardingViewModel]. */
sealed interface OnboardingEffect {
    /** The invitation was redeemed and its session replaced the previous one (a first join needs no event). */
    data object Joined : OnboardingEffect

    /** The user left onboarding; the current session stays. */
    data object Cancelled : OnboardingEffect
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.MAX_NAME_LENGTH

/**
 * Everything the onboarding screen renders; [error] is the result of the last failed join or scan. [isScanning] shows
 * the QR scanner; [isCameraDenied] explains that the camera is not allowed and the link has to be pasted.
 * [canCancel] is `true` while a session exists (onboarding opened to replace it), so the user can go back to the app
 * with that session. [localNetworkAccess] tracks the access to the home network that a join to a local server needs.
 */
data class OnboardingUiState(
    val link: String = "",
    val name: String = "",
    val isJoining: Boolean = false,
    val error: JoinResult? = null,
    val isScanning: Boolean = false,
    val isCameraDenied: Boolean = false,
    val canCancel: Boolean = false,
    val localNetworkAccess: LocalNetworkAccessStatus = LocalNetworkAccessStatus.None,
) {
    /** "Join" is enabled when both fields are filled in and no join (or its access request) is running. */
    val canJoin: Boolean
        get() = !isJoining && localNetworkAccess != LocalNetworkAccessStatus.Requesting &&
            link.isNotBlank() && name.trim().length in 1..MAX_NAME_LENGTH
}

/** The local network access of a join to a server in the home network. */
enum class LocalNetworkAccessStatus {
    /** No join waits for the access. */
    None,

    /** The route checks or requests the access; the join continues when it is granted. */
    Requesting,

    /** Not allowed; "Join" asks again. */
    Denied,

    /** Not allowed and the system no longer asks; the user grants it in the app's system settings. */
    PermanentlyDenied,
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

    /**
     * The local network access after [OnboardingEffect.CheckLocalNetworkAccess] (or after returning from the system
     * settings); [LocalNetworkAccess.Granted] continues the waiting join.
     */
    data class LocalNetworkAccessResult(val access: LocalNetworkAccess) : OnboardingIntent

    /** Open the app's system settings to allow the local network access (after it was permanently denied). */
    data object OpenLocalNetworkSettings : OnboardingIntent
}

/** One-off events of [OnboardingViewModel]. */
sealed interface OnboardingEffect {
    /** The invitation was redeemed and its session replaced the previous one (a first join needs no event). */
    data object Joined : OnboardingEffect

    /** The user left onboarding; the current session stays. */
    data object Cancelled : OnboardingEffect

    /**
     * The join goes to a local server: check the local network access, request it if missing and report the outcome
     * as [OnboardingIntent.LocalNetworkAccessResult].
     */
    data object CheckLocalNetworkAccess : OnboardingEffect

    /** Open the app's system settings so the user can allow the local network access. */
    data object OpenLocalNetworkSettings : OnboardingEffect

    /** A scanned link was filled in: focus the name field (and open the keyboard). */
    data object FocusName : OnboardingEffect
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** Checks a text (e.g. a scanned QR code) with the same parser as a pasted link; `null` means a valid link. */
fun interface CheckInvitationLinkUseCase {
    operator fun invoke(text: String): InvitationLinkError?
}

/** [CheckInvitationLinkUseCase] backed by [parseInvitationLink]. */
class CheckInvitationLinkUseCaseImpl : CheckInvitationLinkUseCase {
    override fun invoke(text: String): InvitationLinkError? =
        (parseInvitationLink(text) as? ParsedInvitationLink.Invalid)?.error
}

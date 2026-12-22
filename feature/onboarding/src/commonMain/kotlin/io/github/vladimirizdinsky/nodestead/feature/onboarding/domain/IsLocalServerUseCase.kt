package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import io.github.vladimirizdinsky.nodestead.core.localnetwork.isLocalServerUrl

/**
 * Whether the server of an invitation [link] is in the home network (rule of `core:localnetwork`), so joining needs
 * the local network access first. A text that is not a valid invitation link is not local.
 */
fun interface IsLocalServerUseCase {
    operator fun invoke(link: String): Boolean
}

/** [IsLocalServerUseCase] that parses the link with [parseInvitationLink] and checks its server address. */
class IsLocalServerUseCaseImpl : IsLocalServerUseCase {
    override fun invoke(link: String): Boolean =
        (parseInvitationLink(link) as? ParsedInvitationLink.Valid)?.link?.serverUrl?.let(::isLocalServerUrl) ?: false
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlinx.coroutines.flow.Flow

/** The invitation link of an opened deep link, or `null` if it is not a usable invite deep link. */
fun interface ParseInviteDeepLinkUseCase {
    operator fun invoke(uri: String): String?
}

/** [ParseInviteDeepLinkUseCase] over [parseInviteDeepLink]. */
class ParseInviteDeepLinkUseCaseImpl : ParseInviteDeepLinkUseCase {
    override fun invoke(uri: String): String? = parseInviteDeepLink(uri)
}

/** Hands an invitation link (e.g. from a deep link) over to onboarding, which fills it in. */
fun interface OpenInvitationUseCase {
    operator fun invoke(link: String)
}

/** [OpenInvitationUseCase] that offers the link through the [repository]. */
class OpenInvitationUseCaseImpl(private val repository: PendingInvitationRepository) : OpenInvitationUseCase {
    override fun invoke(link: String) = repository.offer(link)
}

/** Invitation links handed over by [OpenInvitationUseCase], each delivered once. */
fun interface ObserveOpenedInvitationsUseCase {
    operator fun invoke(): Flow<String>
}

/** [ObserveOpenedInvitationsUseCase] that reads the links of the [repository]. */
class ObserveOpenedInvitationsUseCaseImpl(
    private val repository: PendingInvitationRepository,
) : ObserveOpenedInvitationsUseCase {
    override fun invoke(): Flow<String> = repository.invitations
}

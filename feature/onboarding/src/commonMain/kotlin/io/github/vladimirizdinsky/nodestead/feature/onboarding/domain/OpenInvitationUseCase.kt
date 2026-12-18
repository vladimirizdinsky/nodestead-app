package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** Hands an invitation link (e.g. from a deep link) over to onboarding, which fills it in. */
fun interface OpenInvitationUseCase {
    operator fun invoke(link: String)
}

/** [OpenInvitationUseCase] that offers the link through the [repository]. */
class OpenInvitationUseCaseImpl(private val repository: PendingInvitationRepository) : OpenInvitationUseCase {
    override fun invoke(link: String) = repository.offer(link)
}

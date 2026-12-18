package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlinx.coroutines.flow.Flow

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

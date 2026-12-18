package io.github.vladimirizdinsky.nodestead.feature.users.domain

/** Creates an invitation for a new user with [role], redeemable for [validity]. */
fun interface CreateInvitationUseCase {
    suspend operator fun invoke(role: InvitationRole, validity: InvitationValidity): CreateInvitationResult
}

/** [CreateInvitationUseCase] that forwards to the [repository]. */
class CreateInvitationUseCaseImpl(private val repository: InviteRepository) : CreateInvitationUseCase {
    override suspend fun invoke(role: InvitationRole, validity: InvitationValidity): CreateInvitationResult =
        repository.create(role, validity)
}

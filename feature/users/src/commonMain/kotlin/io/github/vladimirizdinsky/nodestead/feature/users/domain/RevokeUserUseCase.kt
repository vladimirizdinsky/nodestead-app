package io.github.vladimirizdinsky.nodestead.feature.users.domain

/** Revokes a user with all its devices, or a pending invitation. */
fun interface RevokeUserUseCase {
    suspend operator fun invoke(id: String): RevokeUserResult
}

/** [RevokeUserUseCase] that forwards to the [repository]. */
class RevokeUserUseCaseImpl(private val repository: UsersRepository) : RevokeUserUseCase {
    override suspend fun invoke(id: String): RevokeUserResult = repository.revoke(id)
}

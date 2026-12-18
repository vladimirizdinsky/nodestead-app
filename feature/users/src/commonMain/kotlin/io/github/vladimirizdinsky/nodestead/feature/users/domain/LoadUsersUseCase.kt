package io.github.vladimirizdinsky.nodestead.feature.users.domain

import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase

/** Loads the users and pending invitations; the account of this app is marked [ManagedUser.Member.isSelf]. */
fun interface LoadUsersUseCase {
    suspend operator fun invoke(): LoadUsersResult
}

/** [LoadUsersUseCase] over the [repository]; the own account is the user of the current session. */
class LoadUsersUseCaseImpl(
    private val repository: UsersRepository,
    private val observeSession: ObserveSessionUseCase,
) : LoadUsersUseCase {
    override suspend fun invoke(): LoadUsersResult {
        val result = repository.list()
        if (result !is LoadUsersResult.Loaded) return result
        val selfId = observeSession().value?.user?.id
        return LoadUsersResult.Loaded(
            result.users.map { if (it is ManagedUser.Member && it.id == selfId) it.copy(isSelf = true) else it },
        )
    }
}

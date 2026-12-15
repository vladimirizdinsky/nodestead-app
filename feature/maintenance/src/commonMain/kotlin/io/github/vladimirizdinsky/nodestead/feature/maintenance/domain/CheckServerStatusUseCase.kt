package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

/** Checks whether the server is available; a failure means the state is unknown. */
fun interface CheckServerStatusUseCase {
    suspend operator fun invoke(): Result<ServerState>
}

/** [CheckServerStatusUseCase] that asks the [repository]. */
class CheckServerStatusUseCaseImpl(private val repository: ServerStatusRepository) : CheckServerStatusUseCase {
    override suspend fun invoke(): Result<ServerState> = repository.getServerState()
}

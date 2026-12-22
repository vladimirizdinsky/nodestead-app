package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

import io.github.vladimirizdinsky.nodestead.core.localnetwork.isLocalServerUrl
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase

/**
 * Whether the server of the current session is in the home network (rule of `core:localnetwork`), so reaching it may
 * need the local network access. `false` without a session.
 */
fun interface IsSessionServerLocalUseCase {
    operator fun invoke(): Boolean
}

/** [IsSessionServerLocalUseCase] over the `serverUrl` of the session reported by [observeSession]. */
class IsSessionServerLocalUseCaseImpl(private val observeSession: ObserveSessionUseCase) : IsSessionServerLocalUseCase {
    override fun invoke(): Boolean = observeSession().value?.serverUrl?.let(::isLocalServerUrl) ?: false
}

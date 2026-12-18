package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.coroutines.flow.StateFlow

/** The current [Session] (`null` without one) and its changes: saved by onboarding, cleared on logout. */
fun interface ObserveSessionUseCase {
    operator fun invoke(): StateFlow<Session?>
}

/** [ObserveSessionUseCase] that reads the session of the [store]. */
class ObserveSessionUseCaseImpl(private val store: SessionStore) : ObserveSessionUseCase {
    override fun invoke(): StateFlow<Session?> = store.session
}

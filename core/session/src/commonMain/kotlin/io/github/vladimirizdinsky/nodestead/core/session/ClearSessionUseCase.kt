package io.github.vladimirizdinsky.nodestead.core.session

/** Removes the current session (e.g. before joining another server); the app returns to onboarding. */
fun interface ClearSessionUseCase {
    operator fun invoke()
}

/** [ClearSessionUseCase] that clears the [store]. */
class ClearSessionUseCaseImpl(private val store: SessionStore) : ClearSessionUseCase {
    override fun invoke() = store.clear()
}

package io.github.vladimirizdinsky.nodestead.core.session

import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module of `core:session`: the platform [SecureStorage], the shared [SessionStore] and
 * [ObserveSessionUseCase] / [ClearSessionUseCase].
 */
val sessionModule: Module = module {
    includes(secureStorageModule)
    single { SessionStore(get()) }
    factory<ObserveSessionUseCase> { ObserveSessionUseCaseImpl(get()) }
    factory<ClearSessionUseCase> { ClearSessionUseCaseImpl(get()) }
}

/** Provides the platform [SecureStorage] (Android needs `androidContext`). */
internal expect val secureStorageModule: Module

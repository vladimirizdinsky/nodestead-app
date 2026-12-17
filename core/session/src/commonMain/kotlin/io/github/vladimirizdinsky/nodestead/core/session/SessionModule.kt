package io.github.vladimirizdinsky.nodestead.core.session

import org.koin.core.module.Module
import org.koin.dsl.module

/** Koin module of `core:session`: the [SessionStore] over the platform [SecureStorage] of [secureStorageModule]. */
val sessionModule: Module = module {
    includes(secureStorageModule)
    single { SessionStore(get()) }
}

/** Platform [SecureStorage]: Android Keystore (needs an Android `Context` in Koin) or iOS Keychain. */
internal expect val secureStorageModule: Module

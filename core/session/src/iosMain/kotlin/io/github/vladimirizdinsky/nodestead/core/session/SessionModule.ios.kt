package io.github.vladimirizdinsky.nodestead.core.session

import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val secureStorageModule: Module = module {
    single<SecureStorage> { KeychainSecureStorage() }
}

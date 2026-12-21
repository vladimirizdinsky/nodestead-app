package io.github.vladimirizdinsky.nodestead.feature.users.di

import io.github.vladimirizdinsky.nodestead.core.network.networkModule
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.sessionModule
import io.github.vladimirizdinsky.nodestead.feature.users.data.UsersApi
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InviteRepository
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersRepository
import io.github.vladimirizdinsky.nodestead.feature.users.ui.InviteViewModel
import io.github.vladimirizdinsky.nodestead.feature.users.ui.UsersViewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class UsersModuleTest {
    @Test
    fun usersModuleResolves() {
        // The platform storage needs a device (Android Context / iOS Keychain), so the test replaces it.
        val testStorage = module { single<SecureStorage> { NoSecureStorage } }
        val app = koinApplication { modules(sessionModule, networkModule("0.1.0"), usersModule, testStorage) }
        try {
            with(app.koin) {
                assertNotNull(get<UsersApi>())
                assertNotNull(get<InviteRepository>())
                assertNotNull(get<CreateInvitationUseCase>())
                assertNotNull(get<UsersRepository>())
                assertNotNull(get<LoadUsersUseCase>())
                assertNotNull(get<RevokeUserUseCase>())
                assertNotNull(get<InviteViewModel>())
                assertNotNull(get<UsersViewModel>())
            }
        } finally {
            app.close()
        }
    }
}

/** Storage without a session. */
private object NoSecureStorage : SecureStorage {
    override fun read(): String? = null

    override fun write(value: String) = Unit

    override fun delete() = Unit
}

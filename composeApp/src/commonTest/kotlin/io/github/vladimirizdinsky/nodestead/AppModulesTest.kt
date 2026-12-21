package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.feature.maintenance.data.StatusApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.data.OnboardingApi
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.OpenInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ParseInviteDeepLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.PendingInvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingViewModel
import io.github.vladimirizdinsky.nodestead.feature.users.data.UsersApi
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InviteRepository
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersRepository
import io.github.vladimirizdinsky.nodestead.feature.users.ui.InviteViewModel
import io.github.vladimirizdinsky.nodestead.feature.users.ui.UsersViewModel
import io.ktor.client.HttpClient
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame

class AppModulesTest {
    private fun withKoin(block: KoinApplication.() -> Unit) {
        // The platform storage needs a device (Android Context / iOS Keychain), so tests replace it.
        val testStorage = module { single<SecureStorage> { NoSecureStorage } }
        val app = koinApplication { modules(appModules("0.1.0") + testStorage) }
        try {
            app.block()
        } finally {
            app.close()
        }
    }

    @Test
    fun allModulesResolve() = withKoin {
        assertNotNull(koin.get<HttpClient>())
        assertNotNull(koin.get<SessionStore>())
        assertNotNull(koin.get<ObserveSessionUseCase>())
        assertNotNull(koin.get<AppViewModel>())
        assertNotNull(koin.get<ApiClient>())
        assertNotNull(koin.get<StatusApi>())
        assertNotNull(koin.get<ServerStatusRepository>())
        assertNotNull(koin.get<CheckServerStatusUseCase>())
        assertNotNull(koin.get<MaintenanceViewModel>())
        assertNotNull(koin.get<OnboardingApi>())
        assertNotNull(koin.get<InvitationRepository>())
        assertNotNull(koin.get<JoinServerUseCase>())
        assertNotNull(koin.get<ParseInviteDeepLinkUseCase>())
        assertNotNull(koin.get<OpenInvitationUseCase>())
        assertNotNull(koin.get<ObserveOpenedInvitationsUseCase>())
        assertNotNull(koin.get<OnboardingViewModel>())
        assertNotNull(koin.get<UsersApi>())
        assertNotNull(koin.get<InviteRepository>())
        assertNotNull(koin.get<CreateInvitationUseCase>())
        assertNotNull(koin.get<InviteViewModel>())
        assertNotNull(koin.get<UsersRepository>())
        assertNotNull(koin.get<LoadUsersUseCase>())
        assertNotNull(koin.get<RevokeUserUseCase>())
        assertNotNull(koin.get<UsersViewModel>())
    }

    @Test
    fun httpClientIsShared() = withKoin {
        assertSame(koin.get<HttpClient>(), koin.get<HttpClient>())
    }

    @Test
    fun pendingInvitationsAreShared() = withKoin {
        assertSame(koin.get<PendingInvitationRepository>(), koin.get<PendingInvitationRepository>())
    }

    @Test
    fun sessionStoreIsShared() = withKoin {
        assertSame(koin.get<SessionStore>(), koin.get<SessionStore>())
    }
}

/** Storage without a session. */
private object NoSecureStorage : SecureStorage {
    override fun read(): String? = null

    override fun write(value: String) = Unit

    override fun delete() = Unit
}

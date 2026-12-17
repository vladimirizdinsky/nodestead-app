package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import io.ktor.client.HttpClient
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

class AppModulesTest {
    private val server = ServerConfig(baseUrl = "https://example.com", appVersion = "0.1.0")

    private fun withKoin(server: ServerConfig?, block: KoinApplication.() -> Unit) {
        // The platform storage needs a device (Android Context / iOS Keychain), so tests replace it.
        val app = koinApplication { modules(appModules(server) + module { single<SecureStorage> { NoSecureStorage } }) }
        try {
            app.block()
        } finally {
            app.close()
        }
    }

    @Test
    fun allModulesResolve() = withKoin(server) {
        assertNotNull(koin.get<HttpClient>())
        assertNotNull(koin.get<SessionStore>())
        assertNotNull(koin.get<NodesteadApi>())
        assertNotNull(koin.get<ServerStatusRepository>())
        assertNotNull(koin.get<CheckServerStatusUseCase>())
        assertNotNull(koin.get<MaintenanceViewModel>())
    }

    @Test
    fun httpClientIsShared() = withKoin(server) {
        assertSame(koin.get<HttpClient>(), koin.get<HttpClient>())
    }

    @Test
    fun sessionStoreIsShared() = withKoin(server) {
        assertSame(koin.get<SessionStore>(), koin.get<SessionStore>())
    }

    @Test
    fun noServerGivesOnlySessionStore() = withKoin(null) {
        assertNotNull(koin.get<SessionStore>())
        assertNull(koin.getOrNull<NodesteadApi>())
    }
}

/** Storage without a session. */
private object NoSecureStorage : SecureStorage {
    override fun read(): String? = null

    override fun write(value: String) = Unit

    override fun delete() = Unit
}

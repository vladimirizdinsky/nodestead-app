package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import io.ktor.client.HttpClient
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AppModulesTest {
    private val server = ServerConfig(baseUrl = "https://example.com", appVersion = "0.1.0")

    private fun withKoin(server: ServerConfig?, block: KoinApplication.() -> Unit) {
        val app = koinApplication { modules(appModules(server)) }
        try {
            app.block()
        } finally {
            app.close()
        }
    }

    @Test
    fun allModulesResolve() = withKoin(server) {
        assertNotNull(koin.get<HttpClient>())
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
    fun noServerGivesNoModules() {
        assertTrue(appModules(null).isEmpty())
    }
}

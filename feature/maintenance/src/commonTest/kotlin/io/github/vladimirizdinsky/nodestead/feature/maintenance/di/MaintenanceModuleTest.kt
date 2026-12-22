package io.github.vladimirizdinsky.nodestead.feature.maintenance.di

import io.github.vladimirizdinsky.nodestead.core.network.networkModule
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.sessionModule
import io.github.vladimirizdinsky.nodestead.feature.maintenance.data.StatusApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.IsSessionServerLocalUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class MaintenanceModuleTest {
    @Test
    fun maintenanceModuleResolves() {
        // The platform storage needs a device (Android Context / iOS Keychain), so the test replaces it.
        val testStorage = module { single<SecureStorage> { NoSecureStorage } }
        val app = koinApplication { modules(sessionModule, networkModule("0.1.0"), maintenanceModule, testStorage) }
        try {
            with(app.koin) {
                assertNotNull(get<StatusApi>())
                assertNotNull(get<ServerStatusRepository>())
                assertNotNull(get<CheckServerStatusUseCase>())
                assertNotNull(get<IsSessionServerLocalUseCase>())
                assertNotNull(get<MaintenanceViewModel>())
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

package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.network.networkModule
import io.github.vladimirizdinsky.nodestead.core.session.sessionModule
import io.github.vladimirizdinsky.nodestead.feature.maintenance.di.maintenanceModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

/** Koin modules of all app modules for [server]; without a server (no address yet) nothing talks to a server. */
fun appModules(server: ServerConfig?): List<Module> = if (server == null) {
    emptyList()
} else {
    listOf(sessionModule, networkModule(server.baseUrl, server.appVersion), maintenanceModule)
}

/**
 * Starts Koin once per process with [appModules] for [server] plus the [platformModule] of the entry point (e.g. the
 * Android `Context`); called by the platform entry points before [App]. Later calls are ignored, so objects (e.g. the
 * shared `HttpClient`) survive an Android configuration change.
 */
fun initKoin(server: ServerConfig?, platformModule: Module = module {}) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin { modules(appModules(server) + platformModule) }
}

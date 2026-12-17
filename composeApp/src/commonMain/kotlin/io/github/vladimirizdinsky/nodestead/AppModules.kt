package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.network.networkModule
import io.github.vladimirizdinsky.nodestead.core.session.sessionModule
import io.github.vladimirizdinsky.nodestead.feature.maintenance.di.maintenanceModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.mp.KoinPlatform

/**
 * Koin modules of all app modules for [server]. The session store is always there; without a server (no address
 * yet) nothing talks to a server.
 */
fun appModules(server: ServerConfig?): List<Module> = if (server == null) {
    listOf(sessionModule)
} else {
    listOf(sessionModule, networkModule(server.baseUrl, server.appVersion), maintenanceModule)
}

/**
 * Starts Koin once per process with [appModules] for [server]; called by the platform entry points before [App].
 * [platform] adds platform setup (e.g. `androidContext` on Android, needed by the session storage).
 * Later calls are ignored, so objects (e.g. the shared `HttpClient`) survive an Android configuration change.
 */
fun initKoin(server: ServerConfig?, platform: KoinAppDeclaration = {}) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        platform()
        modules(appModules(server))
    }
}

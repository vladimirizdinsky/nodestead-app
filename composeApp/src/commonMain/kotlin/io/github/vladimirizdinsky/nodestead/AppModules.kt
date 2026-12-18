package io.github.vladimirizdinsky.nodestead

import io.github.vladimirizdinsky.nodestead.core.network.networkModule
import io.github.vladimirizdinsky.nodestead.core.session.sessionModule
import io.github.vladimirizdinsky.nodestead.feature.maintenance.di.maintenanceModule
import io.github.vladimirizdinsky.nodestead.feature.onboarding.di.onboardingModule
import io.github.vladimirizdinsky.nodestead.feature.users.di.usersModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

/** Koin module of `composeApp`: the [AppViewModel] of the app shell (with use cases of `core:session` / onboarding). */
val appModule: Module = module {
    viewModel { AppViewModel(get(), get(), get()) }
}

/**
 * Koin modules of all app modules. The server address is not fixed: it comes from the session, which onboarding
 * creates from the invitation link. [appVersion] is sent to the server with every request.
 */
fun appModules(appVersion: String): List<Module> =
    listOf(sessionModule, networkModule(appVersion), maintenanceModule, onboardingModule, usersModule, appModule)

/**
 * Starts Koin once per process with [appModules]; called by the platform entry points before [App].
 * [platform] adds platform setup (e.g. `androidContext` on Android, needed by the session storage).
 * Later calls are ignored, so objects (e.g. the shared `HttpClient`) survive an Android configuration change.
 */
fun initKoin(appVersion: String, platform: KoinAppDeclaration = {}) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        platform()
        modules(appModules(appVersion))
    }
}

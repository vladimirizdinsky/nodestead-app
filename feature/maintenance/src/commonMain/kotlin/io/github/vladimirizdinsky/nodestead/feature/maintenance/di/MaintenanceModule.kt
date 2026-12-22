package io.github.vladimirizdinsky.nodestead.feature.maintenance.di

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.data.ServerStatusRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.maintenance.data.StatusApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.IsSessionServerLocalUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.IsSessionServerLocalUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module of `feature:maintenance`; provides its [StatusApi]; needs the [ApiClient] (`networkModule` of
 * `core:network`) and [ObserveSessionUseCase] (`sessionModule` of `core:session`).
 */
val maintenanceModule = module {
    factory { StatusApi(get()) }
    factory<ServerStatusRepository> { ServerStatusRepositoryImpl(get()) }
    factory<CheckServerStatusUseCase> { CheckServerStatusUseCaseImpl(get()) }
    factory<IsSessionServerLocalUseCase> { IsSessionServerLocalUseCaseImpl(get()) }
    viewModel { MaintenanceViewModel(get(), get()) }
}

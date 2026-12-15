package io.github.vladimirizdinsky.nodestead.feature.maintenance.di

import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.data.ServerStatusRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCase
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.CheckServerStatusUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusRepository
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin module of `feature:maintenance`; needs a [NodesteadApi] (`networkModule` of `core:network`). */
val maintenanceModule = module {
    factory<ServerStatusRepository> { ServerStatusRepositoryImpl(get()) }
    factory<CheckServerStatusUseCase> { CheckServerStatusUseCaseImpl(get()) }
    viewModel { MaintenanceViewModel(get()) }
}

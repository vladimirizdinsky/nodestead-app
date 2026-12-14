package io.github.vladimirizdinsky.nodestead.feature.maintenance.di

import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin module of `feature:maintenance`; needs a [NodesteadApi] (`networkModule` of `core:network`). */
val maintenanceModule = module {
    factory<ServerStatusApi> {
        val api = get<NodesteadApi>()
        ServerStatusApi { api.getStatus() }
    }
    viewModel { MaintenanceViewModel(get()) }
}

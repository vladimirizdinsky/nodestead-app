package io.github.vladimirizdinsky.nodestead.feature.users.di

import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.users.data.InviteRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InviteRepository
import io.github.vladimirizdinsky.nodestead.feature.users.ui.InviteViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin module of `feature:users`; needs a [NodesteadApi] (`core:network`). */
val usersModule = module {
    factory<InviteRepository> { InviteRepositoryImpl(get()) }
    factory<CreateInvitationUseCase> { CreateInvitationUseCaseImpl(get()) }
    viewModel { InviteViewModel(get()) }
}

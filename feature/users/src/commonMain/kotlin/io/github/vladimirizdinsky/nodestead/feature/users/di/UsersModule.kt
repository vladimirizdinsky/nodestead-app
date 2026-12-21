package io.github.vladimirizdinsky.nodestead.feature.users.di

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.feature.users.data.InviteRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.users.data.UsersApi
import io.github.vladimirizdinsky.nodestead.feature.users.data.UsersRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InviteRepository
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserUseCase
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersRepository
import io.github.vladimirizdinsky.nodestead.feature.users.ui.InviteViewModel
import io.github.vladimirizdinsky.nodestead.feature.users.ui.UsersViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module of `feature:users`; provides its [UsersApi]; needs the [ApiClient] (`core:network`) and
 * `sessionModule` (`core:session`).
 */
val usersModule = module {
    factory { UsersApi(get()) }
    factory<InviteRepository> { InviteRepositoryImpl(get()) }
    factory<CreateInvitationUseCase> { CreateInvitationUseCaseImpl(get()) }
    factory<UsersRepository> { UsersRepositoryImpl(get()) }
    factory<LoadUsersUseCase> { LoadUsersUseCaseImpl(get(), get()) }
    factory<RevokeUserUseCase> { RevokeUserUseCaseImpl(get()) }
    viewModel { InviteViewModel(get()) }
    viewModel { UsersViewModel(get(), get()) }
}

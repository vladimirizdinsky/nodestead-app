package io.github.vladimirizdinsky.nodestead.feature.onboarding.di

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.feature.onboarding.data.InvitationRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.data.OnboardingApi
import io.github.vladimirizdinsky.nodestead.feature.onboarding.data.PendingInvitationRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.IsLocalServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.IsLocalServerUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.OpenInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.OpenInvitationUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ParseInviteDeepLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ParseInviteDeepLinkUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.PendingInvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module of `feature:onboarding`; provides its [OnboardingApi]; needs the [ApiClient] (`core:network`) and the
 * session store. The pending invitations are shared, so a deep link opened by the app shell reaches the onboarding
 * ViewModel.
 */
val onboardingModule = module {
    factory { OnboardingApi(get()) }
    factory<InvitationRepository> { InvitationRepositoryImpl(get(), get()) }
    single<PendingInvitationRepository> { PendingInvitationRepositoryImpl() }
    factory<JoinServerUseCase> { JoinServerUseCaseImpl(get()) }
    factory<CheckInvitationLinkUseCase> { CheckInvitationLinkUseCaseImpl() }
    factory<IsLocalServerUseCase> { IsLocalServerUseCaseImpl() }
    factory<ParseInviteDeepLinkUseCase> { ParseInviteDeepLinkUseCaseImpl() }
    factory<OpenInvitationUseCase> { OpenInvitationUseCaseImpl(get()) }
    factory<ObserveOpenedInvitationsUseCase> { ObserveOpenedInvitationsUseCaseImpl(get()) }
    viewModel { OnboardingViewModel(get(), get(), get(), get(), get()) }
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.di

import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.onboarding.data.InvitationRepositoryImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin module of `feature:onboarding`; needs a [NodesteadApi] (`core:network`) and the session store. */
val onboardingModule = module {
    factory<InvitationRepository> { InvitationRepositoryImpl(get(), get()) }
    factory<JoinServerUseCase> { JoinServerUseCaseImpl(get()) }
    factory<CheckInvitationLinkUseCase> { CheckInvitationLinkUseCaseImpl() }
    viewModel { OnboardingViewModel(get(), get()) }
}

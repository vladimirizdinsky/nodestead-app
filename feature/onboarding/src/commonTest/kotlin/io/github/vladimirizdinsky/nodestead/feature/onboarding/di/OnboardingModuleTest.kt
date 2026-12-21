package io.github.vladimirizdinsky.nodestead.feature.onboarding.di

import io.github.vladimirizdinsky.nodestead.core.network.networkModule
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.sessionModule
import io.github.vladimirizdinsky.nodestead.feature.onboarding.data.OnboardingApi
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.OpenInvitationUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ParseInviteDeepLinkUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.PendingInvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingViewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame

class OnboardingModuleTest {
    @Test
    fun onboardingModuleResolves() {
        // The platform storage needs a device (Android Context / iOS Keychain), so the test replaces it.
        val testStorage = module { single<SecureStorage> { NoSecureStorage } }
        val app = koinApplication { modules(sessionModule, networkModule("0.1.0"), onboardingModule, testStorage) }
        try {
            with(app.koin) {
                assertNotNull(get<OnboardingApi>())
                assertNotNull(get<InvitationRepository>())
                assertSame(get<PendingInvitationRepository>(), get<PendingInvitationRepository>())
                assertNotNull(get<JoinServerUseCase>())
                assertNotNull(get<CheckInvitationLinkUseCase>())
                assertNotNull(get<ParseInviteDeepLinkUseCase>())
                assertNotNull(get<OpenInvitationUseCase>())
                assertNotNull(get<ObserveOpenedInvitationsUseCase>())
                assertNotNull(get<OnboardingViewModel>())
            }
        } finally {
            app.close()
        }
    }
}

/** Storage without a session. */
private object NoSecureStorage : SecureStorage {
    override fun read(): String? = null

    override fun write(value: String) = Unit

    override fun delete() = Unit
}

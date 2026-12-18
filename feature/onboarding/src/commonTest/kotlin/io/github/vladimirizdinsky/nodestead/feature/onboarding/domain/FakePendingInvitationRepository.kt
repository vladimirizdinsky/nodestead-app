package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Records offered links and delivers [links] to collectors. */
internal class FakePendingInvitationRepository(private val links: List<String> = emptyList()) :
    PendingInvitationRepository {
    val offered = mutableListOf<String>()

    override val invitations: Flow<String> get() = flowOf(*links.toTypedArray())

    override fun offer(link: String) {
        offered += link
    }
}

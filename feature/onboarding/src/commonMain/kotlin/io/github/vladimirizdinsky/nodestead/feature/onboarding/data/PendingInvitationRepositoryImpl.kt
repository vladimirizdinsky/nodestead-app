package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.PendingInvitationRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** In-memory [PendingInvitationRepository]; keeps only the latest link until onboarding takes it. */
class PendingInvitationRepositoryImpl : PendingInvitationRepository {
    private val _invitations = Channel<String>(Channel.CONFLATED)
    override val invitations: Flow<String> = _invitations.receiveAsFlow()

    override fun offer(link: String) {
        _invitations.trySend(link)
    }
}

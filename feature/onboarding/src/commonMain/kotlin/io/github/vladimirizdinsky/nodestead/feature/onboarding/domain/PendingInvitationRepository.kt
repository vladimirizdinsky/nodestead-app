package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlinx.coroutines.flow.Flow

/** Invitation links opened from outside the form (a deep link), waiting to be filled in by onboarding. */
interface PendingInvitationRepository {
    /** Each offered link, delivered once to one collector; links offered before anyone collects are kept. */
    val invitations: Flow<String>

    /** Hands [link] over to onboarding. */
    fun offer(link: String)
}

package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** Redeems invitations on the server. */
interface InvitationRepository {
    /**
     * Redeems [link] for [name] (`POST /api/invitations/{code}/redeem`) and saves the resulting session; never
     * returns [JoinResult.InvalidLink].
     */
    suspend fun redeem(link: InvitationLink, name: String): JoinResult
}

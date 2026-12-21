package io.github.vladimirizdinsky.nodestead.feature.users.domain

/** Creates invitations on the server. */
interface InviteRepository {
    /** Creates an invitation for a new user with [role], redeemable for [validity] (`POST /api/invitations`). */
    suspend fun create(role: InvitationRole, validity: InvitationValidity): CreateInvitationResult
}

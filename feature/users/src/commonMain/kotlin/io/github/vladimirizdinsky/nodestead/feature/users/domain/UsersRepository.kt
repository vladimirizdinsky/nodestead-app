package io.github.vladimirizdinsky.nodestead.feature.users.domain

/** Users and pending invitations on the server (admin only). */
interface UsersRepository {
    /** All users and pending invitations (`GET /api/users`); no entry is marked [ManagedUser.Member.isSelf]. */
    suspend fun list(): LoadUsersResult

    /** Revokes the user or invitation [id] (`DELETE /api/users/{id}`). */
    suspend fun revoke(id: String): RevokeUserResult
}

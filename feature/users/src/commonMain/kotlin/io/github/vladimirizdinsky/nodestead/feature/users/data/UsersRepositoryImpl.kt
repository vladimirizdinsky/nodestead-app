package io.github.vladimirizdinsky.nodestead.feature.users.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.core.network.UnexpectedStatusException
import io.github.vladimirizdinsky.nodestead.core.network.UserEntry
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.ManagedUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersError
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersRepository
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlin.time.Instant

/** [UsersRepository] over `GET /api/users` and `DELETE /api/users/{id}`. */
class UsersRepositoryImpl(private val api: NodesteadApi) : UsersRepository {
    override suspend fun list(): LoadUsersResult = when (val result = api.listUsers()) {
        is ApiResult.Success -> {
            val users = result.value.users.map { it.toDomain() }
            // an unknown role or a broken date is an answer this app does not understand
            if (users.any { it == null }) {
                LoadUsersResult.Failed(UsersError.Unexpected)
            } else {
                LoadUsersResult.Loaded(users.filterNotNull())
            }
        }
        else -> LoadUsersResult.Failed(result.toError())
    }

    override suspend fun revoke(id: String): RevokeUserResult {
        val result = api.revokeUser(id)
        return when {
            result is ApiResult.Success -> RevokeUserResult.Revoked
            // `404`: already gone (e.g. an invitation that expired meanwhile) – the goal is reached
            result is ApiResult.Failure && result.cause.isStatus(HttpStatusCode.NotFound) -> RevokeUserResult.Revoked
            else -> RevokeUserResult.Failed(result.toError())
        }
    }
}

/** Domain role of a `Role` in `openapi.yaml`, or `null` for an unknown one. */
internal fun roleOf(apiValue: String): InvitationRole? = InvitationRole.entries.firstOrNull { it.apiValue == apiValue }

/** A pending invitation when [UserEntry.expiresAt] is set, otherwise a member; `null` when it cannot be read. */
internal fun UserEntry.toDomain(): ManagedUser? {
    val role = roleOf(role)
    val expires = expiresAt?.let(Instant::parseOrNull)
    return when {
        role == null -> null
        expiresAt == null -> ManagedUser.Member(id = id, name = name, role = role)
        expires == null -> null
        else -> ManagedUser.PendingInvitation(id = id, role = role, expiresAt = expires)
    }
}

private fun Throwable.isStatus(status: HttpStatusCode) = this is UnexpectedStatusException && this.status == status

private fun ApiResult<*>.toError(): UsersError = when (this) {
    is ApiResult.Maintenance -> UsersError.ServerUnavailable
    is ApiResult.Failure -> when {
        cause.isStatus(HttpStatusCode.Forbidden) -> UsersError.Forbidden
        cause is IOException -> UsersError.ServerUnreachable
        else -> UsersError.Unexpected
    }
    // the session was cleared, so the app returns to onboarding
    ApiResult.Unauthorized, is ApiResult.Success -> UsersError.Unexpected
}

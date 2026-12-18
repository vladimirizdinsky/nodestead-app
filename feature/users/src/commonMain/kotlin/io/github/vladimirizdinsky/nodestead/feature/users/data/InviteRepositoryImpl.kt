package io.github.vladimirizdinsky.nodestead.feature.users.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.Invitation
import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.core.network.UnexpectedStatusException
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationValidity
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InviteRepository
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlin.time.Instant

/** [InviteRepository] over `POST /api/invitations`. */
class InviteRepositoryImpl(private val api: NodesteadApi) : InviteRepository {
    override suspend fun create(role: InvitationRole, validity: InvitationValidity): CreateInvitationResult =
        when (val result = api.createInvitation(role.apiValue, validity.apiValue)) {
            is ApiResult.Success -> result.value.toCreated()
            is ApiResult.Maintenance -> CreateInvitationResult.ServerUnavailable
            is ApiResult.Failure -> result.cause.toResult()
            // the session was cleared, so the app returns to onboarding
            ApiResult.Unauthorized -> CreateInvitationResult.UnexpectedError
        }
}

/** Value of `Role` in `openapi.yaml`. */
internal val InvitationRole.apiValue: String
    get() = when (this) {
        InvitationRole.Admin -> "admin"
        InvitationRole.User -> "user"
        InvitationRole.Visitor -> "visitor"
    }

/** Value of `InvitationRequest.validity` in `openapi.yaml`. */
internal val InvitationValidity.apiValue: String
    get() = when (this) {
        InvitationValidity.FifteenMinutes -> "15m"
        InvitationValidity.OneHour -> "1h"
        InvitationValidity.ThreeHours -> "3h"
        InvitationValidity.SixHours -> "6h"
        InvitationValidity.TwelveHours -> "12h"
    }

private fun Invitation.toCreated(): CreateInvitationResult {
    val expires = Instant.parseOrNull(expiresAt) ?: return CreateInvitationResult.UnexpectedError
    return CreateInvitationResult.Created(CreatedInvitation(link = link, expiresAt = expires))
}

private fun Throwable.toResult(): CreateInvitationResult = when {
    this is UnexpectedStatusException && status == HttpStatusCode.Forbidden -> CreateInvitationResult.Forbidden
    this is IOException -> CreateInvitationResult.ServerUnreachable
    else -> CreateInvitationResult.UnexpectedError
}

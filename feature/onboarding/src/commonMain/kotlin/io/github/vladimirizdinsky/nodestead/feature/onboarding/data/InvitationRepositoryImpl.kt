package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.core.network.Redemption
import io.github.vladimirizdinsky.nodestead.core.network.UnexpectedStatusException
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLink
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationRepository
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException

/** [InvitationRepository] over `POST /api/invitations/{code}/redeem`; a redeemed invitation becomes the session. */
class InvitationRepositoryImpl(
    private val api: NodesteadApi,
    private val sessionStore: SessionStore,
) : InvitationRepository {
    override suspend fun redeem(link: InvitationLink, name: String): JoinResult =
        when (val result = api.redeemInvitation(link.serverUrl, link.code, name)) {
            is ApiResult.Success -> save(result.value.toSession(link.serverUrl))
            is ApiResult.Maintenance -> JoinResult.ServerUnavailable
            is ApiResult.Failure -> result.cause.toJoinResult()
            ApiResult.Unauthorized -> JoinResult.UnexpectedError
        }

    /** Saves the new session; the platform storage may refuse it (e.g. the Keychain). */
    @Suppress("TooGenericExceptionCaught") // any storage failure means the app is not set up
    private fun save(session: Session): JoinResult = try {
        sessionStore.save(session)
        JoinResult.Joined
    } catch (_: Exception) {
        JoinResult.UnexpectedError
    }
}

private fun Redemption.toSession(serverUrl: String) = Session(
    serverUrl = serverUrl,
    token = token,
    user = SessionUser(id = user.id, name = user.name, role = user.role),
)

private fun Throwable.toJoinResult(): JoinResult = when (this) {
    is UnexpectedStatusException -> when (status) {
        HttpStatusCode.BadRequest -> JoinResult.InvalidName
        HttpStatusCode.NotFound -> JoinResult.InvitationNotFound
        HttpStatusCode.Gone -> JoinResult.InvitationExpired
        HttpStatusCode.TooManyRequests -> JoinResult.TooManyAttempts
        else -> JoinResult.UnexpectedError
    }
    is IOException -> JoinResult.ServerUnreachable
    else -> JoinResult.UnexpectedError
}

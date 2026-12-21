package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.UnexpectedStatusException
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart

/** Onboarding endpoints of the Nodestead server API. */
internal class OnboardingApi(private val client: ApiClient) {
    /**
     * `POST /api/invitations/{code}/redeem` (public) on [serverUrl] – redeems the invitation [code] for [name] and
     * returns the new device token. Error answers (`400`, `404`, `410`, `429`) are [ApiResult.Failure] with an
     * [UnexpectedStatusException]. The caller saves the session.
     */
    suspend fun redeemInvitation(serverUrl: String, code: String, name: String): ApiResult<Redemption> =
        client.publicCall(serverUrl, "/api/invitations/${code.encodeURLPathPart()}/redeem") {
            method = HttpMethod.Post
            contentType(ContentType.Application.Json)
            setBody(RedeemRequest(name))
        }

    /** `GET /api/me` – the user of the session's device token. */
    suspend fun getMe(): ApiResult<User> = client.authenticatedCall("/api/me")
}

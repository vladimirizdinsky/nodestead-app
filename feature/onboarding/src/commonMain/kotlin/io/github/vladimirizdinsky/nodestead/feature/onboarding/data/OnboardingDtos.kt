package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import kotlinx.serialization.Serializable

/** Body of `GET /api/me` (`User` in `openapi.yaml`); [role] is `admin`, `user` or `visitor`. */
@Serializable
internal data class User(
    val id: String,
    val name: String,
    val role: String,
)

/** Body of `POST /api/invitations/{code}/redeem` (`RedeemRequest` in `openapi.yaml`). */
@Serializable
internal data class RedeemRequest(val name: String)

/** Answer of `POST /api/invitations/{code}/redeem` (`Redemption` in `openapi.yaml`); [token] is returned only once. */
@Serializable
internal data class Redemption(
    val token: String,
    val user: User,
) {
    override fun toString(): String = "Redemption(token=***, user=$user)"
}

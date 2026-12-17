package io.github.vladimirizdinsky.nodestead.core.network

import kotlinx.serialization.Serializable

/** Body of `GET /api/status` (`Status` in `openapi.yaml`). */
@Serializable
data class Status(
    val apiVersion: String,
    val minAppVersion: String,
    val latestAppVersion: String,
    val maintenance: Maintenance,
)

/** Maintenance state (`Maintenance` in `openapi.yaml`). `until` is an ISO 8601 date-time. */
@Serializable
data class Maintenance(
    val active: Boolean,
    val message: String? = null,
    val until: String? = null,
)

/** Body of a `503` maintenance response (`MaintenanceStatus` in `openapi.yaml`). */
@Serializable
data class MaintenanceStatus(
    val maintenance: Maintenance,
)

/** Body of `GET /api/me` (`User` in `openapi.yaml`); [role] is `admin`, `user` or `visitor`. */
@Serializable
data class User(
    val id: String,
    val name: String,
    val role: String,
)

/** Body of `POST /api/invitations/{code}/redeem` (`RedeemRequest` in `openapi.yaml`). */
@Serializable
data class RedeemRequest(val name: String)

/** Answer of `POST /api/invitations/{code}/redeem` (`Redemption` in `openapi.yaml`); [token] is returned only once. */
@Serializable
data class Redemption(
    val token: String,
    val user: User,
) {
    override fun toString(): String = "Redemption(token=***, user=$user)"
}

package io.github.vladimirizdinsky.nodestead.core.network

import kotlinx.serialization.Serializable

/** Maintenance state (`Maintenance` in `openapi.yaml`). `until` is an ISO 8601 date-time. */
@Serializable
data class Maintenance(
    val active: Boolean,
    val message: String? = null,
    val until: String? = null,
)

/** Body of a `503` maintenance response (`MaintenanceStatus` in `openapi.yaml`). */
@Serializable
internal data class MaintenanceStatus(
    val maintenance: Maintenance,
)

package io.github.vladimirizdinsky.nodestead.feature.maintenance.data

import io.github.vladimirizdinsky.nodestead.core.network.Maintenance
import kotlinx.serialization.Serializable

/** Body of `GET /api/status` (`Status` in `openapi.yaml`); [maintenance] is the shared `Maintenance` model. */
@Serializable
internal data class Status(
    val apiVersion: String,
    val minAppVersion: String,
    val latestAppVersion: String,
    val maintenance: Maintenance,
)

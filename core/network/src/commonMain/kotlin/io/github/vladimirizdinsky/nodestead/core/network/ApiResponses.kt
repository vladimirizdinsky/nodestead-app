package io.github.vladimirizdinsky.nodestead.core.network

import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

/** JSON configuration shared by all API calls. Unknown fields are ignored. */
@PublishedApi
internal val apiJson = Json { ignoreUnknownKeys = true }

/** Thrown into [ApiResult.Failure] when the server answers with an unexpected status code. */
class UnexpectedStatusException(val status: HttpStatusCode) : Exception("Unexpected HTTP status $status")

/**
 * Runs a request to the server API and maps its response. Every call of [ApiClient] goes through this function, so all
 * calls report maintenance the same way:
 * - `2xx` → [ApiResult.Success] with the decoded body
 * - `503` → [ApiResult.Maintenance], with `null` when the body is not a valid `MaintenanceStatus`
 * - `401` → [ApiResult.Unauthorized]
 * - other status codes and exceptions → [ApiResult.Failure]
 */
@Suppress("TooGenericExceptionCaught") // any network or decoding error becomes a Failure
@PublishedApi
internal suspend inline fun <reified T> apiCall(request: () -> HttpResponse): ApiResult<T> =
    try {
        val response = request()
        when {
            response.status == HttpStatusCode.ServiceUnavailable -> ApiResult.Maintenance(response.maintenanceOrNull())
            response.status == HttpStatusCode.Unauthorized -> ApiResult.Unauthorized
            response.status.isSuccess() -> ApiResult.Success(response.body<T>())
            else -> ApiResult.Failure(UnexpectedStatusException(response.status))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiResult.Failure(e)
    }

@PublishedApi
internal suspend fun HttpResponse.maintenanceOrNull(): Maintenance? =
    try {
        val text = bodyAsText()
        if (text.isBlank()) null else apiJson.decodeFromString<MaintenanceStatus>(text).maintenance
    } catch (_: IllegalArgumentException) {
        null // not a MaintenanceStatus (SerializationException is an IllegalArgumentException)
    } catch (_: IOException) {
        null // the body could not be read
    }

package io.github.vladimirizdinsky.nodestead.core.network

/** Result of a call to the Nodestead server API. */
sealed interface ApiResult<out T> {
    /** The call succeeded. */
    data class Success<out T>(val value: T) : ApiResult<T>

    /**
     * The server answered `503`. [maintenance] is `null` when the response had no parseable
     * `MaintenanceStatus` body – the server is unavailable without further details.
     */
    data class Maintenance(val maintenance: io.github.vladimirizdinsky.nodestead.core.network.Maintenance?) :
        ApiResult<Nothing>

    /** Network error or any other unexpected response. */
    data class Failure(val cause: Throwable) : ApiResult<Nothing>
}

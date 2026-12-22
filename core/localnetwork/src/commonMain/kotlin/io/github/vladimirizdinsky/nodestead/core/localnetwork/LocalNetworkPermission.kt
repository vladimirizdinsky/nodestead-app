package io.github.vladimirizdinsky.nodestead.core.localnetwork

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/** Result of [LocalNetworkPermission.request]. */
enum class LocalNetworkAccess {
    Granted,

    /** Denied, the system may still show its dialog on the next request. */
    Denied,

    /** Denied and the system no longer shows its dialog; only the app's system settings can grant it. */
    PermanentlyDenied,
}

/**
 * Access to devices in the home network. Android 17+ (`targetSdk` 37) needs the runtime permission
 * `ACCESS_LOCAL_NETWORK`; older Android versions and iOS (which shows its own prompt) are always granted.
 */
@Stable
interface LocalNetworkPermission {
    /** The current state, read again on every access (e.g. on `ON_RESUME` after returning from the settings). */
    val isGranted: Boolean

    /**
     * Asks for the access if it is not granted yet; [onResult] is called once with the outcome. Call it from an event
     * handler or effect (not during composition) and one request at a time – a new request replaces a pending one.
     */
    fun request(onResult: (LocalNetworkAccess) -> Unit)

    /** Opens the app's page in the system settings. */
    fun openSettings()
}

/** The [LocalNetworkPermission] of the current platform, remembered for the composition. */
@Composable
expect fun rememberLocalNetworkPermission(): LocalNetworkPermission

package io.github.vladimirizdinsky.nodestead.core.localnetwork

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/** Result of [LocalNetworkPermission.request], delivered to the `onResult` of [rememberLocalNetworkPermission]. */
enum class LocalNetworkAccess {
    Granted,

    /** Denied, the system may still show its dialog on the next request. */
    Denied,

    /**
     * Denied and the system probably no longer shows its dialog; open the app's system settings to grant it.
     *
     * On Android this means `shouldShowRequestPermissionRationale` is `false` after a denial. It is also `false` when
     * the user only dismissed the first dialog (back / tap outside), so the system might still show the dialog on the
     * next request. Opening the settings works in both cases.
     */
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
     * Asks for the access if it is not granted yet; the `onResult` of [rememberLocalNetworkPermission] is called once
     * with the outcome. Call it from an event handler or effect (not during composition) and one request at a time.
     */
    fun request()

    /** Opens the app's page in the system settings. */
    fun openSettings()
}

/**
 * The [LocalNetworkPermission] of the current platform, remembered for the composition. [onResult] receives the
 * outcome of every [LocalNetworkPermission.request]; the latest [onResult] is used, so a result that arrives after the
 * activity was recreated (e.g. the screen was rotated while the system dialog was open) is still delivered.
 */
@Composable
expect fun rememberLocalNetworkPermission(onResult: (LocalNetworkAccess) -> Unit): LocalNetworkPermission

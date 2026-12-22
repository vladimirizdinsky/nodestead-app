package io.github.vladimirizdinsky.nodestead.core.localnetwork

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

/** iOS shows its own local network prompt on the first connection, so the access counts as granted. */
@Composable
actual fun rememberLocalNetworkPermission(): LocalNetworkPermission = remember { IosLocalNetworkPermission }

private object IosLocalNetworkPermission : LocalNetworkPermission {
    override val isGranted: Boolean = true

    override fun request(onResult: (LocalNetworkAccess) -> Unit) = onResult(LocalNetworkAccess.Granted)

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }
}

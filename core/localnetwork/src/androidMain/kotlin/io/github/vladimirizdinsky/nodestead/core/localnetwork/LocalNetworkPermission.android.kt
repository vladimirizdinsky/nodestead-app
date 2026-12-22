package io.github.vladimirizdinsky.nodestead.core.localnetwork

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

private const val ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"

/** Android 17, the first version with the local network permission. */
private const val LOCAL_NETWORK_PERMISSION_SDK = 37

@Composable
actual fun rememberLocalNetworkPermission(onResult: (LocalNetworkAccess) -> Unit): LocalNetworkPermission {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    // registered again after the activity is recreated, so a pending result reaches the current onResult
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        currentOnResult(if (allowed) LocalNetworkAccess.Granted else context.deniedAccess())
    }
    return remember(context, launcher) {
        AndroidLocalNetworkPermission(context, launcher) { access -> currentOnResult(access) }
    }
}

private class AndroidLocalNetworkPermission(
    private val context: Context,
    private val launcher: ActivityResultLauncher<String>,
    private val onResult: (LocalNetworkAccess) -> Unit,
) : LocalNetworkPermission {
    override val isGranted: Boolean
        get() = Build.VERSION.SDK_INT < LOCAL_NETWORK_PERMISSION_SDK ||
            ContextCompat.checkSelfPermission(context, ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED

    override fun request() {
        if (isGranted) onResult(LocalNetworkAccess.Granted) else launcher.launch(ACCESS_LOCAL_NETWORK)
    }

    override fun openSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        )
        if (context.findActivity() == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

/**
 * After a denial the system shows the rationale flag only while it would still show its dialog. The flag is also
 * `false` when the user only dismissed the first dialog, see [LocalNetworkAccess.PermanentlyDenied].
 */
private fun Context.deniedAccess(): LocalNetworkAccess {
    val activity = findActivity()
    val canAskAgain = activity != null &&
        ActivityCompat.shouldShowRequestPermissionRationale(activity, ACCESS_LOCAL_NETWORK)
    return if (canAskAgain) LocalNetworkAccess.Denied else LocalNetworkAccess.PermanentlyDenied
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

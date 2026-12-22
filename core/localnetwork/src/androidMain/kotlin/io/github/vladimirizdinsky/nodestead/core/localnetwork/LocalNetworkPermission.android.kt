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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

private const val ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"

/** Android 17, the first version with the local network permission. */
private const val LOCAL_NETWORK_PERMISSION_SDK = 37

@Composable
actual fun rememberLocalNetworkPermission(): LocalNetworkPermission {
    val context = LocalContext.current
    val permission = remember(context) { AndroidLocalNetworkPermission(context) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        permission.onRequestResult(allowed)
    }
    SideEffect { permission.launcher = launcher }
    return permission
}

private class AndroidLocalNetworkPermission(private val context: Context) : LocalNetworkPermission {
    var launcher: ActivityResultLauncher<String>? = null
    private var pendingResult: ((LocalNetworkAccess) -> Unit)? = null

    override val isGranted: Boolean
        get() = Build.VERSION.SDK_INT < LOCAL_NETWORK_PERMISSION_SDK ||
            ContextCompat.checkSelfPermission(context, ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED

    override fun request(onResult: (LocalNetworkAccess) -> Unit) {
        val launcher = launcher
        when {
            isGranted -> onResult(LocalNetworkAccess.Granted)
            // not composed yet (the launcher is set after the first composition)
            launcher == null -> onResult(LocalNetworkAccess.Denied)
            else -> {
                pendingResult = onResult
                launcher.launch(ACCESS_LOCAL_NETWORK)
            }
        }
    }

    fun onRequestResult(allowed: Boolean) {
        val onResult = pendingResult ?: return
        pendingResult = null
        onResult(if (allowed) LocalNetworkAccess.Granted else deniedAccess())
    }

    override fun openSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        )
        if (context.findActivity() == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** After a denial the system shows the rationale flag only while it would still show its dialog. */
    private fun deniedAccess(): LocalNetworkAccess {
        val activity = context.findActivity()
        val canAskAgain = activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, ACCESS_LOCAL_NETWORK)
        return if (canAskAgain) LocalNetworkAccess.Denied else LocalNetworkAccess.PermanentlyDenied
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

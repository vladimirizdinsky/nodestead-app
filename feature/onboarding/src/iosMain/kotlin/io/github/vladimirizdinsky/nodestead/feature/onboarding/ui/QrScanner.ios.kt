package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDevicePositionBack
import platform.AVFoundation.AVCaptureDeviceTypeBuiltInWideAngleCamera
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureMetadataOutput
import platform.AVFoundation.AVCaptureMetadataOutputObjectsDelegateProtocol
import platform.AVFoundation.AVCaptureOutput
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVMetadataMachineReadableCodeObject
import platform.AVFoundation.AVMetadataObjectTypeQRCode
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.defaultDeviceWithDeviceType
import platform.AVFoundation.requestAccessForMediaType
import platform.CoreGraphics.CGRectZero
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create
import kotlin.coroutines.resume

/** AVFoundation camera preview with a QR metadata output. The host app needs `NSCameraUsageDescription`. */
@Composable
internal actual fun QrScanner(onScanned: (String) -> Unit, onPermissionDenied: () -> Unit, modifier: Modifier) {
    var granted by remember {
        val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
        mutableStateOf(status == AVAuthorizationStatusAuthorized)
    }
    val currentOnPermissionDenied by rememberUpdatedState(onPermissionDenied)
    LaunchedEffect(Unit) {
        if (!granted) {
            // answers at once (false) when the user already denied the camera
            granted = suspendCancellableCoroutine { continuation ->
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { allowed -> continuation.resume(allowed) }
            }
            if (!granted) currentOnPermissionDenied()
        }
    }
    if (granted) CameraPreview(onScanned, modifier)
}

@OptIn(ExperimentalForeignApi::class)
@Composable
private fun CameraPreview(onScanned: (String) -> Unit, modifier: Modifier) {
    val currentOnScanned by rememberUpdatedState(onScanned)
    val delegate = remember { QrCodeDelegate { currentOnScanned(it) } }
    val session = remember { AVCaptureSession() }
    DisposableEffect(session) {
        val output = session.addQrCodeOutput(delegate)
        // startRunning blocks until the camera runs, so it runs off the main thread; one serial queue keeps the order
        val queue = dispatch_queue_create("nodestead.qr-scanner", null)
        dispatch_async(queue) { session.startRunning() }
        onDispose {
            output?.setMetadataObjectsDelegate(null, null)
            dispatch_async(queue) { session.stopRunning() }
        }
    }
    UIKitView(factory = { CameraPreviewView(session) }, modifier = modifier)
}

/**
 * Connects the back camera to [this] session and reports QR codes to [delegate] on the main queue; returns the output,
 * or `null` when there is no usable camera.
 */
@OptIn(ExperimentalForeignApi::class)
private fun AVCaptureSession.addQrCodeOutput(delegate: QrCodeDelegate): AVCaptureMetadataOutput? {
    val device = AVCaptureDevice.defaultDeviceWithDeviceType(
        AVCaptureDeviceTypeBuiltInWideAngleCamera,
        AVMediaTypeVideo,
        AVCaptureDevicePositionBack,
    )
    val input = device?.let { AVCaptureDeviceInput.deviceInputWithDevice(it, null) }
    val output = AVCaptureMetadataOutput()
    if (input == null || !canAddInput(input) || !canAddOutput(output)) return null
    addInput(input)
    addOutput(output)
    output.setMetadataObjectsDelegate(delegate, dispatch_get_main_queue())
    output.metadataObjectTypes = listOfNotNull(AVMetadataObjectTypeQRCode)
    return output
}

private class QrCodeDelegate(private val onScanned: (String) -> Unit) :
    NSObject(),
    AVCaptureMetadataOutputObjectsDelegateProtocol {
    override fun captureOutput(
        output: AVCaptureOutput,
        didOutputMetadataObjects: List<*>,
        fromConnection: AVCaptureConnection,
    ) {
        didOutputMetadataObjects
            .filterIsInstance<AVMetadataMachineReadableCodeObject>()
            .firstNotNullOfOrNull { it.stringValue }
            ?.let(onScanned)
    }
}

/** UIView whose preview layer follows its bounds. */
@OptIn(ExperimentalForeignApi::class)
private class CameraPreviewView(session: AVCaptureSession) : UIView(frame = CGRectZero.readValue()) {
    private val previewLayer = AVCaptureVideoPreviewLayer(session = session).apply {
        videoGravity = AVLayerVideoGravityResizeAspectFill
    }

    init {
        layer.addSublayer(previewLayer)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        previewLayer.setFrame(bounds)
    }
}

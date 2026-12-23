package com.lovelycatv.aster.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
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
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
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
import platform.AVFoundation.requestAccessForMediaType
import platform.CoreGraphics.CGRectZero
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create
import kotlin.coroutines.resume

internal actual fun isQrScannerSupported(): Boolean = true

@Composable
internal actual fun QrScannerPreview(
    onCodeScanned: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier,
) {
    val onScannedState = rememberUpdatedState(onCodeScanned)
    var authorized by remember { mutableStateOf(cameraAuthorized()) }

    // 1. 未授权时发起相机权限请求，已拒绝则直接回调
    LaunchedEffect(Unit) {
        if (authorized) return@LaunchedEffect
        if (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo) ==
            AVAuthorizationStatusNotDetermined
        ) {
            authorized = requestCameraAccess()
        }
        if (!authorized) onPermissionDenied()
    }

    if (!authorized) {
        Box(modifier)
        return
    }

    // 2. 授权后嵌入相机预览视图，离开界面时停止采集会话
    UIKitView(
        factory = { QrScannerView { raw -> onScannedState.value(raw) } },
        modifier = modifier,
        onRelease = { view -> view.stop() },
    )
}

private fun cameraAuthorized(): Boolean =
    AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo) ==
        AVAuthorizationStatusAuthorized

private suspend fun requestCameraAccess(): Boolean = suspendCancellableCoroutine { continuation ->
    AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
        if (continuation.isActive) continuation.resume(granted)
    }
}

@OptIn(ExperimentalForeignApi::class)
private class QrScannerView(
    onScanned: (String) -> Unit,
) : UIView(frame = CGRectZero.readValue()) {
    private val session = AVCaptureSession()
    private val previewLayer = AVCaptureVideoPreviewLayer(session = session)
    private val delegate = QrCodeMetadataDelegate(onScanned)
    private var started = false

    init {
        previewLayer.videoGravity = AVLayerVideoGravityResizeAspectFill
        layer.addSublayer(previewLayer)
        configureSession()
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        previewLayer.frame = bounds
    }

    override fun didMoveToWindow() {
        super.didMoveToWindow()
        if (window == null) stop() else start()
    }

    fun start() {
        if (started) return
        started = true
        dispatch_async(captureQueue) { session.startRunning() }
    }

    fun stop() {
        if (!started) return
        started = false
        dispatch_async(captureQueue) { session.stopRunning() }
    }

    private fun configureSession() {
        val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return
        val input = AVCaptureDeviceInput.deviceInputWithDevice(device, null) ?: return
        session.beginConfiguration()
        if (session.canAddInput(input)) session.addInput(input)
        val output = AVCaptureMetadataOutput()
        if (session.canAddOutput(output)) {
            session.addOutput(output)
            output.setMetadataObjectsDelegate(delegate, dispatch_get_main_queue())
            if (output.availableMetadataObjectTypes.contains(AVMetadataObjectTypeQRCode)) {
                output.metadataObjectTypes = listOf(AVMetadataObjectTypeQRCode)
            }
        }
        session.commitConfiguration()
    }
}

private val captureQueue = dispatch_queue_create("com.lovelycatv.aster.qrscanner", null)

@OptIn(ExperimentalForeignApi::class)
private class QrCodeMetadataDelegate(
    private val onScanned: (String) -> Unit,
) : NSObject(), AVCaptureMetadataOutputObjectsDelegateProtocol {
    private var delivered = false

    override fun captureOutput(
        output: AVCaptureOutput,
        didOutputMetadataObjects: List<*>,
        fromConnection: AVCaptureConnection,
    ) {
        if (delivered) return
        val raw = didOutputMetadataObjects
            .filterIsInstance<AVMetadataMachineReadableCodeObject>()
            .firstNotNullOfOrNull { metadata -> metadata.stringValue }
            ?: return
        delivered = true
        onScanned(raw)
    }
}

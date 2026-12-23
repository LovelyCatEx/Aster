package com.lovelycatv.aster.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// 当前平台是否支持摄像头扫码，桌面端不支持
internal expect fun isQrScannerSupported(): Boolean

// 摄像头二维码扫描预览：识别到首个二维码后回调原始内容，权限被拒绝时回调 onPermissionDenied
@Composable
internal expect fun QrScannerPreview(
    onCodeScanned: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier,
)

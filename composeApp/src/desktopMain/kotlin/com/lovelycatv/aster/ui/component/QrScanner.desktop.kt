package com.lovelycatv.aster.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

internal actual fun isQrScannerSupported(): Boolean = false

@Composable
internal actual fun QrScannerPreview(
    onCodeScanned: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier,
) {
    Box(modifier)
}

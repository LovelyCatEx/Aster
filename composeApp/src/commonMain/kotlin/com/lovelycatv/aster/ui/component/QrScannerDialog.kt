package com.lovelycatv.aster.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_scanner_permission_denied
import com.lovelycatv.aster.resources.vault_scanner_title
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import org.jetbrains.compose.resources.stringResource

// 全屏扫码弹窗：顶栏提供关闭，内容区为摄像头预览与权限提示
@Composable
internal fun QrScannerDialog(
    onDismiss: () -> Unit,
    onScanned: (String) -> Unit,
) {
    var permissionDenied by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AsterTopAppBar(
                    title = stringResource(Res.string.vault_scanner_title),
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            CloseIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                QrScannerPreview(
                    onCodeScanned = onScanned,
                    onPermissionDenied = { permissionDenied = true },
                    modifier = Modifier.fillMaxSize(),
                )
                if (permissionDenied) {
                    Text(
                        text = stringResource(Res.string.vault_scanner_permission_denied),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

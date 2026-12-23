package com.lovelycatv.aster.ui.page.unlock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.crypto.SystemUnlockMethod
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_password_label
import com.lovelycatv.aster.resources.vault_password_recovery_hint
import com.lovelycatv.aster.resources.vault_password_wrong
import com.lovelycatv.aster.resources.vault_unlock_action
import com.lovelycatv.aster.resources.vault_unlock_biometric_action
import com.lovelycatv.aster.resources.vault_unlock_face_action
import com.lovelycatv.aster.resources.vault_unlock_fingerprint_action
import com.lovelycatv.aster.resources.vault_unlock_system_action
import com.lovelycatv.aster.resources.vault_unlock_title
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.theme.AsterTheme
import com.lovelycatv.aster.util.Debouncer
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

// 保险库解锁页，用于启动时解锁当前库与切换到未解锁的库；解锁成功后由上层切换到首页
@Composable
fun VaultUnlockScreen(
    vaultName: String,
    systemUnlockMethod: SystemUnlockMethod?,
    onUnlock: suspend (String) -> Boolean,
    onSystemUnlock: suspend () -> Boolean,
    onCancel: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    var autoPrompted by remember { mutableStateOf(false) }
    val debouncer = remember { Debouncer() }
    val colors = MaterialTheme.colorScheme
    val systemUnlockLabel = when (systemUnlockMethod) {
        SystemUnlockMethod.BIOMETRIC_FACE -> Res.string.vault_unlock_face_action
        SystemUnlockMethod.BIOMETRIC_FINGERPRINT -> Res.string.vault_unlock_fingerprint_action
        SystemUnlockMethod.BIOMETRIC -> Res.string.vault_unlock_biometric_action
        SystemUnlockMethod.DEVICE_KEY -> Res.string.vault_unlock_system_action
        null -> null
    }
    // 生物识别解锁在解锁页出现时自动发起一次，取消或失败后由按钮重新发起
    LaunchedEffect(systemUnlockMethod) {
        val biometric = systemUnlockMethod == SystemUnlockMethod.BIOMETRIC_FACE ||
            systemUnlockMethod == SystemUnlockMethod.BIOMETRIC_FINGERPRINT ||
            systemUnlockMethod == SystemUnlockMethod.BIOMETRIC
        if (biometric && !autoPrompted && debouncer.tryAcquire()) {
            autoPrompted = true
            onSystemUnlock()
        }
    }
    Scaffold(
        modifier = modifier,
        topBar = {
            if (onCancel != null) {
                // 切换到未解锁的库时，顶栏提供关闭按钮返回原页面
                AsterTopAppBar(
                    title = "",
                    navigationIcon = {
                        IconButton(onClick = onCancel) {
                            CloseIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = vaultName,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.vault_unlock_title),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { input ->
                    password = input
                    failed = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(Res.string.vault_password_label)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = failed,
                supportingText = if (failed) {
                    { Text(text = stringResource(Res.string.vault_password_wrong)) }
                } else {
                    null
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (debouncer.tryAcquire()) {
                        scope.launch {
                            failed = !onUnlock(password)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(Res.string.vault_unlock_action))
            }
            if (systemUnlockLabel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        if (debouncer.tryAcquire()) {
                            scope.launch { onSystemUnlock() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(systemUnlockLabel))
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(Res.string.vault_password_recovery_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview
@Composable
private fun VaultUnlockScreenPreview() {
    AsterTheme {
        VaultUnlockScreen(
            vaultName = "My vault",
            systemUnlockMethod = SystemUnlockMethod.BIOMETRIC_FACE,
            onUnlock = { false },
            onSystemUnlock = { false },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

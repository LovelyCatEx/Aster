package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_password_label
import com.lovelycatv.aster.resources.vault_password_recovery_hint
import com.lovelycatv.aster.resources.vault_password_wrong
import com.lovelycatv.aster.resources.vault_unlock_action
import com.lovelycatv.aster.resources.vault_unlock_system_action
import com.lovelycatv.aster.resources.vault_unlock_title
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

// 当前库未解锁时的解锁页，不提供关闭与返回，解锁成功后由上层切换到首页
@Composable
internal fun VaultUnlockScreen(
    vaultName: String,
    systemUnlockAvailable: Boolean,
    onUnlock: suspend (String) -> Boolean,
    onSystemUnlock: suspend () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Scaffold(modifier = modifier) { innerPadding ->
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
                    scope.launch {
                        failed = !onUnlock(password)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(Res.string.vault_unlock_action))
            }
            if (systemUnlockAvailable) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        scope.launch {
                            failed = !onSystemUnlock()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(Res.string.vault_unlock_system_action))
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
            systemUnlockAvailable = true,
            onUnlock = { false },
            onSystemUnlock = { false },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

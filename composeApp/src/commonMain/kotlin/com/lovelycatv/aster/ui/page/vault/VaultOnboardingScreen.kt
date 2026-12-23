package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_creating_progress
import com.lovelycatv.aster.resources.vault_manage_name_label
import com.lovelycatv.aster.resources.vault_onboarding_action_create
import com.lovelycatv.aster.resources.vault_onboarding_default_name
import com.lovelycatv.aster.resources.vault_onboarding_description
import com.lovelycatv.aster.resources.vault_onboarding_title
import com.lovelycatv.aster.resources.vault_password_confirm_label
import com.lovelycatv.aster.resources.vault_password_empty
import com.lovelycatv.aster.resources.vault_password_label
import com.lovelycatv.aster.resources.vault_password_mismatch
import com.lovelycatv.aster.resources.vault_password_recovery_hint
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.theme.AsterTheme
import com.lovelycatv.aster.util.Debouncer
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

// 无保险库时的引导页，不提供关闭与返回，创建成功后由上层切换到首页
@Composable
internal fun VaultOnboardingScreen(
    onCreateVault: suspend (String, String) -> VaultCreationResult,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val defaultName = stringResource(Res.string.vault_onboarding_default_name)
    var name by remember(defaultName) { mutableStateOf(defaultName) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<VaultCreationResult?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val debouncer = remember { Debouncer() }
    val colors = MaterialTheme.colorScheme
    val passwordEmptyMessage = stringResource(Res.string.vault_password_empty)
    val passwordMismatchMessage = stringResource(Res.string.vault_password_mismatch)
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    NavVaultIcon(iconSize = 28.dp, tint = colors.onPrimaryContainer)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(Res.string.vault_onboarding_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.vault_onboarding_description),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { input ->
                    name = input
                    nameError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(Res.string.vault_manage_name_label)) },
                singleLine = true,
                isError = nameError != null,
                supportingText = VaultNameErrorText(nameError)?.let { message ->
                    { Text(text = message) }
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { input ->
                    password = input
                    passwordError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(Res.string.vault_password_label)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordError != null,
                supportingText = passwordError?.let { message ->
                    { Text(text = message) }
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { input ->
                    confirmPassword = input
                    passwordError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(Res.string.vault_password_confirm_label)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordError != null,
                supportingText = passwordError?.let { message ->
                    { Text(text = message) }
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.vault_password_recovery_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (busy) return@Button
                    scope.launch {
                        nameError = null
                        passwordError = null
                        // 1. 本地校验主密码非空且两次输入一致，避免无效的密钥派生
                        if (password.isBlank()) {
                            passwordError = passwordEmptyMessage
                            return@launch
                        }
                        if (password != confirmPassword) {
                            passwordError = passwordMismatchMessage
                            return@launch
                        }

                        // 2. 忽略 1 秒内的重复提交，避免同一次输入重复创建
                        if (!debouncer.tryAcquire()) return@launch

                        // 3. 提交给服务，校验结果回显到对应输入框，期间展示不可关闭的进度对话框
                        busy = true
                        try {
                            when (val result = onCreateVault(name, password)) {
                                is VaultCreationResult.Created -> Unit
                                VaultCreationResult.BlankName, VaultCreationResult.DuplicateName -> {
                                    nameError = result
                                }

                                VaultCreationResult.EmptyPassword -> passwordError = passwordEmptyMessage
                                else -> Unit
                            }
                        } finally {
                            busy = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(Res.string.vault_onboarding_action_create))
            }
        }
    }
    if (busy) {
        VaultProgressDialog(message = stringResource(Res.string.vault_creating_progress))
    }
}

@Preview
@Composable
private fun VaultOnboardingScreenPreview() {
    AsterTheme {
        VaultOnboardingScreen(
            onCreateVault = { _, _ -> VaultCreationResult.BlankName },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

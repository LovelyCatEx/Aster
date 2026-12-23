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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_manage_name_label
import com.lovelycatv.aster.resources.vault_onboarding_action_create
import com.lovelycatv.aster.resources.vault_onboarding_description
import com.lovelycatv.aster.resources.vault_onboarding_title
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

// 无保险库时的引导页，不提供关闭与返回，创建成功后由上层切换到首页
@Composable
internal fun VaultOnboardingScreen(
    onCreateVault: suspend (String) -> VaultCreationResult,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<VaultCreationResult?>(null) }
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
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(Res.string.vault_manage_name_label)) },
                singleLine = true,
                isError = error != null,
                supportingText = VaultNameErrorText(error)?.let { message ->
                    { Text(text = message) }
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    scope.launch {
                        when (val result = onCreateVault(name)) {
                            is VaultCreationResult.Created -> Unit
                            VaultCreationResult.BlankName, VaultCreationResult.DuplicateName -> error = result
                            else -> error = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(Res.string.vault_onboarding_action_create))
            }
        }
    }
}

@Preview
@Composable
private fun VaultOnboardingScreenPreview() {
    AsterTheme {
        VaultOnboardingScreen(
            onCreateVault = { VaultCreationResult.BlankName },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

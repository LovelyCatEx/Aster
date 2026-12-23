package com.lovelycatv.aster.ui.page.vaultmanage

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_manage_action_change_password
import com.lovelycatv.aster.resources.vault_manage_action_create
import com.lovelycatv.aster.resources.vault_manage_action_rename
import com.lovelycatv.aster.resources.vault_manage_create_title
import com.lovelycatv.aster.resources.vault_manage_current
import com.lovelycatv.aster.resources.vault_manage_delete_message
import com.lovelycatv.aster.resources.vault_manage_delete_title
import com.lovelycatv.aster.resources.vault_manage_item_count
import com.lovelycatv.aster.resources.vault_manage_name_label
import com.lovelycatv.aster.resources.vault_manage_rename_title
import com.lovelycatv.aster.resources.vault_manage_title
import com.lovelycatv.aster.resources.vault_password_confirm_label
import com.lovelycatv.aster.resources.vault_password_empty
import com.lovelycatv.aster.resources.vault_password_label
import com.lovelycatv.aster.resources.vault_password_mismatch
import com.lovelycatv.aster.resources.vault_password_new_confirm_label
import com.lovelycatv.aster.resources.vault_password_new_label
import com.lovelycatv.aster.resources.vault_password_old_label
import com.lovelycatv.aster.resources.vault_password_wrong
import com.lovelycatv.aster.ui.component.AsterDialogOption
import com.lovelycatv.aster.ui.component.AsterOptionDialog
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.page.main.VaultSummaryUi
import com.lovelycatv.aster.ui.page.unlock.VaultPasswordDialog
import com.lovelycatv.aster.ui.theme.AsterTheme
import com.lovelycatv.aster.util.Debouncer
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VaultManageScreen(
    vaults: List<VaultSummaryUi>,
    currentVaultId: String,
    onBack: () -> Unit,
    onSelectVault: (String) -> Unit,
    onCreateVault: suspend (String, String) -> VaultCreationResult,
    onRenameVault: suspend (String, String) -> VaultCreationResult,
    onChangeMasterPassword: suspend (String, String, String) -> VaultCreationResult,
    onDeleteVault: suspend (String, String) -> VaultCreationResult,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
    var renameTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
    var renameError by remember { mutableStateOf<VaultCreationResult?>(null) }
    var deleteTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var changePasswordTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
    val passwordEmptyMessage = stringResource(Res.string.vault_password_empty)
    val passwordWrongMessage = stringResource(Res.string.vault_password_wrong)
    Scaffold(
        modifier = modifier,
        topBar = {
            AsterTopAppBar(
                title = stringResource(Res.string.vault_manage_title),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        CloseIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        AddIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column {
                    vaults.forEachIndexed { index, vault ->
                        VaultManageRow(
                            vault = vault,
                            isCurrent = vault.id == currentVaultId,
                            onClick = { onSelectVault(vault.id) },
                            onLongClick = { actionTarget = vault },
                        )
                        if (index != vaults.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
    actionTarget?.let { vault ->
        AsterOptionDialog(
            title = vault.name,
            options = buildList {
                add(
                    AsterDialogOption(
                        key = "rename",
                        label = stringResource(Res.string.vault_manage_action_rename),
                    ),
                )
                add(
                    AsterDialogOption(
                        key = "change_password",
                        label = stringResource(Res.string.vault_manage_action_change_password),
                    ),
                )
                add(
                    AsterDialogOption(
                        key = "delete",
                        label = stringResource(Res.string.vault_action_delete),
                    ),
                )
            },
            onOptionClick = { key ->
                actionTarget = null
                when (key) {
                    "rename" -> renameTarget = vault
                    "change_password" -> changePasswordTarget = vault
                    "delete" -> deleteTarget = vault
                }
            },
            onDismiss = { actionTarget = null },
            dismissLabel = stringResource(Res.string.vault_action_cancel),
        )
    }
    if (showCreateDialog) {
        VaultCreateDialog(
            title = stringResource(Res.string.vault_manage_create_title),
            confirmLabel = stringResource(Res.string.vault_manage_action_create),
            onCreateVault = onCreateVault,
            onDismiss = { showCreateDialog = false },
        )
    }
    renameTarget?.let { vault ->
        VaultNameDialog(
            title = stringResource(Res.string.vault_manage_rename_title),
            confirmLabel = stringResource(Res.string.vault_manage_action_rename),
            initialName = vault.name,
            error = VaultNameErrorText(renameError),
            onDismiss = {
                renameTarget = null
                renameError = null
            },
            onConfirm = { name ->
                scope.launch {
                    when (val result = onRenameVault(vault.id, name)) {
                        is VaultCreationResult.Renamed -> {
                            renameTarget = null
                            renameError = null
                        }

                        VaultCreationResult.BlankName, VaultCreationResult.DuplicateName -> {
                            renameError = result
                        }

                        else -> renameError = null
                    }
                }
            },
        )
    }
    changePasswordTarget?.let { vault ->
        VaultChangePasswordDialog(
            title = vault.name,
            confirmLabel = stringResource(Res.string.vault_manage_action_change_password),
            onChangeMasterPassword = { oldPassword, newPassword ->
                onChangeMasterPassword(vault.id, oldPassword, newPassword)
            },
            onDismiss = { changePasswordTarget = null },
        )
    }
    deleteTarget?.let { vault ->
        VaultPasswordDialog(
            title = stringResource(Res.string.vault_manage_delete_title),
            message = stringResource(Res.string.vault_manage_delete_message, vault.name, vault.itemCount),
            confirmLabel = stringResource(Res.string.vault_action_delete),
            error = deleteError,
            onDismiss = {
                deleteTarget = null
                deleteError = null
            },
            onConfirm = { password ->
                scope.launch {
                    when (onDeleteVault(vault.id, password)) {
                        is VaultCreationResult.Deleted -> {
                            deleteTarget = null
                            deleteError = null
                        }

                        VaultCreationResult.EmptyPassword -> deleteError = passwordEmptyMessage
                        VaultCreationResult.WrongPassword -> deleteError = passwordWrongMessage
                        else -> deleteError = null
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VaultManageRow(
    vault: VaultSummaryUi,
    isCurrent: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = { Text(text = vault.name) },
        supportingContent = {
            Text(text = stringResource(Res.string.vault_manage_item_count, vault.itemCount))
        },
        trailingContent = if (isCurrent) {
            {
                Text(
                    text = stringResource(Res.string.vault_manage_current),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun VaultCreateDialog(
    title: String,
    confirmLabel: String,
    onCreateVault: suspend (String, String) -> VaultCreationResult,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<VaultCreationResult?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    val debouncer = remember { Debouncer() }
    val passwordEmptyMessage = stringResource(Res.string.vault_password_empty)
    val passwordMismatchMessage = stringResource(Res.string.vault_password_mismatch)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { input ->
                        name = input
                        nameError = null
                    },
                    label = { Text(text = stringResource(Res.string.vault_manage_name_label)) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = VaultNameErrorText(nameError)?.let { message ->
                        { Text(text = message) }
                    },
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { input ->
                        password = input
                        passwordError = null
                    },
                    label = { Text(text = stringResource(Res.string.vault_password_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = passwordError != null,
                    supportingText = passwordError?.let { message ->
                        { Text(text = message) }
                    },
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { input ->
                        confirmPassword = input
                        passwordError = null
                    },
                    label = { Text(text = stringResource(Res.string.vault_password_confirm_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = passwordError != null,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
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

                        // 3. 提交给服务，校验结果回显到对应输入框，成功则关闭对话框
                        when (val result = onCreateVault(name, password)) {
                            is VaultCreationResult.Created -> onDismiss()
                            VaultCreationResult.BlankName, VaultCreationResult.DuplicateName -> {
                                nameError = result
                            }

                            VaultCreationResult.EmptyPassword -> passwordError = passwordEmptyMessage
                            else -> Unit
                        }
                    }
                },
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.vault_action_cancel))
            }
        },
    )
}

@Composable
private fun VaultNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text = stringResource(Res.string.vault_manage_name_label)) },
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { message ->
                    { Text(text = message) }
                },
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.vault_action_cancel))
            }
        },
    )
}

@Composable
private fun VaultChangePasswordDialog(
    title: String,
    confirmLabel: String,
    onChangeMasterPassword: suspend (String, String) -> VaultCreationResult,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var oldError by remember { mutableStateOf<String?>(null) }
    var newError by remember { mutableStateOf<String?>(null) }
    val passwordEmptyMessage = stringResource(Res.string.vault_password_empty)
    val passwordMismatchMessage = stringResource(Res.string.vault_password_mismatch)
    val passwordWrongMessage = stringResource(Res.string.vault_password_wrong)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { input ->
                        oldPassword = input
                        oldError = null
                    },
                    label = { Text(text = stringResource(Res.string.vault_password_old_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = oldError != null,
                    supportingText = oldError?.let { message ->
                        { Text(text = message) }
                    },
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { input ->
                        newPassword = input
                        newError = null
                    },
                    label = { Text(text = stringResource(Res.string.vault_password_new_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = newError != null,
                    supportingText = newError?.let { message ->
                        { Text(text = message) }
                    },
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { input ->
                        confirmPassword = input
                        newError = null
                    },
                    label = { Text(text = stringResource(Res.string.vault_password_new_confirm_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = newError != null,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    scope.launch {
                        oldError = null
                        newError = null
                        // 1. 本地校验旧密码、新密码非空且两次新密码输入一致
                        if (oldPassword.isBlank()) {
                            oldError = passwordEmptyMessage
                            return@launch
                        }
                        if (newPassword.isBlank()) {
                            newError = passwordEmptyMessage
                            return@launch
                        }
                        if (newPassword != confirmPassword) {
                            newError = passwordMismatchMessage
                            return@launch
                        }

                        // 2. 提交给服务，旧密码错误回显到旧密码框，成功后关闭对话框
                        when (val result = onChangeMasterPassword(oldPassword, newPassword)) {
                            VaultCreationResult.PasswordChanged -> onDismiss()
                            VaultCreationResult.WrongPassword -> oldError = passwordWrongMessage
                            VaultCreationResult.EmptyPassword -> oldError = passwordEmptyMessage
                            else -> Unit
                        }
                    }
                },
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.vault_action_cancel))
            }
        },
    )
}

@Preview
@Composable
private fun VaultManageScreenPreview() {
    AsterTheme {
        VaultManageScreen(
            vaults = listOf(
                VaultSummaryUi(id = "vault_default", name = "My vault", itemCount = 24),
                VaultSummaryUi(id = "vault_work", name = "Work", itemCount = 8),
            ),
            currentVaultId = "vault_default",
            onBack = {},
            onSelectVault = {},
            onCreateVault = { _, _ -> VaultCreationResult.BlankName },
            onRenameVault = { _, _ -> VaultCreationResult.NotFound },
            onChangeMasterPassword = { _, _, _ -> VaultCreationResult.NotFound },
            onDeleteVault = { _, _ -> VaultCreationResult.NotFound },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

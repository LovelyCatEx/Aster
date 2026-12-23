package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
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
import com.lovelycatv.aster.ui.component.AsterConfirmDialog
import com.lovelycatv.aster.ui.component.AsterDialogOption
import com.lovelycatv.aster.ui.component.AsterOptionDialog
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VaultManageScreen(
    vaults: List<VaultSummaryUi>,
    currentVaultId: String,
    onBack: () -> Unit,
    onSelectVault: (String) -> Unit,
    onCreateVault: suspend (String) -> VaultCreationResult,
    onRenameVault: suspend (String, String) -> VaultCreationResult,
    onDeleteVault: suspend (String) -> VaultCreationResult,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }
    var createError by remember { mutableStateOf<VaultCreationResult?>(null) }
    var actionTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
    var renameTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
    var renameError by remember { mutableStateOf<VaultCreationResult?>(null) }
    var deleteTarget by remember { mutableStateOf<VaultSummaryUi?>(null) }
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
            Card(modifier = Modifier.fillMaxWidth()) {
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
                        key = "delete",
                        label = stringResource(Res.string.vault_action_delete),
                    ),
                )
            },
            onOptionClick = { key ->
                actionTarget = null
                when (key) {
                    "rename" -> renameTarget = vault
                    "delete" -> deleteTarget = vault
                }
            },
            onDismiss = { actionTarget = null },
            dismissLabel = stringResource(Res.string.vault_action_cancel),
        )
    }
    if (showCreateDialog) {
        VaultNameDialog(
            title = stringResource(Res.string.vault_manage_create_title),
            confirmLabel = stringResource(Res.string.vault_manage_action_create),
            initialName = "",
            error = VaultNameErrorText(createError),
            onDismiss = {
                showCreateDialog = false
                createError = null
            },
            onConfirm = { name ->
                scope.launch {
                    when (val result = onCreateVault(name)) {
                        is VaultCreationResult.Created -> {
                            showCreateDialog = false
                            createError = null
                        }

                        VaultCreationResult.BlankName, VaultCreationResult.DuplicateName -> {
                            createError = result
                        }

                        else -> createError = null
                    }
                }
            },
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
    deleteTarget?.let { vault ->
        AsterConfirmDialog(
            title = stringResource(Res.string.vault_manage_delete_title),
            message = stringResource(Res.string.vault_manage_delete_message, vault.name, vault.itemCount),
            confirmLabel = stringResource(Res.string.vault_action_delete),
            dismissLabel = stringResource(Res.string.vault_action_cancel),
            onConfirm = {
                deleteTarget = null
                scope.launch { onDeleteVault(vault.id) }
            },
            onDismiss = { deleteTarget = null },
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
            onCreateVault = { VaultCreationResult.BlankName },
            onRenameVault = { _, _ -> VaultCreationResult.NotFound },
            onDeleteVault = { VaultCreationResult.NotFound },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

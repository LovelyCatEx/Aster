package com.lovelycatv.aster.ui.page.main.folder

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_folder_delete_contents
import com.lovelycatv.aster.resources.vault_folder_delete_message
import com.lovelycatv.aster.resources.vault_folder_delete_move_other
import com.lovelycatv.aster.resources.vault_folder_delete_move_parent
import com.lovelycatv.aster.resources.vault_folder_delete_title
import com.lovelycatv.aster.resources.vault_folder_root
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import org.jetbrains.compose.resources.stringResource

// 删除文件夹时对内容的处理方式
private enum class FolderDeleteMode {
    // 上移到上一级
    MOVE_TO_PARENT,

    // 上移到指定的其他文件夹
    MOVE_TO_OTHER,

    // 连同内容一并删除
    DELETE_CONTENTS,
}

@Composable
internal fun FolderDeleteDialog(
    folderName: String,
    parentFolderId: Long,
    folders: List<VaultItemUi>,
    onDismiss: () -> Unit,
    onConfirm: (targetFolderId: Long, deleteContents: Boolean) -> Unit,
) {
    var mode by remember { mutableStateOf(FolderDeleteMode.MOVE_TO_PARENT) }
    var targetFolderId by remember { mutableStateOf<Long?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.vault_folder_delete_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(Res.string.vault_folder_delete_message, folderName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FolderDeleteModeRow(
                    label = stringResource(Res.string.vault_folder_delete_move_parent),
                    selected = mode == FolderDeleteMode.MOVE_TO_PARENT,
                    onClick = { mode = FolderDeleteMode.MOVE_TO_PARENT },
                )
                FolderDeleteModeRow(
                    label = stringResource(Res.string.vault_folder_delete_move_other),
                    selected = mode == FolderDeleteMode.MOVE_TO_OTHER,
                    onClick = { mode = FolderDeleteMode.MOVE_TO_OTHER },
                )
                if (mode == FolderDeleteMode.MOVE_TO_OTHER) {
                    FolderPickerRow(
                        title = stringResource(Res.string.vault_folder_root),
                        selected = targetFolderId == 0L,
                        onClick = { targetFolderId = 0L },
                    )
                    folders.forEach { folder ->
                        FolderPickerRow(
                            title = folder.title,
                            selected = targetFolderId == folder.id,
                            onClick = { targetFolderId = folder.id },
                        )
                    }
                }
                FolderDeleteModeRow(
                    label = stringResource(Res.string.vault_folder_delete_contents),
                    selected = mode == FolderDeleteMode.DELETE_CONTENTS,
                    onClick = { mode = FolderDeleteMode.DELETE_CONTENTS },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = mode != FolderDeleteMode.MOVE_TO_OTHER || targetFolderId != null,
                onClick = {
                    when (mode) {
                        FolderDeleteMode.MOVE_TO_PARENT -> onConfirm(parentFolderId, false)
                        FolderDeleteMode.MOVE_TO_OTHER -> targetFolderId?.let { target ->
                            onConfirm(target, false)
                        }

                        FolderDeleteMode.DELETE_CONTENTS -> onConfirm(0L, true)
                    }
                },
            ) {
                Text(text = stringResource(Res.string.vault_action_delete))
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
private fun FolderDeleteModeRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier.selectable(
            selected = selected,
            onClick = onClick,
            role = Role.RadioButton,
        ),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            RadioButton(selected = selected, onClick = null)
        },
        headlineContent = { Text(text = label) },
    )
}

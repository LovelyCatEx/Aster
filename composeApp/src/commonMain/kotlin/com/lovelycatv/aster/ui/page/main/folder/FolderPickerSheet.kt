package com.lovelycatv.aster.ui.page.main.folder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.settings_dialog_confirm
import com.lovelycatv.aster.resources.vault_folder_picker_title
import com.lovelycatv.aster.resources.vault_folder_root
import com.lovelycatv.aster.ui.component.AsterBreadcrumb
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.FolderIcon
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FolderPickerSheet(
    folders: List<VaultItemUi>,
    selectedFolderId: Long,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
) {
    var currentId by remember(selectedFolderId) { mutableLongStateOf(selectedFolderId) }
    val path = remember(folders, currentId) { folderPath(folders, currentId) }
    val children = remember(folders, currentId) { folders.filter { it.folderId == currentId } }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(Res.string.vault_folder_picker_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            AsterBreadcrumb(
                labels = listOf(stringResource(Res.string.vault_folder_root)) + path.map { it.title },
                showBackAtRoot = true,
                onNavigate = { index -> currentId = path.getOrNull(index - 1)?.id ?: 0L },
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            key(currentId) {
                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(children, key = { it.id }) { folder ->
                        ListItem(
                            modifier = Modifier.clickable { currentId = folder.id },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                FolderIcon(iconSize = 24.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            headlineContent = { Text(folder.title) },
                            trailingContent = {
                                ChevronRightIcon(iconSize = 24.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                        )
                    }
                }
            }
            Button(
                onClick = { onSelect(currentId) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                Text(stringResource(Res.string.settings_dialog_confirm))
            }
        }
    }
}

internal fun folderPath(items: List<VaultItemUi>, folderId: Long): List<VaultItemUi> {
    val byId = items.filter { it.typeId == InternalTypeIds.DIRECTORY }.associateBy { it.id }
    return generateSequence(byId[folderId]) { byId[it.folderId] }.toList().asReversed()
}

// 删除文件夹时用于单选移动目标。
@Composable
internal fun FolderPickerRow(
    title: String,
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
        headlineContent = { Text(text = title) },
    )
}

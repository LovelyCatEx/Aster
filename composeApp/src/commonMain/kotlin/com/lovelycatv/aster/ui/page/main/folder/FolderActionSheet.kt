package com.lovelycatv.aster.ui.page.main.folder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_folder_action_favorite
import com.lovelycatv.aster.resources.vault_folder_action_unfavorite
import com.lovelycatv.aster.resources.vault_manage_action_rename
import com.lovelycatv.aster.ui.component.icon.StarIcon
import com.lovelycatv.aster.ui.component.icon.TrashIcon
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FolderActionSheet(
    folder: VaultItemUi,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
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
                text = folder.title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            ListItem(
                modifier = Modifier.clickable(onClick = onToggleFavorite),
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = {
                    StarIcon(
                        iconSize = 24.dp,
                        tint = if (folder.favorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            LocalContentColor.current
                        },
                        filled = folder.favorite,
                    )
                },
                headlineContent = {
                    Text(
                        text = stringResource(
                            if (folder.favorite) {
                                Res.string.vault_folder_action_unfavorite
                            } else {
                                Res.string.vault_folder_action_favorite
                            },
                        ),
                    )
                },
            )
            ListItem(
                modifier = Modifier.clickable(onClick = onRename),
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(text = stringResource(Res.string.vault_manage_action_rename)) },
            )
            ListItem(
                modifier = Modifier.clickable(onClick = onDelete),
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = {
                    TrashIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                },
                headlineContent = { Text(text = stringResource(Res.string.vault_action_delete)) },
            )
        }
    }
}

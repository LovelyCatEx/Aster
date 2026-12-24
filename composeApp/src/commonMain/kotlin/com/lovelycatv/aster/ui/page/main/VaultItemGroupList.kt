package com.lovelycatv.aster.ui.page.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 通用分组列表：逐组渲染组标题与组内条目卡片，标题为空的分组不渲染标题行
@Composable
internal fun VaultItemGroupList(
    groups: List<VaultItemGroup>,
    onItemClick: (Long) -> Unit,
    onOtpCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        groups.forEach { group ->
            key(group.folderId) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (group.title.isNotEmpty()) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    VaultItemCardList(
                        items = group.items,
                        onItemClick = onItemClick,
                        onOtpCopied = onOtpCopied,
                    )
                }
            }
        }
    }
}

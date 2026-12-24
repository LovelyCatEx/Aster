package com.lovelycatv.aster.ui.page.main.typeitems

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_home_no_items
import com.lovelycatv.aster.ui.component.AsterEmptyState
import com.lovelycatv.aster.ui.component.AsterTypeIcon
import com.lovelycatv.aster.ui.page.main.VaultItemGroupList
import com.lovelycatv.aster.ui.page.main.VaultItemGrouping
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import com.lovelycatv.aster.ui.page.main.previewVaultHomeState
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

// 类型条目页：展示当前库中指定类型的条目，按文件夹路径展平分组，仅提供进入详情
@Composable
internal fun VaultTypeItemsScreen(
    items: List<VaultItemUi>,
    typeId: String,
    onItemClick: (Long) -> Unit,
    onOtpCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember(items, typeId) {
        VaultItemGrouping.byFolderPath(
            allItems = items,
            items = items.filter { item -> item.typeId == typeId },
        )
    }
    if (groups.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AsterEmptyState(
                title = stringResource(Res.string.vault_home_no_items),
                icon = {
                    AsterTypeIcon(
                        name = emptyIconName(typeId),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconSize = 48.dp,
                    )
                },
            )
        }
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        VaultItemGroupList(
            groups = groups,
            onItemClick = onItemClick,
            onOtpCopied = onOtpCopied,
        )
    }
}

// 空状态沿用该类型的图标，未识别的类型由 AsterTypeIcon 回退
private fun emptyIconName(typeId: String): String? = when (typeId) {
    BuiltinTypeIds.TOTP -> "clock"
    BuiltinTypeIds.BANK_CARD -> "card"
    BuiltinTypeIds.NOTE -> "note"
    else -> null
}

@Preview
@Composable
private fun VaultTypeItemsScreenPreview() {
    AsterTheme {
        VaultTypeItemsScreen(
            items = previewVaultHomeState.items,
            typeId = BuiltinTypeIds.BANK_CARD,
            onItemClick = {},
            onOtpCopied = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

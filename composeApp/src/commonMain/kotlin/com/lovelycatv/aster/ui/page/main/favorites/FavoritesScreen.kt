package com.lovelycatv.aster.ui.page.main.favorites

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_favorites_empty
import com.lovelycatv.aster.ui.component.AsterEmptyState
import com.lovelycatv.aster.ui.component.icon.StarIcon
import com.lovelycatv.aster.ui.page.main.VaultItemCardList
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import com.lovelycatv.aster.ui.page.main.previewVaultHomeState
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FavoritesScreen(
    items: List<VaultItemUi>,
    onItemClick: (Long) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: (VaultItemUi) -> Unit,
    selectedIds: Set<Long>,
    onItemSelectToggle: (Long) -> Unit,
    sortMode: Boolean,
    order: List<Long>?,
    onOrderChange: (List<Long>?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    // 页面可视区域，拖拽排序判断自动滚动方向时使用
    var viewport by remember { mutableStateOf<Rect?>(null) }
    if (items.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AsterEmptyState(
                title = stringResource(Res.string.vault_favorites_empty),
                icon = {
                    StarIcon(
                        iconSize = 48.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        filled = false,
                    )
                },
            )
        }
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates -> viewport = coordinates.boundsInRoot() }
            .verticalScroll(scrollState)
            .padding(16.dp),
    ) {
        VaultItemCardList(
            items = items,
            onItemClick = onItemClick,
            onOtpCopied = onOtpCopied,
            onItemLongClick = onItemLongClick,
            selectedIds = selectedIds,
            onItemSelectToggle = onItemSelectToggle,
            sortMode = sortMode,
            order = order,
            onOrderChange = onOrderChange,
            scrollState = scrollState,
            viewport = { viewport },
        )
    }
}

@Preview
@Composable
private fun FavoritesScreenPreview() {
    AsterTheme {
        FavoritesScreen(
            items = previewVaultHomeState.items.filter { item -> item.favorite },
            onItemClick = {},
            onOtpCopied = {},
            onItemLongClick = {},
            selectedIds = emptySet(),
            onItemSelectToggle = {},
            sortMode = false,
            order = null,
            onOrderChange = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

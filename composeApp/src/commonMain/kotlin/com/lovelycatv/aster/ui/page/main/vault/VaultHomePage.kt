package com.lovelycatv.aster.ui.page.main.vault

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.AsterBreadcrumb
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_favorites_empty
import com.lovelycatv.aster.resources.vault_home_all_items
import com.lovelycatv.aster.resources.vault_home_no_items
import com.lovelycatv.aster.resources.vault_home_search_placeholder
import com.lovelycatv.aster.resources.vault_undecryptable_items
import com.lovelycatv.aster.ui.component.AsterEmptyState
import com.lovelycatv.aster.ui.component.AsterSearchField
import com.lovelycatv.aster.ui.page.main.folder.folderPath
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.FolderIcon
import com.lovelycatv.aster.ui.page.main.VaultCategoryFilter
import com.lovelycatv.aster.ui.page.main.VaultCategoryUi
import com.lovelycatv.aster.ui.page.main.VaultHomeUiState
import com.lovelycatv.aster.ui.page.main.VaultItemCardList
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VaultHomePage(
    state: VaultHomeUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategory: VaultCategoryFilter,
    onSelectCategory: (VaultCategoryFilter) -> Unit,
    // 当前所在文件夹，0 表示顶层
    currentFolderId: Long,
    onFolderClick: (Long) -> Unit,
    onItemClick: (Long) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: (VaultItemUi) -> Unit,
    selectedIds: Set<Long>,
    onItemSelectToggle: (Long) -> Unit,
    sortMode: Boolean,
    order: List<Long>?,
    onOrderChange: (List<Long>?) -> Unit,
) {
    val scrollState = rememberScrollState()
    // 页面可视区域，拖拽排序判断自动滚动方向时使用
    var viewport by remember { mutableStateOf<Rect?>(null) }
    // 由顶层到当前文件夹的路径，用于面包屑导航
    val crumbs = remember(state.items, currentFolderId) {
        folderPath(state.items, currentFolderId)
    }
    val visibleItems = state.items.filter { item ->
        // 只显示当前文件夹内的子项，文件夹内的条目在进入该文件夹后显示
        val inFolder = item.folderId == currentFolderId
        val matchesCategory = when (selectedCategory) {
            VaultCategoryFilter.All -> true
            VaultCategoryFilter.Favorites -> item.favorite
            is VaultCategoryFilter.Type -> item.typeId == selectedCategory.typeId
        }
        val matchesQuery = query.isBlank() ||
            item.title.contains(query, ignoreCase = true) ||
            item.subtitle.contains(query, ignoreCase = true)
        inFolder && matchesCategory && matchesQuery
    }
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsterSearchField(
            placeholder = stringResource(Res.string.vault_home_search_placeholder),
            value = query,
            onValueChange = onQueryChange,
        )
        VaultCategoryChips(
            categories = state.categories,
            selectedFilter = selectedCategory,
            onSelect = onSelectCategory,
        )
        AsterBreadcrumb(
            labels = listOf(stringResource(Res.string.vault_home_all_items)) + crumbs.map { it.title },
            showBackAtRoot = false,
            onNavigate = { index -> onFolderClick(crumbs.getOrNull(index - 1)?.id ?: 0L) },
        )
        if (state.undecryptableCount > 0) {
            DecryptFailureNotice(count = state.undecryptableCount)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .onGloballyPositioned { coordinates -> viewport = coordinates.boundsInRoot() },
        ) {
            if (visibleItems.isEmpty()) {
                AsterEmptyState(
                    title = if (selectedCategory == VaultCategoryFilter.Favorites) {
                        stringResource(Res.string.vault_favorites_empty)
                    } else {
                        stringResource(Res.string.vault_home_no_items)
                    },
                    icon = {
                        if (crumbs.isEmpty()) {
                            DocumentIcon(iconSize = 48.dp, tint = colors.onSurfaceVariant)
                        } else {
                            FolderIcon(iconSize = 48.dp, tint = colors.onSurfaceVariant)
                        }
                    },
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                ) {
                    VaultItemCardList(
                        items = visibleItems,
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
        }
    }
}

@Composable
private fun DecryptFailureNotice(count: Int) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        ),
    ) {
        Text(
            text = stringResource(Res.string.vault_undecryptable_items, count),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun VaultCategoryChips(
    categories: List<VaultCategoryUi>,
    selectedFilter: VaultCategoryFilter,
    onSelect: (VaultCategoryFilter) -> Unit,
) {
    val locale = currentI18nLocale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = category.filter == selectedFilter,
                onClick = { onSelect(category.filter) },
                label = {
                    Text(
                        text = "${resolveSchemaText(category.label, locale)} ${category.count}",
                    )
                },
            )
        }
    }
}

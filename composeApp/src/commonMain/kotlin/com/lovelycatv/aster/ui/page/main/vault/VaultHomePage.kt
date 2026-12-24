package com.lovelycatv.aster.ui.page.main.vault

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_favorites_empty
import com.lovelycatv.aster.resources.vault_home_all_items
import com.lovelycatv.aster.resources.vault_home_no_items
import com.lovelycatv.aster.resources.vault_home_search_placeholder
import com.lovelycatv.aster.ui.component.AsterEmptyState
import com.lovelycatv.aster.ui.component.AsterSearchField
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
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
        val path = mutableListOf<VaultItemUi>()
        var cursor = state.items.firstOrNull { item ->
            item.id == currentFolderId && item.typeId == InternalTypeIds.DIRECTORY
        }
        while (cursor != null) {
            path.add(0, cursor)
            val parentId = cursor.folderId
            cursor = state.items.firstOrNull { item ->
                item.id == parentId && item.typeId == InternalTypeIds.DIRECTORY
            }
        }
        path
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
        VaultBreadcrumb(
            crumbs = crumbs,
            onFolderClick = onFolderClick,
        )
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

// 面包屑导航：左侧返回上一级，右侧展示从顶层到当前文件夹的路径
@Composable
private fun VaultBreadcrumb(
    crumbs: List<VaultItemUi>,
    onFolderClick: (Long) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (crumbs.isNotEmpty()) {
            IconButton(onClick = { onFolderClick(crumbs.last().folderId) }) {
                ChevronRightIcon(
                    iconSize = 24.dp,
                    tint = LocalContentColor.current,
                    modifier = Modifier.rotate(180f),
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            BreadcrumbItem(
                label = stringResource(Res.string.vault_home_all_items),
                selected = crumbs.isEmpty(),
                onClick = { onFolderClick(0L) },
            )
            crumbs.forEach { folder ->
                ChevronRightIcon(iconSize = 16.dp, tint = colors.onSurfaceVariant)
                BreadcrumbItem(
                    label = folder.title,
                    selected = folder.id == crumbs.last().id,
                    onClick = { onFolderClick(folder.id) },
                )
            }
        }
    }
}

@Composable
private fun BreadcrumbItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
    )
}

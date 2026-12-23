package com.lovelycatv.aster.ui.page.main.vault

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_home_all_items
import com.lovelycatv.aster.resources.vault_home_no_items
import com.lovelycatv.aster.resources.vault_home_search_placeholder
import com.lovelycatv.aster.ui.component.AsterSearchField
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
    selectedCategoryTypeId: String?,
    onSelectCategory: (String?) -> Unit,
    onItemClick: (String) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: (VaultItemUi) -> Unit,
    selectedIds: Set<String>,
    onItemSelectToggle: (String) -> Unit,
    sortMode: Boolean,
    order: List<String>?,
    onOrderChange: (List<String>?) -> Unit,
) {
    val scrollState = rememberScrollState()
    // 页面可视区域，拖拽排序判断自动滚动方向时使用
    var viewport by remember { mutableStateOf<Rect?>(null) }
    val visibleItems = state.items.filter { item ->
        val matchesCategory = selectedCategoryTypeId == null || item.typeId == selectedCategoryTypeId
        val matchesQuery = query.isBlank() ||
            item.title.contains(query, ignoreCase = true) ||
            item.subtitle.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates -> viewport = coordinates.boundsInRoot() }
            .verticalScroll(scrollState)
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
            selectedTypeId = selectedCategoryTypeId,
            onSelect = onSelectCategory,
        )
        VaultItemList(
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
            viewport = viewport,
        )
    }
}

@Composable
private fun VaultCategoryChips(
    categories: List<VaultCategoryUi>,
    selectedTypeId: String?,
    onSelect: (String?) -> Unit,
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
                selected = category.typeId == selectedTypeId,
                onClick = { onSelect(category.typeId) },
                label = {
                    Text(
                        text = "${resolveSchemaText(category.label, locale)} ${category.count}",
                    )
                },
            )
        }
    }
}

@Composable
private fun VaultItemList(
    items: List<VaultItemUi>,
    onItemClick: (String) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: (VaultItemUi) -> Unit,
    selectedIds: Set<String>,
    onItemSelectToggle: (String) -> Unit,
    sortMode: Boolean,
    order: List<String>?,
    onOrderChange: (List<String>?) -> Unit,
    scrollState: ScrollState,
    viewport: Rect?,
) {
    val typography = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.vault_home_all_items),
            style = typography.titleMedium,
        )
        if (items.isEmpty()) {
            Text(
                text = stringResource(Res.string.vault_home_no_items),
                style = typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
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
}

package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_action_favorite_add
import com.lovelycatv.aster.resources.vault_action_favorite_remove
import com.lovelycatv.aster.resources.vault_detail_delete_message
import com.lovelycatv.aster.resources.vault_detail_delete_title
import com.lovelycatv.aster.resources.vault_home_all_items
import com.lovelycatv.aster.resources.vault_home_no_items
import com.lovelycatv.aster.resources.vault_home_recently_used
import com.lovelycatv.aster.resources.vault_home_search_placeholder
import com.lovelycatv.aster.resources.vault_manage_entry
import com.lovelycatv.aster.resources.vault_manage_switch_title
import com.lovelycatv.aster.resources.vault_otp_copied
import com.lovelycatv.aster.resources.vault_tab_favorites
import com.lovelycatv.aster.resources.vault_tab_security
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.resources.vault_tab_vault
import com.lovelycatv.aster.ui.component.AsterConfirmDialog
import com.lovelycatv.aster.ui.component.AsterDialogOption
import com.lovelycatv.aster.ui.component.AsterOptionDialog
import com.lovelycatv.aster.ui.component.AsterSearchField
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.NavFavoritesIcon
import com.lovelycatv.aster.ui.component.icon.NavSettingsIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.component.icon.SortIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon
import com.lovelycatv.aster.ui.component.icon.TrashIcon
import com.lovelycatv.aster.ui.notifyNativeTabSelected
import com.lovelycatv.aster.ui.page.favorites.FavoritesScreen
import com.lovelycatv.aster.ui.page.security.SecurityScreen
import com.lovelycatv.aster.ui.page.settings.SettingsHost
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VaultScreen(
    state: VaultHomeUiState,
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onItemDelete: (String) -> Unit = {},
    onItemFavoriteChange: (String, Boolean) -> Unit = { _, _ -> },
    onSelectVault: (String) -> Unit = {},
    onLock: () -> Unit = {},
    onManageVaults: () -> Unit = {},
    fixedTabIndex: Int? = null,
) {
    val pagerState = rememberPagerState(
        initialPage = fixedTabIndex ?: 0,
        pageCount = { VaultTabCount },
    )
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var actionItem by remember { mutableStateOf<VaultItemUi?>(null) }
    var pendingDelete by remember { mutableStateOf<VaultItemUi?>(null) }
    var showVaultSwitchSheet by remember { mutableStateOf(false) }
    val onItemLongClick: (VaultItemUi) -> Unit = { item -> actionItem = item }
    var query by remember { mutableStateOf("") }
    var selectedCategoryTypeId by remember { mutableStateOf<String?>(null) }
    val favoritesTitle = stringResource(Res.string.vault_tab_favorites)
    val securityTitle = stringResource(Res.string.vault_tab_security)
    val settingsTitle = stringResource(Res.string.vault_tab_settings)
    val titles = listOf(state.vaultName, favoritesTitle, securityTitle, settingsTitle)
    // 平台原生 TabView 驱动的页面固定到指定 tab，不使用 Compose 底部导航
    LaunchedEffect(fixedTabIndex) {
        if (fixedTabIndex != null && pagerState.currentPage != fixedTabIndex) {
            pagerState.scrollToPage(fixedTabIndex)
        }
    }
    // 横向滑动分页后通知原生底部导航切换选中项，并把本控制器归位到自己负责的 tab
    LaunchedEffect(pagerState.settledPage) {
        if (fixedTabIndex != null) {
            val settledPage = pagerState.settledPage
            if (settledPage != fixedTabIndex) {
                notifyNativeTabSelected(settledPage)
                pagerState.scrollToPage(fixedTabIndex)
            }
        }
    }
    // 切换语言后重建界面子树以重新解析字符串资源，分页与筛选状态保留在重建范围之外
    key(AppLocale.current) {
        val copiedMessage = stringResource(Res.string.vault_otp_copied)
        val showOtpCopied: () -> Unit = {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(copiedMessage)
            }
        }
        Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                AsterTopAppBar(
                    title = titles[pagerState.currentPage],
                    onTitleClick = if (pagerState.currentPage == 0) {
                        { showVaultSwitchSheet = true }
                    } else {
                        null
                    },
                    actions = {
                        if (pagerState.currentPage == 0) {
                            IconButton(onClick = onLock) {
                                LockIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                            }
                            IconButton(onClick = onAddClick) {
                                AddIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (fixedTabIndex == null) {
                    VaultNavigationBar(
                        selectedIndex = pagerState.currentPage,
                        onSelect = { index ->
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                    )
                }
            },
        ) { innerPadding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) { page ->
                when (page) {
                    0 -> VaultHomePage(
                        state = state,
                        query = query,
                        onQueryChange = { query = it },
                        selectedCategoryTypeId = selectedCategoryTypeId,
                        onSelectCategory = { selectedCategoryTypeId = it },
                        onItemClick = onItemClick,
                        onOtpCopied = showOtpCopied,
                        onItemLongClick = onItemLongClick,
                    )

                    1 -> FavoritesScreen(
                        items = state.items.filter { item -> item.favorite },
                        onItemClick = onItemClick,
                        onOtpCopied = showOtpCopied,
                        onItemLongClick = onItemLongClick,
                    )

                    2 -> SecurityScreen()

                    else -> SettingsHost(
                        vaultName = state.vaultName,
                        itemCount = state.totalCount,
                        onManageVaults = onManageVaults,
                    )
                }
            }
        }
        if (showVaultSwitchSheet) {
            VaultSwitchSheet(
                vaults = state.vaults,
                currentVaultId = state.vaultId,
                onSelectVault = { vaultId ->
                    showVaultSwitchSheet = false
                    onSelectVault(vaultId)
                },
                onManageVaults = {
                    showVaultSwitchSheet = false
                    onManageVaults()
                },
                onDismiss = { showVaultSwitchSheet = false },
            )
        }
        actionItem?.let { item ->
            VaultItemActionDialog(
                item = item,
                onDismiss = { actionItem = null },
                onToggleFavorite = {
                    onItemFavoriteChange(item.id, !item.favorite)
                    actionItem = null
                },
                onDelete = {
                    pendingDelete = item
                    actionItem = null
                },
            )
        }
        pendingDelete?.let { item ->
            AsterConfirmDialog(
                title = stringResource(Res.string.vault_detail_delete_title),
                message = stringResource(Res.string.vault_detail_delete_message, item.title),
                confirmLabel = stringResource(Res.string.vault_action_delete),
                dismissLabel = stringResource(Res.string.vault_action_cancel),
                onConfirm = {
                    onItemDelete(item.id)
                    pendingDelete = null
                },
                onDismiss = { pendingDelete = null },
            )
        }
    }
}

private const val VaultTabCount = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaultSwitchSheet(
    vaults: List<VaultSummaryUi>,
    currentVaultId: String,
    onSelectVault: (String) -> Unit,
    onManageVaults: () -> Unit,
    onDismiss: () -> Unit,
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
                text = stringResource(Res.string.vault_manage_switch_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            vaults.forEach { vault ->
                val selected = vault.id == currentVaultId
                ListItem(
                    modifier = Modifier.selectable(
                        selected = selected,
                        onClick = { onSelectVault(vault.id) },
                        role = Role.RadioButton,
                    ),
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    leadingContent = {
                        RadioButton(selected = selected, onClick = null)
                    },
                    headlineContent = {
                        Text(text = vault.name)
                    },
                )
            }
            ListItem(
                modifier = Modifier.clickable(onClick = onManageVaults),
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = {
                    Text(text = stringResource(Res.string.vault_manage_entry))
                },
            )
        }
    }
}

@Composable
private fun VaultHomePage(
    state: VaultHomeUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategoryTypeId: String?,
    onSelectCategory: (String?) -> Unit,
    onItemClick: (String) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: (VaultItemUi) -> Unit,
) {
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
            .verticalScroll(rememberScrollState())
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
) {
    val typography = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.vault_home_all_items),
                style = typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(Res.string.vault_home_recently_used),
                style = typography.labelMedium,
            )
            SortIcon(iconSize = 24.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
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
            )
        }
    }
}

@Composable
private fun VaultItemActionDialog(
    item: VaultItemUi,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    AsterOptionDialog(
        title = item.title,
        options = listOf(
            AsterDialogOption(
                key = "favorite",
                label = stringResource(
                    if (item.favorite) {
                        Res.string.vault_action_favorite_remove
                    } else {
                        Res.string.vault_action_favorite_add
                    },
                ),
                leadingIcon = {
                    StarIcon(
                        iconSize = 24.dp,
                        tint = LocalContentColor.current,
                        filled = item.favorite,
                    )
                },
            ),
            AsterDialogOption(
                key = "delete",
                label = stringResource(Res.string.vault_action_delete),
                leadingIcon = {
                    TrashIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                },
            ),
        ),
        onOptionClick = { key ->
            when (key) {
                "favorite" -> onToggleFavorite()
                "delete" -> onDelete()
            }
        },
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.vault_action_cancel),
    )
}

@Composable
private fun VaultNavigationBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val vaultLabel = stringResource(Res.string.vault_tab_vault)
    val favoritesLabel = stringResource(Res.string.vault_tab_favorites)
    val securityLabel = stringResource(Res.string.vault_tab_security)
    val settingsLabel = stringResource(Res.string.vault_tab_settings)
    val items = listOf(
        vaultLabel to @Composable { tint: Color -> NavVaultIcon(iconSize = 24.dp, tint = tint) },
        favoritesLabel to @Composable { tint: Color -> NavFavoritesIcon(iconSize = 24.dp, tint = tint) },
        securityLabel to @Composable { tint: Color -> ShieldIcon(iconSize = 24.dp, tint = tint) },
        settingsLabel to @Composable { tint: Color -> NavSettingsIcon(iconSize = 24.dp, tint = tint) },
    )
    NavigationBar {
        items.forEachIndexed { index, (label, icon) ->
            NavigationBarItem(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                icon = { icon(LocalContentColor.current) },
                label = { Text(text = label) },
            )
        }
    }
}

@Preview
@Composable
private fun VaultScreenPreview() {
    AsterTheme {
        VaultScreen(
            state = previewVaultHomeState,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

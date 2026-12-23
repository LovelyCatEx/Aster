package com.lovelycatv.aster.ui.page.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_detail_delete_message
import com.lovelycatv.aster.resources.vault_detail_delete_title
import com.lovelycatv.aster.resources.vault_manage_entry
import com.lovelycatv.aster.resources.vault_manage_switch_title
import com.lovelycatv.aster.resources.vault_otp_copied
import com.lovelycatv.aster.resources.vault_selection_count
import com.lovelycatv.aster.resources.vault_selection_delete_message
import com.lovelycatv.aster.resources.vault_tab_favorites
import com.lovelycatv.aster.resources.vault_tab_security
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.resources.vault_tab_vault
import com.lovelycatv.aster.ui.SystemBackHandler
import com.lovelycatv.aster.ui.component.AsterConfirmDialog
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.NavFavoritesIcon
import com.lovelycatv.aster.ui.component.icon.NavSettingsIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon
import com.lovelycatv.aster.ui.component.icon.TrashIcon
import com.lovelycatv.aster.ui.page.main.favorites.FavoritesScreen
import com.lovelycatv.aster.ui.page.main.security.SecurityScreen
import com.lovelycatv.aster.ui.page.main.settings.SettingsHost
import com.lovelycatv.aster.ui.page.main.vault.VaultHomePage
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainScreen(
    state: VaultHomeUiState,
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onItemsDelete: (Set<String>) -> Unit = {},
    onItemsFavoriteChange: (Set<String>, Boolean) -> Unit = { _, _ -> },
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
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var pendingDeleteIds by remember { mutableStateOf(emptySet<String>()) }
    var showVaultSwitchSheet by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedCategoryTypeId by remember { mutableStateOf<String?>(null) }
    val favoritesTitle = stringResource(Res.string.vault_tab_favorites)
    val securityTitle = stringResource(Res.string.vault_tab_security)
    val settingsTitle = stringResource(Res.string.vault_tab_settings)
    val titles = listOf(state.vaultName, favoritesTitle, securityTitle, settingsTitle)
    // 选中集合非空即处于选择模式，取消选中最后一项后自动退出
    val selectionMode = selectedIds.isNotEmpty()
    val selectedItems = state.items.filter { item -> item.id in selectedIds }
    val allSelectedFavorite = selectedItems.isNotEmpty() && selectedItems.all { item -> item.favorite }
    val onItemLongClick: (VaultItemUi) -> Unit = { item ->
        if (selectedIds.isEmpty()) selectedIds = setOf(item.id)
    }
    val onItemSelectToggle: (String) -> Unit = { itemId ->
        selectedIds = if (itemId in selectedIds) selectedIds - itemId else selectedIds + itemId
    }
    val exitSelection: () -> Unit = { selectedIds = emptySet() }
    // 切 tab 或切库后清空选择，避免跨页面执行批量操作
    LaunchedEffect(pagerState.currentPage) { selectedIds = emptySet() }
    LaunchedEffect(state.vaultId) { selectedIds = emptySet() }
    SystemBackHandler(enabled = selectionMode) { selectedIds = emptySet() }
    // 平台原生 TabView 驱动的页面固定到指定 tab，不使用 Compose 底部导航，也不允许横向手势滑动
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
                    title = if (selectionMode) {
                        stringResource(Res.string.vault_selection_count, selectedIds.size)
                    } else {
                        titles[pagerState.currentPage]
                    },
                    navigationIcon = if (selectionMode) {
                        {
                            IconButton(onClick = exitSelection) {
                                CloseIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                            }
                        }
                    } else {
                        null
                    },
                    onTitleClick = if (!selectionMode && pagerState.currentPage == 0) {
                        { showVaultSwitchSheet = true }
                    } else {
                        null
                    },
                    actions = {
                        if (selectionMode) {
                            IconButton(
                                onClick = {
                                    onItemsFavoriteChange(selectedIds, !allSelectedFavorite)
                                    selectedIds = emptySet()
                                },
                            ) {
                                StarIcon(
                                    iconSize = 24.dp,
                                    tint = LocalContentColor.current,
                                    filled = allSelectedFavorite,
                                )
                            }
                            IconButton(onClick = { pendingDeleteIds = selectedIds }) {
                                TrashIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                            }
                        } else if (pagerState.currentPage == 0) {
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
                if (fixedTabIndex == null && !selectionMode) {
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
                userScrollEnabled = fixedTabIndex == null && !selectionMode,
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
                        selectedIds = selectedIds,
                        onItemSelectToggle = onItemSelectToggle,
                    )

                    1 -> FavoritesScreen(
                        items = state.items.filter { item -> item.favorite },
                        onItemClick = onItemClick,
                        onOtpCopied = showOtpCopied,
                        onItemLongClick = onItemLongClick,
                        selectedIds = selectedIds,
                        onItemSelectToggle = onItemSelectToggle,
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
        if (pendingDeleteIds.isNotEmpty()) {
            AsterConfirmDialog(
                title = stringResource(Res.string.vault_detail_delete_title),
                message = if (pendingDeleteIds.size == 1) {
                    stringResource(
                        Res.string.vault_detail_delete_message,
                        selectedItems.firstOrNull()?.title.orEmpty(),
                    )
                } else {
                    stringResource(Res.string.vault_selection_delete_message, pendingDeleteIds.size)
                },
                confirmLabel = stringResource(Res.string.vault_action_delete),
                dismissLabel = stringResource(Res.string.vault_action_cancel),
                onConfirm = {
                    onItemsDelete(pendingDeleteIds)
                    pendingDeleteIds = emptySet()
                    selectedIds = emptySet()
                },
                onDismiss = { pendingDeleteIds = emptySet() },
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
private fun MainScreenPreview() {
    AsterTheme {
        MainScreen(
            state = previewVaultHomeState,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

package com.lovelycatv.aster.ui.page.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.material3.ScaffoldDefaults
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
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_action_select
import com.lovelycatv.aster.resources.vault_copied
import com.lovelycatv.aster.resources.vault_detail_delete_message
import com.lovelycatv.aster.resources.vault_detail_delete_title
import com.lovelycatv.aster.resources.vault_manage_entry
import com.lovelycatv.aster.resources.vault_manage_switch_title
import com.lovelycatv.aster.resources.vault_otp_copied
import com.lovelycatv.aster.resources.vault_selection_count
import com.lovelycatv.aster.resources.vault_selection_delete_message
import com.lovelycatv.aster.resources.vault_sort_title
import com.lovelycatv.aster.ui.SystemBackHandler
import com.lovelycatv.aster.ui.component.AsterConfirmDialog
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.AddIcon
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.CheckIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.MoreIcon
import com.lovelycatv.aster.ui.component.icon.NavSettingsIcon
import com.lovelycatv.aster.ui.component.icon.NavTrayIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon
import com.lovelycatv.aster.ui.component.icon.TrashIcon
import com.lovelycatv.aster.ui.page.main.generator.GeneratorScreen
import com.lovelycatv.aster.ui.page.main.settings.SettingsHost
import com.lovelycatv.aster.ui.page.main.typeitems.VaultTrayScreen
import com.lovelycatv.aster.ui.page.main.typeitems.VaultTypeItemsScreen
import com.lovelycatv.aster.ui.page.main.vault.VaultHomePage
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainScreen(
    state: VaultHomeUiState,
    modifier: Modifier = Modifier,
    onAddClick: (Long) -> Unit = {},
    onItemClick: (Long) -> Unit = {},
    onFolderActions: (VaultItemUi) -> Unit = {},
    onItemsDelete: (Set<Long>) -> Unit = {},
    onItemsFavoriteChange: (Set<Long>, Boolean) -> Unit = { _, _ -> },
    onItemsReorder: (List<Long>) -> Unit = {},
    onSelectVault: (Long) -> Unit = {},
    onLock: () -> Unit = {},
    onManageVaults: () -> Unit = {},
    fixedTabIndex: Int? = null,
) {
    val trayMode = BottomBarConfig.effectiveTrayMode
    val tabs = remember(trayMode) { MainTabs.of(trayMode) }
    val pagerState = rememberPagerState(
        initialPage = fixedTabIndex ?: 0,
        pageCount = { tabs.size },
    )
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    // 当前页面所属的 tab，页面越界时回落到库页
    val currentTab = tabs.getOrNull(pagerState.currentPage) ?: MainTab.VAULT
    // 收纳方式切换会改变 tab 集合，记录切换前所在 tab 以定位到同一 tab
    var anchorTab by remember { mutableStateOf(currentTab) }
    LaunchedEffect(pagerState.currentPage) {
        tabs.getOrNull(pagerState.currentPage)?.let { tab -> anchorTab = tab }
    }
    LaunchedEffect(tabs) {
        val index = tabs.indexOf(anchorTab)
        if (index >= 0 && index != pagerState.currentPage) {
            pagerState.scrollToPage(index)
        }
    }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var selectionMode by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(false) }
    // 排序模式下的待应用顺序，确认后才写入数据库
    var pendingOrder by remember { mutableStateOf<List<Long>?>(null) }
    var actionMenuExpanded by remember { mutableStateOf(false) }
    var pendingDeleteIds by remember { mutableStateOf(emptySet<Long>()) }
    var showVaultSwitchSheet by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<VaultCategoryFilter>(VaultCategoryFilter.All) }
    // 当前所在文件夹，0 表示顶层
    var currentFolderId by remember { mutableStateOf(0L) }
    // 切换保险库后回到顶层
    LaunchedEffect(state.vaultId) { currentFolderId = 0L }
    // 当前文件夹被删除后回落到顶层
    LaunchedEffect(state.items, currentFolderId) {
        if (currentFolderId != 0L && state.items.none { item ->
                item.id == currentFolderId && item.typeId == InternalTypeIds.DIRECTORY
            }
        ) {
            currentFolderId = 0L
        }
    }
    // 选择模式与选中集合分开记录，从菜单进入选择模式时可以没有任何选中项
    val selectedItems = state.items.filter { item -> item.id in selectedIds }
    val allSelectedFavorite = selectedItems.isNotEmpty() && selectedItems.all { item -> item.favorite }
    val onItemLongClick: (VaultItemUi) -> Unit = { item ->
        if (!selectionMode && !sortMode) {
            // 文件夹长按打开操作菜单，其余条目进入选择模式
            if (item.typeId == InternalTypeIds.DIRECTORY) {
                onFolderActions(item)
            } else {
                selectionMode = true
                selectedIds = setOf(item.id)
            }
        }
    }
    // 文件夹在当前页进入，其余条目进入详情页
    val openItem: (Long) -> Unit = { itemId ->
        val item = state.items.firstOrNull { candidate -> candidate.id == itemId }
        if (item?.typeId == InternalTypeIds.DIRECTORY) {
            currentFolderId = itemId
        } else {
            onItemClick(itemId)
        }
    }
    // 收藏页点击文件夹时切回库页并进入该文件夹
    val openFavoriteItem: (Long) -> Unit = { itemId ->
        val item = state.items.firstOrNull { candidate -> candidate.id == itemId }
        if (item?.typeId == InternalTypeIds.DIRECTORY) {
            currentFolderId = itemId
            scope.launch { pagerState.animateScrollToPage(0) }
        } else {
            onItemClick(itemId)
        }
    }
    val onItemSelectToggle: (Long) -> Unit = { itemId ->
        selectedIds = if (itemId in selectedIds) selectedIds - itemId else selectedIds + itemId
        // 取消最后一项后自动退出选择模式
        if (selectedIds.isEmpty()) selectionMode = false
    }
    val exitSelection: () -> Unit = {
        selectionMode = false
        selectedIds = emptySet()
    }
    // 只重排当前可见条目，其余条目保持原位，得到整个库的新顺序
    val onReorderVisible: (List<Long>) -> Unit = { orderedIds ->
        val visibleIds = orderedIds.toSet()
        if (state.items.count { item -> item.id in visibleIds } == orderedIds.size) {
            val next = orderedIds.iterator()
            onItemsReorder(
                state.items.map { item -> if (item.id in visibleIds) next.next() else item.id },
            )
        }
    }
    // 左上角关闭与返回键放弃本次排序
    val cancelSortMode: () -> Unit = {
        sortMode = false
        pendingOrder = null
    }
    // 右上角确认才把待应用顺序写库，写库完成前保留待应用顺序以免列表回跳
    val applySortMode: () -> Unit = {
        pendingOrder?.let { order -> onReorderVisible(order) }
        sortMode = false
    }
    // 数据库顺序追上待应用顺序后清除，筛选变化时不再适用当前顺序
    LaunchedEffect(state.items, pendingOrder) {
        val order = pendingOrder ?: return@LaunchedEffect
        val pendingIds = order.toSet()
        val current = state.items.map { item -> item.id }.filter { id -> id in pendingIds }
        if (current == order) pendingOrder = null
    }
    LaunchedEffect(query, selectedCategory) { pendingOrder = null }
    // 切 tab 或切库后清空选择与排序状态，避免跨页面执行批量操作
    LaunchedEffect(pagerState.currentPage) {
        selectionMode = false
        sortMode = false
        pendingOrder = null
        selectedIds = emptySet()
    }
    LaunchedEffect(state.vaultId) {
        selectionMode = false
        sortMode = false
        pendingOrder = null
        selectedIds = emptySet()
    }
    SystemBackHandler(enabled = selectionMode || sortMode) {
        if (sortMode) {
            cancelSortMode()
        } else {
            exitSelection()
        }
    }
    // 平台原生 TabView 驱动的页面固定到指定 tab，不使用 Compose 底部导航，也不允许横向手势滑动
    // 切换语言后重建界面子树以重新解析字符串资源，分页与筛选状态保留在重建范围之外
    key(AppLocale.current) {
        val copiedMessage = stringResource(Res.string.vault_otp_copied)
        val generatedCopiedMessage = stringResource(Res.string.vault_copied)
        val showMessage: (String) -> Unit = { message ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
        val showOtpCopied: () -> Unit = { showMessage(copiedMessage) }
        Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            // iOS 侧内容已按原生底部栏高度避让，不再叠加底部窗口内边距，使悬浮按钮贴住底部
            contentWindowInsets = if (fixedTabIndex == null) {
                ScaffoldDefaults.contentWindowInsets
            } else {
                ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            },
            topBar = {
                AsterTopAppBar(
                    title = when {
                        sortMode -> stringResource(Res.string.vault_sort_title)
                        selectionMode -> stringResource(Res.string.vault_selection_count, selectedIds.size)
                        currentTab == MainTab.VAULT -> state.vaultName
                        else -> mainTabLabel(currentTab)
                    },
                    navigationIcon = if (sortMode || selectionMode) {
                        {
                            IconButton(onClick = if (sortMode) cancelSortMode else exitSelection) {
                                CloseIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                            }
                        }
                    } else {
                        null
                    },
                    onTitleClick = if (!sortMode && !selectionMode && currentTab == MainTab.VAULT) {
                        { showVaultSwitchSheet = true }
                    } else {
                        null
                    },
                    actions = {
                        when {
                            sortMode -> {
                                IconButton(onClick = applySortMode) {
                                    CheckIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                                }
                            }
                            selectionMode -> {
                                IconButton(
                                    onClick = {
                                        onItemsFavoriteChange(selectedIds, !allSelectedFavorite)
                                        exitSelection()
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
                            }

                            else -> {
                                if (currentTab == MainTab.VAULT) {
                                    IconButton(onClick = onLock) {
                                        LockIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                                    }
                                }
                                // 库页提供多选与排序入口
                                if (currentTab == MainTab.VAULT) {
                                    Box {
                                        IconButton(onClick = { actionMenuExpanded = true }) {
                                            MoreIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                                        }
                                        DropdownMenu(
                                            expanded = actionMenuExpanded,
                                            onDismissRequest = { actionMenuExpanded = false },
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(text = stringResource(Res.string.vault_action_select)) },
                                                onClick = {
                                                    actionMenuExpanded = false
                                                    selectionMode = true
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text(text = stringResource(Res.string.vault_sort_title)) },
                                                onClick = {
                                                    actionMenuExpanded = false
                                                    sortMode = true
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                )
            },
            floatingActionButton = {
                if (currentTab == MainTab.VAULT && !selectionMode && !sortMode) {
                    FloatingActionButton(onClick = { onAddClick(currentFolderId) }) {
                        AddIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                    }
                }
            },
            bottomBar = {
                if (fixedTabIndex == null && !selectionMode && !sortMode) {
                    VaultNavigationBar(
                        selectedIndex = pagerState.currentPage,
                        tabs = tabs,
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
                userScrollEnabled = fixedTabIndex == null && !selectionMode && !sortMode,
            ) { page ->
                when (tabs.getOrNull(page)) {
                    MainTab.VAULT -> VaultHomePage(
                        state = state,
                        query = query,
                        onQueryChange = { query = it },
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it },
                        currentFolderId = currentFolderId,
                        onFolderClick = { folderId -> currentFolderId = folderId },
                        onItemClick = openItem,
                        onOtpCopied = showOtpCopied,
                        onItemLongClick = onItemLongClick,
                        selectedIds = selectedIds,
                        onItemSelectToggle = onItemSelectToggle,
                        sortMode = sortMode,
                        order = pendingOrder,
                        onOrderChange = { order -> pendingOrder = order },
                    )

                    MainTab.AUTHENTICATOR, MainTab.CARD, MainTab.NOTE -> VaultTypeItemsScreen(
                        items = state.items,
                        typeId = tabs.getOrNull(page)?.typeId.orEmpty(),
                        onItemClick = openItem,
                        onOtpCopied = showOtpCopied,
                    )

                    MainTab.TRAY -> VaultTrayScreen(
                        items = state.items,
                        onItemClick = openItem,
                        onOtpCopied = showOtpCopied,
                    )

                    MainTab.GENERATOR -> GeneratorScreen(onCopied = { showMessage(generatedCopiedMessage) })

                    MainTab.SETTINGS, null -> SettingsHost(
                        vaultId = state.vaultId,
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
                    exitSelection()
                },
                onDismiss = { pendingDeleteIds = emptySet() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaultSwitchSheet(
    vaults: List<VaultSummaryUi>,
    currentVaultId: Long,
    onSelectVault: (Long) -> Unit,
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
    tabs: List<MainTab>,
    onSelect: (Int) -> Unit,
) {
    NavigationBar {
        tabs.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                icon = { NavTabIcon(tab) },
                label = { Text(text = mainTabLabel(tab)) },
            )
        }
    }
}

@Composable
private fun NavTabIcon(tab: MainTab) {
    val tint = LocalContentColor.current
    when (tab) {
        MainTab.VAULT -> NavVaultIcon(iconSize = 24.dp, tint = tint)
        MainTab.AUTHENTICATOR -> ClockIcon(iconSize = 24.dp, tint = tint)
        MainTab.CARD -> CardIcon(iconSize = 24.dp, tint = tint)
        MainTab.NOTE -> DocumentIcon(iconSize = 24.dp, tint = tint)
        MainTab.TRAY -> NavTrayIcon(iconSize = 24.dp, tint = tint)
        MainTab.GENERATOR -> KeyIcon(iconSize = 24.dp, tint = tint)
        MainTab.SETTINGS -> NavSettingsIcon(iconSize = 24.dp, tint = tint)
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

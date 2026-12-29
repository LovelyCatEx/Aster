package com.lovelycatv.aster.ui.page.main

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.settings_dialog_confirm
import com.lovelycatv.aster.resources.vault_folder_create_title
import com.lovelycatv.aster.resources.vault_folder_rename_title
import com.lovelycatv.aster.resources.vault_manage_action_create
import com.lovelycatv.aster.resources.vault_manage_action_rename
import com.lovelycatv.aster.resources.vault_operation_failed_message
import com.lovelycatv.aster.resources.vault_operation_failed_title
import com.lovelycatv.aster.ui.component.AsterMessageDialog
import com.lovelycatv.aster.ui.page.main.folder.FolderActionSheet
import com.lovelycatv.aster.ui.page.main.folder.FolderDeleteDialog
import com.lovelycatv.aster.ui.page.main.folder.FolderNameSheet
import com.lovelycatv.aster.ui.page.main.item.AddItemSheet
import com.lovelycatv.aster.ui.page.main.item.ItemDetailScreen
import com.lovelycatv.aster.ui.page.main.item.ItemEditorScreen
import com.lovelycatv.aster.ui.syncNativeTabBarVisible
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource

private val mainNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(MainHomeRoute::class)
            subclass(DetailRoute::class)
            subclass(EditorRoute::class)
        }
    }
}

// 文件夹命名弹窗的两种用途：在指定文件夹下新建，或重命名已有文件夹
private sealed interface FolderNameTarget {
    // 在 [parentFolderId] 下新建文件夹
    data class Create(val parentFolderId: Long) : FolderNameTarget

    // 重命名已有文件夹
    data class Rename(val folderId: Long, val name: String) : FolderNameTarget
}

// 主界面自身的返回栈：四个子页面的容器与条目详情、条目编辑、文件夹内容
@Composable
internal fun MainHost(
    homeState: VaultHomeUiState,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
    onSelectVault: (Long) -> Unit,
    onLock: () -> Unit,
    onManageVaults: () -> Unit,
    modifier: Modifier = Modifier,
    fixedTabIndex: Int? = null,
) {
    // 新建或选择条目类型面板所属的目标文件夹，null 表示面板未打开
    var addSheetFolderId by remember { mutableStateOf<Long?>(null) }
    var folderNameTarget by remember { mutableStateOf<FolderNameTarget?>(null) }
    var folderActionsTarget by remember { mutableStateOf<VaultItemUi?>(null) }
    var pendingDeleteFolderId by remember { mutableStateOf<Long?>(null) }
    // 写入失败时弹出提示，未成功的操作不关闭编辑页与弹窗
    var operationFailed by remember { mutableStateOf(false) }
    var typeDefinitions by remember(typeDefinitionService) {
        mutableStateOf(emptyList<SchemaTypeDefinition>())
    }
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(
        configuration = mainNavConfiguration,
        MainHomeRoute,
    )
    LaunchedEffect(typeDefinitionService) {
        typeDefinitions = typeDefinitionService.listDefinitions()
    }
    // 原生底部导航仅在内层路由为首页时显示，进入条目详情与编辑后隐藏
    // 退出主界面时的隐藏由 AppRoot 与 RootHost 推送，不在此处推送，避免旧容器销毁覆盖新容器的状态
    val onHome = backStack.lastOrNull() is MainHomeRoute
    LaunchedEffect(onHome) {
        syncNativeTabBarVisible(onHome)
    }
    // 文件夹操作菜单中的重命名与删除，先关闭菜单再弹对应弹窗
    val startRename: (VaultItemUi) -> Unit = { folder ->
        folderActionsTarget = null
        folderNameTarget = FolderNameTarget.Rename(folder.id, folder.title)
    }
    val startDelete: (VaultItemUi) -> Unit = { folder ->
        folderActionsTarget = null
        pendingDeleteFolderId = folder.id
    }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        popTransitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        entryProvider = entryProvider<NavKey> {
            entry<MainHomeRoute> {
                Box(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        state = homeState,
                        onAddClick = { folderId -> addSheetFolderId = folderId },
                        onItemClick = { itemId -> backStack.add(DetailRoute(itemId)) },
                        onFolderActions = { folder -> folderActionsTarget = folder },
                        onItemsDelete = { itemIds ->
                            scope.launch {
                                itemIds.forEach { itemId -> itemService.deleteItem(itemId) }
                            }
                        },
                        onItemsFavoriteChange = { itemIds, favorite ->
                            scope.launch {
                                itemIds.forEach { itemId ->
                                    itemService.setFavorite(itemId, favorite)
                                }
                            }
                        },
                        onItemsReorder = { itemIds ->
                            scope.launch { itemService.reorderItems(itemIds) }
                        },
                        onSelectVault = onSelectVault,
                        onLock = onLock,
                        onManageVaults = onManageVaults,
                        fixedTabIndex = fixedTabIndex,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            entry<DetailRoute> { route ->
                val detail = rememberItemDetail(itemService, route.itemId)
                val schema = rememberSchemaDefinition(typeDefinitionService, detail?.item?.typeId)
                if (detail == null || schema == null) {
                    LoadingBox()
                } else {
                    ItemDetailScreen(
                        detail = detail,
                        schema = schema,
                        items = homeState.items,
                        onBack = { backStack.removeLastOrNull() },
                        onEdit = { backStack.add(EditorRoute(schema.typeId, route.itemId)) },
                        onToggleFavorite = { favorite ->
                            scope.launch {
                                itemService.setFavorite(route.itemId, favorite)
                            }
                        },
                        onDelete = {
                            scope.launch {
                                itemService.deleteItem(route.itemId)
                                backStack.removeLastOrNull()
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            entry<EditorRoute> { route ->
                // 内部类型不能被条目编辑器打开
                if (InternalTypeIds.isInternal(route.typeId)) {
                    LoadingBox()
                } else {
                    val schema = rememberSchemaDefinition(typeDefinitionService, route.typeId)
                    val detail = rememberItemDetail(itemService, route.itemId)
                    if (schema == null || (route.itemId != null && detail == null)) {
                        LoadingBox()
                    } else {
                        ItemEditorScreen(
                            schema = schema,
                            vaultName = homeState.vaultName,
                            referenceItems = homeState.items,
                            itemId = route.itemId,
                            initialTitle = detail?.item?.title.orEmpty(),
                            initialFields = detail?.fields
                                ?.associate { field -> field.fieldKey to field.value }
                                .orEmpty(),
                            folders = homeState.items.filter { item ->
                                item.typeId == InternalTypeIds.DIRECTORY
                            },
                            initialFolderId = detail?.item?.folderId ?: route.folderId,
                            onCancel = { backStack.removeLastOrNull() },
                            onSave = { title, fields, folderId ->
                                scope.launch {
                                    val now = currentTimeMillis()
                                    val saved = if (route.itemId == null) {
                                        itemService.createItem(
                                            vaultId = homeState.vaultId,
                                            typeId = route.typeId,
                                            title = title,
                                            fields = fields,
                                            now = now,
                                            folderId = folderId,
                                        )
                                    } else {
                                        itemService.updateItem(
                                            itemId = route.itemId,
                                            title = title,
                                            fields = fields,
                                            folderId = folderId,
                                            now = now,
                                        )
                                    }
                                    // 写入成功后才离开编辑页，失败时保留输入供重试
                                    if (saved) backStack.removeLastOrNull() else operationFailed = true
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        },
    )
    if (addSheetFolderId != null) {
        val targetFolderId = addSheetFolderId ?: 0L
        AddItemSheet(
            types = typeDefinitions,
            onDismiss = { addSheetFolderId = null },
            onSelectType = { typeId ->
                addSheetFolderId = null
                backStack.add(EditorRoute(typeId = typeId, folderId = targetFolderId))
            },
            onCreateFolder = {
                addSheetFolderId = null
                folderNameTarget = FolderNameTarget.Create(targetFolderId)
            },
        )
    }
    folderActionsTarget?.let { folder ->
        FolderActionSheet(
            folder = folder,
            onDismiss = { folderActionsTarget = null },
            onToggleFavorite = {
                folderActionsTarget = null
                scope.launch { itemService.setFavorite(folder.id, !folder.favorite) }
            },
            onRename = { startRename(folder) },
            onDelete = { startDelete(folder) },
        )
    }
    folderNameTarget?.let { target ->
        val isCreate = target is FolderNameTarget.Create
        FolderNameSheet(
            title = stringResource(
                if (isCreate) Res.string.vault_folder_create_title else Res.string.vault_folder_rename_title,
            ),
            confirmLabel = stringResource(
                if (isCreate) Res.string.vault_manage_action_create else Res.string.vault_manage_action_rename,
            ),
            initialName = (target as? FolderNameTarget.Rename)?.name.orEmpty(),
            onDismiss = { folderNameTarget = null },
            onConfirm = { name ->
                val now = currentTimeMillis()
                scope.launch {
                    val saved = when (target) {
                        is FolderNameTarget.Create -> itemService.createItem(
                            vaultId = homeState.vaultId,
                            typeId = InternalTypeIds.DIRECTORY,
                            title = name,
                            fields = emptyMap(),
                            now = now,
                            folderId = target.parentFolderId,
                        )

                        is FolderNameTarget.Rename -> {
                            val folder = homeState.items.firstOrNull { item -> item.id == target.folderId }
                            itemService.updateItem(
                                itemId = target.folderId,
                                title = name,
                                fields = emptyMap(),
                                folderId = folder?.folderId ?: 0L,
                                now = now,
                            )
                        }
                    }
                    // 写入成功后才关闭弹窗，失败时保留输入供重试
                    if (saved) folderNameTarget = null else operationFailed = true
                }
            },
        )
    }
    pendingDeleteFolderId?.let { folderId ->
        val folder = homeState.items.firstOrNull { item -> item.id == folderId }
        if (folder != null) {
            val subtreeIds = folderSubtreeIds(folderId, homeState.items)
            FolderDeleteDialog(
                folderName = folder.title,
                parentFolderId = folder.folderId,
                folders = homeState.items.filter { item ->
                    item.typeId == InternalTypeIds.DIRECTORY && item.id !in subtreeIds
                },
                onDismiss = { pendingDeleteFolderId = null },
                onConfirm = { targetFolderId, deleteContents ->
                    scope.launch {
                        val deleted = itemService.deleteFolder(folderId, targetFolderId, deleteContents)
                        if (deleted) pendingDeleteFolderId = null else operationFailed = true
                    }
                },
            )
        }
    }
    if (operationFailed) {
        AsterMessageDialog(
            title = stringResource(Res.string.vault_operation_failed_title),
            message = stringResource(Res.string.vault_operation_failed_message),
            confirmLabel = stringResource(Res.string.settings_dialog_confirm),
            onConfirm = { operationFailed = false },
        )
    }
}

// 文件夹及其全部子孙文件夹的标识，用于剔除不能作为移动目标的文件夹
internal fun folderSubtreeIds(folderId: Long, items: List<VaultItemUi>): Set<Long> {
    // 已收集的标识不再向下展开，文件夹层级异常成环时也能终止
    val result = mutableSetOf(folderId)
    var frontier = listOf(folderId)
    while (frontier.isNotEmpty()) {
        val children = items
            .filter { item -> item.folderId in frontier && item.id !in result }
            .map { item -> item.id }
        result += children
        frontier = children
    }
    return result
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun rememberSchemaDefinition(
    typeDefinitionService: TypeDefinitionService,
    typeId: String?,
): SchemaTypeDefinition? {
    var definition by remember(typeDefinitionService, typeId) {
        mutableStateOf<SchemaTypeDefinition?>(null)
    }
    LaunchedEffect(typeDefinitionService, typeId) {
        definition = typeId?.let { typeDefinitionService.getDefinition(it) }
    }
    return definition
}

@Composable
private fun rememberItemDetail(
    itemService: ItemService,
    itemId: Long?,
): ItemDetail? {
    var detail by remember(itemService, itemId) {
        mutableStateOf<ItemDetail?>(null)
    }
    LaunchedEffect(itemService, itemId) {
        if (itemId == null) {
            detail = null
        } else {
            itemService.observeItemDetail(itemId).collect { detail = it }
        }
    }
    return detail
}

package com.lovelycatv.aster.ui.page.main

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.ui.page.main.item.AddItemSheet
import com.lovelycatv.aster.ui.page.main.item.ItemDetailScreen
import com.lovelycatv.aster.ui.page.main.item.ItemEditorScreen
import com.lovelycatv.aster.ui.syncNativeTabBarVisible
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

private val mainNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(MainHomeRoute::class)
            subclass(DetailRoute::class)
            subclass(EditorRoute::class)
        }
    }
}

// 主界面自身的返回栈：四个子页面的容器与条目详情、条目编辑
@Composable
internal fun MainHost(
    homeState: VaultHomeUiState,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
    onSelectVault: (String) -> Unit,
    onLock: () -> Unit,
    onManageVaults: () -> Unit,
    modifier: Modifier = Modifier,
    fixedTabIndex: Int? = null,
) {
    var showAddSheet by remember { mutableStateOf(false) }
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
    val onHome = backStack.lastOrNull() is MainHomeRoute
    LaunchedEffect(onHome) {
        syncNativeTabBarVisible(onHome)
    }
    DisposableEffect(Unit) {
        onDispose { syncNativeTabBarVisible(false) }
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
                        onAddClick = { showAddSheet = true },
                        onItemClick = { itemId -> backStack.add(DetailRoute(itemId)) },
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
                    if (showAddSheet) {
                        AddItemSheet(
                            types = typeDefinitions,
                            onDismiss = { showAddSheet = false },
                            onSelectType = { typeId ->
                                showAddSheet = false
                                backStack.add(EditorRoute(typeId))
                            },
                        )
                    }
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
                        onCancel = { backStack.removeLastOrNull() },
                        onSave = { title, fields ->
                            scope.launch {
                                val now = currentTimeMillis()
                                if (route.itemId == null) {
                                    itemService.createItem(
                                        vaultId = homeState.vaultId,
                                        typeId = route.typeId,
                                        title = title,
                                        fields = fields,
                                        now = now,
                                    )
                                } else {
                                    itemService.updateItem(
                                        itemId = route.itemId,
                                        title = title,
                                        fields = fields,
                                        now = now,
                                    )
                                }
                                backStack.removeLastOrNull()
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        },
    )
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
    itemId: String?,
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

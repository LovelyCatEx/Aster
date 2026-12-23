package com.lovelycatv.aster.ui.page.root

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.lovelycatv.aster.crypto.SystemUnlockMethod
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.ui.page.main.MainHost
import com.lovelycatv.aster.ui.page.main.rememberVaultHomeState
import com.lovelycatv.aster.ui.page.unlock.VaultUnlockScreen
import com.lovelycatv.aster.ui.page.vaultmanage.VaultManageScreen
import com.lovelycatv.aster.ui.syncNativeTabBarVisible
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

private val rootNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(MainRoute::class)
            subclass(VaultManageRoute::class)
            subclass(VaultUnlockRoute::class)
        }
    }
}

// 应用根的返回栈：主界面、保险库管理页与切换未解锁库时的解锁页
@Composable
internal fun RootHost(
    vaultService: VaultService,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
    modifier: Modifier = Modifier,
    fixedTabIndex: Int? = null,
) {
    var selectedVaultId by remember { mutableStateOf<String?>(null) }
    val homeState = rememberVaultHomeState(
        vaultService = vaultService,
        itemService = itemService,
        typeDefinitionService = typeDefinitionService,
        selectedVaultId = selectedVaultId,
    )
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(
        configuration = rootNavConfiguration,
        MainRoute,
    )
    // 离开主界面根路由后隐藏底部导航，主界面内部路由由 MainHost 同步
    val inMainRoot = backStack.lastOrNull() is MainRoute
    LaunchedEffect(inMainRoot) {
        if (!inMainRoot) syncNativeTabBarVisible(false)
    }
    val selectVault: (String) -> Unit = { vaultId ->
        scope.launch {
            vaultService.selectVault(vaultId)
            selectedVaultId = vaultId
        }
    }
    // 待输入主密码后才能切换的目标库，已解锁的库直接切换，未解锁的库进入解锁页
    val switchVault: (Boolean, String) -> Unit = { fromManage, vaultId ->
        if (vaultService.isVaultUnlocked(vaultId)) {
            selectVault(vaultId)
            if (fromManage) backStack.removeLastOrNull()
        } else {
            backStack.add(VaultUnlockRoute(vaultId = vaultId, fromManage = fromManage))
        }
    }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        popTransitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        entryProvider = entryProvider<NavKey> {
            entry<MainRoute> {
                MainHost(
                    homeState = homeState,
                    itemService = itemService,
                    typeDefinitionService = typeDefinitionService,
                    onSelectVault = { vaultId -> switchVault(false, vaultId) },
                    onLock = { vaultService.lockVault(homeState.vaultId) },
                    onManageVaults = { backStack.add(VaultManageRoute) },
                    fixedTabIndex = fixedTabIndex,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            entry<VaultManageRoute> {
                VaultManageScreen(
                    vaults = homeState.vaults,
                    currentVaultId = homeState.vaultId,
                    onBack = { backStack.removeLastOrNull() },
                    onSelectVault = { vaultId -> switchVault(true, vaultId) },
                    onCreateVault = { name, password ->
                        vaultService.createVault(name, password, currentTimeMillis())
                    },
                    onRenameVault = { vaultId, name ->
                        vaultService.renameVault(vaultId, name, currentTimeMillis())
                    },
                    onChangeMasterPassword = { vaultId, oldPassword, newPassword ->
                        vaultService.changeMasterPassword(vaultId, oldPassword, newPassword, currentTimeMillis())
                    },
                    onDeleteVault = { vaultId, password ->
                        vaultService.deleteVault(vaultId, password)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            entry<VaultUnlockRoute> { route ->
                val vault = homeState.vaults.firstOrNull { vault -> vault.id == route.vaultId }
                var systemUnlockMethod by remember(route.vaultId) { mutableStateOf<SystemUnlockMethod?>(null) }
                LaunchedEffect(route.vaultId) {
                    systemUnlockMethod = vaultService.systemUnlockMethod(route.vaultId)
                }
                // 解锁成功后写回当前库偏好并退出解锁页，从管理页进入时一并退出管理页
                val completeSwitch: suspend () -> Unit = {
                    vaultService.selectVault(route.vaultId)
                    selectedVaultId = route.vaultId
                    backStack.removeLastOrNull()
                    if (route.fromManage) backStack.removeLastOrNull()
                }
                VaultUnlockScreen(
                    vaultName = vault?.name.orEmpty(),
                    systemUnlockMethod = systemUnlockMethod,
                    onUnlock = { password ->
                        val unlocked = vaultService.unlockVault(route.vaultId, password)
                        if (unlocked) completeSwitch()
                        unlocked
                    },
                    onSystemUnlock = {
                        val unlocked = vaultService.unlockVaultWithSystemKey(route.vaultId)
                        if (unlocked) completeSwitch()
                        unlocked
                    },
                    onCancel = { backStack.removeLastOrNull() },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    )
}

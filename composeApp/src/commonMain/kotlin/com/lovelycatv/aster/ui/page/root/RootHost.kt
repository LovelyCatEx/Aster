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
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_password_wrong
import com.lovelycatv.aster.resources.vault_unlock_action
import com.lovelycatv.aster.resources.vault_unlock_title
import com.lovelycatv.aster.ui.page.main.MainHost
import com.lovelycatv.aster.ui.page.main.rememberVaultHomeState
import com.lovelycatv.aster.ui.page.unlock.VaultPasswordDialog
import com.lovelycatv.aster.ui.page.vaultmanage.VaultManageScreen
import com.lovelycatv.aster.ui.syncNativeTabBarVisible
import com.lovelycatv.aster.util.Debouncer
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource

private val rootNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(MainRoute::class)
            subclass(VaultManageRoute::class)
        }
    }
}

// 应用根的返回栈：主界面与保险库管理页，切换保险库的主密码弹窗也挂在这一层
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
    // 待输入主密码后才能切换的目标库，已解锁的库直接切换
    var unlockTargetId by remember { mutableStateOf<String?>(null) }
    var unlockReturnsBack by remember { mutableStateOf(false) }
    var unlockError by remember { mutableStateOf<String?>(null) }
    val unlockDebouncer = remember { Debouncer() }
    val passwordWrongMessage = stringResource(Res.string.vault_password_wrong)
    val switchVault: (Boolean, String) -> Unit = { fromManage, vaultId ->
        if (vaultService.isVaultUnlocked(vaultId)) {
            selectVault(vaultId)
            if (fromManage) backStack.removeLastOrNull()
        } else {
            unlockTargetId = vaultId
            unlockReturnsBack = fromManage
            unlockError = null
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
        },
    )
    unlockTargetId?.let { vaultId ->
        VaultPasswordDialog(
            title = homeState.vaults.firstOrNull { vault -> vault.id == vaultId }?.name.orEmpty(),
            message = stringResource(Res.string.vault_unlock_title),
            confirmLabel = stringResource(Res.string.vault_unlock_action),
            error = unlockError,
            onDismiss = {
                unlockTargetId = null
                unlockError = null
            },
            onConfirm = { password ->
                if (unlockDebouncer.tryAcquire()) {
                    scope.launch {
                        if (vaultService.unlockVault(vaultId, password)) {
                            selectVault(vaultId)
                            if (unlockReturnsBack) backStack.removeLastOrNull()
                            unlockTargetId = null
                            unlockError = null
                        } else {
                            unlockError = passwordWrongMessage
                        }
                    }
                }
            },
        )
    }
}

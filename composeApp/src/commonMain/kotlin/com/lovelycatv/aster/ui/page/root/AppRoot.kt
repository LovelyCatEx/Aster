package com.lovelycatv.aster.ui.page.root

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lovelycatv.aster.crypto.SystemUnlockMethod
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.service.EnumDefinitionService
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.dsl.BuiltinTypeCatalog
import com.lovelycatv.aster.i18n.I18nCatalogs
import com.lovelycatv.aster.ui.page.onboarding.VaultOnboardingScreen
import com.lovelycatv.aster.ui.page.unlock.VaultUnlockScreen
import com.lovelycatv.aster.ui.syncNativeTabBarVisible
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.flow.collect
import org.koin.compose.koinInject

// 应用根：类型定义就绪与当前库解锁状态决定进入引导、解锁还是主界面
@Composable
internal fun AppRoot(
    modifier: Modifier = Modifier,
    fixedTabIndex: Int? = null,
) {
    val vaultService: VaultService = koinInject()
    val itemService: ItemService = koinInject()
    val typeDefinitionService: TypeDefinitionService = koinInject()
    val enumDefinitionService: EnumDefinitionService = koinInject()
    var definitionsReady by remember { mutableStateOf(false) }
    var currentVault by remember { mutableStateOf<VaultEntity?>(null) }
    var currentVaultResolved by remember { mutableStateOf(false) }
    var unlockedVaultIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(vaultService) {
        vaultService.observeCurrentVault().collect { entity ->
            currentVault = entity
            currentVaultResolved = true
        }
    }
    LaunchedEffect(vaultService) {
        vaultService.observeUnlockedVaultIds().collect { ids -> unlockedVaultIds = ids }
    }
    LaunchedEffect(typeDefinitionService, enumDefinitionService) {
        I18nCatalogs.preload()
        // 1. 先同步枚举定义，类型定义解析枚举引用时依赖它们
        enumDefinitionService.syncBuiltinDefinitions(BuiltinTypeCatalog.readAllEnums(), currentTimeMillis())

        // 2. 再同步类型定义并标记就绪
        typeDefinitionService.syncBuiltinDefinitions(BuiltinTypeCatalog.readAll(), currentTimeMillis())
        definitionsReady = true
    }
    // 底部导航只在进入保险库主页后显示，引导页与解锁页不显示；进入根导航后由 RootHost 按当前路由接管
    val rootVisible = definitionsReady && currentVaultResolved &&
        currentVault?.id?.let { vaultId -> vaultId in unlockedVaultIds } == true
    LaunchedEffect(rootVisible) {
        if (!rootVisible) syncNativeTabBarVisible(false)
    }
    Box(modifier = modifier.fillMaxSize()) {
        if (definitionsReady && currentVaultResolved) {
            val vault = currentVault
            if (vault == null) {
                // 无库时进入引导
                VaultOnboardingScreen(
                    onCreateVault = { name, password ->
                        vaultService.createVault(name, password, currentTimeMillis())
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (vault.id !in unlockedVaultIds) {
                // 当前库未解锁时进入解锁页
                var systemUnlockMethod by remember(vault.id) { mutableStateOf<SystemUnlockMethod?>(null) }
                LaunchedEffect(vault.id) {
                    systemUnlockMethod = vaultService.systemUnlockMethod(vault.id)
                }
                VaultUnlockScreen(
                    vaultName = vault.name,
                    systemUnlockMethod = systemUnlockMethod,
                    onUnlock = { password -> vaultService.unlockVault(vault.id, password) },
                    onSystemUnlock = { vaultService.unlockVaultWithSystemKey(vault.id) },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                // 解锁后进入主界面与保险库管理所在的根导航
                RootHost(
                    vaultService = vaultService,
                    itemService = itemService,
                    typeDefinitionService = typeDefinitionService,
                    fixedTabIndex = fixedTabIndex,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

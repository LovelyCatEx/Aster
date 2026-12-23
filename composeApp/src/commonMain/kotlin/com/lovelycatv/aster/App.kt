package com.lovelycatv.aster

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import com.lovelycatv.aster.crypto.SystemUnlockMethod
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.service.EnumDefinitionService
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.PreferenceService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.i18n.I18nCatalogs
import com.lovelycatv.aster.dsl.BuiltinTypeCatalog
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_tab_favorites
import com.lovelycatv.aster.resources.vault_tab_security
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.resources.vault_tab_vault
import com.lovelycatv.aster.ui.page.vault.VaultHost
import com.lovelycatv.aster.ui.page.vault.VaultOnboardingScreen
import com.lovelycatv.aster.ui.page.vault.VaultScreen
import com.lovelycatv.aster.ui.page.vault.VaultUnlockScreen
import com.lovelycatv.aster.ui.page.vault.previewVaultHomeState
import com.lovelycatv.aster.ui.rememberAppForeground
import com.lovelycatv.aster.ui.rememberNativeBottomInset
import com.lovelycatv.aster.ui.syncNativeTabBarVisible
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.syncNativeTabTitles
import com.lovelycatv.aster.ui.syncNativeTheme
import com.lovelycatv.aster.ui.theme.AppThemeMode
import com.lovelycatv.aster.ui.theme.AsterTheme
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject

@Composable
fun App(fixedTabIndex: Int? = null) {
    val vaultService: VaultService = koinInject()
    val itemService: ItemService = koinInject()
    val typeDefinitionService: TypeDefinitionService = koinInject()
    val enumDefinitionService: EnumDefinitionService = koinInject()
    val preferenceService: PreferenceService = koinInject()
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
        // 先同步枚举定义，类型定义解析枚举引用时依赖它们
        enumDefinitionService.syncBuiltinDefinitions(BuiltinTypeCatalog.readAllEnums(), currentTimeMillis())
        typeDefinitionService.syncBuiltinDefinitions(BuiltinTypeCatalog.readAll(), currentTimeMillis())
        definitionsReady = true
    }
    LaunchedEffect(preferenceService) {
        preferenceService.getString(AppLocale.PREFERENCE_KEY)?.let(AppLocale::apply)
        preferenceService.getString(AppThemeMode.PREFERENCE_KEY)?.let(AppThemeMode::apply)
        preferenceService.getString(AutoLockTimeout.PREFERENCE_KEY)?.let(AutoLockTimeout::apply)
    }
    LaunchedEffect(AppLocale.current) {
        // 把当前语言的底部导航标签同步给平台原生导航
        syncNativeTabTitles(
            listOf(
                getString(Res.string.vault_tab_vault),
                getString(Res.string.vault_tab_favorites),
                getString(Res.string.vault_tab_security),
                getString(Res.string.vault_tab_settings),
            ),
        )
    }
    // 底部导航只在进入保险库主页后显示，引导页与解锁页不显示
    val tabBarVisible = definitionsReady && currentVaultResolved &&
        currentVault?.id?.let { vaultId -> vaultId in unlockedVaultIds } == true
    LaunchedEffect(tabBarVisible) {
        syncNativeTabBarVisible(tabBarVisible)
    }
    val darkTheme = when (AppThemeMode.current) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        else -> isSystemInDarkTheme()
    }
    val foreground = rememberAppForeground()
    var backgroundedAt by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(foreground) {
        // 1. 退到后台或桌面窗口失焦时记录时刻，非「从不」时按计时锁定
        if (!foreground) {
            backgroundedAt = currentTimeMillis()
            val timeout = AutoLockTimeout.timeoutMillis() ?: return@LaunchedEffect
            if (timeout == 0L) {
                vaultService.lockAll()
            } else {
                delay(timeout)
                vaultService.lockAll()
            }
            return@LaunchedEffect
        }

        // 2. 回到前台时补判后台挂起期间经过的时长，避免系统暂停计时器导致未锁定
        val since = backgroundedAt ?: return@LaunchedEffect
        backgroundedAt = null
        val timeout = AutoLockTimeout.timeoutMillis() ?: return@LaunchedEffect
        if (currentTimeMillis() - since >= timeout) {
            vaultService.lockAll()
        }
    }
    AsterTheme(darkTheme = darkTheme) {
        val background = MaterialTheme.colorScheme.background
        val primary = MaterialTheme.colorScheme.primary
        val themeMode = AppThemeMode.current
        // 把主题同步给平台原生外壳（例如 iOS 原生底部栏与窗口底色）
        LaunchedEffect(darkTheme, themeMode, primary, background) {
            syncNativeTheme(
                isDark = darkTheme,
                themeMode = themeMode,
                primaryArgb = primary.toArgb().toLong() and 0xFFFFFFFFL,
                backgroundArgb = background.toArgb().toLong() and 0xFFFFFFFFL,
            )
        }
        val nativeBottomInset = rememberNativeBottomInset()
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = nativeBottomInset),
            ) {
                if (definitionsReady && currentVaultResolved) {
                    val vault = currentVault
                    if (vault == null) {
                        // 无库时进入引导，当前库未解锁时进入解锁页，解锁后进入主页
                        VaultOnboardingScreen(
                            onCreateVault = { name, password ->
                                vaultService.createVault(name, password, currentTimeMillis())
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else if (vault.id !in unlockedVaultIds) {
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
                        VaultHost(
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
    }
}

@Preview
@Composable
private fun AppPreview() {
    AsterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            VaultScreen(state = previewVaultHomeState, modifier = Modifier.fillMaxSize())
        }
    }
}

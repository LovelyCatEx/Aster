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
import com.lovelycatv.aster.db.service.PreferenceService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_tab_authenticator
import com.lovelycatv.aster.resources.vault_tab_generator
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.resources.vault_tab_tray
import com.lovelycatv.aster.resources.vault_tab_vault
import com.lovelycatv.aster.ui.page.main.BottomBarConfig
import com.lovelycatv.aster.ui.page.main.MainScreen
import com.lovelycatv.aster.ui.page.main.previewVaultHomeState
import com.lovelycatv.aster.ui.page.root.AppRoot
import com.lovelycatv.aster.ui.rememberAppForeground
import com.lovelycatv.aster.ui.rememberNativeBottomInset
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.syncNativeBottomBarStyle
import com.lovelycatv.aster.ui.syncNativeTabTitles
import com.lovelycatv.aster.ui.syncNativeTheme
import com.lovelycatv.aster.ui.theme.AppThemeMode
import com.lovelycatv.aster.ui.theme.AsterTheme
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject

@Composable
fun App(fixedTabIndex: Int? = null) {
    val vaultService: VaultService = koinInject()
    val preferenceService: PreferenceService = koinInject()
    LaunchedEffect(preferenceService) {
        preferenceService.getString(AppLocale.PREFERENCE_KEY)?.let(AppLocale::apply)
        preferenceService.getString(AppThemeMode.PREFERENCE_KEY)?.let(AppThemeMode::apply)
        preferenceService.getString(AutoLockTimeout.PREFERENCE_KEY)?.let(AutoLockTimeout::apply)
        // 先恢复样式再恢复收纳方式，平台原生样式会把收纳方式落回收纳箱
        preferenceService.getString(BottomBarConfig.STYLE_PREFERENCE_KEY)?.let(BottomBarConfig::applyStyle)
        preferenceService.getString(BottomBarConfig.TRAY_MODE_PREFERENCE_KEY)?.let(BottomBarConfig::applyTrayMode)
    }
    LaunchedEffect(AppLocale.current) {
        // 把当前语言的底部导航标签同步给平台原生导航，原生栏固定展示五项
        syncNativeTabTitles(
            listOf(
                getString(Res.string.vault_tab_vault),
                getString(Res.string.vault_tab_authenticator),
                getString(Res.string.vault_tab_tray),
                getString(Res.string.vault_tab_generator),
                getString(Res.string.vault_tab_settings),
            ),
        )
    }
    // 底部栏样式变化时通知平台外壳切换原生栏与单个 Compose 容器
    LaunchedEffect(BottomBarConfig.style) {
        syncNativeBottomBarStyle(BottomBarConfig.style)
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
                AppRoot(
                    fixedTabIndex = fixedTabIndex,
                    modifier = Modifier.fillMaxSize(),
                )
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
            MainScreen(state = previewVaultHomeState, modifier = Modifier.fillMaxSize())
        }
    }
}

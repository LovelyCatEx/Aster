package com.lovelycatv.aster.ui.page.main.settings

import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.ui.page.main.BottomBarConfig
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.theme.AppThemeMode

internal data class SettingsUiState(
    val profileName: String,
    val profileEmail: String,
    val vaultName: String,
    val itemCount: Int,
    val languageTag: String,
    val appearanceTag: String,
    val autoLockTag: String,
    val autofillSupported: Boolean,
    // 底部栏样式标识
    val bottomBarStyleTag: String,
    // 实际生效的收纳方式标识
    val trayModeTag: String,
    // 平台原生底部栏是否可选
    val nativeBarAvailable: Boolean,
    // 收纳方式是否被平台原生底部栏锁定
    val trayModeLocked: Boolean,
)

// 账户体系尚未建立，个人资料暂以示例数据展示
internal fun settingsUiState(
    vaultName: String,
    itemCount: Int,
    languageTag: String,
    appearanceTag: String,
    autoLockTag: String,
    autofillSupported: Boolean,
    bottomBarStyleTag: String = BottomBarConfig.style,
    trayModeTag: String = BottomBarConfig.effectiveTrayMode,
    nativeBarAvailable: Boolean = BottomBarConfig.nativeStyleAvailable,
    trayModeLocked: Boolean = BottomBarConfig.trayModeLocked,
): SettingsUiState = SettingsUiState(
    profileName = "Alex Morgan",
    profileEmail = "alex@example.com",
    vaultName = vaultName,
    itemCount = itemCount,
    languageTag = languageTag,
    appearanceTag = appearanceTag,
    autoLockTag = autoLockTag,
    autofillSupported = autofillSupported,
    bottomBarStyleTag = bottomBarStyleTag,
    trayModeTag = trayModeTag,
    nativeBarAvailable = nativeBarAvailable,
    trayModeLocked = trayModeLocked,
)

internal val previewSettingsState = settingsUiState(
    vaultName = "My vault",
    itemCount = 24,
    languageTag = AppLocale.ENGLISH,
    appearanceTag = AppThemeMode.SYSTEM,
    autoLockTag = AutoLockTimeout.FIVE_MINUTES,
    autofillSupported = true,
)

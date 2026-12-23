package com.lovelycatv.aster.ui.page.settings

import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.ui.theme.AppThemeMode

internal data class SettingsUiState(
    val profileName: String,
    val profileEmail: String,
    val vaultName: String,
    val itemCount: Int,
    val languageTag: String,
    val appearanceTag: String,
    val autofillSupported: Boolean,
)

// 账户体系尚未建立，个人资料暂以示例数据展示
internal fun settingsUiState(
    vaultName: String,
    itemCount: Int,
    languageTag: String,
    appearanceTag: String,
    autofillSupported: Boolean,
): SettingsUiState = SettingsUiState(
    profileName = "Alex Morgan",
    profileEmail = "alex@example.com",
    vaultName = vaultName,
    itemCount = itemCount,
    languageTag = languageTag,
    appearanceTag = appearanceTag,
    autofillSupported = autofillSupported,
)

internal val previewSettingsState = settingsUiState(
    vaultName = "My vault",
    itemCount = 24,
    languageTag = AppLocale.ENGLISH,
    appearanceTag = AppThemeMode.SYSTEM,
    autofillSupported = true,
)

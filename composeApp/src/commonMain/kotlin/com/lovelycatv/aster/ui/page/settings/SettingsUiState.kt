package com.lovelycatv.aster.ui.page.settings

import com.lovelycatv.aster.i18n.AppLocale

internal data class SettingsUiState(
    val profileName: String,
    val profileEmail: String,
    val itemCount: Int,
    val languageTag: String,
)

// 账户体系尚未建立，个人资料暂以示例数据展示
internal fun settingsUiState(itemCount: Int, languageTag: String): SettingsUiState = SettingsUiState(
    profileName = "Alex Morgan",
    profileEmail = "alex@example.com",
    itemCount = itemCount,
    languageTag = languageTag,
)

internal val previewSettingsState = settingsUiState(
    itemCount = 24,
    languageTag = AppLocale.ENGLISH,
)

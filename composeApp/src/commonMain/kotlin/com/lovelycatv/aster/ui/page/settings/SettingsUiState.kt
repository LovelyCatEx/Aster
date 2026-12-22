package com.lovelycatv.aster.ui.page.settings

internal data class SettingsUiState(
    val profileName: String,
    val profileEmail: String,
    val itemCount: Int,
)

// 账户体系尚未建立，个人资料暂以示例数据展示
internal fun settingsUiState(itemCount: Int): SettingsUiState = SettingsUiState(
    profileName = "Alex Morgan",
    profileEmail = "alex@example.com",
    itemCount = itemCount,
)

internal val previewSettingsState = settingsUiState(itemCount = 24)

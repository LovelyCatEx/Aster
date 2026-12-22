package com.lovelycatv.aster.ui.page.vault

internal data class VaultCategoryUi(
    val label: String,
    val count: Int,
    val selected: Boolean = false,
)

internal data class VaultItemUi(
    val title: String,
    val subtitle: String,
    val otpCode: String? = null,
    val otpSeconds: String? = null,
)

internal data class VaultHomeUiState(
    val vaultId: String,
    val vaultName: String,
    val totalCount: Int,
    val categories: List<VaultCategoryUi>,
    val items: List<VaultItemUi>,
)

// 仅供 @Preview 使用，运行期状态由 Room 数据生成
internal val previewVaultHomeState = VaultHomeUiState(
    vaultId = "vault_default",
    vaultName = "My vault",
    totalCount = 24,
    categories = listOf(
        VaultCategoryUi("All", 24, selected = true),
        VaultCategoryUi("Logins", 12),
        VaultCategoryUi("Codes", 6),
        VaultCategoryUi("Cards", 4),
    ),
    items = listOf(
        VaultItemUi(
            title = "Personal email",
            subtitle = "alex@example.com",
        ),
        VaultItemUi(
            title = "Work account",
            subtitle = "One-time password",
            otpCode = "482 196",
            otpSeconds = "18s",
        ),
        VaultItemUi(
            title = "Everyday card",
            subtitle = "Visa  ••••  4829",
        ),
        VaultItemUi(
            title = "Recovery codes",
            subtitle = "Secure note · 8 backup codes",
        ),
    ),
)

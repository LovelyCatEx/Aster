package com.lovelycatv.aster.ui.page.vault

import com.lovelycatv.aster.dsl.BuiltinTypeIds

internal data class VaultCategoryUi(
    val label: String,
    val count: Int,
    val typeId: String?,
)

// 由界面层解析后的文案，mapper 不依赖 Compose 资源
internal data class VaultHomeTexts(
    val categoryAll: String,
    val oneTimePassword: String,
    val networkUnionPay: String,
    val networkOther: String,
)

internal data class VaultItemUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val typeId: String,
    val icon: String? = null,
    val favorite: Boolean = false,
    val otpCode: String? = null,
    val otpSeconds: String? = null,
)

internal data class VaultSummaryUi(
    // 保险库标识
    val id: String,
    // 保险库名称
    val name: String,
    // 保险库内的条目数
    val itemCount: Int,
)

internal data class VaultHomeUiState(
    val vaultId: String,
    val vaultName: String,
    val totalCount: Int,
    val categories: List<VaultCategoryUi>,
    val items: List<VaultItemUi>,
    val vaults: List<VaultSummaryUi> = emptyList(),
)

// 按位数中分便于读数，复制仍取原始数字
internal fun formatOtpCode(code: String): String =
    code.chunked((code.length + 1) / 2).joinToString(" ")

// 仅供 @Preview 使用，运行期状态由 Room 数据生成
internal val previewVaultHomeState = VaultHomeUiState(
    vaultId = "vault_default",
    vaultName = "My vault",
    totalCount = 24,
    categories = listOf(
        VaultCategoryUi("All", 24, typeId = null),
        VaultCategoryUi("登录凭证", 12, typeId = BuiltinTypeIds.LOGIN),
        VaultCategoryUi("验证器", 6, typeId = BuiltinTypeIds.TOTP),
        VaultCategoryUi("银行卡", 4, typeId = BuiltinTypeIds.BANK_CARD),
        VaultCategoryUi("安全笔记", 2, typeId = BuiltinTypeIds.NOTE),
        VaultCategoryUi("身份信息", 0, typeId = BuiltinTypeIds.IDENTITY),
    ),
    items = listOf(
        VaultItemUi(
            id = "item-login",
            title = "Personal email",
            subtitle = "alex@example.com",
            typeId = BuiltinTypeIds.LOGIN,
            icon = "key",
        ),
        VaultItemUi(
            id = "item-totp",
            title = "Work account",
            subtitle = "One-time password",
            typeId = BuiltinTypeIds.TOTP,
            icon = "clock",
            otpCode = "482 196",
            otpSeconds = "18s",
        ),
        VaultItemUi(
            id = "item-card",
            title = "Everyday card",
            subtitle = "Visa  ••••  4829",
            typeId = BuiltinTypeIds.BANK_CARD,
            icon = "card",
            favorite = true,
        ),
        VaultItemUi(
            id = "item-note",
            title = "Recovery codes",
            subtitle = "Secure note · 8 backup codes",
            typeId = BuiltinTypeIds.NOTE,
            icon = "note",
        ),
    ),
    vaults = listOf(
        VaultSummaryUi(id = "vault_default", name = "My vault", itemCount = 24),
        VaultSummaryUi(id = "vault_work", name = "Work", itemCount = 8),
    ),
)

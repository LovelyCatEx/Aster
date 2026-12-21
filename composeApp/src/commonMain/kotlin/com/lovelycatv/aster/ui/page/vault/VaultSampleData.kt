package com.lovelycatv.aster.ui.page.vault

internal data class VaultCategorySample(
    val label: String,
    val count: String,
    val selected: Boolean = false,
)

internal val sampleItems = listOf(
    VaultItemPreview(
        title = "Personal email",
        subtitle = "alex@example.com",
    ),
    VaultItemPreview(
        title = "Work account",
        subtitle = "One-time password",
        otpCode = "482 196",
        otpSeconds = "18s",
    ),
    VaultItemPreview(
        title = "Everyday card",
        subtitle = "Visa  ••••  4829",
    ),
    VaultItemPreview(
        title = "Recovery codes",
        subtitle = "Secure note · 8 backup codes",
    ),
)

internal val sampleCategories = listOf(
    VaultCategorySample("All", "24", selected = true),
    VaultCategorySample("Logins", "12"),
    VaultCategorySample("Codes", "6"),
    VaultCategorySample("Cards", "4"),
)

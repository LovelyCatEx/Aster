package com.lovelycatv.aster.ui.page.vault

internal data class VaultItemPreview(
    val title: String,
    val subtitle: String,
    val otpCode: String? = null,
    val otpSeconds: String? = null,
)

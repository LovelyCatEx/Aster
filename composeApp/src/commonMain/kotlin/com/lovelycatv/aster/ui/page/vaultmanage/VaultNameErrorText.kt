package com.lovelycatv.aster.ui.page.vaultmanage

import androidx.compose.runtime.Composable
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_manage_name_blank
import com.lovelycatv.aster.resources.vault_manage_name_duplicate
import org.jetbrains.compose.resources.stringResource

// 保险库名称校验结果对应的提示文案，无需提示时返回 null
@Composable
internal fun VaultNameErrorText(error: VaultCreationResult?): String? = when (error) {
    VaultCreationResult.BlankName -> stringResource(Res.string.vault_manage_name_blank)
    VaultCreationResult.DuplicateName -> stringResource(Res.string.vault_manage_name_duplicate)
    else -> null
}

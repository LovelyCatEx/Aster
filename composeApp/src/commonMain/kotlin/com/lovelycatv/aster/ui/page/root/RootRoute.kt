package com.lovelycatv.aster.ui.page.root

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object MainRoute : NavKey

@Serializable
internal data object VaultManageRoute : NavKey

// 切换到未解锁的库时的解锁页，fromManage 表示由保险库管理页进入，解锁后一并退出管理页
@Serializable
internal data class VaultUnlockRoute(
    val vaultId: String,
    val fromManage: Boolean,
) : NavKey

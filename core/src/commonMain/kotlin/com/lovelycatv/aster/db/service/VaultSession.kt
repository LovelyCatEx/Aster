package com.lovelycatv.aster.db.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 内存会话：持有已解锁保险库的数据密钥。
 *
 * 密钥只存在于进程内存，锁定或删除库时清零。
 */
class VaultSession {
    private val dataKeys = MutableStateFlow<Map<String, ByteArray>>(emptyMap())
    private val unlockedIds = MutableStateFlow<Set<String>>(emptySet())

    /** 已解锁保险库标识集合。 */
    val unlockedVaultIds: StateFlow<Set<String>> = unlockedIds.asStateFlow()

    /** 记录 [vaultId] 的数据密钥并标记为已解锁。 */
    fun unlock(vaultId: String, dataKey: ByteArray) {
        dataKeys.update { current -> current + (vaultId to dataKey) }
        unlockedIds.value = dataKeys.value.keys
    }

    /** 清除 [vaultId] 的数据密钥并清空其内容。 */
    fun lock(vaultId: String) {
        dataKeys.value[vaultId]?.fill(0)
        dataKeys.update { current -> current - vaultId }
        unlockedIds.value = dataKeys.value.keys
    }

    /** 清除全部数据密钥，离开会话时调用。 */
    fun lockAll() {
        dataKeys.value.values.forEach { key -> key.fill(0) }
        dataKeys.value = emptyMap()
        unlockedIds.value = emptySet()
    }

    /** 返回 [vaultId] 的数据密钥，未解锁时返回 null。 */
    fun dataKey(vaultId: String): ByteArray? = dataKeys.value[vaultId]
}

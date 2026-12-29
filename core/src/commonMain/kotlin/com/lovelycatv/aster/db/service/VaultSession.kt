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
    private val dataKeys = MutableStateFlow<Map<Long, ByteArray>>(emptyMap())
    private val unlockedIds = MutableStateFlow<Set<Long>>(emptySet())

    /** 已解锁保险库标识集合。 */
    val unlockedVaultIds: StateFlow<Set<Long>> = unlockedIds.asStateFlow()

    /** 记录 [vaultId] 的数据密钥并标记为已解锁，已有的旧密钥先清零。 */
    fun unlock(vaultId: Long, dataKey: ByteArray) {
        dataKeys.update { current ->
            // 传入同一实例时不清理，避免把新密钥一并清零
            current[vaultId]?.takeIf { existing -> existing !== dataKey }?.fill(0)
            current + (vaultId to dataKey)
        }
        unlockedIds.value = dataKeys.value.keys
    }

    /** 清除 [vaultId] 的数据密钥并清空其内容。 */
    fun lock(vaultId: Long) {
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
    fun dataKey(vaultId: Long): ByteArray? = dataKeys.value[vaultId]
}

package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.PreferenceEntity
import com.lovelycatv.aster.db.entity.VaultEntity
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

/** 保险库数据服务：当前库选择、新建、重命名与级联删除。 */
class VaultService(private val database: AsterDatabase) {
    private val vaultDao = database.vaultDao()
    private val itemDao = database.itemDao()
    private val itemFieldDao = database.itemFieldDao()
    private val preferenceDao = database.preferenceDao()

    suspend fun listVaults(): List<VaultEntity> = vaultDao.all()

    fun observeVaults(): Flow<List<VaultEntity>> = vaultDao.observeAll()

    suspend fun currentVault(): VaultEntity? {
        // 1. 读取偏好中的当前库标识，指向已删除的库时视为无效
        val selectedId = preferenceDao.find(SELECTED_VAULT_KEY)?.itemValue
        val selected = selectedId?.let { vaultId -> vaultDao.findById(vaultId) }
        if (selected != null) return selected

        // 2. 当前库无效时回落到最早创建的库，没有任何库时返回 null
        val fallback = vaultDao.all().firstOrNull() ?: return null

        // 3. 把回落结果写回偏好，后续读取不再重复判定
        preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = fallback.id))
        return fallback
    }

    suspend fun selectVault(vaultId: String) {
        // 1. 目标库不存在时忽略选择，保持当前库不变
        if (vaultDao.findById(vaultId) == null) return

        // 2. 写入偏好
        preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = vaultId))
    }

    suspend fun createVault(name: String, now: Long): VaultCreationResult {
        // 1. 名称去空格后校验非空且不与已有库重名
        val trimmed = name.trim()
        if (trimmed.isBlank()) return VaultCreationResult.BlankName
        if (vaultDao.all().any { vault -> vault.name == trimmed }) return VaultCreationResult.DuplicateName

        // 2. 写入新库并返回结果
        val vault = VaultEntity(
            id = newVaultId(now),
            name = trimmed,
            createdAt = now,
            updatedAt = now,
        )
        vaultDao.insert(vault)
        return VaultCreationResult.Created(vault)
    }

    suspend fun renameVault(vaultId: String, name: String, now: Long): VaultCreationResult {
        // 1. 名称去空格后校验非空、目标存在且不与其它库重名
        val trimmed = name.trim()
        if (trimmed.isBlank()) return VaultCreationResult.BlankName
        val vault = vaultDao.findById(vaultId) ?: return VaultCreationResult.NotFound
        if (vaultDao.all().any { other -> other.id != vaultId && other.name == trimmed }) {
            return VaultCreationResult.DuplicateName
        }

        // 2. 仅名称与更新时间变化
        vaultDao.updateName(vaultId = vaultId, name = trimmed, updatedAt = now)
        return VaultCreationResult.Renamed(vault.copy(name = trimmed, updatedAt = now))
    }

    suspend fun deleteVault(vaultId: String): VaultCreationResult {
        // 1. 目标不存在时返回未找到
        val all = vaultDao.all()
        if (all.none { vault -> vault.id == vaultId }) return VaultCreationResult.NotFound

        // 2. 逐表删除该库的字段、条目与库本身
        val itemIds = itemDao.allByVault(vaultId).map(ItemEntity::id)
        if (itemIds.isNotEmpty()) {
            itemFieldDao.deleteByItemIds(itemIds)
        }
        itemDao.deleteByVault(vaultId)
        vaultDao.deleteById(vaultId)

        // 3. 删除的是当前库时把选中项回落到剩余库中最早创建的一个，没有剩余库时结果为 null
        val fallback = all.filter { vault -> vault.id != vaultId }.minByOrNull { vault -> vault.createdAt }
        val selectedId = preferenceDao.find(SELECTED_VAULT_KEY)?.itemValue
        if (fallback != null && (selectedId == vaultId || selectedId == null)) {
            preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = fallback.id))
        }
        return VaultCreationResult.Deleted(fallback?.id)
    }

    suspend fun itemCount(vaultId: String): Int = itemDao.countByVault(vaultId)

    private fun newVaultId(now: Long): String =
        "vault-$now-${Random.nextLong().toULong().toString(16)}"

    companion object {
        const val SELECTED_VAULT_KEY = "selected_vault_id"
    }
}

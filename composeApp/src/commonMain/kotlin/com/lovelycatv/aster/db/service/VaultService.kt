package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.dao.VaultDao
import com.lovelycatv.aster.db.entity.VaultEntity

class VaultService(private val vaultDao: VaultDao) {
    suspend fun listVaults(): List<VaultEntity> = vaultDao.all()

    suspend fun ensureDefaultVault(now: Long): VaultEntity {
        val existing = vaultDao.all()
        if (existing.isNotEmpty()) return existing.first()
        val vault = VaultEntity(
            id = DEFAULT_VAULT_ID,
            name = DEFAULT_VAULT_NAME,
            createdAt = now,
            updatedAt = now,
        )
        vaultDao.insert(vault)
        return vault
    }

    companion object {
        const val DEFAULT_VAULT_ID = "vault_default"
        const val DEFAULT_VAULT_NAME = "默认保险库"
    }
}

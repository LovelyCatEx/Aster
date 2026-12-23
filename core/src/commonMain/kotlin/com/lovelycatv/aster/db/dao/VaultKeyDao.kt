package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.VaultKeyEntity
import com.lovelycatv.aster.db.entity.VaultKeyWrapperType

@Dao
interface VaultKeyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vaultKey: VaultKeyEntity)

    @Query("SELECT * FROM vault_key WHERE vault_id = :vaultId AND wrapper_type = :wrapperType")
    suspend fun find(vaultId: String, wrapperType: VaultKeyWrapperType): VaultKeyEntity?

    @Query("UPDATE vault_key SET payload = :payload, updated_at = :updatedAt WHERE vault_id = :vaultId AND wrapper_type = :wrapperType")
    suspend fun updatePayload(vaultId: String, wrapperType: VaultKeyWrapperType, payload: String, updatedAt: Long)

    @Query("DELETE FROM vault_key WHERE vault_id = :vaultId")
    suspend fun deleteByVault(vaultId: String)
}

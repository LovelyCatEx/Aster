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
    suspend fun insert(vaultKey: VaultKeyEntity): Long

    @Query("SELECT * FROM vault_key WHERE vault_id = :vaultId AND wrapper_type = :wrapperType")
    suspend fun find(vaultId: Long, wrapperType: VaultKeyWrapperType): VaultKeyEntity?

    @Query(
        "UPDATE vault_key SET iterations = :iterations, salt = :salt, iv = :iv, " +
            "ciphertext = :ciphertext, mac = :mac, updated_at = :updatedAt " +
            "WHERE vault_id = :vaultId AND wrapper_type = :wrapperType",
    )
    suspend fun updateWrapper(
        vaultId: Long,
        wrapperType: VaultKeyWrapperType,
        iterations: Int?,
        salt: String?,
        iv: String,
        ciphertext: String,
        mac: String?,
        updatedAt: Long,
    )

    @Query("DELETE FROM vault_key WHERE vault_id = :vaultId AND wrapper_type = :wrapperType")
    suspend fun deleteWrapper(vaultId: Long, wrapperType: VaultKeyWrapperType)

    @Query("DELETE FROM vault_key WHERE vault_id = :vaultId")
    suspend fun deleteByVault(vaultId: Long)
}

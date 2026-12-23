package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.VaultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vault: VaultEntity)

    @Query("SELECT * FROM vault ORDER BY created_at")
    suspend fun all(): List<VaultEntity>

    @Query("SELECT * FROM vault ORDER BY created_at")
    fun observeAll(): Flow<List<VaultEntity>>

    @Query("SELECT * FROM vault WHERE id = :vaultId")
    suspend fun findById(vaultId: String): VaultEntity?

    @Query("UPDATE vault SET name = :name, updated_at = :updatedAt WHERE id = :vaultId")
    suspend fun updateName(vaultId: String, name: String, updatedAt: Long)

    @Query("DELETE FROM vault WHERE id = :vaultId")
    suspend fun deleteById(vaultId: String)
}

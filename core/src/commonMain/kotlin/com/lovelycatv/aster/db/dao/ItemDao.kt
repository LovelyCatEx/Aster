package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemEntity)

    @Query("SELECT * FROM item WHERE vault_id = :vaultId ORDER BY sort_order ASC, updated_at DESC")
    fun observeByVault(vaultId: String): Flow<List<ItemEntity>>

    @Query("SELECT * FROM item WHERE id = :itemId")
    fun observeById(itemId: String): Flow<ItemEntity?>

    @Query("SELECT * FROM item WHERE id = :itemId")
    suspend fun findById(itemId: String): ItemEntity?

    @Query("UPDATE item SET title = :title, updated_at = :updatedAt WHERE id = :itemId")
    suspend fun updateTitle(itemId: String, title: String, updatedAt: Long)

    @Query("UPDATE item SET favorite = :favorite WHERE id = :itemId")
    suspend fun updateFavorite(itemId: String, favorite: Boolean)

    @Query("UPDATE item SET sort_order = :sortOrder WHERE id = :itemId")
    suspend fun updateSortOrder(itemId: String, sortOrder: Long)

    @Query("SELECT MIN(sort_order) FROM item WHERE vault_id = :vaultId")
    suspend fun minSortOrder(vaultId: String): Long?

    @Query("DELETE FROM item WHERE id = :itemId")
    suspend fun deleteById(itemId: String)

    @Query("SELECT * FROM item WHERE vault_id = :vaultId")
    suspend fun allByVault(vaultId: String): List<ItemEntity>

    @Query("SELECT COUNT(*) FROM item WHERE vault_id = :vaultId")
    suspend fun countByVault(vaultId: String): Int

    @Query("DELETE FROM item WHERE vault_id = :vaultId")
    suspend fun deleteByVault(vaultId: String)
}

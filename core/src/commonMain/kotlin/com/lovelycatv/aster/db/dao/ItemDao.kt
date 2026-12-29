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
    suspend fun insert(item: ItemEntity): Long

    @Query("SELECT * FROM item WHERE vault_id = :vaultId ORDER BY sort_order ASC, updated_at DESC")
    fun observeByVault(vaultId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM item WHERE id = :itemId")
    fun observeById(itemId: Long): Flow<ItemEntity?>

    @Query("SELECT * FROM item WHERE id = :itemId")
    suspend fun findById(itemId: Long): ItemEntity?

    @Query(
        "UPDATE item SET title_iv = :titleIv, title_ciphertext = :titleCiphertext, title_mac = :titleMac, " +
            "type_version = :typeVersion, folder_id = :folderId, updated_at = :updatedAt WHERE id = :itemId",
    )
    suspend fun updateContent(
        itemId: Long,
        titleIv: String,
        titleCiphertext: String,
        titleMac: String,
        typeVersion: Int,
        folderId: Long,
        updatedAt: Long,
    )

    @Query("UPDATE item SET folder_id = :folderId WHERE folder_id = :fromFolderId")
    suspend fun moveFolderChildren(fromFolderId: Long, folderId: Long)

    @Query("UPDATE item SET folder_id = :folderId WHERE id = :itemId")
    suspend fun updateFolder(itemId: Long, folderId: Long)

    @Query("UPDATE item SET favorite = :favorite WHERE id = :itemId")
    suspend fun updateFavorite(itemId: Long, favorite: Boolean)

    @Query("UPDATE item SET sort_order = :sortOrder WHERE id = :itemId")
    suspend fun updateSortOrder(itemId: Long, sortOrder: Long)

    @Query("SELECT MIN(sort_order) FROM item WHERE vault_id = :vaultId")
    suspend fun minSortOrder(vaultId: Long): Long?

    @Query("DELETE FROM item WHERE id = :itemId")
    suspend fun deleteById(itemId: Long)

    @Query("SELECT * FROM item WHERE vault_id = :vaultId")
    suspend fun allByVault(vaultId: Long): List<ItemEntity>

    @Query("SELECT COUNT(*) FROM item WHERE vault_id = :vaultId")
    suspend fun countByVault(vaultId: Long): Int

    @Query("DELETE FROM item WHERE vault_id = :vaultId")
    suspend fun deleteByVault(vaultId: Long)
}

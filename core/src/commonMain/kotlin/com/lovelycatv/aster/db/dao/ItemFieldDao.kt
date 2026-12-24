package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemFieldDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fields: List<ItemFieldEntity>)

    @Query("SELECT * FROM item_field WHERE item_id IN (:itemIds)")
    fun observeByItemIds(itemIds: List<String>): Flow<List<ItemFieldEntity>>

    @Query("SELECT * FROM item_field WHERE item_id IN (:itemIds)")
    suspend fun allByItemIds(itemIds: List<String>): List<ItemFieldEntity>

    @Query("SELECT * FROM item_field WHERE item_id = :itemId")
    fun observeByItemId(itemId: String): Flow<List<ItemFieldEntity>>

    @Query("DELETE FROM item_field WHERE item_id = :itemId")
    suspend fun deleteByItemId(itemId: String)

    @Query("DELETE FROM item_field WHERE item_id IN (:itemIds)")
    suspend fun deleteByItemIds(itemIds: List<String>)
}

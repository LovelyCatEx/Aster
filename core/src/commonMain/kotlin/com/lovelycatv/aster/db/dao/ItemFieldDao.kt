package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Dao
interface ItemFieldDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fields: List<ItemFieldEntity>)

    // 单条 SQL 的绑定变量数量有上限，条目较多的库按批查询与删除

    fun observeByItemIds(itemIds: List<Long>): Flow<List<ItemFieldEntity>> =
        combine(itemIds.chunked(CHUNK_SIZE).map { chunk -> observeChunk(chunk) }) { parts ->
            parts.toList().flatten()
        }

    suspend fun allByItemIds(itemIds: List<Long>): List<ItemFieldEntity> =
        itemIds.chunked(CHUNK_SIZE).flatMap { chunk -> allChunk(chunk) }

    suspend fun deleteByItemIds(itemIds: List<Long>) {
        itemIds.chunked(CHUNK_SIZE).forEach { chunk -> deleteChunk(chunk) }
    }

    @Query("SELECT * FROM item_field WHERE item_id IN (:itemIds)")
    fun observeChunk(itemIds: List<Long>): Flow<List<ItemFieldEntity>>

    @Query("SELECT * FROM item_field WHERE item_id IN (:itemIds)")
    suspend fun allChunk(itemIds: List<Long>): List<ItemFieldEntity>

    @Query("DELETE FROM item_field WHERE item_id IN (:itemIds)")
    suspend fun deleteChunk(itemIds: List<Long>)

    @Query("SELECT * FROM item_field WHERE item_id = :itemId")
    fun observeByItemId(itemId: Long): Flow<List<ItemFieldEntity>>

    @Query("DELETE FROM item_field WHERE item_id = :itemId")
    suspend fun deleteByItemId(itemId: Long)

    companion object {
        // 旧版 SQLite 的绑定变量上限为 999，取更小的批量以兼容各平台
        const val CHUNK_SIZE = 500
    }
}

package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.PreferenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(preference: PreferenceEntity)

    @Query("SELECT * FROM preference WHERE item_key = :key")
    suspend fun find(key: String): PreferenceEntity?

    @Query("SELECT item_value FROM preference WHERE item_key = :key")
    fun observeValue(key: String): Flow<String?>
}

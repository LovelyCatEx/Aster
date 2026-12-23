package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.EnumDefinitionEntity

@Dao
interface EnumDefinitionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(definition: EnumDefinitionEntity)

    @Query("SELECT * FROM enum_definition WHERE id = :id LIMIT 1")
    suspend fun byId(id: String): EnumDefinitionEntity?

    @Query("SELECT * FROM enum_definition ORDER BY id")
    suspend fun all(): List<EnumDefinitionEntity>
}

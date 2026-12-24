package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.EnumDefinitionEntity

@Dao
interface EnumDefinitionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(definition: EnumDefinitionEntity): Long

    @Query("SELECT * FROM enum_definition WHERE enum_id = :enumId LIMIT 1")
    suspend fun byEnumId(enumId: String): EnumDefinitionEntity?

    @Query("SELECT * FROM enum_definition ORDER BY enum_id")
    suspend fun all(): List<EnumDefinitionEntity>
}

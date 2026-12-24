package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity

@Dao
interface TypeDefinitionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(definition: TypeDefinitionEntity): Long

    @Query("SELECT * FROM type_definition WHERE type_id = :typeId LIMIT 1")
    suspend fun byTypeId(typeId: String): TypeDefinitionEntity?

    @Query("SELECT * FROM type_definition ORDER BY type_id")
    suspend fun all(): List<TypeDefinitionEntity>
}

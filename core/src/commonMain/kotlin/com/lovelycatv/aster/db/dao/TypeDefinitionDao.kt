package com.lovelycatv.aster.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity

@Dao
interface TypeDefinitionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(definition: TypeDefinitionEntity)

    @Query("SELECT * FROM type_definition WHERE id = :id LIMIT 1")
    suspend fun byId(id: String): TypeDefinitionEntity?

    @Query("SELECT * FROM type_definition ORDER BY id")
    suspend fun all(): List<TypeDefinitionEntity>
}

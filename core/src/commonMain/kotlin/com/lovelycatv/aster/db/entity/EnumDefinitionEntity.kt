package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enum_definition")
data class EnumDefinitionEntity(
    @PrimaryKey val id: String,
    val version: Int,
    val dsl: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

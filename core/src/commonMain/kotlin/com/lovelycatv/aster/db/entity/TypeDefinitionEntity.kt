package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "type_definition",
    indices = [
        Index(value = ["type_id"], unique = true),
    ],
)
data class TypeDefinitionEntity(
    // 主键，自增
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // 类型标识，对应 DSL 中的 typeId，例如 aster.login
    @ColumnInfo(name = "type_id")
    val typeId: String,
    // 定义版本号
    val version: Int,
    // DSL 原文
    val dsl: String,
    // 创建时间，毫秒时间戳
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    // 更新时间，毫秒时间戳
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "enum_definition",
    indices = [
        Index(value = ["enum_id"], unique = true),
    ],
)
data class EnumDefinitionEntity(
    // 主键，自增
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // 枚举标识，对应 DSL 中的 enumId，例如 CARD_NETWORK
    @ColumnInfo(name = "enum_id")
    val enumId: String,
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

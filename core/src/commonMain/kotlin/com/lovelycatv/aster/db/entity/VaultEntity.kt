package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault")
data class VaultEntity(
    // 主键，自增
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // 保险库名称
    val name: String,
    // 创建时间，毫秒时间戳
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    // 最近更新时间，毫秒时间戳
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

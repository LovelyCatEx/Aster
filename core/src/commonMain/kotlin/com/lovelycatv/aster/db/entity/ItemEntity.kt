package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "item",
    indices = [
        Index(value = ["vault_id"]),
        Index(value = ["type_id"]),
    ],
)
data class ItemEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "vault_id") val vaultId: String,
    @ColumnInfo(name = "type_id") val typeId: String,
    val title: String,
    @ColumnInfo(name = "favorite") val favorite: Boolean = false,
    @ColumnInfo(name = "sort_order", defaultValue = "0") val sortOrder: Long = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

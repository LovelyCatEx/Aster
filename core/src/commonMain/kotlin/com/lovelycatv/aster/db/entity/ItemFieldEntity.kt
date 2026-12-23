package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "item_field",
    indices = [
        Index(value = ["item_id"]),
        Index(
            value = ["item_id", "group_key", "group_index", "field_key"],
            unique = true,
        ),
    ],
)
data class ItemFieldEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "item_id") val itemId: String,
    @ColumnInfo(name = "group_key") val groupKey: String = "",
    @ColumnInfo(name = "group_index") val groupIndex: Int = 0,
    @ColumnInfo(name = "field_key") val fieldKey: String,
    val value: String,
)

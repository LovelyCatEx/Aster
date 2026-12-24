package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preference")
data class PreferenceEntity(
    @PrimaryKey
    @ColumnInfo(name = "item_key")
    val itemKey: String,
    @ColumnInfo(name = "item_value")
    val itemValue: String,
)

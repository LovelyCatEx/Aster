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
    // 主键，自增
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // 所属条目标识
    @ColumnInfo(name = "item_id")
    val itemId: Long,
    // 分组键，当前服务层恒为空串
    @ColumnInfo(name = "group_key")
    val groupKey: String = "",
    // 分组序号，当前服务层恒为 0
    @ColumnInfo(name = "group_index")
    val groupIndex: Int = 0,
    // 字段键，对应类型定义中的字段标识
    @ColumnInfo(name = "field_key")
    val fieldKey: String,
    // 字段值密文的初始向量，base64 文本
    @ColumnInfo(name = "value_iv")
    val valueIv: String,
    // 字段值密文，base64 文本
    @ColumnInfo(name = "value_ciphertext")
    val valueCiphertext: String,
    // 字段值密文校验值，base64 文本
    @ColumnInfo(name = "value_mac")
    val valueMac: String,
)

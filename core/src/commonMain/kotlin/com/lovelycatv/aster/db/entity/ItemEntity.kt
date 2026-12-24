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
    // 主键，自增
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // 所属保险库标识
    @ColumnInfo(name = "vault_id")
    val vaultId: Long,
    // 条目所属类型标识
    @ColumnInfo(name = "type_id")
    val typeId: String,
    // 所属文件夹标识，0 表示位于顶层
    @ColumnInfo(name = "folder_id")
    val folderId: Long = 0,
    // 保存时所用类型定义的版本号
    @ColumnInfo(name = "type_version")
    val typeVersion: Int,
    // 标题密文的初始向量，base64 文本
    @ColumnInfo(name = "title_iv")
    val titleIv: String,
    // 标题密文，base64 文本
    @ColumnInfo(name = "title_ciphertext")
    val titleCiphertext: String,
    // 标题密文校验值，base64 文本
    @ColumnInfo(name = "title_mac")
    val titleMac: String,
    // 是否已收藏
    @ColumnInfo(name = "favorite")
    val favorite: Boolean = false,
    // 列表排序值
    @ColumnInfo(name = "sort_order", defaultValue = "0")
    val sortOrder: Long = 0,
    // 创建时间，毫秒时间戳
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    // 更新时间，毫秒时间戳
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

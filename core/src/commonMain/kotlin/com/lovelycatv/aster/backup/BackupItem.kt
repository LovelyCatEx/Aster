package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的单条记录，标题密文按段存放。 */
@Serializable
data class BackupItem(
    // 条目所属类型标识
    val typeId: String,
    // 保存时所用类型定义的版本号
    val typeVersion: Int,
    // 标题密文
    val title: BackupCipher,
    // 是否已收藏
    val favorite: Boolean = false,
    // 列表排序值
    val sortOrder: Long = 0,
    // 创建时间，毫秒时间戳
    val createdAt: Long,
    // 更新时间，毫秒时间戳
    val updatedAt: Long,
    // 字段密文
    val fields: List<BackupField> = emptyList(),
)

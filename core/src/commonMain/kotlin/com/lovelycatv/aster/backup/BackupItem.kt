package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的单条记录，标题保留库内密文原样。 */
@Serializable
data class BackupItem(
    // 条目所属类型标识
    val typeId: String,
    // 标题密文
    val title: String,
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

package com.lovelycatv.aster.db.service

/** 解密后的字段。 */
data class DecryptedItemField(
    // 字段主键
    val id: Long,
    // 所属条目标识
    val itemId: Long,
    // 分组键
    val groupKey: String,
    // 分组序号
    val groupIndex: Int,
    // 字段键
    val fieldKey: String,
    // 字段值明文
    val value: String,
)

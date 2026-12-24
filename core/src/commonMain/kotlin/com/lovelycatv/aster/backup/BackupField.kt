package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的单个字段，值密文按段存放。 */
@Serializable
data class BackupField(
    // 字段键，对应类型定义中的字段标识
    val fieldKey: String,
    // 分组键，当前服务层恒为空串
    val groupKey: String = "",
    // 分组序号，当前服务层恒为 0
    val groupIndex: Int = 0,
    // 字段值密文
    val value: BackupCipher,
)

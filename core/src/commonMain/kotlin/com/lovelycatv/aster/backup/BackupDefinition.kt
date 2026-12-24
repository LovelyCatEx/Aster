package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的类型或枚举定义，承载 DSL 原文。 */
@Serializable
data class BackupDefinition(
    // 类型或枚举标识
    val id: String,
    // 定义版本号，导入时与已存版本比较
    val version: Int,
    // DSL 原文
    val dsl: String,
)

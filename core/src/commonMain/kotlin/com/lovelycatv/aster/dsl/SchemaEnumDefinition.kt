package com.lovelycatv.aster.dsl

/**
 * 全局枚举定义的结构化模型，对应单独 `.aster` 文件中一条 `enum(...)` 声明。
 */
data class SchemaEnumDefinition(
    // 枚举唯一标识，供字段类型与条件引用，例如 "CardNetwork"
    val enumId: String,
    // 枚举显示名称的文本或文案键，例如 "{{schema.enum.card_network.label}}"
    val displayName: String,
    // 枚举成员列表，顺序与定义文件一致
    val options: List<SchemaEnumOption>,
    // 定义版本，取自 enum(...) 后的 version 子句，例如 1
    val version: Int = 1,
)

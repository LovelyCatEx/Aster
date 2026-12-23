package com.lovelycatv.aster.dsl

import com.lovelycatv.aster.autofill.AutofillFieldType

/**
 * 类型定义的结构化模型，对应 `.aster` 文件中一条 `type(...)` 声明的解析结果，
 * 例如 `login.aster` 解析出的 typeId、字段列表与自动填充映射。
 */
data class SchemaTypeDefinition(
    // 类型唯一标识，对应 .aster 中的 typeId，例如 "aster.login"
    val typeId: String,
    // 类型显示名称的文本或文案键，例如 "{{schema.aster.login.name}}"
    val displayName: String,
    // 类型定义版本，取自 type(...) 后的 version 子句，例如 1
    val version: Int,
    // 字段定义列表，顺序与 .aster 中的 field(...) 声明一致
    val fields: List<SchemaFieldDefinition>,
    // 类型级校验要求列表，例如 require(atLeastOne(username, email)) 解析为 AtLeastOne(["username", "email"])
    val requirements: List<SchemaRequirement> = emptyList(),
    // 类型副标题的文本或文案键，例如 "{{schema.aster.login.subtitle}}"，未声明时为 null
    val subtitle: String? = null,
    // 预设图标库中的图标名称，对应 icon = icon("key") 中的 "key"，未声明时为 null
    val icon: String? = null,
    // 自动填充映射：键为输入框类型枚举，值为按顺序回退的字段键列表，例如 USERNAME to ["username", "email", "phone"]
    val autofill: Map<AutofillFieldType, List<String>> = emptyMap(),
)

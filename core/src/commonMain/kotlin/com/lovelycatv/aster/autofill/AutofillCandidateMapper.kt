package com.lovelycatv.aster.autofill

import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.dsl.SchemaTypeDefinition

/**
 * 依据条目所属类型在 `.aster` 定义文件的 `provides(ProvideType.Autofill)` 块中声明的映射，
 * 将条目字段转换为安卓自动填充候选。
 *
 * 示例：`login.aster` 声明 `username = ["username", "email", "phone"]`、`password = "password"`，
 * 条目字段为 `email = alex@example.com`、`password = secret`，
 * 生成候选 `USERNAME = alex@example.com`、`PASSWORD = secret`。
 */
object AutofillCandidateMapper {
    fun fromDetails(
        details: List<ItemDetail>,
        definitions: List<SchemaTypeDefinition>,
    ): List<AutofillCandidate> {
        // 1. 以 typeId 为键索引类型定义，供条目查询各自的填充映射
        val schemas = definitions.associateBy { definition -> definition.typeId }

        // 2. 逐条目生成候选，无填充映射或无有效字段的条目返回 null
        return details.mapNotNull { detail -> fromDetail(detail, schemas[detail.item.typeId]) }
    }

    private fun fromDetail(detail: ItemDetail, definition: SchemaTypeDefinition?): AutofillCandidate? {
        // 1. 类型定义未声明 provides(ProvideType.Autofill) 时返回 null
        val autofill = definition?.autofill ?: return null

        // 2. 条目字段转为键值映射并剔除空值，避免回退匹配到空串
        val fields = detail.fields
            .associate { field -> field.fieldKey to field.value }
            .filterValues { value -> value.isNotBlank() }

        // 3. 逐项解析 provides 映射：键为输入框类型，值列表按顺序取首个非空字段
        val values = buildMap {
            autofill.forEach { (type, keys) ->
                val value = keys.firstNotNullOfOrNull { key -> fields[key] } ?: return@forEach
                put(type, value)
            }
        }

        // 4. 无任何取值时返回 null
        if (values.isEmpty()) return null
        return AutofillCandidate(
            itemId = detail.item.id,
            title = detail.item.title,
            typeId = detail.item.typeId,
            values = values,
        )
    }
}

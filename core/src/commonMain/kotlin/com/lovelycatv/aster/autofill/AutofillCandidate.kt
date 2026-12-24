package com.lovelycatv.aster.autofill

/** 自动填充候选条目。 */
data class AutofillCandidate(
    // 条目标识
    val itemId: Long,
    // 条目名称
    val title: String,
    // 条目所属类型标识
    val typeId: String,
    // 按自动填充字段类型归类的取值
    val values: Map<AutofillFieldType, String>,
)

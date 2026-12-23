package com.lovelycatv.aster.dsl

data class SchemaFieldDefinition(
    val key: String,
    val label: String,
    val kind: SchemaFieldKind,
    val format: String? = null,
    val options: List<SchemaEnumOption> = emptyList(),
    val protected: Boolean = false,
    val required: Boolean = false,
    val requiredWhen: SchemaCondition? = null,
    val visibleWhen: SchemaCondition? = null,
    val generator: SchemaGenerator? = null,
    val referenceTypeId: String? = null,
)

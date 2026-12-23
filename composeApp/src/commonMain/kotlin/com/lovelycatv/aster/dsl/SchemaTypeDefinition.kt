package com.lovelycatv.aster.dsl

data class SchemaTypeDefinition(
    val typeId: String,
    val displayName: String,
    val version: Int,
    val fields: List<SchemaFieldDefinition>,
    val requirements: List<SchemaRequirement> = emptyList(),
    val subtitle: String? = null,
    val icon: String? = null,
)

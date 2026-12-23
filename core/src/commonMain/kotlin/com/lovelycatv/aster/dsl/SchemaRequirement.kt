package com.lovelycatv.aster.dsl

sealed interface SchemaRequirement {
    fun isSatisfied(values: Map<String, String>): Boolean

    data class AtLeastOne(val fieldKeys: List<String>) : SchemaRequirement {
        override fun isSatisfied(values: Map<String, String>): Boolean =
            fieldKeys.any { key -> values[key]?.isNotBlank() == true }
    }
}

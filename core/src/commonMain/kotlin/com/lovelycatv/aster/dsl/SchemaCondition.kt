package com.lovelycatv.aster.dsl

sealed interface SchemaCondition {
    data class Identifier(val name: String) : SchemaCondition
    data class Literal(val value: String) : SchemaCondition
    data class ListValue(val items: List<SchemaCondition>) : SchemaCondition
    data class Compare(
        val operator: SchemaComparisonOperator,
        val left: SchemaCondition,
        val right: SchemaCondition,
    ) : SchemaCondition
    data class In(val value: SchemaCondition, val candidates: SchemaCondition) : SchemaCondition
    data class And(val left: SchemaCondition, val right: SchemaCondition) : SchemaCondition
    data class Or(val left: SchemaCondition, val right: SchemaCondition) : SchemaCondition
    data class Not(val inner: SchemaCondition) : SchemaCondition
    data class Unknown(val reason: String) : SchemaCondition

    fun isSatisfied(values: Map<String, String>): Boolean = when (this) {
        is Identifier -> values[name]?.isNotBlank() == true
        is Literal -> value.isNotBlank() && value != "false"
        is Compare -> when (operator) {
            SchemaComparisonOperator.EQUAL -> left.evaluate(values) == right.evaluate(values)
            SchemaComparisonOperator.NOT_EQUAL -> left.evaluate(values) != right.evaluate(values)
            SchemaComparisonOperator.LESS -> compareValues(left, values, right, values) { a, b -> a < b }
            SchemaComparisonOperator.LESS_OR_EQUAL -> compareValues(left, values, right, values) { a, b -> a <= b }
            SchemaComparisonOperator.GREATER -> compareValues(left, values, right, values) { a, b -> a > b }
            SchemaComparisonOperator.GREATER_OR_EQUAL -> compareValues(left, values, right, values) { a, b -> a >= b }
        }
        is In -> {
            val target = value.evaluate(values)
            val items = (candidates as? ListValue)?.items.orEmpty()
            target != null && items.any { it.evaluate(values) == target }
        }
        is And -> left.isSatisfied(values) && right.isSatisfied(values)
        is Or -> left.isSatisfied(values) || right.isSatisfied(values)
        is Not -> !inner.isSatisfied(values)
        is ListValue -> items.any { it.isSatisfied(values) }
        is Unknown -> false
    }

    private fun evaluate(values: Map<String, String>): String? = when (this) {
        is Identifier -> values[name] ?: name
        is Literal -> value
        else -> null
    }

    private fun compareValues(
        left: SchemaCondition,
        leftValues: Map<String, String>,
        right: SchemaCondition,
        rightValues: Map<String, String>,
        compare: (Long, Long) -> Boolean,
    ): Boolean {
        val leftNumber = left.evaluate(leftValues)?.toLongOrNull() ?: return false
        val rightNumber = right.evaluate(rightValues)?.toLongOrNull() ?: return false
        return compare(leftNumber, rightNumber)
    }
}

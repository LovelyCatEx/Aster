package com.lovelycatv.aster.dsl

import com.lovelycatv.aster.autofill.AutofillFieldType
import com.lovelycatv.aster.schema.generated.AsterSchemaLexer
import com.lovelycatv.aster.schema.generated.AsterSchemaParser
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.AtomContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.CallBlockOnlyContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.CallValueContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.CallWithArgsContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.ComparisonContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.ConjunctionContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.DisjunctionContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.IdentifierValueContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.InfixCallContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.ListValueContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.LiteralValueContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.NamedArgumentContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.NotContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.ParenthesizedContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.PositionalArgumentContext
import com.lovelycatv.aster.schema.generated.AsterSchemaParser.SAtomContext
import org.antlr.v4.kotlinruntime.BaseErrorListener
import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.CommonTokenStream
import org.antlr.v4.kotlinruntime.RecognitionException
import org.antlr.v4.kotlinruntime.Recognizer

object SchemaDefinitionParser {
    private val TYPE_ARGUMENTS = listOf("typeId", "label", "subtitle", "icon")
    private val FIELD_ARGUMENTS = listOf("key", "type", "label")
    private val ENUM_ARGUMENTS = listOf("enumId", "label")
    private val ENUM_VALUE_ARGUMENTS = listOf("value", "label")

    fun parse(dsl: String, enums: Map<String, SchemaEnumDefinition> = emptyMap()): SchemaTypeDefinition {
        val typeCall = parseCalls(dsl).firstOrNull { call -> call.name == "type" }
            ?: error("类型定义缺少 type 声明")
        return parseType(typeCall, enums)
    }

    fun parseEnum(dsl: String): SchemaEnumDefinition {
        val enumCall = parseCalls(dsl).firstOrNull { call -> call.name == "enum" }
            ?: error("枚举定义缺少 enum 声明")
        val arguments = parseNamedArguments(enumCall, ENUM_ARGUMENTS)
        val enumId = arguments["enumId"]?.expression?.let(::expressionString)
            ?: error("enum 声明缺少 enumId")
        val displayName = arguments["label"]?.expression?.let(::expressionString) ?: enumId
        val block = enumCall.block ?: error("enum 声明缺少定义块")
        val options = block.statement().mapNotNull { statement ->
            val valueCall = statement.call()?.let(::parseCall) ?: return@mapNotNull null
            if (valueCall.name != "value") return@mapNotNull null
            val valueArguments = parseNamedArguments(valueCall, ENUM_VALUE_ARGUMENTS)
            val value = valueArguments["value"]?.expression?.let(::expressionString) ?: return@mapNotNull null
            val label = valueArguments["label"]?.expression?.let(::expressionString) ?: value
            SchemaEnumOption(value = value, label = label)
        }
        return SchemaEnumDefinition(
            enumId = enumId,
            displayName = displayName,
            version = enumCall.version ?: 1,
            options = options,
        )
    }

    private fun parseCalls(dsl: String): List<ParsedCall> {
        val lexer = AsterSchemaLexer(CharStreams.fromString(dsl))
        val errors = SyntaxErrorCollector()
        lexer.removeErrorListeners()
        lexer.addErrorListener(errors)
        val parser = AsterSchemaParser(CommonTokenStream(lexer))
        parser.removeErrorListeners()
        parser.addErrorListener(errors)
        val program = parser.program()
        check(errors.messages.isEmpty()) {
            "定义解析失败: ${errors.messages.joinToString()}"
        }
        return program.statement().mapNotNull { statement -> statement.call()?.let(::parseCall) }
    }

    private fun parseType(call: ParsedCall, enums: Map<String, SchemaEnumDefinition>): SchemaTypeDefinition {
        val arguments = parseNamedArguments(call, TYPE_ARGUMENTS)
        val typeId = arguments["typeId"]?.expression?.let(::expressionString)
            ?: error("type 声明缺少 typeId")
        val displayName = arguments["label"]?.expression?.let(::expressionString) ?: typeId
        val subtitle = arguments["subtitle"]?.expression?.let(::expressionString)
        val icon = arguments["icon"]?.expression?.let(::parseTypeIcon)
        val block = call.block ?: error("type 声明缺少定义块")
        val fields = mutableListOf<SchemaFieldDefinition>()
        val requirements = mutableListOf<SchemaRequirement>()
        val autofill = mutableMapOf<AutofillFieldType, List<String>>()
        block.statement().forEach { statement ->
            val statementCall = statement.call()?.let(::parseCall) ?: return@forEach
            when (statementCall.name) {
                "field" -> fields += parseField(statementCall, enums)
                "require" -> parseRequirement(statementCall)?.let { requirement ->
                    requirements += requirement
                }

                "provides" -> parseProvides(statementCall)?.let { (kind, mappings) ->
                    if (kind == "ProvideType.Autofill") {
                        autofill.putAll(mappings)
                    }
                }
            }
        }
        return SchemaTypeDefinition(
            typeId = typeId,
            displayName = displayName,
            version = call.version ?: 1,
            fields = fields,
            requirements = requirements,
            subtitle = subtitle,
            icon = icon,
            autofill = autofill,
        )
    }

    // provides(ProvideType.Autofill) { 输入框类型 = 字段或字段列表 }
    private fun parseProvides(call: ParsedCall): Pair<String, Map<AutofillFieldType, List<String>>>? {
        val kind = call.arguments.firstOrNull()?.expression?.let(::expressionIdentifier) ?: return null
        val block = call.block ?: return null
        val mappings = mutableMapOf<AutofillFieldType, List<String>>()
        block.statement().forEach { statement ->
            val assignment = statement.assignment() ?: return@forEach
            val type = AutofillFieldType.fromKey(assignment.IDENT().text) ?: return@forEach
            val keys = parseFieldKeyList(assignment.statementValue())
            if (keys.isNotEmpty()) {
                mappings[type] = keys
            }
        }
        return kind to mappings
    }

    // 赋值右侧只接受字符串或字符串列表，列表按顺序作为取值回退
    private fun parseFieldKeyList(value: AsterSchemaParser.StatementValueContext): List<String> {
        val atom = value as? SAtomContext ?: return emptyList()
        return when (val primary = atom.primary()) {
            is LiteralValueContext -> listOfNotNull(primary.literal().STRING()?.let { token -> unquote(token.text) })
            is ListValueContext -> primary.listLiteral().expression().mapNotNull(::expressionString)
            else -> emptyList()
        }
    }

    // 图标以 icon = icon("key") 声明，名称由预设图标库解释
    private fun parseTypeIcon(expression: AsterSchemaParser.ExpressionContext): String? {
        val iconCall = callFromExpression(expression) ?: return null
        if (iconCall.name != "icon") return null
        return iconCall.arguments.firstOrNull()?.expression?.let(::expressionString)
    }

    // 参数一律以 名称 = 值 传递，名称须按声明顺序出现，乱序与未知名称均为错误
    private fun parseNamedArguments(call: ParsedCall, canonical: List<String>): Map<String, ParsedArgument> {
        var lastIndex = -1
        val result = mutableMapOf<String, ParsedArgument>()
        call.arguments.forEach { argument ->
            val name = argument.name ?: error("${call.name} 的参数必须使用 名称 = 值 的形式")
            val index = canonical.indexOf(name)
            if (index < 0) error("${call.name} 不支持参数 $name")
            if (index <= lastIndex) error("${call.name} 的参数 $name 未按声明顺序传递")
            lastIndex = index
            result[name] = argument
        }
        return result
    }

    private fun parseRequirement(call: ParsedCall): SchemaRequirement? {
        val requirementCall = call.arguments.firstOrNull()?.expression?.let(::callFromExpression)
            ?: return null
        return when (requirementCall.name) {
            "atLeastOne" -> {
                val fieldKeys = requirementCall.arguments.mapNotNull { argument ->
                    expressionIdentifier(argument.expression)
                }
                if (fieldKeys.isEmpty()) null else SchemaRequirement.AtLeastOne(fieldKeys)
            }
            else -> null
        }
    }

    private fun parseField(call: ParsedCall, enums: Map<String, SchemaEnumDefinition>): SchemaFieldDefinition {
        val arguments = parseNamedArguments(call, FIELD_ARGUMENTS)
        val key = arguments["key"]?.expression?.let(::expressionString)
            ?: error("field 声明缺少 key")
        val typeCall = arguments["type"]?.expression?.let(::callFromExpression)
            ?: error("字段 $key 缺少类型声明")
        val label = arguments["label"]?.expression?.let(::expressionString) ?: key
        var kind = SchemaFieldKind.UNKNOWN
        var format: String? = null
        var options = emptyList<SchemaEnumOption>()
        var referenceTypeId: String? = null
        var protected = typeCall.name == "password"
        when (typeCall.name) {
            "text", "password" -> {
                kind = SchemaFieldKind.TEXT
                format = namedStringArgument(typeCall, "format")
            }
            "email" -> kind = SchemaFieldKind.EMAIL
            "phone" -> kind = SchemaFieldKind.PHONE
            "url" -> kind = SchemaFieldKind.URL
            "multiline" -> kind = SchemaFieldKind.MULTILINE
            "date" -> {
                kind = SchemaFieldKind.DATE
                format = namedStringArgument(typeCall, "format")
            }
            "number" -> kind = SchemaFieldKind.NUMBER
            "boolean" -> kind = SchemaFieldKind.BOOLEAN
            "enum" -> {
                kind = SchemaFieldKind.ENUM
                val enumId = namedStringArgument(typeCall, "enumId")
                options = if (enumId != null) {
                    val definition = enums[enumId] ?: error("未定义的枚举: $enumId")
                    definition.options
                } else {
                    typeCall.arguments.mapNotNull { argument ->
                        parseEnumOption(argument.expression)
                    }
                }
            }
            "reference" -> {
                kind = SchemaFieldKind.REFERENCE
                referenceTypeId = typeCall.arguments.firstOrNull()?.expression?.let(::expressionString)
            }
        }
        var required = false
        var requiredWhen: SchemaCondition? = null
        var visibleWhen: SchemaCondition? = null
        var generator: SchemaGenerator? = null
        call.block?.statement()?.forEach { statement ->
            val modifier = statement.call()?.let(::parseCall) ?: return@forEach
            when (modifier.name) {
                "protected" -> protected = true
                "required" -> required = true
                "requiredWhen" -> {
                    requiredWhen = modifier.arguments.firstOrNull()?.expression?.let { expression ->
                        parseCondition(expression, enums)
                    }
                }
                "visibleWhen" -> {
                    visibleWhen = modifier.arguments.firstOrNull()?.expression?.let { expression ->
                        parseCondition(expression, enums)
                    }
                }
                "generator" -> {
                    val generatorCall = modifier.arguments.firstOrNull()?.expression?.let(::callFromExpression)
                    if (generatorCall != null) {
                        generator = SchemaGenerator(
                            name = generatorCall.name,
                            length = namedIntArgument(generatorCall, "length"),
                        )
                    }
                }
            }
        }
        return SchemaFieldDefinition(
            key = key,
            label = label,
            kind = kind,
            format = format,
            options = options,
            protected = protected,
            required = required,
            requiredWhen = requiredWhen,
            visibleWhen = visibleWhen,
            generator = generator,
            referenceTypeId = referenceTypeId,
        )
    }

    private fun parseEnumOption(expression: AsterSchemaParser.ExpressionContext): SchemaEnumOption? {
        val infix = expression as? InfixCallContext ?: return null
        if (infix.IDENT().text != "to") return null
        val value = expressionString(requireNotNull(infix.expression(0))) ?: return null
        val label = expressionString(requireNotNull(infix.expression(1))) ?: value
        return SchemaEnumOption(value = value, label = label)
    }

    private fun parseCondition(
        expression: AsterSchemaParser.ExpressionContext,
        enums: Map<String, SchemaEnumDefinition>,
    ): SchemaCondition = when (expression) {
        is ConjunctionContext -> SchemaCondition.And(
            left = parseCondition(requireNotNull(expression.expression(0)), enums),
            right = parseCondition(requireNotNull(expression.expression(1)), enums),
        )
        is DisjunctionContext -> SchemaCondition.Or(
            left = parseCondition(requireNotNull(expression.expression(0)), enums),
            right = parseCondition(requireNotNull(expression.expression(1)), enums),
        )
        is NotContext -> SchemaCondition.Not(parseCondition(expression.expression(), enums))
        is ComparisonContext -> {
            val operator = when {
                expression.EQ() != null -> SchemaComparisonOperator.EQUAL
                expression.NEQ() != null -> SchemaComparisonOperator.NOT_EQUAL
                expression.LT() != null -> SchemaComparisonOperator.LESS
                expression.LE() != null -> SchemaComparisonOperator.LESS_OR_EQUAL
                expression.GT() != null -> SchemaComparisonOperator.GREATER
                expression.GE() != null -> SchemaComparisonOperator.GREATER_OR_EQUAL
                else -> null
            }
            val left = parseCondition(requireNotNull(expression.expression(0)), enums)
            val right = parseCondition(requireNotNull(expression.expression(1)), enums)
            if (operator == null) {
                SchemaCondition.Unknown("unsupported comparison")
            } else {
                SchemaCondition.Compare(operator, left, right)
            }
        }
        is InfixCallContext -> {
            val operator = expression.IDENT().text
            if (operator == "in") {
                SchemaCondition.In(
                    value = parseCondition(requireNotNull(expression.expression(0)), enums),
                    candidates = parseCondition(requireNotNull(expression.expression(1)), enums),
                )
            } else {
                SchemaCondition.Unknown("unsupported infix operator: $operator")
            }
        }
        is AtomContext -> parsePrimaryCondition(expression.primary(), enums)
        else -> SchemaCondition.Unknown("unsupported condition expression")
    }

    private fun parsePrimaryCondition(
        primary: AsterSchemaParser.PrimaryContext,
        enums: Map<String, SchemaEnumDefinition>,
    ): SchemaCondition = when (primary) {
        is ParenthesizedContext -> parseCondition(primary.expression(), enums)
        is IdentifierValueContext -> {
            val text = primary.identifier().text
            val enumValue = resolveEnumReference(text, enums)
            if (enumValue != null) SchemaCondition.Literal(enumValue) else SchemaCondition.Identifier(text)
        }
        is LiteralValueContext -> SchemaCondition.Literal(parseLiteral(primary.literal()))
        is ListValueContext -> SchemaCondition.ListValue(
            primary.listLiteral().expression().map { expression -> parseCondition(expression, enums) },
        )
        is CallValueContext -> SchemaCondition.Unknown("unsupported condition call")
        else -> SchemaCondition.Unknown("unsupported condition primary")
    }

    // 带点标识符按枚举定义归一化为存储值，例如 CardNetwork.visa 解析为 Literal("visa")
    private fun resolveEnumReference(text: String, enums: Map<String, SchemaEnumDefinition>): String? {
        if (!text.contains('.')) return null
        val enumId = text.substringBefore('.')
        val member = text.substringAfter('.')
        val definition = enums[enumId] ?: error("未定义的枚举: $enumId")
        val option = definition.options.firstOrNull { option -> option.value == member }
            ?: error("枚举 $enumId 不存在成员: $member")
        return option.value
    }

    private data class ParsedArgument(
        val name: String?,
        val expression: AsterSchemaParser.ExpressionContext,
    )

    private data class ParsedCall(
        val name: String,
        val arguments: List<ParsedArgument>,
        val block: AsterSchemaParser.BlockContext?,
        val version: Int?,
    )

    private fun parseCall(context: AsterSchemaParser.CallContext): ParsedCall = when (context) {
        is CallWithArgsContext -> ParsedCall(
            name = context.IDENT().text,
            arguments = context.arguments()?.argument()?.map(::parseArgument).orEmpty(),
            block = context.block(),
            version = context.versionClause()?.INT()?.text?.toIntOrNull(),
        )
        is CallBlockOnlyContext -> ParsedCall(
            name = context.IDENT().text,
            arguments = emptyList(),
            block = context.block(),
            version = null,
        )
        else -> error("不支持调用形式: ${context.text}")
    }

    private fun parseArgument(argument: AsterSchemaParser.ArgumentContext): ParsedArgument = when (argument) {
        is NamedArgumentContext -> ParsedArgument(
            name = argument.IDENT().text,
            expression = argument.expression(),
        )
        is PositionalArgumentContext -> ParsedArgument(
            name = null,
            expression = argument.expression(),
        )
        else -> error("不支持参数形式: ${argument.text}")
    }

    private fun callFromExpression(expression: AsterSchemaParser.ExpressionContext): ParsedCall? {
        val atom = expression as? AtomContext ?: return null
        val callValue = atom.primary() as? CallValueContext ?: return null
        return parseCall(callValue.call())
    }

    private fun expressionString(expression: AsterSchemaParser.ExpressionContext): String? {
        val atom = expression as? AtomContext ?: return null
        val literalValue = atom.primary() as? LiteralValueContext ?: return null
        val token = literalValue.literal().STRING() ?: return null
        return unquote(token.text)
    }

    private fun expressionIdentifier(expression: AsterSchemaParser.ExpressionContext): String? {
        val atom = expression as? AtomContext ?: return null
        val identifierValue = atom.primary() as? IdentifierValueContext ?: return null
        return identifierValue.identifier().text
    }

    private fun expressionInt(expression: AsterSchemaParser.ExpressionContext): Int? {
        val atom = expression as? AtomContext ?: return null
        val literalValue = atom.primary() as? LiteralValueContext ?: return null
        return literalValue.literal().INT()?.text?.toIntOrNull()
    }

    private fun namedStringArgument(call: ParsedCall, name: String): String? =
        call.arguments.firstOrNull { argument -> argument.name == name }?.expression?.let(::expressionString)

    private fun namedIntArgument(call: ParsedCall, name: String): Int? =
        call.arguments.firstOrNull { argument -> argument.name == name }?.expression?.let(::expressionInt)

    private fun parseLiteral(literal: AsterSchemaParser.LiteralContext): String {
        val stringNode = literal.STRING()
        val intNode = literal.INT()
        val decimalNode = literal.DECIMAL()
        return when {
            stringNode != null -> unquote(stringNode.text)
            intNode != null -> intNode.text
            decimalNode != null -> decimalNode.text
            literal.TRUE() != null -> "true"
            literal.FALSE() != null -> "false"
            else -> ""
        }
    }

    private fun unquote(tokenText: String): String {
        val raw = tokenText.removeSurrounding("\"")
        return buildString {
            var index = 0
            while (index < raw.length) {
                val char = raw[index]
                if (char == '\\' && index + 1 < raw.length) {
                    when (val escaped = raw[index + 1]) {
                        'n' -> append('\n')
                        't' -> append('\t')
                        'r' -> append('\r')
                        'b' -> append('\b')
                        'f' -> append('\u000C')
                        '"' -> append('"')
                        '\\' -> append('\\')
                        'u' -> {
                            val hex = raw.substring(index + 2, minOf(index + 6, raw.length))
                            hex.toIntOrNull(16)?.toChar()?.let(::append)
                            index += 4
                        }
                        else -> append(escaped)
                    }
                    index += 2
                } else {
                    append(char)
                    index += 1
                }
            }
        }
    }

    private class SyntaxErrorCollector : BaseErrorListener() {
        val messages = mutableListOf<String>()

        override fun syntaxError(
            recognizer: Recognizer<*, *>,
            offendingSymbol: Any?,
            line: Int,
            charPositionInLine: Int,
            msg: String,
            e: RecognitionException?,
        ) {
            messages += "$line:$charPositionInLine $msg"
        }
    }
}

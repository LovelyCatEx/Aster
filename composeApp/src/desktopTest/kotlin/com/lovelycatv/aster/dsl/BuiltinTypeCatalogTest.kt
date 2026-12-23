package com.lovelycatv.aster.dsl

import com.lovelycatv.aster.schema.generated.AsterSchemaLexer
import com.lovelycatv.aster.schema.generated.AsterSchemaParser
import kotlinx.coroutines.runBlocking
import org.antlr.v4.kotlinruntime.BaseErrorListener
import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.CommonTokenStream
import org.antlr.v4.kotlinruntime.RecognitionException
import org.antlr.v4.kotlinruntime.Recognizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BuiltinTypeCatalogTest {
    @Test
    fun builtinDefinitionsParseWithoutSyntaxError() = runBlocking {
        val definitions = BuiltinTypeCatalog.readAll()
        assertEquals(BuiltinTypeCatalog.definitions.keys, definitions.keys)
        definitions.forEach { (typeId, dsl) ->
            assertTrue(dsl.isNotBlank(), "内置定义 $typeId 为空")
            assertTrue(dsl.contains("typeId = \"$typeId\""), "内置定义缺少类型声明 $typeId")

            val listener = RecordingErrorListener()
            val lexer = AsterSchemaLexer(CharStreams.fromString(dsl))
            lexer.removeErrorListeners()
            lexer.addErrorListener(listener)
            val parser = AsterSchemaParser(CommonTokenStream(lexer))
            parser.removeErrorListeners()
            parser.addErrorListener(listener)
            parser.program()

            assertTrue(
                listener.errors.isEmpty(),
                "$typeId 解析错误: ${listener.errors.joinToString()}",
            )
        }
    }

    private class RecordingErrorListener : BaseErrorListener() {
        val errors = mutableListOf<String>()

        override fun syntaxError(
            recognizer: Recognizer<*, *>,
            offendingSymbol: Any?,
            line: Int,
            charPositionInLine: Int,
            msg: String,
            e: RecognitionException?,
        ) {
            errors += "$line:$charPositionInLine $msg"
        }
    }
}

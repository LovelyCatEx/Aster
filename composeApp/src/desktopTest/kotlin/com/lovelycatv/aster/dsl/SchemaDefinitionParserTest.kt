package com.lovelycatv.aster.dsl

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SchemaDefinitionParserTest {
    @Test
    fun parsesLoginSchema() = runBlocking {
        val schema = SchemaDefinitionParser.parse(BuiltinTypeCatalog.read(BuiltinTypeIds.LOGIN))

        assertEquals(BuiltinTypeIds.LOGIN, schema.typeId)
        assertEquals("{{schema.aster.login.name}}", schema.displayName)
        assertEquals(1, schema.version)

        val username = schema.fields.first { it.key == "username" }
        assertEquals(SchemaFieldKind.TEXT, username.kind)
        assertTrue(username.required)

        val email = schema.fields.first { it.key == "email" }
        assertEquals(SchemaFieldKind.EMAIL, email.kind)

        val phone = schema.fields.first { it.key == "phone" }
        assertEquals(SchemaFieldKind.PHONE, phone.kind)

        val password = schema.fields.first { it.key == "password" }
        assertTrue(password.protected)
        assertTrue(password.required)
        assertEquals(SchemaGenerator(name = "password", length = 20), password.generator)

        val host = schema.fields.first { it.key == "host" }
        assertEquals(SchemaFieldKind.URL, host.kind)

        val totp = schema.fields.first { it.key == "totp" }
        assertEquals(SchemaFieldKind.REFERENCE, totp.kind)
        assertEquals(BuiltinTypeIds.TOTP, totp.referenceTypeId)

        val notes = schema.fields.first { it.key == "notes" }
        assertEquals(SchemaFieldKind.MULTILINE, notes.kind)

        assertEquals(
            listOf(SchemaRequirement.AtLeastOne(listOf("username", "email", "phone"))),
            schema.requirements,
        )
    }

    @Test
    fun parsesBankCardSchemaAndCondition() = runBlocking {
        val schema = SchemaDefinitionParser.parse(BuiltinTypeCatalog.read(BuiltinTypeIds.BANK_CARD))

        assertEquals(BuiltinTypeIds.BANK_CARD, schema.typeId)
        assertEquals("{{schema.aster.bank_card.name}}", schema.displayName)

        val cardKind = schema.fields.first { it.key == "card_kind" }
        assertEquals(SchemaFieldKind.ENUM, cardKind.kind)
        assertEquals(
            listOf(
                SchemaEnumOption("debit", "{{schema.aster.bank_card.field.card_kind.option.debit}}"),
                SchemaEnumOption("credit", "{{schema.aster.bank_card.field.card_kind.option.credit}}"),
            ),
            cardKind.options,
        )
        assertTrue(cardKind.required)

        val network = schema.fields.first { it.key == "network" }
        assertEquals(SchemaFieldKind.ENUM, network.kind)
        assertEquals(4, network.options.size)
        assertFalse(network.required)

        val cardNumber = schema.fields.first { it.key == "card_number" }
        assertEquals("#### #### #### ####", cardNumber.format)
        assertTrue(cardNumber.protected)
        assertTrue(cardNumber.required)

        val expiry = schema.fields.first { it.key == "expiry" }
        assertEquals(SchemaFieldKind.DATE, expiry.kind)
        assertEquals("MM/yy", expiry.format)

        val cvv = schema.fields.first { it.key == "cvv" }
        assertTrue(cvv.protected)
        val condition = cvv.requiredWhen
        assertNotNull(condition)
        assertFalse(condition.isSatisfied(mapOf("card_kind" to "debit", "network" to "visa")))
        assertFalse(condition.isSatisfied(mapOf("card_kind" to "credit", "network" to "unionpay")))
        assertTrue(condition.isSatisfied(mapOf("card_kind" to "credit", "network" to "visa")))
    }

    @Test
    fun parsesTypeSubtitleAndIcon() = runBlocking {
        val schema = SchemaDefinitionParser.parse(BuiltinTypeCatalog.read(BuiltinTypeIds.LOGIN))
        assertEquals("{{schema.aster.login.subtitle}}", schema.subtitle)
        assertEquals("key", schema.icon)
    }

    @Test
    fun rejectsPositionalAndReorderedArguments() {
        val reordered = """
            type(label = "演示", typeId = "aster.demo") version 1 {
                field(key = "name", type = text(), label = "名称")
            }
        """.trimIndent()
        assertFailsWith<IllegalStateException> { SchemaDefinitionParser.parse(reordered) }

        val positional = """
            type("aster.demo", "演示") version 1 {
                field(key = "name", type = text(), label = "名称")
            }
        """.trimIndent()
        assertFailsWith<IllegalStateException> { SchemaDefinitionParser.parse(positional) }
    }

    @Test
    fun parsesVisibleWhenAndNewFieldTypes() {
        val schema = SchemaDefinitionParser.parse(
            """
            type(typeId = "aster.demo", label = "演示") version 1 {
                field(key = "kind", type = enum("company" to "公司", "person" to "个人"), label = "类型") { required() };
                field(key = "company_name", type = text(), label = "公司名") {
                    visibleWhen(kind == company);
                    requiredWhen(kind == company)
                };
                field(key = "secret", type = password(), label = "密钥");
                field(key = "age", type = number(), label = "年龄");
                field(key = "enabled", type = boolean(), label = "启用");
                require(atLeastOne(company_name, secret))
            }
            """.trimIndent(),
        )

        val companyName = schema.fields.first { it.key == "company_name" }
        val condition = companyName.visibleWhen
        assertEquals(
            SchemaCondition.Compare(
                SchemaComparisonOperator.EQUAL,
                SchemaCondition.Identifier("kind"),
                SchemaCondition.Identifier("company"),
            ),
            condition,
        )
        assertFalse(condition!!.isSatisfied(mapOf("kind" to "person")))
        assertTrue(condition.isSatisfied(mapOf("kind" to "company")))
        assertTrue(companyName.requiredWhen?.isSatisfied(mapOf("kind" to "company")) == true)

        assertTrue(schema.fields.first { it.key == "secret" }.protected)
        assertEquals(SchemaFieldKind.NUMBER, schema.fields.first { it.key == "age" }.kind)
        assertEquals(SchemaFieldKind.BOOLEAN, schema.fields.first { it.key == "enabled" }.kind)
        assertEquals(
            listOf(SchemaRequirement.AtLeastOne(listOf("company_name", "secret"))),
            schema.requirements,
        )
    }
}

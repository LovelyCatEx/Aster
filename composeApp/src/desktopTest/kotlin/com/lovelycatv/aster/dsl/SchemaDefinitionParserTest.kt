package com.lovelycatv.aster.dsl

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SchemaDefinitionParserTest {
    @Test
    fun parsesLoginSchema() = runBlocking {
        val schema = SchemaDefinitionParser.parse(BuiltinTypeCatalog.read(BuiltinTypeIds.LOGIN))

        assertEquals(BuiltinTypeIds.LOGIN, schema.typeId)
        assertEquals("登录凭证", schema.displayName)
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
    }

    @Test
    fun parsesBankCardSchemaAndCondition() = runBlocking {
        val schema = SchemaDefinitionParser.parse(BuiltinTypeCatalog.read(BuiltinTypeIds.BANK_CARD))

        assertEquals(BuiltinTypeIds.BANK_CARD, schema.typeId)
        assertEquals("银行卡", schema.displayName)

        val cardKind = schema.fields.first { it.key == "card_kind" }
        assertEquals(SchemaFieldKind.ENUM, cardKind.kind)
        assertEquals(
            listOf(
                SchemaEnumOption("debit", "储蓄卡"),
                SchemaEnumOption("credit", "信用卡"),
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
}

package com.lovelycatv.aster.autofill

import com.lovelycatv.aster.db.service.DecryptedItem
import com.lovelycatv.aster.db.service.DecryptedItemField
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AutofillCandidateMapperTest {
    private val loginSchema = SchemaDefinitionParser.parse(
        """
        type(typeId = "aster.login", label = "登录凭证") version 1 {
            field(key = "username", type = text(), label = "用户名");
            field(key = "email", type = email(), label = "邮箱");
            field(key = "phone", type = phone(), label = "手机号");
            field(key = "password", type = text(), label = "密码");
            provides(ProvideType.Autofill) {
                username = ["username", "email", "phone"];
                password = "password";
                email = "email";
                phone = "phone"
            }
        }
        """.trimIndent(),
    )

    private val bankCardSchema = SchemaDefinitionParser.parse(
        """
        type(typeId = "aster.bank_card", label = "银行卡") version 1 {
            field(key = "card_number", type = text(), label = "卡号");
            field(key = "expiry", type = date(), label = "有效期");
            field(key = "cvv", type = text(), label = "安全码");
            provides(ProvideType.Autofill) {
                cardNumber = "card_number";
                cardExpiry = "expiry";
                cardCvv = "cvv"
            }
        }
        """.trimIndent(),
    )

    private val noteSchema = SchemaDefinitionParser.parse(
        """
        type(typeId = "aster.note", label = "安全笔记") version 1 {
            field(key = "content", type = multiline(), label = "内容")
        }
        """.trimIndent(),
    )

    private fun detail(typeId: String, vararg fields: Pair<String, String>) = ItemDetail(
        item = DecryptedItem(
            id = 1L,
            vaultId = 1L,
            typeId = typeId,
            folderId = 0,
            typeVersion = 1,
            title = "Sample",
            favorite = false,
            sortOrder = 0,
            createdAt = 1L,
            updatedAt = 1L,
        ),
        fields = fields.mapIndexed { index, (key, value) ->
            DecryptedItemField(
                id = index.toLong(),
                itemId = 1L,
                groupKey = "",
                groupIndex = 0,
                fieldKey = key,
                value = value,
            )
        },
    )

    @Test
    fun mapsLoginItemByProvidesDeclaration() {
        val candidate = AutofillCandidateMapper.fromDetails(
            listOf(
                detail(
                    BuiltinTypeIds.LOGIN,
                    "email" to "alex@example.com",
                    "password" to "secret",
                    "notes" to "  ",
                ),
            ),
            listOf(loginSchema),
        ).single()

        assertEquals("alex@example.com", candidate.values[AutofillFieldType.USERNAME])
        assertEquals("alex@example.com", candidate.values[AutofillFieldType.EMAIL])
        assertEquals("secret", candidate.values[AutofillFieldType.PASSWORD])
        assertEquals(null, candidate.values[AutofillFieldType.PHONE])
    }

    @Test
    fun mapsBankCardAndSkipsTypesWithoutAutofill() {
        val candidates = AutofillCandidateMapper.fromDetails(
            listOf(
                detail(
                    BuiltinTypeIds.BANK_CARD,
                    "card_number" to "4242 4242 4242 4829",
                    "expiry" to "08/29",
                    "cvv" to "123",
                ),
                detail(BuiltinTypeIds.NOTE, "content" to "text"),
                detail(BuiltinTypeIds.LOGIN, "password" to "   "),
            ),
            listOf(loginSchema, bankCardSchema, noteSchema),
        )

        assertEquals(1, candidates.size)
        assertEquals("4242 4242 4242 4829", candidates[0].values[AutofillFieldType.CARD_NUMBER])
        assertEquals("08/29", candidates[0].values[AutofillFieldType.CARD_EXPIRY])
        assertEquals("123", candidates[0].values[AutofillFieldType.CARD_CVV])
        assertTrue(candidates.none { candidate -> candidate.typeId == BuiltinTypeIds.NOTE })
    }
}

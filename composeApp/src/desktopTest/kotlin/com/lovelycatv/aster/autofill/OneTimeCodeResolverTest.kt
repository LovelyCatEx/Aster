package com.lovelycatv.aster.autofill

import com.lovelycatv.aster.db.service.DecryptedItem
import com.lovelycatv.aster.db.service.DecryptedItemField
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OneTimeCodeResolverTest {
    private fun detail(id: Long, typeId: String, vararg fields: Pair<String, String>) = ItemDetail(
        item = DecryptedItem(
            id = id,
            vaultId = 1L,
            typeId = typeId,
            folderId = 0,
            typeVersion = 1,
            title = "item-$id",
            favorite = false,
            sortOrder = 0,
            createdAt = 1L,
            updatedAt = 1L,
        ),
        fields = fields.mapIndexed { index, (key, value) ->
            DecryptedItemField(
                id = index.toLong(),
                itemId = id,
                groupKey = "",
                groupIndex = 0,
                fieldKey = key,
                value = value,
            )
        },
    )

    private val loginGitHub = detail(
        1L,
        BuiltinTypeIds.LOGIN,
        "host" to "https://www.github.com/login",
        "totp" to "2",
    )

    private val totpGitHub = detail(
        2L,
        BuiltinTypeIds.TOTP,
        "issuer" to "GitHub",
        "account" to "alex",
        "secret" to "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ",
    )

    private val totpOther = detail(
        3L,
        BuiltinTypeIds.TOTP,
        "issuer" to "Example",
        "account" to "other",
        "secret" to "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ",
    )

    @Test
    fun matchesCandidateByLinkedHostDomain() {
        val candidates = OneTimeCodeResolver.candidates(
            listOf(loginGitHub, totpGitHub, totpOther),
            "github.com",
        )

        assertEquals(1, candidates.size)
        assertEquals("2", candidates[0].recordId)
        assertEquals(listOf("github.com"), candidates[0].serviceIdentifiers)
        assertEquals("GitHub · alex", candidates[0].label)
    }

    @Test
    fun matchesCandidateByIssuerLabelWhenNoLinkedHost() {
        val candidates = OneTimeCodeResolver.candidates(
            listOf(loginGitHub, totpGitHub, totpOther),
            "accounts.example.com",
        )

        assertEquals(1, candidates.size)
        assertEquals("3", candidates[0].recordId)
    }

    @Test
    fun returnsAllCandidatesWithoutSiteAndNoneWhenNoMatch() {
        val details = listOf(loginGitHub, totpGitHub, totpOther)
        assertEquals(2, OneTimeCodeResolver.candidates(details, null).size)
        assertTrue(OneTimeCodeResolver.candidates(details, "unmatched.org").isEmpty())
    }

    @Test
    fun generatesCodeForKnownRecordOnly() {
        val details = listOf(loginGitHub, totpGitHub, totpOther)
        assertEquals("287082", OneTimeCodeResolver.generateCode(details, "2", 59L))
        assertNull(OneTimeCodeResolver.generateCode(details, "999", 59L))
        assertNull(OneTimeCodeResolver.generateCode(details, "not-a-number", 59L))
    }
}

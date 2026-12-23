package com.lovelycatv.aster.ui.page.vault

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class VaultHomeUiMapperTest {
    private fun definition(typeId: String, displayName: String) = SchemaTypeDefinition(
        typeId = typeId,
        displayName = displayName,
        version = 1,
        fields = emptyList(),
    )

    private val texts = VaultHomeTexts(
        categoryAll = "All",
        oneTimePassword = "One-time password",
        networkUnionPay = "UnionPay",
        networkOther = "Other",
    )

    @Test
    fun mapsDatabaseItemsToHomeState() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            database.itemDao().insert(
                ItemEntity(
                    id = "item-login",
                    vaultId = "vault_default",
                    typeId = BuiltinTypeIds.LOGIN,
                    title = "Personal email",
                    createdAt = 1L,
                    updatedAt = 2L,
                ),
            )
            database.itemDao().insert(
                ItemEntity(
                    id = "item-card",
                    vaultId = "vault_default",
                    typeId = BuiltinTypeIds.BANK_CARD,
                    title = "Everyday card",
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            )
            database.itemFieldDao().insertAll(
                listOf(
                    ItemFieldEntity(
                        id = "field-email",
                        itemId = "item-login",
                        fieldKey = "email",
                        value = "alex@example.com",
                    ),
                    ItemFieldEntity(
                        id = "field-network",
                        itemId = "item-card",
                        fieldKey = "network",
                        value = "VISA",
                    ),
                    ItemFieldEntity(
                        id = "field-card-number",
                        itemId = "item-card",
                        fieldKey = "card_number",
                        value = "4242 4242 4242 4829",
                    ),
                ),
            )

            val service = ItemService(database)
            val details = service.observeItemDetails("vault_default").first()
            val state = VaultHomeUiMapper.map(
                vaultId = "vault_default",
                vaultName = "默认保险库",
                details = details,
                definitions = listOf(
                    definition(BuiltinTypeIds.LOGIN, "{{schema.aster.login.name}}"),
                    definition(BuiltinTypeIds.TOTP, "{{schema.aster.totp.name}}"),
                    definition(BuiltinTypeIds.BANK_CARD, "{{schema.aster.bank_card.name}}"),
                ),
                texts = texts,
                nowSeconds = 59L,
            )

            assertEquals("默认保险库", state.vaultName)
            assertEquals(2, state.totalCount)
            assertEquals(listOf(2, 1, 0, 1), state.categories.map { it.count })
            assertEquals(
                listOf(null, BuiltinTypeIds.LOGIN, BuiltinTypeIds.TOTP, BuiltinTypeIds.BANK_CARD),
                state.categories.map { it.typeId },
            )
            assertEquals(
                listOf(
                    "All",
                    "{{schema.aster.login.name}}",
                    "{{schema.aster.totp.name}}",
                    "{{schema.aster.bank_card.name}}",
                ),
                state.categories.map { it.label },
            )
            assertEquals(listOf("item-login", "item-card"), state.items.map { it.id })
            assertEquals(listOf("Personal email", "Everyday card"), state.items.map { it.title })
            assertEquals("alex@example.com", state.items[0].subtitle)
            assertEquals("Visa  ••••  4829", state.items[1].subtitle)
        } finally {
            database.close()
        }
    }

    @Test
    fun createItemPersistsItemAndNonBlankFields() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database)
            assertEquals(emptyList(), service.observeItemDetails("vault_default").first())

            service.createItem(
                vaultId = "vault_default",
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf(
                    "username" to "octocat",
                    "password" to "secret",
                    "notes" to "  ",
                ),
                now = 10L,
            )

            val details = service.observeItemDetails("vault_default").first()
            assertEquals(1, details.size)
            assertEquals("GitHub", details[0].item.title)
            assertEquals(setOf("username", "password"), details[0].fields.map { it.fieldKey }.toSet())
            assertEquals("octocat", details[0].fields.first { it.fieldKey == "username" }.value)
        } finally {
            database.close()
        }
    }

    @Test
    fun updateItemReplacesFieldsAndKeepsItemIdentity() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database)
            service.createItem(
                vaultId = "vault_default",
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "octocat", "password" to "secret"),
                now = 10L,
            )
            val itemId = service.observeItemDetails("vault_default").first().single().item.id

            service.updateItem(
                itemId = itemId,
                title = "GitHub work",
                fields = mapOf("username" to "octocat-work", "notes" to ""),
                now = 20L,
            )

            val detail = service.observeItemDetail(itemId).first()
            assertEquals("GitHub work", detail?.item?.title)
            assertEquals(20L, detail?.item?.updatedAt)
            assertEquals(setOf("username"), detail?.fields?.map { it.fieldKey }?.toSet())
            assertEquals("octocat-work", detail?.fields?.single()?.value)
        } finally {
            database.close()
        }
    }

    @Test
    fun showsTotpCodeOnLoginItemLinkedToAuthenticator() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database)
            service.createItem(
                vaultId = "vault_default",
                typeId = BuiltinTypeIds.TOTP,
                title = "GitHub authenticator",
                fields = mapOf(
                    "issuer" to "GitHub",
                    "account" to "alex",
                    "secret" to "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ",
                ),
                now = 1L,
            )
            val totpId = service.observeItemDetails("vault_default").first().single().item.id
            service.createItem(
                vaultId = "vault_default",
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "alex", "password" to "secret", "totp" to totpId),
                now = 2L,
            )

            val details = service.observeItemDetails("vault_default").first()
            val state = VaultHomeUiMapper.map(
                vaultId = "vault_default",
                vaultName = "默认保险库",
                details = details,
                definitions = listOf(
                    definition(BuiltinTypeIds.LOGIN, "{{schema.aster.login.name}}"),
                    definition(BuiltinTypeIds.TOTP, "{{schema.aster.totp.name}}"),
                ),
                texts = texts,
                nowSeconds = 59L,
            )

            val loginItem = state.items.first { item -> item.title == "GitHub" }
            assertEquals("287 082", loginItem.otpCode)
            assertEquals("1s", loginItem.otpSeconds)
        } finally {
            database.close()
        }
    }
}

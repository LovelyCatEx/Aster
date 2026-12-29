package com.lovelycatv.aster.ui.page.main

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.crypto.VaultCrypto
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.VaultSession
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VaultHomeUiMapperTest {
    private fun definition(typeId: String, displayName: String) = SchemaTypeDefinition(
        typeId = typeId,
        displayName = displayName,
        version = 1,
        fields = emptyList(),
    )

    private fun unlockedSession(): VaultSession =
        VaultSession().apply { unlock(VAULT_ID, VaultCrypto.generateDataKey()) }

    private val texts = VaultHomeTexts(
        categoryAll = "All",
        favorites = "Favorites",
        oneTimePassword = "One-time password",
        networkUnionPay = "UnionPay",
        networkOther = "Other",
        folder = "Folder",
    )

    @Test
    fun mapsDatabaseItemsToHomeState() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database, unlockedSession())
            service.createItem(
                vaultId = VAULT_ID,
                typeId = BuiltinTypeIds.BANK_CARD,
                title = "Everyday card",
                fields = mapOf(
                    "network" to "VISA",
                    "card_number" to "4242 4242 4242 4829",
                ),
                now = 1L,
            )
            service.createItem(
                vaultId = VAULT_ID,
                typeId = BuiltinTypeIds.LOGIN,
                title = "Personal email",
                fields = mapOf("email" to "alex@example.com"),
                now = 2L,
            )

            val details = service.observeItemDetails(VAULT_ID).first().details
            val emailItemId = details.first { detail -> detail.item.typeId == BuiltinTypeIds.LOGIN }.item.id
            val cardItemId = details.first { detail -> detail.item.typeId == BuiltinTypeIds.BANK_CARD }.item.id
            val state = VaultHomeUiMapper.map(
                vaultId = VAULT_ID,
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
            assertEquals(listOf(2, 0, 1, 0, 1), state.categories.map { it.count })
            assertEquals(
                listOf(
                    VaultCategoryFilter.All,
                    VaultCategoryFilter.Favorites,
                    VaultCategoryFilter.Type(BuiltinTypeIds.LOGIN),
                    VaultCategoryFilter.Type(BuiltinTypeIds.TOTP),
                    VaultCategoryFilter.Type(BuiltinTypeIds.BANK_CARD),
                ),
                state.categories.map { it.filter },
            )
            assertEquals(
                listOf(
                    "All",
                    "Favorites",
                    "{{schema.aster.login.name}}",
                    "{{schema.aster.totp.name}}",
                    "{{schema.aster.bank_card.name}}",
                ),
                state.categories.map { it.label },
            )
            assertEquals(listOf(emailItemId, cardItemId), state.items.map { it.id })
            assertEquals(listOf("Personal email", "Everyday card"), state.items.map { it.title })
            assertEquals("alex@example.com", state.items[0].subtitle)
            assertEquals("Visa  ••••  4829", state.items[1].subtitle)
        } finally {
            database.close()
        }
    }

    @Test
    fun reorderItemsKeepsManualOrderAndNewItemStaysOnTop() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database, unlockedSession())
            service.createItem(VAULT_ID, BuiltinTypeIds.LOGIN, "First", emptyMap(), 1L)
            service.createItem(VAULT_ID, BuiltinTypeIds.LOGIN, "Second", emptyMap(), 2L)
            service.createItem(VAULT_ID, BuiltinTypeIds.LOGIN, "Third", emptyMap(), 3L)
            val created = service.observeItemDetails(VAULT_ID).first().details
            assertEquals(listOf("Third", "Second", "First"), created.map { it.item.title })

            // 1. 反向排序写入后列表按新顺序输出
            service.reorderItems(created.map { detail -> detail.item.id }.reversed())
            val reordered = service.observeItemDetails(VAULT_ID).first().details
            assertEquals(listOf("First", "Second", "Third"), reordered.map { it.item.title })

            // 2. 新建条目仍然插在列表顶部
            service.createItem(VAULT_ID, BuiltinTypeIds.LOGIN, "Fourth", emptyMap(), 4L)
            val afterCreate = service.observeItemDetails(VAULT_ID).first().details
            assertEquals(
                listOf("Fourth", "First", "Second", "Third"),
                afterCreate.map { it.item.title },
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun createItemPersistsEncryptedTitleAndNonBlankFields() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database, unlockedSession())
            assertEquals(emptyList(), service.observeItemDetails(VAULT_ID).first().details)

            service.createItem(
                vaultId = VAULT_ID,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf(
                    "username" to "octocat",
                    "password" to "secret",
                    "notes" to "  ",
                ),
                now = 10L,
            )

            val details = service.observeItemDetails(VAULT_ID).first().details
            assertEquals(1, details.size)
            assertEquals("GitHub", details[0].item.title)
            assertEquals(setOf("username", "password"), details[0].fields.map { it.fieldKey }.toSet())
            assertEquals("octocat", details[0].fields.first { it.fieldKey == "username" }.value)

            val stored = database.itemDao().findById(details[0].item.id)
            assertTrue(stored != null && stored.titleCiphertext != "GitHub")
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
            val service = ItemService(database, unlockedSession())
            service.createItem(
                vaultId = VAULT_ID,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "octocat", "password" to "secret"),
                now = 10L,
            )
            val itemId = service.observeItemDetails(VAULT_ID).first().details.single().item.id

            service.updateItem(
                itemId = itemId,
                title = "GitHub work",
                fields = mapOf("username" to "octocat-work", "notes" to ""),
                folderId = 0,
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
            val service = ItemService(database, unlockedSession())
            service.createItem(
                vaultId = VAULT_ID,
                typeId = BuiltinTypeIds.TOTP,
                title = "GitHub authenticator",
                fields = mapOf(
                    "issuer" to "GitHub",
                    "account" to "alex",
                    "secret" to "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ",
                ),
                now = 1L,
            )
            val totpId = service.observeItemDetails(VAULT_ID).first().details.single().item.id
            service.createItem(
                vaultId = VAULT_ID,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "alex", "password" to "secret", "totp" to totpId.toString()),
                now = 2L,
            )

            val details = service.observeItemDetails(VAULT_ID).first().details
            val state = VaultHomeUiMapper.map(
                vaultId = VAULT_ID,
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

    @Test
    fun placesFoldersBeforeItemsAndMarksFolderRows() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = ItemService(database, unlockedSession())
            service.createItem(VAULT_ID, BuiltinTypeIds.LOGIN, "First", emptyMap(), 1L)
            service.createItem(VAULT_ID, InternalTypeIds.DIRECTORY, "Work", emptyMap(), 2L)
            val work = service.observeItemDetails(VAULT_ID).first().details
                .first { detail -> detail.item.title == "Work" }
            service.createItem(VAULT_ID, BuiltinTypeIds.LOGIN, "Inner", emptyMap(), 3L, folderId = work.item.id)

            val state = VaultHomeUiMapper.map(
                vaultId = VAULT_ID,
                vaultName = "默认保险库",
                details = service.observeItemDetails(VAULT_ID).first().details,
                definitions = listOf(definition(BuiltinTypeIds.LOGIN, "{{schema.aster.login.name}}")),
                texts = texts,
                nowSeconds = 59L,
            )

            assertEquals(listOf("Work", "Inner", "First"), state.items.map { item -> item.title })
            val folderRow = state.items.first()
            assertEquals(InternalTypeIds.DIRECTORY, folderRow.typeId)
            assertEquals("folder", folderRow.icon)
            assertEquals("Folder", folderRow.subtitle)
            assertEquals(work.item.id, state.items.first { it.title == "Inner" }.folderId)
        } finally {
            database.close()
        }
    }

    private companion object {
        const val VAULT_ID = 1L
    }
}

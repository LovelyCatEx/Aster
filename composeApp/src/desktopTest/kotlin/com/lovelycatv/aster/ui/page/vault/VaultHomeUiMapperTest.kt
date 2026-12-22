package com.lovelycatv.aster.ui.page.vault

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class VaultHomeUiMapperTest {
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
                        value = "visa",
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
            val state = VaultHomeUiMapper.map("vault_default", "默认保险库", details)

            assertEquals("默认保险库", state.vaultName)
            assertEquals(2, state.totalCount)
            assertEquals(listOf(2, 1, 0, 1), state.categories.map { it.count })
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
}

package com.lovelycatv.aster.db.service

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ItemServiceEncryptionTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun persistsCiphertextAndReadsPlaintextThroughUnlockedSession() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id

            itemService.createItem(
                vaultId = vaultId,
                typeId = BuiltinTypeIds.LOGIN,
                title = TITLE,
                fields = mapOf("username" to USERNAME, "password" to SECRET),
                now = 2L,
            )

            // 直接读表校验标题与字段值均为密文
            val storedItem = database.itemDao().allByVault(vaultId).single()
            assertTrue(storedItem.titleCiphertext.isNotEmpty())
            assertNotEquals(TITLE, storedItem.titleCiphertext)
            val storedFields = database.itemFieldDao().observeByItemId(storedItem.id).first()
            assertEquals(setOf("username", "password"), storedFields.map { field -> field.fieldKey }.toSet())
            storedFields.forEach { field ->
                val plaintext = PLAINTEXTS.getValue(field.fieldKey)
                assertTrue(field.valueCiphertext.isNotEmpty())
                assertNotEquals(plaintext, field.valueCiphertext)
            }

            // 观察流返回解密后的明文
            val details = itemService.observeItemDetails(vaultId).first().details
            assertEquals(1, details.size)
            assertEquals(TITLE, details.single().item.title)
            assertEquals(USERNAME, details.single().valueOf("username"))
            assertEquals(SECRET, details.single().valueOf("password"))

            val detail = itemService.observeItemDetail(storedItem.id).first()
            assertEquals(TITLE, detail?.item?.title)
            assertEquals(USERNAME, detail?.fields?.first { field -> field.fieldKey == "username" }?.value)
        } finally {
            database.close()
        }
    }

    @Test
    fun updateItemReencryptsFieldsAndKeepsPlaintextReadable() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id

            itemService.createItem(
                vaultId = vaultId,
                typeId = BuiltinTypeIds.LOGIN,
                title = TITLE,
                fields = mapOf("username" to USERNAME),
                now = 2L,
            )
            val itemId = database.itemDao().allByVault(vaultId).single().id
            val titleBefore = database.itemDao().findById(itemId)?.titleCiphertext
            val fieldValueBefore = database.itemFieldDao().observeByItemId(itemId).first().single().valueCiphertext

            itemService.updateItem(
                itemId = itemId,
                title = "GitLab",
                fields = mapOf("username" to "octocat-work"),
                folderId = 0,
                now = 3L,
            )

            val titleAfter = database.itemDao().findById(itemId)?.titleCiphertext
            val fieldValueAfter = database.itemFieldDao().observeByItemId(itemId).first().single().valueCiphertext
            assertNotEquals(titleBefore, titleAfter)
            assertTrue(titleAfter != null && titleAfter.isNotEmpty())
            assertNotEquals(fieldValueBefore, fieldValueAfter)
            assertTrue(fieldValueAfter.isNotEmpty())

            val detail = itemService.observeItemDetail(itemId).first()
            assertEquals("GitLab", detail?.item?.title)
            assertEquals("octocat-work", detail?.fields?.single()?.value)
        } finally {
            database.close()
        }
    }

    @Test
    fun lockedVaultHidesItemsUntilUnlockedAgain() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id

            itemService.createItem(
                vaultId = vaultId,
                typeId = BuiltinTypeIds.LOGIN,
                title = TITLE,
                fields = mapOf("username" to USERNAME),
                now = 2L,
            )
            val itemId = database.itemDao().allByVault(vaultId).single().id

            vaultService.lockVault(vaultId)
            assertTrue(itemService.observeItemDetails(vaultId).first().details.isEmpty())
            assertNull(itemService.observeItemDetail(itemId).first())

            assertTrue(vaultService.unlockVault(vaultId, PASSWORD))
            val details = itemService.observeItemDetails(vaultId).first().details
            assertEquals(1, details.size)
            assertEquals(TITLE, details.single().item.title)
            assertEquals(USERNAME, details.single().valueOf("username"))
        } finally {
            database.close()
        }
    }

    // 取指定字段键的解密值，字段缺失时测试失败
    private fun ItemDetail.valueOf(fieldKey: String): String? =
        fields.first { field -> field.fieldKey == fieldKey }.value

    private companion object {
        const val PASSWORD = "master-password"
        const val TITLE = "GitHub"
        const val USERNAME = "octocat"
        const val SECRET = "secret"
        val PLAINTEXTS = mapOf("username" to USERNAME, "password" to SECRET)
    }
}

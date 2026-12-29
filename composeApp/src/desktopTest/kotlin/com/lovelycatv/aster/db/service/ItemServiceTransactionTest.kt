package com.lovelycatv.aster.db.service

import androidx.room.Room
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AbortTrigger
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.InternalTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ItemServiceTransactionTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun updateItemKeepsTitleAndFieldsWhenFieldWriteFails() = runBlocking {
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
                title = "GitHub",
                fields = mapOf("username" to "octocat"),
                now = 2L,
            )
            val itemId = database.itemDao().allByVault(vaultId).single().id

            // 字段重写阶段失败时，标题更新与旧字段删除一同回滚
            AbortTrigger.onInsert(database, table = "item_field", condition = "NEW.field_key = 'abort'")
            assertFailsWith<SQLiteException> {
                itemService.updateItem(
                    itemId = itemId,
                    title = "GitLab",
                    fields = mapOf("username" to "other", "abort" to "boom"),
                    folderId = 0,
                    now = 3L,
                )
            }

            val detail = itemService.observeItemDetail(itemId).first()
            assertEquals("GitHub", detail?.item?.title)
            assertEquals(2L, detail?.item?.updatedAt)
            assertEquals(
                mapOf("username" to "octocat"),
                detail?.fields?.associate { field -> field.fieldKey to field.value },
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteFolderWithContentsKeepsSubtreeWhenItemDeleteFails() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id

            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "Work", emptyMap(), 2L)
            val work = itemService.observeItemDetails(vaultId).first().details.single()
            itemService.createItem(
                vaultId,
                BuiltinTypeIds.LOGIN,
                "GitHub",
                mapOf("password" to "secret"),
                3L,
                folderId = work.item.id,
            )
            val github = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "GitHub" }

            // 删除条目阶段失败时，已删除的字段与更早删掉的文件夹一同回滚
            AbortTrigger.onDelete(
                database,
                table = "item",
                condition = "OLD.type_id = '${BuiltinTypeIds.LOGIN}'",
            )
            assertFailsWith<SQLiteException> {
                itemService.deleteFolder(work.item.id, targetFolderId = 0L, deleteContents = true)
            }

            val details = itemService.observeItemDetails(vaultId).first().details
            assertEquals(setOf("Work", "GitHub"), details.map { detail -> detail.item.title }.toSet())
            assertEquals(
                mapOf("password" to "secret"),
                details.first { detail -> detail.item.id == github.item.id }
                    .fields.associate { field -> field.fieldKey to field.value },
            )
            assertTrue(database.itemFieldDao().allByItemIds(listOf(github.item.id)).isNotEmpty())
        } finally {
            database.close()
        }
    }

    private companion object {
        const val PASSWORD = "master-password"
    }
}

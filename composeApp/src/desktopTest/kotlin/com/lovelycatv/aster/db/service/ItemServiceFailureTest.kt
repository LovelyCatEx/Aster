package com.lovelycatv.aster.db.service

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.InternalTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ItemServiceFailureTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun writesToLockedVaultReportFailure() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id
            assertTrue(
                itemService.createItem(
                    vaultId = vaultId,
                    typeId = BuiltinTypeIds.LOGIN,
                    title = "GitHub",
                    fields = mapOf("username" to "octocat"),
                    now = 2L,
                ),
            )
            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "Work", emptyMap(), 3L)
            val details = itemService.observeItemDetails(vaultId).first().details
            val login = details.first { detail -> detail.item.title == "GitHub" }
            val folder = details.first { detail -> detail.item.title == "Work" }

            vaultService.lockVault(vaultId)

            assertFalse(
                itemService.createItem(
                    vaultId = vaultId,
                    typeId = BuiltinTypeIds.LOGIN,
                    title = "GitLab",
                    fields = emptyMap(),
                    now = 4L,
                ),
            )
            assertFalse(
                itemService.updateItem(
                    itemId = login.item.id,
                    title = "GitLab",
                    fields = emptyMap(),
                    folderId = 0L,
                    now = 4L,
                ),
            )
            assertFalse(itemService.deleteFolder(folder.item.id, targetFolderId = 0L, deleteContents = true))
            assertEquals(2, database.itemDao().countByVault(vaultId))
        } finally {
            database.close()
        }
    }

    @Test
    fun observeItemDetailsCountsUndecryptableItems() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id
            itemService.createItem(vaultId, BuiltinTypeIds.LOGIN, "GitHub", mapOf("username" to "octocat"), 2L)
            itemService.createItem(vaultId, BuiltinTypeIds.NOTE, "Recovery", emptyMap(), 3L)
            val corrupted = database.itemDao().allByVault(vaultId).first { item -> item.typeId == BuiltinTypeIds.NOTE }

            // 标题校验值被改写后该条目无法解密，列表只保留可解密条目并报告丢弃数量
            database.itemDao().updateContent(
                itemId = corrupted.id,
                titleIv = corrupted.titleIv,
                titleCiphertext = corrupted.titleCiphertext,
                titleMac = corrupted.titleMac.reversed(),
                typeVersion = corrupted.typeVersion,
                folderId = corrupted.folderId,
                updatedAt = corrupted.updatedAt,
            )

            val result = itemService.observeItemDetails(vaultId).first()
            assertEquals(listOf("GitHub"), result.details.map { detail -> detail.item.title })
            assertEquals(1, result.undecryptableCount)
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteFolderWithContentsTerminatesOnFolderCycle() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id
            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "A", emptyMap(), 2L)
            val first = itemService.observeItemDetails(vaultId).first().details.single()
            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "B", emptyMap(), 3L, folderId = first.item.id)
            val second = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "B" }

            // 直接改写文件夹归属构成环，遍历子树时不能无限展开
            database.itemDao().updateFolder(itemId = first.item.id, folderId = second.item.id)
            assertTrue(itemService.deleteFolder(first.item.id, targetFolderId = 0L, deleteContents = true))

            assertTrue(itemService.observeItemDetails(vaultId).first().details.isEmpty())
        } finally {
            database.close()
        }
    }

    private companion object {
        const val PASSWORD = "master-password"
    }
}

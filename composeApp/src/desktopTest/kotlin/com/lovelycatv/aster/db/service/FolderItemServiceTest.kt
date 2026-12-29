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
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FolderItemServiceTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun createsFolderAndNestsItems() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val vaultId = created.vault.id

            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "Work", emptyMap(), 2L)
            val folder = itemService.observeItemDetails(vaultId).first().details.single()
            assertEquals(InternalTypeIds.DIRECTORY, folder.item.typeId)
            assertEquals(0L, folder.item.folderId)

            itemService.createItem(
                vaultId,
                BuiltinTypeIds.LOGIN,
                "GitHub",
                mapOf("password" to "secret"),
                3L,
                folderId = folder.item.id,
            )
            val child = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "GitHub" }
            assertEquals(folder.item.id, child.item.folderId)
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteItemOnFolderMovesChildrenToParent() = runBlocking {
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
            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "Sub", emptyMap(), 3L, folderId = work.item.id)
            val sub = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "Sub" }
            itemService.createItem(vaultId, BuiltinTypeIds.LOGIN, "GitHub", emptyMap(), 4L, folderId = sub.item.id)

            itemService.deleteItem(sub.item.id)

            val afterDelete = itemService.observeItemDetails(vaultId).first().details
            val github = afterDelete.first { detail -> detail.item.title == "GitHub" }
            assertEquals(work.item.id, github.item.folderId)
            assertTrue(afterDelete.none { detail -> detail.item.id == sub.item.id })
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteFolderMovesChildrenToChosenFolder() = runBlocking {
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
            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "Sub", emptyMap(), 3L, folderId = work.item.id)
            val sub = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "Sub" }
            itemService.createItem(vaultId, BuiltinTypeIds.LOGIN, "GitHub", emptyMap(), 4L, folderId = sub.item.id)

            itemService.deleteFolder(sub.item.id, targetFolderId = work.item.id, deleteContents = false)

            val afterDelete = itemService.observeItemDetails(vaultId).first().details
            assertEquals(work.item.id, afterDelete.first { it.item.title == "GitHub" }.item.folderId)
            assertTrue(afterDelete.none { detail -> detail.item.id == sub.item.id })
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteFolderWithContentsRemovesSubtree() = runBlocking {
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
            itemService.createItem(vaultId, InternalTypeIds.DIRECTORY, "Sub", emptyMap(), 3L, folderId = work.item.id)
            val sub = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "Sub" }
            itemService.createItem(
                vaultId,
                BuiltinTypeIds.LOGIN,
                "GitHub",
                mapOf("password" to "secret"),
                4L,
                folderId = sub.item.id,
            )
            val github = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "GitHub" }

            itemService.deleteFolder(work.item.id, targetFolderId = 0L, deleteContents = true)

            assertTrue(itemService.observeItemDetails(vaultId).first().details.isEmpty())
            assertTrue(database.itemFieldDao().allByItemIds(listOf(github.item.id)).isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun updateItemMovesItemBetweenFolders() = runBlocking {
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
            itemService.createItem(vaultId, BuiltinTypeIds.LOGIN, "GitHub", emptyMap(), 3L)
            val github = itemService.observeItemDetails(vaultId).first().details
                .first { detail -> detail.item.title == "GitHub" }

            itemService.updateItem(
                itemId = github.item.id,
                title = "GitHub",
                fields = emptyMap(),
                folderId = work.item.id,
                now = 4L,
            )

            assertEquals(
                work.item.id,
                itemService.observeItemDetails(vaultId).first().details
                    .first { detail -> detail.item.id == github.item.id }
                    .item.folderId,
            )
        } finally {
            database.close()
        }
    }

    private companion object {
        const val PASSWORD = "master-password"
    }
}

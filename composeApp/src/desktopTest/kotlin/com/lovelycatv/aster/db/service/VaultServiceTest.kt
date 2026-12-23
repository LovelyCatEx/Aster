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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VaultServiceTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun createsVaultAndRejectsBlankOrDuplicateName() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database)

            val blank = service.createVault("   ", now = 1L)
            assertEquals(VaultCreationResult.BlankName, blank)

            val created = service.createVault("  Work  ", now = 2L)
            assertIs<VaultCreationResult.Created>(created)
            assertEquals("Work", created.vault.name)

            val duplicate = service.createVault("Work", now = 3L)
            assertEquals(VaultCreationResult.DuplicateName, duplicate)
            assertEquals(1, service.listVaults().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun renamesVaultAndRejectsDuplicateName() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database)
            val personal = service.createVault("Personal", now = 1L)
            assertIs<VaultCreationResult.Created>(personal)
            val work = service.createVault("Work", now = 2L)
            assertIs<VaultCreationResult.Created>(work)

            val blank = service.renameVault(personal.vault.id, "  ", now = 3L)
            assertEquals(VaultCreationResult.BlankName, blank)

            val duplicate = service.renameVault(work.vault.id, personal.vault.name, now = 4L)
            assertEquals(VaultCreationResult.DuplicateName, duplicate)

            val renamed = service.renameVault(personal.vault.id, "  Home  ", now = 5L)
            assertIs<VaultCreationResult.Renamed>(renamed)
            assertEquals("Home", renamed.vault.name)
            assertEquals(personal.vault.id, renamed.vault.id)
            assertEquals(5L, renamed.vault.updatedAt)
            assertEquals(
                "Home",
                service.listVaults().first { vault -> vault.id == personal.vault.id }.name,
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun deletesVaultWithItemsAndFields() = runBlocking {
        val database = createDatabase()
        try {
            val vaultService = VaultService(database)
            val itemService = ItemService(database)
            val personal = vaultService.createVault("Personal", now = 1L)
            assertIs<VaultCreationResult.Created>(personal)
            val work = vaultService.createVault("Work", now = 2L)
            assertIs<VaultCreationResult.Created>(work)
            itemService.createItem(
                vaultId = work.vault.id,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "octocat", "password" to "secret"),
                now = 3L,
            )
            itemService.createItem(
                vaultId = personal.vault.id,
                typeId = BuiltinTypeIds.LOGIN,
                title = "Personal",
                fields = mapOf("username" to "alex"),
                now = 4L,
            )
            val workItemId = database.itemDao().allByVault(work.vault.id).single().id

            val deleted = vaultService.deleteVault(work.vault.id)
            assertIs<VaultCreationResult.Deleted>(deleted)
            assertEquals(personal.vault.id, deleted.fallbackVaultId)
            assertEquals(listOf(personal.vault.id), vaultService.listVaults().map { vault -> vault.id })
            assertTrue(database.itemDao().allByVault(work.vault.id).isEmpty())
            assertTrue(database.itemFieldDao().observeByItemId(workItemId).first().isEmpty())
            assertEquals(1, vaultService.itemCount(personal.vault.id))
        } finally {
            database.close()
        }
    }

    @Test
    fun deletesLastVaultAndLeavesNoCurrentVault() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database)
            val only = service.createVault("Personal", now = 1L)
            assertIs<VaultCreationResult.Created>(only)

            val deleted = service.deleteVault(only.vault.id)
            assertIs<VaultCreationResult.Deleted>(deleted)
            assertNull(deleted.fallbackVaultId)
            assertTrue(service.listVaults().isEmpty())
            assertNull(service.currentVault())
        } finally {
            database.close()
        }
    }

    @Test
    fun keepsSelectedVaultAcrossServiceInstances() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database)
            service.createVault("Personal", now = 1L)
            val work = service.createVault("Work", now = 2L)
            assertIs<VaultCreationResult.Created>(work)
            service.selectVault(work.vault.id)

            val reopened = VaultService(database)
            assertEquals(work.vault.id, reopened.currentVault()?.id)
        } finally {
            database.close()
        }
    }

    @Test
    fun fallsBackToEarliestVaultWhenSelectedVaultDeleted() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database)
            val personal = service.createVault("Personal", now = 1L)
            assertIs<VaultCreationResult.Created>(personal)
            val work = service.createVault("Work", now = 2L)
            assertIs<VaultCreationResult.Created>(work)
            service.selectVault(work.vault.id)

            val deleted = service.deleteVault(work.vault.id)
            assertIs<VaultCreationResult.Deleted>(deleted)
            assertEquals(personal.vault.id, service.currentVault()?.id)
        } finally {
            database.close()
        }
    }
}

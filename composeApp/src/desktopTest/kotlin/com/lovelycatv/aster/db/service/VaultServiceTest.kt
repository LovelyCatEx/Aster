package com.lovelycatv.aster.db.service

import androidx.room.Room
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AbortTrigger
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.VaultKeyWrapperType
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
            val service = VaultService(database, VaultSession())

            val blank = service.createVault("   ", PASSWORD, now = 1L)
            assertEquals(VaultCreationResult.BlankName, blank)

            val emptyPassword = service.createVault("Work", "  ", now = 1L)
            assertEquals(VaultCreationResult.EmptyPassword, emptyPassword)

            val created = service.createVault("  Work  ", PASSWORD, now = 2L)
            assertIs<VaultCreationResult.Created>(created)
            assertEquals("Work", created.vault.name)
            assertNull(database.vaultKeyDao().find(created.vault.id, VaultKeyWrapperType.SYSTEM))
            assertNull(service.biometricStatus(created.vault.id))
            assertEquals(BiometricStatus.UNAVAILABLE, service.setBiometricUnlock(created.vault.id, true, 3L))
            assertNull(service.systemUnlockMethod(created.vault.id))

            val duplicate = service.createVault("Work", PASSWORD, now = 3L)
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
            val service = VaultService(database, VaultSession())
            val personal = service.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(personal)
            val work = service.createVault("Work", PASSWORD, now = 2L)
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
    fun unlocksVaultWithMasterPassword() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            val created = service.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            assertTrue(service.isVaultUnlocked(created.vault.id))

            service.lockVault(created.vault.id)
            assertTrue(!service.isVaultUnlocked(created.vault.id))

            assertTrue(!service.unlockVault(created.vault.id, "wrong-password"))
            assertTrue(!service.isVaultUnlocked(created.vault.id))

            assertTrue(service.unlockVault(created.vault.id, PASSWORD))
            assertTrue(service.isVaultUnlocked(created.vault.id))
        } finally {
            database.close()
        }
    }

    @Test
    fun deletesVaultWithItemsAndFields() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val personal = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(personal)
            val work = vaultService.createVault("Work", PASSWORD, now = 2L)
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
            assertTrue(database.vaultKeyDao().find(work.vault.id, VaultKeyWrapperType.PASSWORD) != null)

            val deleted = vaultService.deleteVault(work.vault.id, "wrong-password")
            assertEquals(VaultCreationResult.WrongPassword, deleted)
            assertEquals(2, vaultService.listVaults().size)
            assertEquals(1, vaultService.itemCount(work.vault.id))
            assertTrue(database.vaultKeyDao().find(work.vault.id, VaultKeyWrapperType.PASSWORD) != null)

            val deletedOk = vaultService.deleteVault(work.vault.id, PASSWORD)
            assertIs<VaultCreationResult.Deleted>(deletedOk)
            assertEquals(personal.vault.id, deletedOk.fallbackVaultId)
            assertEquals(listOf(personal.vault.id), vaultService.listVaults().map { vault -> vault.id })
            assertTrue(database.itemDao().allByVault(work.vault.id).isEmpty())
            assertTrue(database.itemFieldDao().observeByItemId(workItemId).first().isEmpty())
            assertNull(database.vaultKeyDao().find(work.vault.id, VaultKeyWrapperType.PASSWORD))
            assertTrue(!vaultService.isVaultUnlocked(work.vault.id))
            assertEquals(1, vaultService.itemCount(personal.vault.id))
        } finally {
            database.close()
        }
    }

    @Test
    fun deletesLastVaultAndLeavesNoCurrentVault() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            val only = service.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(only)

            val deleted = service.deleteVault(only.vault.id, PASSWORD)
            assertIs<VaultCreationResult.Deleted>(deleted)
            assertNull(deleted.fallbackVaultId)
            assertTrue(service.listVaults().isEmpty())
            assertNull(service.currentVault())
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteRejectsUnknownVault() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            assertEquals(VaultCreationResult.NotFound, service.deleteVault(999L, PASSWORD))
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteRejectsBlankPassword() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            val created = service.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)

            val deleted = service.deleteVault(created.vault.id, "   ")
            assertEquals(VaultCreationResult.EmptyPassword, deleted)
            assertEquals(1, service.listVaults().size)
            assertTrue(database.vaultKeyDao().find(created.vault.id, VaultKeyWrapperType.PASSWORD) != null)
        } finally {
            database.close()
        }
    }

    @Test
    fun keepsSelectedVaultAcrossServiceInstances() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            service.createVault("Personal", PASSWORD, now = 1L)
            val work = service.createVault("Work", PASSWORD, now = 2L)
            assertIs<VaultCreationResult.Created>(work)
            service.selectVault(work.vault.id)

            val reopened = VaultService(database, VaultSession())
            assertEquals(work.vault.id, reopened.currentVault()?.id)
        } finally {
            database.close()
        }
    }

    @Test
    fun fallsBackToEarliestVaultWhenSelectedVaultDeleted() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            val personal = service.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(personal)
            val work = service.createVault("Work", PASSWORD, now = 2L)
            assertIs<VaultCreationResult.Created>(work)
            service.selectVault(work.vault.id)

            val deleted = service.deleteVault(work.vault.id, PASSWORD)
            assertIs<VaultCreationResult.Deleted>(deleted)
            assertEquals(personal.vault.id, service.currentVault()?.id)
        } finally {
            database.close()
        }
    }

    @Test
    fun systemKeyUnlockIsUnavailableOnDesktop() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            val created = service.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            assertNull(service.systemUnlockMethod(created.vault.id))

            service.lockVault(created.vault.id)
            assertTrue(!service.unlockVaultWithSystemKey(created.vault.id))
            assertTrue(!service.isVaultUnlocked(created.vault.id))
        } finally {
            database.close()
        }
    }

    @Test
    fun changeMasterPasswordRepackagesSameDataKey() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val created = vaultService.createVault("Personal", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            itemService.createItem(
                vaultId = created.vault.id,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "octocat"),
                now = 2L,
            )

            assertEquals(
                VaultCreationResult.EmptyPassword,
                vaultService.changeMasterPassword(created.vault.id, "   ", NEW_PASSWORD, now = 3L),
            )
            assertEquals(
                VaultCreationResult.EmptyPassword,
                vaultService.changeMasterPassword(created.vault.id, PASSWORD, "   ", now = 3L),
            )
            assertEquals(
                VaultCreationResult.WrongPassword,
                vaultService.changeMasterPassword(created.vault.id, "wrong-password", NEW_PASSWORD, now = 3L),
            )

            val changed = vaultService.changeMasterPassword(created.vault.id, PASSWORD, NEW_PASSWORD, now = 4L)
            assertEquals(VaultCreationResult.PasswordChanged, changed)

            val newSession = VaultSession()
            val reopened = VaultService(database, newSession)
            assertTrue(!reopened.unlockVault(created.vault.id, PASSWORD))
            assertTrue(reopened.unlockVault(created.vault.id, NEW_PASSWORD))
            val details = ItemService(database, newSession).observeItemDetails(created.vault.id).first().details
            assertEquals("GitHub", details.single().item.title)
            assertEquals("octocat", details.single().fields.single().value)
        } finally {
            database.close()
        }
    }

    @Test
    fun changeMasterPasswordRejectsUnknownVault() = runBlocking {
        val database = createDatabase()
        try {
            val service = VaultService(database, VaultSession())
            assertEquals(
                VaultCreationResult.NotFound,
                service.changeMasterPassword(999L, PASSWORD, NEW_PASSWORD, now = 1L),
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun deleteVaultRollsBackAllTablesWhenVaultDeleteFails() = runBlocking {
        val database = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(database, session)
            val itemService = ItemService(database, session)
            val work = vaultService.createVault("Work", PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(work)
            itemService.createItem(
                vaultId = work.vault.id,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "octocat"),
                now = 2L,
            )
            val itemId = database.itemDao().allByVault(work.vault.id).single().id

            // 删除库记录阶段失败时，已删的字段、条目与密钥包装一同回滚
            AbortTrigger.onDelete(database, table = "vault", condition = "OLD.name = 'Work'")
            assertFailsWith<SQLiteException> {
                vaultService.deleteVault(work.vault.id, PASSWORD)
            }

            assertEquals(1, vaultService.listVaults().size)
            assertEquals(1, vaultService.itemCount(work.vault.id))
            assertTrue(database.itemFieldDao().allByItemIds(listOf(itemId)).isNotEmpty())
            assertTrue(database.vaultKeyDao().find(work.vault.id, VaultKeyWrapperType.PASSWORD) != null)
            assertTrue(vaultService.isVaultUnlocked(work.vault.id))
        } finally {
            database.close()
        }
    }

    private companion object {
        const val PASSWORD = "master-password"
        const val NEW_PASSWORD = "new-master-password"
    }
}

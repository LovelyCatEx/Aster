package com.lovelycatv.aster.backup

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.db.service.VaultSession
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackupServiceTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun exportsVaultAndImportsIntoNewVault() = runBlocking {
        val source = createDatabase()
        val target = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(source, session)
            val itemService = ItemService(source, session)
            val created = vaultService.createVault("Personal", MASTER_PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            itemService.createItem(
                vaultId = created.vault.id,
                typeId = BuiltinTypeIds.LOGIN,
                title = "GitHub",
                fields = mapOf("username" to "octocat", "password" to "secret"),
                now = 2L,
            )
            itemService.createItem(
                vaultId = created.vault.id,
                typeId = BuiltinTypeIds.NOTE,
                title = "Recovery",
                fields = mapOf("content" to "hello"),
                now = 3L,
            )

            val content = assertNotNull(BackupService(source).exportVault(created.vault.id, now = 4L))
            assertTrue(content.contains("aster-backup"))

            val targetSession = VaultSession()
            val result = BackupService(target).importBackup(content, now = 5L)
            assertIs<BackupImportResult.Success>(result)
            assertEquals(listOf("Personal"), result.vaultNames)
            assertEquals(2, result.itemCount)

            val targetVaultService = VaultService(target, targetSession)
            val imported = targetVaultService.listVaults().single()
            assertEquals("Personal", imported.name)
            assertTrue(targetVaultService.unlockVault(imported.id, MASTER_PASSWORD))
            val details = ItemService(target, targetSession).observeItemDetails(imported.id).first()
            assertEquals(setOf("GitHub", "Recovery"), details.map { detail -> detail.item.title }.toSet())
            val github = details.first { detail -> detail.item.title == "GitHub" }
            assertEquals(
                mapOf("username" to "octocat", "password" to "secret"),
                github.fields.associate { field -> field.fieldKey to field.value },
            )
        } finally {
            source.close()
            target.close()
        }
    }

    @Test
    fun renamesImportedVaultWhenNameIsTaken() = runBlocking {
        val source = createDatabase()
        val target = createDatabase()
        try {
            val session = VaultSession()
            val created = VaultService(source, session).createVault("Personal", MASTER_PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val content = assertNotNull(BackupService(source).exportVault(created.vault.id, now = 2L))

            VaultService(target, VaultSession()).createVault("Personal", MASTER_PASSWORD, now = 3L)
            val importer = BackupService(target)
            val first = importer.importBackup(content, now = 4L)
            assertIs<BackupImportResult.Success>(first)
            assertEquals(listOf("Personal (2)"), first.vaultNames)

            val second = importer.importBackup(content, now = 5L)
            assertIs<BackupImportResult.Success>(second)
            assertEquals(listOf("Personal (3)"), second.vaultNames)
        } finally {
            source.close()
            target.close()
        }
    }

    @Test
    fun rejectsInvalidNewerEmptyAndMalformedBackups() = runBlocking {
        val database = createDatabase()
        try {
            val importer = BackupService(database)
            assertEquals(
                BackupImportResult.InvalidFile,
                importer.importBackup("not-a-backup", now = 1L),
            )
            val newer = """{"format":"aster-backup","version":99,"createdAt":1,"vaults":[]}"""
            assertEquals(
                BackupImportResult.UnsupportedVersion,
                importer.importBackup(newer, now = 2L),
            )
            val empty = """{"format":"aster-backup","version":1,"createdAt":1,"vaults":[]}"""
            assertEquals(BackupImportResult.EmptyBackup, importer.importBackup(empty, now = 3L))
            val malformed = """{"format":"aster-backup","version":1,"createdAt":1,"vaults":[
                {"name":"Personal","createdAt":1,"updatedAt":1,"keyWrapper":"broken"}
            ]}"""
            assertEquals(BackupImportResult.InvalidFile, importer.importBackup(malformed, now = 4L))
            assertTrue(VaultService(database, VaultSession()).listVaults().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun exportRejectsUnknownVault() = runBlocking {
        val database = createDatabase()
        try {
            assertNull(BackupService(database).exportVault("vault-missing", now = 1L))
        } finally {
            database.close()
        }
    }

    @Test
    fun importsDefinitionsOnlyWhenVersionIsNewer() = runBlocking {
        val source = createDatabase()
        val target = createDatabase()
        try {
            val session = VaultSession()
            val created = VaultService(source, session).createVault("Personal", MASTER_PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            source.typeDefinitionDao().insert(
                TypeDefinitionEntity(id = "custom.newer", version = 2, dsl = "newer", createdAt = 1L, updatedAt = 1L),
            )
            source.typeDefinitionDao().insert(
                TypeDefinitionEntity(id = "custom.older", version = 1, dsl = "older", createdAt = 1L, updatedAt = 1L),
            )
            target.typeDefinitionDao().insert(
                TypeDefinitionEntity(id = "custom.older", version = 3, dsl = "local", createdAt = 1L, updatedAt = 1L),
            )
            val content = assertNotNull(BackupService(source).exportVault(created.vault.id, now = 2L))

            val result = BackupService(target).importBackup(content, now = 3L)
            assertIs<BackupImportResult.Success>(result)
            assertEquals(2, target.typeDefinitionDao().byId("custom.newer")?.version)
            assertEquals(3, target.typeDefinitionDao().byId("custom.older")?.version)
            assertEquals("local", target.typeDefinitionDao().byId("custom.older")?.dsl)
        } finally {
            source.close()
            target.close()
        }
    }

    private companion object {
        const val MASTER_PASSWORD = "master-password"
    }
}

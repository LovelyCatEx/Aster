package com.lovelycatv.aster.backup

import androidx.room.Room
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AbortTrigger
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.db.entity.VaultKeyWrapperType
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.db.service.VaultSession
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.InternalTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
            val details = ItemService(target, targetSession).observeItemDetails(imported.id).first().details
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
    fun rejectsInvalidEmptyAndMalformedBackups() = runBlocking {
        val database = createDatabase()
        try {
            val importer = BackupService(database)
            assertEquals(
                BackupImportResult.InvalidFile,
                importer.importBackup("not-a-backup", now = 1L),
            )
            val empty = """{"format":"aster-backup","createdAt":1,"vaults":[]}"""
            assertEquals(BackupImportResult.EmptyBackup, importer.importBackup(empty, now = 2L))
            val malformed = """{"format":"aster-backup","createdAt":1,"vaults":[
                {"name":"Personal","createdAt":1,"updatedAt":1,"keyWrapper":"broken"}
            ]}"""
            assertEquals(BackupImportResult.InvalidFile, importer.importBackup(malformed, now = 3L))
            assertTrue(VaultService(database, VaultSession()).listVaults().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun exportRejectsUnknownVault() = runBlocking {
        val database = createDatabase()
        try {
            assertNull(BackupService(database).exportVault(999L, now = 1L))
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
                TypeDefinitionEntity(typeId = "custom.newer", version = 2, dsl = "newer", createdAt = 1L, updatedAt = 1L),
            )
            source.typeDefinitionDao().insert(
                TypeDefinitionEntity(typeId = "custom.older", version = 1, dsl = "older", createdAt = 1L, updatedAt = 1L),
            )
            target.typeDefinitionDao().insert(
                TypeDefinitionEntity(typeId = "custom.older", version = 3, dsl = "local", createdAt = 1L, updatedAt = 1L),
            )
            val content = assertNotNull(BackupService(source).exportVault(created.vault.id, now = 2L))

            val result = BackupService(target).importBackup(content, now = 3L)
            assertIs<BackupImportResult.Success>(result)
            assertEquals(2, target.typeDefinitionDao().byTypeId("custom.newer")?.version)
            assertEquals(3, target.typeDefinitionDao().byTypeId("custom.older")?.version)
            assertEquals("local", target.typeDefinitionDao().byTypeId("custom.older")?.dsl)
        } finally {
            source.close()
            target.close()
        }
    }

    @Test
    fun preservesFolderHierarchyAcrossExportAndImport() = runBlocking {
        val source = createDatabase()
        val target = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(source, session)
            val itemService = ItemService(source, session)
            val created = vaultService.createVault("Personal", MASTER_PASSWORD, now = 1L)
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
                mapOf("username" to "octocat"),
                4L,
                folderId = sub.item.id,
            )

            // 目标库先占用主键，导入后的条目主键与导出库不再一致
            val targetSession = VaultSession()
            val targetVaultService = VaultService(target, targetSession)
            val seed = targetVaultService.createVault("Seed", MASTER_PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(seed)
            val targetItemService = ItemService(target, targetSession)
            repeat(3) { index ->
                targetItemService.createItem(
                    seed.vault.id,
                    BuiltinTypeIds.NOTE,
                    "Seed $index",
                    emptyMap(),
                    2L,
                )
            }

            val content = assertNotNull(BackupService(source).exportVault(vaultId, now = 5L))
            val result = BackupService(target).importBackup(content, now = 6L)
            assertIs<BackupImportResult.Success>(result)

            val imported = targetVaultService.listVaults().first { vault -> vault.name == "Personal" }
            assertTrue(targetVaultService.unlockVault(imported.id, MASTER_PASSWORD))
            val details = targetItemService.observeItemDetails(imported.id).first().details
            assertEquals(3, details.size)
            val importedWork = details.first { detail -> detail.item.title == "Work" }
            val importedSub = details.first { detail -> detail.item.title == "Sub" }
            val importedGithub = details.first { detail -> detail.item.title == "GitHub" }
            assertEquals(0L, importedWork.item.folderId)
            assertEquals(importedWork.item.id, importedSub.item.folderId)
            assertEquals(importedSub.item.id, importedGithub.item.folderId)
            assertTrue(importedWork.item.id != work.item.id)
        } finally {
            source.close()
            target.close()
        }
    }

    @Test
    fun continuesIndexWhenImportedNameAlreadyCarriesOne() = runBlocking {
        val source = createDatabase()
        val target = createDatabase()
        try {
            val created = VaultService(source, VaultSession()).createVault("Personal (2)", MASTER_PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            val content = assertNotNull(BackupService(source).exportVault(created.vault.id, now = 2L))

            VaultService(target, VaultSession()).createVault("Personal", MASTER_PASSWORD, now = 3L)
            val importer = BackupService(target)
            val first = importer.importBackup(content, now = 4L)
            assertIs<BackupImportResult.Success>(first)
            assertEquals(listOf("Personal (2)"), first.vaultNames)

            // 已有 Personal 与 Personal (2) 时从该序号往后递增，不叠加后缀
            val second = importer.importBackup(content, now = 5L)
            assertIs<BackupImportResult.Success>(second)
            assertEquals(listOf("Personal (3)"), second.vaultNames)
        } finally {
            source.close()
            target.close()
        }
    }

    @Test
    fun importRollsBackEveryTableWhenFieldWriteFails() = runBlocking {
        val source = createDatabase()
        val target = createDatabase()
        try {
            val session = VaultSession()
            val vaultService = VaultService(source, session)
            val itemService = ItemService(source, session)
            val created = vaultService.createVault("Personal", MASTER_PASSWORD, now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            itemService.createItem(
                created.vault.id,
                BuiltinTypeIds.LOGIN,
                "GitHub",
                mapOf("username" to "octocat", "abort" to "boom"),
                now = 2L,
            )
            val content = assertNotNull(BackupService(source).exportVault(created.vault.id, now = 3L))

            // 字段写入阶段失败时，已写入的库、密钥包装与条目全部回滚
            AbortTrigger.onInsert(target, table = "item_field", condition = "NEW.field_key = 'abort'")
            assertFailsWith<SQLiteException> {
                BackupService(target).importBackup(content, now = 4L)
            }

            assertTrue(target.vaultDao().all().isEmpty())
            assertEquals(0, target.itemDao().countByVault(1L))
            assertNull(target.vaultKeyDao().find(1L, VaultKeyWrapperType.PASSWORD))
        } finally {
            source.close()
            target.close()
        }
    }

    private companion object {
        const val MASTER_PASSWORD = "master-password"
    }
}

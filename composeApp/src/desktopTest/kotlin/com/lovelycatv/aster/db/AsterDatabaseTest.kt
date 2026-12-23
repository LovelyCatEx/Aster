package com.lovelycatv.aster.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.service.VaultCreationResult
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.db.service.VaultSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class AsterDatabaseTest {
    @Test
    fun currentVaultIsNullUntilVaultCreated() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = VaultService(database, VaultSession())
            assertNull(service.currentVault())

            val created = service.createVault("Personal", "master-password", now = 1L)
            assertIs<VaultCreationResult.Created>(created)
            assertEquals(created.vault, service.currentVault())
            assertEquals(listOf(created.vault), service.listVaults())
        } finally {
            database.close()
        }
    }
}

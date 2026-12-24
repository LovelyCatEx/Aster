package com.lovelycatv.aster.db.service

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.dsl.BuiltinTypeCatalog
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class TypeDefinitionServiceTest {
    @Test
    fun syncsBuiltinsAndUpdatesOnlyOnDifference() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val dao = database.typeDefinitionDao()
            val service = TypeDefinitionService(dao, database.enumDefinitionDao())
            EnumDefinitionService(database.enumDefinitionDao()).syncBuiltinDefinitions(
                BuiltinTypeCatalog.readAllEnums(),
                now = 10L,
            )
            val builtins = BuiltinTypeCatalog.readAll()
            service.syncBuiltinDefinitions(builtins, now = 10L)
            val initial = dao.all()
            assertEquals(BuiltinTypeCatalog.definitions.size, initial.size)
            val loginBefore = dao.byTypeId(BuiltinTypeIds.LOGIN)
            assertNotNull(loginBefore)
            assertEquals(10L, loginBefore.updatedAt)

            service.syncBuiltinDefinitions(builtins, now = 20L)
            assertEquals(loginBefore, dao.byTypeId(BuiltinTypeIds.LOGIN))

            dao.insert(
                loginBefore.copy(
                    version = 0,
                    dsl = "type(typeId = \"aster.login\", label = \"登录凭证\") version 0 {}",
                    updatedAt = 5L,
                ),
            )
            service.syncBuiltinDefinitions(builtins, now = 30L)
            val loginAfter = dao.byTypeId(BuiltinTypeIds.LOGIN)
            assertNotNull(loginAfter)
            assertEquals(loginBefore.version, loginAfter.version)
            assertEquals(loginBefore.dsl, loginAfter.dsl)
            assertEquals(loginBefore.createdAt, loginAfter.createdAt)
            assertEquals(30L, loginAfter.updatedAt)

            val parsed = service.getDefinition(BuiltinTypeIds.LOGIN)
            assertNotNull(parsed)
            assertEquals(BuiltinTypeIds.LOGIN, parsed.typeId)
            assertNull(service.getDefinition("aster.missing"))
        } finally {
            database.close()
        }
    }
}

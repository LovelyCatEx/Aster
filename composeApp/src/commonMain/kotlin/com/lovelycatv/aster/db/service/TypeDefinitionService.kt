package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.dao.TypeDefinitionDao
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.dsl.BuiltinTypeCatalog
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaTypeDefinition

class TypeDefinitionService(private val typeDefinitionDao: TypeDefinitionDao) {
    suspend fun syncBuiltinDefinitions(now: Long) {
        val builtins = BuiltinTypeCatalog.readAll()
        builtins.forEach { (typeId, dsl) ->
            val parsed = SchemaDefinitionParser.parse(dsl)
            val existing = typeDefinitionDao.byId(typeId)
            when {
                existing == null -> {
                    typeDefinitionDao.insert(
                        TypeDefinitionEntity(
                            id = typeId,
                            version = parsed.version,
                            dsl = dsl,
                            createdAt = now,
                            updatedAt = now,
                        ),
                    )
                }
                existing.version != parsed.version || existing.dsl != dsl -> {
                    typeDefinitionDao.insert(
                        existing.copy(
                            version = parsed.version,
                            dsl = dsl,
                            updatedAt = now,
                        ),
                    )
                }
            }
        }
    }

    suspend fun getDefinition(typeId: String): SchemaTypeDefinition? {
        val entity = typeDefinitionDao.byId(typeId) ?: return null
        return runCatching { SchemaDefinitionParser.parse(entity.dsl) }.getOrNull()
    }

    suspend fun listDefinitions(): List<SchemaTypeDefinition> =
        typeDefinitionDao.all().mapNotNull { entity ->
            runCatching { SchemaDefinitionParser.parse(entity.dsl) }.getOrNull()
        }
}

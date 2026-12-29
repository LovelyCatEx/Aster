package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.dao.EnumDefinitionDao
import com.lovelycatv.aster.db.entity.EnumDefinitionEntity
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaEnumDefinition

class EnumDefinitionService(private val enumDefinitionDao: EnumDefinitionDao) {
    suspend fun syncBuiltinDefinitions(builtins: Map<String, String>, now: Long) {
        builtins.forEach { (enumId, dsl) ->
            val parsed = SchemaDefinitionParser.parseEnum(dsl)
            val existing = enumDefinitionDao.byEnumId(enumId)
            when {
                existing == null -> {
                    enumDefinitionDao.insert(
                        EnumDefinitionEntity(
                            enumId = enumId,
                            version = parsed.version,
                            dsl = dsl,
                            createdAt = now,
                            updatedAt = now,
                        ),
                    )
                }

                // 已存版本更高时保留原记录，避免备份合入的高版本定义被内置定义降级
                existing.version > parsed.version -> Unit

                existing.version != parsed.version || existing.dsl != dsl -> {
                    enumDefinitionDao.insert(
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

    suspend fun getDefinition(enumId: String): SchemaEnumDefinition? {
        val entity = enumDefinitionDao.byEnumId(enumId) ?: return null
        return runCatching { SchemaDefinitionParser.parseEnum(entity.dsl) }.getOrNull()
    }

    suspend fun listDefinitions(): List<SchemaEnumDefinition> =
        enumDefinitionDao.all().mapNotNull { entity ->
            runCatching { SchemaDefinitionParser.parseEnum(entity.dsl) }.getOrNull()
        }
}

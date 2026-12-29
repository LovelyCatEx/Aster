package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.dao.EnumDefinitionDao
import com.lovelycatv.aster.db.dao.TypeDefinitionDao
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaEnumDefinition
import com.lovelycatv.aster.dsl.SchemaTypeDefinition

class TypeDefinitionService(
    private val typeDefinitionDao: TypeDefinitionDao,
    private val enumDefinitionDao: EnumDefinitionDao,
) {
    suspend fun syncBuiltinDefinitions(builtins: Map<String, String>, now: Long) {
        // 1. 读取已存储的枚举注册表，供类型定义解析枚举引用
        val enums = enumRegistry()

        // 2. 逐内置定义解析，仅在内容或版本变化时写入数据库；已存版本更高时保留原记录
        builtins.forEach { (typeId, dsl) ->
            val parsed = SchemaDefinitionParser.parse(dsl, enums)
            val existing = typeDefinitionDao.byTypeId(typeId)
            when {
                existing == null -> {
                    typeDefinitionDao.insert(
                        TypeDefinitionEntity(
                            typeId = typeId,
                            version = parsed.version,
                            dsl = dsl,
                            createdAt = now,
                            updatedAt = now,
                        ),
                    )
                }

                existing.version > parsed.version -> Unit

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
        // 1. 读取存储的定义原文
        val entity = typeDefinitionDao.byTypeId(typeId) ?: return null

        // 2. 结合枚举注册表解析为结构化类型定义
        return runCatching { SchemaDefinitionParser.parse(entity.dsl, enumRegistry()) }.getOrNull()
    }

    suspend fun listDefinitions(): List<SchemaTypeDefinition> {
        // 1. 读取枚举注册表与全部类型定义原文
        val enums = enumRegistry()
        val entities = typeDefinitionDao.all()

        // 2. 逐个解析类型定义，解析失败的条目跳过
        return entities.mapNotNull { entity ->
            runCatching { SchemaDefinitionParser.parse(entity.dsl, enums) }.getOrNull()
        }
    }

    private suspend fun enumRegistry(): Map<String, SchemaEnumDefinition> =
        enumDefinitionDao.all().mapNotNull { entity ->
            runCatching { SchemaDefinitionParser.parseEnum(entity.dsl) }.getOrNull()
        }.associateBy { definition -> definition.enumId }
}

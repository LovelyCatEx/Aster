package com.lovelycatv.aster.backup

import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.EnumDefinitionEntity
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.entity.VaultKeyEntity
import com.lovelycatv.aster.db.entity.VaultKeyWrapperType
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

/**
 * 备份导出与导入服务。
 *
 * 主密码包装与条目密文原样搬运，导出导入都不接触任何口令，也不做加解密。
 */
class BackupService(
    private val database: AsterDatabase,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** 导出 [vaultId] 对应的库为备份文本，库不存在或缺少主密码包装时返回 null。 */
    suspend fun exportVault(vaultId: String, now: Long): String? {
        // 1. 取库与主密码包装，包装串原样带进备份，导入后仍用原主密码解锁
        val vault = database.vaultDao().findById(vaultId) ?: return null
        val keyWrapper = database.vaultKeyDao()
            .find(vaultId, VaultKeyWrapperType.PASSWORD)
            ?.payload
            ?: return null

        // 2. 读取条目与字段密文，按条目归组后原样写入备份结构
        val items = database.itemDao().allByVault(vaultId)
        val fieldsByItem = if (items.isEmpty()) {
            emptyMap()
        } else {
            database.itemFieldDao()
                .allByItemIds(items.map(ItemEntity::id))
                .groupBy(ItemFieldEntity::itemId)
        }
        val backupVault = BackupVault(
            name = vault.name,
            createdAt = vault.createdAt,
            updatedAt = vault.updatedAt,
            keyWrapper = keyWrapper,
            items = items.map { item ->
                BackupItem(
                    typeId = item.typeId,
                    title = item.title,
                    favorite = item.favorite,
                    sortOrder = item.sortOrder,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt,
                    fields = fieldsByItem[item.id].orEmpty().map { field ->
                        BackupField(
                            fieldKey = field.fieldKey,
                            groupKey = field.groupKey,
                            groupIndex = field.groupIndex,
                            value = field.value,
                        )
                    },
                )
            },
        )

        // 3. 带上全部类型与枚举定义原文，导入端按版本合并
        val document = AsterBackup(
            createdAt = now,
            vaults = listOf(backupVault),
            typeDefinitions = database.typeDefinitionDao().all().map { entity ->
                BackupDefinition(id = entity.id, version = entity.version, dsl = entity.dsl)
            },
            enumDefinitions = database.enumDefinitionDao().all().map { entity ->
                BackupDefinition(id = entity.id, version = entity.version, dsl = entity.dsl)
            },
        )
        return json.encodeToString(document)
    }

    /** 把 [content] 中的各库导入为新库，条目可用原库的主密码解锁。 */
    suspend fun importBackup(content: String, now: Long): BackupImportResult {
        // 1. 解析文件并校验格式标识、版本与主密码包装的形状
        val document = runCatching { json.decodeFromString<AsterBackup>(content) }.getOrNull()
            ?: return BackupImportResult.InvalidFile
        if (document.format != AsterBackup.FORMAT) return BackupImportResult.InvalidFile
        if (document.version > AsterBackup.VERSION) return BackupImportResult.UnsupportedVersion
        if (document.vaults.isEmpty()) return BackupImportResult.EmptyBackup
        // 包装串必须是七段且版本为 V1，否则导入后无法用主密码解开
        val malformed = document.vaults.any { vault ->
            val parts = vault.keyWrapper.split('|')
            parts.size != 7 || parts[0] != WRAPPER_VERSION
        }
        if (malformed) return BackupImportResult.InvalidFile

        // 2. 逐库写入记录，主键全部重新生成，名称重复时追加序号
        val vaultDao = database.vaultDao()
        val vaultKeyDao = database.vaultKeyDao()
        val itemDao = database.itemDao()
        val itemFieldDao = database.itemFieldDao()
        val usedNames = vaultDao.all().mapTo(mutableSetOf(), VaultEntity::name)
        val vaultNames = mutableListOf<String>()
        var itemCount = 0
        document.vaults.forEach { vault ->
            val vaultId = newId("vault", now)
            val name = uniqueName(vault.name, usedNames)
            usedNames.add(name)
            vaultNames.add(name)
            vaultDao.insert(
                VaultEntity(
                    id = vaultId,
                    name = name,
                    createdAt = vault.createdAt,
                    updatedAt = vault.updatedAt,
                ),
            )
            // 主密码包装原样写入，导入的库与原库使用同一主密码解锁
            vaultKeyDao.insert(
                VaultKeyEntity(
                    id = newId("vault-key", now),
                    vaultId = vaultId,
                    wrapperType = VaultKeyWrapperType.PASSWORD,
                    payload = vault.keyWrapper,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            vault.items.forEach { item ->
                val itemId = newId("item", now)
                itemDao.insert(
                    ItemEntity(
                        id = itemId,
                        vaultId = vaultId,
                        typeId = item.typeId,
                        title = item.title,
                        favorite = item.favorite,
                        sortOrder = item.sortOrder,
                        createdAt = item.createdAt,
                        updatedAt = item.updatedAt,
                    ),
                )
                itemCount += 1
                val fields = item.fields
                    .filter { field -> field.value.isNotBlank() }
                    .map { field ->
                        ItemFieldEntity(
                            id = newId("field", now),
                            itemId = itemId,
                            groupKey = field.groupKey,
                            groupIndex = field.groupIndex,
                            fieldKey = field.fieldKey,
                            value = field.value,
                        )
                    }
                if (fields.isNotEmpty()) {
                    itemFieldDao.insertAll(fields)
                }
            }
        }

        // 3. 类型与枚举定义按版本合并，导入版本更高才覆盖已有记录
        document.enumDefinitions.forEach { definition -> mergeEnumDefinition(definition, now) }
        document.typeDefinitions.forEach { definition -> mergeTypeDefinition(definition, now) }
        return BackupImportResult.Success(vaultNames = vaultNames, itemCount = itemCount)
    }

    // 导入版本高于已存版本时才写入，缺失记录直接写入
    private suspend fun mergeEnumDefinition(definition: BackupDefinition, now: Long) {
        val dao = database.enumDefinitionDao()
        val existing = dao.byId(definition.id)
        if (existing != null && existing.version >= definition.version) return
        dao.insert(
            EnumDefinitionEntity(
                id = definition.id,
                version = definition.version,
                dsl = definition.dsl,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }

    // 判定规则与枚举定义一致
    private suspend fun mergeTypeDefinition(definition: BackupDefinition, now: Long) {
        val dao = database.typeDefinitionDao()
        val existing = dao.byId(definition.id)
        if (existing != null && existing.version >= definition.version) return
        dao.insert(
            TypeDefinitionEntity(
                id = definition.id,
                version = definition.version,
                dsl = definition.dsl,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }

    // 名称已被占用时追加序号，直到得到未使用的名称
    private fun uniqueName(name: String, usedNames: Set<String>): String {
        if (name !in usedNames) return name
        var index = 2
        while ("$name ($index)" in usedNames) index += 1
        return "$name ($index)"
    }

    private fun newId(prefix: String, now: Long): String =
        "$prefix-$now-${Random.nextLong().toULong().toString(16)}"

    private companion object {
        // 主密码包装串的版本前缀，与 VaultCrypto 的格式对应，用于拒绝形状异常的文件
        const val WRAPPER_VERSION = "V1"
    }
}

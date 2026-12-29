package com.lovelycatv.aster.backup

import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.inTransaction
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

/**
 * 备份导出与导入服务。
 *
 * 主密码包装与条目密文按列原样搬运，导出导入都不接触任何口令，也不做加解密。
 */
class BackupService(
    private val database: AsterDatabase,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** 导出 [vaultId] 对应的库为备份文本，库不存在或缺少主密码包装时返回 null。 */
    suspend fun exportVault(vaultId: Long, now: Long): String? {
        // 1. 取库与主密码包装，各列原样带进备份，导入后仍用原主密码解锁
        val vault = database.vaultDao().findById(vaultId) ?: return null
        val key = database.vaultKeyDao()
            .find(vaultId, VaultKeyWrapperType.PASSWORD)
            ?: return null
        val keyWrapper = BackupKeyWrapper(
            iterations = key.iterations ?: return null,
            salt = key.salt ?: return null,
            iv = key.iv,
            ciphertext = key.ciphertext,
            mac = key.mac ?: return null,
        )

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
                    id = item.id,
                    typeId = item.typeId,
                    folderId = item.folderId,
                    typeVersion = item.typeVersion,
                    title = BackupCipher(
                        iv = item.titleIv,
                        ciphertext = item.titleCiphertext,
                        mac = item.titleMac,
                    ),
                    favorite = item.favorite,
                    sortOrder = item.sortOrder,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt,
                    fields = fieldsByItem[item.id].orEmpty().map { field ->
                        BackupField(
                            fieldKey = field.fieldKey,
                            groupKey = field.groupKey,
                            groupIndex = field.groupIndex,
                            value = BackupCipher(
                                iv = field.valueIv,
                                ciphertext = field.valueCiphertext,
                                mac = field.valueMac,
                            ),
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
                BackupDefinition(id = entity.typeId, version = entity.version, dsl = entity.dsl)
            },
            enumDefinitions = database.enumDefinitionDao().all().map { entity ->
                BackupDefinition(id = entity.enumId, version = entity.version, dsl = entity.dsl)
            },
        )
        return json.encodeToString(document)
    }

    /** 把 [content] 中的各库导入为新库，条目可用原库的主密码解锁。 */
    suspend fun importBackup(content: String, now: Long): BackupImportResult {
        // 1. 解析文件并校验格式标识与内容
        val document = runCatching { json.decodeFromString<AsterBackup>(content) }.getOrNull()
            ?: return BackupImportResult.InvalidFile
        if (document.format != AsterBackup.FORMAT) return BackupImportResult.InvalidFile
        if (document.vaults.isEmpty()) return BackupImportResult.EmptyBackup

        // 2. 逐库写入记录，主键全部由自增生成，名称重复时追加序号；整份备份在同一事务内写入，
        // 任一条目失败时全部回滚，不留下不完整的库
        return inTransaction(database) {
            val vaultDao = database.vaultDao()
            val vaultKeyDao = database.vaultKeyDao()
            val itemDao = database.itemDao()
            val itemFieldDao = database.itemFieldDao()
            val usedNames = vaultDao.all().mapTo(mutableSetOf(), VaultEntity::name)
            val vaultNames = mutableListOf<String>()
            var itemCount = 0
            document.vaults.forEach { vault ->
                val name = uniqueName(vault.name, usedNames)
                usedNames.add(name)
                vaultNames.add(name)
                val vaultId = vaultDao.insert(
                    VaultEntity(
                        name = name,
                        createdAt = vault.createdAt,
                        updatedAt = vault.updatedAt,
                    ),
                )
                // 主密码包装原样写入，导入的库与原库使用同一主密码解锁
                vaultKeyDao.insert(
                    VaultKeyEntity(
                        vaultId = vaultId,
                        wrapperType = VaultKeyWrapperType.PASSWORD,
                        iterations = vault.keyWrapper.iterations,
                        salt = vault.keyWrapper.salt,
                        iv = vault.keyWrapper.iv,
                        ciphertext = vault.keyWrapper.ciphertext,
                        mac = vault.keyWrapper.mac,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
                // 文件夹引用指向导出库的条目主键，条目全部写入后换成新主键
                val itemIds = mutableMapOf<Long, Long>()
                val folderRefs = mutableListOf<Pair<Long, Long>>()
                vault.items.forEach { item ->
                    val itemId = itemDao.insert(
                        ItemEntity(
                            vaultId = vaultId,
                            typeId = item.typeId,
                            typeVersion = item.typeVersion,
                            titleIv = item.title.iv,
                            titleCiphertext = item.title.ciphertext,
                            titleMac = item.title.mac,
                            favorite = item.favorite,
                            sortOrder = item.sortOrder,
                            createdAt = item.createdAt,
                            updatedAt = item.updatedAt,
                        ),
                    )
                    itemCount += 1
                    itemIds[item.id] = itemId
                    if (item.folderId != 0L) {
                        folderRefs += itemId to item.folderId
                    }
                    val fields = item.fields.map { field ->
                        ItemFieldEntity(
                            itemId = itemId,
                            groupKey = field.groupKey,
                            groupIndex = field.groupIndex,
                            fieldKey = field.fieldKey,
                            valueIv = field.value.iv,
                            valueCiphertext = field.value.ciphertext,
                            valueMac = field.value.mac,
                        )
                    }
                    if (fields.isNotEmpty()) {
                        itemFieldDao.insertAll(fields)
                    }
                }
                // 3. 还原文件夹归属，导出库中不存在的文件夹与自引用均落到顶层
                folderRefs.forEach { (itemId, folderId) ->
                    val mapped = itemIds[folderId]
                    if (mapped != null && mapped != itemId) {
                        itemDao.updateFolder(itemId = itemId, folderId = mapped)
                    }
                }
            }

            // 4. 类型与枚举定义按版本合并，导入版本更高才覆盖已有记录
            document.enumDefinitions.forEach { definition -> mergeEnumDefinition(definition, now) }
            document.typeDefinitions.forEach { definition -> mergeTypeDefinition(definition, now) }
            BackupImportResult.Success(vaultNames = vaultNames, itemCount = itemCount)
        }
    }

    // 导入版本高于已存版本时才写入，缺失记录直接写入
    private suspend fun mergeEnumDefinition(definition: BackupDefinition, now: Long) {
        val dao = database.enumDefinitionDao()
        val existing = dao.byEnumId(definition.id)
        if (existing != null && existing.version >= definition.version) return
        dao.insert(
            EnumDefinitionEntity(
                enumId = definition.id,
                version = definition.version,
                dsl = definition.dsl,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ).let { entity -> existing?.let { entity.copy(id = it.id) } ?: entity },
        )
    }

    // 判定规则与枚举定义一致
    private suspend fun mergeTypeDefinition(definition: BackupDefinition, now: Long) {
        val dao = database.typeDefinitionDao()
        val existing = dao.byTypeId(definition.id)
        if (existing != null && existing.version >= definition.version) return
        dao.insert(
            TypeDefinitionEntity(
                typeId = definition.id,
                version = definition.version,
                dsl = definition.dsl,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ).let { entity -> existing?.let { entity.copy(id = it.id) } ?: entity },
        )
    }

    // 名称已被占用时追加序号，名称本身已带序号时从该序号继续递增
    private fun uniqueName(name: String, usedNames: Set<String>): String {
        if (name !in usedNames) return name
        val base = name.replace(INDEX_SUFFIX, "")
        var index = 2
        while ("$base ($index)" in usedNames) index += 1
        return "$base ($index)"
    }

    private companion object {
        // 名称末尾的序号后缀，形如 " (2)"
        val INDEX_SUFFIX = Regex(""" \(\d+\)$""")
    }
}

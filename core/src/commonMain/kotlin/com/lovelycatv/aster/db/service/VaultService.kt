package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.crypto.PlatformKeyStore
import com.lovelycatv.aster.crypto.SystemUnlockMethod
import com.lovelycatv.aster.crypto.VaultCrypto
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.PreferenceEntity
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.entity.VaultKeyEntity
import com.lovelycatv.aster.db.entity.VaultKeyWrapperType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** 保险库数据服务：当前库选择、新建、重命名、解锁与级联删除。 */
class VaultService(private val database: AsterDatabase, private val session: VaultSession) {
    private val vaultDao = database.vaultDao()
    private val itemDao = database.itemDao()
    private val itemFieldDao = database.itemFieldDao()
    private val preferenceDao = database.preferenceDao()
    private val vaultKeyDao = database.vaultKeyDao()

    suspend fun listVaults(): List<VaultEntity> = vaultDao.all()

    fun observeVaults(): Flow<List<VaultEntity>> = vaultDao.observeAll()

    /** 观察当前库，选中项无效时回落到最早创建的库。 */
    fun observeCurrentVault(): Flow<VaultEntity?> =
        combine(vaultDao.observeAll(), preferenceDao.observeValue(SELECTED_VAULT_KEY)) { vaults, selectedId ->
            vaults.firstOrNull { vault -> vault.id == selectedId } ?: vaults.firstOrNull()
        }

    suspend fun currentVault(): VaultEntity? {
        // 1. 读取偏好中的当前库标识，指向已删除的库时视为无效
        val selectedId = preferenceDao.find(SELECTED_VAULT_KEY)?.itemValue
        val selected = selectedId?.let { vaultId -> vaultDao.findById(vaultId) }
        if (selected != null) return selected

        // 2. 当前库无效时回落到最早创建的库，没有任何库时返回 null
        val fallback = vaultDao.all().firstOrNull() ?: return null

        // 3. 把回落结果写回偏好，后续读取不再重复判定
        preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = fallback.id))
        return fallback
    }

    suspend fun selectVault(vaultId: String) {
        // 1. 目标库不存在时忽略选择，保持当前库不变
        if (vaultDao.findById(vaultId) == null) return

        // 2. 写入偏好
        preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = vaultId))
    }

    suspend fun createVault(name: String, password: String, now: Long): VaultCreationResult {
        // 1. 名称去空格后校验非空且不与已有库重名
        val trimmed = name.trim()
        if (trimmed.isBlank()) return VaultCreationResult.BlankName
        if (vaultDao.all().any { vault -> vault.name == trimmed }) return VaultCreationResult.DuplicateName

        // 2. 空密码无法派生包装密钥
        if (password.isBlank()) return VaultCreationResult.EmptyPassword

        // 3. 生成数据密钥并写入主密码包装，密钥派生耗时较长，放到后台线程执行
        val vaultId = newVaultId(now)
        val dataKey = VaultCrypto.generateDataKey()
        val passwordWrapper = withContext(Dispatchers.Default) {
            VaultCrypto.createPasswordWrapper(password, dataKey)
        }
        vaultKeyDao.insert(
            VaultKeyEntity(
                id = newKeyId(now),
                vaultId = vaultId,
                wrapperType = VaultKeyWrapperType.PASSWORD,
                payload = passwordWrapper,
                createdAt = now,
                updatedAt = now,
            ),
        )

        // 4. 平台密钥库可用时追加系统密钥包装，包装失败不阻断新建
        val keyStore = PlatformKeyStore()
        if (keyStore.isAvailable()) {
            val wrapped = keyStore.wrap(vaultId, dataKey)
            if (wrapped != null) {
                vaultKeyDao.insert(
                    VaultKeyEntity(
                        id = newKeyId(now),
                        vaultId = vaultId,
                        wrapperType = VaultKeyWrapperType.SYSTEM,
                        payload = wrapped,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            }
        }

        // 5. 写入新库并在会话中解锁
        val vault = VaultEntity(
            id = vaultId,
            name = trimmed,
            createdAt = now,
            updatedAt = now,
        )
        vaultDao.insert(vault)
        session.unlock(vault.id, dataKey)
        return VaultCreationResult.Created(vault)
    }

    suspend fun renameVault(vaultId: String, name: String, now: Long): VaultCreationResult {
        // 1. 名称去空格后校验非空、目标存在且不与其它库重名
        val trimmed = name.trim()
        if (trimmed.isBlank()) return VaultCreationResult.BlankName
        val vault = vaultDao.findById(vaultId) ?: return VaultCreationResult.NotFound
        if (vaultDao.all().any { other -> other.id != vaultId && other.name == trimmed }) {
            return VaultCreationResult.DuplicateName
        }

        // 2. 仅名称与更新时间变化
        vaultDao.updateName(vaultId = vaultId, name = trimmed, updatedAt = now)
        return VaultCreationResult.Renamed(vault.copy(name = trimmed, updatedAt = now))
    }

    /** 以主密码解开主密码包装并解锁 [vaultId]。 */
    suspend fun unlockVault(vaultId: String, password: String): Boolean {
        // 1. 取主密码包装，缺失时无法解锁
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.PASSWORD) ?: return false

        // 2. 解开包装还原数据密钥，校验失败视为密码错误
        val dataKey = withContext(Dispatchers.Default) {
            VaultCrypto.unwrapPasswordWrapper(password, wrapper.payload)
        } ?: return false

        // 3. 记录到会话
        session.unlock(vaultId, dataKey)
        return true
    }

    /** 以系统密钥包装解锁 [vaultId]，用户校验未通过或密钥失效时返回 false。 */
    suspend fun unlockVaultWithSystemKey(vaultId: String): Boolean {
        // 1. 取系统密钥包装，缺失时无法解锁
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.SYSTEM) ?: return false

        // 2. 平台密钥库不可用时无法还原
        val keyStore = PlatformKeyStore()
        if (!keyStore.isAvailable()) return false

        // 3. 还原数据密钥并记录到会话
        val dataKey = keyStore.unwrap(vaultId, wrapper.payload) ?: return false
        session.unlock(vaultId, dataKey)
        return true
    }

    /** 校验旧主密码后以新主密码重新包装同一数据密钥，字段密文无需重写。 */
    suspend fun changeMasterPassword(
        vaultId: String,
        oldPassword: String,
        newPassword: String,
        now: Long,
    ): VaultCreationResult {
        // 1. 目标存在且两个密码均非空
        if (vaultDao.findById(vaultId) == null) return VaultCreationResult.NotFound
        if (oldPassword.isBlank() || newPassword.isBlank()) return VaultCreationResult.EmptyPassword

        // 2. 用旧主密码解开密码包装，密码不符时拒绝修改
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.PASSWORD) ?: return VaultCreationResult.WrongPassword
        val dataKey = withContext(Dispatchers.Default) {
            VaultCrypto.unwrapPasswordWrapper(oldPassword, wrapper.payload)
        } ?: return VaultCreationResult.WrongPassword

        // 3. 用新主密码包装同一数据密钥并更新记录
        val newPasswordWrapper = withContext(Dispatchers.Default) {
            VaultCrypto.createPasswordWrapper(newPassword, dataKey)
        }
        vaultKeyDao.updatePayload(
            vaultId = vaultId,
            wrapperType = VaultKeyWrapperType.PASSWORD,
            payload = newPasswordWrapper,
            updatedAt = now,
        )

        // 4. 平台密钥库可用时用同一数据密钥重建系统密钥包装
        val keyStore = PlatformKeyStore()
        if (keyStore.isAvailable()) {
            keyStore.remove(vaultId)
            val wrapped = keyStore.wrap(vaultId, dataKey)
            if (wrapped != null) {
                if (vaultKeyDao.find(vaultId, VaultKeyWrapperType.SYSTEM) != null) {
                    vaultKeyDao.updatePayload(vaultId, VaultKeyWrapperType.SYSTEM, wrapped, now)
                } else {
                    vaultKeyDao.insert(
                        VaultKeyEntity(
                            id = newKeyId(now),
                            vaultId = vaultId,
                            wrapperType = VaultKeyWrapperType.SYSTEM,
                            payload = wrapped,
                            createdAt = now,
                            updatedAt = now,
                        ),
                    )
                }
            }
        }
        return VaultCreationResult.PasswordChanged
    }

    fun lockVault(vaultId: String) = session.lock(vaultId)

    fun lockAll() = session.lockAll()

    fun isVaultUnlocked(vaultId: String): Boolean = session.dataKey(vaultId) != null

    fun observeUnlockedVaultIds(): StateFlow<Set<String>> = session.unlockedVaultIds

    /** 系统密钥解锁的校验方式，缺少系统密钥包装或当前不可用时返回 null。 */
    suspend fun systemUnlockMethod(vaultId: String): SystemUnlockMethod? {
        // 1. 缺少系统密钥包装时无法以系统密钥解锁
        if (vaultKeyDao.find(vaultId, VaultKeyWrapperType.SYSTEM) == null) return null

        // 2. 取平台当前可用的校验方式，平台密钥库不可用或生物识别不可用时为 null
        return PlatformKeyStore().systemUnlockMethod()
    }

    suspend fun deleteVault(vaultId: String, password: String): VaultCreationResult {
        // 1. 目标不存在时返回未找到
        val all = vaultDao.all()
        if (all.none { vault -> vault.id == vaultId }) return VaultCreationResult.NotFound

        // 2. 空密码直接返回未填写，不执行密钥派生
        if (password.isBlank()) return VaultCreationResult.EmptyPassword

        // 3. 校验主密码包装，密码不符时拒绝删除
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.PASSWORD)
        if (wrapper == null) return VaultCreationResult.WrongPassword
        val dataKey = withContext(Dispatchers.Default) {
            VaultCrypto.unwrapPasswordWrapper(password, wrapper.payload)
        }
        if (dataKey == null) {
            return VaultCreationResult.WrongPassword
        }

        // 4. 逐表删除该库的字段、条目、密钥包装与库本身
        val itemIds = itemDao.allByVault(vaultId).map(ItemEntity::id)
        if (itemIds.isNotEmpty()) {
            itemFieldDao.deleteByItemIds(itemIds)
        }
        itemDao.deleteByVault(vaultId)
        vaultKeyDao.deleteByVault(vaultId)
        vaultDao.deleteById(vaultId)

        // 5. 清除会话中的数据密钥与平台密钥库中的包装
        session.lock(vaultId)
        val keyStore = PlatformKeyStore()
        if (keyStore.isAvailable()) {
            keyStore.remove(vaultId)
        }

        // 6. 删除的是当前库时把选中项回落到剩余库中最早创建的一个，没有剩余库时结果为 null
        val fallback = all.filter { vault -> vault.id != vaultId }.minByOrNull { vault -> vault.createdAt }
        val selectedId = preferenceDao.find(SELECTED_VAULT_KEY)?.itemValue
        if (fallback != null && (selectedId == vaultId || selectedId == null)) {
            preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = fallback.id))
        }
        return VaultCreationResult.Deleted(fallback?.id)
    }

    suspend fun itemCount(vaultId: String): Int = itemDao.countByVault(vaultId)

    private fun newVaultId(now: Long): String =
        "vault-$now-${Random.nextLong().toULong().toString(16)}"

    private fun newKeyId(now: Long): String =
        "vault-key-$now-${Random.nextLong().toULong().toString(16)}"

    companion object {
        const val SELECTED_VAULT_KEY = "selected_vault_id"
    }
}

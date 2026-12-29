package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.crypto.PasswordKeyWrapper
import com.lovelycatv.aster.crypto.PlatformKeyStore
import com.lovelycatv.aster.crypto.PlatformKeyWrapper
import com.lovelycatv.aster.crypto.SystemUnlockMethod
import com.lovelycatv.aster.crypto.VaultCrypto
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.PreferenceEntity
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.entity.VaultKeyEntity
import com.lovelycatv.aster.db.entity.VaultKeyWrapperType
import com.lovelycatv.aster.db.inTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

/** 保险库数据服务：当前库选择、新建、重命名、解锁与级联删除。 */
class VaultService(private val database: AsterDatabase, private val session: VaultSession) {
    private val vaultDao = database.vaultDao()
    private val itemDao = database.itemDao()
    private val itemFieldDao = database.itemFieldDao()
    private val preferenceDao = database.preferenceDao()
    private val vaultKeyDao = database.vaultKeyDao()

    private val biometricMutex = Mutex()

    suspend fun biometricStatus(vaultId: Long): BiometricStatus? = withContext(Dispatchers.Default) {
        // 1. 区分未提供平台密钥库与设备当前不可用
        val store = PlatformKeyStore()
        if (!store.isAvailable()) return@withContext null
        if (store.systemUnlockMethod() == null) return@withContext BiometricStatus.UNAVAILABLE

        // 2. 包装记录和有效的平台密钥必须同时存在
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.SYSTEM)
        if (wrapper != null && store.hasUsableKey(vaultId.toString())) {
            BiometricStatus.ENABLED
        } else {
            BiometricStatus.DISABLED
        }
    }

    suspend fun setBiometricUnlock(vaultId: Long, enabled: Boolean, now: Long): BiometricStatus =
        withContext(Dispatchers.Default) {
            biometricMutex.withLock {
                // 1. 仅允许已解锁的保险库变更系统密钥
                val dataKey = session.dataKey(vaultId) ?: return@withLock BiometricStatus.UNAVAILABLE
                val store = PlatformKeyStore()
                val id = vaultId.toString()
                val failure = if (enabled) BiometricStatus.SAVE_FAILED else BiometricStatus.DELETE_FAILED
                try {
                    if (enabled) {
                        when (biometricStatus(vaultId)) {
                            BiometricStatus.ENABLED -> return@withLock BiometricStatus.ENABLED
                            BiometricStatus.DISABLED -> Unit
                            else -> return@withLock BiometricStatus.UNAVAILABLE
                        }
                    }

                    // 2. 关闭或重新绑定时清理旧密钥和对应包装，不修改主密码包装
                    if (!store.remove(id)) return@withLock failure
                    vaultKeyDao.deleteWrapper(vaultId, VaultKeyWrapperType.SYSTEM)
                    if (!enabled) return@withLock BiometricStatus.DISABLED

                    // 3. 验证成功且会话未变更时才保存新包装
                    var saved = false
                    try {
                        val wrapped = store.wrap(id, dataKey) ?: return@withLock BiometricStatus.AUTHENTICATION_FAILED
                        if (session.dataKey(vaultId) !== dataKey) return@withLock BiometricStatus.UNAVAILABLE
                        withContext(NonCancellable) {
                            vaultKeyDao.insert(
                                VaultKeyEntity(
                                    vaultId = vaultId,
                                    wrapperType = VaultKeyWrapperType.SYSTEM,
                                    iv = wrapped.iv,
                                    ciphertext = wrapped.ciphertext,
                                    mac = wrapped.mac,
                                    createdAt = now,
                                    updatedAt = now,
                                ),
                            )
                            saved = true
                        }
                        BiometricStatus.ENABLED
                    } finally {
                        if (!saved) store.remove(id)
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    failure
                }
            }
        }

    suspend fun listVaults(): List<VaultEntity> = vaultDao.all()

    fun observeVaults(): Flow<List<VaultEntity>> = vaultDao.observeAll()

    /** 观察当前库，选中项无效时回落到最早创建的库。 */
    fun observeCurrentVault(): Flow<VaultEntity?> =
        combine(vaultDao.observeAll(), preferenceDao.observeValue(SELECTED_VAULT_KEY)) { vaults, selectedId ->
            vaults.firstOrNull { vault -> vault.id == selectedId?.toLongOrNull() } ?: vaults.firstOrNull()
        }

    suspend fun currentVault(): VaultEntity? {
        // 1. 读取偏好中的当前库标识，指向已删除的库时视为无效
        val selectedId = preferenceDao.find(SELECTED_VAULT_KEY)?.itemValue?.toLongOrNull()
        val selected = selectedId?.let { vaultId -> vaultDao.findById(vaultId) }
        if (selected != null) return selected

        // 2. 当前库无效时回落到最早创建的库，没有任何库时返回 null
        val fallback = vaultDao.all().firstOrNull() ?: return null

        // 3. 把回落结果写回偏好，后续读取不再重复判定
        preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = fallback.id.toString()))
        return fallback
    }

    suspend fun selectVault(vaultId: Long) {
        // 1. 目标库不存在时忽略选择，保持当前库不变
        if (vaultDao.findById(vaultId) == null) return

        // 2. 写入偏好
        preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = vaultId.toString()))
    }

    suspend fun createVault(name: String, password: String, now: Long): VaultCreationResult {
        // 1. 名称去空格后校验非空且不与已有库重名
        val trimmed = name.trim()
        if (trimmed.isBlank()) return VaultCreationResult.BlankName
        if (vaultDao.all().any { vault -> vault.name == trimmed }) return VaultCreationResult.DuplicateName

        // 2. 空密码无法派生包装密钥
        if (password.isBlank()) return VaultCreationResult.EmptyPassword

        // 3. 生成数据密钥与主密码包装，密钥派生耗时较长，放到后台线程执行
        val dataKey = VaultCrypto.generateDataKey()
        val wrapper = withContext(Dispatchers.Default) {
            VaultCrypto.createPasswordWrapper(password, dataKey)
        }

        // 4. 库记录与主密码包装在同一事务内写入并取回自增主键
        val vaultId = inTransaction(database) {
            val id = vaultDao.insert(
                VaultEntity(
                    name = trimmed,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            vaultKeyDao.insert(
                VaultKeyEntity(
                    vaultId = id,
                    wrapperType = VaultKeyWrapperType.PASSWORD,
                    iterations = wrapper.iterations,
                    salt = wrapper.salt,
                    iv = wrapper.iv,
                    ciphertext = wrapper.ciphertext,
                    mac = wrapper.mac,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            id
        }

        // 5. 新库仅使用主密码，生物识别由用户单独开启
        session.unlock(vaultId, dataKey)
        return VaultCreationResult.Created(
            vault = VaultEntity(
                id = vaultId,
                name = trimmed,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun renameVault(vaultId: Long, name: String, now: Long): VaultCreationResult {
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
    suspend fun unlockVault(vaultId: Long, password: String): Boolean {
        // 1. 取主密码包装，缺失或字段不全时无法解锁
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.PASSWORD)
            ?.passwordWrapperOrNull()
            ?: return false

        // 2. 解开包装还原数据密钥，校验失败视为密码错误
        val dataKey = withContext(Dispatchers.Default) {
            VaultCrypto.unwrapPasswordWrapper(password, wrapper)
        } ?: return false

        // 3. 记录到会话
        session.unlock(vaultId, dataKey)
        return true
    }

    /** 以系统密钥包装解锁 [vaultId]，用户校验未通过或密钥失效时返回 false。 */
    suspend fun unlockVaultWithSystemKey(vaultId: Long): Boolean {
        // 1. 取系统密钥包装，缺失时无法解锁
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.SYSTEM)
            ?.platformWrapper()
            ?: return false

        // 2. 平台密钥库不可用时无法还原
        val keyStore = PlatformKeyStore()
        if (!keyStore.isAvailable()) return false

        // 3. 还原数据密钥并记录到会话
        val dataKey = keyStore.unwrap(vaultId.toString(), wrapper) ?: return false
        session.unlock(vaultId, dataKey)
        return true
    }

    /** 校验旧主密码后以新主密码重新包装同一数据密钥，字段密文无需重写。 */
    suspend fun changeMasterPassword(
        vaultId: Long,
        oldPassword: String,
        newPassword: String,
        now: Long,
    ): VaultCreationResult {
        // 1. 目标存在且两个密码均非空
        if (vaultDao.findById(vaultId) == null) return VaultCreationResult.NotFound
        if (oldPassword.isBlank() || newPassword.isBlank()) return VaultCreationResult.EmptyPassword

        // 2. 用旧主密码解开密码包装，密码不符时拒绝修改
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.PASSWORD)
            ?.passwordWrapperOrNull()
            ?: return VaultCreationResult.WrongPassword
        val dataKey = withContext(Dispatchers.Default) {
            VaultCrypto.unwrapPasswordWrapper(oldPassword, wrapper)
        } ?: return VaultCreationResult.WrongPassword

        // 3. 用新主密码包装同一数据密钥并更新记录
        val newWrapper = withContext(Dispatchers.Default) {
            VaultCrypto.createPasswordWrapper(newPassword, dataKey)
        }
        vaultKeyDao.updateWrapper(
            vaultId = vaultId,
            wrapperType = VaultKeyWrapperType.PASSWORD,
            iterations = newWrapper.iterations,
            salt = newWrapper.salt,
            iv = newWrapper.iv,
            ciphertext = newWrapper.ciphertext,
            mac = newWrapper.mac,
            updatedAt = now,
        )

        // 数据密钥未改变，保留原有的生物识别设置。
        return VaultCreationResult.PasswordChanged
    }

    fun lockVault(vaultId: Long) = session.lock(vaultId)

    fun lockAll() = session.lockAll()

    fun isVaultUnlocked(vaultId: Long): Boolean = session.dataKey(vaultId) != null

    fun observeUnlockedVaultIds(): StateFlow<Set<Long>> = session.unlockedVaultIds

    /** 系统密钥解锁的校验方式，缺少系统密钥包装或当前不可用时返回 null。 */
    suspend fun systemUnlockMethod(vaultId: Long): SystemUnlockMethod? {
        // 1. 缺少系统密钥包装时无法以系统密钥解锁
        if (vaultKeyDao.find(vaultId, VaultKeyWrapperType.SYSTEM) == null) return null

        // 2. 无交互检查平台密钥，失效后不再提供系统解锁
        return withContext(Dispatchers.Default) {
            val store = PlatformKeyStore()
            store.systemUnlockMethod()?.takeIf { store.hasUsableKey(vaultId.toString()) }
        }
    }

    suspend fun deleteVault(vaultId: Long, password: String): VaultCreationResult {
        // 1. 目标不存在时返回未找到
        val all = vaultDao.all()
        if (all.none { vault -> vault.id == vaultId }) return VaultCreationResult.NotFound

        // 2. 空密码直接返回未填写，不执行密钥派生
        if (password.isBlank()) return VaultCreationResult.EmptyPassword

        // 3. 校验主密码包装，密码不符时拒绝删除
        val wrapper = vaultKeyDao.find(vaultId, VaultKeyWrapperType.PASSWORD)
            ?.passwordWrapperOrNull()
            ?: return VaultCreationResult.WrongPassword
        val dataKey = withContext(Dispatchers.Default) {
            VaultCrypto.unwrapPasswordWrapper(password, wrapper)
        }
        if (dataKey == null) {
            return VaultCreationResult.WrongPassword
        }

        // 4. 在单一事务内逐表删除该库的字段、条目、密钥包装与库本身
        inTransaction(database) {
            val itemIds = itemDao.allByVault(vaultId).map(ItemEntity::id)
            if (itemIds.isNotEmpty()) {
                itemFieldDao.deleteByItemIds(itemIds)
            }
            itemDao.deleteByVault(vaultId)
            vaultKeyDao.deleteByVault(vaultId)
            vaultDao.deleteById(vaultId)
        }

        // 5. 清除会话中的数据密钥与平台密钥库中的包装
        session.lock(vaultId)
        val keyStore = PlatformKeyStore()
        if (keyStore.isAvailable()) {
            keyStore.remove(vaultId.toString())
        }

        // 6. 删除的是当前库时把选中项回落到剩余库中最早创建的一个，没有剩余库时结果为 null
        val fallback = all.filter { vault -> vault.id != vaultId }.minByOrNull { vault -> vault.createdAt }
        val selectedId = preferenceDao.find(SELECTED_VAULT_KEY)?.itemValue?.toLongOrNull()
        if (fallback != null && (selectedId == vaultId || selectedId == null)) {
            preferenceDao.put(PreferenceEntity(itemKey = SELECTED_VAULT_KEY, itemValue = fallback.id.toString()))
        }
        return VaultCreationResult.Deleted(fallback?.id)
    }

    suspend fun itemCount(vaultId: Long): Int = itemDao.countByVault(vaultId)

    // 主密码包装记录的字段完整时还原为包装结构，缺失迭代次数、盐或校验值视为损坏
    private fun VaultKeyEntity.passwordWrapperOrNull(): PasswordKeyWrapper? {
        val iterations = iterations ?: return null
        val salt = salt ?: return null
        val mac = mac ?: return null
        return PasswordKeyWrapper(
            iterations = iterations,
            salt = salt,
            iv = iv,
            ciphertext = ciphertext,
            mac = mac,
        )
    }

    private fun VaultKeyEntity.platformWrapper(): PlatformKeyWrapper = PlatformKeyWrapper(
        iv = iv,
        ciphertext = ciphertext,
        mac = mac,
    )

    companion object {
        const val SELECTED_VAULT_KEY = "selected_vault_id"
    }
}

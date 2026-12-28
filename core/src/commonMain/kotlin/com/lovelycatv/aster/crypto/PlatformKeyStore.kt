package com.lovelycatv.aster.crypto

/**
 * 平台密钥库，用系统持有的密钥为数据密钥提供二次包装。
 *
 * 条目以 [vaultId] 标识，由 [wrap] 写入、[unwrap] 还原、[remove] 删除。
 */
expect class PlatformKeyStore() {
    /** 平台密钥库在本平台是否可用。 */
    fun isAvailable(): Boolean

    /** 本平台系统密钥解锁的校验方式，当前不可用时返回 null。 */
    fun systemUnlockMethod(): SystemUnlockMethod?

    /** 不弹出验证窗口，检查包装密钥是否仍可使用。 */
    fun hasUsableKey(vaultId: String): Boolean

    /** 验证未通过返回 null，密钥创建或包装失败抛出异常。 */
    suspend fun wrap(vaultId: String, dataKey: ByteArray): PlatformKeyWrapper?

    /** 还原 [wrap] 生成的密文，不可用或用户未通过校验时返回 null。 */
    suspend fun unwrap(vaultId: String, wrapper: PlatformKeyWrapper): ByteArray?

    /** 删除 [vaultId] 对应的包装条目。 */
    fun remove(vaultId: String): Boolean
}

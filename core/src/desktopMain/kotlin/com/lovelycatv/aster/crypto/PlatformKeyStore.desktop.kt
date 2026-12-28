package com.lovelycatv.aster.crypto

// 桌面端没有系统级密钥库，平台包装能力不可用
actual class PlatformKeyStore actual constructor() {
    actual fun isAvailable(): Boolean = false

    actual fun systemUnlockMethod(): SystemUnlockMethod? = null

    actual suspend fun wrap(vaultId: String, dataKey: ByteArray): PlatformKeyWrapper? = null

    actual suspend fun unwrap(vaultId: String, wrapper: PlatformKeyWrapper): ByteArray? = null

    actual fun hasUsableKey(vaultId: String): Boolean = false

    actual fun remove(vaultId: String): Boolean = false
}

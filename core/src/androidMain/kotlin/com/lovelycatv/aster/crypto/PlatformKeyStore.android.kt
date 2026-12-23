package com.lovelycatv.aster.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.io.encoding.Base64

/**
 * Android 平台密钥库，以 AndroidKeyStore 中每库一把 AES-256-GCM 密钥包装数据密钥。
 *
 * 密钥由系统密钥库持有且不可导出，当前为设备绑定密钥，未接入交互式生物识别或锁屏凭据提示。
 */
actual class PlatformKeyStore actual constructor() {
    actual fun isAvailable(): Boolean = true

    actual fun wrap(vaultId: String, dataKey: ByteArray): String? {
        // 1. 取得该库的密钥库密钥，缺失时生成
        val key = loadKey(vaultId) ?: createKey(vaultId) ?: return null

        // 2. 以 AES/GCM 加密数据密钥，输出为初始向量与密文的拼接
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val ciphertext = cipher.doFinal(dataKey)
            Base64.encode(cipher.iv + ciphertext)
        } catch (_: Exception) {
            null
        }
    }

    actual fun unwrap(vaultId: String, wrapped: String): ByteArray? {
        // 1. 读取该库的密钥库密钥，缺失即无法还原
        val key = loadKey(vaultId) ?: return null

        // 2. 解码包装串并拆出初始向量与密文
        val payload = try {
            Base64.decode(wrapped)
        } catch (_: IllegalArgumentException) {
            return null
        }
        if (payload.size <= IV_SIZE) return null
        val iv = payload.copyOfRange(0, IV_SIZE)
        val ciphertext = payload.copyOfRange(IV_SIZE, payload.size)

        // 3. 解密数据密钥，认证标签校验失败返回 null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_SIZE_BITS, iv))
            cipher.doFinal(ciphertext)
        } catch (_: Exception) {
            null
        }
    }

    actual fun remove(vaultId: String) {
        try {
            keyStore()?.deleteEntry(aliasOf(vaultId))
        } catch (_: Exception) {
            // 删除失败不影响调用方流程
        }
    }

    private fun keyStore(): KeyStore? =
        try {
            KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        } catch (_: Exception) {
            null
        }

    private fun loadKey(vaultId: String): SecretKey? =
        try {
            keyStore()?.getKey(aliasOf(vaultId), null) as? SecretKey
        } catch (_: Exception) {
            null
        }

    private fun createKey(vaultId: String): SecretKey? =
        try {
            // 不设置用户认证要求，密钥在设备解锁后即可使用
            val spec = KeyGenParameterSpec.Builder(
                aliasOf(vaultId),
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setKeySize(KEY_SIZE_BITS)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            generator.init(spec)
            generator.generateKey()
        } catch (_: Exception) {
            null
        }

    private fun aliasOf(vaultId: String): String = "$ALIAS_PREFIX$vaultId"

    private companion object {
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val ALIAS_PREFIX = "aster-system-"
        const val KEY_SIZE_BITS = 256
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
    }
}

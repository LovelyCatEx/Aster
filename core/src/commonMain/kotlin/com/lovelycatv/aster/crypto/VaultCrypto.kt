package com.lovelycatv.aster.crypto

import kotlin.io.encoding.Base64
import org.kotlincrypto.macs.hmac.sha2.HmacSHA256

/** 保险库加密原语，承担数据密钥生成、密码包装与字段加解密。 */
object VaultCrypto {
    private const val SEPARATOR = '|'
    private const val KEY_SIZE = 32
    private const val DERIVED_KEY_SIZE = 64
    private const val IV_SIZE = 16
    private const val SALT_SIZE = 16
    private const val DATA_KEY_SIZE = 32

    private const val PASSWORD_WRAPPER_VERSION = "V1"
    private const val PASSWORD_KDF = "pbkdf2-sha256"
    private const val PASSWORD_ITERATIONS = 600000
    private const val PASSWORD_MAC_PREFIX = "aster-vault-key-v1"

    private const val WRAP_VERSION = "K1"
    private const val WRAP_ENC_LABEL = "aster-wrap-enc-v1"
    private const val WRAP_MAC_LABEL = "aster-wrap-mac-v1"
    private const val WRAP_MAC_PREFIX = "aster-wrap-v1"

    private const val FIELD_VERSION = "V2"
    private const val FIELD_ENC_LABEL = "aster-field-enc-v1"
    private const val FIELD_MAC_LABEL = "aster-field-mac-v1"
    private const val FIELD_MAC_PREFIX = "aster-field-v2"

    /** 生成 32 字节随机数据密钥。 */
    fun generateDataKey(): ByteArray = randomBytes(DATA_KEY_SIZE)

    /** 以 [password] 派生密钥包装 [dataKey]，返回可持久化的包装串。 */
    fun createPasswordWrapper(password: String, dataKey: ByteArray): String {
        // 1. 生成随机盐与初始向量
        val salt = randomBytes(SALT_SIZE)
        val iv = randomBytes(IV_SIZE)

        // 2. 派生加密密钥与校验密钥
        val derived = pbkdf2HmacSha256(
            password = password.encodeToByteArray(),
            salt = salt,
            iterations = PASSWORD_ITERATIONS,
            outputSize = DERIVED_KEY_SIZE,
        )
        val encKey = derived.copyOfRange(0, KEY_SIZE)
        val macKey = derived.copyOfRange(KEY_SIZE, DERIVED_KEY_SIZE)

        // 3. 加密数据密钥并计算校验值
        val ciphertext = aesCbcEncrypt(encKey, iv, dataKey)
        val mac = hmacSha256(macKey, PASSWORD_MAC_PREFIX.encodeToByteArray(), iv, ciphertext)

        // 4. 按版本格式拼接各段
        return listOf(
            PASSWORD_WRAPPER_VERSION,
            PASSWORD_KDF,
            PASSWORD_ITERATIONS.toString(),
            encodeBase64(salt),
            encodeBase64(iv),
            encodeBase64(ciphertext),
            encodeBase64(mac),
        ).joinToString(SEPARATOR.toString())
    }

    /** 用 [password] 解开 [wrapper] 还原数据密钥，密码错误或数据损坏时返回 null。 */
    fun unwrapPasswordWrapper(password: String, wrapper: String): ByteArray? {
        // 1. 校验版本、派生算法与段数
        val parts = wrapper.split(SEPARATOR)
        if (parts.size != 7) return null
        if (parts[0] != PASSWORD_WRAPPER_VERSION || parts[1] != PASSWORD_KDF) return null
        val iterations = parts[2].toIntOrNull()?.takeIf { it > 0 } ?: return null

        // 2. 解码各段并校验初始向量长度
        val salt = decodeBase64(parts[3]) ?: return null
        val iv = decodeBase64(parts[4])?.takeIf { it.size == IV_SIZE } ?: return null
        val ciphertext = decodeBase64(parts[5]) ?: return null
        val mac = decodeBase64(parts[6]) ?: return null

        // 3. 派生密钥并校验校验值
        val derived = pbkdf2HmacSha256(
            password = password.encodeToByteArray(),
            salt = salt,
            iterations = iterations,
            outputSize = DERIVED_KEY_SIZE,
        )
        val encKey = derived.copyOfRange(0, KEY_SIZE)
        val macKey = derived.copyOfRange(KEY_SIZE, DERIVED_KEY_SIZE)
        val expectedMac = hmacSha256(macKey, PASSWORD_MAC_PREFIX.encodeToByteArray(), iv, ciphertext)
        if (!constantTimeEquals(expectedMac, mac)) return null

        // 4. 解密数据密钥
        return aesCbcDecrypt(encKey, iv, ciphertext)
    }

    /** 以 [dataKey] 加密字段明文 [plaintext]，每次加密使用独立随机初始向量。 */
    fun encryptField(dataKey: ByteArray, plaintext: String): String {
        // 1. 派生字段加密密钥与校验密钥
        val encKey = hmacSha256(dataKey, FIELD_ENC_LABEL.encodeToByteArray())
        val macKey = hmacSha256(dataKey, FIELD_MAC_LABEL.encodeToByteArray())

        // 2. 加密明文并计算校验值
        val iv = randomBytes(IV_SIZE)
        val ciphertext = aesCbcEncrypt(encKey, iv, plaintext.encodeToByteArray())
        val mac = hmacSha256(macKey, FIELD_MAC_PREFIX.encodeToByteArray(), iv, ciphertext)

        // 3. 按版本格式拼接各段
        return listOf(
            FIELD_VERSION,
            encodeBase64(iv),
            encodeBase64(ciphertext),
            encodeBase64(mac),
        ).joinToString(SEPARATOR.toString())
    }

    /** 用 [dataKey] 解密字段密文 [encoded]，校验失败或数据损坏时返回 null。 */
    fun decryptField(dataKey: ByteArray, encoded: String): String? {
        // 1. 校验版本与段数
        val parts = encoded.split(SEPARATOR)
        if (parts.size != 4 || parts[0] != FIELD_VERSION) return null

        // 2. 解码各段并校验初始向量长度
        val iv = decodeBase64(parts[1])?.takeIf { it.size == IV_SIZE } ?: return null
        val ciphertext = decodeBase64(parts[2]) ?: return null
        val mac = decodeBase64(parts[3]) ?: return null

        // 3. 派生密钥并校验校验值
        val encKey = hmacSha256(dataKey, FIELD_ENC_LABEL.encodeToByteArray())
        val macKey = hmacSha256(dataKey, FIELD_MAC_LABEL.encodeToByteArray())
        val expectedMac = hmacSha256(macKey, FIELD_MAC_PREFIX.encodeToByteArray(), iv, ciphertext)
        if (!constantTimeEquals(expectedMac, mac)) return null

        // 4. 解密密文并还原文本
        val plaintext = aesCbcDecrypt(encKey, iv, ciphertext) ?: return null
        return plaintext.decodeToString()
    }

    /** 以 [key] 派生包装密钥加密 [plaintext]，返回供平台密钥库持久化的包装串。 */
    internal fun wrapWithKey(key: ByteArray, plaintext: ByteArray): String {
        // 1. 派生包装加密密钥与校验密钥
        val encKey = hmacSha256(key, WRAP_ENC_LABEL.encodeToByteArray())
        val macKey = hmacSha256(key, WRAP_MAC_LABEL.encodeToByteArray())

        // 2. 加密明文并计算校验值
        val iv = randomBytes(IV_SIZE)
        val ciphertext = aesCbcEncrypt(encKey, iv, plaintext)
        val mac = hmacSha256(macKey, WRAP_MAC_PREFIX.encodeToByteArray(), iv, ciphertext)

        // 3. 按版本格式拼接各段
        return listOf(
            WRAP_VERSION,
            encodeBase64(iv),
            encodeBase64(ciphertext),
            encodeBase64(mac),
        ).joinToString(SEPARATOR.toString())
    }

    /** 用 [key] 解开 [wrapWithKey] 生成的包装串，校验失败或数据损坏时返回 null。 */
    internal fun unwrapWithKey(key: ByteArray, encoded: String): ByteArray? {
        // 1. 校验版本与段数
        val parts = encoded.split(SEPARATOR)
        if (parts.size != 4 || parts[0] != WRAP_VERSION) return null

        // 2. 解码各段并校验初始向量长度
        val iv = decodeBase64(parts[1])?.takeIf { it.size == IV_SIZE } ?: return null
        val ciphertext = decodeBase64(parts[2]) ?: return null
        val mac = decodeBase64(parts[3]) ?: return null

        // 3. 派生密钥并校验校验值
        val encKey = hmacSha256(key, WRAP_ENC_LABEL.encodeToByteArray())
        val macKey = hmacSha256(key, WRAP_MAC_LABEL.encodeToByteArray())
        val expectedMac = hmacSha256(macKey, WRAP_MAC_PREFIX.encodeToByteArray(), iv, ciphertext)
        if (!constantTimeEquals(expectedMac, mac)) return null

        // 4. 解密明文
        return aesCbcDecrypt(encKey, iv, ciphertext)
    }

    private fun hmacSha256(key: ByteArray, vararg parts: ByteArray): ByteArray {
        val mac = HmacSHA256(key)
        parts.forEach { mac.update(it) }
        return mac.doFinal()
    }

    // 逐字节异或累加比较，耗时与首个不同字节的位置无关
    private fun constantTimeEquals(left: ByteArray, right: ByteArray): Boolean {
        if (left.size != right.size) return false
        var diff = 0
        for (index in left.indices) {
            diff = diff or (left[index].toInt() xor right[index].toInt())
        }
        return diff == 0
    }

    private fun encodeBase64(bytes: ByteArray): String = Base64.encode(bytes)

    private fun decodeBase64(text: String): ByteArray? =
        try {
            Base64.decode(text)
        } catch (_: IllegalArgumentException) {
            null
        }
}

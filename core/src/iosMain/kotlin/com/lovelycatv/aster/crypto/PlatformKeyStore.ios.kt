package com.lovelycatv.aster.crypto

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.MemScope
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArrayOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryCreate
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFAllocatorDefault
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecDuplicateItem
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessGroup
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.posix.memcpy

/**
 * iOS 平台密钥库，以 Keychain 中每库一把 32 字节随机包装密钥包装数据密钥。
 *
 * 条目归属共享访问组，主应用与自动填充扩展共用同一把包装密钥。
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class PlatformKeyStore actual constructor() {
    actual fun isAvailable(): Boolean = true

    actual fun wrap(vaultId: String, dataKey: ByteArray): String? =
        try {
            // 1. 读取该库的包装密钥，缺失时生成并写入 Keychain
            val key = loadKey(vaultId) ?: createKey(vaultId) ?: return null

            // 2. 以包装密钥加密数据密钥
            VaultCrypto.wrapWithKey(key, dataKey)
        } catch (_: Exception) {
            null
        }

    actual fun unwrap(vaultId: String, wrapped: String): ByteArray? =
        try {
            // 1. 读取该库的包装密钥，缺失即无法还原
            val key = loadKey(vaultId) ?: return null

            // 2. 以包装密钥解开包装串
            VaultCrypto.unwrapWithKey(key, wrapped)
        } catch (_: Exception) {
            null
        }

    actual fun remove(vaultId: String) {
        withDictionary(vaultId) { query -> SecItemDelete(query) }
    }

    private fun loadKey(vaultId: String): ByteArray? =
        withDictionary(
            vaultId,
            kSecReturnData to kCFBooleanTrue,
            kSecMatchLimit to kSecMatchLimitOne,
        ) { query ->
            // 1. 查询该库条目的数据，条目缺失或读取失败返回 null
            val raw = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query, raw.ptr)
            if (status != errSecSuccess) return@withDictionary null

            // 2. 转换条目数据并校验长度
            val data = CFBridgingRelease(raw.value) as? NSData ?: return@withDictionary null
            data.toByteArray().takeIf { it.size == KEY_SIZE }
        }

    private fun createKey(vaultId: String): ByteArray? {
        // 1. 生成 32 字节随机包装密钥
        val key = randomBytes(KEY_SIZE)

        // 2. 以条目数据形式写入 Keychain
        val cfData = CFBridgingRetain(key.toNSData())
        val status = try {
            withDictionary(
                vaultId,
                kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
                kSecValueData to cfData,
            ) { query -> SecItemAdd(query, null) }
        } finally {
            CFBridgingRelease(cfData)
        }

        // 3. 条目已存在时回读既有密钥
        return when (status) {
            errSecSuccess -> key
            errSecDuplicateItem -> loadKey(vaultId)
            else -> null
        }
    }

    private inline fun <T> withDictionary(
        vaultId: String,
        vararg extra: Pair<CFStringRef?, CFTypeRef?>,
        block: MemScope.(CFDictionaryRef?) -> T,
    ): T = memScoped {
        // 1. 保留账户、服务与访问组字符串的 CoreFoundation 引用
        val cfAccount = CFBridgingRetain(vaultId)
        val cfService = CFBridgingRetain(SERVICE)
        val cfAccessGroup = CFBridgingRetain(ACCESS_GROUP)
        try {
            // 2. 合并类别、服务、账户、访问组与本次操作的附加项
            val entries = mapOf<CFStringRef?, CFTypeRef?>(
                kSecClass to kSecClassGenericPassword,
                kSecAttrService to cfService,
                kSecAttrAccount to cfAccount,
                kSecAttrAccessGroup to cfAccessGroup,
            ) + mapOf(*extra)

            // 3. 构造字典并执行操作，结束后释放字典
            val dictionary = dictionaryOf(entries)
            try {
                block(dictionary)
            } finally {
                CFBridgingRelease(dictionary)
            }
        } finally {
            CFBridgingRelease(cfAccount)
            CFBridgingRelease(cfService)
            CFBridgingRelease(cfAccessGroup)
        }
    }

    private fun MemScope.dictionaryOf(entries: Map<CFStringRef?, CFTypeRef?>): CFDictionaryRef? {
        val keys = allocArrayOf(*entries.keys.toTypedArray())
        val values = allocArrayOf(*entries.values.toTypedArray())
        return CFDictionaryCreate(
            kCFAllocatorDefault,
            keys.reinterpret(),
            values.reinterpret(),
            entries.size.convert(),
            null,
            null,
        )
    }

    private fun ByteArray.toNSData(): NSData = usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.convert())
    }

    private fun NSData.toByteArray(): ByteArray {
        val size = length.toInt()
        val output = ByteArray(size)
        if (size > 0) {
            output.usePinned { pinned -> memcpy(pinned.addressOf(0), bytes, length) }
        }
        return output
    }

    private companion object {
        const val SERVICE = "com.lovelycatv.aster.system-key"
        const val ACCESS_GROUP = "group.com.lovelycatv.aster"
        const val KEY_SIZE = 32
    }
}

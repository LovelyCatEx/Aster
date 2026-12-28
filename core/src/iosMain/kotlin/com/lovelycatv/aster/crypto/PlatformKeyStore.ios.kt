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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDictionaryCreate
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFAllocatorDefault
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.create
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LABiometryTypeFaceID
import platform.LocalAuthentication.LABiometryTypeTouchID
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.Security.SecAccessControlCreateWithFlags
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecInteractionNotAllowed
import platform.Security.errSecItemNotFound
import platform.Security.kSecUseAuthenticationUI
import platform.Security.kSecUseAuthenticationUIFail
import platform.Security.errSecSuccess
import platform.Security.kSecAccessControlBiometryCurrentSet
import platform.Security.kSecAttrAccessControl
import platform.Security.kSecAttrAccessibleWhenPasscodeSetThisDeviceOnly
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
 * 条目归属应用默认访问组，绑定当前录入的生物识别，读取时由系统发起人脸或指纹校验。
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class PlatformKeyStore actual constructor() {
    actual fun isAvailable(): Boolean = true

    actual fun systemUnlockMethod(): SystemUnlockMethod? {
        // 1. 查询当前设备的生物识别可用性，未录入或不可用时无法解锁
        val context = LAContext()
        val available = context.canEvaluatePolicy(
            LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            null,
        )
        if (!available) return null

        // 2. 按生物识别类型返回对应解锁方式
        return when (context.biometryType) {
            LABiometryTypeFaceID -> SystemUnlockMethod.BIOMETRIC_FACE
            LABiometryTypeTouchID -> SystemUnlockMethod.BIOMETRIC_FINGERPRINT
            else -> null
        }
    }

    actual fun hasUsableKey(vaultId: String): Boolean = withDictionary(
        vaultId,
        kSecUseAuthenticationUI to kSecUseAuthenticationUIFail,
        kSecReturnData to kCFBooleanTrue,
    ) { query ->
        // 受保护的条目需要交互不等于条目缺失。
        val raw = alloc<CFTypeRefVar>()
        when (SecItemCopyMatching(query, raw.ptr)) {
            errSecInteractionNotAllowed -> true
            errSecSuccess -> {
                CFRelease(raw.value)
                true
            }
            else -> false
        }
    }

    actual suspend fun wrap(vaultId: String, dataKey: ByteArray): PlatformKeyWrapper? = withContext(Dispatchers.Default) {
        // 1. 创建绑定当前生物识别的条目，写入本身不触发认证
        val created = checkNotNull(createKey(vaultId))
        try {
            // 2. 回读时由系统验证，成功后才包装数据密钥
            val verified = loadKey(vaultId) ?: return@withContext null
            try {
                check(created.contentEquals(verified))
                VaultCrypto.wrapWithKey(verified, dataKey)
            } finally {
                verified.fill(0)
            }
        } finally {
            created.fill(0)
        }
    }

    actual suspend fun unwrap(vaultId: String, wrapper: PlatformKeyWrapper): ByteArray? = withContext(Dispatchers.Default) {
        try {
            // 1. 读取该库的包装密钥，缺失即无法还原
            val key = loadKey(vaultId) ?: return@withContext null

            // 2. 以包装密钥解开包装结构
            VaultCrypto.unwrapWithKey(key, wrapper)
        } catch (_: Exception) {
            null
        }
    }

    actual fun remove(vaultId: String): Boolean = withDictionary(vaultId) { query ->
        when (SecItemDelete(query)) {
            errSecSuccess, errSecItemNotFound -> true
            else -> false
        }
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

        // 2. 构造绑定当前录入生物识别的访问控制，录入变更后条目失效
        val accessControl = SecAccessControlCreateWithFlags(
            kCFAllocatorDefault,
            kSecAttrAccessibleWhenPasscodeSetThisDeviceOnly,
            kSecAccessControlBiometryCurrentSet,
            null,
        ) ?: return null

        // 3. 以条目数据形式写入 Keychain
        val cfData = CFBridgingRetain(key.toNSData())
        val status = try {
            withDictionary(
                vaultId,
                kSecAttrAccessControl to accessControl,
                kSecValueData to cfData,
            ) { query -> SecItemAdd(query, null) }
        } finally {
            CFBridgingRelease(cfData)
            CFRelease(accessControl)
        }

        // 4. 只接受本次写入成功的密钥
        return key.takeIf { status == errSecSuccess }
    }

    private inline fun <T> withDictionary(
        vaultId: String,
        vararg extra: Pair<CFStringRef?, CFTypeRef?>,
        block: MemScope.(CFDictionaryRef?) -> T,
    ): T = memScoped {
        // 1. 保留账户与服务字符串的 CoreFoundation 引用
        val cfAccount = CFBridgingRetain(vaultId)
        val cfService = CFBridgingRetain(SERVICE)
        try {
            // 2. 合并类别、服务、账户与本次操作的附加项
            val entries = mapOf<CFStringRef?, CFTypeRef?>(
                kSecClass to kSecClassGenericPassword,
                kSecAttrService to cfService,
                kSecAttrAccount to cfAccount,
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
        const val KEY_SIZE = 32
    }
}

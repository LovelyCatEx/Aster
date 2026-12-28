package com.lovelycatv.aster.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.lovelycatv.aster.core.R
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.resume
import kotlin.io.encoding.Base64

/**
 * Android 平台密钥库，以 AndroidKeyStore 中每库一把 AES-256-GCM 密钥包装数据密钥。
 *
 * 密钥由系统密钥库持有且不可导出，绑定当前录入的 Class 3 生物识别；
 * 每次使用都需通过生物识别校验，录入变更后密钥失效。
 */
actual class PlatformKeyStore actual constructor() {
    actual fun isAvailable(): Boolean = true

    actual fun systemUnlockMethod(): SystemUnlockMethod? {
        // 1. 应用上下文未注入或 Class 3 生物识别不可用时仅可用主密码解锁
        val context = AndroidBiometricContext.applicationContext ?: return null
        val manager = BiometricManager.from(context)
        val available = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        if (available != BiometricManager.BIOMETRIC_SUCCESS) return null

        // 2. Android 不提供生物识别类型的公开查询，统一按生物识别呈现
        return SystemUnlockMethod.BIOMETRIC
    }

    actual fun hasUsableKey(vaultId: String): Boolean {
        val key = loadKey(vaultId) ?: return false
        // 初始化操作会检查录入变更导致的永久失效，不执行加密或请求验证。
        return try {
            Cipher.getInstance(TRANSFORMATION).init(Cipher.ENCRYPT_MODE, key)
            true
        } catch (_: Exception) {
            false
        }
    }

    actual suspend fun wrap(vaultId: String, dataKey: ByteArray): PlatformKeyWrapper? {
        // 1. 创建绑定当前录入信息的新密钥
        val key = checkNotNull(createKey(vaultId))
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key) }

        // 2. 仅使用系统验证通过的加密操作包装数据密钥
        val authenticated = authenticate(cipher) ?: return null
        return PlatformKeyWrapper(
            iv = Base64.encode(authenticated.iv),
            ciphertext = Base64.encode(authenticated.doFinal(dataKey)),
        )
    }

    actual suspend fun unwrap(vaultId: String, wrapper: PlatformKeyWrapper): ByteArray? {
        // 1. 读取该库的密钥库密钥，缺失即无法还原
        val key = loadKey(vaultId) ?: return null

        // 2. 解码初始向量与密文
        val iv = try {
            Base64.decode(wrapper.iv)
        } catch (_: IllegalArgumentException) {
            return null
        }
        val ciphertext = try {
            Base64.decode(wrapper.ciphertext)
        } catch (_: IllegalArgumentException) {
            return null
        }

        // 3. 经生物识别校验解锁密钥后解密数据密钥，认证标签校验失败返回 null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_SIZE_BITS, iv))
            }
            val authenticated = authenticate(cipher) ?: return null
            authenticated.doFinal(ciphertext)
        } catch (_: Exception) {
            null
        }
    }

    actual fun remove(vaultId: String): Boolean = try {
        keyStore()?.let { it.deleteEntry(aliasOf(vaultId)) } != null
    } catch (_: Exception) {
        false
    }

    private suspend fun authenticate(cipher: Cipher): Cipher? {
        // 1. 提示必须由前台 Activity 承载，无前台 Activity 时无法校验
        val activity = AndroidBiometricContext.activity ?: return null

        // 2. 在主线程发起系统生物识别提示，通过后返回解锁的 Cipher
        return suspendCancellableCoroutine { continuation ->
            activity.runOnUiThread {
                if (!continuation.isActive) return@runOnUiThread
                val prompt = BiometricPrompt(
                    activity,
                    ContextCompat.getMainExecutor(activity),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            if (continuation.isActive) continuation.resume(result.cryptoObject?.cipher)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            if (continuation.isActive) continuation.resume(null)
                        }
                    },
                )
                val info = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(activity.getString(R.string.biometric_prompt_title))
                    .setNegativeButtonText(activity.getString(R.string.biometric_prompt_negative))
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                    .build()
                continuation.invokeOnCancellation {
                    activity.runOnUiThread { prompt.cancelAuthentication() }
                }
                prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
            }
        }
    }

    private fun keyStore(): KeyStore? =
        try {
            KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        } catch (_: Exception) {
            null
        }

    private fun loadKey(vaultId: String): SecretKey? {
        val key = try {
            keyStore()?.getKey(aliasOf(vaultId), null) as? SecretKey
        } catch (_: Exception) {
            null
        } ?: return null

        // 早期版本生成的密钥未绑定用户校验，不能用于生物识别解锁
        return key.takeIf { isBoundToUserAuthentication(it) }
    }

    private fun isBoundToUserAuthentication(key: SecretKey): Boolean =
        try {
            val factory = SecretKeyFactory.getInstance(key.algorithm, KEYSTORE_PROVIDER)
            val info = factory.getKeySpec(key, KeyInfo::class.java) as KeyInfo
            info.isUserAuthenticationRequired
        } catch (_: Exception) {
            false
        }

    private fun createKey(vaultId: String): SecretKey? =
        try {
            // 密钥绑定当前录入的 Class 3 生物识别，每次使用都需校验
            val spec = KeyGenParameterSpec.Builder(
                aliasOf(vaultId),
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setKeySize(KEY_SIZE_BITS)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                .apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
                    } else {
                        @Suppress("DEPRECATION")
                        setUserAuthenticationValidityDurationSeconds(-1)
                    }
                    setInvalidatedByBiometricEnrollment(true)
                }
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
        const val TAG_SIZE_BITS = 128
    }
}

package com.lovelycatv.aster.crypto

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.CoreCrypto.CCKeyDerivationPBKDF
import platform.CoreCrypto.kCCPBKDF2
import platform.CoreCrypto.kCCPRFHmacAlgSHA256
import platform.CoreCrypto.kCCSuccess

@OptIn(ExperimentalForeignApi::class)
actual fun pbkdf2HmacSha256(password: ByteArray, salt: ByteArray, iterations: Int, outputSize: Int): ByteArray {
    if (outputSize <= 0) return ByteArray(0)
    val output = ByteArray(outputSize)
    // 空数组无法取首地址，以单字节占位并保持长度为 0
    val passwordBytes = if (password.isEmpty()) ByteArray(1) else password
    val saltBytes = if (salt.isEmpty()) ByteArray(1) else salt
    val status = passwordBytes.usePinned { passwordPinned ->
        saltBytes.usePinned { saltPinned ->
            output.usePinned { outputPinned ->
                CCKeyDerivationPBKDF(
                    algorithm = kCCPBKDF2,
                    password = passwordPinned.addressOf(0),
                    passwordLen = password.size.convert(),
                    salt = saltPinned.addressOf(0).reinterpret(),
                    saltLen = salt.size.convert(),
                    prf = kCCPRFHmacAlgSHA256,
                    rounds = iterations.convert(),
                    derivedKey = outputPinned.addressOf(0).reinterpret(),
                    derivedKeyLen = outputSize.convert(),
                )
            }
        }
    }
    check(status == kCCSuccess) { "CCKeyDerivationPBKDF failed: $status" }
    return output
}
